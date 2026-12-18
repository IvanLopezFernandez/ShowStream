package com.showstream.app.data.remote

import okhttp3.Interceptor
import okhttp3.Response

// Añade X-Api-Key a las peticiones del servicio de auth
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("X-Api-Key", apiKey)
            .build()
        return chain.proceed(request)
    }
}
