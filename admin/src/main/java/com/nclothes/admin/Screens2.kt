package com.nclothes.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*

// 11. Coupon Management
@Composable fun CouponAdmin(a: AdminStore, back: () -> Unit) {
    var editing by remember { mutableStateOf<String?>(null) }   // null = list, "" = new, else code
    var del by remember { mutableStateOf<Coupon?>(null) }
    BackHandler(editing != null) { editing = null }   // back closes the form, not the whole screen
    if (editing != null) { CouponForm(a, editing!!) { editing = null }; return }
    Page(t("Coupons", "কুপন"), back, bottom = { Btn(t("New coupon", "নতুন কুপন"), Modifier.fillMaxWidth()) { editing = "" } }) {
        Spacer(Modifier.height(8.dp))
        if (a.coupons.isEmpty()) Box(Modifier.height(380.dp)) { Empty("🎟️", "No coupons yet.", "এখনো কোনো কুপন নেই।") }
        a.coupons.toList().forEach { c ->
            NCard(Modifier.padding(vertical = 5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(c.code, color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(t(c.en, c.bn), color = Tx2, fontSize = 13.sp) }
                    Sw(c.active) { v -> val i = a.coupons.indexOfFirst { it.code == c.code }; a.coupons[i] = c.copy(active = v) }
                    IconButton({ editing = c.code }) { Icon(Icons.Default.Edit, t("Edit", "এডিট"), tint = Gold) }
                    IconButton({ del = c }) { Icon(Icons.Default.Delete, t("Delete", "মুছুন"), tint = Tx2) }
                }
            }
        }
    }
    del?.let { c -> Ask(t("Delete coupon?", "কুপন মুছবেন?"), c.code, t("Delete", "মুছুন"), t("Cancel", "বাতিল"), { a.coupons.remove(c); del = null }, { del = null }) }
}

@Composable fun CouponForm(a: AdminStore, code0: String, done: () -> Unit) {
    val old = a.coupons.firstOrNull { it.code == code0 }
    var code by remember { mutableStateOf(old?.code ?: "") }; var type by remember { mutableStateOf(old?.type ?: "pct") }
    var v by remember { mutableStateOf(old?.value?.toString() ?: "") }; var min by remember { mutableStateOf(old?.min?.toString() ?: "0") }
    var on by remember { mutableStateOf(old?.active ?: true) }; var tried by remember { mutableStateOf(false) }
    val vi = v.toIntOrNull() ?: 0; val mi = min.toIntOrNull() ?: -1
    val eC = if (tried && (!Regex("^[A-Z0-9]{4,15}$").matches(code) || (code != code0 && a.coupons.any { it.code == code }))) t("4–15 capital letters/digits, must be unique", "৪–১৫টি ইংরেজি বড় অক্ষর/সংখ্যা, অনন্য হতে হবে") else null
    val eV = if (tried && type != "ship" && (vi <= 0 || (type == "pct" && vi > 100))) t("Enter a valid value", "সঠিক মান দিন") else null
    val eM = if (tried && mi < 0) t("Enter the minimum order", "সর্বনিম্ন অর্ডার দিন") else null
    Page(if (old == null) t("New Coupon", "নতুন কুপন") else t("Edit Coupon", "কুপন এডিট"), done, bottom = {
        Btn(t("Save coupon", "কুপন সেভ করুন"), Modifier.fillMaxWidth()) {
            tried = true
            if (eC == null && eV == null && eM == null && Regex("^[A-Z0-9]{4,15}$").matches(code) && mi >= 0) {
                val en = when (type) { "pct" -> "$vi% off on orders above ৳$mi"; "flat" -> "৳$vi off on orders above ৳$mi"; else -> "Free delivery above ৳$mi" }
                val bn = when (type) { "pct" -> "$mi টাকার উপরে অর্ডারে $vi% ছাড়"; "flat" -> "$mi টাকার উপরে অর্ডারে $vi টাকা ছাড়"; else -> "$mi টাকার উপরে ডেলিভারি ফ্রি" }
                val c = Coupon(code, type, if (type == "ship") 0 else vi, mi, en, bn, on); val i = a.coupons.indexOfFirst { it.code == code0 }
                if (i >= 0) a.coupons[i] = c else a.coupons.add(0, c); done()
            }
        }
    }) {
        Spacer(Modifier.height(8.dp))
        Field(code, { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() } }, t("Coupon code", "কুপন কোড"), eC, icon = Icons.Default.Star)
        Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(t("Percent", "শতাংশ"), type == "pct") { type = "pct" }; Chip(t("Flat ৳", "ফ্ল্যাট ৳"), type == "flat") { type = "flat" }; Chip(t("Free delivery", "ফ্রি ডেলিভারি"), type == "ship") { type = "ship" } }
        if (type != "ship") Field(v, { v = it.filter(Char::isDigit) }, if (type == "pct") t("Percent off", "ছাড়ের শতাংশ") else t("Taka off", "ছাড়ের টাকা"), eV, KeyboardType.Number)
        Field(min, { min = it.filter(Char::isDigit) }, t("Minimum order (৳)", "সর্বনিম্ন অর্ডার (৳)"), eM, KeyboardType.Number)
        Row(verticalAlignment = Alignment.CenterVertically) { Text(t("Active", "সক্রিয়"), color = Tx, modifier = Modifier.weight(1f)); Sw(on) { on = it } }
    }
}

