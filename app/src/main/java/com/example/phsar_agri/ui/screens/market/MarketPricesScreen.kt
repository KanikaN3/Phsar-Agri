package com.example.phsar_agri.ui.screens.market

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.MarketPrice
import com.example.phsar_agri.data.model.priceRangeLabel
import com.example.phsar_agri.ui.components.cloudinaryThumbnail
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MarketPricesScreen(viewModel: MarketPricesViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ----- Title -----
        item {
            Text(
                "Market Prices",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Check typical crop prices before you buy or sell.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // ----- Search -----
        item {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Search crop", color = TextTertiary) },
                leadingIcon = {
                    Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(painterResource(R.drawable.ic_close), contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    unfocusedBorderColor = BorderLight
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ----- "Sample data" label (required: never show these as real prices) -----
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentSurface)
                    .padding(16.dp)
            ) {
                Text(
                    "🇰🇭  Cambodia  •  USD / kg",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Typical price ranges · Sample data, not official prices",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // ----- List -----
        when {
            uiState.isLoading -> item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }

            uiState.errorMessage != null -> item { Message(uiState.errorMessage!!) }

            uiState.totalCount == 0 -> item { Message("No prices yet.") }

            uiState.prices.isEmpty() -> item { Message("No crop matches \"$query\".") }

            else -> {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Crops",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text("Price range", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    PriceList(uiState.prices)
                }
                item {
                    Text(
                        "Real prices change with quality, season and location. Always confirm the final price with the farmer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

/** All rows inside one white card, with thin lines between them. */
@Composable
private fun PriceList(prices: List<MarketPrice>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
    ) {
        prices.forEachIndexed { index, price ->
            PriceRow(price)
            if (index < prices.lastIndex) {
                HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

@Composable
private fun PriceRow(item: MarketPrice) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CropThumb(item)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.cropName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            item.updatedAt?.let {
                Text(
                    "Updated ${dateFormat.format(it.toDate())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                item.priceRangeLabel(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("per ${item.unit}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

/** Photo if there is an imageUrl, otherwise a green box with the first letter. */
@Composable
private fun CropThumb(item: MarketPrice) {
    val shape = RoundedCornerShape(12.dp)
    if (item.imageUrl.isNotBlank()) {
        AsyncImage(
            model = cloudinaryThumbnail(item.imageUrl, 48.dp),
            contentDescription = item.cropName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(shape)
                .background(AccentSurface)
        )
    } else {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(shape)
                .background(AccentSurface),
            contentAlignment = Alignment.Center
        ) {
            Text(
                item.cropName.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp)
    )
}

private val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)