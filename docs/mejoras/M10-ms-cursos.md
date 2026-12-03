# M10 — Microservicio ms-cursos

## Contexto
Hay dos microservicios (`ms-usuarios`, `ms-recetas`). Un tercero para cursos permite persistir inscripciones y progreso (hoy se pierden al cerrar la app) y es la base de los certificados (M14). Puerto: 8083 (decisión vigente). Usar `ms-recetas` como plantilla: misma estructura de paquetes, `GlobalExceptionHandler`, perfil `h2`, Flyway y estilo de pruebas.

Los 7 cursos y 38 lecciones actuales están en la app (`crearCursosIniciales()`, o en `CursoRepositoryLocal` si M05 ya está hecho).

## Qué hacer
1. Crear `microservicios/ms-cursos` (Spring Boot, Java 17, mismas dependencias que ms-recetas).
2. Entidades: `Curso`, `Leccion` (pertenece a un curso, con orden), `Inscripcion` (usuarioId, cursoId, fecha, lecciones completadas, fecha de término).
3. Endpoints:
   - `GET /api/cursos`, `GET /api/cursos/{id}` (con lecciones), `POST/PUT/DELETE /api/cursos` (gestión de cursos).
   - `POST /api/cursos/{id}/inscripciones` `{usuarioId}`, `GET /api/inscripciones?usuarioId=`.
   - `PUT /api/inscripciones/{id}/lecciones/{leccionId}` (marcar completada; si era la última, fija la fecha de término).
4. Flyway: `V1` esquema, `V2` datos con los 7 cursos y sus lecciones copiados de la app (incluidos rating, reseñas, precio, etc.).
5. Agregar el servicio al README (endpoints, cómo levantarlo) y a la colección Postman.

## Criterios de aceptación
- Pruebas de service y controller para cada endpoint, incluidos 400, 404 y 409 (inscripción duplicada).
- Completar la última lección marca la inscripción como terminada.
- `mvn spring-boot:run -Dspring-boot.run.profiles=h2` levanta en el puerto 8083 con los datos semilla.

## Verificación
`cd microservicios/ms-cursos && mvn test` (JDK 17 o 21) en verde, y `curl localhost:8083/api/cursos` devuelve los 7 cursos.
