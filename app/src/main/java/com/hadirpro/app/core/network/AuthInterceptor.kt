package com.hadirpro.app.core.network

import com.hadirpro.app.core.common.ServerTimeProvider
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.Response

@Singleton
class TokenProvider @Inject constructor() {
    @Volatile
    private var accessToken: String? = null

    fun setToken(token: String?) {
        accessToken = token
    }

    fun getToken(): String? = accessToken
}

class AuthInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val serverTimeProvider: ServerTimeProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenProvider.getToken()
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        val response = chain.proceed(request)
        serverTimeProvider.syncFromHttpDateHeader(response.header("Date"))
        return response
    }
}
