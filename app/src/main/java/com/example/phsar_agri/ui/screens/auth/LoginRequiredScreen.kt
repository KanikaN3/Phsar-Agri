package com.example.phsar_agri.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary

/** Shown on the Chat tab for guests: icon + one line + Log in. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun LoginRequiredScreen(
    message: String,                  // not used anymore: the text comes from strings.xml (English/Khmer)
    onLogIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onKeepBrowsing: () -> Unit = {}   // not shown anymore: the bottom bar already lets guests leave
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(AccentSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_nav_chat),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.your_messages),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.chat_login_message),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))
        PrimaryButton(text = stringResource(R.string.log_in), onClick = onLogIn)
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onCreateAccount) {
            Text(stringResource(R.string.create_an_account), fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(48.dp))   // keeps the content a bit above center
    }
}