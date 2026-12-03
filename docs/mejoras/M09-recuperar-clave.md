# M09 — Recuperación de contraseña real

## Contexto
La pauta exige recuperación de contraseña como parte obligatoria. Hoy `LoginRegistroScreen.kt` solo muestra un diálogo informativo (`mostrarDialogoRecuperar`). No hay servidor de correo: según la decisión vigente en `PROGRESO.md`, el código se imprime en la consola del servidor.

## Qué hacer
**Backend (`ms-usuarios`):**
1. Migración Flyway nueva con tabla `codigo_recuperacion` (usuario, código de 6 dígitos, expiración, usado).
2. `POST /api/usuarios/recuperar` `{correo}` → genera el código (válido 15 minutos), lo imprime en el log y responde 202 siempre (aunque el correo no exista, para no revelar cuentas).
3. `POST /api/usuarios/restablecer` `{correo, codigo, nuevaClave}` → valida código vigente y no usado, guarda la clave con BCrypt, marca el código como usado. 400 si el código es inválido o expiró.

**App:**
4. Métodos en `UsuarioApiService` y `UsuarioRepository`, y lógica en `AuthViewModel` (o un `RecuperarClaveViewModel`).
5. Flujo en pantalla: pedir correo → pedir código y nueva clave (con las mismas reglas de clave de `ValidadorAuth`, si M03 está hecho) → mensaje de éxito y volver al login.

## Criterios de aceptación
- Backend: pruebas de código válido, expirado, ya usado, incorrecto y correo inexistente.
- App: pruebas del ViewModel para éxito y error de cada paso.
- README y colección Postman documentan el flujo y dónde ver el código.

## Verificación
`mvn test` en ms-usuarios y `./gradlew testDebugUnitTest` en verde. Prueba manual: recuperar la clave del usuario demo y entrar con la nueva.
