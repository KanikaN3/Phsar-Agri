package com.example.phsar_agri.ui.screens.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.ui.components.AppTextField
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onCreateAccount: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onLoginSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        AuthTopBar(onBack = onBack)
        Spacer(Modifier.height(24.dp))

        Text("Welcome back", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "One account. Farmer and Buyer, together.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Spacer(Modifier.height(28.dp))

        AppTextField(
            label = "Email address",
            value = email,
            onValueChange = { email = it; viewModel.clearError() },
            placeholder = "you@example.com",
            keyboardType = KeyboardType.Email,
            enabled = !uiState.isLoading
        )
        Spacer(Modifier.height(16.dp))
        AppTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it; viewModel.clearError() },
            placeholder = "Enter your password",
            isPassword = true,
            enabled = !uiState.isLoading
        )

        // "Forgot password?" on the right, under the password field
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(
                onClick = { viewModel.sendPasswordReset(email) },
                enabled = !uiState.isLoading
            ) {
                Text("Forgot password?")
            }
        }

        // Red error
        uiState.errorMessage?.let {
            Spacer(Modifier.height(4.dp))
            ErrorMessage(it)
        }
        // Green message (reset email sent)
        uiState.infoMessage?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = "Log In",
            onClick = { viewModel.login(email, password) },
            isLoading = uiState.isLoading
        )
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = "Create Account",
            onClick = onCreateAccount,
            enabled = !uiState.isLoading
        )
        TextButton(
            onClick = onContinueAsGuest,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Continue as Guest")
        }
    }
}