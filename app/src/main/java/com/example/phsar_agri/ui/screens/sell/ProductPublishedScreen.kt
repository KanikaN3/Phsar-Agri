package com.example.phsar_agri.ui.screens.sell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.repository.CropRepository
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.components.cloudinaryThumbnail
import com.example.phsar_agri.ui.components.priceLabel
import com.example.phsar_agri.ui.components.quantityLabel
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary

@Composable
fun ProductPublishedScreen(
    cropId: String,
    onMyProducts: () -> Unit,
    onPostAnother: () -> Unit,
    onBackToSell: () -> Unit
) {
    // Load the new product once, to show a small summary card
    val crop by produceState<Crop?>(initialValue = null, cropId) {
        value = CropRepository().getCrop(cropId).getOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(AccentSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.product_live),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.product_live_text),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        crop?.let { ProductSummaryCard(it) }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(text = stringResource(R.string.view_my_products), onClick = onMyProducts)
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = stringResource(R.string.post_another), onClick = onPostAnother)
        TextButton(onClick = onBackToSell) { Text(stringResource(R.string.back_to_sell)) }
    }
}

@Composable
private fun ProductSummaryCard(crop: Crop) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = crop.imageUrls.firstOrNull()?.let { cloudinaryThumbnail(it, 72.dp) },
            contentDescription = crop.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(crop.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                crop.priceLabel(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${crop.quantityLabel()} · ${crop.location}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}