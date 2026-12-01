import importlib, json, os, sys
os.environ.update(AWS_DEFAULT_REGION="us-east-1", AWS_ACCESS_KEY_ID="x", AWS_SECRET_ACCESS_KEY="x")
from moto import mock_aws

LAMBDAS = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "lambdas")
sys.path.insert(0, LAMBDAS)

TABLAS = {
    "usuarios": [("usuarioId", "S")],
    "comidas": [("usuarioId", "S"), ("comidaId", "S")],
    "hidratacion": [("usuarioId", "S"), ("fecha", "S")],
    "favoritos": [("usuarioId", "S"), ("guiaId", "S")],
    "preferencias": [("usuarioId", "S")],
}


def ev(metodo, recurso, params=None, body=None, query=None):
    return {"httpMethod": metodo, "resource": recurso, "pathParameters": params,
            "queryStringParameters": query, "body": json.dumps(body) if body is not None else None}


def call(mod, *a, **k):
    r = mod.lambda_handler(ev(*a, **k), None)
    b = json.loads(r["body"])
    assert "success" in b and "message" in b and "data" in b, b
    if b["success"]:
        datos = dict(b["data"]) if isinstance(b["data"], dict) else {"valor": b["data"]}
        datos["mensaje"] = b["message"]
        return r["statusCode"], datos
    return r["statusCode"], b


fallos = 0
def check(nombre, cond, extra=""):
    global fallos
    print(("OK   " if cond else "FAIL ") + nombre, extra if not cond else "")
    fallos += (not cond)


