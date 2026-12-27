package com.example.phsar_agri.ui.screens.sell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.cloudinaryThumbnail
import com.example.phsar_agri.ui.components.priceLabel
import com.example.phsar_agri.ui.components.quantityLabel
import com.example.phsar_agri.ui.screens.auth.ErrorMessage
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun MyProductsScreen(
    onBack: () -> Unit,
    onPostProduct: () -> Unit,
    onEdit: (cropId: String) -> Unit,
    viewModel: MyProductsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // The product the farmer wants to delete (null = no dialog)
    var cropToDelete by remember { mutableStateOf<Crop?>(null) }

    Column(Modifier.fillMaxSize()) {
        // ----- Top bar -----
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.my_products),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        when {
            // Loading
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            // No products yet
            uiState.crops.isEmpty() -> EmptyProducts(onPostProduct)

            // The list
            else -> {
                val postedText = stringResource(R.string.products_posted, uiState.crops.size)
                val postNewText = stringResource(R.string.post_new_product)
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            postedText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        uiState.errorMessage?.let {
                            Spacer(Modifier.height(8.dp))
                            ErrorMessage(it)
                        }
                        Spacer(Modifier.height(8.dp))
                        PrimaryButton(text = postNewText, onClick = onPostProduct)
                    }
                    items(uiState.crops, key = { it.cropId }) { crop ->
                        MyProductCard(
                            crop = crop,
                            isDeleting = uiState.deletingId == crop.cropId,
                            onEdit = { onEdit(crop.cropId) },
                            onDelete = { cropToDelete = crop }
                        )
                    }
                }
            }
        }
    }

    // ----- "Are you sure?" dialog -----
    cropToDelete?.let { crop ->
        AlertDialog(
            onDismissRequest = { cropToDelete = null },
            title = { Text(stringResource(R.string.delete_product_title)) },
            text = { Text(stringResource(R.string.delete_product_text, crop.name)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(crop.cropId)
                    cropToDelete = null
                }) {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { cropToDelete = null }) { Text(stringResource(R.string.keep_product)) }
            }
        )
    }
}

@Composable
private fun MyProductCard(
    crop: Crop,
    isDeleting: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = crop.imageUrls.firstOrNull()?.let { cloudinaryThumbnail(it, 80.dp) },
                contentDescription = crop.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentSurface)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    crop.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    crop.priceLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(crop.quantityLabel(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("${crop.category} · ${crop.location}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onEdit,
                enabled = !isDeleting,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.edit)) }

            OutlinedButton(
                onClick = onDelete,
                enabled = !isDeleting,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EmptyProducts(onPostProduct: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(AccentSurface, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_nav_sell),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.no_products_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.no_products_text),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(text = stringResource(R.string.post_new_product), onClick = onPostProduct)
    }
}