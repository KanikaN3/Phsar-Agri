package com.example.phsar_agri.ui.screens.auth

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.WarningAmber

@Composable
fun VerifyEmailScreen(
    onVerified: () -> Unit,
    onLogout: () -> Unit,
    viewModel: VerifyEmailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Texts read the Compose way (they switch with the app language)
    val confirmedText = stringResource(R.string.email_confirmed)
    val noEmailAppText = stringResource(R.string.no_email_app)
    val sentBefore = stringResource(R.string.verify_sent_before)
    val sentAfter = stringResource(R.string.verify_sent_after)

    // The phone's Back button does nothing here: confirm the email or log out
    BackHandler { }

    // As soon as the link is tapped, continue into the app
    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            AppMessages.success(confirmedText)   // green pop-up
            onVerified()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.check_inbox),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))

        // "We sent a link to [email]. Open it to confirm…" (email in bold)
        Text(
            buildAnnotatedString {
                append(sentBefore)
                append(" ")
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TextPrimary)) {
                    append(uiState.email)
                }
                append(sentAfter)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.waiting_confirmation),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(28.dp))

        // Open the phone's email app (Gmail etc.)
        PrimaryButton(
            text = stringResource(R.string.open_email_app),
            onClick = {
                val intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(intent) }
                    .onFailure { AppMessages.warning(noEmailAppText) }   // yellow pop-up
            }
        )
        Spacer(Modifier.height(10.dp))

        SecondaryButton(
            text = when {
                uiState.isSending -> stringResource(R.string.sending)
                uiState.resendSeconds > 0 -> stringResource(R.string.resend_email_in, uiState.resendSeconds)
                else -> stringResource(R.string.resend_email)
            },
            onClick = viewModel::send
        )

        Spacer(Modifier.height(12.dp))

        // 🟢 Good news (green)
        uiState.infoMessage?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }
        // 🔴 Something went wrong (red)
        uiState.errorMessage?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(16.dp))
        // 🟡 Tip / be careful (yellow)
        Text(
            stringResource(R.string.check_spam),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = WarningAmber,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))
        // 🔴 Wrong email → delete this unconfirmed account, then log out (red)
        TextButton(
            onClick = { viewModel.cancelSignUp(onLogout) },
            enabled = !uiState.isCancelling
        ) {
            if (uiState.isCancelling) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            } else {
                Text(
                    stringResource(R.string.wrong_email_logout),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}