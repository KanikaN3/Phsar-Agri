package com.example.phsar_agri.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
            }
            Text("Settings & support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(12.dp))

        // ---------- Language ----------
        SectionTitle("Language")
        Column(Modifier.selectableGroup()) {
            LanguageOption(title = "English", subtitle = null, selected = true, enabled = true)
            Spacer(Modifier.height(8.dp))
            LanguageOption(title = "ខ្មែរ (Khmer)", subtitle = "Coming soon", selected = false, enabled = false)
        }
        Spacer(Modifier.height(24.dp))

        // ---------- Help & support ----------
        SectionTitle("Help & support")
        FaqItem(
            "How do I post a product?",
            "Switch to the Farmer role in Profile, then tap the green Sell button and choose Post New Product."
        )
        FaqItem(
            "How do I contact a farmer?",
            "Open a product or the farmer's profile, then tap Chat to send a message or Call to phone them. You need to log in to chat."
        )
        FaqItem(
            "Can I be a farmer and a buyer?",
            "Yes. One account can use both roles. Go to Profile → Switch Role to activate or switch."
        )
        FaqItem(
            "How do I pay or get my products?",
            "Phsar-Agri does not handle payments or delivery. Buyers and farmers agree on payment and delivery directly."
        )
        Spacer(Modifier.height(24.dp))

        // ---------- About ----------
        SectionTitle("About")
        Text("Phsar-Agri · version 1.0", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "Market prices in this app are sample data for demonstration, not official prices.",
            style = MaterialTheme.typography.bodySmall, color = TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Ratings and reviews come from app users and are not verified purchases.",
            style = MaterialTheme.typography.bodySmall, color = TextSecondary
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun LanguageOption(title: String, subtitle: String?, selected: Boolean, enabled: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = {})
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = if (enabled) MaterialTheme.colorScheme.onSurface else TextTertiary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            }
        }
    }
}

/** A question that opens to show its answer when tapped. */
@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button) { expanded = !expanded }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(question, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = if (expanded) "Hide answer" else "Show answer",
                tint = TextTertiary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(if (expanded) 90f else 0f)   // › turns into ⌄ when open
            )
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Text(answer, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}