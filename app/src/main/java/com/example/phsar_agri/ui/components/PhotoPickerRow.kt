package com.example.phsar_agri.ui.components

// Allows users to select and remove photos.

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.TextSecondary

/**
 * Row of product photos.
 * imageUrls = photos already uploaded (Edit Product), newPhotos = photos picked from the phone.
 */
@Composable
fun PhotoPickerRow(
    imageUrls: List<String>,
    newPhotos: List<Uri>,
    maxPhotos: Int,
    onAddClick: () -> Unit,
    onRemoveUrl: (String) -> Unit,
    onRemoveUri: (Uri) -> Unit,
    enabled: Boolean = true
) {
    val total = imageUrls.size + newPhotos.size

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        imageUrls.forEach { url ->
            PhotoTile(model = url, onRemove = { onRemoveUrl(url) }, enabled = enabled)
        }
        newPhotos.forEach { uri ->
            PhotoTile(model = uri, onRemove = { onRemoveUri(uri) }, enabled = enabled)
        }
        if (total < maxPhotos) {
            // "Add photo" tile
            Column(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentSurface)
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                    .clickable(enabled = enabled, role = Role.Button, onClick = onAddClick),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_nav_sell),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text("Add photo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("$total/$maxPhotos", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun PhotoTile(model: Any, onRemove: () -> Unit, enabled: Boolean) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        AsyncImage(
            model = model,                       // works with a Cloudinary link OR a phone Uri
            contentDescription = "Product photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // × button in the top-right corner
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(enabled = enabled, role = Role.Button, onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = "Remove photo",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}