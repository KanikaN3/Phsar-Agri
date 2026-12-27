package com.example.phsar_agri.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.phsar_agri.R

/**
 * Shows a category in the app language.
 * Firebase still saves the English word (so filters keep working) — only the screen text changes.
 */
@Composable
fun categoryLabel(category: String): String = when (category) {
    "Vegetables" -> stringResource(R.string.cat_vegetables)
    "Fruits" -> stringResource(R.string.cat_fruits)
    "Rice" -> stringResource(R.string.cat_rice)
    "Grains" -> stringResource(R.string.cat_grains)
    "Herbs" -> stringResource(R.string.cat_herbs)
    "Others", "Other" -> stringResource(R.string.cat_others)
    else -> category   // unknown category → show as saved
}