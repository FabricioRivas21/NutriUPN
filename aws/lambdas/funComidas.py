import json
import os
import re
import uuid
from urllib.parse import unquote
from datetime import datetime, timezone, timedelta
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Key, Attr


# Inicializar Dynamo
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get("TABLE_NAME", "comidas")
tablaComidas = dynamodb.Table(TABLE_NAME)

TIPOS = ["DESAYUNO", "ALMUERZO", "CENA", "SNACKS"]
CAMPOS_NUMERICOS = ["kcal", "proteinasG", "carbosG", "grasasG"]
CAMPOS_TEXTO = ["nombre", "detalle"]
HORA_LIMA = timezone(timedelta(hours=-5))
FECHA = re.compile(r"^\d{4}-\d{2}-\d{2}$")
HORA = re.compile(r"^([01]\d|2[0-3]):[0-5]\d$")


# Helper para serializar tipos de datos de DynamoDB (Decimal, etc.)
class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


def ahora_lima():
    return datetime.now(HORA_LIMA)


def respuesta(status, cuerpo, mensaje="Operación exitosa"):
    # Mismo formato para todas las respuestas: {success, message, data}
    if status >= 400:
        extra = dict(cuerpo)
        contenido = {"success": False, "message": extra.pop("error", "Error"), "data": None}
        contenido.update(extra)
    else:
        contenido = {"success": True, "message": mensaje, "data": cuerpo}
    return {
        "statusCode": status,
        "headers": {
            "Content-Type": "application/json",
            "Access-Control-Allow-Origin": "*",
            "Access-Control-Allow-Headers": "Content-Type",
            "Access-Control-Allow-Methods": "GET,POST,PUT,DELETE,OPTIONS"
        },
        "body": json.dumps(contenido, cls=DecimalEncoder, ensure_ascii=False)
    }


def leer_body(event):
    try:
        return json.loads(event.get("body") or "{}")
    except json.JSONDecodeError:
        return None


def metodo_y_ruta(event):
    # API Gateway REST (v1) o HTTP API (v2)
    if "routeKey" in event:
        metodo, ruta = event["routeKey"].split(" ", 1)
        return metodo, ruta
    return event.get("httpMethod"), event.get("resource")


def numero_valido(valor):
    try:
        return int(valor) >= 0
    except (TypeError, ValueError):
        return False


def listar(usuario_id, query):
    fecha = (query or {}).get("fecha") or ahora_lima().strftime("%Y-%m-%d")
    if not FECHA.match(fecha):
        return respuesta(400, {"error": "La fecha debe tener el formato AAAA-MM-DD"})

    resultado = tablaComidas.query(
        KeyConditionExpression=Key("usuarioId").eq(usuario_id),
        FilterExpression=Attr("fecha").eq(fecha)
    )
    comidas = sorted(resultado.get("Items", []), key=lambda c: c.get("hora", ""))
    total_kcal = sum(int(c.get("kcal", 0)) for c in comidas)
    return respuesta(200, {"fecha": fecha, "totalKcal": total_kcal, "items": comidas})


def registrar(usuario_id, body):
    tipo = (body.get("tipo") or "").upper()
    nombre = (body.get("nombre") or "").strip()
    if tipo not in TIPOS:
        return respuesta(400, {"error": "Tipo de comida inválido", "valores": TIPOS})
    if not nombre:
        return respuesta(400, {"error": "Ingresa el nombre de la comida"})
    for campo in CAMPOS_NUMERICOS:
        if campo in body and not numero_valido(body[campo]):
            return respuesta(400, {"error": f"{campo} debe ser un número entero positivo"})

    ahora = ahora_lima()
    fecha = body.get("fecha") or ahora.strftime("%Y-%m-%d")
    hora = body.get("hora") or ahora.strftime("%H:%M")
    if not FECHA.match(fecha) or not HORA.match(hora):
        return respuesta(400, {"error": "Usa fecha AAAA-MM-DD y hora HH:MM"})

    comida = {
        "usuarioId": usuario_id,
        "comidaId": str(uuid.uuid4()),
        "tipo": tipo,
        "nombre": nombre,
        "detalle": body.get("detalle", ""),
        "fecha": fecha,
        "hora": hora,
        "fechaRegistro": get_timestamp()
    }
    for campo in CAMPOS_NUMERICOS:
        comida[campo] = int(body.get(campo, 0))

    tablaComidas.put_item(Item=comida)
    return respuesta(201, comida)


def actualizar(usuario_id, comida_id, body):
    clave = {"usuarioId": usuario_id, "comidaId": comida_id}
    if not tablaComidas.get_item(Key=clave).get("Item"):
        return respuesta(404, {"error": "Comida no encontrada"})

    cambios = {}
    if "tipo" in body:
        tipo = str(body["tipo"]).upper()
        if tipo not in TIPOS:
            return respuesta(400, {"error": "Tipo de comida inválido", "valores": TIPOS})
        cambios["tipo"] = tipo
    for campo in CAMPOS_TEXTO:
        if campo in body:
            cambios[campo] = str(body[campo]).strip()
    for campo in CAMPOS_NUMERICOS:
        if campo in body:
            if not numero_valido(body[campo]):
                return respuesta(400, {"error": f"{campo} debe ser un número entero positivo"})
            cambios[campo] = int(body[campo])
    if "hora" in body:
        if not HORA.match(str(body["hora"])):
            return respuesta(400, {"error": "La hora debe tener el formato HH:MM"})
        cambios["hora"] = body["hora"]
    if not cambios:
        return respuesta(400, {"error": "No enviaste ningún campo para actualizar"})

    cambios["fechaActualizacion"] = get_timestamp()
    expresion = "SET " + ", ".join(f"#{k} = :{k}" for k in cambios)
    resultado = tablaComidas.update_item(
        Key=clave,
        UpdateExpression=expresion,
        ExpressionAttributeNames={f"#{k}": k for k in cambios},
        ExpressionAttributeValues={f":{k}": v for k, v in cambios.items()},
        ReturnValues="ALL_NEW"
    )
    return respuesta(200, resultado["Attributes"])


def eliminar(usuario_id, comida_id):
    clave = {"usuarioId": usuario_id, "comidaId": comida_id}
    if not tablaComidas.get_item(Key=clave).get("Item"):
        return respuesta(404, {"error": "Comida no encontrada"})
    tablaComidas.delete_item(Key=clave)
    return respuesta(200, {"comidaId": comida_id}, "Comida eliminada")


def lambda_handler(event, context):
    metodo, ruta = metodo_y_ruta(event)
    # La app usa el correo institucional como usuarioId
    params = {k: unquote(v) for k, v in (event.get("pathParameters") or {}).items()}
    query = event.get("queryStringParameters") or {}

    if metodo == "OPTIONS":
        return respuesta(200, {})

    body = leer_body(event) if metodo in ("POST", "PUT") else {}
    if body is None:
        return respuesta(400, {"error": "El body no es un JSON válido"})

    try:
        if ruta == "/usuarios/{usuarioId}/comidas":
            if metodo == "GET":
                return listar(params["usuarioId"], query)
            if metodo == "POST":
                return registrar(params["usuarioId"], body)
        if ruta == "/usuarios/{usuarioId}/comidas/{comidaId}":
            if metodo == "PUT":
                return actualizar(params["usuarioId"], params["comidaId"], body)
            if metodo == "DELETE":
                return eliminar(params["usuarioId"], params["comidaId"])
        return respuesta(404, {"error": f"Ruta no soportada: {metodo} {ruta}"})
    except Exception as e:
        print("Error:", e)
        return respuesta(500, {"error": "Error interno del servidor"})
