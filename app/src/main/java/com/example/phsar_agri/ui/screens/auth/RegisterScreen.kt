package com.example.phsar_agri.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.AppTextField
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLogIn: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    // ONE role only: "farmer", "buyer", or "" (nothing chosen yet)
    var selectedRole by rememberSaveable { mutableStateOf("") }

    val isFarmer = selectedRole == UserRole.FARMER

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onRegisterSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        AuthTopBar(onBack = onBack)
        Spacer(Modifier.height(20.dp))

        Text("Create your account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "One account. Farmer and Buyer, together.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Spacer(Modifier.height(24.dp))

        // ----- Role first, so the phone field can react to it -----
        Text("How do you want to start?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "You can add or switch to the other role anytime in Profile.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoleCard(
                title = "Farmer",
                description = "Sell your harvest to local buyers",
                selected = selectedRole == UserRole.FARMER,
                onSelect = { selectedRole = UserRole.FARMER; viewModel.clearError() },
                modifier = Modifier.weight(1f)
            )
            RoleCard(
                title = "Buyer",
                description = "Buy fresh products from farmers",
                selected = selectedRole == UserRole.BUYER,
                onSelect = { selectedRole = UserRole.BUYER; viewModel.clearError() },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(22.dp))

        AppTextField(
            label = "Full name", value = name,
            onValueChange = { name = it; viewModel.clearError() },
            placeholder = "Enter your full name",
            enabled = !uiState.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = "Email address", value = email,
            onValueChange = { email = it; viewModel.clearError() },
            placeholder = "you@example.com",
            keyboardType = KeyboardType.Email,
            enabled = !uiState.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = if (isFarmer) "Phone number" else "Phone number (optional)",
            value = phone,
            onValueChange = { phone = it; viewModel.clearError() },
            placeholder = "e.g. 012 345 678",
            keyboardType = KeyboardType.Phone,
            helperText = if (isFarmer) "Buyers will call you from your products and profile."
            else "Farmers can call you back about your orders.",
            enabled = !uiState.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = "Create a password", value = password,
            onValueChange = { password = it; viewModel.clearError() },
            placeholder = "At least 8 characters",
            isPassword = true,
            helperText = "Use at least 8 characters for your password.",
            enabled = !uiState.isLoading
        )

        uiState.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            ErrorMessage(it)
        }
        Spacer(Modifier.height(16.dp))

        Text(
            "By creating an account, you agree to the Terms of use and Privacy policy.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(16.dp))

        PrimaryButton(
            text = "Create Account",
            onClick = {
                val roles = if (selectedRole.isBlank()) emptySet() else setOf(selectedRole)
                viewModel.register(name, email, phone, password, roles)
            },
            isLoading = uiState.isLoading
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            TextButton(onClick = onLogIn) { Text("Log In") }
        }
        TextButton(
            onClick = onContinueAsGuest,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Continue as Guest")
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** Single-choice card for Farmer / Buyer (only one can be selected). */
@Composable
private fun RoleCard(
    title: String,
    description: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) AccentSurface else SurfaceWhite)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else BorderLight,
                shape = shape
            )
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}