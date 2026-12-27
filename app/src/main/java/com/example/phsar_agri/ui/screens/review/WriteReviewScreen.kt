package com.example.phsar_agri.ui.screens.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.screens.auth.ErrorMessage
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.StarEmpty
import com.example.phsar_agri.ui.theme.StarYellow
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

@Composable
fun WriteReviewScreen(
    farmerId: String,
    onDone: () -> Unit,
    onCancel: () -> Unit,
    viewModel: WriteReviewViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(farmerId) { viewModel.load(farmerId) }

    // Pop-up texts (read here so they follow the app language)
    val updatedText = stringResource(R.string.review_updated)
    val thanksText = stringResource(R.string.thanks_review)
    val deletedText = stringResource(R.string.review_deleted)

    // Go back after saving or deleting
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            AppMessages.success(if (uiState.isEditing) updatedText else thanksText)   // green pop-up
            onDone()
        }
    }
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            AppMessages.success(deletedText)   // green pop-up
            onDone()
        }
    }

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
                if (uiState.isEditing) stringResource(R.string.edit_your_review)
                else stringResource(R.string.write_a_review),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        val farmer = uiState.farmer
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            farmer == null || !uiState.canReview -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    uiState.errorMessage ?: stringResource(R.string.something_wrong),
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
                // ----- Farmer card -----
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AccentSurface)
                        .padding(16.dp)
                ) {
                    Text(farmer.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(
                            R.string.farmer_province,
                            farmer.location.ifBlank { stringResource(R.string.cambodia) }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.share_experience),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // ----- Stars -----
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.your_rating),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    StarPicker(
                        rating = uiState.rating,
                        enabled = !uiState.isSaving,
                        onRatingChange = viewModel::onRatingChange
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        ratingLabel(uiState.rating),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // ----- Comment -----
                Column {
                    Text(
                        stringResource(R.string.your_review_optional),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = uiState.comment,
                        onValueChange = viewModel::onCommentChange,
                        enabled = !uiState.isSaving,
                        placeholder = {
                            Text(stringResource(R.string.review_placeholder), color = TextTertiary)
                        },
                        minLines = 4,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceWhite,
                            disabledContainerColor = SurfaceWhite,
                            unfocusedBorderColor = BorderLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "${uiState.comment.length}/500",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                Text(
                    stringResource(R.string.review_rules),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                uiState.errorMessage?.let { ErrorMessage(it) }

                // ----- Buttons -----
                PrimaryButton(
                    text = when {
                        uiState.isSaving -> stringResource(R.string.saving)
                        uiState.isEditing -> stringResource(R.string.update_review)
                        else -> stringResource(R.string.submit_review)
                    },
                    onClick = viewModel::save
                )
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !uiState.isSaving,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) { Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold) }

                if (uiState.isEditing) {
                    TextButton(
                        onClick = { showDeleteDialog = true },
                        enabled = !uiState.isSaving,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) { Text(stringResource(R.string.delete_my_review), color = MaterialTheme.colorScheme.error) }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ----- "Are you sure?" -----
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_review_title)) },
            text = { Text(stringResource(R.string.delete_review_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete()
                }) {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.keep_review)) }
            }
        )
    }
}

/** 5 big tappable stars, no boxes. Yellow = chosen, light grey = not chosen. */
@Composable
private fun StarPicker(rating: Int, enabled: Boolean, onRatingChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (star in 1..5) {
            Icon(
                painterResource(R.drawable.ic_star),
                contentDescription = stringResource(R.string.stars_cd, star),
                tint = if (star <= rating) StarYellow else StarEmpty,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled) { onRatingChange(star) }
                    .padding(4.dp)
            )
        }
    }
}

@Composable
private fun ratingLabel(rating: Int): String = when (rating) {
    1 -> stringResource(R.string.rating_poor)
    2 -> stringResource(R.string.rating_fair)
    3 -> stringResource(R.string.rating_good)
    4 -> stringResource(R.string.rating_very_good)
    5 -> stringResource(R.string.rating_excellent)
    else -> stringResource(R.string.tap_to_rate)
}