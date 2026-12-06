package com.nclothes.app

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*
import kotlinx.coroutines.delay

// 15. Profile (account tab)
@Composable fun Account(s: Store, go: (String) -> Unit, login: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo), null, Modifier.size(68.dp).clip(CircleShape))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(if (s.loggedIn && s.name.isNotBlank()) s.name else t("Welcome, guest", "স্বাগতম, অতিথি"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(if (s.loggedIn) s.phone.ifBlank { s.email } else t("Log in to order", "অর্ডারের জন্য লগইন করুন"), color = Tx2)
            }
            LangChip(s)
        }
        Spacer(Modifier.height(6.dp))
        if (!s.loggedIn) Btn(t("Login / Register", "লগইন / রেজিস্টার"), Modifier.fillMaxWidth(), login)
        else {
            Menu(Icons.Default.Edit, t("Edit profile", "প্রোফাইল এডিট")) { go("editprofile") }
            Menu(Icons.Default.List, t("My orders", "আমার অর্ডার"), badge = s.orders.size.takeIf { it > 0 }?.toString()) { go("orders") }
            Menu(Icons.Default.LocationOn, t("Saved addresses", "সংরক্ষিত ঠিকানা"), badge = s.addrs.size.takeIf { it > 0 }?.toString()) { go("addrmanage") }
            Menu(Icons.Default.Star, t("My reviews", "আমার রিভিউ"), badge = s.myReviews.size.takeIf { it > 0 }?.toString()) { go("myrv") }
            Menu(Icons.Default.Notifications, t("Notifications", "নোটিফিকেশন"), badge = s.unread.takeIf { it > 0 }?.toString()) { go("notifs") }
        }
        Menu(Icons.Default.Favorite, t("Wishlist", "পছন্দের তালিকা"), badge = s.wish.size.takeIf { it > 0 }?.toString()) { go("wish") }
        Menu(Icons.Default.Call, t("Customer support", "কাস্টমার সাপোর্ট")) { go("support") }
        Menu(Icons.Default.Settings, t("Settings", "সেটিংস")) { go("settings") }
        if (s.loggedIn) TextButton({ s.logout() }, Modifier.fillMaxWidth()) { Text(t("Log out", "লগ আউট"), color = Bad) }
    }
}

@Composable fun EditProfile(s: Store, back: () -> Unit) {
    var n by remember { mutableStateOf(s.name) }; var ph by remember { mutableStateOf(s.phone) }; var em by remember { mutableStateOf(s.email) }
    var tried by remember { mutableStateOf(false) }; var saved by remember { mutableStateOf(false) }
    val eN = if (tried && n.trim().length < 2) t("Enter your name", "নাম লিখুন") else null
    val eP = if (tried && ph.isNotBlank() && !validPhone(ph)) t("Enter a valid mobile number", "সঠিক মোবাইল নম্বর দিন") else null
    val eE = if (tried && em.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(em.trim()).matches()) t("Enter a valid email", "সঠিক ইমেইল দিন") else null
    Page(t("Edit Profile", "প্রোফাইল এডিট"), back, bottom = {
        Btn(t("Save", "সেভ করুন"), Modifier.fillMaxWidth()) {
            tried = true
            if (n.trim().length >= 2 && (ph.isBlank() || validPhone(ph)) && (em.isBlank() || android.util.Patterns.EMAIL_ADDRESS.matcher(em.trim()).matches())) {
                s.name = n.trim(); s.phone = ph.trim(); s.email = em.trim(); s.save(); saved = true }
        }
    }) {
        Spacer(Modifier.height(8.dp))
        if (saved) Banner(t("Profile saved.", "প্রোফাইল সেভ হয়েছে।"), true, Modifier.padding(bottom = 6.dp))
        Field(n, { n = it; saved = false }, t("Full name", "পূর্ণ নাম"), eN, icon = Icons.Default.Person)
        Field(ph, { ph = it; saved = false }, t("Mobile number", "মোবাইল নম্বর"), eP, KeyboardType.Phone, icon = Icons.Default.Phone)
        Field(em, { em = it; saved = false }, t("Email", "ইমেইল"), eE, KeyboardType.Email, icon = Icons.Default.Email)
    }
}

// 13. Notifications (local list; real push needs Firebase Cloud Messaging)
@Composable fun NotifScreen(s: Store, back: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(400); loading = false }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(end = 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Head(t("Notifications", "নোটিফিকেশন"), back)
            if (s.notices.isNotEmpty()) TextButton({ s.markAllRead() }) { Text(t("Mark all read", "সব পঠিত"), color = Gold, fontSize = 13.sp) }
        }
        when {
            loading -> Loading()
            s.notices.isEmpty() -> Empty("🔔", "No notifications yet.", "এখনো কোনো নোটিফিকেশন নেই।")
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                s.notices.toList().forEach { n ->
                    NCard(on = { s.read(n.id) }) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(Modifier.padding(top = 6.dp).size(9.dp).clip(CircleShape).background(if (n.read) Tx2.copy(.3f) else Gold))
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(t(n.en, n.bn), color = Tx, fontWeight = if (n.read) FontWeight.Normal else FontWeight.Bold)
                                Text(t(n.bodyEn, n.bodyBn), color = Tx2, fontSize = 13.sp)
                                Text(fmtDate(n.ts), color = Tx2.copy(.7f), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
                TextButton({ s.clearNotices() }, Modifier.fillMaxWidth()) { Text(t("Clear all", "সব মুছুন"), color = Tx2) }
            }
        }
    }
}

