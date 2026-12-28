
package com.nexapay.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GiftOpenDialog(
    gift: Gift,
    senderName: String,
    onClaim: () -> String?,
    onDismiss: () -> Unit
) {
    var opened by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    var error by remember {
        mutableStateOf<String?>(null)
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(opened) {
        if (opened) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(800)
            )
            revealed = true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (revealed) "Gift received!"
                else "A gift for you"
            )
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .graphicsLayer {
                            val wave = sin(
                                progress.value * PI
                            ).toFloat()

                            scaleX = 1f + wave * 0.20f
                            scaleY = 1f + wave * 0.20f
                            rotationZ = wave * 8f
                        }
                        .background(
                            color = Color(0xFF962C45),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (revealed) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.CardGiftcard
                        },
                        contentDescription = if (revealed) {
                            "Gift received"
                        } else {
                            "Unopened gift"
                        },
                        tint = Color(0xFFFFD89C),
                        modifier = Modifier.size(76.dp)
                    )
                }

                if (revealed) {

                    Text(
                        text = money(gift.amount),
                        color = Color(0xFF087B60),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("From $senderName")

                    if (gift.message.isNotBlank()) {
                        Text(gift.message)
                    }

                    Text(
                        "Added to your wallet",
                        color = Color(0xFF087B60)
                    )

                } else {

                    Text(
                        "From $senderName",
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        if (opened) {
                            "Opening your gift..."
                        } else {
                            "A little surprise is waiting for you."
                        }
                    )
                }

                error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        confirmButton = {

            Button(
                enabled = !opened || revealed,
                onClick = {

                    if (revealed) {
                        onDismiss()
                    } else if (!opened) {

                        val result = onClaim()

                        if (result == null) {
                            error = null
                            opened = true
                        } else {
                            error = result
                        }
                    }
                }
            ) {
                Text(
                    when {
                        revealed -> "Done"
                        opened -> "Opening..."
                        else -> "Open gift"
                    }
                )
            }
        },

        dismissButton = {
            if (!opened) {
                TextButton(onClick = onDismiss) {
                    Text("Later")
                }
            }
        }
    )
}
