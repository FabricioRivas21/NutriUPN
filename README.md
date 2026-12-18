# NutriUPN

App Android de nutrición e hidratación para estudiantes universitarios. Calcula una meta diaria de calorías y agua según el peso, la altura, la edad y el nivel de actividad de cada estudiante, y le permite registrar sus comidas y el agua que toma. Está alineada con el ODS 3 (salud y bienestar).

> Proyecto del curso Desarrollo de Aplicaciones Móviles (UPN, 2026-2), hecho en un equipo de 5.

## Capturas

| Inicio | Comidas | Guías |
|---|---|---|
| <img src="docs/capturas/3_inicio.jpg" width="240"> | <img src="docs/capturas/4_comidas.jpg" width="240"> | <img src="docs/capturas/5_guias.jpg" width="240"> |

| Perfil | Editar perfil | Recordatorios |
|---|---|---|
| <img src="docs/capturas/1_perfil.jpg" width="240"> | <img src="docs/capturas/2_editar_perfil.jpg" width="240"> | <img src="docs/capturas/6_recordatorios.jpg" width="240"> |

## Funcionalidades

- **Login y registro** con correo institucional `@upn.pe` y contraseñas guardadas con hash y sal.
- **Onboarding:** el estudiante ingresa sus datos y la app calcula su plan diario (kcal, agua y macronutrientes) con la fórmula de Mifflin-St Jeor y un factor de actividad.
- **Inicio:** resumen del día con el avance de calorías e hidratación.
- **Comidas:** registro de desayuno, almuerzo, cena y snacks con sus nutrientes.
- **Guías:** guías nutricionales, con opción de guardarlas en favoritos.
- **Recordatorios:** alertas de agua y comidas por rango de horas y frecuencia.
- **Perfil:** datos del estudiante, plan actual, favoritos y cierre de sesión.

## Mi participación

Coordiné al equipo y el repositorio, y desarrollé:

- La **estructura base** de la app: tema, navegación, contenedor de dependencias y capa de datos con Room.
- La pantalla de **Login y registro**, que redirige a Onboarding o a Inicio según si el perfil está completo.
- El **backend en AWS**: 5 funciones Lambda en Python, tablas en DynamoDB y la HTTP API, con un script que despliega todo desde CloudShell.
- El **rediseño de Onboarding y Perfil**, con el cálculo del plan nutricional en tiempo real.

## Tecnologías

| Capa | Stack |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3 |
| Arquitectura | MVVM + Clean Architecture (data, domain, presentation), un caso de uso por operación |
| Datos locales | Room |
| Red | Retrofit + Gson |
| Inyección de dependencias | Hilt y un `AppContainer` propio |
| Backend | AWS Lambda (Python), Amazon DynamoDB, API Gateway (HTTP API) |

## Arquitectura

```
com.upn.nutriupn
├── data
│   ├── local        Room: base de datos, DAOs, entidades y datos iniciales
│   ├── remote       Retrofit: API y DTOs
│   └── repository   Implementaciones de los repositorios
├── domain
│   ├── model        Modelos del dominio
│   ├── repository   Interfaces de los repositorios
│   └── usecase      Casos de uso (iniciar sesión, calcular plan, registrar comida…)
├── presentation
│   ├── navigation   Rutas y NavHost
│   └── screens      Screen + State + ViewModel por pantalla
└── ui/theme         Colores, tipografía y tema
```

El backend está en [`aws/`](aws/README.md): estructura de las tablas, endpoints, eventos de prueba y scripts de despliegue.

## Cómo probarla

Requisitos: Android Studio y un emulador o celular con Android 7.0 (API 24) o superior.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

La primera vez que se abre, la app crea una cuenta de demostración:

- Correo: `estudiante@upn.pe`
- Contraseña: `NutriUPN2026`

También puedes crear una cuenta nueva desde **Registrarme** con un correo `@upn.pe`.
