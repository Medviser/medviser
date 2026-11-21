package com.arsen.medviser.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arsen.medviser.data.AuthHttpException
import com.arsen.medviser.data.CurrentUser
import com.arsen.medviser.data.NeonAuthClient
import com.arsen.medviser.data.RegisterRequest
import java.io.IOException
import kotlinx.coroutines.launch
import org.json.JSONException

class AuthViewModel(
    private val authClient: NeonAuthClient = NeonAuthClient()
) : ViewModel() {

    var isSubmitting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    var pendingVerificationEmail by mutableStateOf<String?>(null)
        private set

    var currentUser by mutableStateOf<CurrentUser?>(null)
        private set

    var isAuthenticated by mutableStateOf(false)
        private set

    var loginSucceeded by mutableStateOf(false)
        private set

    fun login(email: String, password: String, rememberMe: Boolean = false) {
        if (isSubmitting) return
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            errorMessage = "Լրացրեք հեռախոսահամարը/էլ․ փոստը և գաղտնաբառը։"
            return
        }

        executeAuth("Չհաջողվեց մուտք գործել։") {
            val user = authClient.signIn(cleanEmail, password).getOrThrow()
            if (user == null) {
                currentUser = null
                isAuthenticated = false
                loginSucceeded = false
                errorMessage = "Չհաջողվեց հաստատել մուտքի սեսիան։"
            } else {
                currentUser = user.copy(email = user.email ?: cleanEmail)
                isAuthenticated = true
                loginSucceeded = true
                if (rememberMe) {
                    infoMessage = "Սեսիան պահպանված է։"
                }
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
        if (isSubmitting) return
        val cleanFirst = firstName.trim()
        val cleanLast = lastName.trim()
        val cleanEmail = email.trim()
        val cleanSpecialty = specialty.trim()
        val cleanStatus = professionalStatus.trim()
        val cleanWorkplace = workplace.trim()

        if (
            cleanFirst.isEmpty() ||
            cleanLast.isEmpty() ||
            cleanEmail.isEmpty() ||
            password.length < 8 ||
            cleanSpecialty.isEmpty() ||
            cleanStatus.isEmpty() ||
            cleanWorkplace.isEmpty() ||
            !acceptedTerms
        ) {
            errorMessage = "Լրացրեք բոլոր պարտադիր դաշտերը (գաղտնաբառը՝ առնվազն 8 նիշ) և հաստատեք պայմանները։"
            return
        }

        val payload = RegisterRequest(
            firstName = cleanFirst,
            lastName = cleanLast,
            email = cleanEmail,
            password = password,
            specialty = cleanSpecialty,
            professionalStatus = cleanStatus,
            workplace = cleanWorkplace,
            registryNumber = registryNumber.trim().ifEmpty { null },
            acceptedTerms = acceptedTerms
        )

        executeAuth("Չհաջողվեց գրանցվել։") {
            authClient.signUp(payload).getOrThrow()
            pendingVerificationEmail = cleanEmail
            infoMessage = "Հաստատման կոդն ուղարկվել է $cleanEmail հասցեին։"
        }
    }

    fun openVerification(email: String) {
        if (isSubmitting) return
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            errorMessage = "Նախ մուտքագրեք էլ․ փոստը կամ հեռախոսահամարը։"
            return
        }
        clearMessages()
        pendingVerificationEmail = cleanEmail
    }

    fun verifyOtp(code: String, onVerified: () -> Unit) {
        if (isSubmitting) return
        val target = pendingVerificationEmail ?: return
        val cleanCode = code.trim()
        if (cleanCode.isEmpty()) {
            errorMessage = "Մուտքագրեք հաստատման կոդը։"
            return
        }

        executeAuth("Չհաջողվեց հաստատել կոդը։") {
            authClient.verifyOtp(target, cleanCode).getOrThrow()
            pendingVerificationEmail = null
            infoMessage = "Հաշիվը հաջողությամբ հաստատվեց։"
            onVerified()
        }
    }

    fun resendOtp() {
        if (isSubmitting) return
        val target = pendingVerificationEmail ?: return

        executeAuth("Չհաջողվեց կրկին ուղարկել կոդը։") {
            authClient.resendOtp(target).getOrThrow()
            infoMessage = "Կոդը նորից ուղարկվեց։ Ստուգեք նաև Spam բաժինը։"
        }
    }

    fun refreshSession() {
        if (isSubmitting) return
        viewModelScope.launch {
            authClient.getSessionUser()
                .onSuccess { user ->
                    currentUser = user
                    isAuthenticated = user != null
                }
                .onFailure {
                    currentUser = null
                    isAuthenticated = false
                }
        }
    }

    fun logout() {
        if (isSubmitting) return
        executeAuth("Չհաջողվեց դուրս գալ համակարգից։") {
            authClient.signOut().getOrThrow()
            currentUser = null
            isAuthenticated = false
            loginSucceeded = false
            pendingVerificationEmail = null
        }
    }

    fun consumeLoginSuccess() {
        loginSucceeded = false
    }

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }

    private fun executeAuth(defaultError: String, block: suspend () -> Unit) {
        if (isSubmitting) return
        clearMessages()
        isSubmitting = true
        viewModelScope.launch {
            try {
                block()
            } catch (e: AuthHttpException) {
                val codePart = e.code?.let { " · $it" }.orEmpty()
                errorMessage = when {
                    e.code == "EMAIL_NOT_VERIFIED" -> "Նախ հաստատեք ձեր էլ․ փոստը։"
                    e.status == 429 -> "Չափազանց շատ հարցումներ։ Փորձեք ավելի ուշ։"
                    else -> "$defaultError (HTTP ${e.status}$codePart)"
                }
            } catch (_: IOException) {
                errorMessage = "Չհաջողվեց կապվել Neon Auth սերվերին։ Ստուգեք ինտերնետ կապը։"
            } catch (_: JSONException) {
                errorMessage = "Սերվերի պատասխանի ֆորմատը սխալ է։"
            } catch (e: Exception) {
                errorMessage = e.message ?: defaultError
            } finally {
                isSubmitting = false
            }
        }
    }
}