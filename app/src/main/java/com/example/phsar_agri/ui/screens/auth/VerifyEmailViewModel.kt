package com.example.phsar_agri.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.repository.EmailVerificationRepository
import com.example.phsar_agri.data.repository.PendingProfile
import com.example.phsar_agri.data.repository.SocialAuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VerifyEmailUiState(
    val email: String = "",
    val isSending: Boolean = false,
    val resendSeconds: Int = 0,        // countdown before "Resend" works again
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val isVerified: Boolean = false,
    val isCancelling: Boolean = false  // deleting the wrong account
)

class VerifyEmailViewModel(
    private val repo: EmailVerificationRepository = EmailVerificationRepository(),
    private val authRepo: SocialAuthRepository = SocialAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyEmailUiState(email = repo.email))
    val uiState: StateFlow<VerifyEmailUiState> = _uiState.asStateFlow()

    init {
        if (repo.isVerified) {
            onConfirmed()
        } else {
            send()              // send the link as soon as the screen opens
            watchForVerification()
        }
    }

    /** Every 3 seconds, check if the user tapped the link in their email. */
    private fun watchForVerification() {
        viewModelScope.launch {
            while (!_uiState.value.isVerified && !_uiState.value.isCancelling) {
                delay(3_000)
                repo.checkVerified().onSuccess { verified ->
                    if (verified) onConfirmed()
                }
            }
        }
    }

    /** Email confirmed → NOW save the profile to Firestore, then continue into the app. */
    private fun onConfirmed() {
        viewModelScope.launch {
            authRepo.createPendingProfileIfNeeded()   // if it fails, "Complete your profile" asks instead
            _uiState.update { it.copy(isVerified = true) }
        }
    }

    /** Sends (or re-sends) the confirmation email, then waits 60 seconds before allowing another. */
    fun send() {
        if (_uiState.value.isSending || _uiState.value.resendSeconds > 0) return
        _uiState.update { it.copy(isSending = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            repo.sendVerificationEmail()
                .onSuccess {
                    _uiState.update { it.copy(isSending = false, infoMessage = "Email sent. Check your inbox.") }
                    startCountdown()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isSending = false, errorMessage = friendlyMessage(e)) }
                    startCountdown()
                }
        }
    }

    /** "Wrong email?" → delete this unconfirmed account, then log out (onDone). */
    fun cancelSignUp(onDone: () -> Unit) {
        if (_uiState.value.isCancelling) return
        _uiState.update { it.copy(isCancelling = true, errorMessage = null) }
        viewModelScope.launch {
            repo.deleteUnverifiedAccount()   // if it fails we still log out — the account stays blocked anyway
            PendingProfile.clear()
            onDone()
        }
    }

    private fun startCountdown() {
        viewModelScope.launch {
            for (s in 60 downTo 1) {
                _uiState.update { it.copy(resendSeconds = s) }
                delay(1_000)
            }
            _uiState.update { it.copy(resendSeconds = 0) }
        }
    }

    private fun friendlyMessage(e: Throwable): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("blocked", ignoreCase = true) || msg.contains("TOO_MANY", ignoreCase = true) ->
                "Too many emails sent. Please wait a few minutes, then try again."
            msg.contains("network", ignoreCase = true) -> "No internet connection. Please try again."
            msg.isNotBlank() -> msg
            else -> "Could not send the email. Please try again."
        }
    }
}