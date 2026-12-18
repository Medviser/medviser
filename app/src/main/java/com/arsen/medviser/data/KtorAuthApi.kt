package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

@Keep
data class LoginRequest(
    @param:Json(name = "email") val email: String,
    @param:Json(name = "password") val password: String,
    @param:Json(name = "rememberMe") val rememberMe: Boolean = true
)

@Keep
data class RegisterRequest(
    @param:Json(name = "name") val name: String,
    @param:Json(name = "email") val email: String,
    @param:Json(name = "password") val password: String,
    @param:Json(name = "firstName") val firstName: String? = null,
    @param:Json(name = "lastName") val lastName: String? = null,
    @param:Json(name = "specialty") val specialty: String? = null,
    @param:Json(name = "professionalStatus") val professionalStatus: String? = null,
    @param:Json(name = "workplace") val workplace: String? = null,
    @param:Json(name = "registryNumber") val registryNumber: String? = null
)

@Keep
data class SendVerificationRequest(
    @param:Json(name = "email") val email: String,
    @param:Json(name = "callbackURL") val callbackURL: String? = null
)

@Keep
data class TokenResponse(
    @param:Json(name = "token") val token: String? = null
)

@Keep
data class ChangePasswordRequest(
    @param:Json(name = "currentPassword")
    val currentPassword: String,

    @param:Json(name = "newPassword")
    val newPassword: String,

    @param:Json(name = "revokeOtherSessions")
    val revokeOtherSessions: Boolean = true
)

@Keep
data class UpdateProfileRequest(
    @param:Json(name = "name")
    val name: String,

    @param:Json(name = "firstName")
    val firstName: String,

    @param:Json(name = "lastName")
    val lastName: String,

    @param:Json(name = "specialty")
    val specialty: String,

    @param:Json(name = "professionalStatus")
    val professionalStatus: String,

    @param:Json(name = "workplace")
    val workplace: String,

    @param:Json(name = "registryNumber")
    val registryNumber: String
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

    @Headers("Origin: https://medviser-web.arsen-2005.workers.dev")
    @POST("auth/change-password")
    suspend fun changePassword(
        @Body request: ChangePasswordRequest
    ): Response<ResponseBody>

    @Headers("Origin: https://medviser-web.arsen-2005.workers.dev")
    @POST("auth/update-profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ResponseBody>
}