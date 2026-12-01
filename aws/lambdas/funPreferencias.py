import json
import os
import re
from datetime import datetime, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Key, Attr


# Inicializar Dynamo
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get("TABLE_NAME", "preferencias")
tablaPreferencias = dynamodb.Table(TABLE_NAME)

HORA = re.compile(r"^([01]\d|2[0-3]):[0-5]\d$")
FRECUENCIAS = [1, 2, 3]
POR_DEFECTO = {
    "recordatorioAgua": True,
    "recordatorioComidas": True,
    "horaInicio": "08:00",
    "horaFin": "20:00",
    "frecuenciaHoras": 2,
    "modoSilencioso": False
}


# Helper para serializar tipos de datos de DynamoDB (Decimal, etc.)
class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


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


def consultar(usuario_id):
    guardadas = tablaPreferencias.get_item(Key={"usuarioId": usuario_id}).get("Item")
    preferencias = {"usuarioId": usuario_id, **POR_DEFECTO, **(guardadas or {})}
    return respuesta(200, preferencias)


def guardar(usuario_id, body):
    actuales = tablaPreferencias.get_item(Key={"usuarioId": usuario_id}).get("Item") or {}
    preferencias = {**POR_DEFECTO, **actuales}

    for campo in ("recordatorioAgua", "recordatorioComidas", "modoSilencioso"):
        if campo in body:
            if not isinstance(body[campo], bool):
                return respuesta(400, {"error": f"{campo} debe ser true o false"})
            preferencias[campo] = body[campo]
    for campo in ("horaInicio", "horaFin"):
        if campo in body:
            if not HORA.match(str(body[campo])):
                return respuesta(400, {"error": f"{campo} debe tener el formato HH:MM"})
            preferencias[campo] = body[campo]
    if "frecuenciaHoras" in body:
        if body["frecuenciaHoras"] not in FRECUENCIAS:
            return respuesta(400, {"error": "frecuenciaHoras debe ser 1, 2 o 3"})
        preferencias["frecuenciaHoras"] = body["frecuenciaHoras"]

    if preferencias["horaInicio"] >= preferencias["horaFin"]:
        return respuesta(400, {"error": "La hora de inicio debe ser menor que la hora de fin"})

    preferencias["usuarioId"] = usuario_id
    preferencias["fechaActualizacion"] = get_timestamp()
    tablaPreferencias.put_item(Item=preferencias)
    return respuesta(200, preferencias)


def lambda_handler(event, context):
    metodo, ruta = metodo_y_ruta(event)
    params = event.get("pathParameters") or {}

    if metodo == "OPTIONS":
        return respuesta(200, {})

    body = leer_body(event) if metodo == "PUT" else {}
    if body is None:
        return respuesta(400, {"error": "El body no es un JSON válido"})

    try:
        if ruta == "/usuarios/{usuarioId}/preferencias":
            if metodo == "GET":
                return consultar(params["usuarioId"])
            if metodo == "PUT":
                return guardar(params["usuarioId"], body)
        return respuesta(404, {"error": f"Ruta no soportada: {metodo} {ruta}"})
    except Exception as e:
        print("Error:", e)
        return respuesta(500, {"error": "Error interno del servidor"})
