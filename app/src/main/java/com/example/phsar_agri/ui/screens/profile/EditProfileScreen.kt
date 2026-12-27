package com.example.phsar_agri.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.AppTextField
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.screens.auth.ErrorMessage

@Composable
fun EditProfileScreen(
    user: User?,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    viewModel: EditProfileViewModel = viewModel()
) {
    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var name by rememberSaveable { mutableStateOf(user.name) }
    var phone by rememberSaveable { mutableStateOf(user.phoneNumber) }
    var location by rememberSaveable { mutableStateOf(user.location) }

    val isFarmer = UserRole.FARMER in user.roles

    // Android's built-in photo picker (no storage permission needed)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.uploadPhoto(context, uri)   // null = user cancelled
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.edit_profile),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(16.dp))

        // ----- Photo -----
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                // user.profileImageUrl updates by itself after upload (live from Firestore)
                UserAvatar(name = name, imageUrl = user.profileImageUrl, size = 96.dp)
                if (uiState.isUploadingPhoto) {
                    CircularProgressIndicator(modifier = Modifier.size(96.dp), strokeWidth = 3.dp)
                }
            }
            TextButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !uiState.isUploadingPhoto && !uiState.isLoading
            ) {
                Text(
                    if (uiState.isUploadingPhoto) stringResource(R.string.uploading)
                    else stringResource(R.string.change_photo)
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        AppTextField(
            label = stringResource(R.string.full_name), value = name,
            onValueChange = { name = it; viewModel.clearError() },
            placeholder = stringResource(R.string.full_name_hint),
            enabled = !uiState.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = stringResource(R.string.email_address), value = user.email,
            onValueChange = {},
            placeholder = "",
            helperText = stringResource(R.string.email_cant_change),
            enabled = false
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = if (isFarmer) stringResource(R.string.phone_number)
            else stringResource(R.string.phone_number_optional),
            value = phone,
            onValueChange = { phone = it; viewModel.clearError() },
            placeholder = stringResource(R.string.phone_hint),
            keyboardType = KeyboardType.Phone,
            helperText = if (isFarmer) stringResource(R.string.buyers_call_you) else null,
            enabled = !uiState.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = stringResource(R.string.location), value = location,
            onValueChange = { location = it; viewModel.clearError() },
            placeholder = stringResource(R.string.location_hint),
            helperText = stringResource(R.string.location_helper),
            enabled = !uiState.isLoading
        )

        uiState.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            ErrorMessage(it)
        }
        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(R.string.save_changes),
            onClick = { viewModel.save(name, phone, location, isFarmer) },
            isLoading = uiState.isLoading,
            enabled = !uiState.isUploadingPhoto
        )
        Spacer(Modifier.height(12.dp))
        SecondaryButton(text = stringResource(R.string.cancel), onClick = onCancel, enabled = !uiState.isLoading)
        Spacer(Modifier.height(16.dp))
    }
}