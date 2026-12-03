# Master Martini — Grupo 9: mejoras potenciales

**Asignatura:** DSY1105 Desarrollo de Aplicaciones Móviles
**Evaluación:** Formativa (encargo EFT)
**Fecha de revisión:** 01-12-2026

---

## Resumen del estado actual

| Verificación | Resultado |
|---|---|
| Compilación de la app | Compila sin errores (tras restaurar el paquete `data/`) |
| Pruebas unitarias de la app | 79/79 aprobadas · 95% de cobertura en la lógica (viewmodel, repository, model, utils) |
| Pruebas de `ms-usuarios` | 25/25 aprobadas |
| Pruebas de `ms-recetas` | 19/19 aprobadas |
| APK firmado | Firma válida (`apksigner verify`) |

### Puntaje estimado según la pauta

| Indicador | Ponderación | Logro |
|---|---|---|
| IE1.3.1 POO | 10% | 100% |
| IE2.3.1 Modularidad + persistencia local | 10% | 60% |
| IE2.3.2 GitHub/Trello | 10% | 0% (la carpeta no incluye `.git`) |
| IE2.4.1 Recursos nativos | 15% | 100% |
| IE3.1.1 App completa | 15% | 60% |
| IE3.1.2 Microservicios | 20% | 100% (60% si se exige un mínimo de 3) |
| IE3.1.3 API externa | 5% | 100% |
| IE3.2.1 Pruebas unitarias | 10% | 100% |
| IE3.3.1 APK firmado | 5% | 100% |
| **Total** | | **≈80%** (≈90% con evidencia de Git/Trello) |

> No se ejecutó la app en un emulador. La interfaz y los recursos nativos se evaluaron leyendo el código.

---

## 1. Entrega y empaquetado (prioridad alta)

- [ ] **Comprobar que la entrega esté completa.** La primera versión de la carpeta no traía el paquete `data/` (`EstadoDataStore.kt`, `RetrofitClient.kt`, `ApiServices.kt`, `Dtos.kt`) y fallaba con 216 errores de compilación. Antes de entregar, descomprimir el proyecto en una carpeta limpia y correr `./gradlew assembleDebug testDebugUnitTest`.
- [ ] **Incluir la carpeta `.git`** o asegurarse de que el repositorio público tenga los commits de cada integrante. Sin eso, IE2.3.2 no se puede evaluar.
- [ ] **Corregir los saltos de línea de `gradlew`.** Tiene saltos de línea de Windows (CRLF), por lo que `./gradlew` falla en Mac o Linux con `bad interpreter: /bin/sh^M`. Se arregla con `git add --renormalize` y un `.gitattributes` con `gradlew text eol=lf`.
- [ ] **Indicar la versión de JDK del backend en el README.** Con JDK 25 o 26, Lombok falla al compilar (`ExceptionInInitializerError`); con JDK 17 o 21 funciona.

---

## 2. Requisitos mínimos de la pauta que faltan (página 3)

- [ ] **Al menos 4 roles de usuario con privilegios diferenciados.** Hoy el "rol" es solo una etiqueta con el tipo de negocio. Una propuesta: *Invitado*, *Cliente*, *Chef verificado* y *Administrador*, cada uno con permisos distintos (por ejemplo, solo el chef publica recetas oficiales y solo el administrador modera la comunidad).
  - Agregar un campo `rol` en `ms-usuarios` (entidad, DTO y migración de Flyway).
  - Que la app muestre u oculte pantallas y acciones según el rol.
- [ ] **Recuperación de contraseña real.** Hoy solo muestra un diálogo informativo. Agregar un endpoint en `ms-usuarios` (por ejemplo, `POST /api/usuarios/recuperar` que entregue un código o una clave temporal) y el flujo correspondiente en la app.

---

## 3. IE2.3.1 Modularidad y persistencia (60% → 100%)

