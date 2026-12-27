package com.example.phsar_agri.ui.screens.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.ChatMessage
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.components.cloudinaryThumbnail
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ConversationScreen(
    otherUserId: String,
    onBack: () -> Unit,
    onOpenProfile: (userId: String) -> Unit,
    viewModel: ConversationViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var text by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    // The message I long-pressed to delete (null = no dialog)
    var messageToDelete by remember { mutableStateOf<ChatMessage?>(null) }
    // The photo shown full screen (null = none)
    var openPhotoUrl by remember { mutableStateOf<String?>(null) }

    // Android's photo picker (no permission needed)
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.sendPhoto(context, uri)
    }

    // "Today" / "Yesterday" in English or Khmer
    val todayText = stringResource(R.string.today)
    val yesterdayText = stringResource(R.string.yesterday)

    LaunchedEffect(otherUserId) { viewModel.load(otherUserId) }

    // Scroll to the newest message whenever a message arrives
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Column(Modifier.fillMaxSize()) {
        // ----- Top bar: back + photo + name -----
        ChatTopBar(
            user = uiState.otherUser,
            onBack = onBack,
            onOpenProfile = onOpenProfile
        )
        HorizontalDivider(color = BorderLight)

        // ----- Messages -----
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                uiState.chatId == null -> Text(
                    uiState.errorMessage ?: stringResource(R.string.could_not_open_chat),
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp)
                )

                uiState.messages.isEmpty() -> Text(
                    stringResource(R.string.no_messages_yet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp)
                )

                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(uiState.messages, key = { _, m -> m.messageId }) { index, message ->
                        // Show "Today" / "Yesterday" / a date when the day changes
                        val previous = uiState.messages.getOrNull(index - 1)
                        if (previous == null || dayKey(previous.createdAt) != dayKey(message.createdAt)) {
                            DayLabel(dayLabel(message.createdAt, todayText, yesterdayText))
                        }
                        val isMine = message.senderId == viewModel.myId
                        MessageBubble(
                            message = message,
                            isMine = isMine,
                            // Only my own messages can be deleted
                            onLongPress = if (isMine) ({ messageToDelete = message }) else null,
                            onOpenPhoto = { url -> openPhotoUrl = url }
                        )
                    }
                }
            }
        }

        // ----- Photo uploading -----
        if (uiState.isSendingPhoto) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.sending_photo),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // ----- Error (e.g. message not sent) -----
        if (uiState.chatId != null) {
            uiState.errorMessage?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        }

        // ----- Photo button + type + send -----
        MessageInput(
            text = text,
            onTextChange = { if (it.length <= 1000) text = it },
            enabled = uiState.chatId != null,
            isSendingPhoto = uiState.isSendingPhoto,
            onPickPhoto = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onSend = {
                viewModel.send(text)
                text = ""
            }
        )
    }

    // ----- "Delete message?" -----
    messageToDelete?.let { message ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text(stringResource(R.string.delete_message_title)) },
            text = { Text(stringResource(R.string.delete_message_text)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMessage(message.messageId)
                    messageToDelete = null
                }) {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    // ----- Full-screen photo -----
    openPhotoUrl?.let { url ->
        Dialog(
            onDismissRequest = { openPhotoUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { openPhotoUrl = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = stringResource(R.string.photo_label),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
                IconButton(
                    onClick = { openPhotoUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.close),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatTopBar(
    user: User?,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val isFarmer = user?.roles?.contains(UserRole.FARMER) == true
    Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
        }
        if (user != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    // Tap the name to open the farmer's profile (only for farmers)
                    .clickable(enabled = isFarmer) { onOpenProfile(user.uid) }
                    .padding(4.dp)
            ) {
                UserAvatar(name = user.name, imageUrl = user.profileImageUrl, size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        user.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (isFarmer) {
                            stringResource(
                                R.string.farmer_province,
                                user.location.ifBlank { stringResource(R.string.cambodia) }
                            )
                        } else {
                            stringResource(R.string.role_buyer)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DayLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = TextTertiary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    onLongPress: (() -> Unit)?,
    onOpenPhoto: (String) -> Unit
) {
    // My messages: green, on the right. Their messages: white, on the left.
    val shape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
    }

    // Tap = open the photo; long-press = delete (my messages only)
    val gestures = Modifier.pointerInput(message.messageId, onLongPress != null) {
        detectTapGestures(
            onTap = { if (message.isPhoto) onOpenPhoto(message.imageUrl) },
            onLongPress = { onLongPress?.invoke() }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        if (message.isPhoto) {
            // ----- Photo bubble -----
            AsyncImage(
                model = cloudinaryThumbnail(message.imageUrl, 240.dp),
                contentDescription = stringResource(R.string.photo_label),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(220.dp)
                    .clip(shape)
                    .background(AccentSurface)
                    .then(gestures)
            )
        } else {
            // ----- Text bubble -----
            Surface(
                shape = shape,
                color = if (isMine) MaterialTheme.colorScheme.primary else SurfaceWhite,
                shadowElevation = if (isMine) 0.dp else 1.dp,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .then(gestures)
            ) {
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isMine) Color.White else TextPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
        Text(
            message.createdAt?.let { timeFormat.format(it.toDate()) } ?: stringResource(R.string.sending),
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
        )
    }
}

@Composable
private fun MessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    enabled: Boolean,
    isSendingPhoto: Boolean,
    onPickPhoto: () -> Unit,
    onSend: () -> Unit
) {
    val canSend = enabled && text.isNotBlank()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()   // moves up above the keyboard
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Photo button
        IconButton(onClick = onPickPhoto, enabled = enabled && !isSendingPhoto) {
            if (isSendingPhoto) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Icon(
                    painterResource(R.drawable.ic_image),
                    contentDescription = stringResource(R.string.send_photo),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            enabled = enabled,
            placeholder = { Text(stringResource(R.string.write_message), color = TextTertiary) },
            maxLines = 4,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                disabledContainerColor = SurfaceWhite,
                unfocusedBorderColor = BorderLight
            ),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    // Faded green when there is nothing to send
                    MaterialTheme.colorScheme.primary.copy(alpha = if (canSend) 1f else 0.4f)
                )
                .clickable(enabled = canSend, onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_send),
                contentDescription = stringResource(R.string.send),
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ---------- Date helpers ----------

private val timeFormat = SimpleDateFormat("HH:mm", Locale.ENGLISH)
private val dayFormat = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
private val keyFormat = SimpleDateFormat("yyyyMMdd", Locale.ENGLISH)

/** Same key = same day. */
private fun dayKey(ts: Timestamp?): String = ts?.let { keyFormat.format(it.toDate()) } ?: "today"

/** "Today", "Yesterday" or "12 Dec 2026". */
private fun dayLabel(ts: Timestamp?, todayText: String, yesterdayText: String): String {
    if (ts == null) return todayText
    val day = Calendar.getInstance().apply { time = ts.toDate() }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        sameDay(day, today) -> todayText
        sameDay(day, yesterday) -> yesterdayText
        else -> dayFormat.format(ts.toDate())
    }
}

private fun sameDay(a: Calendar, b: Calendar): Boolean =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)