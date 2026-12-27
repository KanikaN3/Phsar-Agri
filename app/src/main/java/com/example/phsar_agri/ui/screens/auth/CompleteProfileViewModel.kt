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

data class CompleteProfileUiState(
    val name: String = "",
    val phone: String = "",
    val role: String? = null,          // UserRole.FARMER or UserRole.BUYER
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isDone: Boolean = false
)

class CompleteProfileViewModel(
    private val repo: SocialAuthRepository = SocialAuthRepository()
) : ViewModel() {

    // Fill in what we already know: name from Google, number from phone sign-in
    private val _uiState = MutableStateFlow(
        CompleteProfileUiState(name = repo.suggestedName, phone = repo.suggestedPhone)
    )
    val uiState: StateFlow<CompleteProfileUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, errorMessage = null) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v, errorMessage = null) }
    fun onRoleChange(role: String) = _uiState.update { it.copy(role = role, errorMessage = null) }

    fun save() {
        val s = _uiState.value
        if (s.isSaving) return
        val error = when {
            s.name.isBlank() -> "Enter your name."
            s.role == null -> "Choose Farmer or Buyer to continue."
            s.role == UserRole.FARMER && s.phone.isBlank() -> "Farmers need a phone number so buyers can call you."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            repo.createProfile(s.name, s.role!!, s.phone)
                .onSuccess { _uiState.update { it.copy(isSaving = false, isDone = true) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = e.message ?: "Could not save. Please try again.")
                    }
                }
        }
    }
}