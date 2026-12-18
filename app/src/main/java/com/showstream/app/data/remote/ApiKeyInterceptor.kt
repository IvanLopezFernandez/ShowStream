package com.showstream.app.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Añade la cabecera X-Api-Key a TODAS las peticiones del servicio de login/registro.
 * La clave viene de BuildConfig.AUTH_API_KEY (generada desde local.properties),
 * así no aparece escrita en el código que se sube a GitHub.
 */
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("X-Api-Key", apiKey)
            .build()
        return chain.proceed(request)
    }
}
