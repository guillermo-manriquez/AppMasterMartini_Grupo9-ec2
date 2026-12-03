# Mejoras — índice y estado

Una tarea por sesión de agente. Una tarea puede empezar cuando todas sus dependencias están marcadas. Al terminar, marca la casilla.

| Hecho | Tarea | Indicador | Depende de |
|---|---|---|---|
| [x] | [M01 — Entorno y README](M01-entorno-y-readme.md) | Entrega | — |
| [x] | [M02 — Código muerto y renombrar cursos](M02-codigo-muerto-y-renombrar.md) | IE2.3.1 | — |
| [x] | [M03 — ValidadorAuth](M03-validador-auth.md) | IE2.3.1 | — |
| [x] | [M04 — Interfaces de repositorio](M04-interfaces-repositorio.md) | IE1.3.1 | — |
| [x] | [M05 — CursosViewModel](M05-cursos-viewmodel.md) | IE2.3.1 | M02, M04 |
| [x] | [M06 — Dividir el resto de MainViewModel](M06-dividir-mainviewmodel.md) | IE2.3.1 | M05 |
| [x] | [M07 — Roles en ms-usuarios](M07-roles-backend.md) | IE3.1.1 | — |
| [x] | [M08 — Roles en la app](M08-roles-app.md) | IE3.1.1 | M07 |
| [x] | [M09 — Recuperación de contraseña](M09-recuperar-clave.md) | IE3.1.1 | M07 |
| [x] | [M10 — Microservicio ms-cursos](M10-ms-cursos.md) | IE3.1.2 | — |
| [x] | [M11 — App conectada a ms-cursos](M11-cursos-app-remoto.md) | IE3.1.1 | M05, M10 |
| [x] | [M12 — Diseño de la pantalla de cursos](M12-cursos-diseno.md) | IE3.1.1 | M05 |
| [x] | [M13 — Contenido, módulos y quiz](M13-cursos-contenido.md) | IE3.1.1 | M11, M12 |
| [x] | [M14 — Certificados](M14-certificados.md) | IE3.1.1 | M13 |
| [x] | [M15 — Pruebas de persistencia local](M15-pruebas-datastore.md) | IE3.2.1 | — |

Sin dependencias (se pueden hacer en paralelo, en ramas distintas): M01, M02, M03, M04, M07, M10, M15.

Rama sugerida por tarea: `mejora/Mxx`.
