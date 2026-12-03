# M15 — Pruebas de persistencia local

## Contexto
El paquete `data` (DataStore en `data/EstadoDataStore.kt`) y `viewmodel/EstadoViewModel.kt` tienen 0% de cobertura. `EstadoViewModel` es un `AndroidViewModel` que crea su `EstadoDataStore` internamente, lo que dificulta probarlo.

## Qué hacer
1. Permitir inyectar el almacenamiento: `EstadoDataStore` recibe un `DataStore<Preferences>` por constructor (con el actual como valor por defecto), y `EstadoViewModel` recibe un `EstadoDataStore` (con una factory o valor por defecto para la app).
2. Pruebas de `EstadoDataStore` con un DataStore real sobre un archivo temporal (`PreferenceDataStoreFactory.create` + `TemporaryFolder`): guardar y leer sesión, id remoto, escala de fuente, onboarding, y valores por defecto cuando no hay nada guardado.
3. Pruebas de `EstadoViewModel` con un `EstadoDataStore` mockeado (MockK) o el DataStore temporal: carga inicial, `guardarSesion`, `alternarEstado`, `guardarEscalaFuente`.

## Criterios de aceptación
- Cobertura del paquete `data` (sin contar `data/remote`) ≥ 80% y de `EstadoViewModel` ≥ 80%.
- La app se comporta igual (misma clave de archivo `preferencias_usuario`, sin perder datos guardados).

## Verificación
`./gradlew testDebugUnitTest createDebugUnitTestCoverageReport` en verde; revisar el reporte en `app/build/reports/coverage/test/debug/`.
