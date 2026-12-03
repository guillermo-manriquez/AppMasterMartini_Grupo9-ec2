# M06 — Dividir el resto de MainViewModel

## Contexto
Después de M05, `MainViewModel` todavía mezcla: navegación (`navigateTo`, eventos `NavigationEvent`), recetas de Descubre y borrador, comunidad (posts, likes, reposts, comentarios, hilos), colecciones/carpetas, sesión/cuenta local, y preferencias (unidades, idioma, notificaciones, háptica). Además están los datos iniciales `crearRecetasIniciales`, `crearPublicacionesIniciales`, `crearCarpetasIniciales`. Las pantallas grandes (`PerfilFotoScreen.kt` ~2.700 líneas, `ComunidadScreen.kt` ~1.600) dependen de él.

## Qué hacer
1. Separar en ViewModels por funcionalidad: `ComunidadViewModel`, `ColeccionesViewModel`, `ConfiguracionViewModel`, y dejar en `MainViewModel` solo navegación y lo que de verdad es transversal. Los datos iniciales pasan a repositorios locales (patrón de M04).
2. Si un estado se comparte entre pantallas (p. ej. recetas guardadas en Descubre y en Perfil), compartir el ViewModel a nivel de `MainActivity`, igual que hoy.
3. Repartir las pruebas de `MainViewModelTest` en los archivos nuevos.
4. Opcional si queda tiempo en la sesión: extraer componentes de `PerfilFotoScreen` y `ComunidadScreen` a `ui/components/`. Si no, dejarlo como pendiente en `PROGRESO.md`.

## Criterios de aceptación
- `MainViewModel.kt` queda bajo ~300 líneas y sin datos iniciales.
- Cada ViewModel nuevo tiene su archivo de pruebas; la cobertura de `viewmodel/` sigue ≥ 90%.
- Ningún flujo visible cambia.

## Verificación
`./gradlew assembleDebug testDebugUnitTest createDebugUnitTestCoverageReport` en verde; revisar cobertura del paquete `viewmodel`.