- [ ] **Dividir `MainViewModel.kt` (1.473 líneas).** Hoy mezcla navegación, recetas, comunidad, cursos, sesión, configuración y unas 600 líneas de datos iniciales. Separarlo en `ComunidadViewModel`, `CursosViewModel`, `ColeccionesViewModel`, `ConfiguracionViewModel`, etc.
- [ ] **Mover los datos iniciales a repositorios** (por ejemplo `CursoRepository` y `ComunidadRepository`), en vez de dejarlos en el ViewModel.
- [ ] **Sacar las validaciones de login y registro de la UI.** Hoy están dentro de `LoginRegistroScreen.kt` (líneas 379-668), lo que va contra el requisito de que la lógica no esté acoplada al componente visual. Crear un `ValidadorAuth`, como el `ValidadorReceta` que ya existe, y llamarlo desde el ViewModel.
- [ ] **Dividir las pantallas grandes en componentes:** `PerfilFotoScreen.kt` (2.713 líneas), `ComunidadScreen.kt` (1.611) y `LoginRegistroScreen.kt` (1.017).
- [ ] **Borrar el código muerto de guías anteriores:** `navigation/AppNavigation.kt`, `ui/screens/RegistroScreen.kt` y el resto del código de la "Guía 11".

---

## 4. IE3.1.1 App completa (60% → 100%)

- [ ] Implementar los **4 roles** y la **recuperación de contraseña** (ver sección 2).
- [ ] **Guardar los flujos que hoy viven solo en memoria.** La comunidad (publicaciones, comentarios, likes), las carpetas y los cursos se pierden al cerrar la app. Llevarlos a un microservicio, o al menos a Room o DataStore.

---

## 5. Microservicios

- [ ] **Agregar un tercer microservicio** (si se exige un mínimo de 3; hoy hay 2: `ms-usuarios` y `ms-recetas`). Algunas opciones que además resuelven otros pendientes:
  - `ms-comunidad`: publicaciones, comentarios y likes.
  - `ms-cursos`: cursos, inscripciones, progreso y certificados.
  - `ms-auth` o `ms-roles`: roles y recuperación de contraseña.
- [ ] **Sacar las claves del repositorio.** Las claves del keystore están escritas en `app/build.gradle.kts`. Para un proyecto académico es aceptable, pero lo recomendable es leerlas desde `local.properties` o desde variables de entorno.

---

## 6. Cursos y certificados

**Estado actual:** los cursos existen y funcionan (7 cursos con 38 lecciones; inscripción, compra simulada, membresía Pro, lecciones completadas y barra de progreso). **Los certificados no existen.**

- [ ] **Guardar el progreso.** Las inscripciones, compras y lecciones completadas se pierden al cerrar la app.
- [ ] **Hacer que algo pase al terminar un curso.** Hoy la barra llega al 100% y no ocurre nada. Agregar un estado de "curso finalizado" y un mensaje.
- [ ] **Agregar certificados.** Al completar un curso, generar un certificado con el nombre del usuario, el curso, la fecha y un código de verificación, y mostrarlo en el perfil. Se puede exportar a PDF o compartir con el `ACTION_SEND` que ya usan.
- [ ] **Separar un `CursosViewModel`** de `MainViewModel`, con sus propias pruebas.

### 6.1 Cursos: diseño y contenido

**Diagnóstico:** los cursos "funcionan" técnicamente, pero no parecen cursos y la pantalla no se ve al nivel del resto de la app (`PantallaAnimaciones.kt`). *Evaluado leyendo el código, sin ejecutar la app.*

**Por qué no parecen cursos:**
- **Casi no hay contenido:** de las 38 lecciones, **ninguna tiene video** y **solo 6 tienen texto**. Las otras 32 muestran *"El material de esta lección aún está en preparación."* Completar una lección es apretar un botón sin haber visto nada.
- **Les falta la estructura de un curso:** no hay módulos ni secciones, quiz o ejercicios, materiales ni recetas asociadas, y al terminar no hay mensaje, estado de finalizado ni certificado.
- **La compra se ve de prueba:** el diálogo dice literalmente *"Compra de demostración."*
- **Los datos son repetitivos:** los 7 cursos tienen el mismo rating (4,9) y las mismas reseñas (1.240), y 3 de las 7 portadas son fotos de recetas reutilizadas.

