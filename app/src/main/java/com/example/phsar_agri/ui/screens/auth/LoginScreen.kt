package com.example.phsar_agri.ui.screens.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.screens.settings.LanguagePill
import com.example.phsar_agri.ui.theme.TextSecondary

/**
 * Log in with email or phone number, or Google.
 * onBack / onGuest = null → hide them (used inside the Profile tab).
 */
@Composable
fun LoginScreen(
    onEmailLoggedIn: () -> Unit,
    onSocialResult: (SignInResult) -> Unit,
    onSignUp: () -> Unit,
    onBack: (() -> Unit)? = null,
    onGuest: (() -> Unit)? = null,
    viewModel: LoginViewModel = viewModel(),
    phoneViewModel: PhoneLoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val phoneState by phoneViewModel.uiState.collectAsState()
    val activity = LocalContext.current.findActivity()
    val isPhone = looksLikePhone(uiState.identifier)

    // Email login done
    LaunchedEffect(uiState.emailLoggedIn) {
        if (uiState.emailLoggedIn) {
            viewModel.emailLoginHandled()
            onEmailLoggedIn()
        }
    }
    // Phone login done
    LaunchedEffect(phoneState.result) {
        phoneState.result?.let {
            phoneViewModel.resultHandled()
            onSocialResult(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // ----- Photo header with a wave -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.splash_harvest),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(WaveShape)
            )
            if (onBack != null) {
                CircleBackButton(
                    onClick = onBack,
                    modifier = Modifier.padding(16.dp)
                )
            }
            // EN | ខ្មែរ
            LanguagePill(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.welcome_back),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(24.dp))

            if (phoneState.step == PhoneStep.ENTER_CODE) {
                // ===== Phone: enter the SMS code =====
                Text(
                    stringResource(R.string.enter_code_sent_to, phoneState.sentTo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                AuthInputField(
                    value = phoneState.code,
                    onValueChange = phoneViewModel::onCodeChange,
                    placeholder = stringResource(R.string.six_digit_code),
                    iconRes = R.drawable.ic_lock,
                    keyboardType = KeyboardType.NumberPassword,
                    enabled = !phoneState.isLoading
                )
                Messages(error = phoneState.errorMessage, info = null)
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    text = if (phoneState.isLoading) stringResource(R.string.checking)
                    else stringResource(R.string.verify),
                    onClick = { if (!phoneState.isLoading) phoneViewModel.verifyCode() }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = phoneViewModel::changeNumber) {
                        Text(stringResource(R.string.change_number))
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { activity?.let { phoneViewModel.sendCode(it) } },
                        enabled = phoneState.resendSeconds == 0 && !phoneState.isLoading
                    ) {
                        Text(
                            if (phoneState.resendSeconds > 0)
                                stringResource(R.string.resend_in, phoneState.resendSeconds)
                            else stringResource(R.string.resend_code)
                        )
                    }
                }
            } else {
                // ===== Email or phone number =====
                AuthInputField(
                    value = uiState.identifier,
                    onValueChange = viewModel::onIdentifierChange,
                    placeholder = stringResource(R.string.email_or_phone),
                    iconRes = if (isPhone) R.drawable.ic_call else R.drawable.ic_mail,
                    keyboardType = KeyboardType.Email,
                    enabled = !uiState.isLoading && !phoneState.isLoading
                )

                if (isPhone) {
                    // Phone → no password, we send a code
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.phone_code_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Email → password
                    Spacer(Modifier.height(14.dp))
                    AuthInputField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        placeholder = stringResource(R.string.password),
                        iconRes = R.drawable.ic_lock,
                        isPassword = true,
                        enabled = !uiState.isLoading
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = viewModel::sendPasswordReset) {
                            Text(stringResource(R.string.forgot_password), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Messages(
                    error = if (isPhone) phoneState.errorMessage else uiState.errorMessage,
                    info = if (isPhone) null else uiState.infoMessage
                )
                Spacer(Modifier.height(16.dp))

                PrimaryButton(
                    text = when {
                        uiState.isLoading -> stringResource(R.string.logging_in)
                        phoneState.isLoading -> stringResource(R.string.sending_code)
                        isPhone -> stringResource(R.string.continue_text)
                        else -> stringResource(R.string.log_in)
                    },
                    onClick = {
                        if (isPhone) {
                            phoneViewModel.onPhoneChange(uiState.identifier)
                            activity?.let { phoneViewModel.sendCode(it) }
                        } else {
                            viewModel.loginWithEmail()
                        }
                    }
                )
            }

            // ----- Google -----
            Spacer(Modifier.height(28.dp))
            OrContinueWith()
            Spacer(Modifier.height(16.dp))
            GoogleCircleButton(onResult = onSocialResult)

            // ----- Sign up / guest -----
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.no_account),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                TextButton(onClick = onSignUp) {
                    Text(stringResource(R.string.sign_up), fontWeight = FontWeight.SemiBold)
                }
            }
            if (onGuest != null) {
                TextButton(onClick = onGuest) {
                    Text(stringResource(R.string.continue_as_guest), color = TextSecondary)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Messages(error: String?, info: String?) {
    error?.let {
        Spacer(Modifier.height(8.dp))
        Text(
            it,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }
    info?.let {
        Spacer(Modifier.height(8.dp))
        Text(
            it,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Phone sign-in needs the Activity (the app window). */
private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}