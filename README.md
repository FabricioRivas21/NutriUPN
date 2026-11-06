# NutriUPN

App Android (Kotlin + Jetpack Compose) de nutrición e hidratación para estudiantes de la UPN, alineada con el ODS 3.

## Arquitectura

Sigue la misma estructura que los ejemplos del curso:

```
com.upn.nutriupn
├── data
│   ├── local        Room: AppDatabase, dao, entity y datos de ejemplo
│   └── repository   Implementaciones de los repositorios
├── domain
│   ├── model        Modelos del dominio
│   ├── repository   Interfaces de los repositorios
│   └── usecase      Un caso de uso por operación
├── presentation
│   ├── common       Componentes compartidos y barra inferior
│   ├── event        Eventos de cada pantalla
│   ├── navigation   Rutas y NavHost
│   └── screens      Screen + State + ViewModel por pantalla
└── ui/theme         Tokens de nutriupn_campus_vitality/DESIGN.md
```

Navegación: Login → Onboarding → Inicio, con barra inferior (Inicio, Comidas, Guías, Perfil). Recordatorios se abre desde Perfil o desde la campana.

## Reparto del equipo

| Persona | Pantallas | Carpeta en `presentation/screens` |
|---|---|---|
| Fabricio | Login y estructura base (tema, navegación, datos) | `login` |
| Jair | Onboarding y Perfil | `onboarding`, `perfil` |
| Integrante 1 | Inicio | `inicio` |
| Integrante 2 | Comidas | `comidas` |
| Integrante 3 | Guías y Recordatorios | `guias`, `recordatorios` |

En esta base solo está hecho el Login. Las demás pantallas están en blanco, en su archivo `*Screen.kt`. Cada responsable crea lo que necesite para su pantalla: `ViewModel`, `State`, evento, modelo, tablas de Room, repositorio y casos de uso.

Cómo trabajar:

1. Crea tu rama desde la rama base del equipo: `git checkout -b feature/nombre-de-tu-pantalla`.
2. Trabaja en tu carpeta y agrega tus archivos en `data` y `domain`. Registra tu `ViewModel` en `AppContainer` y pásalo a tu pantalla en `AppNavigation`.
3. Si agregas o cambias una tabla, súmala en `AppDatabase` y sube su `version`.
4. Elimina los botones marcados como temporales al hacer la pantalla real.
5. Abre un pull request para que se revise antes de unirlo.

## Datos de ejemplo

Todavía no hay backend. La base local (Room) crea la cuenta de demostración la primera vez que se abre la app:

- Correo: `estudiante@upn.pe`
- Contraseña: `NutriUPN2026`

También puedes crear una cuenta nueva desde la pestaña **Registrarme**, con un correo `@upn.pe`. Recuperar contraseña y el acceso institucional solo muestran un aviso.

En desarrollo, subir la `version` de `AppDatabase` borra los datos locales y vuelve a crear la cuenta de demostración.

## Compilar

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
