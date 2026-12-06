package com.nclothes.app

import com.nclothes.core.*

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

// asia-southeast1 রিজিয়নের Realtime Database URL এখানে বসাবে
// উদাহরণ: "https://YOUR-PROJECT-ID-default-rtdb.asia-southeast1.firebasedatabase.app"
private const val APP_DB_URL = "https://YOUR-PROJECT-ID-default-rtdb.asia-southeast1.firebasedatabase.app"

class MainActivity : ComponentActivity() {
    private val store by lazy { Store(applicationContext) }
    private var productsListener: ValueEventListener? = null
    private val productsRef by lazy {
        FirebaseDatabase.getInstance(APP_DB_URL).getReference("products")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Phone's own dark/light setting (used when the theme is "System"). The activity restarts when it changes.
        Thm.sys = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        val s = store   // create the store first so the saved theme is loaded before anything is drawn
        startProductsSync()
        setContent {
            NTheme {
                var splash by rememberSaveable { mutableStateOf(true) }
                when {
                    splash -> Splash { splash = false }
                    !s.seen -> Onboarding(s) { s.seen = true; s.save() }
                    else -> App(s)
                }
            }
        }
    }

    private fun startProductsSync() {
        if (productsListener != null) return
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val synced = mutableListOf<P>()
                for (child in snapshot.children) {
                    val item = child.getValue(P::class.java)
                    if (item != null) {
                        val validId = if (item.id != 0) item.id else child.key?.toIntOrNull() ?: 0
                        synced.add(item.copy(id = validId))
                    }
                }
                if (synced.isNotEmpty()) {
                    liveProducts.clear()
                    liveProducts.addAll(synced.sortedBy { it.id })
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // অনুমতি বা নেটওয়ার্ক সমস্যা হলে আগের লোকাল/সিন্ক করা ডেটাই বহাল থাকবে
            }
        }
        productsListener = listener
        productsRef.addValueEventListener(listener)
    }

    override fun onDestroy() {
        productsListener?.let { productsRef.removeEventListener(it) }
        productsListener = null
        super.onDestroy()
    }
}

@Composable fun App(s: Store) {
    val st = rememberSaveable(saver = listSaver<SnapshotStateList<String>, String>(save = { it.toList() }, restore = { l -> mutableStateListOf<String>().apply { addAll(l) } })) { mutableStateListOf("home") }
    var after by rememberSaveable { mutableStateOf("me") }
    fun go(r: String) { st.add(r) }
    fun back() { if (st.size > 1) st.removeAt(st.lastIndex) }
    fun tab(r: String) { st.clear(); st.add(r) }
    fun finish(id: String) { st.clear(); st.add("home"); st.add("done:$id") }
    val cur = st.last()
    BackHandler(st.size > 1) { back() }
    BackHandler(st.size == 1 && cur != "home") { tab("home") }   // back from another tab goes Home first
    val open: (Int) -> Unit = { go("d:$it") }
    val all: (String) -> Unit = { go("list:$it") }
    val tabs = listOf("home", "search", "wish", "cart", "me")
    Scaffold(containerColor = Bg, bottomBar = {
        if (cur in tabs) NavigationBar(containerColor = CardC) {
            listOf(Triple("home", t("Home", "হোম"), Icons.Default.Home), Triple("search", t("Search", "খুঁজুন"), Icons.Default.Search),
                Triple("wish", t("Wishlist", "পছন্দ"), Icons.Default.Favorite), Triple("cart", t("Cart", "কার্ট"), Icons.Default.ShoppingCart),
                Triple("me", t("Account", "অ্যাকাউন্ট"), Icons.Default.Person)).forEach { (r, l, ic) ->
                NavigationBarItem(cur == r, { tab(r) }, {
                    if (r == "cart" && s.count > 0) BadgedBox({ Badge { Text("${s.count}") } }) { Icon(ic, l) }
                    else if (r == "me" && s.unread > 0) BadgedBox({ Badge() }) { Icon(ic, l) } else Icon(ic, l)
                }, label = { Text(l, maxLines = 1, fontSize = 11.sp) }, colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OnGold, selectedTextColor = Gold, indicatorColor = Gold, unselectedIconColor = Tx2, unselectedTextColor = Tx2))
            }
        }
    }) { pad ->
        Box(Modifier.padding(pad).consumeWindowInsets(pad).fillMaxSize()) {
            when {
                cur == "home" -> Home(s, open, all, { go("cats") }, { tab("search") })
                cur == "search" -> Search(s, open, all)
                cur == "wish" -> Wish(s, open) { tab("home") }
                cur == "cart" -> Cart(s, { tab("home") }) { if (s.loggedIn) go("addr") else { after = "flow"; go("login") } }
                cur == "me" -> Account(s, { go(it) }) { after = "me"; go("login") }
                cur == "cats" -> Cats({ back() }, all)
                cur.startsWith("list:") -> Listing(s, cur.removePrefix("list:"), { back() }, open)
                cur.startsWith("d:") -> cur.removePrefix("d:").toInt().let { id -> Detail(s, pr(id), { back() }) { go("rvlist:$id") } }
                cur == "login" -> Login(s, { back() }, { go("register") }, { go("forgot") }) { back(); if (after == "flow") go("addr") }
                cur == "register" -> Register(s, { back() }) { back(); back(); if (after == "flow") go("addr") }
                cur == "forgot" -> Forgot { back() }
                cur == "addr" || cur == "addrmanage" -> AddressScreen(s, cur == "addrmanage", { back() }, { go("addrform:$it") }) { if (st.contains("checkout")) back() else go("checkout") }
                cur.startsWith("addrform:") -> AddressForm(s, cur.removePrefix("addrform:")) { back() }
                cur == "checkout" -> CheckoutScreen(s, { back() }, { go("addr") }, { go("coupon") }) { go("pay") }
                cur == "coupon" -> CouponScreen(s) { back() }
                cur == "pay" -> PaymentScreen(s, { back() }) { go(it) }
                cur == "bkash" || cur == "nagad" -> MobilePay(s, cur, { back() }, ::finish)
                cur == "cod" -> CodScreen(s, { back() }, ::finish)
                cur.startsWith("done:") -> cur.removePrefix("done:").let { id ->
                    ConfirmScreen(s, id, { tab("home") }, { st.clear(); st.add("me"); go("orders") }) { go("track:$id") } }
                cur == "orders" -> MyOrders(s, { back() }, { go("order:$it") }) { tab("home") }
                cur.startsWith("order:") -> cur.removePrefix("order:").let { id -> OrderDetails(s, id, { back() }, { go("track:$id") }) { go("rvwrite:$it") } }
                cur.startsWith("rvlist:") -> cur.removePrefix("rvlist:").toInt().let { id ->
                    ReviewsScreen(s, id, { back() }, { go("rvwrite:$id") }) { after = "me"; go("login") } }
                cur.startsWith("rvwrite:") -> WriteReview(s, cur.removePrefix("rvwrite:").toInt()) { back() }
                cur == "myrv" -> MyReviews(s, { back() }, { go("d:$it") }) { go("rvwrite:$it") }
                cur.startsWith("track:") -> TrackScreen(s, cur.removePrefix("track:")) { back() }
                cur == "notifs" -> NotifScreen(s) { back() }
                cur == "support" -> SupportScreen(s) { back() }
                cur == "editprofile" -> EditProfile(s) { back() }
                cur == "settings" -> SettingsScreen(s) { back() }
            }
        }
    }
}
