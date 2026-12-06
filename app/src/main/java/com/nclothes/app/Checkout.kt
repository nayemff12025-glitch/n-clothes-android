package com.nclothes.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 1. Delivery Address (pick one). manage = true when opened from the profile (no Continue button).
@Composable fun AddressScreen(s: Store, manage: Boolean, back: () -> Unit, edit: (String) -> Unit, next: () -> Unit) {
    var del by remember { mutableStateOf<Addr?>(null) }
    var err by remember { mutableStateOf(false) }
    Page(t("Delivery Address", "ডেলিভারি ঠিকানা"), back, bottom = {
        if (err) Banner(t("Please add or select an address.", "একটি ঠিকানা যোগ বা নির্বাচন করুন।"), false, Modifier.padding(bottom = 8.dp))
        if (s.addrs.isNotEmpty()) OutlinedButton({ edit("new") }, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Default.Add, null, tint = Gold); Text(t("Add new address", "নতুন ঠিকানা যোগ করুন"), color = Gold, modifier = Modifier.padding(start = 6.dp)) }
        if (!manage) { Spacer(Modifier.height(8.dp)); Btn(t("Continue to checkout", "চেকআউটে যান"), Modifier.fillMaxWidth()) { if (s.addr == null) err = true else next() } }
    }) {
        if (s.addrs.isEmpty()) Box(Modifier.height(420.dp)) { Empty("📍", "No saved address yet. Add where we should deliver.", "এখনো কোনো ঠিকানা নেই। কোথায় ডেলিভারি দেব যোগ করুন।", t("Add address", "ঠিকানা যোগ করুন")) { edit("new") } }
        else s.addrs.forEach { a ->
            val sel = a.id == s.selAddr
            NCard(Modifier.padding(vertical = 5.dp), on = { s.selAddr = a.id; err = false }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Radio(sel)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { Text(a.label, color = Gold, fontWeight = FontWeight.Bold); Spacer(Modifier.width(8.dp))
                            Pill(if (a.dhaka) t("Inside Dhaka", "ঢাকার ভেতরে") else t("Outside Dhaka", "ঢাকার বাইরে"), Tx2) }
                        Text("${a.name} • ${a.phone}", color = Tx, modifier = Modifier.padding(top = 4.dp))
                        Text(a.full, color = Tx2, fontSize = 13.sp)
                    }
                    IconButton({ edit(a.id) }) { Icon(Icons.Default.Edit, t("Edit", "এডিট"), tint = Gold) }
                    IconButton({ del = a }) { Icon(Icons.Default.Delete, t("Delete", "মুছুন"), tint = Tx2) }
                }
            }
        }
    }
    del?.let { a -> Ask(t("Delete address?", "ঠিকানা মুছবেন?"), a.full, t("Delete", "মুছুন"), t("Cancel", "বাতিল"), { s.deleteAddr(a.id); del = null }, { del = null }) }
}

