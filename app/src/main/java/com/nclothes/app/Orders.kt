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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*
import kotlinx.coroutines.delay

// 8. My Orders
@Composable fun MyOrders(s: Store, back: () -> Unit, open: (String) -> Unit, shop: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var f by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { delay(500); loading = false }
    val list = s.orders.filter { when (f) { 1 -> it.status in 0..3; 2 -> it.status == 4; 3 -> it.status < 0; else -> true } }
    Column(Modifier.fillMaxSize()) {
        Head(t("My Orders", "আমার অর্ডার"), back)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(t("All", "সব"), t("Active", "চলমান"), t("Delivered", "পৌঁছেছে"), t("Cancelled", "বাতিল")).forEachIndexed { i, x -> Chip(x, f == i) { f = i } }
        }
        when {
            loading -> Loading()
            list.isEmpty() -> Empty("📦", if (s.orders.isEmpty()) "You have not placed any order yet." else "No orders in this filter.",
                if (s.orders.isEmpty()) "আপনি এখনো কোনো অর্ডার করেননি।" else "এই ফিল্টারে কোনো অর্ডার নেই।", if (s.orders.isEmpty()) t("Start shopping", "কেনাকাটা শুরু করুন") else null, shop)
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEach { o ->
                    NCard(on = { open(o.id) }) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(o.id, color = Gold, fontWeight = FontWeight.Bold); Pill(stLabel(o.status), stColor(o.status)) }
                        Text(fmtDate(o.ts), color = Tx2, fontSize = 12.sp)
                        Text(o.items.joinToString(", ") { pn(pr(it.pid)) + " ×" + it.qty }, color = Tx, maxLines = 2, modifier = Modifier.padding(vertical = 6.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { Text(payLabel(o.pay), color = Tx2); Text(tk(o.total), color = Gold, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

// 9. Order Details
@Composable fun OrderDetails(s: Store, id: String, back: () -> Unit, track: () -> Unit, rate: (Int) -> Unit) {
    val o = s.orders.firstOrNull { it.id == id }
    val ctx = LocalContext.current
    var cancel by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    if (o == null) { Column { Head(t("Order Details", "অর্ডারের বিবরণ"), back); ErrorBox(t("Order not found.", "অর্ডার পাওয়া যায়নি।"), back) }; return }
    Page(t("Order Details", "অর্ডারের বিবরণ"), back) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column { Text(o.id, color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 24.sp); Text(fmtDate(o.ts), color = Tx2, fontSize = 12.sp) }
            Pill(stLabel(o.status), stColor(o.status))
        }
        msg?.let { Banner(it.first, it.second, Modifier.padding(top = 8.dp)) }
        H2(t("Items", "পণ্য"))
        NCard { o.items.forEach { x ->
            val p = pr(x.pid)
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Tile(p.copy(cols = listOf(x.color)), 0, Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)), 18)
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) { Text(pn(p), color = Tx); Text("${x.size} · ${colName(x.color)} × ${x.qty}", color = Tx2, fontSize = 12.sp) }
                Text(tk(x.price * x.qty), color = Gold)
            }
        } }
        H2(t("Payment", "পেমেন্ট"))
        NCard {
            KV(t("Method", "পদ্ধতি"), payLabel(o.pay))
            if (o.trx.isNotEmpty()) KV("TrxID", o.trx)
            val paidNow = o.paid || (o.pay == "COD" && o.status == 4)   // cash is paid when the parcel is delivered
            KV(t("Status", "অবস্থা"), if (paidNow) t("Paid", "পরিশোধিত") else if (o.pay == "COD") t("Pay on delivery", "ডেলিভারিতে পরিশোধ") else t("Pending check", "যাচাই বাকি"), c = if (paidNow) Ok else Warn)
            KV(t("Subtotal", "সাবটোটাল"), tk(o.sub)); KV(t("Delivery", "ডেলিভারি"), tk(o.fee))
            if (o.disc > 0) KV(t("Discount", "ছাড়") + " (${o.coupon})", "−" + tk(o.disc), c = Ok)
            KV(t("Total", "মোট"), tk(o.total), bold = true)
        }
        H2(t("Deliver to", "ডেলিভারি ঠিকানা"))
        NCard { Text("${o.name} • ${o.phone}", color = Tx); Text(o.addr, color = Tx2, fontSize = 13.sp) }
        if (o.status == 4) {
            H2(t("Rate your products", "পণ্যে রেটিং দিন"))
            NCard { o.items.map { it.pid }.distinct().forEach { pid ->
                val mine = s.myReview(pid)
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(pn(pr(pid)), color = Tx); if (mine != null) Stars(mine.rating.toDouble(), 14.dp) }
                    OutlinedButton({ rate(pid) }, shape = RoundedCornerShape(12.dp)) { Text(if (mine == null) t("Rate", "রেটিং দিন") else t("Edit", "এডিট"), color = Gold) }
                }
            } }
        }
        Spacer(Modifier.height(14.dp))
        Btn(t("Track order", "অর্ডার ট্র্যাক করুন"), Modifier.fillMaxWidth(), track)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ s.reorder(o); msg = t("Items added to your cart.", "পণ্যগুলো কার্টে যোগ হয়েছে।") to true }, Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(t("Reorder", "আবার কিনুন"), color = Gold) }
            OutlinedButton({ if (!openWa(ctx, "Hello, I need help with order ${o.id}")) msg = t("Could not open WhatsApp.", "WhatsApp খোলা যায়নি।") to false },
                Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(t("Help", "সহায়তা"), color = Gold) }
        }
        if (o.status in 0..1) TextButton({ cancel = true }, Modifier.fillMaxWidth()) { Text(t("Cancel order", "অর্ডার বাতিল করুন"), color = Bad) }
        Spacer(Modifier.height(16.dp))
    }
    if (cancel) Ask(t("Cancel this order?", "অর্ডার বাতিল করবেন?"), t("This cannot be undone.", "এটি আর ফেরানো যাবে না।"), t("Cancel order", "বাতিল করুন"), t("Keep", "রাখুন"),
        { s.setStatus(o.id, -1); cancel = false }, { cancel = false })
}

