package com.example.phsar_agri.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.Chat
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.example.phsar_agri.data.repository.ChatRepository

@Composable
fun ChatListScreen(
    onOpenChat: (otherUserId: String) -> Unit,
    viewModel: ChatListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()

    Column(Modifier.fillMaxSize()) {
        // ----- Title -----
        Text(
            stringResource(R.string.nav_chat),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp)
        )

        // ----- Search -----
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            placeholder = { Text(stringResource(R.string.search_conversations), color = TextTertiary) },
            leadingIcon = {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = TextSecondary)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChange("") }) {
                        Icon(
                            painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.clear_search)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                unfocusedBorderColor = BorderLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(8.dp))

        // ----- List -----
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            uiState.errorMessage != null -> Message(uiState.errorMessage!!)

            uiState.totalCount == 0 -> Message(stringResource(R.string.no_conversations))

            uiState.chats.isEmpty() -> Message(stringResource(R.string.no_conversation_matches, query))

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.chats, key = { it.chatId }) { chat ->
                    ChatRow(
                        chat = chat,
                        myId = viewModel.myId,
                        onClick = { onOpenChat(chat.otherUserId(viewModel.myId)) }
                    )
                    HorizontalDivider(color = BorderLight, modifier = Modifier.padding(start = 84.dp, end = 20.dp))
                }
            }
        }
    }
}

/** One conversation: photo, name, last message, time, and the unread number. */
@Composable
private fun ChatRow(chat: Chat, myId: String, onClick: () -> Unit) {
    val name = chat.otherName(myId).ifBlank { stringResource(R.string.user_fallback) }
    // Photos are saved as "📷" → show "📷 Photo" / "📷 រូបថត"
    val lastText = if (chat.lastMessage == ChatRepository.PHOTO_MARKER) {
        stringResource(R.string.photo_label)
    } else {
        chat.lastMessage
    }
    val preview = if (chat.lastSenderId == myId) {
        stringResource(R.string.you_prefix, lastText)
    } else {
        lastText
    }
    val yesterday = stringResource(R.string.yesterday)
    val unread = chat.myUnread(myId)
    val hasUnread = unread > 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(name = name, imageUrl = chat.otherPhoto(myId), size = 52.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (hasUnread) FontWeight.Bold else FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    chatTimeLabel(chat.updatedAt, yesterday),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (hasUnread) MaterialTheme.colorScheme.primary else TextTertiary
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    preview,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (hasUnread) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (hasUnread) {
                    Spacer(Modifier.width(8.dp))
                    UnreadBadge(unread)
                }
            }
        }
    }
}

/** Green circle with the number of unread messages (99+ if more). */
@Composable
private fun UnreadBadge(count: Int) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (count > 99) "99+" else "$count",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp)
    )
}

// ---------- Time label: "9:38", "Yesterday", "Mon", "24 Sep" ----------

private val timeFormat = SimpleDateFormat("HH:mm", Locale.ENGLISH)
private val weekdayFormat = SimpleDateFormat("EEE", Locale.ENGLISH)
private val dateFormat = SimpleDateFormat("d MMM", Locale.ENGLISH)

private fun chatTimeLabel(ts: Timestamp?, yesterdayText: String): String {
    if (ts == null) return ""
    val date = ts.toDate()
    val daysAgo = (startOfDay(Calendar.getInstance()) -
            startOfDay(Calendar.getInstance().apply { time = date })) / 86_400_000L
    return when {
        daysAgo <= 0L -> timeFormat.format(date)
        daysAgo == 1L -> yesterdayText
        daysAgo < 7L -> weekdayFormat.format(date)
        else -> dateFormat.format(date)
    }
}

private fun startOfDay(c: Calendar): Long = c.apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis