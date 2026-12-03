# M11 — App conectada a ms-cursos

## Contexto
M05 dejó `CursoRepository` (interfaz) con `CursoRepositoryLocal` y un `CursosViewModel`. M10 creó `ms-cursos` en el puerto 8083. Ahora la app debe leer cursos y guardar inscripciones y progreso en el servidor.

## Qué hacer
1. DTOs en `data/remote/dto/Dtos.kt`, `CursoApiService` en `data/remote/ApiServices.kt`, `URL_MS_CURSOS` en `ApiConfig` y `cursoApi` en `RetrofitClient`.
2. `CursoRepositoryRemoto` usando `llamadaSegura`; pasa a ser el valor por defecto en `CursosViewModel`.
3. Inscribirse, comprar y completar lección llaman al servidor con el id del usuario logueado (`usuarioIdGuardado` de DataStore). Invitado: puede ver el catálogo pero se le pide iniciar sesión para inscribirse.
4. Estados de carga, error con "Reintentar" y vacío, como en `RecetarioNubeScreen`.
5. Decidir qué hacer con `CursoRepositoryLocal` (borrar o dejar como respaldo sin conexión) y anotarlo en `PROGRESO.md`.

## Criterios de aceptación
- El progreso de un curso se mantiene después de cerrar y abrir la app.
- Pruebas: `CursoRepositoryRemotoTest` (200, 404, sin conexión) y `CursosViewModelTest` actualizado con mocks de la interfaz.

## Verificación
`./gradlew testDebugUnitTest` en verde. Prueba manual en emulador con ms-cursos corriendo: inscribirse, completar 2 lecciones, cerrar la app, volver a abrir y ver el progreso.
