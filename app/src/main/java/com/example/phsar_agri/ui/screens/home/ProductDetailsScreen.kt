package com.example.phsar_agri.ui.screens.home

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.components.priceLabel
import com.example.phsar_agri.ui.components.quantityLabel
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

@Composable
fun ProductDetailsScreen(
    cropId: String,
    onBack: () -> Unit,
    onChat: (farmerId: String) -> Unit,
    onViewFarmer: (farmerId: String) -> Unit,
    onEdit: (cropId: String) -> Unit,
    viewModel: ProductDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(cropId) { viewModel.load(cropId) }

    Column(Modifier.fillMaxSize()) {
        // ----- Top bar -----
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
            }
            Text("Product details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }

        val crop = uiState.crop
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            crop == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    uiState.errorMessage ?: "Something went wrong.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Go back", onClick = onBack)
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                PhotoPager(crop)
                Spacer(Modifier.height(16.dp))
                ProductInfo(crop)
                Spacer(Modifier.height(16.dp))
                FarmerCard(
                    crop = crop,
                    farmer = uiState.farmer,
                    onViewFarmer = { onViewFarmer(crop.farmerId) }
                )
                Spacer(Modifier.height(16.dp))

                if (uiState.isOwner) {
                    Text(
                        "This is your listing. Buyers see Chat and Call buttons here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(text = "Edit product", onClick = { onEdit(crop.cropId) })
                } else {
                    ContactButtons(
                        phone = uiState.farmer?.phoneNumber.orEmpty(),
                        onChat = { onChat(crop.farmerId) }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Contact the farmer directly to agree on quantity, price and pickup. Payment is not made in the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** Swipe left/right through the product photos. */
@Composable
private fun PhotoPager(crop: Crop) {
    val photos = crop.imageUrls
    val pagerState = rememberPagerState { photos.size.coerceAtLeast(1) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(AccentSurface)
    ) {
        if (photos.isNotEmpty()) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = photos[page],
                    contentDescription = crop.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        // Dots (only when there is more than one photo)
        if (photos.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(photos.size) { i ->
                    val selected = i == pagerState.currentPage
                    Box(
                        Modifier
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductInfo(crop: Crop) {
    val available = crop.quantity > 0
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            crop.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (available) "Available" else "Sold out",
            style = MaterialTheme.typography.bodySmall,
            color = if (available) TextSecondary else MaterialTheme.colorScheme.error
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        crop.priceLabel(),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(8.dp))
    Text(
        "${crop.category}  •  ${crop.quantityLabel()}  •  ${crop.location}",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
    if (crop.description.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(crop.description, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

/** Seller row: photo, name, province. Tap anywhere to open the farmer's profile. */
@Composable
private fun FarmerCard(crop: Crop, farmer: User?, onViewFarmer: () -> Unit) {
    val name = farmer?.name?.ifBlank { null } ?: crop.farmerName
    val province = farmer?.location?.ifBlank { null } ?: crop.location

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onViewFarmer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(
            name = name,
            imageUrl = farmer?.profileImageUrl.orEmpty(),
            size = 48.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Sold by", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text("Farmer · $province", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = "View farmer profile",
            tint = TextTertiary
        )
    }
}

@Composable
private fun ContactButtons(phone: String, onChat: () -> Unit) {
    val context = LocalContext.current
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Chat (green button, white icon)
        Button(
            onClick = onChat,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_nav_chat),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Chat", fontWeight = FontWeight.SemiBold)
        }

        // Call (white button, green icon)
        OutlinedButton(
            onClick = {
                if (phone.isBlank()) {
                    Toast.makeText(context, "This farmer has no phone number yet.", Toast.LENGTH_SHORT).show()
                } else {
                    // Opens the phone's dialer with the number filled in (no permission needed)
                    context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri()))
                }
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderLight),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_call),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Call", fontWeight = FontWeight.SemiBold)
        }
    }
}