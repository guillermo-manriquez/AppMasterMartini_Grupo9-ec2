package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.model.ProductItem
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.navigation.NavigationEvent
import com.example.appmastermartini_grupo9.navigation.Screen
import com.example.appmastermartini_grupo9.repository.ProductRepository
import com.example.appmastermartini_grupo9.repository.ProductRepositoryLocal
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel transversal de la app (una instancia en MainActivity):
 * - Navegación: eventos que MainActivity traduce al NavController.
 * - Sesión y cuenta local del usuario (la usan casi todas las pantallas).
 * - Catálogo de productos y producto destacado.
 *
 * Cada funcionalidad tiene su propio ViewModel: [RecetasDescubreViewModel], [ColeccionesViewModel],
 * [ComunidadViewModel], [ConfiguracionViewModel] y [CursosViewModel].
 */
class MainViewModel(
    productRepository: ProductRepository = ProductRepositoryLocal()
) : ViewModel() {

    private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

    val catalogoProductos: List<ProductItem> = productRepository.getFeaturedProducts()

    // =========================================================================
    // SESIÓN DE USUARIO
    // =========================================================================
    private val _sesionActiva = MutableStateFlow(false)
    val sesionActiva: StateFlow<Boolean> = _sesionActiva.asStateFlow()

    private val _nombreUsuario = MutableStateFlow("Invitado")
    val nombreUsuario: StateFlow<String> = _nombreUsuario.asStateFlow()

    private val _handleUsuario = MutableStateFlow("invitado")
    val handleUsuario: StateFlow<String> = _handleUsuario.asStateFlow()

    private val _correoUsuario = MutableStateFlow("")
    val correoUsuario: StateFlow<String> = _correoUsuario.asStateFlow()

    private val _telefonoUsuario = MutableStateFlow("")
    val telefonoUsuario: StateFlow<String> = _telefonoUsuario.asStateFlow()

    // Especialidad o tipo de negocio que se muestra junto al nombre (texto libre, no da permisos)
    private val _especialidadUsuario = MutableStateFlow("Cuenta sin iniciar")
    val especialidadUsuario: StateFlow<String> = _especialidadUsuario.asStateFlow()

    // Rol de la cuenta: decide qué acciones ve el usuario (ver model/Rol). Sin sesión siempre es INVITADO.
    private val _rol = MutableStateFlow(Rol.INVITADO)
    val rol: StateFlow<Rol> = _rol.asStateFlow()

    // Id del usuario en el microservicio ms-usuarios (null = invitado / sin cuenta en servidor)
    private val _usuarioIdRemoto = MutableStateFlow<Long?>(null)
    val usuarioIdRemoto: StateFlow<Long?> = _usuarioIdRemoto.asStateFlow()

    /**
     * Nombre con el que se marcan las recetas y publicaciones propias ("" = ninguna; null = aún no se sabe).
     * MainActivity lo observa y llama a `sincronizarConUsuario` de Recetas y Comunidad.
     */
    private val _propietarioContenido = MutableStateFlow<String?>(null)
    val propietarioContenido: StateFlow<String?> = _propietarioContenido.asStateFlow()

    // =========================================================================
    // PRODUCTO DESTACADO Y MODO INICIAL DE "+"
    // =========================================================================
    private val _productoDestacadoId = MutableStateFlow<String?>(null)
    val productoDestacadoId: StateFlow<String?> = _productoDestacadoId.asStateFlow()

    // Modo inicial opcional al tocar "+" (null = mostrar selector, "receta" = ir a receta, "foro" = ir a consulta/post)
    private val _modoCreacionInicial = MutableStateFlow<String?>(null)
    val modoCreacionInicial: StateFlow<String?> = _modoCreacionInicial.asStateFlow()

    // =========================================================================
    // NAVEGACIÓN
    // =========================================================================
    fun navigateTo(screen: Screen) {
        if (screen == Screen.CrearReceta) {
            _modoCreacionInicial.value = null
        }
        emitir(NavigationEvent.NavigateTo(route = screen))
    }

    fun abrirCrearConModo(modo: String? = null) {
        _modoCreacionInicial.value = modo
        emitir(NavigationEvent.NavigateTo(route = Screen.CrearReceta))
    }

    fun limpiarModoCreacionInicial() {
        _modoCreacionInicial.value = null
    }

    fun navigateBottomTab(screen: Screen) {
        if (screen == Screen.CrearReceta) {
            _modoCreacionInicial.value = null
            emitir(NavigationEvent.NavigateTo(route = Screen.CrearReceta))
        } else {
            emitir(
                NavigationEvent.NavigateTo(
                    route = screen,
                    popUpToRoute = Screen.Home,
                    inclusive = false,
                    singleTop = true
                )
            )
        }
    }

    fun abrirProductoEnCatalogo(productId: String) {
        _productoDestacadoId.value = productId
        navigateTo(Screen.Profile)
    }

    fun limpiarProductoDestacado() {
        _productoDestacadoId.value = null
    }

    fun navigateBack() = emitir(NavigationEvent.PopBackStack)

    fun navigateUp() = emitir(NavigationEvent.NavigateUp)

    private fun emitir(evento: NavigationEvent) {
        viewModelScope.launch { _navigationEvents.emit(evento) }
    }

    // =========================================================================
    // SESIÓN Y CUENTA LOCAL
    // =========================================================================
    fun establecerUsuarioRemoto(id: Long?) {
        _usuarioIdRemoto.value = id
    }

    /**
     * Inicia sesión con los datos de la cuenta. [rol] viene de ms-usuarios (o de DataStore al reabrir);
     * una sesión iniciada nunca queda como INVITADO.
     */
    fun iniciarSesionConDatos(
        nombre: String,
        correo: String,
        handle: String = "",
        especialidad: String? = null,
        rol: Rol = Rol.CLIENTE
    ) {
        val nombreLimpio = nombre.trim().ifBlank { "Valentina Soto" }
        _nombreUsuario.value = nombreLimpio
        _correoUsuario.value = correo.trim().ifBlank { "valentina.soto@pasteleria.cl" }
        _handleUsuario.value = handleDesde(handle, nombreLimpio)
        _especialidadUsuario.value = especialidad?.takeIf { it.isNotBlank() } ?: "Pastelería Artesanal • Providencia"
        _rol.value = if (rol == Rol.INVITADO) Rol.CLIENTE else rol
        _sesionActiva.value = true
        _propietarioContenido.value = nombreLimpio
    }

    fun entrarComoInvitado() {
        limpiarDatosUsuario(especialidad = "Modo Invitado")
    }

    fun registrarNuevoUsuario(
        nombre: String,
        handle: String,
        correo: String,
        telefono: String,
        especialidad: String = "Pastelería Artesanal"
    ) {
        val nombreLimpio = nombre.trim()
        _nombreUsuario.value = nombreLimpio
        _correoUsuario.value = correo.trim()
        _telefonoUsuario.value = telefono.trim()
        _handleUsuario.value = handleDesde(handle, nombreLimpio)
        _especialidadUsuario.value = especialidad.trim()
        _rol.value = Rol.CLIENTE // el servidor siempre registra CLIENTE (M07)
        _sesionActiva.value = true
        _propietarioContenido.value = nombreLimpio
    }

    fun actualizarDatosCuenta(
        nombre: String,
        correo: String,
        telefono: String,
        especialidad: String
    ) {
        if (nombre.isNotBlank()) {
            _nombreUsuario.value = nombre.trim()
            _handleUsuario.value = nombre.trim().lowercase().replace(" ", "")
        }
        if (correo.isNotBlank()) _correoUsuario.value = correo.trim()
        if (telefono.isNotBlank()) _telefonoUsuario.value = telefono.trim()
        if (especialidad.isNotBlank()) _especialidadUsuario.value = especialidad.trim()
        if (_rol.value == Rol.INVITADO) _rol.value = Rol.CLIENTE
        _sesionActiva.value = true
        _propietarioContenido.value = _nombreUsuario.value
    }

    fun cerrarSesion() {
        _sesionActiva.value = false
        _rol.value = Rol.INVITADO
        _usuarioIdRemoto.value = null
        _propietarioContenido.value = ""
    }

    fun eliminarCuentaUsuario() {
        _usuarioIdRemoto.value = null
        limpiarDatosUsuario(especialidad = "Cuenta sin iniciar")
    }

    private fun limpiarDatosUsuario(especialidad: String) {
        _sesionActiva.value = false
        _rol.value = Rol.INVITADO
        _nombreUsuario.value = "Invitado"
        _handleUsuario.value = "invitado"
        _correoUsuario.value = ""
        _telefonoUsuario.value = ""
        _especialidadUsuario.value = especialidad
        _propietarioContenido.value = ""
    }

    private fun handleDesde(handle: String, nombre: String): String =
        handle.trim().removePrefix("@").ifBlank { nombre.lowercase().replace(" ", "") }
}
