package com.nclothes.core

import org.json.JSONArray
import org.json.JSONObject

// Settings the shop owner must fill in. Values containing X are placeholders.
object Cfg {
    const val SUPPORT_WHATSAPP = "8801XXXXXXXXX"   // country code + number, no plus sign
    const val SUPPORT_PHONE = "01XXXXXXXXX"
    const val BKASH_NUMBER = "01XXXXXXXXX"
    const val NAGAD_NUMBER = "01XXXXXXXXX"
    const val FEE_DHAKA = 70
    const val FEE_OUTSIDE = 130
    fun isSet(v: String) = !v.contains('X')
}

data class Item(val pid: Int, val size: String, val color: String, val qty: Int, val price: Int)

// status: 0 placed, 1 confirmed, 2 packed, 3 shipped, 4 delivered, -1 cancelled
data class Order(val id: String, val ts: Long, val items: List<Item>, val sub: Int, val disc: Int, val fee: Int, val total: Int,
                 val name: String, val phone: String, val addr: String, val pay: String, val trx: String,
                 val status: Int, val paid: Boolean = false, val coupon: String = "")

data class Addr(val id: String, val label: String, val name: String, val phone: String, val district: String, val area: String, val line: String) {
    val dhaka get() = district.trim().equals("Dhaka", true) || district.trim() == "ঢাকা"
    val full get() = "$line, $area, $district"
}

// type: pct = percent off, flat = fixed taka off, ship = free delivery
data class Coupon(val code: String, val type: String, val value: Int, val min: Int, val en: String, val bn: String, val active: Boolean = true) {
    fun discount(sub: Int, fee: Int) = when (type) { "pct" -> sub * value / 100; "flat" -> minOf(value, sub); else -> fee }
}

data class Notice(val id: String, val en: String, val bn: String, val bodyEn: String, val bodyBn: String, val ts: Long, val read: Boolean = false)

val STEPS = listOf(
    "Order placed" to "অর্ডার হয়েছে", "Confirmed" to "নিশ্চিত হয়েছে", "Packed" to "প্যাক হয়েছে",
    "On the way" to "পথে আছে", "Delivered" to "পৌঁছে গেছে")
fun stLabel(s: Int) = if (s < 0) t("Cancelled", "বাতিল") else STEPS[s].let { t(it.first, it.second) }
fun payLabel(p: String) = when (p) { "COD" -> t("Cash on Delivery", "ক্যাশ অন ডেলিভারি"); "BKASH" -> "bKash"; else -> "Nagad" }
fun fmtDate(ts: Long): String = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.US).format(java.util.Date(ts))

// ---- Product reviews ----
// Sample reviews are generated in code for the demo (not real customers). Reviews a customer writes are saved on that phone only.
data class Review(val id: String, val pid: Int, val user: String, val rating: Int, val text: String, val textBn: String,
                  val ts: Long, val mine: Boolean = false, val verified: Boolean = false) {
    fun body() = if (L.bn && textBn.isNotEmpty()) textBn else text
}
private val RV_TEXT = listOf(
    "Great fabric and fits perfectly. Worth the price." to "কাপড়টা দারুণ, ফিটিংও একদম ঠিক। দামের তুলনায় ভালো।",
    "Looks premium. Delivery was quick." to "দেখতে প্রিমিয়াম লাগে। ডেলিভারি দ্রুত ছিল।",
    "Good quality, but the colour is slightly different from the photo." to "মান ভালো, তবে রং ছবির থেকে একটু আলাদা।",
    "Comfortable to wear all day." to "সারাদিন পরলেও আরাম লাগে।",
    "Size runs a little small. Order one size up." to "সাইজ একটু ছোট আসে। এক সাইজ বড় নিন।")
