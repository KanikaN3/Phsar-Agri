package com.example.phsar_agri.ui.screens.home

import android.content.Intent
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.components.FullPhoto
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
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.product_details),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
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
                    uiState.errorMessage ?: stringResource(R.string.something_wrong),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = stringResource(R.string.go_back), onClick = onBack)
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
                        stringResource(R.string.own_listing_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(text = stringResource(R.string.edit_product), onClick = { onEdit(crop.cropId) })
                } else {
                    ContactButtons(
                        phone = uiState.farmer?.phoneNumber.orEmpty(),
                        onChat = { onChat(crop.farmerId) }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.contact_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** Swipe left/right through the product photos. Tap a photo to see it full screen. */
@Composable
private fun PhotoPager(crop: Crop) {
    val photos = crop.imageUrls
    val pagerState = rememberPagerState { photos.size.coerceAtLeast(1) }
    var viewerStart by rememberSaveable { mutableIntStateOf(-1) }   // -1 = full-screen viewer closed

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(AccentSurface)
    ) {
        if (photos.isNotEmpty()) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                // Whole photo shown, blurred copy fills the empty space
                FullPhoto(
                    url = photos[page],
                    contentDescription = crop.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { viewerStart = page }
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

    if (viewerStart >= 0 && photos.isNotEmpty()) {
        PhotoViewer(
            photos = photos,
            startPage = viewerStart.coerceIn(0, photos.lastIndex),
            description = crop.name,
            onClose = { viewerStart = -1 }
        )
    }
}

/** Full-screen black viewer: the WHOLE photo is shown (nothing cut off). Swipe for the next one. */
@Composable
private fun PhotoViewer(photos: List<String>, startPage: Int, description: String, onClose: () -> Unit) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)   // use the whole screen
    ) {
        val pagerState = rememberPagerState(initialPage = startPage) { photos.size }
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = photos[page],
                    contentDescription = description,
                    contentScale = ContentScale.Fit,   // Fit = show the full photo
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top: "2 / 3" on the left, close button on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (photos.size > 1) "${pagerState.currentPage + 1} / ${photos.size}" else "",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.close),
                        tint = Color.White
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
            if (available) stringResource(R.string.available) else stringResource(R.string.sold_out),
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
            Text(stringResource(R.string.sold_by), style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                stringResource(R.string.farmer_province, province),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = stringResource(R.string.view_farmer_profile),
            tint = TextTertiary
        )
    }
}

@Composable
private fun ContactButtons(phone: String, onChat: () -> Unit) {
    val context = LocalContext.current
    val noPhoneText = stringResource(R.string.no_phone)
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
            Text(stringResource(R.string.nav_chat), fontWeight = FontWeight.SemiBold)
        }

        // Call (white button, green icon)
        OutlinedButton(
            onClick = {
                if (phone.isBlank()) {
                    AppMessages.warning(noPhoneText)   // yellow pop-up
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
            Text(stringResource(R.string.call), fontWeight = FontWeight.SemiBold)
        }
    }
}