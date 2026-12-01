# NutriUPN – Backend en AWS

Backend serverless de NutriUPN: **DynamoDB** (tablas) + **AWS Lambda en Python** (lógica) + **API Gateway** (endpoints).

```
App / Postman ──HTTP──▶ API Gateway ──▶ Lambda (Python) ──▶ DynamoDB
                         (endpoints)     (funUsuarios…)      (tablas)
```

| Carpeta | Contenido |
|---|---|
| `lambdas/` | Las 5 funciones Lambda (una por tabla) |
| `eventos-prueba/` | Eventos JSON para el botón **Test** de cada Lambda |
| `desplegar.sh` | Crea tablas, Lambdas y API de una sola vez desde CloudShell |
| `probar.sh` | Llama a los endpoints ya desplegados con curl |

---

## 1. Estructura de las tablas (DynamoDB)

Todas en modo **On-demand**. **PK** = clave de partición, **SK** = clave de ordenación.

### `usuarios`
| Atributo | Tipo | Clave | Descripción |
|---|---|---|---|
| `usuarioId` | String | **PK** | UUID generado al registrarse |
| `nombre` | String | | Nombre completo |
| `correo` | String | | Correo `@upn.pe` (único) |
| `passwordHash` | String | | SHA-256 de (sal + contraseña) |
| `passwordSal` | String | | Sal aleatoria de 16 bytes |
| `peso` | Number | | kg |
| `altura` | Number | | cm |
| `edad` | Number | | años |
| `nivelActividad` | String | | Sedentario, Ligero, Moderado o Activo |
| `metaAguaMl` | Number | | 35 ml × peso (2500 por defecto) |
| `metaKcal` | Number | | TMB × factor de actividad (mín. 1500) |
| `fechaCreacion` | String | | Fecha ISO 8601 |

### `comidas`
| Atributo | Tipo | Clave | Descripción |
|---|---|---|---|
| `usuarioId` | String | **PK** | Dueño de la comida |
| `comidaId` | String | **SK** | UUID de la comida |
| `tipo` | String | | DESAYUNO, ALMUERZO, CENA o SNACKS |
| `nombre` | String | | Ej. "Tazón de avena" |
| `detalle` | String | | Texto libre |
| `kcal`, `proteinasG`, `carbosG`, `grasasG` | Number | | Nutrientes |
| `fecha` | String | | `AAAA-MM-DD` (hora de Lima) |
| `hora` | String | | `HH:MM` |
| `fechaRegistro` | String | | Fecha ISO 8601 |

### `hidratacion`
| Atributo | Tipo | Clave | Descripción |
|---|---|---|---|
| `usuarioId` | String | **PK** | Usuario |
| `fecha` | String | **SK** | `AAAA-MM-DD`: un registro por día, así el contador se reinicia a las 00:00 |
| `consumoMl` | Number | | Agua tomada ese día (nunca pasa la meta) |
| `fechaActualizacion` | String | | Fecha ISO 8601 |

### `favoritos`
| Atributo | Tipo | Clave | Descripción |
|---|---|---|---|
| `usuarioId` | String | **PK** | Usuario |
| `guiaId` | String | **SK** | Id de la guía nutricional |
| `fechaGuardado` | String | | Fecha ISO 8601 |

### `preferencias`
| Atributo | Tipo | Clave | Descripción |
|---|---|---|---|
| `usuarioId` | String | **PK** | Usuario |
| `recordatorioAgua` | Boolean | | Alertas de agua activadas |
| `recordatorioComidas` | Boolean | | Alertas de comidas activadas |
| `horaInicio` / `horaFin` | String | | Rango `HH:MM` (ej. 08:00 a 20:00) |
| `frecuenciaHoras` | Number | | 1, 2 o 3 |
| `modoSilencioso` | Boolean | | Silenciar en clases |

---

## 2. Lambdas

| Lambda | Tabla(s) | Variables de entorno |
|---|---|---|
| `funUsuarios` | usuarios | `TABLE_NAME=usuarios` |
| `funComidas` | comidas | `TABLE_NAME=comidas` |
| `funHidratacion` | hidratacion (lee la meta de usuarios) | `TABLE_NAME=hidratacion`, `USUARIOS_TABLE=usuarios` |
| `funFavoritos` | favoritos | `TABLE_NAME=favoritos` |
| `funPreferencias` | preferencias | `TABLE_NAME=preferencias` |

Todas siguen la misma estructura: `lambda_handler` lee el **método** (`httpMethod`) y la **ruta** (`resource`) del evento de API Gateway y llama a la función que corresponde. Todas devuelven JSON con CORS habilitado.