@Composable fun AddressForm(s: Store, id: String, back: () -> Unit) {
    val old = s.addrs.firstOrNull { it.id == id }
    var label by remember { mutableStateOf(old?.label ?: "Home") }
    var n by remember { mutableStateOf(old?.name ?: s.name) }
    var ph by remember { mutableStateOf(old?.phone ?: s.phone) }
    var dist by remember { mutableStateOf(old?.district ?: "Dhaka") }
    var area by remember { mutableStateOf(old?.area ?: "") }
    var line by remember { mutableStateOf(old?.line ?: "") }
    var tried by remember { mutableStateOf(false) }
    val eN = if (tried && n.trim().length < 2) t("Enter the receiver's name", "প্রাপকের নাম লিখুন") else null
    val eP = if (tried && !validPhone(ph)) t("Enter a valid mobile number (01XXXXXXXXX)", "সঠিক মোবাইল নম্বর দিন (01XXXXXXXXX)") else null
    val eD = if (tried && dist.isBlank()) t("Enter district", "জেলা লিখুন") else null
    val eA = if (tried && area.isBlank()) t("Enter area / thana", "এলাকা / থানা লিখুন") else null
    val eL = if (tried && line.trim().length < 6) t("Enter house, road and details", "বাড়ি, রোড ও বিস্তারিত লিখুন") else null
    Page(if (old == null) t("New Address", "নতুন ঠিকানা") else t("Edit Address", "ঠিকানা এডিট"), back, bottom = {
        Btn(t("Save address", "ঠিকানা সেভ করুন"), Modifier.fillMaxWidth()) {
            tried = true
            if (eN == null && eP == null && eD == null && eA == null && eL == null && n.trim().length >= 2 && validPhone(ph) && dist.isNotBlank() && area.isNotBlank() && line.trim().length >= 6) {
                s.saveAddr(Addr(old?.id ?: System.nanoTime().toString(), label, n.trim(), ph.trim(), dist.trim(), area.trim(), line.trim())); back()
            }
        }
    }) {
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Home" to t("Home", "বাড়ি"), "Office" to t("Office", "অফিস"), "Other" to t("Other", "অন্যান্য")).forEach { (k, v) -> Chip(v, label == k) { label = k } }
        }
        Field(n, { n = it }, t("Receiver name", "প্রাপকের নাম"), eN, icon = Icons.Default.Person)
        Field(ph, { ph = it }, t("Mobile number", "মোবাইল নম্বর"), eP, KeyboardType.Phone, icon = Icons.Default.Phone)
        Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(t("Dhaka", "ঢাকা"), dist == "Dhaka") { dist = "Dhaka" }
            Chip(t("Other district", "অন্য জেলা"), dist != "Dhaka") { if (dist == "Dhaka") dist = "" }
        }
        if (dist != "Dhaka") Field(dist, { dist = it }, t("District", "জেলা"), eD, icon = Icons.Default.LocationOn)
        Field(area, { area = it }, t("Area / Thana", "এলাকা / থানা"), eA, icon = Icons.Default.Place)
        Field(line, { line = it }, t("House, road, landmark", "বাড়ি, রোড, ল্যান্ডমার্ক"), eL, lines = 3)
        Note(t("Delivery charge: ৳${Cfg.FEE_DHAKA} inside Dhaka, ৳${Cfg.FEE_OUTSIDE} outside Dhaka.", "ডেলিভারি চার্জ: ঢাকার ভেতরে ৳${Cfg.FEE_DHAKA}, বাইরে ৳${Cfg.FEE_OUTSIDE}।"), Modifier.padding(vertical = 8.dp))
    }
}

