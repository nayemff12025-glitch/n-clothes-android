package com.nclothes.admin

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable fun LangRow(a: AdminStore) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Chip("English", !L.bn) { if (L.bn) a.toggleLang() }; Chip("বাংলা", L.bn) { if (!L.bn) a.toggleLang() } }

@Composable fun Title(txt: String, right: @Composable () -> Unit = {}) = Row(Modifier.fillMaxWidth().padding(16.dp, 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
    Text(txt, color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 26.sp); right() }

// 1. Admin Login (demo only: no real authentication until Firebase Auth is added)
@Composable fun AdminLogin(a: AdminStore) {
    var em by remember { mutableStateOf("") }; var pw by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }; var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val okE = android.util.Patterns.EMAIL_ADDRESS.matcher(em.trim()).matches(); val okP = pw.length >= 6
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(32.dp))
        Image(painterResource(R.drawable.logo), null, Modifier.size(120.dp).clip(CircleShape))
        Text("N CLOTHES ADMIN", color = Gold2, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = 2.sp, modifier = Modifier.padding(top = 12.dp))
        Text(t("Shop owner login", "দোকান মালিকের লগইন"), color = Tx2, modifier = Modifier.padding(bottom = 20.dp))
        Field(em, { em = it }, t("Email", "ইমেইল"), if (tried && !okE) t("Enter a valid email", "সঠিক ইমেইল দিন") else null, KeyboardType.Email, icon = Icons.Default.Email)
        OutlinedTextField(pw, { pw = it }, Modifier.fillMaxWidth().padding(vertical = 4.dp), label = { Text(t("Password", "পাসওয়ার্ড")) }, singleLine = true, colors = tfc(),
            visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), isError = tried && !okP,
            leadingIcon = { Icon(Icons.Default.Lock, null) }, supportingText = { if (tried && !okP) Text(t("At least 6 characters", "কমপক্ষে ৬ অক্ষর")) })
        Spacer(Modifier.height(10.dp))
        Button({ tried = true; if (okE && okP && !busy) { busy = true; scope.launch { delay(700); busy = false; a.loggedIn = true } } },
            Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(Gold, OnGold)) {
            if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = OnGold, strokeWidth = 2.dp) else Text(t("Log in", "লগইন"), fontWeight = FontWeight.Bold) }
        Note(t("Demo mode: any valid email and a password of 6+ characters opens the app. Real admin accounts need Firebase Auth.", "ডেমো মোড: যেকোনো সঠিক ইমেইল ও ৬+ অক্ষরের পাসওয়ার্ডে অ্যাপ খুলবে। আসল অ্যাডমিন অ্যাকাউন্টের জন্য Firebase Auth লাগবে।"), Modifier.padding(top = 16.dp))
        Spacer(Modifier.height(12.dp)); LangRow(a); Spacer(Modifier.height(8.dp)); ThemeRow { a.themeSaver(it) }
    }
}