### Formato de respuesta
Todas las respuestas tienen la misma forma, para leerlas en la app con un `ApiResponseDTO<T>`:

```json
{ "success": true, "message": "Operación exitosa", "data": { ... } }
```

Las listas vienen dentro de `data.items`:

```json
{ "success": true, "message": "Operación exitosa",
  "data": { "fecha": "2026-12-01", "totalKcal": 1100, "items": [ { "comidaId": "...", "tipo": "DESAYUNO" } ] } }
```

Si algo falla, `success` es `false`, `message` explica el error y `data` es `null`:

```json
{ "success": false, "message": "Comida no encontrada", "data": null }
```

---

## 3. Endpoints (API Gateway)

| Método | Ruta | Lambda | Body de ejemplo | Respuesta |
|---|---|---|---|---|
| POST | `/usuarios` | funUsuarios | `{"nombre","correo","password"}` | 201 usuario · 400 · 409 correo ya existe |
| POST | `/usuarios/login` | funUsuarios | `{"correo","password"}` | 200 usuario · 401 |
| GET | `/usuarios/{usuarioId}` | funUsuarios | — | 200 · 404 |
| PUT | `/usuarios/{usuarioId}` | funUsuarios | `{"peso":70,"altura":170,"edad":25,"nivelActividad":"Sedentario"}` | 200 con metas recalculadas |
| DELETE | `/usuarios/{usuarioId}` | funUsuarios | — | 200 |
| GET | `/usuarios/{usuarioId}/comidas?fecha=AAAA-MM-DD` | funComidas | — | 200 comidas del día + totalKcal |
| POST | `/usuarios/{usuarioId}/comidas` | funComidas | `{"tipo":"DESAYUNO","nombre":"Avena","kcal":420}` | 201 |
| PUT | `/usuarios/{usuarioId}/comidas/{comidaId}` | funComidas | `{"kcal":450}` | 200 · 404 |
| DELETE | `/usuarios/{usuarioId}/comidas/{comidaId}` | funComidas | — | 200 · 404 |
| GET | `/usuarios/{usuarioId}/hidratacion?fecha=AAAA-MM-DD` | funHidratacion | — | 200 consumo, meta, porcentaje |
| POST | `/usuarios/{usuarioId}/hidratacion` | funHidratacion | `{"ml":250}` | 200 (+ "La meta diaria ha sido alcanzada") |
| GET | `/usuarios/{usuarioId}/favoritos` | funFavoritos | — | 200 |
| POST | `/usuarios/{usuarioId}/favoritos` | funFavoritos | `{"guiaId":"2"}` | 201 |
| DELETE | `/usuarios/{usuarioId}/favoritos/{guiaId}` | funFavoritos | — | 200 · 404 |
| GET | `/usuarios/{usuarioId}/preferencias` | funPreferencias | — | 200 (valores por defecto si no hay) |
| PUT | `/usuarios/{usuarioId}/preferencias` | funPreferencias | `{"frecuenciaHoras":2,"horaInicio":"08:00"}` | 200 · 400 |

---

## 4. Despliegue (AWS Academy – Learner Lab)

Antes de empezar: en el Learner Lab haz clic en **Start Lab**, espera a que el círculo esté en verde y entra con **AWS**. Trabaja en la región **us-east-1 (Norte de Virginia)**.

### Opción rápida: CloudShell
1. En la consola, abre **CloudShell** (abajo a la izquierda).
2. **Acciones → Cargar archivo** y sube la carpeta `aws` comprimida en `aws.zip`.
3. Ejecuta:
   ```bash
   unzip -o aws.zip && cd aws
   bash desplegar.sh
   ```
   Para usar nombres con tu código (ej. `usuarios23858`, `funUsuarios23858`): `SUFIJO=23858 bash desplegar.sh`.
4. Al final imprime la **URL base**. Pruébala con `bash probar.sh`.

El script se puede volver a correr: si algo ya existe, lo reutiliza y actualiza el código de las Lambdas.

Después, copia esa URL (con `/` al final) en `BASE_URL` de `app/src/main/java/com/upn/nutriupn/di/NetworkModule.kt` para que la pantalla de Comidas la use.

### Opción manual (consola)

#### Paso 1: crear las 5 tablas
1. Entra a **DynamoDB → Tablas → Crear tabla**.
2. Crea cada tabla con estas claves (todas **String**):

   | Tabla | Clave de partición | Clave de ordenación |
   |---|---|---|
   | `usuarios` | `usuarioId` | — |
   | `comidas` | `usuarioId` | `comidaId` |
   | `hidratacion` | `usuarioId` | `fecha` |
   | `favoritos` | `usuarioId` | `guiaId` |
   | `preferencias` | `usuarioId` | — |
