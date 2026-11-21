package com.arsen.medviser.data

import com.arsen.medviser.BuildConfig
import java.io.IOException
import java.net.CookieManager
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONTokener

data class CurrentUser(
    val id: String,
    val email: String? = null,
    val name: String? = null
)

data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val specialty: String,
    val professionalStatus: String,
    val workplace: String,
    val registryNumber: String?,
    val acceptedTerms: Boolean
)

class NeonAuthClient {
    private val authOrigin = "https://medviser-admin.vercel.app"
    private val cookies = CookieManager()

    suspend fun signUp(requestData: RegisterRequest): Result<Unit> = runCatching {
        val fullName = "${requestData.firstName.trim()} ${requestData.lastName.trim()}".trim()
        val body = JSONObject().apply {
            put("name", fullName)
            put("firstName", requestData.firstName.trim())
            put("lastName", requestData.lastName.trim())
            put("email", requestData.email.trim())
            put("password", requestData.password)
            put("specialty", requestData.specialty.trim())
            put("professionalStatus", requestData.professionalStatus.trim())
            put("workplace", requestData.workplace.trim())
            if (!requestData.registryNumber.isNullOrBlank()) {
                put("registryNumber", requestData.registryNumber.trim())
            }
            put("acceptedTerms", requestData.acceptedTerms)
        }
        request("sign-up/email", body)
        Unit
    }

    suspend fun signIn(email: String, password: String): Result<CurrentUser?> = runCatching {
        request(
            path = "sign-in/email",
            payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }
        )

        parseSessionUser(request("get-session"))
    }

    suspend fun verifyOtp(email: String, code: String): Result<Unit> = runCatching {
        request(
            path = "email-otp/verify-email",
            payload = JSONObject().apply {
                put("email", email.trim())
                put("otp", code.trim())
            }
        )
        Unit
    }

    suspend fun resendOtp(email: String): Result<Unit> = runCatching {
        request(
            path = "email-otp/send-verification-otp",
            payload = JSONObject().apply {
                put("email", email.trim())
                put("type", "email-verification")
            }
        )
        Unit
    }

    suspend fun getSessionUser(): Result<CurrentUser?> = runCatching {
        parseSessionUser(request("get-session"))
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        request("sign-out", JSONObject())
        cookies.cookieStore.removeAll()
        Unit
    }

    private fun parseSessionUser(sessionRaw: String): CurrentUser? {
        val response = JSONTokener(sessionRaw).nextValue() as? JSONObject ?: return null
        val session = response.optJSONObject("session") ?: return null
        if (session.length() == 0) return null

        val userObj = response.optJSONObject("user") ?: return null
        val userId = userObj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val email = userObj.optString("email").takeIf { it.isNotBlank() }
        val name = userObj.optString("name").takeIf { it.isNotBlank() }

        return CurrentUser(
            id = userId,
            email = email,
            name = name
        )
    }

    private suspend fun request(path: String, payload: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            val baseUrl = BuildConfig.AUTH_URL.trim().trimEnd('/')
            val cleanPath = path.trimStart('/')
            val url = URL("$baseUrl/$cleanPath")
            if (url.protocol != "https") {
                throw IOException("Neon Auth requires HTTPS")
            }

            val uri = url.toURI()
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = if (payload == null) "GET" else "POST"
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/json")
            }

            try {
                cookies.get(uri, emptyMap()).forEach { (header, values) ->
                    values.forEach { value -> connection.addRequestProperty(header, value) }
                }

                if (payload != null) {
                    val bytes = payload.toString().toByteArray(Charsets.UTF_8)
                    connection.doOutput = true
                    connection.setRequestProperty("Origin", authOrigin)
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.setFixedLengthStreamingMode(bytes.size)
                    connection.outputStream.use { it.write(bytes) }
                }

                val status = connection.responseCode
                if (status !in 200..299) {
                    val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    val errorCode = errorBody?.let {
                        runCatching { JSONObject(it).optString("code") }.getOrNull()
                    }?.takeIf { it.matches(Regex("[A-Z_][A-Z0-9_]{0,79}")) }
                    throw AuthHttpException(status, errorCode)
                }

                cookies.put(uri, connection.headerFields)
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }
}

class AuthHttpException(
    val status: Int,
    val code: String?
) : IOException("Auth HTTP $status${code?.let { " ($it)" } ?: ""}")