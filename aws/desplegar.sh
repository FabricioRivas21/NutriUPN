#!/bin/bash
# Crea las tablas, las Lambdas y la API de NutriUPN en el Learner Lab.
# Uso (desde CloudShell, dentro de la carpeta aws/):
#   bash desplegar.sh            -> nombres normales (usuarios, funUsuarios...)
#   SUFIJO=23858 bash desplegar.sh -> usuarios23858, funUsuarios23858...
set -e

REGION=${AWS_REGION:-us-east-1}
SUFIJO=${SUFIJO:-}
API_NOMBRE="NutriUPN-API$SUFIJO"
ETAPA=dev
cd "$(dirname "$0")"

ROL_ARN=$(aws iam get-role --role-name LabRole --query 'Role.Arn' --output text)
CUENTA=$(aws sts get-caller-identity --query Account --output text)
echo "Usando el rol LabRole en $REGION"

# ---------- 1. Tablas ----------
crear_tabla() {
  local nombre=$1$SUFIJO pk=$2 sk=$3
  if aws dynamodb describe-table --table-name "$nombre" --region $REGION >/dev/null 2>&1; then
    echo "Tabla $nombre ya existe"
    return
  fi
  local atributos="AttributeName=$pk,AttributeType=S"
  local claves="AttributeName=$pk,KeyType=HASH"
  if [ -n "$sk" ]; then
    atributos="$atributos AttributeName=$sk,AttributeType=S"
    claves="$claves AttributeName=$sk,KeyType=RANGE"
  fi
  aws dynamodb create-table --table-name "$nombre" --region $REGION \
    --attribute-definitions $atributos --key-schema $claves \
    --billing-mode PAY_PER_REQUEST >/dev/null
  echo "Tabla $nombre creada"
}

crear_tabla usuarios usuarioId
crear_tabla comidas usuarioId comidaId
crear_tabla hidratacion usuarioId fecha
crear_tabla favoritos usuarioId guiaId
crear_tabla preferencias usuarioId

for t in usuarios comidas hidratacion favoritos preferencias; do
  aws dynamodb wait table-exists --table-name "$t$SUFIJO" --region $REGION
done

# ---------- 2. Lambdas ----------
crear_lambda() {
  local archivo=$1 nombre=$1$SUFIJO variables=$2
  local tmp=$(mktemp -d)
  cp "lambdas/$archivo.py" "$tmp/lambda_function.py"
  (cd "$tmp" && zip -q codigo.zip lambda_function.py)

  if aws lambda get-function --function-name "$nombre" --region $REGION >/dev/null 2>&1; then
    aws lambda update-function-code --function-name "$nombre" --region $REGION \
      --zip-file "fileb://$tmp/codigo.zip" >/dev/null
    aws lambda wait function-updated --function-name "$nombre" --region $REGION
    aws lambda update-function-configuration --function-name "$nombre" --region $REGION \
      --environment "Variables={$variables}" >/dev/null
    echo "Lambda $nombre actualizada"
  else
    aws lambda create-function --function-name "$nombre" --region $REGION \
      --runtime python3.12 --handler lambda_function.lambda_handler \
      --role "$ROL_ARN" --timeout 15 \
      --environment "Variables={$variables}" \
      --zip-file "fileb://$tmp/codigo.zip" >/dev/null
    echo "Lambda $nombre creada"
  fi
  aws lambda wait function-active --function-name "$nombre" --region $REGION
  rm -rf "$tmp"
}

crear_lambda funUsuarios     "TABLE_NAME=usuarios$SUFIJO"
crear_lambda funComidas      "TABLE_NAME=comidas$SUFIJO"
crear_lambda funHidratacion  "TABLE_NAME=hidratacion$SUFIJO,USUARIOS_TABLE=usuarios$SUFIJO"
crear_lambda funFavoritos    "TABLE_NAME=favoritos$SUFIJO"
crear_lambda funPreferencias "TABLE_NAME=preferencias$SUFIJO"

# ---------- 3. API Gateway (REST) ----------
API_ID=$(aws apigateway get-rest-apis --region $REGION \
  --query "items[?name=='$API_NOMBRE'].id | [0]" --output text)