// 2. Dashboard
@Composable fun Dashboard(a: AdminStore, go: (String) -> Unit) {
    val now = System.currentTimeMillis(); val day = 86400000L
    val today = a.orders.filter { now - it.ts < day }
    val low = a.products.filter { it.low }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo), null, Modifier.size(46.dp).clip(CircleShape))
            Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(a.shopName, color = Gold2, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 20.sp); Text(t("Dashboard", "ড্যাশবোর্ড"), color = Tx2, fontSize = 13.sp) }
            LangRow(a)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(t("Orders today", "আজকের অর্ডার"), today.size.toString(), Modifier.weight(1f)) { go("orders") }
            Stat(t("Revenue today", "আজকের আয়"), tk(today.filter { it.status >= 0 }.sumOf { it.total }), Modifier.weight(1f)) { go("reports") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(t("New orders", "নতুন অর্ডার"), a.orders.count { it.status == 0 }.toString(), Modifier.weight(1f)) { go("orders") }
            Stat(t("Customers", "গ্রাহক"), a.custs.size.toString(), Modifier.weight(1f)) { go("custs") }
        }
        H2(t("Quick actions", "দ্রুত কাজ"))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("+ " + t("Product", "পণ্য"), false) { go("pform:0") }; Chip("+ " + t("Coupon", "কুপন"), false) { go("coupons") }
            Chip(t("Flash sale", "ফ্ল্যাশ সেল"), false) { go("promo") }; Chip(t("Reports", "রিপোর্ট"), false) { go("reports") }
        }
        H2(t("Low stock", "স্টক কম"))
        if (low.isEmpty()) Banner(t("All products are well stocked.", "সব পণ্যের স্টক ঠিক আছে।"), true)
        else low.take(4).forEach { p -> NCard(on = { go("pstock:${p.id}") }) { Row(verticalAlignment = Alignment.CenterVertically) { Text(if (L.bn) p.bn else p.en, color = Tx, modifier = Modifier.weight(1f)); Pill("${p.totalStock} " + t("left", "বাকি"), if (p.totalStock == 0) Bad else Warn) } } }
        H2(t("Recent orders", "সাম্প্রতিক অর্ডার"))
        if (a.orders.isEmpty()) Text(t("No orders yet.", "এখনো কোনো অর্ডার নেই।"), color = Tx2)
        a.orders.sortedByDescending { it.ts }.take(3).forEach { o -> OrderRow(o) { go("order:${o.id}") } }
    }
}
@Composable fun Stat(label: String, v: String, m: Modifier, on: () -> Unit) = NCard(m, on = on) { Text(v, color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 26.sp); Text(label, color = Tx2, fontSize = 12.sp) }
@Composable fun OrderRow(o: Order, on: () -> Unit) = NCard(on = on) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(o.id, color = Gold, fontWeight = FontWeight.Bold); Pill(stLabel(o.status), stColor(o.status)) }
    Text("${o.name} • ${payLabel(o.pay)}", color = Tx2, fontSize = 13.sp); Text(tk(o.total), color = Tx, fontWeight = FontWeight.SemiBold)
}

// 8. Category Management
@Composable fun Categories(a: AdminStore, back: () -> Unit) {
    var en by remember { mutableStateOf("") }; var bn by remember { mutableStateOf("") }; var editing by remember { mutableStateOf<String?>(null) }
    var err by remember { mutableStateOf<String?>(null) }; var ok by remember { mutableStateOf(false) }; var del by remember { mutableStateOf<Pair<String, String>?>(null) }
    Page(t("Categories", "ক্যাটাগরি"), back) {
        Spacer(Modifier.height(8.dp))
        Field(en, { en = it }, t("Name (English)", "নাম (ইংরেজি)")); Field(bn, { bn = it }, t("Name (Bangla)", "নাম (বাংলা)"))
        err?.let { Banner(it, false, Modifier.padding(vertical = 4.dp)) }; if (ok) Banner(t("Saved.", "সেভ হয়েছে।"), true, Modifier.padding(vertical = 4.dp))
        Btn(if (editing == null) t("Add category", "ক্যাটাগরি যোগ") else t("Update category", "আপডেট করুন"), Modifier.fillMaxWidth().padding(top = 6.dp)) {
            ok = false
            err = when {
                en.trim().length < 2 || bn.trim().length < 2 -> t("Enter the name in English and Bangla.", "ইংরেজি ও বাংলা নাম লিখুন।")
                a.cats.any { it.first.equals(en.trim(), true) && it.first != editing } -> t("This category already exists.", "এই ক্যাটাগরি আগে থেকেই আছে।")
                else -> { if (editing != null) a.renameCat(editing!!, en.trim(), bn.trim()) else a.cats.add(en.trim() to bn.trim()); en = ""; bn = ""; editing = null; ok = true; null }
            }
        }
        H2(t("All categories", "সব ক্যাটাগরি"))
        if (a.cats.isEmpty()) Text(t("No categories yet.", "এখনো কোনো ক্যাটাগরি নেই।"), color = Tx2)
        a.cats.toList().forEach { c ->
            NCard(Modifier.padding(vertical = 4.dp)) { Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(c.first, color = Tx, fontWeight = FontWeight.SemiBold); Text(c.second, color = Tx2, fontSize = 13.sp) }
                Pill("${a.products.count { it.cat == c.first }} " + t("items", "পণ্য"), Gold)
                IconButton({ en = c.first; bn = c.second; editing = c.first; ok = false; err = null }) { Icon(Icons.Default.Edit, t("Edit", "এডিট"), tint = Gold) }
                IconButton({ del = c }) { Icon(Icons.Default.Delete, t("Delete", "মুছুন"), tint = Tx2) }
            } }
        }
    }
    del?.let { c -> Ask(t("Delete category?", "ক্যাটাগরি মুছবেন?"), c.first, t("Delete", "মুছুন"), t("Cancel", "বাতিল"), {
        if (a.products.any { it.cat == c.first }) err = t("Move or delete its products first.", "আগে এর পণ্যগুলো সরান বা মুছুন।") else { a.cats.remove(c); err = null }; del = null }, { del = null }) }
}

