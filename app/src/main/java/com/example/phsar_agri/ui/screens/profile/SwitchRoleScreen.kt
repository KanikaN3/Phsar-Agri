package com.example.phsar_agri.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.AppTextField
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.screens.auth.ErrorMessage
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun SwitchRoleScreen(
    user: User?,
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: RoleViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var phone by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.isDone) {
        if (uiState.isDone) onDone()
    }

    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
            }
            Text("Switch Role", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(16.dp))

        Text("One account. Two ways to connect.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Use Farmer and Buyer with the same account. Your profile, products and chats stay the same.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(20.dp))

        RoleOptionCard(
            title = "Farmer",
            description = "Post and manage your harvest listings",
            role = UserRole.FARMER,
            user = user,
            phone = phone,
            onPhoneChange = { phone = it; viewModel.clearError() },
            isLoading = uiState.isLoading,
            onSwitch = { viewModel.switchTo(it) },
            onActivate = { role, needsPhone -> viewModel.activate(role, phone, needsPhone) }
        )
        Spacer(Modifier.height(14.dp))
        RoleOptionCard(
            title = "Buyer",
            description = "Browse products and contact farmers",
            role = UserRole.BUYER,
            user = user,
            phone = phone,
            onPhoneChange = { phone = it; viewModel.clearError() },
            isLoading = uiState.isLoading,
            onSwitch = { viewModel.switchTo(it) },
            onActivate = { role, needsPhone -> viewModel.activate(role, phone, needsPhone) }
        )

        uiState.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            ErrorMessage(it)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    description: String,
    role: String,
    user: User,
    phone: String,
    onPhoneChange: (String) -> Unit,
    isLoading: Boolean,
    onSwitch: (String) -> Unit,
    onActivate: (role: String, needsPhone: Boolean) -> Unit
) {
    val isCurrent = user.activeRole == role
    val isActivated = role in user.roles
    val needsPhone = role == UserRole.FARMER && user.phoneNumber.isBlank()
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isCurrent) AccentSurface else SurfaceWhite, shape)
            .border(
                width = if (isCurrent) 2.dp else 1.dp,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else BorderLight,
                shape = shape
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f))
            if (isCurrent) {
                Text(
                    "Current role",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(SurfaceWhite, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            } else if (!isActivated) {
                Text("Not activated", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(12.dp))

        when {
            isCurrent -> Text(
                "You are using this role now.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            isActivated -> PrimaryButton(
                text = "Switch to $title",
                onClick = { onSwitch(role) },
                isLoading = isLoading
            )
            else -> {
                if (needsPhone) {
                    AppTextField(
                        label = "Phone number",
                        value = phone,
                        onValueChange = onPhoneChange,
                        placeholder = "e.g. 012 345 678",
                        keyboardType = KeyboardType.Phone,
                        helperText = "Farmers need a phone number so buyers can call you.",
                        enabled = !isLoading
                    )
                    Spacer(Modifier.height(10.dp))
                }
                PrimaryButton(
                    text = "Activate $title",
                    onClick = { onActivate(role, needsPhone) },
                    isLoading = isLoading
                )
            }
        }
    }
}