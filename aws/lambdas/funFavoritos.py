import json
import os
from datetime import datetime, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Key, Attr


# Inicializar Dynamo
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get("TABLE_NAME", "favoritos")
tablaFavoritos = dynamodb.Table(TABLE_NAME)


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


def listar(usuario_id):
    resultado = tablaFavoritos.query(KeyConditionExpression=Key("usuarioId").eq(usuario_id))
    favoritos = resultado.get("Items", [])
    return respuesta(200, {"total": len(favoritos), "items": favoritos})


def agregar(usuario_id, body):
    guia_id = str(body.get("guiaId") or "").strip()
    if not guia_id:
        return respuesta(400, {"error": "Envía el guiaId, por ejemplo {\"guiaId\": \"3\"}"})
    favorito = {
        "usuarioId": usuario_id,
        "guiaId": guia_id,
        "fechaGuardado": get_timestamp()
    }
    tablaFavoritos.put_item(Item=favorito)
    return respuesta(201, favorito)


def quitar(usuario_id, guia_id):
    clave = {"usuarioId": usuario_id, "guiaId": guia_id}
    if not tablaFavoritos.get_item(Key=clave).get("Item"):
        return respuesta(404, {"error": "Esa guía no está en tus favoritos"})
    tablaFavoritos.delete_item(Key=clave)
    return respuesta(200, {"guiaId": guia_id}, "Favorito eliminado")


def lambda_handler(event, context):
    metodo, ruta = metodo_y_ruta(event)
    params = event.get("pathParameters") or {}

    if metodo == "OPTIONS":
        return respuesta(200, {})

    body = leer_body(event) if metodo == "POST" else {}
    if body is None:
        return respuesta(400, {"error": "El body no es un JSON válido"})

    try:
        if ruta == "/usuarios/{usuarioId}/favoritos":
            if metodo == "GET":
                return listar(params["usuarioId"])
            if metodo == "POST":
                return agregar(params["usuarioId"], body)
        if ruta == "/usuarios/{usuarioId}/favoritos/{guiaId}" and metodo == "DELETE":
            return quitar(params["usuarioId"], params["guiaId"])
        return respuesta(404, {"error": f"Ruta no soportada: {metodo} {ruta}"})
    except Exception as e:
        print("Error:", e)
        return respuesta(500, {"error": "Error interno del servidor"})