// 9. Order Management
@Composable fun OrderList(a: AdminStore, open: (String) -> Unit) {
    var f by remember { mutableIntStateOf(0) }; var loading by remember { mutableStateOf(true) }; var q by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { delay(500); loading = false }
    val l = a.orders.filter { when (f) { 1 -> it.status == 0; 2 -> it.status in 1..3; 3 -> it.status == 4; 4 -> it.status < 0; else -> true } }
        .filter { q.isBlank() || it.id.contains(q.trim(), true) || it.name.contains(q.trim(), true) || it.phone.contains(q.trim()) }.sortedByDescending { it.ts }
    Column(Modifier.fillMaxSize()) {
        Title(t("Orders", "অর্ডার"))
        Field(q, { q = it }, t("Search order, name or phone", "অর্ডার নম্বর, নাম বা ফোন খুঁজুন"), icon = Icons.Default.Search, m = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(t("All", "সব"), t("New", "নতুন"), t("Processing", "চলমান"), t("Delivered", "পৌঁছেছে"), t("Cancelled", "বাতিল")).forEachIndexed { i, x -> Chip(x, f == i) { f = i } } }
        when {
            loading -> Loading()
            l.isEmpty() -> Empty("📦", "No orders here.", "এখানে কোনো অর্ডার নেই।")
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { l.forEach { o -> OrderRow(o) { open(o.id) } } }
        }
    }
}

