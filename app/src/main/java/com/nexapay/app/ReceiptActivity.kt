
package com.nexapay.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class ReceiptActivity : ComponentActivity() {

    companion object {
        const val EXTRA_TRANSACTION_ID = "transaction_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val transactionId =
            intent.getStringExtra(EXTRA_TRANSACTION_ID)

        val store = AppStore(applicationContext)
        val currentUser = store.current

        val transaction = store.transactions.firstOrNull {
            it.id == transactionId &&
                    it.userId == currentUser?.id
        }

        if (transaction == null) {
            Toast.makeText(
                this,
                "Transaction not found",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        setContent {
            NexaPayTheme {
                ReceiptScreen(
                    transaction = transaction,
                    onShare = { shareReceipt(transaction) },
                    onBack = { finish() }
                )
            }
        }
    }

    private fun shareReceipt(transaction: Tx) {

        val receipt = """
            NexaPay - Sandbox transaction receipt

            Description: ${transaction.title}
            Category: ${transaction.category}
            Amount: ${money(transaction.amount)}
            Date: ${transaction.date}
            Reference: ${transaction.id}
            Status: Recorded
        """.trimIndent()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, receipt)
        }

        startActivity(
            Intent.createChooser(shareIntent, "Share receipt")
        )
    }
}

@Composable
private fun ReceiptScreen(
    transaction: Tx,
    onShare: () -> Unit,
    onBack: () -> Unit
) {

    val incoming = transaction.amount > 0
    val amount = if (incoming) {
        "+${money(transaction.amount)}"
    } else {
        money(transaction.amount)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "Transaction receipt",
                style = MaterialTheme.typography.headlineMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Transaction recorded",
                        tint = Color(0xFF087B60),
                        modifier = Modifier.size(54.dp)
                    )

                    Text(
                        if (incoming) "Wallet credit" else "Wallet debit"
                    )

                    Text(
                        amount,
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (incoming) Color(0xFF087B60)
                        else MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        "Recorded",
                        color = Color(0xFF087B60)
                    )

                    HorizontalDivider()

                    ReceiptField("Description", transaction.title)
                    ReceiptField("Category", transaction.category)
                    ReceiptField("Date", transaction.date)
                    ReceiptField("Reference", transaction.id)
                }
            }

            Button(
                onClick = onShare,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Share receipt")
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to transactions")
            }
        }
    }
}

@Composable
private fun ReceiptField(label: String, value: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SelectionContainer {
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}
