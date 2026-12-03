# M12 — Diseño de la pantalla de cursos

## Contexto
`ui/screens/CursosScreen.kt` está hecha solo con componentes básicos de Material 3 (`Card`, `Text`, `Button`) y no usa la identidad visual del resto de la app, por lo que parece de otra aplicación. Referencias de estilo dentro del proyecto: `ComunidadScreen.kt` y `RecetaDetalleScreen.kt` (colores `Martini*` de `ui/theme/Color.kt`, tipografías de `ui/theme/Type.kt`).

El modelo `CursoGastronomico` (`model/GastronomiaModels.kt`) tiene campos que **ninguna pantalla usa**: `rating`, `reviewsCount`, `siglasBadge`, `colorBadgeHex`, `colorFondoCardHex`, `descuentoBadge`, `precioOriginal`, `descripcionDetallada`, `leccionesCount`. Además, los 7 cursos tienen el mismo rating (4,9) y reseñas (1.240) y 3 portadas son fotos de recetas reutilizadas.

## Qué hacer
1. Tarjeta del catálogo: portada, badge con siglas y color propio, chips de especialidad, estrellas + número de reseñas, nivel, duración y número de lecciones, badge "Gratis" / "Pro" / descuento con precio original tachado.
2. "Mis cursos en progreso" como carrusel horizontal con barra de progreso.
3. Detalle: usar `descripcionDetallada`, chef, nivel e insumo clave con jerarquía visual clara; lista de lecciones con ícono de estado (bloqueada / pendiente / completada).
4. Animaciones: progreso con `animateFloatAsState` y una animación breve al marcar una lección como completada.
5. Dar valores variados de rating y reseñas a cada curso en los datos (en `CursoRepositoryLocal` o en la semilla de ms-cursos si M11 ya está hecho).
6. Si hay imágenes propias disponibles, reemplazar las portadas reutilizadas; si no, anotarlo como pendiente.

## Criterios de aceptación
- Todos los campos listados arriba se usan en alguna parte de la pantalla.
- La pantalla usa los colores y tipografías del tema de la app (sin colores hardcodeados nuevos fuera de `ui/theme`).
- Funciona en modo claro y oscuro.

## Verificación
`./gradlew assembleDebug testDebugUnitTest` en verde. Capturas del catálogo, detalle y lección (modo claro y oscuro) guardadas en `docs/capturas/` y mencionadas en `PROGRESO.md`.
