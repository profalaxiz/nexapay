
package com.nexapay.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun WalletSummaryButton(userId: String) {

    var showSummary by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showSummary = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Wallet summary")
    }

    if (showSummary) {
        WalletSummaryDialog(
            userId = userId,
            onDismiss = { showSummary = false }
        )
    }
}

@Composable
private fun WalletSummaryDialog(
    userId: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var summary by remember {
        mutableStateOf<WalletSummary?>(null)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    DisposableEffect(context, userId) {

        val connection = object : ServiceConnection {

            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?
            ) {
                val binder =
                    service as? WalletSummaryService.LocalBinder

                summary = runCatching {
                    binder?.getSummary(userId)
                }.getOrNull()

                if (summary == null) {
                    error = "Could not generate wallet summary"
                }
            }

            override fun onServiceDisconnected(
                name: ComponentName?
            ) {
                summary = null
                error = "Service disconnected"
            }
        }

        val intent = Intent(
            context,
            WalletSummaryService::class.java
        )

        val bound = context.bindService(
            intent,
            connection,
            Context.BIND_AUTO_CREATE
        )

        if (!bound) {
            error = "Could not connect to summary service"
        }

        onDispose {
            runCatching {
                context.unbindService(connection)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wallet summary") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val data = summary

                when {
                    error != null -> Text(error.orEmpty())

                    data == null -> {
                        CircularProgressIndicator()
                    }

                    else -> {
                        SummaryRow(
                            "Transactions",
                            data.transactionCount.toString()
                        )

                        SummaryRow(
                            "Total credits",
                            "+${money(data.totalCredits)}"
                        )

                        SummaryRow(
                            "Total debits",
                            money(-data.totalDebits)
                        )

                        HorizontalDivider()

                        SummaryRow(
                            "Net wallet movement",
                            money(data.netAmount)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value)
    }
}
