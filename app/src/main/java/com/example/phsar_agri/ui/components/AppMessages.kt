package com.example.phsar_agri.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest

enum class MessageType { SUCCESS, ERROR, WARNING, INFO }

data class AppMessage(val text: String, val type: MessageType)

/**
 * Show a pop-up from anywhere in the app:
 *   AppMessages.success("Product posted")
 *   AppMessages.error("Could not save. Please try again.")
 *   AppMessages.warning("This farmer has no phone number.")
 */
object AppMessages {
    private val _messages = MutableSharedFlow<AppMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<AppMessage> = _messages.asSharedFlow()

    fun success(text: String) { _messages.tryEmit(AppMessage(text, MessageType.SUCCESS)) }
    fun error(text: String) { _messages.tryEmit(AppMessage(text, MessageType.ERROR)) }
    fun warning(text: String) { _messages.tryEmit(AppMessage(text, MessageType.WARNING)) }
    fun info(text: String) { _messages.tryEmit(AppMessage(text, MessageType.INFO)) }
}

private val Amber = Color(0xFFB26A00)
private const val SHOW_MILLIS = 3_500L

/**
 * Put this ONCE in the app (AppNavHost), at the top of the screen.
 * The card slides down from the top, stays 3.5 seconds, then slides back up.
 * The X closes it early. A new message replaces the old one.
 */
@Composable
fun AppMessageHost(modifier: Modifier = Modifier) {
    var current by remember { mutableStateOf<AppMessage?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        AppMessages.messages.collectLatest { msg ->
            current = msg
            visible = true
            delay(SHOW_MILLIS)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut()
    ) {
        current?.let { msg ->
            MessageCard(message = msg, onClose = { visible = false })
        }
    }
}

@Composable
private fun MessageCard(message: AppMessage, onClose: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, shape)
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },   // TalkBack reads it out
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusIcon(message.type)
        Spacer(Modifier.width(12.dp))
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
        )
        IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.close),
                tint = TextTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Outline icons drawn in code (no extra library): check, X, warning triangle, info. */
@Composable
private fun StatusIcon(type: MessageType) {
    val color = when (type) {
        MessageType.SUCCESS -> MaterialTheme.colorScheme.primary
        MessageType.ERROR -> MaterialTheme.colorScheme.error
        MessageType.WARNING -> Amber
        MessageType.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val radius = w / 2 - stroke.width / 2
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            color, Offset(w * x1, h * y1), Offset(w * x2, h * y2),
            strokeWidth = stroke.width, cap = StrokeCap.Round
        )

        when (type) {
            MessageType.SUCCESS -> {
                drawCircle(color, radius, style = stroke)
                val check = Path().apply {
                    moveTo(w * 0.30f, h * 0.52f)
                    lineTo(w * 0.45f, h * 0.66f)
                    lineTo(w * 0.71f, h * 0.38f)
                }
                drawPath(check, color, style = stroke)
            }
            MessageType.ERROR -> {
                drawCircle(color, radius, style = stroke)
                line(0.37f, 0.37f, 0.63f, 0.63f)
                line(0.63f, 0.37f, 0.37f, 0.63f)
            }
            MessageType.WARNING -> {
                val triangle = Path().apply {
                    moveTo(w * 0.5f, h * 0.10f)
                    lineTo(w * 0.94f, h * 0.88f)
                    lineTo(w * 0.06f, h * 0.88f)
                    close()
                }
                drawPath(triangle, color, style = stroke)
                line(0.5f, 0.40f, 0.5f, 0.60f)
                drawCircle(color, 1.4.dp.toPx(), Offset(w * 0.5f, h * 0.74f))
            }
            MessageType.INFO -> {
                drawCircle(color, radius, style = stroke)
                line(0.5f, 0.46f, 0.5f, 0.70f)
                drawCircle(color, 1.4.dp.toPx(), Offset(w * 0.5f, h * 0.31f))
            }
        }
    }
}