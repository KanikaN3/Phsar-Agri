package com.example.phsar_agri.ui.screens.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.repository.SocialAuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

enum class PhoneStep { ENTER_PHONE, ENTER_CODE }

data class PhoneLoginUiState(
    val step: PhoneStep = PhoneStep.ENTER_PHONE,
    val phone: String = "",
    val code: String = "",
    val sentTo: String = "",          // +855... shown on the code step
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val resendSeconds: Int = 0,
    val result: SignInResult? = null  // DONE or NEEDS_PROFILE
)

/** Phone sign-in: send SMS code → check code → signed in. Works for real numbers and Firebase test numbers. */
class PhoneLoginViewModel(
    private val repo: SocialAuthRepository = SocialAuthRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhoneLoginUiState())
    val uiState: StateFlow<PhoneLoginUiState> = _uiState.asStateFlow()

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var timerJob: Job? = null

    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v, errorMessage = null) }

    fun onCodeChange(v: String) =
        _uiState.update { it.copy(code = v.filter { c -> c.isDigit() }.take(6), errorMessage = null) }

    /** Step 1: send the SMS code (test numbers: no SMS, the code is the one set in Firebase). */
    fun sendCode(activity: Activity) {
        val number = normalize(_uiState.value.phone)
        if (number == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid phone number, like 012 345 678.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            // Some phones read the SMS by themselves → sign in without typing
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signIn(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyPhoneError(e)) }
            }

            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                verificationId = id
                resendToken = token
                _uiState.update {
                    it.copy(step = PhoneStep.ENTER_CODE, sentTo = number, code = "", isLoading = false)
                }
                startResendTimer()
            }
        }

        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(number)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        resendToken?.let { builder.setForceResendingToken(it) }   // "Resend code"
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    /** Step 2: check the 6-digit code. */
    fun verifyCode() {
        val id = verificationId
        val code = _uiState.value.code
        when {
            id == null -> _uiState.update { it.copy(errorMessage = "Please send the code first.") }
            code.length != 6 -> _uiState.update { it.copy(errorMessage = "Enter the 6-digit code.") }
            else -> signIn(PhoneAuthProvider.getCredential(id, code))
        }
    }

    private fun signIn(credential: PhoneAuthCredential) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repo.signInWithCredential(credential)
                .onSuccess { hasProfile ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            result = if (hasProfile) SignInResult.DONE else SignInResult.NEEDS_PROFILE
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = friendlyPhoneError(e)) } }
        }
    }

    fun changeNumber() {
        timerJob?.cancel()
        verificationId = null
        resendToken = null
        _uiState.update {
            it.copy(step = PhoneStep.ENTER_PHONE, code = "", errorMessage = null, resendSeconds = 0)
        }
    }

    fun resultHandled() = _uiState.update { it.copy(result = null) }

    private fun startResendTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (s in 60 downTo 0) {
                _uiState.update { it.copy(resendSeconds = s) }
                if (s > 0) delay(1_000)
            }
        }
    }

    /** 012 345 678 → +85512345678 */
    private fun normalize(input: String): String? {
        val digits = input.filter { it.isDigit() }
        val number = when {
            input.trim().startsWith("+") -> "+$digits"
            digits.startsWith("855") -> "+$digits"
            digits.startsWith("0") -> "+855" + digits.drop(1)
            else -> "+855$digits"
        }
        return if (number.length in 11..14) number else null
    }

    private fun friendlyPhoneError(e: Throwable): String {
        val msg = e.message.orEmpty()
        return when {
            e is FirebaseAuthInvalidCredentialsException &&
                    e.errorCode == "ERROR_INVALID_VERIFICATION_CODE" -> "Wrong code. Check the SMS and try again."
            e is FirebaseAuthInvalidCredentialsException -> "This phone number doesn't look right."
            e is FirebaseTooManyRequestsException -> "Too many tries. Please wait a while and try again."
            e is FirebaseNetworkException -> "No internet connection. Please try again."
            msg.contains("BILLING", ignoreCase = true) ->
                "Real SMS needs Firebase's paid plan. For the demo, use a test number from Firebase."
            msg.contains("region", ignoreCase = true) ->
                "SMS to this country is turned off. Allow Cambodia in Firebase → SMS region policy."
            else -> msg.ifBlank { "Something went wrong. Please try again." }
        }
    }
}