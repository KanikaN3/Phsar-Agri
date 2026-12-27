package com.example.phsar_agri.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.repository.SocialAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val identifier: String = "",      // email OR phone number
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val emailLoggedIn: Boolean = false
)

/** Only digits (no letters, no @) → it's a phone number. */
fun looksLikePhone(text: String): Boolean =
    text.isNotBlank() && text.none { it.isLetter() || it == '@' } && text.count { it.isDigit() } >= 3

/** Email login + forgot password. (Phone login uses PhoneLoginViewModel, Google uses GoogleCircleButton.) */
class LoginViewModel(
    private val repo: SocialAuthRepository = SocialAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onIdentifierChange(text: String) =
        _uiState.update { it.copy(identifier = text, errorMessage = null, infoMessage = null) }

    fun onPasswordChange(text: String) =
        _uiState.update { it.copy(password = text, errorMessage = null, infoMessage = null) }

    fun loginWithEmail() {
        val s = _uiState.value
        val email = s.identifier.trim()
        val error = when {
            !email.contains("@") || !email.contains(".") -> "Enter a valid email or phone number."
            s.password.isBlank() -> "Enter your password."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            repo.loginWithEmail(email, s.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, emailLoggedIn = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = friendlyAuthError(e)) } }
        }
    }

    fun sendPasswordReset() {
        val email = _uiState.value.identifier.trim()
        if (!email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Type your email above, then tap Forgot password.") }
            return
        }
        viewModelScope.launch {
            repo.sendPasswordReset(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            errorMessage = null,
                            infoMessage = "If this email has an account, we sent a reset link. Check your inbox and spam folder."
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = friendlyAuthError(e)) } }
        }
    }

    fun emailLoginHandled() = _uiState.update { it.copy(emailLoggedIn = false) }
}