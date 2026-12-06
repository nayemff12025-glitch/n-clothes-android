package com.nclothes.app

import android.content.Context
import androidx.compose.runtime.*
import com.nclothes.core.*
import org.json.JSONArray

// Local store (SharedPreferences). Replace with Firebase Auth / Firestore in the backend step.
// Demo login only: no password is stored and nothing is sent to a server.
class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("nclothes", 0)
    val cart = mutableStateListOf<Triple<Int, String, Int>>()   // productId, "Size/Color", qty
    val wish = mutableStateListOf<Int>()
    val orders = mutableStateListOf<Order>()
    val addrs = mutableStateListOf<Addr>()
    val notices = mutableStateListOf<Notice>()
    val myReviews = mutableStateListOf<Review>()   // reviews written on this phone
    var name by mutableStateOf(sp.getString("name", "") ?: "")
    var phone by mutableStateOf(sp.getString("phone", "") ?: "")
    var email by mutableStateOf(sp.getString("email", "") ?: "")
    var loggedIn by mutableStateOf(sp.getBoolean("in", false))
    var seen by mutableStateOf(sp.getBoolean("seen", false))
    var pushOrders by mutableStateOf(sp.getBoolean("pushO", true))
    var pushOffers by mutableStateOf(sp.getBoolean("pushF", true))
    // checkout draft (not saved)
    var selAddr by mutableStateOf("")
    var coupon by mutableStateOf<Coupon?>(null)
    var pay by mutableStateOf("")

    init {
        L.bn = sp.getBoolean("bn", false)
        Thm.mode = sp.getInt("theme", 2)
        (sp.getString("cart", "") ?: "").split(";").filter { it.isNotEmpty() }.forEach { val a = it.split(":"); cart.add(Triple(a[0].toInt(), a[1], a[2].toInt())) }
        (sp.getString("wish", "") ?: "").split(",").filter { it.isNotEmpty() }.forEach { wish.add(it.toInt()) }
        runCatching { orders.addAll(JSONArray(sp.getString("orders2", "[]")).mapObj(::orderOf)) }
        runCatching { addrs.addAll(JSONArray(sp.getString("addrs", "[]")).mapObj(::addrOf)) }
        runCatching { notices.addAll(JSONArray(sp.getString("notices", "[]")).mapObj(::noticeOf)) }
        runCatching { myReviews.addAll(JSONArray(sp.getString("reviews", "[]")).mapObj(::reviewOf)) }
        if (notices.isEmpty()) notices.add(Notice("w", "Welcome to N Clothes", "N Clothes-এ স্বাগতম",
            "Order updates will appear here.", "অর্ডারের আপডেট এখানে দেখা যাবে।", System.currentTimeMillis()))
        selAddr = addrs.firstOrNull()?.id ?: ""
    }

    fun save() {
        sp.edit().putString("cart", cart.joinToString(";") { "${it.first}:${it.second}:${it.third}" }).putString("wish", wish.joinToString(","))
            .putString("orders2", JSONArray(orders.map { it.toJson() }).toString()).putString("addrs", JSONArray(addrs.map { it.toJson() }).toString())
            .putString("notices", JSONArray(notices.map { it.toJson() }).toString())
            .putString("reviews", JSONArray(myReviews.map { it.toJson() }).toString()).putInt("theme", Thm.mode)
            .putString("name", name).putString("phone", phone).putString("email", email)
            .putBoolean("in", loggedIn).putBoolean("seen", seen).putBoolean("bn", L.bn)
            .putBoolean("pushO", pushOrders).putBoolean("pushF", pushOffers).apply()
    }

    fun add(id: Int, s: String, q: Int) {
        val i = cart.indexOfFirst { it.first == id && it.second == s }
        if (i >= 0) cart[i] = cart[i].copy(third = cart[i].third + q) else cart.add(Triple(id, s, q)); save()
    }
    fun change(i: Int, d: Int) { val x = cart[i]; if (x.third + d < 1) cart.removeAt(i) else cart[i] = x.copy(third = x.third + d); save() }
    fun remove(i: Int) { cart.removeAt(i); save() }
    fun toggleWish(id: Int) { if (!wish.remove(id)) wish.add(id); save() }
    fun toggleLang() { L.bn = !L.bn; save() }
    fun login(n: String, e: String, ph: String = "") { if (name.isBlank()) name = n; email = e; if (ph.isNotBlank()) phone = ph; loggedIn = true; save() }
    fun logout() { loggedIn = false; save() }

    // ---- prices ----
    val total get() = cart.sumOf { pr(it.first).p * it.third }
    val count get() = cart.sumOf { it.third }
    val addr get() = addrs.firstOrNull { it.id == selAddr }
    val fee get() = addr?.let { if (it.dhaka) Cfg.FEE_DHAKA else Cfg.FEE_OUTSIDE } ?: 0
    val couponOk get() = coupon?.let { it.active && total >= it.min } ?: false
    val disc get() = if (couponOk) coupon!!.discount(total, fee) else 0
    val grand get() = total + fee - disc

    fun saveAddr(a: Addr) { val i = addrs.indexOfFirst { it.id == a.id }; if (i >= 0) addrs[i] = a else addrs.add(a); selAddr = a.id; save() }
    fun deleteAddr(id: String) { addrs.removeAll { it.id == id }; if (selAddr == id) selAddr = addrs.firstOrNull()?.id ?: ""; save() }

    fun pushNote(en: String, bn: String, bodyEn: String, bodyBn: String) {
        if (pushOrders) { notices.add(0, Notice(System.nanoTime().toString(), en, bn, bodyEn, bodyBn, System.currentTimeMillis())); save() }
    }

    // Creates the order on this phone only. A real order needs the backend.
    fun place(trx: String): Order? {
        val a = addr ?: return null
        if (cart.isEmpty() || pay.isEmpty()) return null
        val items = cart.map { Item(it.first, it.second.substringBefore("/"), it.second.substringAfter("/"), it.third, pr(it.first).p) }
        var oid = "NC" + (System.currentTimeMillis() % 10000000)
        while (orders.any { it.id == oid }) oid = "NC" + (oid.substring(2).toLong() + 1)
        val o = Order(oid, System.currentTimeMillis(), items, total, disc, fee, grand,
            a.name, a.phone, a.full, pay, trx, 0, false, if (couponOk) coupon!!.code else "")
        orders.add(0, o); cart.clear(); coupon = null; pay = ""
        name = name.ifBlank { a.name }; if (phone.isBlank()) phone = a.phone
        pushNote("Order placed: ${o.id}", "অর্ডার হয়েছে: ${o.id}", "We received your order of ৳${o.total}.", "আপনার ৳${o.total} টাকার অর্ডার পেয়েছি।")
        save(); return o
    }
    fun setStatus(id: String, st: Int) {
        val i = orders.indexOfFirst { it.id == id }; if (i < 0) return
        orders[i] = orders[i].copy(status = st)
        pushNote("Order ${id}: ${if (st < 0) "Cancelled" else STEPS[st].first}", "অর্ডার ${id}: ${if (st < 0) "বাতিল" else STEPS[st].second}", "Status updated.", "স্ট্যাটাস আপডেট হয়েছে।")
        save()
    }
    fun reorder(o: Order) { o.items.forEach { add(it.pid, "${it.size}/${it.color}", it.qty) } }
    fun markAllRead() { for (i in notices.indices) notices[i] = notices[i].copy(read = true); save() }
    fun read(id: String) { val i = notices.indexOfFirst { it.id == id }; if (i >= 0) { notices[i] = notices[i].copy(read = true); save() } }
    fun clearNotices() { notices.clear(); save() }
    val unread get() = notices.count { !it.read }

    // ---- reviews (sample reviews + the ones this customer wrote) ----
    fun reviewsOf(pid: Int): List<Review> = (myReviews.filter { it.pid == pid } + SAMPLE_REVIEWS.filter { it.pid == pid }).sortedByDescending { it.ts }
    // average rating and number of reviews; falls back to the product's base rating when there are none
    fun ratingOf(pid: Int): Pair<Double, Int> {
        val l = reviewsOf(pid)
        return if (l.isEmpty()) pr(pid).rate to 0 else l.sumOf { it.rating }.toDouble() / l.size to l.size
    }
    fun myReview(pid: Int) = myReviews.firstOrNull { it.pid == pid }
    fun delivered(pid: Int) = orders.any { it.status == 4 && it.items.any { x -> x.pid == pid } }
    fun saveReview(pid: Int, rating: Int, text: String) {
        val old = myReview(pid)
        val who = name.ifBlank { email.substringBefore("@") }.ifBlank { t("Customer", "গ্রাহক") }
        val r = Review(old?.id ?: System.nanoTime().toString(), pid, who, rating, text, "", System.currentTimeMillis(), true, delivered(pid))
        val i = myReviews.indexOfFirst { it.pid == pid }
        if (i >= 0) myReviews[i] = r else myReviews.add(0, r)
        save()
    }
    fun deleteReview(pid: Int) { myReviews.removeAll { it.pid == pid }; save() }
    fun setTheme(m: Int) { Thm.mode = m; save() }
}
