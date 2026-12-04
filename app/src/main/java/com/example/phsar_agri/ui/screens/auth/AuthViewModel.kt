package com.example.phsar_agri.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.data.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the Log In / Create Account screens need to show. */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,     // green success message (e.g. reset email sent)
    val isSuccess: Boolean = false
)

class AuthViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val error = when {
            email.isBlank() || password.isBlank() -> "Enter your email and password."
            !isValidEmail(email) -> "Enter a valid email address."
            else -> null
        }
        if (error != null) {
            _uiState.value = AuthUiState(errorMessage = error)
            return
        }

        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            repo.login(email, password)
                .onSuccess { _uiState.value = AuthUiState(isSuccess = true) }
                .onFailure { _uiState.value = AuthUiState(errorMessage = friendlyMessage(it)) }
        }
    }

    fun register(
        name: String,
        email: String,
        phoneNumber: String,
        password: String,
        roles: Set<String>
    ) {
        val error = when {
            name.isBlank() -> "Enter your full name."
            !isValidEmail(email) -> "Enter a valid email address."
            password.length < 8 -> "Use at least 8 characters for your password."
            roles.isEmpty() -> "Choose Farmer or Buyer to continue."
            UserRole.FARMER in roles && phoneNumber.isBlank() ->
                "Farmers need a phone number so buyers can call you."
            else -> null
        }
        if (error != null) {
            _uiState.value = AuthUiState(errorMessage = error)
            return
        }

        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            repo.register(name, email, password, phoneNumber, roles.toList())
                .onSuccess { _uiState.value = AuthUiState(isSuccess = true) }
                .onFailure { _uiState.value = AuthUiState(errorMessage = friendlyMessage(it)) }
        }
    }

    /** "Forgot password?" → Firebase emails a reset link. */
    fun sendPasswordReset(email: String) {
        if (!isValidEmail(email)) {
            _uiState.value = AuthUiState(
                errorMessage = "Type your email address above, then tap \"Forgot password?\"."
            )
            return
        }

        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            repo.sendPasswordReset(email)
                .onSuccess {
                    // We don't say whether the account exists (protects users' privacy)
                    _uiState.value = AuthUiState(

                            infoMessage = "Reset link sent. Please check your email."

                    )
                }
                .onFailure { _uiState.value = AuthUiState(errorMessage = friendlyMessage(it)) }
        }
    }

    /** Call when the user starts typing again, so old messages disappear. */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    private fun isValidEmail(email: String) =
        Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    /** Turn Firebase's technical errors into simple messages for users. */
    private fun friendlyMessage(e: Throwable): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 8 characters."
        is FirebaseAuthInvalidCredentialsException -> "Email or password is incorrect."
        is FirebaseAuthInvalidUserException -> "No account found with this email."
        is FirebaseAuthUserCollisionException -> "This email is already registered. Try logging in."
        is FirebaseNetworkException -> "No internet connection. Please try again."
        else -> e.message ?: "Something went wrong. Please try again."
    }
}