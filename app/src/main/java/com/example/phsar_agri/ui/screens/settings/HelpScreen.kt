package com.example.phsar_agri.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

// ⚠️ Change this to your team's real email address
private const val SUPPORT_EMAIL = "phsariagri@gmail.com"

private data class Faq(val question: String, val answer: String)

private val faqs = listOf(
    Faq(
        "How do I post a product?",
        "Switch to the Farmer role in Profile, then tap the green Sell button and choose Post New Product."
    ),
    Faq(
        "How do I contact a farmer?",
        "Open a product or the farmer's profile, then tap Chat to send a message or Call to phone them. You need to log in to chat."
    ),
    Faq(
        "Can I be a farmer and a buyer?",
        "Yes. One account can use both roles. Go to Profile → Switch Role to activate or switch."
    ),
    Faq(
        "How do I pay and get my products?",
        "Phsar-Agri does not handle payments or delivery. Buyers and farmers agree on payment and delivery directly."
    ),
    Faq(
        "Are the market prices official?",
        "No. Market prices in this app are sample reference data for demonstration, not official prices."
    )
)

@Composable
fun HelpScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    // Which question is open (0 = the first one, like your design; -1 = none)
    var openIndex by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        // ----- Scrollable content -----
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
                }
                Text("Help & support", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))

            Text("FAQ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))

            faqs.forEachIndexed { index, faq ->
                FaqCard(
                    faq = faq,
                    expanded = openIndex == index,
                    onClick = { openIndex = if (openIndex == index) -1 else index }
                )
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Ratings and reviews come from app users and are not verified purchases.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text("Phsar-Agri · version 1.0", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            Spacer(Modifier.height(16.dp))
        }

        // ----- Fixed bottom: contact button -----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Still need help?",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "Send us a message",
                onClick = {
                    // Open the phone's email app with our address and a subject filled in
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                        putExtra(Intent.EXTRA_SUBJECT, "Phsar-Agri support")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, "No email app found on this phone.", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

/** A question card: tap to open/close the answer. Green border when open (like your design). */
@Composable
private fun FaqCard(faq: Faq, expanded: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceWhite)
            .border(
                width = if (expanded) 1.5.dp else 1.dp,
                color = if (expanded) MaterialTheme.colorScheme.primary else BorderLight,
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                faq.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (expanded) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = if (expanded) "Hide answer" else "Show answer",
                tint = TextTertiary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(if (expanded) -90f else 90f)   // ⌃ when open, ⌄ when closed
            )
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Text(faq.answer, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}