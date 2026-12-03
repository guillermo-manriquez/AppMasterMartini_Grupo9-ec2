package com.example.appmastermartini_grupo9.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Pruebas de EstadoDataStore con un DataStore real sobre un archivo temporal
 * (PreferenceDataStoreFactory + TemporaryFolder): se escribe y se lee de disco, sin mocks.
 */
class EstadoDataStoreTest {

    @get:Rule
    val carpeta = TemporaryFolder()

    private lateinit var archivo: File
    private lateinit var job: Job
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var estado: EstadoDataStore

    @Before
    fun setUp() {
        archivo = File(carpeta.root, "preferencias_usuario.preferences_pb")
        abrir()
    }

    @After
    fun tearDown() = runBlocking { job.cancelAndJoin() }

    // Crea un DataStore sobre el archivo (DataStore exige una sola instancia activa por archivo)
    private fun abrir() {
        job = Job()
        dataStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.IO + job),
            produceFile = { archivo }
        )
        estado = EstadoDataStore(dataStore)
    }

    // Simula cerrar y abrir la app: se cierra el DataStore y se crea otro sobre el mismo archivo
    private suspend fun reabrir() {
        job.cancelAndJoin()
        abrir()
    }

    @Test
    fun `sin datos guardados devuelve los valores por defecto`() = runBlocking {
        assertNull(estado.obtenerEstado().first())
        assertNull(estado.obtenerSesionIniciada().first())
        assertNull(estado.obtenerUsuarioId().first())
        assertEquals(Triple("", "", ""), estado.obtenerUsuarioGuardado().first())
        assertEquals(1.0f, estado.obtenerEscalaFuente().first(), 0f)
        assertNull(estado.obtenerOnboardingFuenteMostrado().first())
    }

    @Test
    fun `guardar sesion guarda nombre, correo, handle e id remoto`() = runBlocking {
        estado.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L)

        assertEquals(true, estado.obtenerSesionIniciada().first())
        assertEquals(
            Triple("Demo Martini", "demo@mastermartini.cl", "@demomartini"),
            estado.obtenerUsuarioGuardado().first()
        )
        assertEquals(3L, estado.obtenerUsuarioId().first())
    }

    @Test
    fun `guardar sesion con datos vacios mantiene los guardados antes`() = runBlocking {
        estado.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L)

        estado.guardarSesion(true)

        assertEquals(
            Triple("Demo Martini", "demo@mastermartini.cl", "@demomartini"),
            estado.obtenerUsuarioGuardado().first()
        )
        assertEquals(3L, estado.obtenerUsuarioId().first())
    }

    @Test
    fun `cerrar sesion borra los datos del usuario`() = runBlocking {
        estado.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L)

        estado.guardarSesion(false)

        assertEquals(false, estado.obtenerSesionIniciada().first())
        assertEquals(Triple("", "", ""), estado.obtenerUsuarioGuardado().first())
        assertNull(estado.obtenerUsuarioId().first())
    }

    @Test
    fun `guarda el modo especial`() = runBlocking {
        estado.guardarEstado(true)
        assertEquals(true, estado.obtenerEstado().first())

        estado.guardarEstado(false)
        assertEquals(false, estado.obtenerEstado().first())
    }

    @Test
    fun `guarda la escala de fuente y el onboarding`() = runBlocking {
        estado.guardarEscalaFuente(1.3f)
        estado.guardarOnboardingFuenteMostrado(true)

        assertEquals(1.3f, estado.obtenerEscalaFuente().first(), 0f)
        assertEquals(true, estado.obtenerOnboardingFuenteMostrado().first())
    }

    @Test
    fun `los datos sobreviven a cerrar y abrir la app`() = runBlocking {
        estado.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L)
        estado.guardarEstado(true)
        estado.guardarEscalaFuente(1.15f)
        estado.guardarOnboardingFuenteMostrado(true)

        reabrir()

        assertEquals(true, estado.obtenerSesionIniciada().first())
        assertEquals("Demo Martini", estado.obtenerUsuarioGuardado().first().first)
        assertEquals(3L, estado.obtenerUsuarioId().first())
        assertEquals(true, estado.obtenerEstado().first())
        assertEquals(1.15f, estado.obtenerEscalaFuente().first(), 0f)
        assertEquals(true, estado.obtenerOnboardingFuenteMostrado().first())
    }

    @Test
    fun `el rol sobrevive a cerrar y abrir la app y se borra al cerrar sesion`() = runBlocking {
        assertNull(estado.obtenerRol().first())
        estado.guardarSesion(true, "Ana Pérez", "ana.perez@pasteleriadulce.cl", "anaperez", 3L, rol = "CHEF")

        reabrir()
        assertEquals("CHEF", estado.obtenerRol().first())

        // Volver a guardar sin rol (p. ej. al editar la cuenta) no lo borra
        estado.guardarSesion(true)
        assertEquals("CHEF", estado.obtenerRol().first())

        estado.guardarSesion(false)
        reabrir()
        assertNull(estado.obtenerRol().first())
    }

    @Test
    fun `usa los mismos nombres de clave de siempre`() = runBlocking {
        // Si alguien renombra una clave, los datos que la app ya guardó en el teléfono se perderían
        estado.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L)
        estado.guardarEstado(true)
        estado.guardarEscalaFuente(1.3f)
        estado.guardarOnboardingFuenteMostrado(true)

        val guardado = dataStore.data.first()
        assertEquals(true, guardado[booleanPreferencesKey("sesion_iniciada")])
        assertEquals("Demo Martini", guardado[stringPreferencesKey("nombre_usuario")])
        assertEquals("demo@mastermartini.cl", guardado[stringPreferencesKey("correo_usuario")])
        assertEquals("@demomartini", guardado[stringPreferencesKey("handle_usuario")])
        assertEquals(3L, guardado[longPreferencesKey("id_usuario_remoto")])
        assertEquals(true, guardado[booleanPreferencesKey("modo_activado")])
        assertEquals(1.3f, guardado[floatPreferencesKey("escala_fuente_accesibilidad")]!!, 0f)
        assertEquals(true, guardado[booleanPreferencesKey("onboarding_fuente_mostrado")])
        assertTrue(archivo.exists())
        assertFalse(guardado.asMap().isEmpty())
    }
}
