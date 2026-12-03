# M13 — Cursos: contenido, módulos y quiz

## Contexto
De las 38 lecciones, ninguna tiene video y solo 6 tienen texto; las demás muestran "El material de esta lección aún está en preparación." No hay módulos, ejercicios ni cierre. Los datos de cursos viven en la semilla de `ms-cursos` (M10/M11). Hay videos disponibles en `app/src/main/res/raw/` (`video_don_saco_roto_1.mp4`, `video_don_saco_roto_2.mp4`) y un reproductor listo (`ui/components/MartiniVideoPlayer.kt`).

## Qué hacer
1. **Contenido:** texto real en las 38 lecciones (objetivo, materiales/insumos Martini, pasos, errores comunes), escrito con conocimiento de pastelería coherente con cada curso. Al menos un video por curso (reutilizar los de `res/raw` donde tenga sentido, o una URL).
2. **Módulos:** agrupar las lecciones de cada curso en 2–3 módulos (modelo, semilla de ms-cursos con migración nueva, DTOs y pantalla).
3. **Quiz:** 3–5 preguntas de opción múltiple al final de cada curso; el curso solo se marca terminado al aprobar (≥ 60%). La lógica de corrección vive en un validador o en el ViewModel, no en la pantalla.
4. Botón "Marcar como completada" solo habilitado después de abrir el contenido (o reproducir el video).

## Criterios de aceptación
- Ninguna lección muestra el texto "en preparación".
- Cada curso tiene módulos y un quiz; aprobar el quiz marca el curso como terminado en el servidor.
- Pruebas de la corrección del quiz (aprobado, reprobado, límite exacto) y del endpoint/migración nuevos.

## Verificación
`mvn test` en ms-cursos y `./gradlew testDebugUnitTest` en verde. Prueba manual completando un curso entero.
