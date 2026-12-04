package com.example.phsar_agri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.phsar_agri.ui.theme.AccentSurface

@Composable
fun UserAvatar(
    name: String,
    imageUrl: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(AccentSurface),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = cloudinaryThumbnail(imageUrl, size),
                contentDescription = "Profile photo of $name",
                contentScale = ContentScale.Crop,   // fill the circle, no stretching
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = name.take(1).uppercase(),
                style = if (size >= 64.dp) MaterialTheme.typography.headlineMedium
                else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Ask Cloudinary for a small square version of the photo (faster to load).
 * Example: .../upload/abc.jpg → .../upload/c_fill,w_300,h_300,f_auto,q_auto/abc.jpg
 */
fun cloudinaryThumbnail(url: String, size: Dp): String {
    if (!url.contains("res.cloudinary.com") || !url.contains("/upload/")) return url
    val px = (size.value * 3).toInt()   // ~3 pixels per dp on most phones
    return url.replace("/upload/", "/upload/c_fill,w_$px,h_$px,f_auto,q_auto/")
}