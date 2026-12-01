#!/bin/bash
# Prueba rápida de la API ya desplegada. Uso: bash probar.sh
cd "$(dirname "$0")"
API=${API:-$(cat url-api.txt)}
CORREO="prueba$RANDOM@upn.pe"
JSON="Content-Type: application/json"

echo "== Registrar"
curl -s -X POST "$API/usuarios" -H "$JSON" \
  -d "{\"nombre\":\"Usuario Prueba\",\"correo\":\"$CORREO\",\"password\":\"NutriUPN2026\"}"; echo

echo "== Login"
LOGIN=$(curl -s -X POST "$API/usuarios/login" -H "$JSON" \
  -d "{\"correo\":\"$CORREO\",\"password\":\"NutriUPN2026\"}")
echo "$LOGIN"
ID=$(echo "$LOGIN" | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['usuarioId'])")

echo "== Perfil"
curl -s -X PUT "$API/usuarios/$ID" -H "$JSON" \
  -d '{"peso":70,"altura":170,"edad":20,"nivelActividad":"Moderado"}'; echo

echo "== Registrar comida"
curl -s -X POST "$API/usuarios/$ID/comidas" -H "$JSON" \
  -d '{"tipo":"DESAYUNO","nombre":"Avena con fruta","kcal":420,"proteinasG":12}'; echo

echo "== Comidas de hoy"
curl -s "$API/usuarios/$ID/comidas"; echo

echo "== Agua +250 ml"
curl -s -X POST "$API/usuarios/$ID/hidratacion" -H "$JSON" -d '{"ml":250}'; echo

echo "== Favorito"
curl -s -X POST "$API/usuarios/$ID/favoritos" -H "$JSON" -d '{"guiaId":"1"}'; echo
curl -s "$API/usuarios/$ID/favoritos"; echo

echo "== Preferencias"
curl -s "$API/usuarios/$ID/preferencias"; echo
