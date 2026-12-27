package com.example.phsar_agri.ui.screens.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onSocialResult: (SignInResult) -> Unit,
    onLogIn: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel(),
    phoneViewModel: PhoneLoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val phoneState by phoneViewModel.uiState.collectAsState()
    val activity = LocalContext.current.findActivityForRegister()
    val isPhone = looksLikePhone(uiState.identifier)
    val busy = uiState.isLoading || phoneState.isLoading

    // Email sign-up done → "Check your inbox"
    LaunchedEffect(uiState.registered) {
        if (uiState.registered) {
            viewModel.registeredHandled()
            onRegistered()
        }
    }
    // Phone code correct
    LaunchedEffect(phoneState.result) {
        phoneState.result?.let { result ->
            phoneViewModel.resultHandled()
            if (result == SignInResult.NEEDS_PROFILE) {
                viewModel.finishPhoneSignUp()   // new number → save role + name
            } else {
                onSocialResult(result)          // number already had an account → just log in
            }
        }
    }
    // Phone sign-up done
    LaunchedEffect(uiState.phoneRegistered) {
        if (uiState.phoneRegistered) {
            viewModel.phoneRegisteredHandled()
            onSocialResult(SignInResult.DONE)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth()) {
            CircleBackButton(onClick = onBack, modifier = Modifier.background(AccentSurface, RoundedCornerShape(50)))
        }
        Spacer(Modifier.height(8.dp))

        Text(
            stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.register_subtitle),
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
                enabled = !busy
            )
            ErrorText(uiState.errorMessage ?: phoneState.errorMessage)
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = when {
                    phoneState.isLoading -> stringResource(R.string.checking)
                    uiState.isLoading -> stringResource(R.string.creating_account)
                    else -> stringResource(R.string.verify)
                },
                onClick = {
                    if (!busy) phoneViewModel.verifyCode()
                }
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = phoneViewModel::changeNumber, enabled = !busy) {
                    Text(stringResource(R.string.change_number))
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { activity?.let { phoneViewModel.sendCode(it) } },
                    enabled = phoneState.resendSeconds == 0 && !busy
                ) {
                    Text(
                        if (phoneState.resendSeconds > 0) stringResource(R.string.resend_in, phoneState.resendSeconds)
                        else stringResource(R.string.resend_code)
                    )
                }
            }
        } else {
            // ----- Role -----
            Text(
                stringResource(R.string.i_want_to),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoleCard(
                    title = stringResource(R.string.role_farmer),
                    subtitle = stringResource(R.string.farmer_subtitle),
                    selected = uiState.role == UserRole.FARMER,
                    onClick = { viewModel.onRoleChange(UserRole.FARMER) },
                    modifier = Modifier.weight(1f)
                )
                RoleCard(
                    title = stringResource(R.string.role_buyer),
                    subtitle = stringResource(R.string.buyer_subtitle),
                    selected = uiState.role == UserRole.BUYER,
                    onClick = { viewModel.onRoleChange(UserRole.BUYER) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            // ----- Fields -----
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AuthInputField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    placeholder = stringResource(R.string.full_name),
                    iconRes = R.drawable.ic_nav_profile,
                    enabled = !busy
                )
                AuthInputField(
                    value = uiState.identifier,
                    onValueChange = viewModel::onIdentifierChange,
                    placeholder = stringResource(R.string.email_or_phone),
                    iconRes = if (isPhone) R.drawable.ic_call else R.drawable.ic_mail,
                    keyboardType = KeyboardType.Email,
                    enabled = !busy
                )
                if (!isPhone) {
                    // Email sign-up: contact phone + password
                    AuthInputField(
                        value = uiState.phone,
                        onValueChange = viewModel::onPhoneChange,
                        placeholder = if (uiState.role == UserRole.FARMER) stringResource(R.string.phone_number)
                        else stringResource(R.string.phone_number_optional),
                        iconRes = R.drawable.ic_call,
                        keyboardType = KeyboardType.Phone,
                        enabled = !busy
                    )
                    AuthInputField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        placeholder = stringResource(R.string.password_min),
                        iconRes = R.drawable.ic_lock,
                        isPassword = true,
                        enabled = !busy
                    )
                }
            }

            ErrorText(uiState.errorMessage ?: if (isPhone) phoneState.errorMessage else null)

            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = when {
                    uiState.isLoading -> stringResource(R.string.creating_account)
                    phoneState.isLoading -> stringResource(R.string.sending_code)
                    isPhone -> stringResource(R.string.send_code)
                    else -> stringResource(R.string.sign_up)
                },
                onClick = {
                    if (!busy) {
                        if (isPhone) {
                            if (viewModel.readyForPhoneCode()) {
                                phoneViewModel.onPhoneChange(uiState.identifier)
                                activity?.let { phoneViewModel.sendCode(it) }
                            }
                        } else {
                            viewModel.register()
                        }
                    }
                }
            )

            Spacer(Modifier.height(8.dp))
            Text(
                if (isPhone) stringResource(R.string.phone_code_hint)
                else stringResource(R.string.email_link_hint),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        // ----- Google -----
        Spacer(Modifier.height(24.dp))
        OrContinueWith()
        Spacer(Modifier.height(16.dp))
        GoogleCircleButton(onResult = onSocialResult)

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            TextButton(onClick = onLogIn) {
                Text(stringResource(R.string.log_in), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ErrorText(message: String?) {
    message?.let {
        Spacer(Modifier.height(10.dp))
        Text(
            it,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Farmer / Buyer card. Green border when selected. */
@Composable
private fun RoleCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) AccentSurface else SurfaceWhite)
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primary else BorderLight,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.primary else TextPrimary
        )
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

/** Phone sign-up needs the Activity (the app window). */
private fun Context.findActivityForRegister(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}