if [ "$API_ID" = "None" ] || [ -z "$API_ID" ]; then
  API_ID=$(aws apigateway create-rest-api --name "$API_NOMBRE" --region $REGION \
    --endpoint-configuration types=REGIONAL --query id --output text)
  echo "API $API_NOMBRE creada"
else
  echo "API $API_NOMBRE ya existe, se completa"
fi

id_recurso() {
  aws apigateway get-resources --rest-api-id $API_ID --region $REGION --limit 500 \
    --query "items[?path=='$1'].id | [0]" --output text
}

crear_recurso() {
  local padre=$1 parte=$2 ruta=$3
  local id=$(id_recurso "$ruta")
  if [ "$id" = "None" ] || [ -z "$id" ]; then
    id=$(aws apigateway create-resource --rest-api-id $API_ID --region $REGION \
      --parent-id $(id_recurso "$padre") --path-part "$parte" --query id --output text)
  fi
  echo $id
}

crear_metodo() {
  local ruta=$1 metodo=$2 funcion=$3$SUFIJO
  local recurso=$(id_recurso "$ruta")
  local lambda_arn="arn:aws:lambda:$REGION:$CUENTA:function:$funcion"
  aws apigateway put-method --rest-api-id $API_ID --resource-id $recurso --region $REGION \
    --http-method $metodo --authorization-type NONE >/dev/null 2>&1 || true
  aws apigateway put-integration --rest-api-id $API_ID --resource-id $recurso --region $REGION \
    --http-method $metodo --type AWS_PROXY --integration-http-method POST \
    --uri "arn:aws:apigateway:$REGION:lambda:path/2015-03-31/functions/$lambda_arn/invocations" >/dev/null
  echo "  $metodo $ruta -> $funcion"
}

crear_recurso "/" usuarios /usuarios >/dev/null
crear_recurso /usuarios login /usuarios/login >/dev/null
crear_recurso /usuarios "{usuarioId}" "/usuarios/{usuarioId}" >/dev/null
for r in comidas hidratacion favoritos preferencias; do
  crear_recurso "/usuarios/{usuarioId}" $r "/usuarios/{usuarioId}/$r" >/dev/null
done
crear_recurso "/usuarios/{usuarioId}/comidas" "{comidaId}" "/usuarios/{usuarioId}/comidas/{comidaId}" >/dev/null
crear_recurso "/usuarios/{usuarioId}/favoritos" "{guiaId}" "/usuarios/{usuarioId}/favoritos/{guiaId}" >/dev/null

echo "Endpoints:"
crear_metodo /usuarios POST funUsuarios
crear_metodo /usuarios/login POST funUsuarios
for m in GET PUT DELETE; do crear_metodo "/usuarios/{usuarioId}" $m funUsuarios; done
for m in GET POST; do crear_metodo "/usuarios/{usuarioId}/comidas" $m funComidas; done
for m in PUT DELETE; do crear_metodo "/usuarios/{usuarioId}/comidas/{comidaId}" $m funComidas; done
for m in GET POST; do crear_metodo "/usuarios/{usuarioId}/hidratacion" $m funHidratacion; done
for m in GET POST; do crear_metodo "/usuarios/{usuarioId}/favoritos" $m funFavoritos; done
crear_metodo "/usuarios/{usuarioId}/favoritos/{guiaId}" DELETE funFavoritos
for m in GET PUT; do crear_metodo "/usuarios/{usuarioId}/preferencias" $m funPreferencias; done

# Permiso para que API Gateway pueda invocar cada Lambda
for f in funUsuarios funComidas funHidratacion funFavoritos funPreferencias; do
  aws lambda add-permission --function-name "$f$SUFIJO" --region $REGION \
    --statement-id "apigateway-$API_ID" --action lambda:InvokeFunction \
    --principal apigateway.amazonaws.com \
    --source-arn "arn:aws:execute-api:$REGION:$CUENTA:$API_ID/*/*/*" >/dev/null 2>&1 || true
done

aws apigateway create-deployment --rest-api-id $API_ID --stage-name $ETAPA --region $REGION >/dev/null

URL="https://$API_ID.execute-api.$REGION.amazonaws.com/$ETAPA"
echo ""
echo "Listo. URL base de la API:"
echo "$URL"
echo "$URL" > url-api.txt