// 2. Checkout review
@Composable fun CheckoutScreen(s: Store, back: () -> Unit, changeAddr: () -> Unit, coupon: () -> Unit, next: () -> Unit) {
    Page(t("Checkout", "চেকআউট"), back, bottom = {
        KV(t("Total", "মোট"), tk(s.grand), bold = true)
        Btn(t("Choose payment method", "পেমেন্ট পদ্ধতি বাছুন"), Modifier.fillMaxWidth()) { if (s.addr != null && s.cart.isNotEmpty()) next() else changeAddr() }
    }) {
        if (s.cart.isEmpty()) Box(Modifier.height(400.dp)) { ErrorBox(t("Your cart is empty.", "আপনার কার্ট খালি।"), back) } else {
            H2(t("Deliver to", "ডেলিভারি ঠিকানা"))
            val a = s.addr
            NCard {
                if (a == null) { Text(t("No address selected", "কোনো ঠিকানা নির্বাচন করা হয়নি"), color = Bad) }
                else { Text("${a.label} • ${a.name}", color = Gold, fontWeight = FontWeight.Bold); Text(a.phone, color = Tx); Text(a.full, color = Tx2, fontSize = 13.sp) }
                TextButton(changeAddr) { Text(if (a == null) t("Select address", "ঠিকানা বাছুন") else t("Change", "পরিবর্তন"), color = Gold) }
            }
            H2(t("Items (${s.count})", "পণ্য (${s.count})"))
            NCard { s.cart.forEach { x ->
                val p = pr(x.first)
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tile(p.copy(cols = listOf(x.second.substringAfter("/"))), 0, Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)), 18)
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) { Text(pn(p), color = Tx, maxLines = 1); Text(varLabel(x.second) + " × ${x.third}", color = Tx2, fontSize = 12.sp) }
                    Text(tk(p.p * x.third), color = Gold)
                }
            } }
            H2(t("Coupon", "কুপন"))
            NCard(on = coupon) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Gold)
                    val c = s.coupon
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        if (c == null) Text(t("Apply coupon", "কুপন ব্যবহার করুন"), color = Tx)
                        else { Text(c.code, color = Gold, fontWeight = FontWeight.Bold)
                            Text(if (s.couponOk) t("Saved ${tk(s.disc)}", "${tk(s.disc)} ছাড়") else t("Minimum order ${tk(c.min)} not met", "সর্বনিম্ন অর্ডার ${tk(c.min)} পূরণ হয়নি"), color = if (s.couponOk) Ok else Bad, fontSize = 13.sp) }
                    }
                    if (c != null) IconButton({ s.coupon = null }) { Icon(Icons.Default.Close, t("Remove", "সরান"), tint = Tx2) } else Icon(Icons.Default.KeyboardArrowRight, null, tint = Tx2)
                }
            }
            H2(t("Price details", "মূল্য বিবরণ"))
            NCard {
                KV(t("Subtotal", "সাবটোটাল"), tk(s.total)); KV(t("Delivery", "ডেলিভারি"), tk(s.fee))
                if (s.disc > 0) KV(t("Discount", "ছাড়"), "−" + tk(s.disc), c = Ok)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// 12. Coupon Application
@Composable fun CouponScreen(s: Store, back: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    fun apply(c: String) {
        val cp = SAMPLE_COUPONS.firstOrNull { it.code.equals(c.trim(), true) && it.active }
        err = when {
            c.isBlank() -> t("Enter a coupon code.", "কুপন কোড লিখুন।")
            cp == null -> t("This coupon is not valid.", "এই কুপনটি সঠিক নয়।")
            s.total < cp.min -> t("Add ${tk(cp.min - s.total)} more to use this coupon.", "এই কুপনের জন্য আরও ${tk(cp.min - s.total)} কেনাকাটা করুন।")
            else -> { s.coupon = cp; back(); null }
        }
    }
    Page(t("Coupons", "কুপন"), back) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Top) {
            Field(code, { code = it.uppercase(); err = null }, t("Coupon code", "কুপন কোড"), m = Modifier.weight(1f), icon = Icons.Default.Star)
            Btn(t("Apply", "প্রয়োগ"), Modifier.padding(start = 8.dp, top = 6.dp)) { apply(code) }
        }
        err?.let { Banner(it, false, Modifier.padding(vertical = 6.dp)) }
        H2(t("Available coupons", "উপলব্ধ কুপন"))
        val list = SAMPLE_COUPONS.filter { it.active }
        if (list.isEmpty()) Box(Modifier.height(260.dp)) { Empty("🎟️", "No coupons available right now.", "এখন কোনো কুপন নেই।") }
        list.forEach { c ->
            NCard(Modifier.padding(vertical = 5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(c.code, color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(t(c.en, c.bn), color = Tx2, fontSize = 13.sp) }
                    OutlinedButton({ apply(c.code) }, shape = RoundedCornerShape(12.dp)) { Text(if (s.coupon?.code == c.code) t("Applied", "প্রয়োগ হয়েছে") else t("Use", "ব্যবহার"), color = Gold) }
                }
            }
        }
        Note(t("Coupons shown here are samples. Real coupons will come from the shop after the backend is connected.", "এখানকার কুপনগুলো নমুনা। ব্যাকএন্ড যুক্ত হলে দোকানের আসল কুপন আসবে।"), Modifier.padding(vertical = 10.dp))
    }
}

