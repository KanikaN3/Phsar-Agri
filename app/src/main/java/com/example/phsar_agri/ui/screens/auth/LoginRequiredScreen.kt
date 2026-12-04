package com.example.phsar_agri.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.TextSecondary

/** Shown when a guest opens a feature that needs an account (Chat, Sell, Reviews...). */
@Composable
fun LoginRequiredScreen(
    message: String,
    onLogIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onKeepBrowsing: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text("Log in to continue", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AccentSurface, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Text(
                "A little connection goes a long way",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(Modifier.height(24.dp))

        PrimaryButton(text = "Log In", onClick = onLogIn)
        Spacer(Modifier.height(12.dp))
        SecondaryButton(text = "Create Account", onClick = onCreateAccount)
        TextButton(
            onClick = onKeepBrowsing,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Keep browsing as Guest")
        }
    }
}