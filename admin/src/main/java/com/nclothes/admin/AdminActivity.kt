package com.nclothes.admin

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.nclothes.core.*

class AdminActivity : ComponentActivity() {
    private val store = AdminStore()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // theme choice is the only thing this app saves on the phone (all other admin data is in memory)
        val sp = getSharedPreferences("nclothes_admin", 0)
        Thm.sys = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        Thm.mode = sp.getInt("theme", 2)
        store.themeSaver = { sp.edit().putInt("theme", it).apply() }
        setContent {
            NTheme {
                Box(Modifier.fillMaxSize().background(Bg).statusBarsPadding()) { if (store.loggedIn) AdminApp(store) else AdminLogin(store) }
            }
        }
    }
}

@Composable fun AdminApp(a: AdminStore) {
    val st = rememberSaveable(saver = listSaver<SnapshotStateList<String>, String>(save = { it.toList() }, restore = { l -> mutableStateListOf<String>().apply { addAll(l) } })) { mutableStateListOf("dash") }
    fun go(r: String) { st.add(r) }
    fun back() { if (st.size > 1) st.removeAt(st.lastIndex) }
    fun tab(r: String) { st.clear(); st.add(r) }
    val cur = st.last()
    BackHandler(st.size > 1) { back() }
    BackHandler(st.size == 1 && cur != "dash") { tab("dash") }   // back from another tab goes to the dashboard first
    val tabs = listOf("dash", "products", "orders", "custs", "more")
    Scaffold(containerColor = Bg, bottomBar = {
        if (cur in tabs) NavigationBar(containerColor = CardC) {
            listOf(Triple("dash", t("Home", "হোম"), Icons.Default.Home), Triple("products", t("Products", "পণ্য"), Icons.Default.ShoppingCart), Triple("orders", t("Orders", "অর্ডার"), Icons.Default.List),
                Triple("custs", t("Customers", "গ্রাহক"), Icons.Default.Person), Triple("more", t("More", "আরও"), Icons.Default.Menu)).forEach { (r, l, ic) ->
                NavigationBarItem(cur == r, { tab(r) }, { Icon(ic, l) }, label = { Text(l, maxLines = 1, fontSize = 11.sp) }, colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OnGold, selectedTextColor = Gold, indicatorColor = Gold, unselectedIconColor = Tx2, unselectedTextColor = Tx2))
            }
        }
    }) { pad ->
        Box(Modifier.padding(pad).consumeWindowInsets(pad).fillMaxSize()) {
            when {
                cur == "dash" -> Dashboard(a) { if (it in tabs) tab(it) else go(it) }
                cur == "products" -> ProductList(a, { go("pform:0") }, { go("pform:$it") }) { k, id -> go("$k:$id") }
                cur.startsWith("pform:") -> ProductForm(a, cur.removePrefix("pform:").toInt()) { back() }
                cur.startsWith("pimg:") || cur.startsWith("pprice:") || cur.startsWith("pstock:") -> ProductSub(a, cur.substringBefore(":"), cur.substringAfter(":").toInt()) { back() }
                cur == "orders" -> OrderList(a) { go("order:$it") }
                cur.startsWith("order:") -> AdminOrder(a, cur.removePrefix("order:")) { back() }
                cur == "custs" -> Customers(a)
                cur == "more" -> More { go(it) }
                cur == "cats" -> Categories(a) { back() }
                cur == "coupons" -> CouponAdmin(a) { back() }
                cur == "promo" -> PromoScreen(a) { back() }
                cur == "reports" -> Reports(a) { back() }
                cur == "notifs" -> NotifAdmin(a) { back() }
                cur == "settings" -> AdminSettings(a, { back() }) { a.loggedIn = false }
            }
        }
    }
}