// 3. Payment Method Selection
@Composable fun PaymentScreen(s: Store, back: () -> Unit, go: (String) -> Unit) {
    var err by remember { mutableStateOf(false) }
    val opts = listOf(
        Triple("COD", t("Cash on Delivery", "ক্যাশ অন ডেলিভারি"), t("Pay when you receive the parcel", "পার্সেল হাতে পেয়ে টাকা দিন")),
        Triple("BKASH", "bKash", t("Send money, then enter the TrxID", "সেন্ড মানি করে TrxID দিন")),
        Triple("NAGAD", "Nagad", t("Send money, then enter the TrxID", "সেন্ড মানি করে TrxID দিন")))
    Page(t("Payment Method", "পেমেন্ট পদ্ধতি"), back, bottom = {
        KV(t("Amount to pay", "পরিশোধযোগ্য"), tk(s.grand), bold = true)
        if (err) Banner(t("Please choose a payment method.", "একটি পেমেন্ট পদ্ধতি বাছুন।"), false, Modifier.padding(bottom = 8.dp))
        Btn(t("Continue", "এগিয়ে যান"), Modifier.fillMaxWidth()) { if (s.pay.isEmpty()) err = true else go(s.pay.lowercase()) }
    }) {
        Spacer(Modifier.height(8.dp))
        opts.forEach { (k, title, sub) ->
            NCard(Modifier.padding(vertical = 5.dp), on = { s.pay = k; err = false }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Radio(s.pay == k)
                    Column(Modifier.weight(1f).padding(start = 14.dp)) { Text(title, color = Tx, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(sub, color = Tx2, fontSize = 13.sp) }
                }
            }
        }
        Note(t("Online payment is not automatic yet. For bKash and Nagad you send money yourself and the shop checks your TrxID.", "অনলাইন পেমেন্ট এখনো স্বয়ংক্রিয় নয়। bKash ও Nagad-এ আপনি নিজে সেন্ড মানি করবেন, দোকান TrxID যাচাই করবে।"), Modifier.padding(top = 10.dp))
    }
}

