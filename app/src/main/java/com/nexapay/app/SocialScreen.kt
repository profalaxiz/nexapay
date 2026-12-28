
package com.nexapay.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SocialScreen(store: AppStore) {

    val user = store.current ?: return

    var email by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var friendToRemove by remember {
        mutableStateOf<User?>(null)
    }

    val incoming = store.friendRequests.filter {
        it.receiverId == user.id &&
                it.status == "PENDING"
    }

    val outgoing = store.friendRequests.filter {
        it.senderId == user.id &&
                it.status == "PENDING"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Friends",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Find a friend by email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                val result = store.sendFriendRequest(email)

                feedback = result ?: "Friend request sent."

                if (result == null) {
                    email = ""
                }
            },
            enabled = email.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send friend request")
        }

        if (feedback.isNotBlank()) {
            Text(
                feedback,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            "Incoming requests (${incoming.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (incoming.isEmpty()) {
            Text("No incoming requests.")
        }

        incoming.forEach { request ->

            val sender = store.users.find {
                it.id == request.senderId
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        sender?.name ?: "Unknown user",
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        sender?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                feedback = store.respondFriendRequest(
                                    request.id, true
                                ) ?: "Friend request accepted."
                            }
                        ) {
                            Text("Accept")
                        }

                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                feedback = store.respondFriendRequest(
                                    request.id, false
                                ) ?: "Request declined."
                            }
                        ) {
                            Text("Decline")
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            "Outgoing requests (${outgoing.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (outgoing.isEmpty()) {
            Text("No outgoing requests.")
        }

        outgoing.forEach { request ->

            val receiver = store.users.find {
                it.id == request.receiverId
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(receiver?.name ?: "Unknown user")
                        Text(
                            "Pending",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    TextButton(
                        onClick = {
                            feedback = store.cancelFriendRequest(
                                request.id
                            ) ?: "Request cancelled."
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            "Your friends (${store.friends.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (store.friends.isEmpty()) {
            Text("Add friends to get started.")
        }

        store.friends.forEach { friend ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            friend.name,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            friend.email,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    TextButton(
                        onClick = { friendToRemove = friend }
                    ) {
                        Text("Remove")
                    }
                }
            }
        }
    }

    friendToRemove?.let { friend ->

        AlertDialog(
            onDismissRequest = { friendToRemove = null },
            title = { Text("Remove friend?") },
            text = {
                Text("Remove ${friend.name} from your friends?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        feedback = store.removeFriend(
                            friend.id
                        ) ?: "Friend removed."

                        friendToRemove = null
                    }
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { friendToRemove = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
