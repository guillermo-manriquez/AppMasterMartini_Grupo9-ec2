# M04 — Interfaces de repositorio (polimorfismo propio)

## Contexto
Los repositorios (`RecetaRepository`, `UsuarioRepository`, `PostresRepository`, `ProductRepository` en `repository/`) son clases concretas. El polimorfismo actual de la app viene del framework (interfaces de Retrofit, clases selladas de navegación). Una jerarquía diseñada por el grupo refuerza IE1.3.1 y deja el patrón listo para `CursoRepository` (M05, M11).

## Qué hacer
1. Convertir cada repositorio en una `interface` con el mismo nombre y crear su implementación: `RecetaRepositoryRemoto`, `UsuarioRepositoryRemoto`, `PostresRepositoryRemoto` (Retrofit) y `ProductRepositoryLocal` (datos en memoria).
2. Los ViewModels reciben la interfaz por constructor con la implementación como valor por defecto (`repository: RecetaRepository = RecetaRepositoryRemoto()`).
3. Ajustar las pruebas: las de ViewModel mockean la interfaz; las de repositorio prueban la implementación.

## Criterios de aceptación
- Ningún ViewModel referencia una clase `...Remoto` / `...Local` salvo en el valor por defecto del constructor.
- Las firmas públicas (`suspend fun ... : Result<T>`) no cambian.
- Las 79 pruebas existentes siguen pasando (con los ajustes de nombres necesarios).

## Verificación
`./gradlew testDebugUnitTest` en verde.
