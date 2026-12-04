package com.example.phsar_agri.ui.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.model.CropOptions
import com.example.phsar_agri.ui.components.cloudinaryThumbnail
import com.example.phsar_agri.ui.components.priceLabel
import com.example.phsar_agri.ui.components.quantityLabel
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.ImageOverlay
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

@Composable
fun HomeScreen(
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit,
    onProductClick: (cropId: String) -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()
    val gridState = rememberLazyGridState()   // keeps the scroll position when the filter closes

    var showFilters by rememberSaveable { mutableStateOf(false) }

    // ----- Filter screen (opens on top of Home) -----
    if (showFilters) {
        BackHandler { showFilters = false }   // phone Back closes the filter
        FilterProductsScreen(
            initial = uiState.filters,
            previewCount = viewModel::previewCount,
            onApply = { filters ->
                viewModel.applyFilters(filters)
                showFilters = false
            },
            onBack = { showFilters = false }
        )
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ----- Header -----
        fullWidth {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Phsar-Agri",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (!isLoggedIn) {
                    OutlinedButton(
                        onClick = onLoginClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite)
                    ) { Text("Log In", fontWeight = FontWeight.SemiBold) }
                }
            }
        }

        // ----- Search + filter button -----
        fullWidth {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Search products or location", color = TextTertiary) },
                leadingIcon = {
                    Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChange("") }) {
                                Icon(painterResource(R.drawable.ic_close), contentDescription = "Clear search")
                            }
                        }
                        IconButton(onClick = { showFilters = true }) {
                            val active = uiState.filters.extraCount
                            BadgedBox(
                                badge = { if (active > 0) Badge { Text("$active") } }
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_tune),
                                    contentDescription = "Filter products",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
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

        // ----- Banner -----
        fullWidth { HomeBanner() }

        // ----- Category chips -----
        fullWidth {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(ALL_CATEGORIES) + CropOptions.categories) { cat ->
                    CategoryChip(
                        text = cat,
                        selected = uiState.filters.category == cat,
                        onClick = { viewModel.onCategoryChange(cat) }
                    )
                }
            }
        }

        // ----- Title row -----
        fullWidth {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Explore products",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!uiState.isLoading) {
                        val n = uiState.products.size
                        Text(
                            if (n == 1) "1 listing" else "$n listings",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                // Small reminder that filters are on
                val active = uiState.filters.extraCount
                if (active > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (active == 1) "1 filter on" else "$active filters on",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::clearFilters) { Text("Clear all") }
                    }
                }
            }
        }

        // ----- Content -----
        when {
            uiState.isLoading -> fullWidth {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }

            uiState.errorMessage != null -> fullWidth {
                MessageBox(uiState.errorMessage!!)
            }

            uiState.totalCount == 0 -> fullWidth {
                MessageBox("No products yet. Check back soon!")
            }

            uiState.products.isEmpty() -> fullWidth {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    MessageBox("No products match your search or filters.")
                    TextButton(onClick = viewModel::clearFilters) { Text("Clear all") }
                }
            }

            else -> {
                items(uiState.products, key = { it.cropId }) { crop ->
                    ProductCard(crop = crop, onClick = { onProductClick(crop.cropId) })
                }
                fullWidth {
                    Text(
                        "Products from all farmers across Cambodia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

/** Helper: an item that takes the whole row (both columns). */
private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun HomeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.splash_harvest),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Dark green fade so the white text is easy to read
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(ImageOverlay.copy(alpha = 0.85f), ImageOverlay.copy(alpha = 0.25f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                "Fresh Crops Directly from Farmers",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "Support local Cambodian growers and get fair prices",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else SurfaceWhite,
        border = if (selected) null else BorderStroke(1.dp, BorderLight)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color.White else TextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun ProductCard(crop: Crop, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = crop.imageUrls.firstOrNull()?.let { cloudinaryThumbnail(it, 240.dp) },
            contentDescription = crop.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(AccentSurface)
        )
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                crop.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                crop.priceLabel(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(2.dp))
            SmallInfo(crop.quantityLabel())
            SmallInfo(crop.location)
            SmallInfo(crop.farmerName)
        }
    }
}

@Composable
private fun SmallInfo(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun MessageBox(text: String) {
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