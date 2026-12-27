package com.example.phsar_agri.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.data.repository.SocialAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val role: String? = null,          // UserRole.FARMER or UserRole.BUYER
    val name: String = "",
    val identifier: String = "",       // email OR phone number
    val phone: String = "",            // contact phone (only for email sign-up)
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registered: Boolean = false,       // email sign-up done → "Check your inbox"
    val phoneRegistered: Boolean = false   // phone sign-up done → go in
)

/**
 * Sign up with email + password, or with a phone number (SMS code).
 * The SMS part itself is done by PhoneLoginViewModel.
 */
class RegisterViewModel(
    private val repo: SocialAuthRepository = SocialAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onRoleChange(role: String) = _uiState.update { it.copy(role = role, errorMessage = null) }
    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, errorMessage = null) }
    fun onIdentifierChange(v: String) = _uiState.update { it.copy(identifier = v, errorMessage = null) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v, errorMessage = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, errorMessage = null) }

    // ---------- Email sign-up ----------

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return
        val email = s.identifier.trim()
        val error = when {
            s.role == null -> "Choose Farmer or Buyer to continue."
            s.name.isBlank() -> "Enter your full name."
            !email.contains("@") || !email.contains(".") -> "Enter a valid email or phone number."
            s.role == UserRole.FARMER && s.phone.isBlank() -> "Farmers need a phone number so buyers can call you."
            s.password.length < 6 -> "Password must be at least 6 characters."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repo.registerWithEmail(s.name, email, s.password, s.phone, s.role!!)
                .onSuccess { _uiState.update { it.copy(isLoading = false, registered = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = friendlyAuthError(e)) } }
        }
    }

    fun registeredHandled() = _uiState.update { it.copy(registered = false) }

    // ---------- Phone sign-up ----------

    /** Check role + name before we send the SMS code. */
    fun readyForPhoneCode(): Boolean {
        val s = _uiState.value
        val error = when {
            s.role == null -> "Choose Farmer or Buyer to continue."
            s.name.isBlank() -> "Enter your full name."
            else -> null
        }
        _uiState.update { it.copy(errorMessage = error) }
        return error == null
    }

    /** Code is correct and this number is new → save the profile with the role and name from the form. */
    fun finishPhoneSignUp() {
        val s = _uiState.value
        val role = s.role ?: return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repo.createProfile(s.name, role, repo.suggestedPhone)   // login number = contact number
                .onSuccess { _uiState.update { it.copy(isLoading = false, phoneRegistered = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = friendlyAuthError(e)) } }
        }
    }

    fun phoneRegisteredHandled() = _uiState.update { it.copy(phoneRegistered = false) }
}