// 10. Order Tracking
@Composable fun TrackScreen(s: Store, id: String, back: () -> Unit) {
    val o = s.orders.firstOrNull { it.id == id }
    if (o == null) { Column { Head(t("Order Tracking", "অর্ডার ট্র্যাকিং"), back); ErrorBox(t("Order not found.", "অর্ডার পাওয়া যায়নি।"), back) }; return }
    Page(t("Order Tracking", "অর্ডার ট্র্যাকিং"), back) {
        Text(o.id, color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 24.sp, modifier = Modifier.padding(top = 8.dp))
        if (o.status < 0) Banner(t("This order was cancelled.", "এই অর্ডার বাতিল হয়েছে।"), false, Modifier.padding(vertical = 10.dp))
        else {
            Spacer(Modifier.height(10.dp))
            NCard { STEPS.forEachIndexed { i, st ->
                val done = i <= o.status; val last = i == STEPS.lastIndex
                Row(Modifier.height(IntrinsicSize.Min)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(26.dp).clip(CircleShape).background(if (done) Gold else Color.Transparent).border(2.dp, if (done) Gold else Tx2, CircleShape), Alignment.Center) {
                            if (done) Icon(Icons.Default.Check, null, tint = OnGold, modifier = Modifier.size(16.dp)) }
                        if (!last) Box(Modifier.width(2.dp).weight(1f).defaultMinSize(minHeight = 28.dp).background(if (i < o.status) Gold else Tx2.copy(.4f)))
                    }
                    Column(Modifier.padding(start = 14.dp, bottom = if (last) 0.dp else 14.dp)) {
                        Text(t(st.first, st.second), color = if (done) Tx else Tx2, fontWeight = if (i == o.status) FontWeight.Bold else FontWeight.Normal)
                        if (i == 0) Text(fmtDate(o.ts), color = Tx2, fontSize = 12.sp)
                        if (i == o.status && i > 0) Text(t("Current status", "বর্তমান অবস্থা"), color = Gold, fontSize = 12.sp)
                    }
                }
            } }
        }
        H2(t("Delivery address", "ডেলিভারি ঠিকানা"))
        NCard { Text(o.name, color = Tx); Text(o.addr, color = Tx2, fontSize = 13.sp) }
        Note(t("Status changes will arrive from the shop once the backend is connected.", "ব্যাকএন্ড যুক্ত হলে দোকান থেকে স্ট্যাটাস আপডেট আসবে।"), Modifier.padding(top = 12.dp))
        if (o.status in 0..3) TextButton({ s.setStatus(o.id, o.status + 1) }, Modifier.fillMaxWidth()) { Text(t("Demo only: show next status", "শুধু ডেমো: পরের স্ট্যাটাস দেখান"), color = Tx2) }
        Spacer(Modifier.height(16.dp))
    }
}
