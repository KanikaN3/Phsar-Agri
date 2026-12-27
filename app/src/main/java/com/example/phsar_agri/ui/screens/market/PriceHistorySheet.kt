package com.example.phsar_agri.ui.screens.market

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.MarketPrice
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Slides up from the bottom when you tap a crop in Market Prices. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceHistorySheet(price: MarketPrice, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = price.cropName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.price_history),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            val low = price.minHistory.takeLast(12)
            val high = price.maxHistory.takeLast(12)

            if (low.size < 2 || low.size != high.size) {
                Text(
                    text = stringResource(R.string.price_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val locale = LocalConfiguration.current.locales[0]
                val months = remember(low.size, price.updatedAt, locale) {
                    monthLabels(low.size, price.updatedAt, locale)
                }
                val firstMid = (low.first() + high.first()) / 2
                val lastMid = (low.last() + high.last()) / 2

                ChangeText(first = firstMid, last = lastMid, months = low.size - 1)
                Spacer(Modifier.height(12.dp))

                PriceHistoryChart(low = low, high = high, monthLabels = months)
                Spacer(Modifier.height(16.dp))

                Row {
                    Column {
                        Text(
                            stringResource(R.string.price_lowest),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("\$%.2f".format(low.min()), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.width(40.dp))
                    Column {
                        Text(
                            stringResource(R.string.price_highest),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("\$%.2f".format(high.max()), style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.price_history_note, price.unit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Compares the average of the first month with the newest month: "Up 12% in 5 months". */
@Composable
private fun ChangeText(first: Double, last: Double, months: Int) {
    val percent = if (first > 0) ((last - first) / first * 100).roundToInt() else 0
    val text = when {
        percent > 0 -> stringResource(R.string.price_up, percent, months)
        percent < 0 -> stringResource(R.string.price_down, abs(percent), months)
        else -> stringResource(R.string.price_same, months)
    }
    Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

/** Month names ending at the month of "updatedAt" (or this month). Khmer names when the app is in Khmer. */
private fun monthLabels(count: Int, updatedAt: Timestamp?, locale: Locale): List<String> {
    val cal = Calendar.getInstance().apply { time = updatedAt?.toDate() ?: Date() }
    val fmt = SimpleDateFormat("MMM", locale)
    val labels = ArrayList<String>()
    repeat(count) {
        labels.add(fmt.format(cal.time))
        cal.add(Calendar.MONTH, -1)
    }
    return labels.reversed()
}