@Composable fun AdminOrder(a: AdminStore, id: String, back: () -> Unit) {
    val o = a.orders.firstOrNull { it.id == id }
    var cancel by remember { mutableStateOf(false) }; var msg by remember { mutableStateOf<String?>(null) }
    if (o == null) { Column { Head(t("Order", "অর্ডার"), back); ErrorBox(t("Order not found.", "অর্ডার পাওয়া যায়নি।"), back) }; return }
    val bar: (@Composable ColumnScope.() -> Unit)? = if (o.status in 0..3) ({
        Btn(t("Mark as ", "পরিবর্তন করুন: ") + t(STEPS[o.status + 1].first, STEPS[o.status + 1].second), Modifier.fillMaxWidth()) { a.setStatus(o.id, o.status + 1); msg = t("Status updated.", "স্ট্যাটাস আপডেট হয়েছে।") }
        if (o.status in 0..2) TextButton({ cancel = true }, Modifier.fillMaxWidth()) { Text(t("Cancel order", "অর্ডার বাতিল করুন"), color = Bad) }
    }) else null
    Page(o.id, back, bottom = bar) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(fmtDate(o.ts), color = Tx2); Pill(stLabel(o.status), stColor(o.status)) }
        msg?.let { Banner(it, true, Modifier.padding(top = 8.dp)) }
        H2(t("Customer", "গ্রাহক")); NCard { Text(o.name, color = Tx, fontWeight = FontWeight.SemiBold); Text(o.phone, color = Tx2); Text(o.addr, color = Tx2, fontSize = 13.sp) }
        H2(t("Items", "পণ্য")); NCard { o.items.forEach { x -> KV("${pn(pr(x.pid))} (${x.size}/${x.color}) ×${x.qty}", tk(x.price * x.qty)) } }
        H2(t("Payment", "পেমেন্ট"))
        NCard {
            KV(t("Method", "পদ্ধতি"), payLabel(o.pay)); if (o.trx.isNotEmpty()) KV("TrxID", o.trx)
            KV(t("Delivery", "ডেলিভারি"), tk(o.fee)); if (o.disc > 0) KV(t("Discount", "ছাড়"), "−" + tk(o.disc), c = Ok); KV(t("Total", "মোট"), tk(o.total), bold = true)
            Pill(if (o.paid) t("Paid", "পরিশোধিত") else t("Not paid yet", "এখনো পরিশোধ হয়নি"), if (o.paid) Ok else Warn)
        }
        if (!o.paid && o.pay != "COD" && o.status >= 0) { Spacer(Modifier.height(8.dp)); Note(t("Check the TrxID in your ${payLabel(o.pay)} account before marking it paid.", "পেইড করার আগে আপনার ${payLabel(o.pay)} অ্যাকাউন্টে TrxID মিলিয়ে নিন।"))
            OutlinedButton({ a.verify(o.id); msg = t("Payment marked as verified.", "পেমেন্ট যাচাই হয়েছে।") }, Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(t("Mark payment verified", "পেমেন্ট যাচাই হয়েছে"), color = Gold) } }
        Spacer(Modifier.height(16.dp))
    }
    if (cancel) Ask(t("Cancel this order?", "অর্ডার বাতিল করবেন?"), t("The customer will see it as cancelled.", "গ্রাহক এটি বাতিল দেখবে।"), t("Cancel order", "বাতিল করুন"), t("Keep", "রাখুন"), { a.setStatus(o.id, -1); cancel = false }, { cancel = false })
}

// 10. Customer Management
@Composable fun Customers(a: AdminStore) {
    var q by remember { mutableStateOf("") }; var open by remember { mutableIntStateOf(-1) }
    val l = a.custs.filter { q.isBlank() || it.name.contains(q, true) || it.phone.contains(q) }
    Column(Modifier.fillMaxSize()) {
        Title(t("Customers", "গ্রাহক"))
        Field(q, { q = it }, t("Search name or phone", "নাম বা ফোন খুঁজুন"), icon = Icons.Default.Search, m = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        if (l.isEmpty()) Empty("👤", "No customers found.", "কোনো গ্রাহক পাওয়া যায়নি।")
        else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            l.forEach { c ->
                val os = a.custOrders(c)
                NCard(on = { open = if (open == c.id) -1 else c.id }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountCircle, null, tint = Gold, modifier = Modifier.size(40.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(c.name, color = Tx, fontWeight = FontWeight.SemiBold); Text(c.phone, color = Tx2, fontSize = 13.sp) }
                        if (c.blocked) Pill(t("Blocked", "ব্লক"), Bad) else Pill("${os.size} " + t("orders", "অর্ডার"), Gold)
                    }
                    if (open == c.id) {
                        KV(t("Email", "ইমেইল"), c.email); KV(t("Total spent", "মোট খরচ"), tk(os.filter { it.status >= 0 }.sumOf { it.total }))
                        OutlinedButton({ val i = a.custs.indexOfFirst { it.id == c.id }; a.custs[i] = c.copy(blocked = !c.blocked) }, Modifier.fillMaxWidth().padding(top = 6.dp), shape = RoundedCornerShape(12.dp)) {
                            Text(if (c.blocked) t("Unblock customer", "আনব্লক করুন") else t("Block customer", "ব্লক করুন"), color = if (c.blocked) Gold else Bad) }
                    }
                }
            }
        }
    }
}
