# M03 — ValidadorAuth: validaciones de login y registro fuera de la UI

## Contexto
Las reglas de validación del login y del registro están escritas dentro del Composable `ui/screens/LoginRegistroScreen.kt` (aprox. líneas 379-400 para login y 615-670 para registro): correo vacío/formato, clave vacía y mínimo 6, confirmación de clave, nombre, teléfono y RUT (estos dos usando `ui/utils/ValidacionesChile.kt`), dirección. La pauta exige que la lógica no esté acoplada al componente visual, y así no se pueden probar con pruebas unitarias.

El patrón a imitar ya existe: `ValidadorReceta` en `model/RecetaFormulario.kt` (un `object` con `validar(form): Map<String, String>`).

## Qué hacer
1. Crear `model/ValidadorAuth.kt` con `validarLogin(correo, clave)` y `validarRegistro(...)`, que devuelvan `Map<campo, mensaje>` con los **mismos mensajes** que hoy muestra la pantalla.
2. Hacer que `LoginRegistroScreen` (o el ViewModel que corresponda) llame al validador y solo pinte los errores.
3. Validar correo sin `android.util.Patterns` (no funciona en pruebas JVM): reutilizar la validación de correo de `ValidacionesChile` si existe, o una `Regex`.
4. Pruebas nuevas en `app/src/test/.../model/ValidadorAuthTest.kt`.

## Criterios de aceptación
- `LoginRegistroScreen.kt` no contiene reglas de validación (sin `isBlank()`, `length <`, `Patterns`, `normalizarRut`, etc. usados para validar).
- Cada regla tiene al menos un caso válido y uno inválido en `ValidadorAuthTest`.
- Los mensajes de error que ve el usuario no cambian.

## Verificación
`./gradlew testDebugUnitTest` en verde, con las pruebas nuevas incluidas.
