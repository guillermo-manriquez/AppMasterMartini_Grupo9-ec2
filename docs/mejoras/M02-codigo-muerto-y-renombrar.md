# M02 — Código muerto y renombrar la pantalla de cursos

## Contexto
- Queda código del ejercicio "Guía 11": `navigation/AppNavigation.kt` (un NavHost propio que nadie usa), `ui/screens/RegistroScreen.kt` (envoltorio de `LoginRegistroScreen`), y posiblemente `ResumenScreen` / `UsuarioViewModel` / `Screen.Resumen`.
- La pantalla de cursos se llama `PantallaAnimaciones` (`ui/screens/PantallaAnimaciones.kt`) y su ruta `Screen.Animaciones` (`"animaciones_page"`), herencia de una guía de animaciones.

## Qué hacer
1. Para cada candidato, buscar sus usos (`grep -rn`) incluyendo navegación (`navigate(Screen.X`) y pruebas. Borrar lo que no se alcanza desde la navegación real de `MainActivity`; lo que sí se usa, se queda. Anotar en `PROGRESO.md` qué se borró y qué se conservó y por qué.
2. Renombrar `PantallaAnimaciones` → `CursosScreen` (archivo `ui/screens/CursosScreen.kt`) y `Screen.Animaciones` → `Screen.Cursos` con ruta `"cursos_page"`. Actualizar `MainActivity`, `FloatingBottomBar` y cualquier otra referencia.

## Criterios de aceptación
- `grep -rn "PantallaAnimaciones\|Screen.Animaciones\|AppNavigation" app/src` no devuelve resultados.
- Ningún archivo eliminado tenía usos alcanzables.
- La app compila y la pestaña "Aprende" sigue abriendo los cursos.

## Verificación
`./gradlew assembleDebug testDebugUnitTest` en verde.