**Por qué no se ve bien:**
- **Está hecha solo con componentes básicos** de Material 3 (`Card`, `Text`, `Button`) y **no usa ningún color de la marca**, a diferencia de `ComunidadScreen` o `RecetaDetalleScreen`. Parece de otra app.
- **El modelo tiene campos de diseño que nunca se usan:** `rating`, `reviewsCount`, `siglasBadge`, `colorBadgeHex`, `colorFondoCardHex`, `descuentoBadge`, `precioOriginal`, `descripcionDetallada` y `leccionesCount` no aparecen en ningún archivo.
- **Las tarjetas del catálogo son planas:** todas iguales, sin jerarquía visual, chips, badges ni carrusel de "en progreso".
- **El nombre quedó del ejercicio anterior:** la pantalla se llama `PantallaAnimaciones` y la ruta `Screen.Animaciones`, pero la pantalla no tiene animaciones.

**Mejoras:**
- [ ] **Llenar el contenido:** texto en todas las lecciones y al menos un video por curso (ya existen los videos de "Don Saco Roto" en `res/raw`).
- [ ] **Usar los campos que ya existen en el modelo:** estrellas con el rating y número de reseñas, el badge de color con las siglas, el precio tachado con descuento y la descripción detallada en el detalle. Es la mejora más barata, porque los datos ya están.
- [ ] **Darles datos variados a los cursos:** ratings y reseñas distintos, y una portada propia para cada uno.
- [ ] **Aplicar la identidad visual de la app:** colores Martini, tipografías propias, chips de especialidad y badges de "Gratis" o "Pro".
- [ ] **Mejorar el catálogo:** un carrusel horizontal con "Mis cursos en progreso" y tarjetas con más jerarquía visual (portada, badge, rating, precio).
- [ ] **Darle estructura de curso:** lecciones agrupadas en módulos, un quiz corto al final de cada módulo o curso, y recetas o materiales asociados a cada lección.
- [ ] **Cerrar el ciclo:** un mensaje o animación al completar el curso y la emisión del certificado (ver la lista de arriba).
- [ ] **Agregar animaciones** al marcar una lección como completada y al avanzar la barra de progreso (`animateFloatAsState`).
- [ ] **Renombrar** `PantallaAnimaciones` a `CursosScreen` y `Screen.Animaciones` a `Screen.Cursos`.

---

## 7. Pruebas unitarias (ya cumplen; mejoras opcionales)

- [ ] **Probar la persistencia local:** el paquete `data` (DataStore) y `EstadoViewModel` tienen 0% de cobertura.
- [ ] **Probar las validaciones de login y registro**, que hoy no se pueden probar porque están dentro de la UI (ver sección 3).
- [ ] Agregar pruebas de los futuros `CursosViewModel` y del flujo de certificados.
- [ ] Opcional: algunas pruebas de UI con Compose (`createComposeRule`) para los flujos principales.
- [ ] Ajustar el README: menciona `UsuarioRepositoryTest` y `PostresRepositoryTest`, pero en el código están juntas en `UsuarioYPostresRepositoryTest`.

---

## 8. POO (ya cumple; refuerzo opcional)

- [ ] **Agregar interfaces a los repositorios** (por ejemplo, `interface RecetaRepository` con `RecetaRepositoryRemoto`), para mostrar un polimorfismo diseñado por el grupo y no solo el que viene del framework (Retrofit, clases selladas de navegación).

---

## Orden sugerido

1. Verificar que la entrega esté completa y que el repositorio tenga los commits (sección 1).
2. Roles y recuperación de contraseña (sección 2).
3. Validaciones fuera de la UI y división de `MainViewModel` (sección 3).
4. Guardar la comunidad y los cursos, y agregar certificados, idealmente con un tercer microservicio (secciones 4, 5 y 6).
5. Rediseñar los cursos y llenar su contenido (sección 6.1).
6. Pruebas adicionales e interfaces de repositorio (secciones 7 y 8).