private val RV_NAMES = listOf("Rahim U.", "Nusrat J.", "Tanvir A.", "Sadia I.", "Mehedi H.")
val SAMPLE_REVIEWS: List<Review> by lazy {
    val now = System.currentTimeMillis(); val day = 86400000L
    PRODUCTS.flatMap { p ->
        (0 until 4).map { k ->
            val base = Math.round(p.rate).toInt()
            val r = when (k) { 2 -> base - 1; 3 -> if (p.id % 3 == 0) base - 1 else base; else -> base }.coerceIn(1, 5)
            val tx = RV_TEXT[(p.id + k) % RV_TEXT.size]
            Review("s${p.id}_$k", p.id, RV_NAMES[(p.id + k) % RV_NAMES.size], r, tx.first, tx.second, now - (3 + p.id * 2 + k * 5) * day, false, k % 2 == 0)
        }
    }
}
fun Review.toJson(): JSONObject = JSONObject().put("id", id).put("p", pid).put("u", user).put("r", rating).put("t", text).put("ts", ts).put("v", verified)
fun reviewOf(o: JSONObject) = Review(o.getString("id"), o.getInt("p"), o.getString("u"), o.getInt("r"), o.getString("t"), "", o.getLong("ts"), true, o.optBoolean("v"))
fun rateWord(r: Int) = when (r) {
    1 -> t("Poor", "খারাপ"); 2 -> t("Fair", "মোটামুটি"); 3 -> t("Good", "ভালো"); 4 -> t("Very good", "খুব ভালো"); 5 -> t("Excellent", "চমৎকার"); else -> ""
}

val SAMPLE_COUPONS = listOf(
    Coupon("NCLOTHES10", "pct", 10, 1000, "10% off on orders above ৳1000", "১০০০ টাকার উপরে অর্ডারে ১০% ছাড়"),
    Coupon("WELCOME100", "flat", 100, 1500, "৳100 off on orders above ৳1500", "১৫০০ টাকার উপরে অর্ডারে ১০০ টাকা ছাড়"),
    Coupon("FREESHIP", "ship", 0, 2000, "Free delivery above ৳2000", "২০০০ টাকার উপরে ডেলিভারি ফ্রি"))

// ---- JSON helpers (local storage) ----
fun Order.toJson(): JSONObject = JSONObject().put("id", id).put("ts", ts).put("sub", sub).put("disc", disc).put("fee", fee).put("total", total)
    .put("name", name).put("phone", phone).put("addr", addr).put("pay", pay).put("trx", trx).put("status", status).put("paid", paid).put("coupon", coupon)
    .put("items", JSONArray(items.map { JSONObject().put("p", it.pid).put("s", it.size).put("c", it.color).put("q", it.qty).put("pr", it.price) }))
fun orderOf(o: JSONObject): Order {
    val a = o.getJSONArray("items")
    return Order(o.getString("id"), o.getLong("ts"), (0 until a.length()).map { a.getJSONObject(it).let { j -> Item(j.getInt("p"), j.getString("s"), j.getString("c"), j.getInt("q"), j.getInt("pr")) } },
        o.getInt("sub"), o.getInt("disc"), o.getInt("fee"), o.getInt("total"), o.getString("name"), o.getString("phone"), o.getString("addr"),
        o.getString("pay"), o.getString("trx"), o.getInt("status"), o.optBoolean("paid"), o.optString("coupon"))
}
fun Addr.toJson(): JSONObject = JSONObject().put("id", id).put("l", label).put("n", name).put("p", phone).put("d", district).put("a", area).put("x", line)
fun addrOf(o: JSONObject) = Addr(o.getString("id"), o.getString("l"), o.getString("n"), o.getString("p"), o.getString("d"), o.getString("a"), o.getString("x"))
fun Notice.toJson(): JSONObject = JSONObject().put("id", id).put("en", en).put("bn", bn).put("be", bodyEn).put("bb", bodyBn).put("ts", ts).put("r", read)
fun noticeOf(o: JSONObject) = Notice(o.getString("id"), o.getString("en"), o.getString("bn"), o.getString("be"), o.getString("bb"), o.getLong("ts"), o.optBoolean("r"))
fun <T> JSONArray.mapObj(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }

fun validPhone(p: String) = Regex("^(\\+?88)?01[3-9]\\d{8}$").matches(p.trim())
