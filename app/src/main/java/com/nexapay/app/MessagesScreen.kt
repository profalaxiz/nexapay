
package com.nexapay.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun MessagesScreen(store: AppStore) {

    val user = store.current ?: return

    var selectedFriendId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val selectedFriend = store.friends.firstOrNull {
        it.id == selectedFriendId
    }

    BackHandler(enabled = selectedFriend != null) {
        selectedFriendId = null
    }

    if (selectedFriend != null) {
        ConversationScreen(
            store = store,
            friend = selectedFriend,
            onBack = { selectedFriendId = null }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                "Messages",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        if (store.friends.isEmpty()) {
            item {
                Text("Add friends to start a conversation.")
            }
        }

        items(
            items = store.friends,
            key = { it.id }
        ) { friend ->

            val messages = store.messagesWith(friend.id)
            val lastMessage = messages.lastOrNull()

            val unread = messages.count {
                it.receiverId == user.id && !it.read
            }

            Card(
                onClick = {
                    selectedFriendId = friend.id
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            friend.name.take(1).uppercase(),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(Modifier.weight(1f)) {

                        Text(
                            friend.name,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            lastMessage?.content
                                ?: "Start a conversation",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall
                        )

                        lastMessage?.let {
                            Text(
                                it.timestamp,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (unread > 0) {
                        Badge {
                            Text(unread.toString())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationScreen(
    store: AppStore,
    friend: User,
    onBack: () -> Unit
) {

    val user = store.current ?: return
    val messages = store.messagesWith(friend.id)

    var draft by rememberSaveable(friend.id) {
        mutableStateOf("")
    }

    var error by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(friend.id, messages.size) {

        store.markConversationRead(friend.id)

        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("Back")
            }

            Text(
                friend.name,
                style = MaterialTheme.typography.titleLarge
            )
        }

        HorizontalDivider()

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(
                items = messages,
                key = { it.id }
            ) { message ->

                val outgoing = message.senderId == user.id

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (outgoing) {
                        Arrangement.End
                    } else {
                        Arrangement.Start
                    }
                ) {

                    Column(
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .background(
                                color = if (outgoing) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp)
                    ) {

                        val textColor = if (outgoing) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Text(
                            message.content,
                            color = textColor
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            message.timestamp,
                            color = textColor.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedTextField(
                value = draft,
                onValueChange = {
                    if (it.length <= 500) draft = it
                },
                placeholder = { Text("Write a message...") },
                modifier = Modifier.weight(1f),
                maxLines = 3
            )

            Button(
                enabled = draft.isNotBlank(),
                onClick = {
                    error = store.sendMessage(friend.id, draft)

                    if (error == null) {
                        draft = ""
                    }
                }
            ) {
                Text("Send")
            }
        }
    }
}
