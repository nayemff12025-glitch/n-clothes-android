package com.nclothes.admin

import androidx.compose.runtime.*
import com.google.firebase.database.FirebaseDatabase
import com.nclothes.core.*

// asia-southeast1 রিজিয়নের Realtime Database URL এখানে বসাবে
// উদাহরণ: "https://YOUR-PROJECT-ID-default-rtdb.asia-southeast1.firebasedatabase.app"
private const val ADMIN_DB_URL = "https://YOUR-PROJECT-ID-default-rtdb.asia-southeast1.firebasedatabase.app"

data class AP(val id: Int, val en: String, val bn: String, val cat: String, val price: Int, val old: Int, val desc: String,
              val colors: List<String>, val sizes: List<String>, val stock: Map<String, Int>, val images: List<String>, val active: Boolean = true) {
    fun qty(size: String, color: String) = stock["$size|$color"] ?: 0
    val totalStock get() = stock.entries.filter { it.key.substringBefore("|") in sizes && it.key.substringAfter("|") in colors }.sumOf { it.value }
    val low get() = totalStock < 10
    fun asP() = P(id, en, bn, cat, price, old, "", colors.ifEmpty { listOf("Black") }, 4.5)
}
data class Cust(val id: Int, val name: String, val phone: String, val email: String, val blocked: Boolean = false)
data class Promo(val id: Int, val en: String, val bn: String, val sub: String, val active: Boolean = true)
data class Outbox(val en: String, val bn: String, val body: String, val audience: String, val ts: Long)

class AdminStore {
    var loggedIn by mutableStateOf(false)
    var themeSaver: (Int) -> Unit = {}
    val products = mutableStateListOf<AP>()
    val cats = mutableStateListOf<Pair<String, String>>()
    val orders = mutableStateListOf<Order>()
    val custs = mutableStateListOf<Cust>()
    val coupons = mutableStateListOf<Coupon>()
    val promos = mutableStateListOf<Promo>()
    val outbox = mutableStateListOf<Outbox>()
    var flashOn by mutableStateOf(true); var flashPct by mutableStateOf(20); var flashHours by mutableStateOf(6)
    val flashIds = mutableStateListOf(3, 9, 11, 12)
    var shopName by mutableStateOf("N Clothes"); var shopPhone by mutableStateOf(Cfg.SUPPORT_PHONE); var shopWa by mutableStateOf(Cfg.SUPPORT_WHATSAPP)
    var bkash by mutableStateOf(Cfg.BKASH_NUMBER); var nagad by mutableStateOf(Cfg.NAGAD_NUMBER)
    var feeIn by mutableStateOf(Cfg.FEE_DHAKA.toString()); var feeOut by mutableStateOf(Cfg.FEE_OUTSIDE.toString()); var codOn by mutableStateOf(true)

    private val db by lazy { FirebaseDatabase.getInstance(ADMIN_DB_URL) }
    private val productsRef by lazy { db.getReference("products") }
    private val ordersRef by lazy { db.getReference("orders") }

    init {
        PRODUCTS.forEach { p ->
            val sizes = if (p.c == "Pant") listOf("M", "L", "XL") else SIZES
            val st = HashMap<String, Int>()
            sizes.forEach { s -> p.cols.forEach { c -> st["$s|$c"] = if (p.id == 5 && s == "XXL") 0 else if (p.id % 4 == 0 && s == "S") 2 else 8 } }
            products.add(AP(p.id, p.n, p.bn, p.c, p.p, p.old, "", p.cols, sizes, st, emptyList()))
        }
        cats.addAll(CATS)
        listOf("Rahim Uddin" to "01711000001", "Nusrat Jahan" to "01811000002", "Tanvir Ahmed" to "01911000003", "Sadia Islam" to "01611000004", "Mehedi Hasan" to "01511000005")
            .forEachIndexed { i, (n, ph) -> custs.add(Cust(i + 1, n, ph, n.substringBefore(" ").lowercase() + "@example.com")) }
        val now = System.currentTimeMillis(); val day = 86400000L
        fun o(n: Int, c: Int, daysAgo: Double, pid: Int, q: Int, pay: String, st: Int, paid: Boolean): Order {
            val p = pr(pid); val cu = custs[c]; val it = Item(pid, "M", p.cols[0], q, p.p); val sub = p.p * q
            return Order("NC10$n", now - (daysAgo * day).toLong(), listOf(it), sub, 0, 70, sub + 70, cu.name, cu.phone, "House 12, Road 3, Dhanmondi, Dhaka", pay, if (pay == "COD") "" else "8K3J2L9QXA", st, paid)
        }
        orders.addAll(listOf(o(1, 0, 0.1, 1, 2, "BKASH", 0, false), o(2, 1, 0.3, 5, 1, "COD", 1, false), o(3, 2, 1.2, 9, 1, "NAGAD", 2, true), o(4, 3, 2.5, 3, 2, "COD", 3, false),
            o(5, 4, 3.4, 7, 1, "BKASH", 4, true), o(6, 0, 5.0, 6, 1, "COD", 4, true), o(7, 1, 9.0, 2, 3, "NAGAD", 4, true), o(8, 2, 12.0, 11, 2, "COD", -1, false), o(9, 3, 20.0, 12, 2, "BKASH", 4, true)))
        coupons.addAll(SAMPLE_COUPONS)
        promos.addAll(listOf(Promo(1, "Up to 30% OFF", "৩০% পর্যন্ত ছাড়", "Flash Sale today"), Promo(2, "New Collection", "নতুন কালেকশন", "Fresh styles just landed"), Promo(3, "Best Sellers", "বেস্ট সেলার", "What everyone is wearing")))
    }

    fun toggleLang() { L.bn = !L.bn }

    // Cash on Delivery orders count as paid once they are delivered.
    fun setStatus(id: String, st: Int) {
        val i = orders.indexOfFirst { it.id == id }
        if (i >= 0) {
            val updatedPaid = orders[i].paid || (st == 4 && orders[i].pay == "COD")
            orders[i] = orders[i].copy(status = st, paid = updatedPaid)
            ordersRef.child(id).child("status").setValue(st)
            ordersRef.child(id).child("paid").setValue(updatedPaid)
        }
    }

    fun verify(id: String) {
        val i = orders.indexOfFirst { it.id == id }
        if (i >= 0) {
            orders[i] = orders[i].copy(paid = true)
            ordersRef.child(id).child("paid").setValue(true)
        }
    }

    fun saveProduct(p: AP) {
        val i = products.indexOfFirst { it.id == p.id }
        if (i >= 0) products[i] = p else products.add(0, p)
        productsRef.child(p.id.toString()).setValue(p.asP())
    }

    fun deleteProduct(p: AP) {
        products.remove(p)
        flashIds.remove(p.id)
        productsRef.child(p.id.toString()).removeValue()
    }

    // Renaming a category must also move its products, otherwise they become orphans.
    fun renameCat(old: String, en: String, bn: String) {
        val i = cats.indexOfFirst { it.first == old }; if (i >= 0) cats[i] = en to bn
        products.indices.forEach { k ->
            if (products[k].cat == old) {
                val moved = products[k].copy(cat = en)
                products[k] = moved
                productsRef.child(moved.id.toString()).setValue(moved.asP())
            }
        }
    }

    fun nextId() = (products.maxOfOrNull { it.id } ?: 0) + 1
    fun custOrders(c: Cust) = orders.filter { it.phone == c.phone }
}
