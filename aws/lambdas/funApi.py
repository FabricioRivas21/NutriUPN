import json
import os
from datetime import datetime, timezone, timedelta
import boto3


dynamodb = boto3.resource('dynamodb')
TABLAS = {
    "usuarios": os.environ.get("USUARIOS_TABLE", "usuarios"),
    "comidas": os.environ.get("COMIDAS_TABLE", "comidas"),
    "hidratacion": os.environ.get("HIDRATACION_TABLE", "hidratacion"),
    "favoritos": os.environ.get("FAVORITOS_TABLE", "favoritos"),
    "preferencias": os.environ.get("PREFERENCIAS_TABLE", "preferencias"),
}
CLAVES = {
    "usuarios": "usuarioId",
    "comidas": "usuarioId + comidaId",
    "hidratacion": "usuarioId + fecha",
    "favoritos": "usuarioId + guiaId",
    "preferencias": "usuarioId",
}
HORA_LIMA = timezone(timedelta(hours=-5))

ENDPOINTS = [
    ("POST", "/usuarios", "funUsuarios", "Registrar un usuario"),
    ("POST", "/usuarios/login", "funUsuarios", "Iniciar sesión"),
    ("GET", "/usuarios/{usuarioId}", "funUsuarios", "Obtener un usuario"),
    ("PUT", "/usuarios/{usuarioId}", "funUsuarios", "Actualizar el perfil"),
    ("DELETE", "/usuarios/{usuarioId}", "funUsuarios", "Eliminar un usuario"),
    ("GET", "/usuarios/{usuarioId}/comidas", "funComidas", "Listar las comidas del día"),
    ("POST", "/usuarios/{usuarioId}/comidas", "funComidas", "Registrar una comida"),
    ("PUT", "/usuarios/{usuarioId}/comidas/{comidaId}", "funComidas", "Editar una comida"),
    ("DELETE", "/usuarios/{usuarioId}/comidas/{comidaId}", "funComidas", "Eliminar una comida"),
    ("GET", "/usuarios/{usuarioId}/hidratacion", "funHidratacion", "Consumo de agua del día"),
    ("POST", "/usuarios/{usuarioId}/hidratacion", "funHidratacion", "Sumar agua"),
    ("GET", "/usuarios/{usuarioId}/favoritos", "funFavoritos", "Listar guías favoritas"),
    ("POST", "/usuarios/{usuarioId}/favoritos", "funFavoritos", "Agregar una guía a favoritos"),
    ("DELETE", "/usuarios/{usuarioId}/favoritos/{guiaId}", "funFavoritos", "Quitar una guía de favoritos"),
    ("GET", "/usuarios/{usuarioId}/preferencias", "funPreferencias", "Ver preferencias de recordatorios"),
    ("PUT", "/usuarios/{usuarioId}/preferencias", "funPreferencias", "Guardar preferencias de recordatorios"),
]


def contar(nombre_tabla):
    tabla = dynamodb.Table(nombre_tabla)
    total = 0
    argumentos = {"Select": "COUNT"}
    while True:
        resultado = tabla.scan(**argumentos)
        total += resultado.get("Count", 0)
        if "LastEvaluatedKey" not in resultado:
            return total
        argumentos["ExclusiveStartKey"] = resultado["LastEvaluatedKey"]


def resumen():
    tablas = []
    for nombre, tabla in TABLAS.items():
        try:
            registros = contar(tabla)
        except Exception as e:
            print("Error:", e)
            registros = None
        tablas.append({"nombre": tabla, "clave": CLAVES[nombre], "registros": registros})
    return {
        "api": "apiNutriUPN",
        "proyecto": "NutriUPN - Grupo 6 - Desarrollo de Aplicaciones Móviles 2026-2",
        "actualizado": datetime.now(HORA_LIMA).strftime("%d/%m/%Y %H:%M"),
        "tablas": tablas,
        "endpoints": [{"metodo": m, "ruta": r, "lambda": l, "descripcion": d} for m, r, l, d in ENDPOINTS],
    }