// 4 + 5. bKash / Nagad instructions and TrxID entry
@Composable fun MobilePay(s: Store, kind: String, back: () -> Unit, done: (String) -> Unit) {
    val bk = kind == "bkash"
    val num = if (bk) Cfg.BKASH_NUMBER else Cfg.NAGAD_NUMBER
    val brand = if (bk) Color(0xFFE2136E) else Color(0xFFF26522)
    val name = if (bk) "bKash" else "Nagad"
    val clip = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var trx by remember { mutableStateOf("") }
    var from by remember { mutableStateOf(s.phone) }
    var tried by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    val used = trx.isNotBlank() && s.orders.any { it.trx.equals(trx.trim(), true) }
    val eT = if (tried && !Regex("^[A-Za-z0-9]{8,14}$").matches(trx.trim())) t("Enter the TrxID from your SMS (8–14 letters/digits)", "SMS-এর TrxID দিন (৮–১৪ অক্ষর/সংখ্যা)")
        else if (tried && used) t("This TrxID is already used in another order", "এই TrxID আরেকটি অর্ডারে ব্যবহার হয়েছে") else null
    val eF = if (tried && !validPhone(from)) t("Enter the number you paid from", "যে নম্বর থেকে টাকা পাঠিয়েছেন সেটি দিন") else null
    Page("$name " + t("Payment", "পেমেন্ট"), back, bottom = {
        Button({
            tried = true
            if (Regex("^[A-Za-z0-9]{8,14}$").matches(trx.trim()) && !used && validPhone(from) && !busy) {
                busy = true
                scope.launch { delay(700); val o = s.place(trx.trim().uppercase()); busy = false; if (o != null) done(o.id) }
            }
        }, Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(Gold, OnGold)) {
            if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = OnGold, strokeWidth = 2.dp) else Text(t("Confirm order", "অর্ডার নিশ্চিত করুন"), fontWeight = FontWeight.Bold)
        }
    }) {
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(brand.copy(.18f)).border(1.dp, brand, RoundedCornerShape(18.dp)).padding(16.dp)) {
            Text(t("Send ${tk(s.grand)} to this $name number", "এই $name নম্বরে ${tk(s.grand)} পাঠান"), color = Tx)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                Text(num, color = Gold, fontWeight = FontWeight.Bold, fontSize = 26.sp, modifier = Modifier.weight(1f))
                OutlinedButton({ clip.setText(AnnotatedString(num)); copied = true }, shape = RoundedCornerShape(12.dp)) { Text(if (copied) t("Copied", "কপি হয়েছে") else t("Copy", "কপি"), color = Gold) }
            }
            Text(t("Personal / Send Money", "পার্সোনাল / সেন্ড মানি"), color = Tx2, fontSize = 12.sp)
        }
        if (!Cfg.isSet(num)) Note(t("The shop has not set its real $name number yet. This is a placeholder.", "দোকান এখনো আসল $name নম্বর সেট করেনি। এটি একটি প্লেসহোল্ডার।"), Modifier.padding(top = 10.dp))
        H2(t("How to pay", "কীভাবে পেমেন্ট করবেন"))
        val steps = if (bk) listOf(t("Open the bKash app or dial *247#", "bKash অ্যাপ খুলুন বা *২৪৭# ডায়াল করুন"), t("Choose Send Money", "Send Money বাছুন"),
            t("Enter the number above and the exact amount ${tk(s.grand)}", "উপরের নম্বর ও সঠিক পরিমাণ ${tk(s.grand)} দিন"), t("Finish with your PIN, then copy the TrxID from the SMS", "PIN দিয়ে শেষ করুন, SMS থেকে TrxID কপি করুন"))
        else listOf(t("Open the Nagad app or dial *167#", "Nagad অ্যাপ খুলুন বা *১৬৭# ডায়াল করুন"), t("Choose Send Money", "Send Money বাছুন"),
            t("Enter the number above and the exact amount ${tk(s.grand)}", "উপরের নম্বর ও সঠিক পরিমাণ ${tk(s.grand)} দিন"), t("Finish with your PIN, then copy the TrxID from the SMS", "PIN দিয়ে শেষ করুন, SMS থেকে TrxID কপি করুন"))
        NCard { steps.forEachIndexed { i, x ->
            Row(Modifier.padding(vertical = 5.dp)) {
                Text("${i + 1}", color = OnGold, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.size(24.dp).clip(CircleShape).background(Gold).wrapContentSize())
                Text(x, color = Tx, modifier = Modifier.padding(start = 12.dp))
            }
        } }
        H2(t("Your payment details", "আপনার পেমেন্টের তথ্য"))
        Field(trx, { trx = it.filter { c -> c.isLetterOrDigit() }.uppercase() }, "TrxID", eT, icon = Icons.Default.Check)
        Field(from, { from = it }, t("Number you paid from", "যে নম্বর থেকে পাঠিয়েছেন"), eF, KeyboardType.Phone, icon = Icons.Default.Phone)
        Note(t("The shop will check your TrxID and then confirm the order. Until then the payment shows as pending.", "দোকান TrxID যাচাই করে অর্ডার নিশ্চিত করবে। তার আগে পেমেন্ট 'অপেক্ষমাণ' দেখাবে।"), Modifier.padding(vertical = 10.dp))
    }
}

