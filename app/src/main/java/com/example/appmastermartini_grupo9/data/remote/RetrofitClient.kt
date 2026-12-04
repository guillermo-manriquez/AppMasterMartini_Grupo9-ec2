package com.example.appmastermartini_grupo9.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {
    // Microservicios desplegados en EC2 (Elastic IPs)
    const val URL_MS_USUARIOS = "http://184.198.214.100:8081/"
    const val URL_MS_RECETAS = "http://98.94.145.83:8082/"
    const val URL_MS_CURSOS = "http://3.220.166.31:8083/"
    const val URL_API_EXTERNA = "https://www.themealdb.com/api/json/v1/1/"
}

object RetrofitClient {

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
            .addConverterFactory(GsonConverterFactory.create())
            .build()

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
