package com.nexapay.app

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

private val wsPositive = Color(0xFF087B60)

@Composable
fun WalletScreen(store: AppStore, page: String, go: (String) -> Unit) {
    val me = store.current ?: return
    key(page, me.id) {
        when (page) {
            "wallet" -> WalletOverview(store, me, go)
            "topup" -> TopUpPage(store, me, go)
            "transfer" -> TransferPage(store, me, go, false)
            "receive" -> ReceivePage(me, go)
            "pay" -> TransferPage(store, me, go, true)
            "transactions" -> TransactionPage(store, me, go)
            "paymentmethods" -> PaymentMethodsPage(store, go)
            else -> WalletOverview(store, me, go)
        }
    }
}

@Composable
fun ServicesScreen(store: AppStore, page: String, go: (String) -> Unit) {
    val me = store.current ?: return
    key(page, me.id) {
        when (page) {
            "recharge" -> RechargePage(store, me, go)
            "bills" -> BillsPage(store, me, go)
            "events" -> EventsPage(store, me, go)
            "giftcards" -> GiftCardsPage(store, me, go)
            else -> ServicesOverview(store, me, go)
        }
    }
}

@Composable
private fun WsPage(
    title: String,
    subtitle: String,
    back: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (back != null) {
                IconButton(onClick = back, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                }
                Spacer(Modifier.width(6.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
        content()
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun WsSection(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
    }
}

@Composable
private fun WsFeedback(text: String?, success: Boolean = false) {
    if (text != null) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (success) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer
        ) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(if (success) Icons.Default.CheckCircle else Icons.Default.Error, null,
                    tint = if (success) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer)
                Text(text, color = if (success) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun WsField(
    label: String,
    value: String,
    change: (String) -> Unit,
    placeholder: String = "",
    keyboard: KeyboardType = KeyboardType.Text,
    leading: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        label = { Text(label) },
        placeholder = if (placeholder.isNotBlank()) ({ Text(placeholder) }) else null,
        prefix = if (leading != null) ({ Text(leading) }) else null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun WsPrimary(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WsConfirm(title: String, details: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(details) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun WsBalance(user: User, title: String = "Available balance") {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f), modifier = Modifier.weight(1f))
                Icon(Icons.Default.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.onPrimary)
            }
            Text(money(user.balance), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold)
            Text("USD wallet  •  " + user.name, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun WsAction(icon: ImageVector, title: String, subtitle: String? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WsActionPair(
    firstIcon: ImageVector, firstTitle: String, firstSubtitle: String?, firstClick: () -> Unit,
    secondIcon: ImageVector, secondTitle: String, secondSubtitle: String?, secondClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WsAction(firstIcon, firstTitle, firstSubtitle, Modifier.weight(1f), firstClick)
        WsAction(secondIcon, secondTitle, secondSubtitle, Modifier.weight(1f), secondClick)
    }
}

@Composable
private fun WalletOverview(store: AppStore, user: User, go: (String) -> Unit) {
    WsPage("My wallet", "Your balance, payments and money goals.") {
        WsBalance(user)
        WsActionPair(Icons.Default.Add, "Top up", "Add funds", { go("topup") },
            Icons.AutoMirrored.Filled.Send, "Send money", "Pay another user", { go("transfer") })
        WsActionPair(Icons.Default.QrCode, "Receive", "Your personal QR", { go("receive") },
            Icons.Default.QrCodeScanner, "Scan & pay", "Scan a payment code", { go("pay") })
        WsSection("Money management")
        WsActionPair(Icons.Default.Savings, "Saving goals", "Set money aside", { go("savings") },
            Icons.Default.Insights, "Spending analysis", "Understand spending", { go("analytics") })
        WsAction(
            Icons.Default.CreditCard,
            "Payment methods",
            "Manage saved cards and bank accounts",
            Modifier.fillMaxWidth(),
            { go("paymentmethods") }
        )
        WsSection("Recent activity", "View all") { go("transactions") }
        val entries = store.transactions.filter { it.userId == user.id }.asReversed().take(4)
        if (entries.isEmpty()) Text("No transactions yet. Top up your wallet to begin.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        entries.forEach { WsTransaction(it) }
    }
}

@Composable
private fun WsAmounts(amounts: List<Long>, selected: Long?, onSelect: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        amounts.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { value ->
                    val active = selected == value
                    OutlinedButton(
                        onClick = { onSelect(value) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(money(value), fontWeight = FontWeight.SemiBold) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PaymentMethodsPage(
    store: AppStore,
    go: (String) -> Unit
) {

    var feedback by remember {
        mutableStateOf<String?>(null)
    }

    var success by remember {
        mutableStateOf(false)
    }

    var removing by remember {
        mutableStateOf<PaymentMethod?>(null)
    }

    fun result(error: String?, message: String) {
        success = error == null
        feedback = error ?: message
    }

    WsPage(
        "Payment methods",
        "Manage your saved payment methods.",
        { go("wallet") }
    ) {

        WsFeedback(feedback, success)

        if (store.paymentMethods.isEmpty()) {
            Text("No saved payment methods.")
        }

        store.paymentMethods.forEach { method ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Icon(
                            imageVector = if (method.kind == "CARD") {
                                Icons.Default.CreditCard
                            } else {
                                Icons.Default.AccountBalance
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )

                        Column(Modifier.weight(1f)) {

                            Text(
                                method.label,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "•••• ${method.last4}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (method.isDefault) {
                            Badge {
                                Text("Default")
                            }
                        }
                    }

                    Text(
                        if (method.kind == "CARD") {
                            "Sample debit card"
                        } else {
                            "Sample bank account"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        if (!method.isDefault) {
                            TextButton(
                                onClick = {
                                    result(
                                        store.setDefaultPaymentMethod(
                                            method.id
                                        ),
                                        "Default payment method updated."
                                    )
                                }
                            ) {
                                Text("Set as default")
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }

                        TextButton(
                            onClick = { removing = method }
                        ) {
                            Text(
                                "Remove",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        WsPrimary("Add sample card") {
            result(
                store.addPaymentMethod("CARD"),
                "Card added successfully."
            )
        }

        OutlinedButton(
            onClick = {
                result(
                    store.addPaymentMethod("BANK"),
                    "Bank account added successfully."
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add sample bank account")
        }
    }

    removing?.let { method ->

        WsConfirm(
            "Remove payment method?",
            "${method.label} •••• ${method.last4}",
            { removing = null }
        ) {
            result(
                store.removePaymentMethod(method.id),
                "Payment method removed."
            )

            removing = null
        }
    }
}


@Composable
private fun TopUpPage(
    store: AppStore,
    user: User,
    go: (String) -> Unit
) {

    var amount by remember { mutableStateOf("") }

    var selectedId by remember {
        mutableStateOf(
            store.paymentMethods.firstOrNull {
                it.isDefault
            }?.id
        )
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    var success by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }

    val value = parseMoney(amount)

    val selectedMethod = store.paymentMethods.firstOrNull {
        it.id == selectedId
    }

    val methodName = selectedMethod?.let {
        "${it.label} •••• ${it.last4}"
    } ?: "Sandbox voucher"

    WsPage(
        "Top up",
        "Add funds to your wallet.",
        { go("wallet") }
    ) {

        WsBalance(user, "Current balance")

        WsSection("Choose amount")

        WsAmounts(
            listOf(1000L, 2500L, 5000L, 10000L),
            value
        ) {
            amount = (it / 100).toString()
            message = null
        }

        WsField(
            "Custom amount (USD)",
            amount,
            { amount = it; message = null },
            "0.00",
            KeyboardType.Decimal,
            "$"
        )

        WsSection("Payment method", "Manage") {
            go("paymentmethods")
        }

        store.paymentMethods.forEach { method ->

            WsOption(
                "${method.label} •••• ${method.last4}",
                if (method.isDefault) {
                    "Default payment method"
                } else if (method.kind == "CARD") {
                    "Sample debit card"
                } else {
                    "Sample bank account"
                },
                selectedId == method.id
            ) {
                selectedId = method.id
            }
        }

        WsOption(
            "Sandbox voucher",
            "Prepaid wallet credit",
            selectedMethod == null
        ) {
            selectedId = null
        }

        WsFeedback(message, success)

        WsPrimary(
            if (value != null && value > 0) {
                "Top up " + money(value)
            } else {
                "Top up wallet"
            },
            value != null && value > 0
        ) {
            confirm = true
        }
    }

    if (confirm && value != null && value > 0) {

        WsConfirm(
            "Confirm top up",
            "Add ${money(value)} in sandbox funds using $methodName?",
            { confirm = false }
        ) {

            confirm = false

            val error = store.topUp(
                value,
                selectedId
            )

            success = error == null

            message =
                error ?: ("Top-up successful. " + "${money(value)} has been added to your wallet.")

            if (success) amount = ""
        }
    }
}


@Composable
private fun WsOption(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            RadioButton(selected = selected, onClick = null)
        }
    }
}

private fun qrRecipient(raw: String): String? {
    val text = raw.trim()
    if (text.startsWith("nexapay:", ignoreCase = true)) {
        val payload = text.substringAfter(':').trim()
        return payload.takeIf { it.isNotEmpty() }
    }
    if (text.contains("@") && !text.contains("://") && !text.contains(" ")) return text
    return null
}

@Composable
private fun TransferPage(store: AppStore, me: User, go: (String) -> Unit, qr: Boolean) {
    var recipient by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    val value = parseMoney(amount)
    val normalizedRecipient = if (qr) qrRecipient(recipient) else recipient.trim().takeIf { it.isNotEmpty() }
    val target = store.users.firstOrNull { it.active && !it.admin && (it.email.equals(normalizedRecipient, true) || it.id.equals(normalizedRecipient, true)) && it.id != me.id }
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            recipient = result.contents
            success = false
            message = if (qrRecipient(recipient) == null) "This is not a valid NexaPay payment QR." else null
        }
    }

    WsPage(
        if (qr) "Scan & pay" else "Send money",
        if (qr) "Pay a NexaPay user using their QR code." else "Send money directly to another wallet.",
        { go("wallet") }
    ) {
        if (qr) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.QrCodeScanner, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Point camera at a NexaPay QR code", fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    WsPrimary("Open QR scanner") {
                        runCatching {
                            scanner.launch(
                                ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                    .setPrompt("Scan a NexaPay payment code")
                                    .setBeepEnabled(false)
                                    .setOrientationLocked(false)
                            )
                        }.onFailure {
                            success = false
                            message = "Camera scanner unavailable. Enter a payment code manually."
                        }
                    }
                }
            }
            OutlinedButton(onClick = { go("receive") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCode, null)
                Spacer(Modifier.width(8.dp)); Text("Show my receiving QR")
            }
            WsField("NexaPay code or email", recipient, { recipient = it; message = null }, "nexapay:sam@nexapay.demo", KeyboardType.Email)
        } else {
            WsField("Recipient email or user ID", recipient, { recipient = it; message = null }, "sam@nexapay.demo", KeyboardType.Email)
        }
        if (target != null) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(target.name, fontWeight = FontWeight.Bold)
                        Text(target.email, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.CheckCircle, "Recipient found", tint = wsPositive)
                }
            }
        }
        val recipients = store.users.filter { it.id != me.id && !it.admin && it.active }.take(4)
        if (recipients.isNotEmpty()) {
            WsSection("Contacts")
            recipients.forEach { user ->
                WsOption(user.name, user.email, target?.id == user.id) {
                    recipient = if (qr) "nexapay:" + user.email else user.email
                    message = null
                }
            }
        }
        WsField("Amount (USD)", amount, { amount = it; message = null }, "0.00", KeyboardType.Decimal, "$")
        Text("Available: ${money(me.balance)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        WsFeedback(message, success)
        WsPrimary(if (value != null && value > 0) "Review " + money(value) else "Review payment",
            value != null && value > 0 && normalizedRecipient != null) {
            success = false
            when {
                target == null -> message = "Recipient not found. Choose a valid account."
                value != null && value > me.balance -> message = "Insufficient balance. Top up your wallet to continue."
                else -> confirm = true
            }
        }
    }
    if (confirm && normalizedRecipient != null && value != null && value > 0) {
        WsConfirm("Confirm payment", "Send ${money(value)} to ${target?.name ?: normalizedRecipient}?", { confirm = false }) {
            confirm = false
            val error = store.transfer(normalizedRecipient, value)
            success = error == null
            message = error ?: "Payment successful. ${money(value)} has been sent to ${target?.name ?: normalizedRecipient}."
            if (success) amount = ""
        }
    }
}

private fun makeQrBitmap(content: String): Bitmap {
    val dimension = 480
    val matrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, dimension, dimension)
    val pixels = IntArray(dimension * dimension) { i ->
        if (matrix[i % dimension, i / dimension]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
    }
    return Bitmap.createBitmap(pixels, dimension, dimension, Bitmap.Config.ARGB_8888)
}

@Composable
private fun ReceivePage(me: User, go: (String) -> Unit) {
    val raw = "nexapay:" + me.email
    val bitmap = remember(raw) { runCatching { makeQrBitmap(raw) }.getOrNull() }
    WsPage("Receive money", "Let other NexaPay users scan your personal QR.", { go("wallet") }) {
        Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                Text(me.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text(me.email, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                if (bitmap != null) Image(bitmap.asImageBitmap(), "Personal NexaPay payment QR code",
                    Modifier.fillMaxWidth(.88f).aspectRatio(1f).background(Color.White, RoundedCornerShape(12.dp)).padding(8.dp))
                else Text("QR code could not be generated. Use the email or payment code below.")
                Text("Payment code", color = MaterialTheme.colorScheme.onSurfaceVariant)
                SelectionContainer { Text(raw, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
            }
        }
        WsPrimary("Scan someone else's code") { go("pay") }
    }
}

@Composable
private fun WsTransaction(tx: Tx) {
    val context = LocalContext.current
    val outgoing = tx.amount < 0
    val color = if (outgoing) MaterialTheme.colorScheme.onSurface else wsPositive
    Surface(
        onClick = {
            val intent = Intent(
                context,
                ReceiptActivity::class.java
            )

            intent.putExtra(
                ReceiptActivity.EXTRA_TRANSACTION_ID,
                tx.id
            )

            context.startActivity(intent)
        },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(if (outgoing) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward, if (outgoing) "Outgoing" else "Incoming",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(tx.title, fontWeight = FontWeight.SemiBold)
                Text(tx.category + "  •  " + tx.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text((if (outgoing) "−" else "+") + money(kotlin.math.abs(tx.amount)), color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TransactionPage(store: AppStore, me: User, go: (String) -> Unit) {
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val all = store.transactions.filter { it.userId == me.id }.asReversed()
    val list = all.filter {
        (filter == "All" || (filter == "In" && it.amount > 0) || (filter == "Out" && it.amount < 0)) &&
            (search.isBlank() || it.title.contains(search, true) || it.category.contains(search, true) || it.date.contains(search, true))
    }
    val orders = store.orders.filter { it.userId == me.id }.asReversed()
    WsPage("Transactions", "Your full wallet activity and service receipts.", { go("wallet") }) {
        WalletSummaryButton(me.id)
        WsField("Search history", search, { search = it }, "Name, category or date")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "In", "Out").forEach { option ->
                FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option) })
            }
        }
        Text("${list.size} transactions", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        if (list.isEmpty()) Text("No matching transactions.", style = MaterialTheme.typography.bodyMedium)
        list.forEach { WsTransaction(it) }
        if (orders.isNotEmpty()) {
            WsSection("Service receipts")
            orders.forEach { WsReceipt(it) }
        }
    }
}

@Composable
private fun ServicesOverview(store: AppStore, me: User, go: (String) -> Unit) {
    WsPage("Services", "Everyday essentials, ready to pay with your wallet.") {
        WsBalance(me)
        WsSection("Pay & book")
        WsActionPair(Icons.Default.PhoneAndroid, "Mobile recharge", "Phone credit and data", { go("recharge") },
            Icons.AutoMirrored.Filled.ReceiptLong, "Utility bills", "Electricity, water and internet", { go("bills") })
        WsActionPair(Icons.Default.ConfirmationNumber, "Event booking", "Reserve digital tickets", { go("events") },
            Icons.Default.CardGiftcard, "Gift cards", "Purchase digital vouchers", { go("giftcards") })
        WsSection("Social payments")
        WsActionPair(Icons.Default.Group, "Split bill", "Share an expense", { go("split") },
            Icons.Default.Redeem, "Gift envelopes", "Send a personal gift", { go("envelopes") })
        WsSection("Smart money")
        WsActionPair(Icons.Default.Autorenew, "Subscriptions", "Recurring payments", { go("subscriptions") },
            Icons.Default.Stars, "Rewards", "Earn and claim points", { go("rewards") })
        WsActionPair(Icons.Default.Savings, "Saving goals", "Build your savings", { go("savings") },
            Icons.Default.Insights, "Spending analysis", "See where it goes", { go("analytics") })
        val recent = store.orders.lastOrNull { it.userId == me.id }
        if (recent != null) {
            WsSection("Latest receipt", "History") { go("transactions") }
            WsReceipt(recent)
        }
    }
}

@Composable
private fun WsCheckout(store: AppStore, me: User, kind: String, detail: String, amount: Long?, valid: Boolean, label: String) {
    var confirm by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var receiptId by remember { mutableStateOf<String?>(null) }
    val receipt = store.orders.firstOrNull { it.id == receiptId }
    val total = amount ?: 0L
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row {
                Text("Order total", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(money(total), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }
            Row {
                Text("Wallet balance", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(money(me.balance), fontWeight = FontWeight.Medium)
            }
        }
    }
    WsFeedback(message, message?.startsWith("Payment completed.") == true)
    if (receipt != null) {
        WsFeedback("Order successful. Your receipt is ready.", true)
        WsReceipt(receipt)
    }
    WsPrimary(label, valid && amount != null && amount > 0) {
        receiptId = null
        if (total > me.balance) message = "Insufficient balance. Please top up your wallet."
        else {
            message = null
            confirm = true
        }
    }
    if (confirm) {
        WsConfirm("Review order", "$kind\n$detail\nTotal: ${money(total)}\n\nPay using your virtual wallet?",
            { confirm = false }) {
            confirm = false
            val previously = store.orders.map { it.id }.toSet()
            val error = store.purchase(kind, detail, total)
            message = error
            if (error == null) {
                receiptId = store.orders.lastOrNull { it.id !in previously && it.userId == me.id }?.id
                if (receiptId == null) message = "Payment completed. See your transaction history."
            }
        }
    }
}

@Composable
private fun WsReceipt(order: Order) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, null, tint = wsPositive)
                Spacer(Modifier.width(8.dp))
                Text(order.kind, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(money(order.amount), fontWeight = FontWeight.SemiBold)
            }
            Text(order.detail, style = MaterialTheme.typography.bodyMedium)
            Text(order.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = .14f))
            Text(
                when (order.kind) {
                    "Gift cards" -> "Voucher code"
                    "Event booking" -> "Ticket reference"
                    else -> "Transaction reference"
                },
                style = MaterialTheme.typography.labelSmall
            )
            SelectionContainer { Text(order.code, fontWeight = FontWeight.Bold) }
            Text(
                "Sandbox receipt",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (order.kind == "Event booking") {
                val ticket = remember(order.code) { runCatching { makeQrBitmap("nexapay-ticket:" + order.code) }.getOrNull() }
                if (ticket != null) {
                    Text("Sandbox ticket QR", style = MaterialTheme.typography.labelSmall)
                    Image(ticket.asImageBitmap(), "Sandbox ticket QR", modifier = Modifier.align(Alignment.CenterHorizontally)
                        .size(126.dp).background(Color.White).padding(6.dp))
                }
            }
        }
    }
}

@Composable
private fun RechargePage(store: AppStore, me: User, go: (String) -> Unit) {
    var phone by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("Nexa Mobile") }
    var plan by remember { mutableStateOf(1000L) }
    WsPage("Mobile recharge", "Recharge a sample mobile number.", { go("services") }) {
        WsField("Phone number", phone, { phone = it }, "+123456789", KeyboardType.Phone)
        WsSection("Operator")
        listOf("Nexa Mobile", "Orbit Telecom", "City Connect").forEach { name ->
            WsOption(name, "Mobile network", name == provider) { provider = name }
        }
        WsSection("Recharge amount")
        WsAmounts(listOf(500L, 1000L, 2000L, 5000L), plan) { plan = it }
        val cleanNumber = phone.filter { it.isDigit() }
        val valid = cleanNumber.length in 7..15 && phone.all { it.isDigit() || it in listOf('+', ' ', '-', '(', ')') }
        WsCheckout(store, me, "Mobile recharge", "$provider • $phone", plan, valid, "Recharge now")
    }
}

@Composable
private fun BillsPage(store: AppStore, me: User, go: (String) -> Unit) {
    var type by remember { mutableStateOf("Electricity") }
    var account by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    WsPage("Utility bills", "Manage your monthly bills.", { go("services") }) {
        WsSection("Bill category")
        listOf("Electricity", "Water", "Internet", "Gas").forEach { utility ->
            WsOption(utility, "Utility provider", type == utility) { type = utility }
        }
        WsField("Sample account / bill number", account, { account = it }, "UTIL-001")
        WsField("Bill amount (USD)", amount, { amount = it }, "0.00", KeyboardType.Decimal, "$")
        WsCheckout(store, me, "Utility bills", "$type • Account $account", parseMoney(amount), account.isNotBlank(), "Pay bill")
    }
}

private data class WsEvent(val name: String, val date: String, val venue: String, val amount: Long)

@Composable
private fun EventsPage(store: AppStore, me: User, go: (String) -> Unit) {
    val events = remember {
        listOf(
            WsEvent("City Lights Cinema", "Jan 10 • 7 PM", "Central Cinema", 1200L),
            WsEvent("Spring Music Live", "Jan 16 • 6 PM", "Riverside Hall", 3500L),
            WsEvent("Weekend Sports Cup", "Jan 24 • 3 PM", "City Arena", 2200L),
            WsEvent("Design & Tech Meetup", "Feb 6 • 10 AM", "Innovation Centre", 800L)
        )
    }
    var event by remember { mutableStateOf(events.first()) }
    var quantity by remember { mutableStateOf(1) }
    WsPage("Event booking", "Discover and book events.", { go("services") }) {
        WsSection("Choose an event")
        events.forEach { option ->
            WsOption(option.name, "${option.date} · ${option.venue} · ${money(option.amount)} / ticket", event == option) { event = option }
        }
        WsSection("Ticket quantity")
        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("General admission", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { quantity-- }, enabled = quantity > 1) { Icon(Icons.Default.Remove, "Remove ticket") }
                Text(quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                IconButton(onClick = { quantity++ }, enabled = quantity < 6) { Icon(Icons.Default.Add, "Add ticket") }
            }
        }
        WsCheckout(store, me, "Event booking", "${event.name} • $quantity ticket(s)", event.amount * quantity, true, "Book tickets")
    }
}

@Composable
private fun GiftCardsPage(store: AppStore, me: User, go: (String) -> Unit) {
    var brand by remember { mutableStateOf("PlayZone") }
    var denomination by remember { mutableStateOf(2500L) }
    WsPage("Gift cards", "Purchase a digital voucher.", { go("services") }) {
        WsSection("Choose a gift card")
        listOf("PlayZone" to "Gaming", "Bean & Brew" to "Coffee", "Stream Club" to "Entertainment",
            "ShopNest" to "Shopping").forEach { (name, category) ->
            WsOption(name, category, brand == name) { brand = name }
        }
        WsSection("Select card value")
        WsAmounts(listOf(1000L, 2500L, 5000L, 10000L), denomination) { denomination = it }
        WsCheckout(store, me, "Gift cards", "$brand • ${money(denomination)} voucher", denomination, true, "Buy gift card")
    }
}
