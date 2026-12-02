#!/bin/bash
set -e

REGION=${AWS_REGION:-us-east-1}
SUFIJO=${SUFIJO:-}
API_NOMBRE="apiNutriUPN$SUFIJO"
cd "$(dirname "$0")"

ROL_ARN=$(aws iam get-role --role-name LabRole --query 'Role.Arn' --output text)
CUENTA=$(aws sts get-caller-identity --query Account --output text)
echo "Usando el rol LabRole en $REGION"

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
crear_lambda funApi          "USUARIOS_TABLE=usuarios$SUFIJO,COMIDAS_TABLE=comidas$SUFIJO,HIDRATACION_TABLE=hidratacion$SUFIJO,FAVORITOS_TABLE=favoritos$SUFIJO,PREFERENCIAS_TABLE=preferencias$SUFIJO"

API_ID=$(aws apigatewayv2 get-apis --region $REGION \
  --query "Items[?Name=='$API_NOMBRE'].ApiId | [0]" --output text)
if [ "$API_ID" = "None" ] || [ -z "$API_ID" ]; then
  API_ID=$(aws apigatewayv2 create-api --name "$API_NOMBRE" --protocol-type HTTP --region $REGION \
    --cors-configuration "AllowOrigins=*,AllowMethods=GET,POST,PUT,DELETE,OPTIONS,AllowHeaders=content-type" \
    --query ApiId --output text)
  echo "API $API_NOMBRE creada"
else
  echo "API $API_NOMBRE ya existe, se completa"
fi

integracion() {
  local lambda_arn="arn:aws:lambda:$REGION:$CUENTA:function:$1$SUFIJO"
  local id=$(aws apigatewayv2 get-integrations --api-id $API_ID --region $REGION \
    --query "Items[?IntegrationUri=='$lambda_arn'].IntegrationId | [0]" --output text)
  if [ "$id" = "None" ] || [ -z "$id" ]; then
    id=$(aws apigatewayv2 create-integration --api-id $API_ID --region $REGION \
      --integration-type AWS_PROXY --integration-uri "$lambda_arn" \
      --payload-format-version 2.0 --query IntegrationId --output text)
  fi
  echo $id
}

crear_ruta() {
  local clave="$1 $2" funcion=$3
  local destino="integrations/$(integracion $funcion)"
  local id=$(aws apigatewayv2 get-routes --api-id $API_ID --region $REGION \
    --query "Items[?RouteKey=='$clave'].RouteId | [0]" --output text)
  if [ "$id" = "None" ] || [ -z "$id" ]; then
    aws apigatewayv2 create-route --api-id $API_ID --region $REGION \
      --route-key "$clave" --target "$destino" >/dev/null
  fi
  echo "  $clave -> $funcion$SUFIJO"
}

echo "Endpoints:"
crear_ruta GET / funApi
crear_ruta POST /usuarios funUsuarios
crear_ruta POST /usuarios/login funUsuarios
for m in GET PUT DELETE; do crear_ruta $m "/usuarios/{usuarioId}" funUsuarios; done
for m in GET POST; do crear_ruta $m "/usuarios/{usuarioId}/comidas" funComidas; done
for m in PUT DELETE; do crear_ruta $m "/usuarios/{usuarioId}/comidas/{comidaId}" funComidas; done
for m in GET POST; do crear_ruta $m "/usuarios/{usuarioId}/hidratacion" funHidratacion; done
for m in GET POST; do crear_ruta $m "/usuarios/{usuarioId}/favoritos" funFavoritos; done
crear_ruta DELETE "/usuarios/{usuarioId}/favoritos/{guiaId}" funFavoritos
for m in GET PUT; do crear_ruta $m "/usuarios/{usuarioId}/preferencias" funPreferencias; done

for f in funUsuarios funComidas funHidratacion funFavoritos funPreferencias funApi; do
  aws lambda add-permission --function-name "$f$SUFIJO" --region $REGION \
    --statement-id "apigateway-$API_ID" --action lambda:InvokeFunction \
    --principal apigateway.amazonaws.com \
    --source-arn "arn:aws:execute-api:$REGION:$CUENTA:$API_ID/*" >/dev/null 2>&1 || true
done

if ! aws apigatewayv2 get-stage --api-id $API_ID --stage-name '$default' --region $REGION >/dev/null 2>&1; then
  aws apigatewayv2 create-stage --api-id $API_ID --stage-name '$default' --auto-deploy --region $REGION >/dev/null
fi

URL="https://$API_ID.execute-api.$REGION.amazonaws.com"
echo ""
echo "Listo. URL base de la API:"
echo "$URL"
echo "$URL" > url-api.txt
