# M01 — Entorno y README

## Contexto
- `gradlew` está guardado con saltos de línea CRLF: en Mac/Linux `./gradlew` falla con `bad interpreter: /bin/sh^M`.
- El backend solo compila con JDK 17 o 21 (con 25+ Lombok falla con `ExceptionInInitializerError`) y el README no lo dice.
- El README nombra `UsuarioRepositoryTest` y `PostresRepositoryTest`, pero en el código es un solo archivo: `UsuarioYPostresRepositoryTest`.

## Qué hacer
1. Crear `.gitattributes` en la raíz con `gradlew text eol=lf` y `*.bat text eol=crlf`, convertir `gradlew` a LF y dejarlo ejecutable (`git update-index --chmod=+x gradlew`).
2. En "Requisitos del Entorno" del README, indicar JDK 17 o 21 para los microservicios y el síntoma si se usa una versión más nueva.
3. Corregir la tabla de pruebas del README para que nombre los archivos reales de `app/src/test`.

## Criterios de aceptación
- `file gradlew` no menciona CRLF y `./gradlew --version` funciona en Mac/Linux.
- El README menciona la versión de JDK del backend.
- Cada archivo de prueba nombrado en el README existe.

## Verificación
`./gradlew testDebugUnitTest` en verde.
