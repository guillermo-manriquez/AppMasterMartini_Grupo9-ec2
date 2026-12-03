package com.example.appmastermartini_grupo9.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Configuración central de red.
 *
 * - 10.0.2.2 es la IP con la que el EMULADOR ve al "localhost" del PC.
 * - Si se usa un celular físico, cambiar HOST por la IP del PC (comando ipconfig),
 *   estando ambos en la misma red Wi-Fi.
 */
object ApiConfig {
    const val HOST = "10.0.2.2"
    const val URL_MS_USUARIOS = "http://$HOST:8081/"
    const val URL_MS_RECETAS = "http://$HOST:8082/"
    const val URL_MS_CURSOS = "http://$HOST:8083/"
    const val URL_API_EXTERNA = "https://www.themealdb.com/api/json/v1/1/"
}

/**
 * Crea una instancia de Retrofit por cada servidor.
 * Cada microservicio tiene su propia URL base, y la API externa la suya,
 * así el consumo de la API externa no interfiere con nuestros microservicios.
 */
object RetrofitClient {

    // Muestra en Logcat cada petición y respuesta HTTP (útil para depurar en la defensa)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun crearRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objetos Kotlin
            .build()

    // "by lazy": se crean recién la primera vez que se usan
    val usuarioApi: UsuarioApiService by lazy {
        crearRetrofit(ApiConfig.URL_MS_USUARIOS).create(UsuarioApiService::class.java)
    }

    val recetaApi: RecetaApiService by lazy {
        crearRetrofit(ApiConfig.URL_MS_RECETAS).create(RecetaApiService::class.java)
    }

    val cursoApi: CursoApiService by lazy {
        crearRetrofit(ApiConfig.URL_MS_CURSOS).create(CursoApiService::class.java)
    }

    val postresApi: PostresApiService by lazy {
        crearRetrofit(ApiConfig.URL_API_EXTERNA).create(PostresApiService::class.java)
    }
}
