import json
import os
import re
from datetime import datetime, timezone, timedelta
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Key, Attr


# Inicializar Dynamo
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get("TABLE_NAME", "hidratacion")
USUARIOS_TABLE = os.environ.get("USUARIOS_TABLE", "usuarios")
tablaHidratacion = dynamodb.Table(TABLE_NAME)
tablaUsuarios = dynamodb.Table(USUARIOS_TABLE)

META_ALCANZADA = "La meta diaria ha sido alcanzada"
HORA_LIMA = timezone(timedelta(hours=-5))
FECHA = re.compile(r"^\d{4}-\d{2}-\d{2}$")
META_POR_DEFECTO = 2500


# Helper para serializar tipos de datos de DynamoDB (Decimal, etc.)
class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


def hoy_lima():
    return datetime.now(HORA_LIMA).strftime("%Y-%m-%d")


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


def meta_del_usuario(usuario_id):
    usuario = tablaUsuarios.get_item(Key={"usuarioId": usuario_id}).get("Item")
    if not usuario:
        return None
    return int(usuario.get("metaAguaMl", META_POR_DEFECTO))


def estado(usuario_id, fecha, consumo, meta):
    return {
        "usuarioId": usuario_id,
        "fecha": fecha,
        "consumoMl": consumo,
        "metaAguaMl": meta,
        "porcentaje": min(100, round(consumo * 100 / meta)) if meta else 0,
        "metaAlcanzada": consumo >= meta
    }


def consultar(usuario_id, query):
    # Cada dia es un registro distinto: el contador "se reinicia" a las 00:00
    fecha = (query or {}).get("fecha") or hoy_lima()
    if not FECHA.match(fecha):
        return respuesta(400, {"error": "La fecha debe tener el formato AAAA-MM-DD"})
    meta = meta_del_usuario(usuario_id)
    if meta is None:
        return respuesta(404, {"error": "Usuario no encontrado"})

    registro = tablaHidratacion.get_item(Key={"usuarioId": usuario_id, "fecha": fecha}).get("Item")
    consumo = int(registro["consumoMl"]) if registro else 0
    return respuesta(200, estado(usuario_id, fecha, consumo, meta))


def sumar(usuario_id, body):
    try:
        ml = int(body.get("ml"))
    except (TypeError, ValueError):
        return respuesta(400, {"error": "Envía la cantidad en ml, por ejemplo {\"ml\": 250}"})
    if ml <= 0:
        return respuesta(400, {"error": "La cantidad debe ser mayor a 0"})

    meta = meta_del_usuario(usuario_id)
    if meta is None:
        return respuesta(404, {"error": "Usuario no encontrado"})

    fecha = hoy_lima()
    clave = {"usuarioId": usuario_id, "fecha": fecha}
    registro = tablaHidratacion.get_item(Key=clave).get("Item")
    consumo = int(registro["consumoMl"]) if registro else 0

    if consumo >= meta:
        return respuesta(200, estado(usuario_id, fecha, consumo, meta), META_ALCANZADA)

    nuevo = min(meta, consumo + ml)
    tablaHidratacion.put_item(Item={
        "usuarioId": usuario_id,
        "fecha": fecha,
        "consumoMl": nuevo,
        "fechaActualizacion": get_timestamp()
    })
    cuerpo = estado(usuario_id, fecha, nuevo, meta)
    if cuerpo["metaAlcanzada"]:
        return respuesta(200, cuerpo, META_ALCANZADA)
    return respuesta(200, cuerpo, "Consumo registrado")


def lambda_handler(event, context):
    metodo, ruta = metodo_y_ruta(event)
    params = event.get("pathParameters") or {}
    query = event.get("queryStringParameters") or {}

    if metodo == "OPTIONS":
        return respuesta(200, {})

    body = leer_body(event) if metodo == "POST" else {}
    if body is None:
        return respuesta(400, {"error": "El body no es un JSON válido"})

    try:
        if ruta == "/usuarios/{usuarioId}/hidratacion":
            if metodo == "GET":
                return consultar(params["usuarioId"], query)
            if metodo == "POST":
                return sumar(params["usuarioId"], body)
        return respuesta(404, {"error": f"Ruta no soportada: {metodo} {ruta}"})
    except Exception as e:
        print("Error:", e)
        return respuesta(500, {"error": "Error interno del servidor"})
