package com.example.phsar_agri.ui.screens.auth

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary

/** First time with Google or phone: choose Farmer/Buyer and add name + phone. */
@Composable
fun CompleteProfileScreen(
    onDone: () -> Unit,
    onLogout: () -> Unit,
    viewModel: CompleteProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Back does nothing: finish the profile or log out
    BackHandler { }

    LaunchedEffect(uiState.isDone) {
        if (uiState.isDone) onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                stringResource(R.string.complete_profile_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.complete_profile_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // ----- Role -----
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.i_want_to),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            RoleOption(
                title = stringResource(R.string.role_farmer),
                subtitle = stringResource(R.string.farmer_subtitle),
                selected = uiState.role == UserRole.FARMER,
                onClick = { viewModel.onRoleChange(UserRole.FARMER) }
            )
            RoleOption(
                title = stringResource(R.string.role_buyer),
                subtitle = stringResource(R.string.buyer_subtitle_long),
                selected = uiState.role == UserRole.BUYER,
                onClick = { viewModel.onRoleChange(UserRole.BUYER) }
            )
            Text(
                stringResource(R.string.add_role_later),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // ----- Name -----
        Field(
            label = stringResource(R.string.full_name),
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            keyboardType = KeyboardType.Text
        )

        // ----- Phone -----
        Field(
            label = if (uiState.role == UserRole.FARMER) stringResource(R.string.phone_number)
            else stringResource(R.string.phone_number_optional),
            value = uiState.phone,
            onValueChange = viewModel::onPhoneChange,
            keyboardType = KeyboardType.Phone
        )

        uiState.errorMessage?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }

        PrimaryButton(
            text = if (uiState.isSaving) stringResource(R.string.saving) else stringResource(R.string.continue_text),
            onClick = viewModel::save
        )
        TextButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text(stringResource(R.string.cancel_and_logout), color = TextSecondary) }
    }
}

@Composable
private fun RoleOption(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceWhite)
            .border(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary else BorderLight,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                unfocusedBorderColor = BorderLight
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}