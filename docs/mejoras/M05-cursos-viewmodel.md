# M05 — CursosViewModel (primer corte de MainViewModel)

## Contexto
`viewmodel/MainViewModel.kt` (~1.470 líneas) concentra navegación, recetas, comunidad, colecciones, cursos, sesión y configuración, más ~600 líneas de datos iniciales. Los cursos son el primer bloque a separar porque M11–M14 trabajan sobre ellos.

Hoy, en `MainViewModel`: `_cursos`, `_cursosCompradosIds`, `_suscritoAcademyPro`, `inscribirCurso`, `comprarCurso`, `completarLeccion`, `toggleSuscripcionPro` y `crearCursosIniciales()` (7 cursos, 38 lecciones). La pantalla es `ui/screens/CursosScreen.kt` (renombrada en M02). Modelos en `model/GastronomiaModels.kt`.

## Qué hacer
1. Crear `repository/CursoRepository.kt` (interfaz, siguiendo M04) con `CursoRepositoryLocal` que contenga los datos de `crearCursosIniciales()`.
2. Crear `viewmodel/CursosViewModel.kt` con un `CursosUiState` (cursos, inscritos, suscritoPro) y las funciones de cursos.
3. Quitar todo lo de cursos de `MainViewModel`; `CursosScreen` usa `CursosViewModel`. Revisar si alguna otra pantalla (perfil, home) leía cursos desde `MainViewModel` y conectarla.
4. Mover las pruebas de cursos de `MainViewModelTest` a `CursosViewModelTest`.

## Criterios de aceptación
- `grep -n "curso\|Curso" viewmodel/MainViewModel.kt` no devuelve lógica ni datos de cursos.
- `CursosViewModelTest` cubre inscribir, comprar, completar lección y suscripción Pro.
- El comportamiento visible de la pantalla de cursos no cambia.

## Verificación
`./gradlew assembleDebug testDebugUnitTest` en verde.