3. En **Configuración de la tabla**, elige **Personalizar** → **Bajo demanda** (On-demand). Luego **Crear tabla**.

#### Paso 2: crear las 5 Lambdas
Para **cada** archivo de `lambdas/`:
1. **Lambda → Crear función → Crear desde cero**.
2. **Nombre:** igual que el archivo, sin `.py` (ej. `funUsuarios`). **Tiempo de ejecución:** Python 3.12 (o el más nuevo).
3. **Permisos → Cambiar el rol de ejecución predeterminado → Usar un rol existente → `LabRole`.** El Learner Lab no deja crear roles nuevos.
4. **Crear función.**
5. En **Código**, borra el contenido de `lambda_function.py`, pega el del archivo y dale a **Deploy**.
6. **Configuración → Variables de entorno → Editar**: agrega `TABLE_NAME` (y `USUARIOS_TABLE` en funHidratacion), según la tabla de la sección 2.
7. **Probar:** crea un evento de prueba pegando un JSON de `eventos-prueba/` y dale a **Test**. Primero registra un usuario, copia su `usuarioId` y reemplaza `REEMPLAZA_CON_TU_usuarioId` en los demás eventos.

#### Paso 3: crear los endpoints (API Gateway)
1. **API Gateway → Crear API → API REST → Crear**. Nombre: `NutriUPN-API`.
2. Crea los **recursos** (botón **Crear recurso**), uno dentro de otro:
   ```
   /usuarios
   /usuarios/login
   /usuarios/{usuarioId}
   /usuarios/{usuarioId}/comidas
   /usuarios/{usuarioId}/comidas/{comidaId}
   /usuarios/{usuarioId}/hidratacion
   /usuarios/{usuarioId}/favoritos
   /usuarios/{usuarioId}/favoritos/{guiaId}
   /usuarios/{usuarioId}/preferencias
   ```
   Marca **CORS** al crear cada recurso.
3. En cada recurso, **Crear método** según la tabla de la sección 3:
   - **Tipo de integración:** Función de Lambda.
   - **Integración de proxy de Lambda: activada** (obligatorio: así la Lambda recibe `httpMethod`, `resource` y `pathParameters`).
   - Elige la Lambda que corresponde.
4. **Implementar API → Nueva etapa →** nombre `dev`.
5. Copia la **URL de invocación**. Tiene esta forma: `https://xxxx.execute-api.us-east-1.amazonaws.com/dev`.

#### Paso 4: probar con Postman (o curl)
```bash
API=https://xxxx.execute-api.us-east-1.amazonaws.com/dev

# Registrar
curl -X POST $API/usuarios -H "Content-Type: application/json" \
  -d '{"nombre":"Fabricio Rivas","correo":"estudiante@upn.pe","password":"NutriUPN2026"}'

# Iniciar sesión (copia el usuarioId de la respuesta)
curl -X POST $API/usuarios/login -H "Content-Type: application/json" \
  -d '{"correo":"estudiante@upn.pe","password":"NutriUPN2026"}'

# Sumar 250 ml de agua
curl -X POST $API/usuarios/<usuarioId>/hidratacion -H "Content-Type: application/json" -d '{"ml":250}'

# Ver las comidas de hoy
curl $API/usuarios/<usuarioId>/comidas
```

---

## 5. Notas
- **Seguridad:** las contraseñas se guardan con el mismo cifrado que la app (SHA-256 + sal); la respuesta nunca devuelve el hash.
- **Login:** busca el correo con un `scan`. Con muchos usuarios convendría un índice secundario (GSI) sobre `correo`.
- **Learner Lab:** al terminar la sesión, las tablas y Lambdas se mantienen, pero conviene hacer **End Lab** para no gastar el presupuesto.
- **Recuperar contraseña:** queda como siguiente paso con **AWS Cognito** o **SES** (envío de correo).

## 6. Pruebas automáticas (opcional)
`pruebas/test_lambdas.py` prueba las 5 Lambdas contra un DynamoDB simulado (sin usar AWS):
```bash
pip install boto3 "moto[dynamodb]"
python aws/pruebas/test_lambdas.py
```
Cubre 33 casos (y revisa que todas las respuestas tengan `success`, `message` y `data`): registro, login, metas, comidas por fecha, tope de agua y reinicio diario, favoritos y preferencias.