with mock_aws():
    import boto3
    ddb = boto3.client("dynamodb")
    for nombre, claves in TABLAS.items():
        ddb.create_table(TableName=nombre, BillingMode="PAY_PER_REQUEST",
                         AttributeDefinitions=[{"AttributeName": n, "AttributeType": t} for n, t in claves],
                         KeySchema=[{"AttributeName": n, "KeyType": "HASH" if i == 0 else "RANGE"} for i, (n, t) in enumerate(claves)])
    U = importlib.import_module("funUsuarios")
    C = importlib.import_module("funComidas")
    H = importlib.import_module("funHidratacion")
    F = importlib.import_module("funFavoritos")
    P = importlib.import_module("funPreferencias")

    # Usuarios
    s, b = call(U, "POST", "/usuarios", body={"nombre": "Fabricio Rivas", "correo": "N00123456@upn.pe", "password": "NutriUPN2026"})
    check("registro 201", s == 201 and "passwordHash" not in b, b); uid = b.get("usuarioId")
    s, b = call(U, "POST", "/usuarios", body={"nombre": "X", "correo": "n00123456@upn.pe", "password": "NutriUPN2026"})
    check("registro duplicado 409", s == 409, b)
    s, b = call(U, "POST", "/usuarios", body={"nombre": "", "correo": "a@gmail.com", "password": "123"})
    check("registro invalido 400 con 3 errores", s == 400 and len(b["detalle"]) == 3, b)
    s, b = call(U, "POST", "/usuarios/login", body={"correo": "N00123456@UPN.PE", "password": "NutriUPN2026"})
    check("login ok 200", s == 200 and b["usuarioId"] == uid, b)
    s, b = call(U, "POST", "/usuarios/login", body={"correo": "n00123456@upn.pe", "password": "mala1234"})
    check("login malo 401", s == 401, b)
    s, b = call(U, "PUT", "/usuarios/{usuarioId}", {"usuarioId": uid}, {"peso": 70, "altura": 170, "edad": 25, "nivelActividad": "Sedentario"})
    check("perfil metas 2450 / 1806", s == 200 and b["metaAguaMl"] == 2450 and b["metaKcal"] == 1806, b)
    s, b = call(U, "PUT", "/usuarios/{usuarioId}", {"usuarioId": uid}, {"peso": -1, "altura": 170, "edad": 25})
    check("perfil negativo 400", s == 400, b)
    s, b = call(U, "GET", "/usuarios/{usuarioId}", {"usuarioId": uid})
    check("get usuario 200", s == 200 and b["peso"] == 70, b)
    s, b = call(U, "GET", "/usuarios/{usuarioId}", {"usuarioId": "nope"})
    check("get usuario 404", s == 404, b)

    # Comidas
    s, b = call(C, "POST", "/usuarios/{usuarioId}/comidas", {"usuarioId": uid}, {"tipo": "desayuno", "nombre": "Avena con platano", "kcal": 420, "proteinasG": 14})
    check("comida 201", s == 201 and b["tipo"] == "DESAYUNO" and b["kcal"] == 420, b); cid = b.get("comidaId")
    call(C, "POST", "/usuarios/{usuarioId}/comidas", {"usuarioId": uid}, {"tipo": "ALMUERZO", "nombre": "Pollo", "kcal": 680})
    call(C, "POST", "/usuarios/{usuarioId}/comidas", {"usuarioId": uid}, {"tipo": "CENA", "nombre": "Ayer", "kcal": 300, "fecha": "2020-01-01", "hora": "19:30"})
    s, b = call(C, "GET", "/usuarios/{usuarioId}/comidas", {"usuarioId": uid})
    check("listar hoy = 2 comidas, 1100 kcal", s == 200 and len(b["items"]) == 2 and b["totalKcal"] == 1100, b)
    s, b = call(C, "GET", "/usuarios/{usuarioId}/comidas", {"usuarioId": uid}, query={"fecha": "2020-01-01"})
    check("listar otra fecha = 1", s == 200 and len(b["items"]) == 1, b)
    s, b = call(C, "POST", "/usuarios/{usuarioId}/comidas", {"usuarioId": uid}, {"tipo": "BRUNCH", "nombre": "x"})
    check("tipo invalido 400", s == 400, b)
    s, b = call(C, "PUT", "/usuarios/{usuarioId}/comidas/{comidaId}", {"usuarioId": uid, "comidaId": cid}, {"kcal": 450, "nombre": "Avena"})
    check("actualizar comida", s == 200 and b["kcal"] == 450 and b["nombre"] == "Avena", b)
    s, b = call(C, "DELETE", "/usuarios/{usuarioId}/comidas/{comidaId}", {"usuarioId": uid, "comidaId": cid})
    check("eliminar comida", s == 200, b)
    s, b = call(C, "DELETE", "/usuarios/{usuarioId}/comidas/{comidaId}", {"usuarioId": uid, "comidaId": cid})
    check("eliminar de nuevo 404", s == 404, b)

    # Hidratacion
    s, b = call(H, "GET", "/usuarios/{usuarioId}/hidratacion", {"usuarioId": uid})
    check("agua inicial 0 de 2450", s == 200 and b["consumoMl"] == 0 and b["metaAguaMl"] == 2450, b)
    for _ in range(4):
        s, b = call(H, "POST", "/usuarios/{usuarioId}/hidratacion", {"usuarioId": uid}, {"ml": 500})
    check("agua 2000", b["consumoMl"] == 2000 and not b["metaAlcanzada"], b)
    s, b = call(H, "POST", "/usuarios/{usuarioId}/hidratacion", {"usuarioId": uid}, {"ml": 500})
    check("agua tope en meta + mensaje", b["consumoMl"] == 2450 and b["metaAlcanzada"] and b["mensaje"] == "La meta diaria ha sido alcanzada", b)
    s, b = call(H, "POST", "/usuarios/{usuarioId}/hidratacion", {"usuarioId": uid}, {"ml": 250})
    check("agua ya alcanzada no suma", b["consumoMl"] == 2450 and b["mensaje"] == "La meta diaria ha sido alcanzada", b)
    s, b = call(H, "POST", "/usuarios/{usuarioId}/hidratacion", {"usuarioId": uid}, {"ml": 0})
    check("agua 0 -> 400", s == 400, b)
    s, b = call(H, "GET", "/usuarios/{usuarioId}/hidratacion", {"usuarioId": uid}, query={"fecha": "2020-01-01"})
    check("otro dia = 0 (reinicio diario)", b["consumoMl"] == 0, b)

    # Favoritos
    call(F, "POST", "/usuarios/{usuarioId}/favoritos", {"usuarioId": uid}, {"guiaId": 2})
    s, b = call(F, "POST", "/usuarios/{usuarioId}/favoritos", {"usuarioId": uid}, {"guiaId": "3"})
    check("favorito 201", s == 201, b)
    s, b = call(F, "GET", "/usuarios/{usuarioId}/favoritos", {"usuarioId": uid})
    check("listar favoritos 2", b["total"] == 2, b)
    s, b = call(F, "DELETE", "/usuarios/{usuarioId}/favoritos/{guiaId}", {"usuarioId": uid, "guiaId": "2"})
    check("quitar favorito", s == 200, b)

    # Preferencias
    s, b = call(P, "GET", "/usuarios/{usuarioId}/preferencias", {"usuarioId": uid})
    check("preferencias por defecto", s == 200 and b["frecuenciaHoras"] == 2, b)
    s, b = call(P, "PUT", "/usuarios/{usuarioId}/preferencias", {"usuarioId": uid}, {"frecuenciaHoras": 3, "recordatorioComidas": False, "horaInicio": "07:00"})
    check("guardar preferencias", s == 200 and b["frecuenciaHoras"] == 3 and b["recordatorioComidas"] is False, b)
    s, b = call(P, "PUT", "/usuarios/{usuarioId}/preferencias", {"usuarioId": uid}, {"horaInicio": "21:00"})
    check("inicio >= fin -> 400", s == 400, b)
    s, b = call(P, "GET", "/usuarios/{usuarioId}/preferencias", {"usuarioId": uid})
    check("persisten", b["frecuenciaHoras"] == 3 and b["horaInicio"] == "07:00", b)

    # Varios
    s, b = call(U, "GET", "/otra", {})
    check("ruta desconocida 404", s == 404, b)
    r = U.lambda_handler({"httpMethod": "POST", "resource": "/usuarios", "body": "{malo"}, None)
    check("json malo 400", r["statusCode"] == 400)
    r = H.lambda_handler({"routeKey": "GET /usuarios/{usuarioId}/hidratacion", "pathParameters": {"usuarioId": uid}}, None)
    check("formato HTTP API v2", r["statusCode"] == 200)
    s, b = call(U, "DELETE", "/usuarios/{usuarioId}", {"usuarioId": uid})
    check("eliminar usuario", s == 200, b)

print("\nFALLOS:", fallos)
sys.exit(1 if fallos else 0)
