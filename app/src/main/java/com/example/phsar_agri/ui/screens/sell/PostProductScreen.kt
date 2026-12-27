package com.example.phsar_agri.ui.screens.sell

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.CropOptions
import com.example.phsar_agri.ui.components.AppDropdownField
import com.example.phsar_agri.ui.components.AppTextField
import com.example.phsar_agri.ui.components.PhotoPickerRow
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.screens.auth.ErrorMessage
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

@Composable
fun PostProductScreen(
    farmerName: String,
    onPublished: (cropId: String) -> Unit,
    onCancel: () -> Unit,
    viewModel: PostProductViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val busy = uiState.isLoading

    // Form values (rememberSaveable = kept when the phone rotates)
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("kg") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    // Android photo picker: choose several photos at once (max 5)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(CropOptions.MAX_PHOTOS)
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.addPhotos(uris)
    }

    // When the product is saved, go to the "Product published" screen
    LaunchedEffect(uiState.createdCropId) {
        uiState.createdCropId?.let { onPublished(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel, enabled = !busy) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.post_new_product),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            stringResource(R.string.post_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(18.dp))

        // ----- Photos -----
        Text(stringResource(R.string.photos), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        Text(
            stringResource(R.string.photos_hint, CropOptions.MAX_PHOTOS),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(8.dp))
        PhotoPickerRow(
            imageUrls = emptyList(),
            newPhotos = uiState.photos,
            maxPhotos = CropOptions.MAX_PHOTOS,
            onAddClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemoveUrl = {},
            onRemoveUri = { viewModel.removePhoto(it) },
            enabled = !busy
        )
        Spacer(Modifier.height(20.dp))

        // ----- Details -----
        AppTextField(
            label = stringResource(R.string.product_name), value = name,
            onValueChange = { name = it; viewModel.clearError() },
            placeholder = stringResource(R.string.product_name_hint),
            enabled = !busy
        )
        Spacer(Modifier.height(14.dp))
        AppDropdownField(
            label = stringResource(R.string.category), value = category,
            options = CropOptions.categories,
            onSelect = { category = it; viewModel.clearError() },
            placeholder = stringResource(R.string.choose_category),
            enabled = !busy
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                label = stringResource(R.string.price_usd), value = price,
                onValueChange = { price = it; viewModel.clearError() },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                helperText = stringResource(R.string.per_unit, unit),
                enabled = !busy,
                modifier = Modifier.weight(1f)
            )
            AppDropdownField(
                label = stringResource(R.string.unit), value = unit,
                options = CropOptions.units,
                onSelect = { unit = it },
                placeholder = "kg",
                enabled = !busy,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        AppTextField(
            label = stringResource(R.string.quantity_available), value = quantity,
            onValueChange = { quantity = it; viewModel.clearError() },
            placeholder = stringResource(R.string.quantity_hint),
            keyboardType = KeyboardType.Decimal,
            helperText = stringResource(R.string.in_unit, unit),
            enabled = !busy
        )
        Spacer(Modifier.height(14.dp))
        AppDropdownField(
            label = stringResource(R.string.province), value = location,
            options = CropOptions.provinces,
            onSelect = { location = it; viewModel.clearError() },
            placeholder = stringResource(R.string.choose_province),
            enabled = !busy
        )
        Spacer(Modifier.height(14.dp))

        // Description: a bigger, multi-line box
        Text(
            stringResource(R.string.description_optional),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { if (it.length <= 1000) description = it },
            placeholder = { Text(stringResource(R.string.description_hint), color = TextTertiary) },
            minLines = 4,
            enabled = !busy,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = SurfaceWhite,
                focusedContainerColor = SurfaceWhite,
                unfocusedBorderColor = BorderLight,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        uiState.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            ErrorMessage(it)
        }
        Spacer(Modifier.height(20.dp))

        PrimaryButton(
            text = stringResource(R.string.publish_product),
            onClick = {
                viewModel.post(
                    context = context,
                    farmerName = farmerName,
                    name = name,
                    description = description,
                    category = category,
                    priceText = price,
                    unit = unit,
                    quantityText = quantity,
                    location = location
                )
            },
            isLoading = busy
        )
        if (busy) {
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.uploading_photos),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = stringResource(R.string.cancel), onClick = onCancel, enabled = !busy)
        Spacer(Modifier.height(16.dp))
    }
}