import json
import os
import re
import uuid
import hashlib
import secrets
from datetime import datetime, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Key, Attr


# Inicializar Dynamo
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get("TABLE_NAME", "usuarios")
tablaUsuarios = dynamodb.Table(TABLE_NAME)

CORREO_UPN = re.compile(r"^[a-z0-9._%+-]+@upn\.pe$")
NIVELES = {"Sedentario": 1.1, "Ligero": 1.2, "Moderado": 1.4, "Activo": 1.6}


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


def hash_password(password, sal):
    return hashlib.sha256((sal + password).encode()).hexdigest()


def calcular_plan(peso, altura, edad, nivel):
    meta_agua = int(peso * 35)
    tmb = (10 * peso) + (6.25 * altura) - (5 * edad) + 5
    meta_kcal = max(int(tmb * NIVELES.get(nivel, 1.1)), 1500)
    return (meta_agua if meta_agua > 0 else 2500), meta_kcal


def sin_password(usuario):
    usuario.pop("passwordHash", None)
    usuario.pop("passwordSal", None)
    return usuario


def buscar_por_correo(correo):
    resultado = tablaUsuarios.scan(FilterExpression=Attr("correo").eq(correo))
    items = resultado.get("Items", [])
    return items[0] if items else None


def registrar(body):
    nombre = (body.get("nombre") or "").strip()
    correo = (body.get("correo") or "").strip().lower()
    password = body.get("password") or ""

    errores = {}
    if not nombre:
        errores["nombre"] = "Ingresa tu nombre completo"
    if not CORREO_UPN.match(correo):
        errores["correo"] = "Usa tu correo institucional @upn.pe"
    if len(password) < 8:
        errores["password"] = "Mínimo 8 caracteres"
    if errores:
        return respuesta(400, {"error": "Datos inválidos", "detalle": errores})

    if buscar_por_correo(correo):
        return respuesta(409, {"error": "Este correo ya tiene una cuenta"})

    sal = secrets.token_hex(16)
    usuario = {
        "usuarioId": str(uuid.uuid4()),
        "nombre": nombre,
        "correo": correo,
        "passwordHash": hash_password(password, sal),
        "passwordSal": sal,
        "peso": Decimal("0"),
        "altura": Decimal("0"),
        "edad": 0,
        "nivelActividad": "Sedentario",
        "metaAguaMl": 2500,
        "metaKcal": 2100,
        "fechaCreacion": get_timestamp()
    }
    tablaUsuarios.put_item(Item=usuario)
    return respuesta(201, sin_password(usuario))


def iniciar_sesion(body):
    correo = (body.get("correo") or "").strip().lower()
    password = body.get("password") or ""
    if not correo or not password:
        return respuesta(400, {"error": "Ingresa tu correo y contraseña"})

    usuario = buscar_por_correo(correo)
    if not usuario or hash_password(password, usuario["passwordSal"]) != usuario["passwordHash"]:
        return respuesta(401, {"error": "Credenciales no coincidentes"})
    return respuesta(200, sin_password(usuario))


def obtener(usuario_id):
    usuario = tablaUsuarios.get_item(Key={"usuarioId": usuario_id}).get("Item")
    if not usuario:
        return respuesta(404, {"error": "Usuario no encontrado"})
    return respuesta(200, sin_password(usuario))


def actualizar_perfil(usuario_id, body):
    if not tablaUsuarios.get_item(Key={"usuarioId": usuario_id}).get("Item"):
        return respuesta(404, {"error": "Usuario no encontrado"})
    try:
        peso = float(body.get("peso"))
        altura = float(body.get("altura"))
        edad = int(body.get("edad"))
    except (TypeError, ValueError):
        return respuesta(400, {"error": "Peso, altura y edad deben ser números"})
    nivel = body.get("nivelActividad", "Sedentario")
    if peso <= 0 or altura <= 0 or edad <= 0:
        return respuesta(400, {"error": "Por favor ingresa valores numéricos válidos y positivos."})
    if nivel not in NIVELES:
        return respuesta(400, {"error": "Nivel de actividad inválido", "valores": list(NIVELES)})

    meta_agua, meta_kcal = calcular_plan(peso, altura, edad, nivel)
    resultado = tablaUsuarios.update_item(
        Key={"usuarioId": usuario_id},
        UpdateExpression="SET peso = :p, altura = :a, edad = :e, nivelActividad = :n, "
                         "metaAguaMl = :ma, metaKcal = :mk, fechaActualizacion = :f",
        ExpressionAttributeValues={
            ":p": Decimal(str(peso)), ":a": Decimal(str(altura)), ":e": edad, ":n": nivel,
            ":ma": meta_agua, ":mk": meta_kcal, ":f": get_timestamp()
        },
        ReturnValues="ALL_NEW"
    )
    return respuesta(200, sin_password(resultado["Attributes"]))


def eliminar(usuario_id):
    tablaUsuarios.delete_item(Key={"usuarioId": usuario_id})
    return respuesta(200, {"usuarioId": usuario_id}, "Usuario eliminado")


def lambda_handler(event, context):
    metodo, ruta = metodo_y_ruta(event)
    params = event.get("pathParameters") or {}

    if metodo == "OPTIONS":
        return respuesta(200, {})

    body = leer_body(event) if metodo in ("POST", "PUT") else {}
    if body is None:
        return respuesta(400, {"error": "El body no es un JSON válido"})

    try:
        if metodo == "POST" and ruta == "/usuarios":
            return registrar(body)
        if metodo == "POST" and ruta == "/usuarios/login":
            return iniciar_sesion(body)
        if metodo == "GET" and ruta == "/usuarios/{usuarioId}":
            return obtener(params["usuarioId"])
        if metodo == "PUT" and ruta == "/usuarios/{usuarioId}":
            return actualizar_perfil(params["usuarioId"], body)
        if metodo == "DELETE" and ruta == "/usuarios/{usuarioId}":
            return eliminar(params["usuarioId"])
        return respuesta(404, {"error": f"Ruta no soportada: {metodo} {ruta}"})
    except Exception as e:
        print("Error:", e)
        return respuesta(500, {"error": "Error interno del servidor"})
