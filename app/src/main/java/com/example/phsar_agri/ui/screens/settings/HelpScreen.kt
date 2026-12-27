package com.example.phsar_agri.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.components.AppMessages
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

// ⚠️ Change this to your team's real email address
private const val SUPPORT_EMAIL = "phsariagri@gmail.com"

/** Question + answer, saved as string IDs so they show in English or Khmer. */
private data class Faq(@StringRes val question: Int, @StringRes val answer: Int)

private val faqs = listOf(
    Faq(R.string.faq1_q, R.string.faq1_a),
    Faq(R.string.faq2_q, R.string.faq2_a),
    Faq(R.string.faq3_q, R.string.faq3_a),
    Faq(R.string.faq4_q, R.string.faq4_a),
    Faq(R.string.faq5_q, R.string.faq5_a)
)

@Composable
fun HelpScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val noEmailAppText = stringResource(R.string.no_email_app)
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
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
                }
                Text(
                    stringResource(R.string.help_support),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))

            Text(stringResource(R.string.faq), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
                stringResource(R.string.reviews_users_note),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.version_label), style = MaterialTheme.typography.bodySmall, color = TextTertiary)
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
                stringResource(R.string.still_need_help),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = stringResource(R.string.send_us_message),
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
                        AppMessages.warning(noEmailAppText)   // yellow pop-up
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
                stringResource(faq.question),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (expanded) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = if (expanded) stringResource(R.string.hide_answer)
                else stringResource(R.string.show_answer),
                tint = TextTertiary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(if (expanded) -90f else 90f)   // ⌃ when open, ⌄ when closed
            )
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(faq.answer), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}