package com.nexapay.app

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF142545)
private val Royal = Color(0xFF2854D4)
private val Mint = Color(0xFFCCF7E1)
private val Green = Color(0xFF186A4B)
private val PaleBlue = Color(0xFFE7EDFF)
private val SoftPurple = Color(0xFFEFEBFF)
private val Purple = Color(0xFF6848B7)
private val SoftGold = Color(0xFFFFF0D4)
private val Gold = Color(0xFF946318)

private data class ShellNav(val route: String, val title: String, val icon: ImageVector)
private val shellNav = listOf(
    ShellNav("home", "Home", Icons.Filled.Home),
    ShellNav("services", "Services", Icons.Filled.Apps),
    ShellNav("social", "Messages", Icons.Filled.ChatBubbleOutline),
    ShellNav("wallet", "Wallet", Icons.Filled.AccountBalanceWallet),
    ShellNav("profile", "Profile", Icons.Filled.Person)
)
private val shellRootRoutes = shellNav.map { it.route }.toSet()

@Composable
fun NexaPayShell(store: AppStore) {
    val user = store.current
    if (user == null) {
        AuthScreen(store)
    } else {
        key(user.id) {
            SignedInShell(store, user)
        }
    }
}

@Composable
private fun SignedInShell(store: AppStore, user: User) {
    val initial = if (user.admin) "admin" else "home"
    var page by rememberSaveable { mutableStateOf(initial) }
    val history = remember { mutableStateListOf<String>() }
    val go: (String) -> Unit = { next ->
        if (next != page && (if (user.admin) next == "admin" else next != "admin")) {
            // Module headers pass their default root as a back destination.
            // If a page was opened from a different tab, restore the actual previous page.
            val moduleBack = when (page) {
                "topup", "transfer", "receive", "transactions", "savings", "analytics", "pay", "paymentmethods" -> "wallet"
                "rewards" -> "profile"
                "recharge", "bills", "events", "giftcards", "split", "subscriptions", "envelopes" -> "services"
                else -> null
            }
            if (next == moduleBack && history.isNotEmpty()) {
                page = history.removeAt(history.lastIndex)
            } else {
                if (next in shellRootRoutes || next == "admin") {
                    history.clear()
                } else {
                    val prior = history.indexOf(next)
                    if (prior != -1) {
                        while (history.size > prior) history.removeAt(history.lastIndex)
                    } else history.add(page)
                }
                page = next
            }
        }
    }
    BackHandler(enabled = page != initial) {
        page = if (history.isNotEmpty()) history.removeAt(history.lastIndex) else initial
    }

    var showNotifications by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    val notifications = store.transactions.filter { it.userId == user.id }.asReversed().take(6)
    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            icon = { Icon(Icons.Filled.Notifications, null) },
            title = { Text("Activity notifications") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (notifications.isEmpty()) Text("You have no recent account activity.")
                    notifications.forEach { tx ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tx.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                                Text((if (tx.amount >= 0) "+" else "−") + money(kotlin.math.abs(tx.amount)),
                                    color = if (tx.amount >= 0) Green else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge)
                            }
                            Text(tx.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showNotifications = false }) { Text("Done") } }
        )
    }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Sign out?") },
            text = { Text("Your account and its transactions will be saved on this device.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; store.logout() }) { Text("Sign out") }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (user.admin) {
                ShellHeader(title = "Admin workspace", subtitle = "NexaPay", action = {
                    TextButton(onClick = { confirmLogout = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign out")
                    }
                })
            } else if (page == "home") {
                ShellHeader(
                    title = "Hello, " + user.name.trim().substringBefore(" ").ifBlank { "there" },
                    subtitle = "Your everyday money",
                    action = {
                        IconButton(onClick = { showNotifications = true }) {
                            Icon(Icons.Filled.NotificationsNone, "Notifications", tint = Ink)
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(PaleBlue)
                                .clickable { go("profile") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(user.name.take(1).uppercase().ifBlank { "N" }, color = Royal, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            } else if (page == "profile") {
                ShellHeader(title = "Your profile", subtitle = "Manage your account", action = {})
            }
        },
        bottomBar = {
            if (!user.admin && page in shellRootRoutes) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    shellNav.forEach { nav ->
                        NavigationBarItem(
                            selected = page == nav.route,
                            onClick = { go(nav.route) },
                            icon = {

                                val count = if (nav.route == "social") {
                                    store.pendingFriendRequestCount +
                                            store.unreadMessageCount
                                } else {
                                    0
                                }

                                BadgedBox(
                                    badge = {
                                        if (count > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = MaterialTheme.colorScheme.onError
                                            ) {
                                                Text(
                                                    if (count > 99) "99+"
                                                    else count.toString()
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        nav.icon,
                                        nav.title,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            },
                            label = { Text(nav.title, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Royal,
                                selectedTextColor = Royal,
                                indicatorColor = PaleBlue,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            when (page) {
                "home" -> HomeScreen(store, user, go)
                "profile" -> ProfileScreen(user, go) { confirmLogout = true }
                "wallet", "topup", "transfer", "receive", "pay", "transactions", "paymentmethods" -> WalletScreen(store, page, go)
                "services", "recharge", "bills", "events", "giftcards" -> ServicesScreen(store, page, go)
                "split", "savings", "analytics", "rewards", "subscriptions", "envelopes", "admin" -> ExtrasScreen(store, page, go)
                "social" -> SocialScreen(store)
                else -> HomeScreen(store, user, go)
            }
        }
    }
}

@Composable
private fun ShellHeader(title: String, subtitle: String, action: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        action()
    }
}

@Composable
private fun AuthScreen(store: AppStore) {
    var register by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BrandSymbol()
            Spacer(Modifier.width(10.dp))
            Text("NexaPay", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, letterSpacing = (-0.8).sp)
            Spacer(Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(20.dp), color = Mint) {
                Text("SANDBOX", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Green, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(26.dp))
        AuthHero()
        Spacer(Modifier.height(24.dp))
        Text(
            if (register) "Create your account" else "Welcome back",
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(5.dp))
        Text(
            if (register) "Create a virtual wallet in seconds." else "Manage your money from one place.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AuthTab("Sign in", !register, Modifier.weight(1f)) { register = false; error = null }
            AuthTab("Register", register, Modifier.weight(1f)) { register = true; error = null }
        }
        Spacer(Modifier.height(14.dp))
        if (register) {
            OutlinedTextField(
                value = name, onValueChange = { name = it; error = null },
                label = { Text("Full name") }, leadingIcon = { Icon(Icons.Filled.PersonOutline, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
        }
        OutlinedTextField(
            value = email, onValueChange = { email = it; error = null },
            label = { Text("Email address") }, leadingIcon = { Icon(Icons.Filled.Email, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it; error = null },
            label = { Text("Password") }, leadingIcon = { Icon(Icons.Filled.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        if (passwordVisible) "Hide password" else "Show password")
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp)
        )
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                error = if (register) store.register(name.trim(), email.trim(), password) else store.login(email.trim(), password)
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (register) "Create wallet" else "Sign in")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text("Quick access", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { store.demo(); if (store.current == null) error = "Customer is unavailable. Try another account or reactivate it as admin." },
                modifier = Modifier.weight(1f).height(49.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.AccountBalanceWallet, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Sample user", maxLines = 1, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { store.demo(true); if (store.current == null) error = "Could not open the admin demo. Try again." },
                modifier = Modifier.weight(1f).height(49.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.AdminPanelSettings, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Sample admin", maxLines = 1, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Sandbox · No real funds or banking credentials.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun BrandSymbol() {
    Box(
        Modifier.size(47.dp).clip(RoundedCornerShape(15.dp)).background(Royal),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.AccountBalanceWallet, "NexaPay", tint = Color.White, modifier = Modifier.size(27.dp))
    }
}

@Composable
private fun AuthHero() {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF142E75), Royal)))
            .padding(18.dp)
    ) {
        Column(Modifier.fillMaxWidth(0.68f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Money made\nsimple.", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text("Pay, save and share from one wallet.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDAE4FF))
        }
        Box(
            modifier = Modifier.align(Alignment.CenterEnd).size(81.dp).clip(RoundedCornerShape(28.dp)).background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(47.dp))
        }
    }
}

@Composable
private fun AuthTab(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(11.dp))
            .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
            .clickable(onClick = onClick).padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, color = if (selected) Royal else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private data class HomeAction(val label: String, val route: String, val icon: ImageVector, val tint: Color = Royal, val background: Color = PaleBlue)

@Composable
private fun HomeScreen(store: AppStore, user: User, go: (String) -> Unit) {
    var hideBalance by rememberSaveable { mutableStateOf(false) }
    val recent = store.transactions.filter { it.userId == user.id }.asReversed().take(4)
    val quick = listOf(
        HomeAction("Scan", "pay", Icons.Filled.QrCodeScanner),
        HomeAction("Send", "transfer", Icons.Filled.NearMe),
        HomeAction("Receive", "receive", Icons.Filled.QrCode),
        HomeAction("Split", "split", Icons.Filled.Groups)
    )
    val services = listOf(
        HomeAction("Recharge", "recharge", Icons.Filled.PhoneAndroid),
        HomeAction("Bills", "bills", Icons.AutoMirrored.Filled.ReceiptLong, Green, Mint),
        HomeAction("Events", "events", Icons.Filled.ConfirmationNumber, Purple, SoftPurple),
        HomeAction("Gift cards", "giftcards", Icons.Filled.CardGiftcard, Gold, SoftGold),
        HomeAction("Saving goals", "savings", Icons.Filled.Savings, Green, Mint),
        HomeAction("Analytics", "analytics", Icons.Filled.PieChart),
        HomeAction("Subscriptions", "subscriptions", Icons.Filled.Autorenew, Purple, SoftPurple),
        HomeAction("Gift money", "envelopes", Icons.Filled.Redeem, Gold, SoftGold)
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF132E73), Color(0xFF2854D4))))
                .padding(21.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Available balance", color = Color(0xFFDCE6FF), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(2.dp))
                    IconButton(onClick = { hideBalance = !hideBalance }, modifier = Modifier.size(31.dp)) {
                        Icon(if (hideBalance) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            if (hideBalance) "Show balance" else "Hide balance", tint = Color(0xFFDCE6FF),
                            modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Filled.Contactless, null, tint = Color(0xFFDCE6FF), modifier = Modifier.size(27.dp))
                }
                Text(if (hideBalance) "••••••" else money(user.balance),
                    color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.4).sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { go("topup") },
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Royal),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Filled.AddCircleOutline, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Top up")
                    }
                    Surface(
                        modifier = Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(13.dp))
                            .clickable { go("wallet") },
                        color = Color.White.copy(alpha = 0.13f), shape = RoundedCornerShape(13.dp)
                    ) {
                        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Filled.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Wallet", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Text("Sandbox wallet", color = Color(0xFFDCE6FF), style = MaterialTheme.typography.bodySmall)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            quick.forEach { item -> ActionTile(item, Modifier.weight(1f), go, true) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Explore services", "View all") { go("services") }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface).padding(horizontal = 8.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(19.dp)
            ) {
                services.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { item -> ActionTile(item, Modifier.weight(1f), go, false) }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable { go("rewards") },
            shape = RoundedCornerShape(22.dp), color = Color(0xFFE8F7F0)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(45.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFFC9EDDB)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Stars, null, tint = Green)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Your rewards", color = Ink, style = MaterialTheme.typography.titleMedium)
                    Text("${user.points} points available", color = Green, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Filled.ChevronRight, null, tint = Green)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Recent activity", "View all") { go("transactions") }
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (recent.isEmpty()) {
                        Text("No transactions yet. Top up your wallet to get started.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    recent.forEachIndexed { i, tx ->
                        TransactionPreview(tx)
                        if (i != recent.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.weight(1f))
        Text(action, color = Royal, style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = click).padding(6.dp))
    }
}

@Composable
private fun ActionTile(action: HomeAction, modifier: Modifier, navigate: (String) -> Unit, compact: Boolean) {
    Column(
        modifier.clip(RoundedCornerShape(15.dp)).clickable { navigate(action.route) }
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.size(if (compact) 52.dp else 45.dp)
                .clip(RoundedCornerShape(if (compact) 17.dp else 14.dp))
                .background(action.background),
            contentAlignment = Alignment.Center
        ) {
            Icon(action.icon, null, tint = action.tint, modifier = Modifier.size(if (compact) 27.dp else 23.dp))
        }
        Text(action.label, style = MaterialTheme.typography.labelMedium, color = Ink, maxLines = 2, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TransactionPreview(tx: Tx) {
    val positive = tx.amount >= 0
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(if (positive) Mint else PaleBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(if (positive) Icons.AutoMirrored.Filled.CallReceived else Icons.AutoMirrored.Filled.CallMade, null,
                tint = if (positive) Green else Royal, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(tx.title, color = Ink, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(tx.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        Text((if (positive) "+" else "−") + money(kotlin.math.abs(tx.amount)),
            color = if (positive) Green else Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
private fun ProfileScreen(user: User, go: (String) -> Unit, logout: () -> Unit) {
    var showDetails by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            icon = { Icon(Icons.Filled.PersonOutline, null) },
            title = { Text("Account details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Name: ${user.name}")
                    Text("Email: ${user.email}")
                    Text("Account ID: ${user.id}")
                    Text("Role: Personal user")
                }
            },
            confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Done") } }
        )
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("About NexaPay") },
            text = {
                Text("NexaPay provides digital wallet and lifestyle services in a local sandbox. No real funds are transferred. Do not enter real banking credentials.")
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("Done") } }
        )
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(80.dp).clip(CircleShape).background(PaleBlue), contentAlignment = Alignment.Center) {
                    Text(user.name.take(1).uppercase().ifBlank { "N" }, color = Royal, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Text(user.name, color = Ink, style = MaterialTheme.typography.headlineSmall)
                Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = Mint, shape = RoundedCornerShape(20.dp)) {
                    Text("Personal account", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Green, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Text("Manage", color = Ink, style = MaterialTheme.typography.titleLarge)
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                ProfileRow(Icons.Filled.PersonOutline, "Account details", "Name and account information") { showDetails = true }
                HorizontalDivider()
                ProfileRow(Icons.Filled.Stars, "Rewards & cashback", "${user.points} rewards points") { go("rewards") }
                HorizontalDivider()
                ProfileRow(Icons.Filled.Savings, "Saving goals", "Manage your savings pockets") { go("savings") }
                HorizontalDivider()
                ProfileRow(Icons.Filled.Autorenew, "Subscriptions", "Manage recurring payments") { go("subscriptions") }
                HorizontalDivider()
                ProfileRow(Icons.Filled.Info, "About NexaPay", "Application information") { showAbout = true }
            }
        }
        OutlinedButton(
            onClick = logout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign out")
        }
        Text("NexaPay · Version 1.0", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, title: String, description: String, click: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = click).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(PaleBlue), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Royal, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Ink, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
