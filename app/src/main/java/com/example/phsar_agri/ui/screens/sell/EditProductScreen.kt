package com.example.phsar_agri.ui.screens.sell

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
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
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.components.PhotoPickerRow
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.screens.auth.ErrorMessage
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun EditProductScreen(
    cropId: String,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    viewModel: EditProductViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val savedText = stringResource(R.string.changes_saved)

    LaunchedEffect(cropId) { viewModel.load(cropId) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            AppMessages.success(savedText)   // green pop-up
            onSaved()
        }
    }

    val pickPhotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(CropOptions.MAX_PHOTOS)
    ) { uris -> viewModel.addPhotos(uris) }

    Column(Modifier.fillMaxSize()) {
        // ----- Top bar -----
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.edit_product),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            uiState.loadError != null -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    uiState.loadError!!,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = stringResource(R.string.go_back), onClick = onCancel)
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val enabled = !uiState.isSaving

                // Photos
                Column {
                    FieldLabel(stringResource(R.string.photos_count, uiState.photoCount, CropOptions.MAX_PHOTOS))
                    Spacer(Modifier.height(6.dp))
                    PhotoPickerRow(
                        imageUrls = uiState.keptImageUrls,
                        newPhotos = uiState.newPhotos,
                        maxPhotos = CropOptions.MAX_PHOTOS,
                        onAddClick = {
                            pickPhotos.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemoveUrl = viewModel::removeOldPhoto,
                        onRemoveUri = viewModel::removeNewPhoto,
                        enabled = enabled
                    )
                }

                FormField(stringResource(R.string.product_name), uiState.name, viewModel::onNameChange, enabled)

                FormDropdown(
                    stringResource(R.string.category),
                    uiState.category,
                    CropOptions.categories,
                    viewModel::onCategoryChange,
                    enabled
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormField(
                        label = stringResource(R.string.price_usd),
                        value = uiState.priceText,
                        onValueChange = viewModel::onPriceChange,
                        enabled = enabled,
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1.2f)
                    )
                    FormDropdown(
                        label = stringResource(R.string.unit),
                        value = uiState.unit,
                        options = CropOptions.units,
                        onSelect = viewModel::onUnitChange,
                        enabled = enabled,
                        modifier = Modifier.weight(1f)
                    )
                }

                FormField(
                    label = stringResource(R.string.quantity_available),
                    value = uiState.quantityText,
                    onValueChange = viewModel::onQuantityChange,
                    enabled = enabled,
                    keyboardType = KeyboardType.Decimal
                )

                FormDropdown(
                    stringResource(R.string.province),
                    uiState.location,
                    CropOptions.provinces,
                    viewModel::onLocationChange,
                    enabled
                )

                FormField(
                    label = stringResource(R.string.description_optional),
                    value = uiState.description,
                    onValueChange = { if (it.length <= 1000) viewModel.onDescriptionChange(it) },
                    enabled = enabled,
                    singleLine = false,
                    minLines = 3
                )

                uiState.errorMessage?.let { ErrorMessage(it) }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = if (uiState.isSaving) stringResource(R.string.saving)
                        else stringResource(R.string.save_changes),
                        onClick = { viewModel.save(context) }
                    )
                    if (uiState.isSaving && uiState.newPhotos.isNotEmpty()) {
                        Text(
                            stringResource(R.string.uploading_new_photos),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = enabled,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text(stringResource(R.string.cancel), color = TextSecondary) }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ---------- Small form helpers (only used on this screen) ----------

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = TextPrimary)
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceWhite,
    unfocusedContainerColor = SurfaceWhite,
    disabledContainerColor = SurfaceWhite,
    unfocusedBorderColor = BorderLight,
    disabledBorderColor = BorderLight,
    disabledTextColor = TextPrimary
)

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FormDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(6.dp))
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                singleLine = true,
                trailingIcon = {
                    Icon(
                        painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.rotate(if (expanded) 270f else 90f)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            // Invisible layer on top so the whole field opens the menu
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}