// 12. Banner and Flash Sale Management
@Composable fun PromoScreen(a: AdminStore, back: () -> Unit) {
    var en by remember { mutableStateOf("") }; var bn by remember { mutableStateOf("") }; var sub by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }; var saved by remember { mutableStateOf(false) }; var editId by remember { mutableStateOf<Int?>(null) }
    var pct by remember { mutableStateOf(a.flashPct.toString()) }; var hrs by remember { mutableStateOf(a.flashHours.toString()) }; var fErr by remember { mutableStateOf(false) }
    Page(t("Banners and Flash Sale", "ব্যানার ও ফ্ল্যাশ সেল"), back) {
        H2(t("Flash sale", "ফ্ল্যাশ সেল"))
        NCard {
            Row(verticalAlignment = Alignment.CenterVertically) { Text(t("Flash sale is on", "ফ্ল্যাশ সেল চালু"), color = Tx, modifier = Modifier.weight(1f)); Sw(a.flashOn) { a.flashOn = it } }
            Field(pct, { pct = it.filter(Char::isDigit); saved = false }, t("Discount (%)", "ছাড় (%)"), if (fErr && (pct.toIntOrNull() ?: 0) !in 1..90) t("Enter 1–90", "১–৯০ দিন") else null, KeyboardType.Number)
            Field(hrs, { hrs = it.filter(Char::isDigit); saved = false }, t("Duration (hours)", "সময়কাল (ঘণ্টা)"), if (fErr && (hrs.toIntOrNull() ?: 0) !in 1..72) t("Enter 1–72", "১–৭২ দিন") else null, KeyboardType.Number)
            Text(t("Products in the sale", "সেলের পণ্য"), color = Tx2, modifier = Modifier.padding(top = 6.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                a.products.forEach { p -> Chip(if (L.bn) p.bn else p.en, p.id in a.flashIds) { if (p.id in a.flashIds) a.flashIds.remove(p.id) else a.flashIds.add(p.id); saved = false } } }
            if (fErr) Banner(t("Fix the highlighted fields.", "চিহ্নিত ঘরগুলো ঠিক করুন।"), false, Modifier.padding(bottom = 6.dp))
            if (saved) Banner(t("Flash sale saved.", "ফ্ল্যাশ সেল সেভ হয়েছে।"), true, Modifier.padding(bottom = 6.dp))
            Btn(t("Save flash sale", "ফ্ল্যাশ সেল সেভ"), Modifier.fillMaxWidth()) {
                val p = pct.toIntOrNull() ?: 0; val h = hrs.toIntOrNull() ?: 0
                fErr = p !in 1..90 || h !in 1..72; if (!fErr) { a.flashPct = p; a.flashHours = h; saved = true } }
        }
        H2(t("Home banners", "হোম ব্যানার"))
        if (a.promos.isEmpty()) Text(t("No banners yet.", "এখনো কোনো ব্যানার নেই।"), color = Tx2)
        a.promos.toList().forEach { b ->
            NCard(Modifier.padding(vertical = 4.dp), on = { editId = b.id; en = b.en; bn = b.bn; sub = b.sub; tried = false }) { Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(t(b.en, b.bn), color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(b.sub, color = Tx2, fontSize = 13.sp)
                    Text(t("Tap to edit", "এডিট করতে ট্যাপ করুন"), color = Tx2.copy(.7f), fontSize = 11.sp) }
                Sw(b.active) { v -> val i = a.promos.indexOfFirst { it.id == b.id }; a.promos[i] = b.copy(active = v) }
                IconButton({ a.promos.remove(b); if (editId == b.id) { editId = null; en = ""; bn = ""; sub = "" } }) { Icon(Icons.Default.Delete, t("Delete", "মুছুন"), tint = Tx2) }
            } }
        }
        H2(if (editId == null) t("Add banner", "নতুন ব্যানার") else t("Edit banner", "ব্যানার এডিট"))
        Field(en, { en = it }, t("Title (English)", "শিরোনাম (ইংরেজি)"), if (tried && en.isBlank()) t("Required", "আবশ্যক") else null)
        Field(bn, { bn = it }, t("Title (Bangla)", "শিরোনাম (বাংলা)"), if (tried && bn.isBlank()) t("Required", "আবশ্যক") else null)
        Field(sub, { sub = it }, t("Subtitle", "সাবটাইটেল"))
        Btn(if (editId == null) t("Add banner", "ব্যানার যোগ") else t("Update banner", "ব্যানার আপডেট"), Modifier.fillMaxWidth().padding(top = 6.dp)) {
            tried = true
            if (en.isNotBlank() && bn.isNotBlank()) {
                val i = a.promos.indexOfFirst { it.id == editId }
                if (i >= 0) a.promos[i] = a.promos[i].copy(en = en.trim(), bn = bn.trim(), sub = sub.trim())
                else a.promos.add(Promo((a.promos.maxOfOrNull { it.id } ?: 0) + 1, en.trim(), bn.trim(), sub.trim()))
                en = ""; bn = ""; sub = ""; tried = false; editId = null
            } }
        if (editId != null) TextButton({ editId = null; en = ""; bn = ""; sub = ""; tried = false }, Modifier.fillMaxWidth()) { Text(t("Cancel edit", "এডিট বাতিল"), color = Tx2) }
        Note(t("Changes stay in this app until the backend connects the customer app.", "ব্যাকএন্ড দিয়ে কাস্টমার অ্যাপ যুক্ত না হওয়া পর্যন্ত পরিবর্তনগুলো শুধু এই অ্যাপে থাকে।"), Modifier.padding(vertical = 12.dp))
    }
}

