package com.example.phsar_agri.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.repository.SocialAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What happens after Google or phone sign-in. */
enum class SignInResult {
    DONE,           // profile exists → into the app
    NEEDS_PROFILE   // first time → "Complete your profile"
}

data class SignInOptionsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val result: SignInResult? = null
)

class SignInOptionsViewModel(
    private val repo: SocialAuthRepository = SocialAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInOptionsUiState())
    val uiState: StateFlow<SignInOptionsUiState> = _uiState.asStateFlow()

    fun startGoogle() = _uiState.update { it.copy(isLoading = true, errorMessage = null) }

    /** Google gave us a token → sign in to Firebase with it. */
    fun onGoogleToken(idToken: String) {
        viewModelScope.launch {
            repo.signInWithGoogle(idToken)
                .onSuccess { hasProfile ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            result = if (hasProfile) SignInResult.DONE else SignInResult.NEEDS_PROFILE
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Google sign-in failed. Please try again.")
                    }
                }
        }
    }

    /** message = null means the user just closed the Google window (no error to show). */
    fun onGoogleFailed(message: String?) =
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }

    fun resultHandled() = _uiState.update { it.copy(result = null) }
}