// 14. Customer Support
@Composable fun SupportScreen(s: Store, back: () -> Unit) {
    val ctx = LocalContext.current
    var err by remember { mutableStateOf<String?>(null) }
    var open by remember { mutableIntStateOf(-1) }
    val faq = listOf(
        t("How long does delivery take?", "ডেলিভারিতে কত সময় লাগে?") to t("Delivery time will be shown by the shop. Contact support for your order.", "ডেলিভারির সময় দোকান জানাবে। আপনার অর্ডারের জন্য সাপোর্টে যোগাযোগ করুন।"),
        t("How do I pay with bKash or Nagad?", "bKash বা Nagad-এ কীভাবে পেমেন্ট করব?") to t("Choose it at checkout, send money to the shown number, then enter the TrxID.", "চেকআউটে বেছে নিন, দেখানো নম্বরে সেন্ড মানি করুন, তারপর TrxID দিন।"),
        t("Can I cancel my order?", "অর্ডার বাতিল করা যাবে?") to t("Yes, from Order Details while it is Placed or Confirmed.", "হ্যাঁ, অর্ডার 'হয়েছে' বা 'নিশ্চিত' অবস্থায় অর্ডারের বিবরণ থেকে।"),
        t("How do I change my address?", "ঠিকানা কীভাবে বদলাব?") to t("Account > Saved addresses.", "অ্যাকাউন্ট > সংরক্ষিত ঠিকানা।"))
    Page(t("Customer Support", "কাস্টমার সাপোর্ট"), back) {
        Spacer(Modifier.height(8.dp))
        err?.let { Banner(it, false, Modifier.padding(bottom = 8.dp)) }
        if (!Cfg.isSet(Cfg.SUPPORT_WHATSAPP)) Note(t("The shop has not set its support number yet (placeholder).", "দোকান এখনো সাপোর্ট নম্বর সেট করেনি (প্লেসহোল্ডার)।"), Modifier.padding(bottom = 8.dp))
        Btn(t("Chat on WhatsApp", "WhatsApp-এ চ্যাট"), Modifier.fillMaxWidth()) { err = if (openWa(ctx, "Hello N Clothes, I need help.")) null else t("Could not open WhatsApp.", "WhatsApp খোলা যায়নি।") }
        OutlinedButton({ err = if (dial(ctx)) null else t("Could not open the phone app.", "ফোন অ্যাপ খোলা যায়নি।") }, Modifier.fillMaxWidth().padding(top = 8.dp).height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Default.Call, null, tint = Gold); Text(t("Call us", "কল করুন"), color = Gold, modifier = Modifier.padding(start = 8.dp)) }
        H2(t("Common questions", "সাধারণ প্রশ্ন"))
        faq.forEachIndexed { i, (q, a) ->
            NCard(Modifier.padding(vertical = 4.dp), on = { open = if (open == i) -1 else i }) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(q, color = Tx, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); Icon(if (open == i) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null, tint = Gold) }
                if (open == i) Text(a, color = Tx2, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable fun SettingsScreen(s: Store, back: () -> Unit) {
    var ask by remember { mutableStateOf(0) }
    Page(t("Settings", "সেটিংস"), back) {
        H2(t("Language", "ভাষা"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Chip("English", !L.bn) { if (L.bn) s.toggleLang() }; Chip("বাংলা", L.bn) { if (!L.bn) s.toggleLang() } }
        H2(t("Appearance", "থিম"))
        ThemeRow { s.save() }
        Text(t("System follows your phone's dark or light setting.", "সিস্টেম মানে আপনার ফোনের ডার্ক বা লাইট সেটিং।"), color = Tx2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        H2(t("Notifications", "নোটিফিকেশন"))
        NCard {
            Row(verticalAlignment = Alignment.CenterVertically) { Text(t("Order updates", "অর্ডার আপডেট"), color = Tx, modifier = Modifier.weight(1f)); Sw(s.pushOrders) { s.pushOrders = it; s.save() } }
            Row(verticalAlignment = Alignment.CenterVertically) { Text(t("Offers and flash sales", "অফার ও ফ্ল্যাশ সেল"), color = Tx, modifier = Modifier.weight(1f)); Sw(s.pushOffers) { s.pushOffers = it; s.save() } }
        }
        Note(t("These switches are saved, but phone push notifications need Firebase and are not built yet.", "সুইচগুলো সেভ হয়, কিন্তু ফোনে পুশ নোটিফিকেশনের জন্য Firebase দরকার, এখনো তৈরি হয়নি।"), Modifier.padding(top = 8.dp))
        H2(t("Data on this phone", "এই ফোনের ডেটা"))
        OutlinedButton({ ask = 1 }, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(t("Clear cart", "কার্ট খালি করুন"), color = Gold) }
        OutlinedButton({ ask = 2 }, Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(t("Clear order history", "অর্ডার ইতিহাস মুছুন"), color = Gold) }
        H2(t("About", "পরিচিতি"))
        Text("N Clothes 1.0", color = Tx, fontWeight = FontWeight.SemiBold)
        Text(t("Cart, orders, addresses and reviews are stored only on this phone.", "কার্ট, অর্ডার, ঠিকানা ও রিভিউ শুধু এই ফোনে সেভ থাকে।"), color = Tx2, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
    }
    if (ask > 0) Ask(if (ask == 1) t("Clear cart?", "কার্ট খালি করবেন?") else t("Clear order history?", "ইতিহাস মুছবেন?"), t("This cannot be undone.", "এটি আর ফেরানো যাবে না।"),
        t("Clear", "মুছুন"), t("Cancel", "বাতিল"), { if (ask == 1) s.cart.clear() else s.orders.clear(); s.save(); ask = 0 }, { ask = 0 })
}
