# M07 — Roles en ms-usuarios

## Contexto
La pauta (página 3, "Requisitos Técnicos Mínimos Obligatorios") exige **al menos 4 roles de usuario con privilegios diferenciados**. Hoy no existen: el "rol" de la app es solo la etiqueta `tipoNegocio`. Los roles elegidos están en `docs/PROGRESO.md` → "Decisiones vigentes"; si el grupo aún no los confirmó, preguntar antes de empezar.

## Qué hacer (en `microservicios/ms-usuarios`)
1. Enum `Rol` con los roles que se guardan en base de datos (según la decisión vigente) y campo `rol` en `Usuario`, `UsuarioResponse` y donde corresponda.
2. Migración Flyway nueva (`V3__agregar_rol.sql` o el siguiente número libre): columna `rol` con valor por defecto `CLIENTE`; actualizar el usuario demo y agregar al menos un usuario semilla por rol.
3. El registro público siempre crea `CLIENTE` (ignora un rol enviado por el cliente).
4. Endpoint `PUT /api/usuarios/{id}/rol` para cambiar el rol, que exige que quien lo pide sea `ADMIN` (vía cabecera `X-Usuario-Id` u otra forma simple documentada; anotar la elección en `PROGRESO.md`). Responde 403 si no es admin.
5. Login devuelve el rol en la respuesta.
6. Agregar las peticiones nuevas a `microservicios/MasterMartini.postman_collection.json` y la tabla de endpoints del README.

## Criterios de aceptación
- Pruebas de service y controller para: registro crea CLIENTE, login devuelve rol, cambio de rol por admin (200), por no admin (403), a usuario inexistente (404).
- Las credenciales de los usuarios semilla por rol quedan documentadas en el README.

## Verificación
`cd microservicios/ms-usuarios && mvn test` (JDK 17 o 21) en verde.