// 13. Sales Reports (computed from the sample orders)
@Composable fun Reports(a: AdminStore, back: () -> Unit) {
    var range by remember { mutableIntStateOf(1) }
    val now = System.currentTimeMillis(); val day = 86400000L
    val days = listOf(7, 30, 0)[range]
    val l = a.orders.filter { days == 0 || now - it.ts < days * day }
    val real = l.filter { it.status >= 0 }
    val rev = real.sumOf { it.total }
    val daily = (6 downTo 0).map { d -> a.orders.filter { it.status >= 0 && now - it.ts >= d * day && now - it.ts < (d + 1) * day }.sumOf { it.total } }
    val mx = (daily.maxOrNull() ?: 0).coerceAtLeast(1)
    val top = real.flatMap { it.items }.groupBy { it.pid }.mapValues { e -> e.value.sumOf { it.qty } }.entries.sortedByDescending { it.value }.take(5)
    Page(t("Sales Reports", "বিক্রয় রিপোর্ট"), back) {
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(t("7 days", "৭ দিন"), t("30 days", "৩০ দিন"), t("All time", "সব সময়")).forEachIndexed { i, x -> Chip(x, range == i) { range = i } } }
        if (l.isEmpty()) { Box(Modifier.height(360.dp)) { Empty("📊", "No orders in this period.", "এই সময়ে কোনো অর্ডার নেই।") }; return@Page }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(t("Revenue", "আয়"), tk(rev), Modifier.weight(1f)) {}; Stat(t("Orders", "অর্ডার"), l.size.toString(), Modifier.weight(1f)) {} }
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(t("Average order", "গড় অর্ডার"), tk(if (real.isEmpty()) 0 else rev / real.size), Modifier.weight(1f)) {}; Stat(t("Cancelled", "বাতিল"), l.count { it.status < 0 }.toString(), Modifier.weight(1f)) {} }
        H2(t("Last 7 days", "গত ৭ দিন"))
        NCard { Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            daily.forEach { v -> Box(Modifier.weight(1f).height((8 + 112 * v / mx).dp).clip(RoundedCornerShape(6.dp)).background(if (v == mx) Gold else Gold.copy(.45f))) } } }
        H2(t("Top products", "সেরা পণ্য"))
        NCard { if (top.isEmpty()) Text("—", color = Tx2); top.forEach { KV(pn(pr(it.key)), "${it.value} " + t("sold", "বিক্রি")) } }
        H2(t("Payment methods", "পেমেন্ট পদ্ধতি"))
        NCard { listOf("COD", "BKASH", "NAGAD").forEach { m -> KV(payLabel(m), "${real.count { it.pay == m }} • " + tk(real.filter { it.pay == m }.sumOf { it.total })) } }
        Note(t("Reports use sample orders until the backend is connected.", "ব্যাকএন্ড যুক্ত না হওয়া পর্যন্ত রিপোর্ট নমুনা অর্ডার থেকে হিসাব করা।"), Modifier.padding(vertical = 12.dp))
    }
}

