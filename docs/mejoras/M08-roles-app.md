# M08 — Roles en la app

## Contexto
M07 agregó el campo `rol` en ms-usuarios y lo devuelve en el login. Ahora la app debe comportarse distinto según el rol. Roles y privilegios: `docs/PROGRESO.md` → "Decisiones vigentes". Hoy existe un modo invitado (`entrarComoInvitado` en `MainViewModel` o en el ViewModel al que se movió en M06).

## Qué hacer
1. Agregar `rol` a `UsuarioDto` (`data/remote/dto/Dtos.kt`) y guardarlo en DataStore junto a la sesión (`data/EstadoDataStore.kt`), para que sobreviva al reinicio.
2. Crear un `enum class Rol` en `model/` con una función de permisos (p. ej. `puedePublicarRecetaOficial`, `puedeModerar`, `puedeCambiarRoles`, `puedeComentar`) — la lógica de permisos vive ahí, no en las pantallas.
3. Aplicar los permisos en la UI: ocultar o deshabilitar acciones según el rol (publicar, comentar, moderar/eliminar publicaciones ajenas, panel de administración simple para cambiar roles con el endpoint de M07).
4. Mostrar el rol en el perfil.

## Criterios de aceptación
- Con cada uno de los 4 roles, al menos una acción visible cambia respecto de los demás.
- Pruebas unitarias de la función de permisos para los 4 roles y del ViewModel que llama al endpoint de cambio de rol (éxito y 403).
- El rol persiste tras cerrar y abrir la app.

## Verificación
`./gradlew testDebugUnitTest` en verde. Prueba manual en emulador con un usuario semilla de cada rol (credenciales en el README); anotar el resultado en `PROGRESO.md`.
