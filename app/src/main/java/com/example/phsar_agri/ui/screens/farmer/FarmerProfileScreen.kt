package com.example.phsar_agri.ui.screens.farmer

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.Review
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.ProductGridCard
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.StarEmpty
import com.example.phsar_agri.ui.theme.StarYellow
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FarmerProfileScreen(
    farmerId: String,
    onBack: () -> Unit,
    onChat: (farmerId: String) -> Unit,
    onProductClick: (cropId: String) -> Unit,
    onWriteReview: (farmerId: String) -> Unit,
    viewModel: FarmerProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(farmerId) { viewModel.load(farmerId) }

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
                stringResource(R.string.farmer_profile),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        val farmer = uiState.farmer
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            farmer == null -> Column(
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

            else -> {
                // Province: from the profile, or from their products if the profile has none
                val province = farmer.location.ifBlank {
                    uiState.crops.firstOrNull()?.location ?: stringResource(R.string.cambodia)
                }
                val listingText = if (uiState.crops.size == 1) stringResource(R.string.listing_one)
                else stringResource(R.string.listings_count, uiState.crops.size)
                val productsTitle = stringResource(R.string.products)
                val noProductsText = stringResource(R.string.no_products_now)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    fullWidth {
                        ProfileCard(
                            farmer = farmer,
                            province = province,
                            isMe = uiState.isMe,
                            onChat = { onChat(farmerId) }
                        )
                    }

                    // ----- Products -----
                    fullWidth {
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                productsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                listingText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    if (uiState.crops.isEmpty()) {
                        fullWidth {
                            Text(
                                noProductsText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        items(uiState.crops, key = { it.cropId }) { crop ->
                            ProductGridCard(
                                crop = crop,
                                onClick = { onProductClick(crop.cropId) },
                                showFarmerName = false   // we already know whose products these are
                            )
                        }
                    }

                    // ----- Reviews -----
                    fullWidth {
                        ReviewsSection(
                            reviews = uiState.reviews,
                            average = uiState.averageRating,
                            isMe = uiState.isMe,
                            hasMyReview = uiState.hasMyReview,
                            onWriteReview = { onWriteReview(farmerId) }
                        )
                    }
                }
            }
        }
    }
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun ProfileCard(
    farmer: User,
    province: String,
    isMe: Boolean,
    onChat: () -> Unit
) {
    val context = LocalContext.current
    val noPhoneText = stringResource(R.string.no_phone)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(name = farmer.name, imageUrl = farmer.profileImageUrl, size = 64.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    farmer.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    stringResource(R.string.farmer_province, province),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                farmer.createdAt?.let {
                    Text(
                        stringResource(R.string.on_since, sinceFormat.format(it.toDate())),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (isMe) {
            Text(
                stringResource(R.string.how_buyers_see),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Chat (green button, white icon)
                Button(
                    onClick = onChat,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_nav_chat),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.nav_chat), fontWeight = FontWeight.SemiBold)
                }

                // Call (white button, green icon) - opens the phone's dialer
                OutlinedButton(
                    onClick = {
                        if (farmer.phoneNumber.isBlank()) {
                            AppMessages.warning(noPhoneText)   // yellow pop-up
                        } else {
                            context.startActivity(Intent(Intent.ACTION_DIAL, "tel:${farmer.phoneNumber}".toUri()))
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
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
    }
}

/** Average rating, Write/Edit button, and the list of reviews. */
@Composable
private fun ReviewsSection(
    reviews: List<Review>,
    average: Double,
    isMe: Boolean,
    hasMyReview: Boolean,
    onWriteReview: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.reviews),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))

        // ----- Average -----
        if (reviews.isEmpty()) {
            Text(
                stringResource(R.string.no_reviews_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "%.1f".format(average),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.width(10.dp))
                Stars(rating = average.roundToInt(), size = 20.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    if (reviews.size == 1) stringResource(R.string.review_one)
                    else stringResource(R.string.reviews_count, reviews.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // ----- Write / Edit button (not on your own profile) -----
        if (!isMe) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onWriteReview,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    if (hasMyReview) stringResource(R.string.edit_your_review)
                    else stringResource(R.string.write_a_review),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.reviews_not_verified),
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary
        )

        // ----- List -----
        reviews.forEach { review ->
            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 12.dp))
            ReviewItem(review)
        }
    }
}

@Composable
private fun ReviewItem(review: Review) {
    val name = review.reviewerName.ifBlank { stringResource(R.string.user_fallback) }
    Row(verticalAlignment = Alignment.Top) {
        // Reviewer's profile photo (or first letter of the name)
        UserAvatar(name = name, imageUrl = review.reviewerPhotoUrl, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                (review.updatedAt ?: review.createdAt)?.let {
                    Text(
                        reviewDateFormat.format(it.toDate()),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Stars(rating = review.rating, size = 16.dp)
            if (review.comment.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(review.comment, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }
    }
}

/** A row of 5 stars: yellow for the rating, light grey for the rest. */
@Composable
private fun Stars(rating: Int, size: Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (star in 1..5) {
            Icon(
                painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = if (star <= rating) StarYellow else StarEmpty,
                modifier = Modifier.size(size)
            )
        }
    }
}

private val sinceFormat = SimpleDateFormat("MMM yyyy", Locale.ENGLISH)
private val reviewDateFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)