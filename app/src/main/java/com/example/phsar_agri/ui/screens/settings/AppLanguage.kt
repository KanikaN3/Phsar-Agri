package com.example.phsar_agri.ui.screens.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.example.phsar_agri.ui.theme.TextPrimary

/** Change the app language. Android remembers it, even after closing the app. */
object AppLanguage {
    const val ENGLISH = "en"
    const val KHMER = "km"

    /** "en" or "km" */
    fun current(): String {
        val tag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        return if (tag.startsWith(KHMER)) KHMER else ENGLISH
    }

    /** The screen reloads in the new language. */
    fun set(language: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
    }
}

/** Small "EN | ខ្មែរ" switch (top of the Log in screen). */
@Composable
fun LanguagePill(modifier: Modifier = Modifier) {
    val current = AppLanguage.current()
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(3.dp)
    ) {
        listOf(AppLanguage.ENGLISH to "EN", AppLanguage.KHMER to "ខ្មែរ").forEach { (code, label) ->
            val selected = current == code
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else TextPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { if (!selected) AppLanguage.set(code) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}