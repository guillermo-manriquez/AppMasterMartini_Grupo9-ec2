# M14 — Certificados

## Contexto
Los certificados no existen en el código. Desde M13, un curso queda terminado en `ms-cursos` al aprobar su quiz (la inscripción tiene fecha de término).

## Qué hacer
1. **ms-cursos:** al terminar un curso, generar un certificado (código único verificable, usuario, nombre del usuario, curso, chef, horas, fecha). Endpoints `GET /api/certificados?usuarioId=` y `GET /api/certificados/{codigo}` (verificación pública). Migración Flyway nueva.
2. **App:** al terminar un curso, mostrar una pantalla de felicitación con animación y el certificado.
3. Sección "Mis certificados" en el perfil.
4. Exportar el certificado: generar un PDF con `android.graphics.pdf.PdfDocument` (con la marca Master Martini) y compartirlo con `Intent.ACTION_SEND` vía el `FileProvider` existente.

## Criterios de aceptación
- Terminar un curso crea exactamente un certificado (repetir no lo duplica).
- El código del certificado se puede verificar con el endpoint público.
- Pruebas de backend (creación, no duplicado, verificación 200/404) y de ViewModel (carga de certificados, error).

## Verificación
`mvn test` en ms-cursos y `./gradlew testDebugUnitTest` en verde. Prueba manual: terminar un curso, ver el certificado en el perfil y compartir el PDF.