// 14. Notification Management. Messages are only saved here; sending needs Firebase Cloud Messaging.
@Composable fun NotifAdmin(a: AdminStore, back: () -> Unit) {
    var en by remember { mutableStateOf("") }; var bn by remember { mutableStateOf("") }; var body by remember { mutableStateOf("") }
    var aud by remember { mutableStateOf("all") }; var tried by remember { mutableStateOf(false) }; var ok by remember { mutableStateOf(false) }
    Page(t("Notifications", "নোটিফিকেশন"), back) {
        Spacer(Modifier.height(8.dp))
        Note(t("Sending real push messages is not built yet. Messages are saved below as 'Not sent'.", "আসল পুশ মেসেজ পাঠানো এখনো তৈরি হয়নি। মেসেজগুলো নিচে 'পাঠানো হয়নি' হিসেবে সেভ হয়।"))
        Field(en, { en = it; ok = false }, t("Title (English)", "শিরোনাম (ইংরেজি)"), if (tried && en.isBlank()) t("Required", "আবশ্যক") else null)
        Field(bn, { bn = it; ok = false }, t("Title (Bangla)", "শিরোনাম (বাংলা)"), if (tried && bn.isBlank()) t("Required", "আবশ্যক") else null)
        Field(body, { body = it; ok = false }, t("Message", "মেসেজ"), if (tried && body.isBlank()) t("Required", "আবশ্যক") else null, lines = 3)
        Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(t("All customers", "সব গ্রাহক"), aud == "all") { aud = "all" }; Chip(t("Past buyers", "আগের ক্রেতা"), aud == "buyers") { aud = "buyers" } }
        if (ok) Banner(t("Saved as 'Not sent'.", "'পাঠানো হয়নি' হিসেবে সেভ হয়েছে।"), true, Modifier.padding(bottom = 6.dp))
        Btn(t("Save notification", "নোটিফিকেশন সেভ"), Modifier.fillMaxWidth()) {
            tried = true; if (en.isNotBlank() && bn.isNotBlank() && body.isNotBlank()) { a.outbox.add(0, Outbox(en.trim(), bn.trim(), body.trim(), aud, System.currentTimeMillis())); en = ""; bn = ""; body = ""; tried = false; ok = true } }
        H2(t("History", "ইতিহাস"))
        if (a.outbox.isEmpty()) Text(t("Nothing saved yet.", "এখনো কিছু সেভ হয়নি।"), color = Tx2)
        a.outbox.toList().forEach { n -> NCard(Modifier.padding(vertical = 4.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(t(n.en, n.bn), color = Tx, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); Pill(t("Not sent", "পাঠানো হয়নি"), Warn) }
            Text(n.body, color = Tx2, fontSize = 13.sp); Text(fmtDate(n.ts), color = Tx2.copy(.7f), fontSize = 11.sp) } }
    }
}