def pagina(datos):
    colores = {"GET": "#2E7D5B", "POST": "#2B7BB9", "PUT": "#B07800", "DELETE": "#C0392B"}
    filas_tablas = "".join(
        f"<tr><td><b>{t['nombre']}</b></td><td>{t['clave']}</td>"
        f"<td class='num'>{t['registros'] if t['registros'] is not None else '-'}</td></tr>"
        for t in datos["tablas"]
    )
    filas_endpoints = "".join(
        f"<tr><td><span class='metodo' style='background:{colores[e['metodo']]}'>{e['metodo']}</span></td>"
        f"<td><code>{e['ruta']}</code></td><td>{e['lambda']}</td><td>{e['descripcion']}</td></tr>"
        for e in datos["endpoints"]
    )
    return f"""<!doctype html>
<html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>apiNutriUPN</title>
<style>
body{{font-family:Arial,Helvetica,sans-serif;margin:0;background:#f3f3f1;color:#1b1b1b}}
header{{background:#1b1b1b;color:#fff;padding:28px 24px}}
header h1{{margin:0;font-size:30px}} header h1 span{{color:#FDB913}}
header p{{margin:6px 0 0;color:#ccc}}
main{{max-width:1000px;margin:0 auto;padding:24px 16px}}
h2{{font-size:20px;margin:28px 0 12px}}
.tarjeta{{background:#fff;border-radius:12px;padding:8px 16px;overflow-x:auto;box-shadow:0 1px 3px rgba(0,0,0,.08)}}
table{{width:100%;border-collapse:collapse;font-size:14px}}
th,td{{text-align:left;padding:10px 8px;border-bottom:1px solid #eee}}
th{{color:#7A5A00;font-size:13px;text-transform:uppercase}}
tr:last-child td{{border-bottom:none}}
.num{{font-weight:bold;font-size:18px;color:#7A5A00}}
.metodo{{color:#fff;font-weight:bold;font-size:12px;padding:3px 8px;border-radius:6px}}
code{{font-size:13px}}
.resumen{{display:flex;gap:12px;flex-wrap:wrap}}
.dato{{background:#fff;border-radius:12px;padding:14px 18px;flex:1;min-width:140px;box-shadow:0 1px 3px rgba(0,0,0,.08)}}
.dato b{{display:block;font-size:30px;color:#7A5A00}}
footer{{color:#8a8a8a;font-size:12px;text-align:center;padding:24px}}
</style></head><body>
<header><h1>Nutri<span>UPN</span> · API</h1><p>{datos['proyecto']}</p></header>
<main>
<div class="resumen">
<div class="dato"><b>{len(datos['tablas'])}</b>tablas en DynamoDB</div>
<div class="dato"><b>5</b>funciones Lambda</div>
<div class="dato"><b>{len(datos['endpoints'])}</b>endpoints</div>
</div>
<h2>Tablas en DynamoDB</h2>
<div class="tarjeta"><table><tr><th>Tabla</th><th>Clave</th><th>Registros</th></tr>{filas_tablas}</table></div>
<h2>Endpoints (HTTP API)</h2>
<div class="tarjeta"><table><tr><th>Método</th><th>Ruta</th><th>Lambda</th><th>Descripción</th></tr>{filas_endpoints}</table></div>
<p>Todas las respuestas usan el formato <code>{{"success": true, "message": "...", "data": {{...}}}}</code>. Versión JSON de esta página: <a href="?formato=json">?formato=json</a></p>
</main>
<footer>Actualizado: {datos['actualizado']} (hora de Lima)</footer>
</body></html>"""


def lambda_handler(event, context):
    query = event.get("queryStringParameters") or {}
    datos = resumen()
    if query.get("formato") == "json":
        return {
            "statusCode": 200,
            "headers": {"Content-Type": "application/json", "Access-Control-Allow-Origin": "*"},
            "body": json.dumps({"success": True, "message": "Operación exitosa", "data": datos}, ensure_ascii=False),
        }
    return {
        "statusCode": 200,
        "headers": {"Content-Type": "text/html; charset=utf-8"},
        "body": pagina(datos),
    }
