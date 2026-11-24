package com.arsen.medviser.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String,
    val rememberMe: Boolean = true
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val specialty: String? = null,
    val professionalStatus: String? = null,
    val workplace: String? = null,
    val registryNumber: String? = null
)

data class SendVerificationRequest(
    val email: String,
    val callbackURL: String? = null
)

data class TokenResponse(
    val token: String? = null
)

interface KtorAuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ResponseBody>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>

    @POST("auth/send-verification-email")
    suspend fun sendVerification(
        @Body request: SendVerificationRequest
    ): Response<ResponseBody>

    @GET("auth/token")
    suspend fun getJwtToken(): Response<TokenResponse>

    @GET("auth/session")
    suspend fun getSession(): Response<ResponseBody>

    @POST("auth/logout")
    suspend fun logout(): Response<ResponseBody>

    @GET("secret")
    suspend fun getSecret(
        @Header("Authorization") bearerToken: String
    ): Response<ResponseBody>
}