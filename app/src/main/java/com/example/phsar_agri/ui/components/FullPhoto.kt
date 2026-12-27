package com.example.phsar_agri.ui.components
// Shows the WHOLE photo (nothing cut off).

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.phsar_agri.ui.theme.AccentSurface

/**
 * The whole photo, sharp, centred in the box.
 *
 * @param blurBackground  true  = empty space is filled with a blurred copy of the photo (Product details)
 *                        false = empty space is plain soft light green (product cards)
 * @param thumbnailWidth  smaller Cloudinary image for lists (faster). null = full-size photo.
 */
@Composable
fun FullPhoto(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    thumbnailWidth: Dp? = null,
    blurBackground: Boolean = true
) {
    Box(modifier.background(AccentSurface)) {
        if (url.isNullOrBlank()) return@Box

        val model = if (thumbnailWidth != null) cloudinaryThumbnail(url, thumbnailWidth) else url

        if (blurBackground) {
            // Blurred copy behind (Android 12+; older phones just show it unblurred)
            AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .blur(24.dp)
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.12f))
            )
        }

        // The whole photo, sharp
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.matchParentSize()
        )
    }
}