// 15. Settings
@Composable fun AdminSettings(a: AdminStore, back: () -> Unit, logout: () -> Unit) {
    var name by remember { mutableStateOf(a.shopName) }; var ph by remember { mutableStateOf(a.shopPhone) }; var wa by remember { mutableStateOf(a.shopWa) }
    var bk by remember { mutableStateOf(a.bkash) }; var ng by remember { mutableStateOf(a.nagad) }; var fi by remember { mutableStateOf(a.feeIn) }; var fo by remember { mutableStateOf(a.feeOut) }
    var tried by remember { mutableStateOf(false) }; var saved by remember { mutableStateOf(false) }; var ask by remember { mutableStateOf(false) }
    val ok = name.isNotBlank() && fi.toIntOrNull() != null && fo.toIntOrNull() != null
    Page(t("Settings", "সেটিংস"), back, bottom = {
        if (saved) Banner(t("Settings saved.", "সেটিংস সেভ হয়েছে।"), true, Modifier.padding(bottom = 8.dp))
        if (tried && !ok) Banner(t("Fix the highlighted fields.", "চিহ্নিত ঘরগুলো ঠিক করুন।"), false, Modifier.padding(bottom = 8.dp))
        Btn(t("Save settings", "সেটিংস সেভ"), Modifier.fillMaxWidth()) {
            tried = true; if (ok) { a.shopName = name.trim(); a.shopPhone = ph.trim(); a.shopWa = wa.trim(); a.bkash = bk.trim(); a.nagad = ng.trim(); a.feeIn = fi; a.feeOut = fo; saved = true } }
    }) {
        H2(t("Language", "ভাষা")); LangRow(a)
        H2(t("Appearance", "থিম")); ThemeRow { a.themeSaver(it) }
        H2(t("Shop", "দোকান"))
        Field(name, { name = it; saved = false }, t("Shop name", "দোকানের নাম"), if (tried && name.isBlank()) t("Required", "আবশ্যক") else null)
        Field(ph, { ph = it; saved = false }, t("Support phone", "সাপোর্ট ফোন"), kb = KeyboardType.Phone)
        Field(wa, { wa = it; saved = false }, t("WhatsApp number (8801...)", "WhatsApp নম্বর (8801...)"), kb = KeyboardType.Phone)
        H2(t("Payments", "পেমেন্ট"))
        Field(bk, { bk = it; saved = false }, t("bKash number", "bKash নম্বর"), kb = KeyboardType.Phone); Field(ng, { ng = it; saved = false }, t("Nagad number", "Nagad নম্বর"), kb = KeyboardType.Phone)
        Row(verticalAlignment = Alignment.CenterVertically) { Text(t("Cash on Delivery", "ক্যাশ অন ডেলিভারি"), color = Tx, modifier = Modifier.weight(1f)); Sw(a.codOn) { a.codOn = it } }
        H2(t("Delivery charge (৳)", "ডেলিভারি চার্জ (৳)"))
        Field(fi, { fi = it.filter(Char::isDigit); saved = false }, t("Inside Dhaka", "ঢাকার ভেতরে"), if (tried && fi.toIntOrNull() == null) t("Enter a number", "সংখ্যা দিন") else null, KeyboardType.Number)
        Field(fo, { fo = it.filter(Char::isDigit); saved = false }, t("Outside Dhaka", "ঢাকার বাইরে"), if (tried && fo.toIntOrNull() == null) t("Enter a number", "সংখ্যা দিন") else null, KeyboardType.Number)
        Note(t("These values are kept in this app only. The customer app still uses the values set in its own code.", "এই মানগুলো শুধু এই অ্যাপে থাকে। কাস্টমার অ্যাপ এখনো নিজের কোডের মান ব্যবহার করে।"), Modifier.padding(top = 8.dp))
        TextButton({ ask = true }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(t("Log out", "লগ আউট"), color = Bad) }
        Spacer(Modifier.height(12.dp))
    }
    if (ask) Ask(t("Log out?", "লগ আউট করবেন?"), "", t("Log out", "লগ আউট"), t("Cancel", "বাতিল"), { ask = false; logout() }, { ask = false })
}

@Composable fun More(go: (String) -> Unit) = Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(t("More", "আরও"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 26.sp, modifier = Modifier.padding(bottom = 6.dp))
    Menu(Icons.Default.List, t("Categories", "ক্যাটাগরি")) { go("cats") }
    Menu(Icons.Default.Star, t("Coupons", "কুপন")) { go("coupons") }
    Menu(Icons.Default.Favorite, t("Banners and Flash Sale", "ব্যানার ও ফ্ল্যাশ সেল")) { go("promo") }
    Menu(Icons.Default.DateRange, t("Sales Reports", "বিক্রয় রিপোর্ট")) { go("reports") }
    Menu(Icons.Default.Notifications, t("Notifications", "নোটিফিকেশন")) { go("notifs") }
    Menu(Icons.Default.Settings, t("Settings", "সেটিংস")) { go("settings") }
}
