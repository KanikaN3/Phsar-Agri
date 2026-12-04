package com.example.phsar_agri.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoleUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDone: Boolean = false
)

class RoleViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoleUiState())
    val uiState: StateFlow<RoleUiState> = _uiState.asStateFlow()

    /** Role already activated → just switch. */
    fun switchTo(role: String) = perform { repo.switchActiveRole(role) }

    /** Role not activated yet → add it (farmers must give a phone number). */
    fun activate(role: String, phone: String, needsPhone: Boolean) {
        if (needsPhone && phone.isBlank()) {
            _uiState.value = RoleUiState(errorMessage = "Add your phone number so buyers can call you.")
            return
        }
        perform { repo.activateRole(role, phone) }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    private fun perform(action: suspend () -> Result<Unit>) {
        _uiState.value = RoleUiState(isLoading = true)
        viewModelScope.launch {
            action()
                .onSuccess { _uiState.value = RoleUiState(isDone = true) }
                .onFailure { _uiState.value = RoleUiState(errorMessage = it.message ?: "Something went wrong. Please try again.") }
        }
    }
}