package com.nexapay.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.util.Locale

private data class ExtraNotice(val message: String, val error: Boolean = false)

private fun notice(error: String?, success: String) =
    ExtraNotice(error ?: success, error != null)

private fun positiveMoney(value: String): Long? = parseMoney(value)?.takeIf { it > 0L }

private fun prettyCategory(category: String): String =
    category.replace('_', ' ').replace('-', ' ').replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
    }.ifBlank { "Other" }

@Composable
fun ExtrasScreen(store: AppStore, page: String, go: (String) -> Unit) {
    val user = store.current ?: return
    val title = when (page) {
        "split" -> "Split bill"
        "savings" -> "Saving goals"
        "analytics" -> "Spending analytics"
        "rewards" -> "Rewards"
        "subscriptions" -> "Subscriptions"
        "envelopes" -> "Gift envelopes"
        "admin" -> "Administration"
        else -> "More"
    }
    val destination = when (page) {
        "savings", "analytics" -> "wallet"
        "rewards" -> "profile"
        else -> "services"
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (page != "admin") {
                IconButton(onClick = { go(destination) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                }
                Spacer(Modifier.width(6.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (page != "admin" && user.admin) {
            Text("This feature is available to customer accounts.")
            return@Column
        }
        when (page) {
            "split" -> SplitContent(store, user)
            "savings" -> SavingsContent(store, user)
            "analytics" -> AnalyticsContent(store, user)
            "rewards" -> RewardsContent(store, user)
            "subscriptions" -> SubscriptionsContent(store, user)
            "envelopes" -> GiftContent(store, user)
            "admin" -> AdminContent(store, user)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ExtraPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun ExtraHeading(title: String, subtitle: String? = null) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    if (subtitle != null) {
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ExtraBanner(label: String, value: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .82f),
                style = MaterialTheme.typography.labelLarge)
            Text(value, color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            Text(description, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .9f),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ExtraNoticeView(value: ExtraNotice?) {
    if (value == null) return
    val scheme = MaterialTheme.colorScheme
    val background = if (value.error) scheme.errorContainer else scheme.secondaryContainer
    val foreground = if (value.error) scheme.onErrorContainer else scheme.onSecondaryContainer
    Row(
        Modifier.fillMaxWidth().background(background, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(if (value.error) Icons.Default.Info else Icons.Default.CheckCircle,
            contentDescription = null, tint = foreground, modifier = Modifier.size(20.dp))
        Text(value.message, color = foreground, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ExtraTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    keyboard: KeyboardType = KeyboardType.Text,
    placeholder: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = { if (placeholder != null) Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard)
    )
}

@Composable
private fun ExtraEmpty(text: String) {
    Text(
        text, color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}

@Composable
private fun ExtraStatus(status: String, positive: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val background = if (positive) scheme.secondaryContainer else scheme.surfaceVariant
    val textColor = if (positive) scheme.onSecondaryContainer else scheme.onSurfaceVariant
    Text(
        prettyCategory(status.lowercase(Locale.US)),
        color = textColor,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.background(background, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun SplitContent(store: AppStore, user: User) {
    var title by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var feedback by remember { mutableStateOf<ExtraNotice?>(null) }
    val contacts = store.users.filter { it.id != user.id && !it.admin && it.active }
    val recipientEmails = contacts.map { it.email }.filter { it in selected }
    val incoming = store.splits.filter { it.recipientId == user.id }.asReversed()
    val outgoing = store.splits.filter { it.creatorId == user.id }.asReversed()
    val pendingIncoming = incoming.filter { it.status.equals("PENDING", true) }

    ExtraBanner("Awaiting your payment", money(pendingIncoming.sumOf { it.amount }),
        "Request shares from friends, then track each payment.")
    ExtraNoticeView(feedback)
    if (incoming.isNotEmpty()) {
        ExtraHeading("Requests received")
        incoming.forEach { request ->
            key(request.id) {
                ExtraPanel {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(request.title, fontWeight = FontWeight.SemiBold)
                            Text("From " + (store.users.find { it.id == request.creatorId }?.name ?: "User"),
                                style = MaterialTheme.typography.bodySmall)
                        }
                        ExtraStatus(request.status, request.status.equals("PAID", true))
                    }
                    Text(money(request.amount), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    if (request.status.equals("PENDING", true)) {
                        Button(
                            onClick = { feedback = notice(store.paySplit(request.id), "Your share was paid.") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pay share")
                        }
                    }
                }
            }
        }
    }
    ExtraPanel {
        ExtraHeading("New split", "The total is divided evenly between you and the selected friends.")
        ExtraTextField(title, { title = it }, "Bill name", placeholder = "Dinner")
        ExtraTextField(total, { total = it }, "Total bill ($)", KeyboardType.Decimal)
        Text("Choose friends", style = MaterialTheme.typography.labelLarge)
        if (contacts.isEmpty()) ExtraEmpty("Create another customer account before splitting a bill.")
        contacts.forEach { friend ->
            val checked = friend.email in selected
            Row(
                modifier = Modifier.fillMaxWidth().clickable {
                    selected = if (checked) selected - friend.email else selected + friend.email
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = checked, onCheckedChange = {
                    selected = if (it) selected + friend.email else selected - friend.email
                })
                Column(Modifier.weight(1f)) {
                    Text(friend.name, fontWeight = FontWeight.Medium)
                    Text(friend.email, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                }
            }
        }
        val entered = positiveMoney(total)
        if (entered != null && recipientEmails.isNotEmpty()) {
            Text(
                "Approx. " + money(entered / (recipientEmails.size + 1)) + " per person",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Button(onClick = {
            val amount = positiveMoney(total)
            if (amount == null) feedback = ExtraNotice("Enter a valid positive amount.", true)
            else if (title.isBlank()) feedback = ExtraNotice("Enter a bill name.", true)
            else if (recipientEmails.isEmpty()) feedback = ExtraNotice("Choose at least one friend.", true)
            else {
                val error = store.createSplit(title.trim(), recipientEmails, amount)
                feedback = notice(error, "Payment requests created.")
                if (error == null) {
                    title = ""; total = ""; selected = emptySet()
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Create split") }
        ExtraNoticeView(feedback)
    }
    ExtraHeading("Requests sent")
    if (outgoing.isEmpty()) ExtraEmpty("Your payment requests will appear here.")
    outgoing.forEach { request ->
        ExtraPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(request.title, fontWeight = FontWeight.SemiBold)
                    Text("To " + (store.users.find { it.id == request.recipientId }?.name ?: "User"),
                        style = MaterialTheme.typography.bodySmall)
                }
                ExtraStatus(request.status, request.status.equals("PAID", true))
            }
            Text(money(request.amount), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SavingsContent(store: AppStore, user: User) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<ExtraNotice?>(null) }
    val goals = store.goals.filter { it.userId == user.id }.asReversed()

    ExtraBanner("Total saved", money(goals.sumOf { it.saved }),
        "Set money aside in separate savings pockets. Available wallet: " + money(user.balance))
    ExtraNoticeView(feedback)
    ExtraHeading("Your goals")
    if (goals.isEmpty()) ExtraPanel { ExtraEmpty("No goals yet. Start with something worth saving for.") }
    goals.forEach { goal ->
        key(goal.id) {
            var amount by remember { mutableStateOf("") }
            var goalFeedback by remember { mutableStateOf<ExtraNotice?>(null) }
            val progress = if (goal.target > 0) (goal.saved.toDouble() / goal.target).toFloat().coerceIn(0f, 1f) else 0f
            ExtraPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    ExtraStatus(if (progress >= 1f) "COMPLETE" else "${(progress * 100).toInt()}%", progress >= 1f)
                }
                Text("${money(goal.saved)} saved of ${money(goal.target)}",
                    style = MaterialTheme.typography.bodyMedium)
                Box(Modifier.fillMaxWidth().height(8.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary, CircleShape))
                }
                ExtraTextField(amount, { amount = it }, "Add to goal ($)", KeyboardType.Decimal)
                Button(onClick = {
                    val cents = positiveMoney(amount)
                    if (cents == null) goalFeedback = ExtraNotice("Enter a valid positive amount.", true)
                    else {
                        val error = store.contribute(goal.id, cents)
                        goalFeedback = notice(error, "Money added to your goal.")
                        if (error == null) amount = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Add savings") }
                OutlinedButton(
                    enabled = goal.saved > 0,
                    onClick = {
                        goalFeedback = notice(store.withdrawGoal(goal.id), "Savings returned to your wallet.")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Return savings to wallet") }
                ExtraNoticeView(goalFeedback)
            }
        }
    }
    ExtraPanel {
        ExtraHeading("Create a goal")
        ExtraTextField(name, { name = it }, "Goal name", placeholder = "New laptop")
        ExtraTextField(target, { target = it }, "Target amount ($)", KeyboardType.Decimal)
        Button(onClick = {
            val cents = positiveMoney(target)
            if (name.isBlank()) feedback = ExtraNotice("Enter a goal name.", true)
            else if (cents == null) feedback = ExtraNotice("Enter a valid target.", true)
            else {
                val error = store.createGoal(name.trim(), cents)
                feedback = notice(error, "Your savings goal is ready.")
                if (error == null) { name = ""; target = "" }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Create goal") }
        ExtraNoticeView(feedback)
    }
}

private val chartColors = listOf(
    Color(0xFF5274E8), Color(0xFF14A997), Color(0xFFF5B64A),
    Color(0xFF9B7DEB), Color(0xFFED777E), Color(0xFF4A9CBD),
    Color(0xFF7A8EA3), Color(0xFFD1A6EB)
)

@Composable
private fun AnalyticsContent(store: AppStore, user: User) {
    var currentMonth by remember { mutableStateOf(false) }
    val monthKey = LocalDate.now().toString().take(7)
    val records = store.transactions.filter { tx ->
        tx.userId == user.id && (!currentMonth || tx.date.startsWith(monthKey))
    }
    val expenses = records.filter { it.amount < 0 && !it.category.lowercase().contains("saving") &&
        !it.category.lowercase().contains("goal") }
    val byCategory = expenses.groupBy { prettyCategory(it.category) }
        .mapValues { (_, values) -> values.sumOf { -it.amount } }
        .entries.sortedByDescending { it.value }
    val total = byCategory.sumOf { it.value }
    val inflows = records.filter { it.amount > 0 && !it.category.lowercase().contains("saving") &&
        !it.category.lowercase().contains("goal") }.sumOf { it.amount }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !currentMonth, onClick = { currentMonth = false }, label = { Text("All time") })
        FilterChip(selected = currentMonth, onClick = { currentMonth = true }, label = { Text("This month") })
    }
    ExtraBanner("Total outgoing", money(total), "Payments and transfers, excluding internal savings movements.")
    ExtraPanel {
        ExtraHeading("Incoming funds", "Top-ups, transfers and other incoming transactions")
        Text(money(inflows), fontSize = 24.sp, color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold)
    }
    ExtraPanel {
        ExtraHeading("Spending by category", "Calculated from your recorded wallet activity.")
        if (byCategory.isEmpty()) {
            ExtraEmpty("No outgoing payments in this period.")
        } else {
            Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(162.dp)) {
                    val width = 22.dp.toPx()
                    val inset = width / 2f
                    val arcSize = Size(size.width - width, size.height - width)
                    var angle = -90f
                    byCategory.forEachIndexed { index, item ->
                        val sweep = (item.value.toDouble() / total.toDouble() * 360.0).toFloat()
                        drawArc(color = chartColors[index % chartColors.size], startAngle = angle,
                            sweepAngle = sweep, useCenter = false,
                            topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width))
                        angle += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(money(total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Total", style = MaterialTheme.typography.labelSmall)
                }
            }
            byCategory.forEachIndexed { index, item ->
                val percent = (item.value.toDouble() / total * 100).toInt()
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(12.dp).background(chartColors[index % chartColors.size], CircleShape))
                    Column(Modifier.weight(1f)) {
                        Text(item.key, fontWeight = FontWeight.Medium)
                        Text("$percent%", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(money(item.value), fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider()
            }
        }
    }
    ExtraPanel {
        ExtraHeading("Largest outgoing payments")
        val largest = expenses.sortedBy { it.amount }.take(5)
        if (largest.isEmpty()) ExtraEmpty("Payments will appear here.")
        largest.forEach { tx ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tx.title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(tx.date, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(money(-tx.amount), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RewardsContent(store: AppStore, user: User) {
    var points by remember { mutableStateOf("100") }
    var feedback by remember { mutableStateOf<ExtraNotice?>(null) }

    ExtraBanner("Available reward points", "${user.points} pts",
        "Earn eligible rewards on purchases and exchange points for wallet credit.")
    ExtraPanel {
        ExtraHeading("Redeem cashback", "100 points = $1.00 in wallet credit")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(100, 200, 500).forEach { value ->
                FilterChip(selected = points == value.toString(), onClick = { points = value.toString() },
                    label = { Text("$value pts") })
            }
        }
        ExtraTextField(points, { points = it }, "Points to redeem", KeyboardType.Number)
        val count = points.toIntOrNull() ?: 0
        Text("Cashback: " + money(count.coerceAtLeast(0).toLong()), fontWeight = FontWeight.Bold)
        Button(onClick = {
            val requested = points.toIntOrNull()
            feedback = if (requested == null || requested < 100 || requested % 100 != 0)
                ExtraNotice("Enter a multiple of 100 points.", true)
            else notice(store.redeem(requested), "Cashback added to your wallet.")
        }, modifier = Modifier.fillMaxWidth()) { Text("Redeem points") }
        ExtraNoticeView(feedback)
    }
    ExtraPanel {
        ExtraHeading("How it works")
        Text("1. Complete eligible payments in the app.")
        Text("2. Points are added after qualifying purchases.")
        Text("3. Redeem them for virtual wallet credit.")
        Text("No real cash or bank withdrawals are involved.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val recent = store.transactions.filter { it.userId == user.id &&
        (it.category.contains("reward", true) || it.category.contains("cashback", true)) }.asReversed()
    ExtraHeading("Cashback activity")
    if (recent.isEmpty()) ExtraEmpty("Redemption activity will appear here.")
    recent.forEach { tx ->
        ExtraPanel {
            Row {
                Column(Modifier.weight(1f)) {
                    Text(tx.title, fontWeight = FontWeight.SemiBold)
                    Text(tx.date, style = MaterialTheme.typography.bodySmall)
                }
                Text(money(tx.amount), color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SubscriptionsContent(store: AppStore, user: User) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().plusDays(7).toString()) }
    var feedback by remember { mutableStateOf<ExtraNotice?>(null) }
    val subscriptions = store.subscriptions.filter { it.userId == user.id }.sortedBy { it.nextDate }

    ExtraBanner("Monthly commitments", money(subscriptions.sumOf { it.amount }),
        "${subscriptions.size} subscription(s) registered. Manage upcoming renewals.")
    ExtraNoticeView(feedback)
    ExtraHeading("Your subscriptions")
    if (subscriptions.isEmpty()) ExtraEmpty("Add recurring bills to plan your upcoming payments.")
    subscriptions.forEach { sub ->
        key(sub.id) {
            ExtraPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(sub.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Next payment: ${sub.nextDate}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(money(sub.amount), fontWeight = FontWeight.Bold)
                }
                if (sub.nextDate <= LocalDate.now().toString()) {
                    ExtraStatus("DUE")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(modifier = Modifier.weight(1f), onClick = {
                        feedback = notice(store.paySubscription(sub.id), "Subscription paid.")
                    }) { Text("Pay now") }
                    OutlinedButton(modifier = Modifier.weight(1f), onClick = {
                        feedback = notice(store.removeSubscription(sub.id), "Subscription removed.")
                    }) { Text("Remove") }
                }
            }
        }
    }
    ExtraPanel {
        ExtraHeading("Add subscription", "Add the service name, monthly cost, and next due date.")
        ExtraTextField(name, { name = it }, "Service name")
        ExtraTextField(price, { price = it }, "Monthly amount ($)", KeyboardType.Decimal)
        ExtraTextField(date, { date = it }, "Next payment date", placeholder = "YYYY-MM-DD")
        Button(onClick = {
            val amount = positiveMoney(price)
            val parsedDate = runCatching { LocalDate.parse(date.trim()) }.getOrNull()
            if (name.isBlank() || amount == null || parsedDate == null) {
                feedback = ExtraNotice("Enter a service, positive amount, and a valid YYYY-MM-DD date.", true)
            } else {
                val error = store.createSubscription(name.trim(), amount, parsedDate.toString())
                feedback = notice(error, "Subscription added.")
                if (error == null) { name = ""; price = "" }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Add subscription") }
        ExtraNoticeView(feedback)
    }
}

@Composable
private fun GiftContent(store: AppStore, user: User) {
    var selectedGift by remember { mutableStateOf<Gift?>(null) }
    var recipient by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<ExtraNotice?>(null) }
    val contacts = store.users.filter { it.id != user.id && !it.admin && it.active }
    val received = store.gifts.filter { it.recipientId == user.id }.asReversed()
    val sent = store.gifts.filter { it.senderId == user.id }.asReversed()

    Card(
        shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF962C45))
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("GIFT ENVELOPE", style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFFFD89C), letterSpacing = 2.sp)
            Text(positiveMoney(amount)?.let { money(it) } ?: "A little surprise",
                fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Text(message.ifBlank { "Send a personal message and a little joy." },
                color = Color(0xFFFFE7E5))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .3f)))
            Text("Reserved until the recipient claims it.", color = Color(0xFFFFD89C),
                style = MaterialTheme.typography.bodySmall)
        }
    }
    ExtraNoticeView(feedback)
    val pending = received.filter { it.status.equals("PENDING", true) }
    if (pending.isNotEmpty()) ExtraHeading("Waiting to be claimed")
    pending.forEach { gift ->

        ExtraPanel {

            Text(
                "From " + (
                        store.users.find {
                            it.id == gift.senderId
                        }?.name ?: "User"
                        ),
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "You received a gift!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Open your envelope to reveal the surprise.")

            Button(
                onClick = { selectedGift = gift },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open envelope")
            }
        }
    }
    selectedGift?.let { gift ->

        GiftOpenDialog(
            gift = gift,

            senderName = store.users.find {
                it.id == gift.senderId
            }?.name ?: "User",

            onClaim = {
                store.claimGift(gift.id)
            },

            onDismiss = {
                selectedGift = null
            }
        )
    }
    ExtraPanel {
        ExtraHeading("Send an envelope", "The amount is reserved from your wallet until claimed or cancelled.")
        ExtraTextField(recipient, { recipient = it }, "Recipient email", KeyboardType.Email)
        if (contacts.isNotEmpty()) {
            Text("Choose a contact", style = MaterialTheme.typography.labelLarge)
            contacts.take(4).forEach { friend ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { recipient = friend.email },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = recipient.equals(friend.email, true),
                        onClick = { recipient = friend.email })
                    Text(friend.name)
                }
            }
        }
        ExtraTextField(amount, { amount = it }, "Gift amount ($)", KeyboardType.Decimal)
        OutlinedTextField(
            value = message, onValueChange = { message = it }, label = { Text("Personal message (optional)") },
            modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, shape = RoundedCornerShape(12.dp)
        )
        Button(onClick = {
            val cents = positiveMoney(amount)
            if (recipient.isBlank() || cents == null) feedback = ExtraNotice("Enter a recipient and valid amount.", true)
            else {
                val error = store.sendGift(recipient.trim(), cents, message.trim())
                feedback = notice(error, "Gift envelope sent.")
                if (error == null) { recipient = ""; amount = ""; message = "" }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Send digital gift") }
        ExtraNoticeView(feedback)
    }
    ExtraHeading("Sent envelopes")
    if (sent.isEmpty()) ExtraEmpty("Your sent gifts will appear here.")
    sent.forEach { gift ->
        ExtraPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("To " + (store.users.find { it.id == gift.recipientId }?.name ?: "User"),
                        fontWeight = FontWeight.Bold)
                    Text(money(gift.amount))
                }
                ExtraStatus(gift.status, gift.status.equals("CLAIMED", true))
            }
            if (gift.message.isNotBlank()) Text(gift.message, style = MaterialTheme.typography.bodySmall)
            if (gift.status.equals("PENDING", true)) {
                OutlinedButton(onClick = { feedback = notice(store.cancelGift(gift.id), "Gift cancelled and money returned.") },
                    modifier = Modifier.fillMaxWidth()) { Text("Cancel and refund") }
            }
        }
    }
    ExtraHeading("Received history")
    val past = received.filterNot { it.status.equals("PENDING", true) }
    if (past.isEmpty()) ExtraEmpty("Claimed and cancelled gifts will appear here.")
    past.forEach { gift ->
        ExtraPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("From " + (store.users.find { it.id == gift.senderId }?.name ?: "User"),
                        fontWeight = FontWeight.Bold)
                    Text(money(gift.amount))
                }
                ExtraStatus(gift.status, gift.status.equals("CLAIMED", true))
            }
            if (gift.message.isNotBlank()) Text(gift.message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AdminContent(store: AppStore, user: User) {
    if (!user.admin) {
        ExtraPanel { ExtraEmpty("Access denied. Sign in as an administrator.") }
        return
    }

    var tab by remember { mutableStateOf("Users") }
    var query by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<ExtraNotice?>(null) }
    var confirmUser by remember { mutableStateOf<User?>(null) }
    val customers = store.users.filter { !it.admin }
    val grossDebits = store.transactions.filter { it.amount < 0 }.sumOf { -it.amount }

    ExtraBanner("Account administration", "${customers.size} customers",
        "All records and balances are virtual. No live banking data is collected.")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).padding(14.dp)) {
            Text("Ledger entries", style = MaterialTheme.typography.labelSmall)
            Text("${store.transactions.size}", fontWeight = FontWeight.Bold, fontSize = 24.sp)
        }
        Column(Modifier.weight(1f).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).padding(14.dp)) {
            Text("Recorded debits", style = MaterialTheme.typography.labelSmall)
            Text(money(grossDebits), fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Users", "Transactions", "Orders").forEach { section ->
            FilterChip(selected = tab == section, onClick = { tab = section; query = "" },
                label = { Text(section) })
        }
    }
    ExtraNoticeView(feedback)
    ExtraTextField(query, { query = it }, when (tab) {
        "Users" -> "Search name or email"
        "Transactions" -> "Search title or category"
        else -> "Search service or details"
    })

    when (tab) {
        "Users" -> {
            val found = customers.filter { it.name.contains(query, true) || it.email.contains(query, true) }
            if (found.isEmpty()) ExtraEmpty("No matching customers.")
            found.forEach { customer ->
                ExtraPanel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(customer.name, fontWeight = FontWeight.Bold)
                            Text(customer.email, style = MaterialTheme.typography.bodySmall,
                                overflow = TextOverflow.Ellipsis, maxLines = 1)
                        }
                        ExtraStatus(if (customer.active) "ACTIVE" else "SUSPENDED", customer.active)
                    }
                    Text("Wallet: " + money(customer.balance), fontWeight = FontWeight.SemiBold)
                    OutlinedButton(onClick = { confirmUser = customer }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (customer.active) "Suspend account" else "Reactivate account")
                    }
                }
            }
        }
        "Transactions" -> {
            val result = store.transactions.filter { it.title.contains(query, true) ||
                it.category.contains(query, true) }.asReversed()
            if (result.isEmpty()) ExtraEmpty("No matching ledger entries.")
            result.forEach { tx ->
                ExtraPanel {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(tx.title, fontWeight = FontWeight.SemiBold)
                            Text(store.users.find { it.id == tx.userId }?.name ?: "User",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text(money(tx.amount), fontWeight = FontWeight.Bold,
                            color = if (tx.amount < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    }
                    Text(prettyCategory(tx.category) + " · " + tx.date, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        else -> {
            val result = store.orders.filter { it.kind.contains(query, true) ||
                it.detail.contains(query, true) }.asReversed()
            if (result.isEmpty()) ExtraEmpty("No matching service orders.")
            result.forEach { order ->
                ExtraPanel {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(prettyCategory(order.kind), fontWeight = FontWeight.Bold)
                            Text(order.detail, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(money(order.amount), fontWeight = FontWeight.Bold)
                    }
                    Text("Customer: " + (store.users.find { it.id == order.userId }?.name ?: "User"),
                        style = MaterialTheme.typography.bodySmall)
                    Text(order.date, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
    val candidate = confirmUser
    if (candidate != null) {
        AlertDialog(
            onDismissRequest = { confirmUser = null },
            title = { Text(if (candidate.active) "Suspend account?" else "Reactivate account?") },
            text = { Text("Change account status for ${candidate.name}. Existing wallet records will not be edited.") },
            confirmButton = {
                TextButton(onClick = {
                    feedback = notice(store.setUserActive(candidate.id, !candidate.active), "Account status updated.")
                    confirmUser = null
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { confirmUser = null }) { Text("Cancel") } }
        )
    }
}
