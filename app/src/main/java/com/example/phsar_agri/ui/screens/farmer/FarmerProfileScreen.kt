package com.example.phsar_agri.ui.screens.farmer

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.components.ProductGridCard
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FarmerProfileScreen(
    farmerId: String,
    onBack: () -> Unit,
    onChat: (farmerId: String) -> Unit,
    onProductClick: (cropId: String) -> Unit,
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
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
            }
            Text("Farmer profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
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
                    uiState.errorMessage ?: "Something went wrong.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Go back", onClick = onBack)
            }

            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Province: from the profile, or from their products if the profile has none
                val province = farmer.location.ifBlank { uiState.crops.firstOrNull()?.location ?: "Cambodia" }

                fullWidth {
                    ProfileCard(
                        farmer = farmer,
                        province = province,
                        isMe = uiState.isMe,
                        onChat = { onChat(farmerId) }
                    )
                }

                fullWidth {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Products",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        val n = uiState.crops.size
                        Text(
                            if (n == 1) "1 listing" else "$n listings",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                if (uiState.crops.isEmpty()) {
                    fullWidth {
                        Text(
                            "No products right now.",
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

                // Reviews come here in Step 10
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
                Text("Farmer · $province", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                farmer.createdAt?.let {
                    Text(
                        "On Phsar-Agri since ${sinceFormat.format(it.toDate())}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (isMe) {
            Text(
                "This is how buyers see your profile.",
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
                    Text("Chat", fontWeight = FontWeight.SemiBold)
                }

                // Call (white button, green icon) - opens the phone's dialer
                OutlinedButton(
                    onClick = {
                        if (farmer.phoneNumber.isBlank()) {
                            Toast.makeText(context, "This farmer has no phone number yet.", Toast.LENGTH_SHORT).show()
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
                    Text("Call", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private val sinceFormat = SimpleDateFormat("MMM yyyy", Locale.ENGLISH)