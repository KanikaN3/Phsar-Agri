package com.example.phsar_agri.ui.screens.profile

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun GuestProfileScreen(
    onLogIn: () -> Unit,
    onCreateAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AccentSurface, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Text(
                "Welcome to Phsar-Agri",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "You're browsing as a guest. Log in to chat with farmers, post products and manage your profile.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(text = "Log In", onClick = onLogIn)
            Spacer(Modifier.height(10.dp))
            SecondaryButton(text = "Create Account", onClick = onCreateAccount)
        }
        Spacer(Modifier.height(24.dp))

        InfoBlock(
            title = "Explore without an account",
            text = "Browse products, search, view market prices and call farmers — no login needed."
        )
        Spacer(Modifier.height(16.dp))
        InfoBlock(
            title = "One account for both roles",
            text = "Use Farmer and Buyer with the same account and switch any time."
        )
    }
}

@Composable
private fun InfoBlock(title: String, text: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}