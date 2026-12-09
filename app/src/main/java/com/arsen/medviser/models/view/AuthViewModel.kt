package com.arsen.medviser.models.view

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arsen.medviser.data.KtorAuthApi
import com.arsen.medviser.data.LoginRequest
import com.arsen.medviser.data.RegisterRequest
import com.arsen.medviser.data.SendVerificationRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Retrofit

data class AuthUser(
    val id: String,
    val email: String,
    val name: String
)

class AuthViewClient(
    retrofit: Retrofit,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
) {
    private val api: KtorAuthApi = retrofit.create(KtorAuthApi::class.java)

    var isSubmitting by mutableStateOf(false)
        private set

    var currentUser by mutableStateOf<AuthUser?>(null)
        private set

    var loginSucceeded by mutableStateOf(false)
        private set

    var pendingVerificationEmail by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    var cachedJwt by mutableStateOf<String?>(null)
        private set

    fun consumeLoginSuccess() {
        loginSucceeded = false
    }

    fun openVerification(email: String) {
        errorMessage = null
        infoMessage = null
        pendingVerificationEmail = email.trim()
    }

    fun login(email: String, password: String, rememberMe: Boolean = true) {
        scope.launch {
            isSubmitting = true
            errorMessage = null
            infoMessage = null
            try {
                val res = api.login(
                    LoginRequest(
                        email = email.trim(),
                        password = password,
                        rememberMe = rememberMe
                    )
                )
                val bodyStr = res.body()?.string()
                if (res.isSuccessful) {
                    currentUser = parseUserFromJson(bodyStr) ?: currentUser
                    val tokenRes = api.getJwtToken()
                    if (tokenRes.isSuccessful) {
                        cachedJwt = tokenRes.body()?.token
                    }
                    loginSucceeded = true
                } else {
                    val errorBody = res.errorBody()?.string()

                    Log.e(
                        "MedviserAuth",
                        "Login failed: HTTP ${res.code()}"
                    )

                    errorMessage = parseErrorMessage(
                        res.code(),
                        errorBody
                    )

                    // Փորձնական հաշվի դեպքում ժամանակավորապես
                    // ստուգել նաև errorBody-ն debugger-ով։
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Ցանցային սխալ մուտքի ժամանակ"
            } finally {
                isSubmitting = false
            }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        specialty: String,
        professionalStatus: String,
        workplace: String,
        registryNumber: String,
        acceptedTerms: Boolean
    ) {
        if (!acceptedTerms) {
            errorMessage = "Խնդրում ենք հաստատել օգտագործման պայմանները"
            return
        }
        val cleanEmail = email.trim()
        val fullName = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { cleanEmail.substringBefore("@") }

        scope.launch {
            isSubmitting = true
            errorMessage = null
            infoMessage = null
            try {
                val res = api.register(
                    RegisterRequest(
                        name = fullName,
                        email = cleanEmail,
                        password = password,
                        firstName = firstName.trim().ifBlank { null },
                        lastName = lastName.trim().ifBlank { null },
                        specialty = specialty.ifBlank { null },
                        professionalStatus = professionalStatus.ifBlank { null },
                        workplace = workplace.trim().ifBlank { null },
                        registryNumber = registryNumber.trim().ifBlank { null }
                    )
                )
                if (res.isSuccessful) {
                    val verifyRes = api.sendVerification(SendVerificationRequest(email = cleanEmail))
                    pendingVerificationEmail = cleanEmail
                    infoMessage = if (verifyRes.isSuccessful) {
                        "Հաստատման հղումն ուղարկվել է $cleanEmail հասցեին։ Ստուգեք փոստարկղը։"
                    } else {
                        "Հաշիվը ստեղծվեց, սակայն հղում ուղարկելիս խնդիր եղավ (${verifyRes.code()})։ Փորձեք նորից ուղարկել։"
                    }
                } else {
                    errorMessage = parseErrorMessage(res.code(), res.errorBody()?.string())
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Ցանցային սխալ գրանցման ժամանակ"
            } finally {
                isSubmitting = false
            }
        }
    }

    fun resendVerificationLink() {
        val targetEmail = pendingVerificationEmail ?: return
        scope.launch {
            isSubmitting = true
            errorMessage = null
            infoMessage = null
            try {
                val res = api.sendVerification(SendVerificationRequest(email = targetEmail))
                if (res.isSuccessful) {
                    infoMessage = "Հաստատման հղումը կրկին ուղարկվեց $targetEmail հասցեին"
                } else {
                    errorMessage = parseErrorMessage(res.code(), res.errorBody()?.string())
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Չհաջողվեց ուղարկել հաստատման հղումը"
            } finally {
                isSubmitting = false
            }
        }
    }

    fun refreshSession() {
        scope.launch {
            isSubmitting = true

            try {
                val res = api.getSession()
                if (res.isSuccessful) {
                    val parsed = parseUserFromJson(res.body()?.string())

                    currentUser = parsed

                    if (parsed != null) {
                        val tokenRes = api.getJwtToken()

                        cachedJwt = if (tokenRes.isSuccessful) {
                            tokenRes.body()?.token
                        } else {
                            null
                        }
                    } else {
                        cachedJwt = null
                    }
                } else if (res.code() == 401) {
                    currentUser = null
                    cachedJwt = null
                }
            } catch (_: Exception) {
                // Ժամանակավոր ցանցային սխալի դեպքում
                // չենք ջնջում session-ի local վիճակը։
            } finally {
                isSubmitting = false
            }
        }
    }

    suspend fun fetchSecret(): String? {
        val token = cachedJwt ?: run {
            val tokenRes = api.getJwtToken()
            if (tokenRes.isSuccessful) tokenRes.body()?.token?.also { cachedJwt = it } else null
        } ?: return null

        val secretRes = api.getSecret("Bearer $token")
        return if (secretRes.isSuccessful) secretRes.body()?.string() else null
    }

    fun logout() {
        scope.launch {
            isSubmitting = true
            errorMessage = null
            infoMessage = null
            try {
                api.logout()
            } catch (_: Exception) {
                // Նույնիսկ ցանցային խնդրի դեպքում մաքրում ենք local session վիճակը
            } finally {
                currentUser = null
                cachedJwt = null
                loginSucceeded = false
                isSubmitting = false
            }
        }
    }

    private fun parseUserFromJson(rawJson: String?): AuthUser? {
        if (rawJson.isNullOrBlank()) return null
        return try {
            val root = JSONObject(rawJson)
            val userObj = root.optJSONObject("user") ?: root
            val id = userObj.optString("id").orEmpty()
            val name = userObj.optString("name").orEmpty()
            val email = userObj.optString("email").orEmpty()
            if (id.isNotBlank() || email.isNotBlank()) {
                AuthUser(id = id, email = email, name = name)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseErrorMessage(code: Int, errorBody: String?): String {
        if (!errorBody.isNullOrBlank()) {
            try {
                val obj = JSONObject(errorBody)
                val msg = obj.optString("message").ifBlank { obj.optString("error") }
                if (msg.isNotBlank()) return msg
            } catch (_: Exception) {
                // Ոչ JSON տեքստի դեպքում ընկնում ենք ներքև
            }
        }
        return "Հարցումը ձախողվեց ($code)"
    }

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }

    fun clearVerification() {
        pendingVerificationEmail = null
        errorMessage = null
        infoMessage = null
    }
}