// 6. Cash on Delivery
@Composable fun CodScreen(s: Store, back: () -> Unit, done: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf(false) }
    Page(t("Cash on Delivery", "ক্যাশ অন ডেলিভারি"), back, bottom = {
        if (err) Banner(t("Could not place the order. Check your cart and address.", "অর্ডার করা যায়নি। কার্ট ও ঠিকানা দেখুন।"), false, Modifier.padding(bottom = 8.dp))
        Button({ if (!busy) { busy = true; err = false; scope.launch { delay(700); val o = s.place(""); busy = false; if (o != null) done(o.id) else err = true } } },
            Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(Gold, OnGold)) {
            if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = OnGold, strokeWidth = 2.dp) else Text(t("Place order", "অর্ডার করুন"), fontWeight = FontWeight.Bold)
        }
    }) {
        Spacer(Modifier.height(8.dp))
        NCard {
            Text("💵", fontSize = 36.sp)
            Text(t("Pay ${tk(s.grand)} in cash to the delivery man", "ডেলিভারি ম্যানকে ${tk(s.grand)} নগদ দিন"), color = Tx, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(vertical = 6.dp))
            Text(t("Please keep the exact amount ready. Check the parcel before paying.", "সঠিক টাকা হাতে রাখুন। টাকা দেওয়ার আগে পার্সেল দেখে নিন।"), color = Tx2)
        }
        H2(t("Summary", "সারাংশ"))
        NCard { KV(t("Subtotal", "সাবটোটাল"), tk(s.total)); KV(t("Delivery", "ডেলিভারি"), tk(s.fee)); if (s.disc > 0) KV(t("Discount", "ছাড়"), "−" + tk(s.disc), c = Ok); KV(t("Total", "মোট"), tk(s.grand), bold = true) }
        s.addr?.let { a -> H2(t("Deliver to", "ডেলিভারি ঠিকানা")); NCard { Text("${a.name} • ${a.phone}", color = Tx); Text(a.full, color = Tx2, fontSize = 13.sp) } }
    }
}

// 7. Order Confirmation
@Composable fun ConfirmScreen(s: Store, id: String, home: () -> Unit, orders: () -> Unit, track: () -> Unit) {
    val o = s.orders.firstOrNull { it.id == id }
    if (o == null) { ErrorBox(t("Order not found.", "অর্ডার পাওয়া যায়নি।"), home); return }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))
        Icon(Icons.Default.CheckCircle, null, tint = Ok, modifier = Modifier.size(84.dp))
        Text(t("Order placed!", "অর্ডার হয়েছে!"), color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 30.sp, modifier = Modifier.padding(top = 10.dp))
        Text(t("Order number ", "অর্ডার নম্বর ") + o.id, color = Tx, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
        NCard { KV(t("Payment", "পেমেন্ট"), payLabel(o.pay)); if (o.trx.isNotEmpty()) KV("TrxID", o.trx); KV(t("Total", "মোট"), tk(o.total), bold = true) }
        Spacer(Modifier.height(10.dp))
        Note(if (o.pay == "COD") t("Pay in cash when the parcel arrives.", "পার্সেল পৌঁছালে নগদ টাকা দিন।") else t("Payment is pending until the shop checks your TrxID.", "দোকান TrxID যাচাই না করা পর্যন্ত পেমেন্ট অপেক্ষমাণ।"))
        Note(t("This order is saved on this phone only. It is not sent to the shop until the backend is connected.", "এই অর্ডার শুধু এই ফোনে সেভ আছে। ব্যাকএন্ড যুক্ত না হওয়া পর্যন্ত দোকানে যায়নি।"), Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(18.dp))
        Btn(t("Track order", "অর্ডার ট্র্যাক করুন"), Modifier.fillMaxWidth(), track)
        OutlinedButton(orders, Modifier.fillMaxWidth().padding(top = 8.dp).height(50.dp), shape = RoundedCornerShape(14.dp)) { Text(t("My orders", "আমার অর্ডার"), color = Gold) }
        TextButton(home) { Text(t("Continue shopping", "কেনাকাটা চালিয়ে যান"), color = Tx2) }
    }
}

fun openWa(ctx: android.content.Context, msg: String): Boolean = try {
    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${Cfg.SUPPORT_WHATSAPP}?text=${Uri.encode(msg)}"))); true } catch (e: Exception) { false }
fun dial(ctx: android.content.Context): Boolean = try { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Cfg.SUPPORT_PHONE}"))); true } catch (e: Exception) { false }
