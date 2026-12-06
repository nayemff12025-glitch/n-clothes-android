package com.nclothes.core

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Theme: black + gold + white brand, in dark and light ----
// Dark  = black background, gold accents, off-white text (original look, default).
// Light = white/ivory background, deep gold accents, black text.
object Thm {
    var mode by mutableIntStateOf(2)   // 0 = follow phone, 1 = light, 2 = dark
    var sys = true                      // phone's own setting; each activity sets this at start
    val dark: Boolean get() = when (mode) { 0 -> sys; 1 -> false; else -> true }
}
val Bg: Color get() = if (Thm.dark) Color(0xFF080808) else Color(0xFFFAF7F0)
val CardC: Color get() = if (Thm.dark) Color(0xFF171512) else Color(0xFFFFFFFF)
val Gold: Color get() = if (Thm.dark) Color(0xFFD9B66F) else Color(0xFF8A650F)
val Gold2: Color get() = if (Thm.dark) Color(0xFFE8CC91) else Color(0xFF6B4E08)
val Tx: Color get() = if (Thm.dark) Color(0xFFF7F3EA) else Color(0xFF14110C)
val Tx2: Color get() = if (Thm.dark) Color(0xFFA9A49A) else Color(0xFF5E5A52)
val OnGold: Color get() = if (Thm.dark) Color.Black else Color.White   // text/icon on a gold fill
// Always-dark surfaces (banners, product tiles, logo) keep the bright gold in both themes.
val GoldBright = Color(0xFFD9B66F)
val TxOnDark = Color(0xFFF7F3EA)

@Composable fun NTheme(content: @Composable () -> Unit) {
    val dark = Thm.dark
    val cs = if (dark) darkColorScheme(primary = Gold, onPrimary = OnGold, secondary = Gold, onSecondary = OnGold, background = Bg, onBackground = Tx,
        surface = CardC, onSurface = Tx, surfaceVariant = CardC, onSurfaceVariant = Tx2, outline = Gold.copy(.6f))
    else lightColorScheme(primary = Gold, onPrimary = OnGold, secondary = Gold, onSecondary = OnGold, background = Bg, onBackground = Tx,
        surface = CardC, onSurface = Tx, surfaceVariant = CardC, onSurfaceVariant = Tx2, outline = Gold.copy(.6f))
    val act = LocalContext.current as? ComponentActivity
    DisposableEffect(dark) {
        val tr = android.graphics.Color.TRANSPARENT
        val st = if (dark) SystemBarStyle.dark(tr) else SystemBarStyle.light(tr, tr)
        act?.enableEdgeToEdge(st, st)
        onDispose { }
    }
    MaterialTheme(colorScheme = cs, content = content)
}

// ---- Language: t("English", "বাংলা") ----
object L { var bn by mutableStateOf(false) }
fun t(en: String, bn: String) = if (L.bn) bn else en

val H = FontFamily.Serif

// ---- Sample data (synced with Realtime Database via liveProducts) ----
val CL = mapOf("Black" to (0xFF1B1B1B to "কালো"), "White" to (0xFFEDEAE2 to "সাদা"), "Navy" to (0xFF1F2A44 to "নেভি"),
    "Olive" to (0xFF4B5130 to "অলিভ"), "Beige" to (0xFFC9B79C to "বেইজ"), "Maroon" to (0xFF5A1A24 to "মেরুন"))
val CATS = listOf("T-Shirt" to "টি-শার্ট", "Shirt" to "শার্ট", "Hoodie" to "হুডি", "Pant" to "প্যান্ট", "Jacket" to "জ্যাকেট")
val CAT_ICON = mapOf("T-Shirt" to "👕", "Shirt" to "👔", "Hoodie" to "🎽", "Pant" to "👖", "Jacket" to "🧥")
val SIZES = listOf("S", "M", "L", "XL", "XXL")

// tag letters: n = new, b = best seller, t = trending, f = flash sale. old = price before discount (0 = none)
data class P(
    val id: Int = 0,
    val n: String = "",
    val bn: String = "",
    val c: String = "",
    val p: Int = 0,
    val old: Int = 0,
    val tag: String = "",
    val cols: List<String> = emptyList(),
    val rate: Double = 0.0
)

val PRODUCTS = listOf(
    P(1, "Signature Tee", "সিগনেচার টি-শার্ট", "T-Shirt", 890, 1190, "nb", listOf("Black", "White", "Navy"), 4.7),
    P(2, "Gold Crest Tee", "গোল্ড ক্রেস্ট টি-শার্ট", "T-Shirt", 990, 1290, "nt", listOf("Black", "Beige"), 4.5),
    P(3, "Premium Polo", "প্রিমিয়াম পোলো", "Shirt", 1290, 1790, "bf", listOf("Navy", "Black", "White"), 4.6),
    P(4, "Linen Shirt", "লিনেন শার্ট", "Shirt", 1590, 0, "n", listOf("Beige", "White", "Olive"), 4.4),
    P(5, "Black Hoodie", "ব্ল্যাক হুডি", "Hoodie", 2190, 2990, "bt", listOf("Black", "Maroon"), 4.8),
    P(6, "Zip Hoodie", "জিপ হুডি", "Hoodie", 2490, 0, "nt", listOf("Olive", "Black", "Navy"), 4.6),
    P(7, "Slim Jeans", "স্লিম জিন্স", "Pant", 1890, 2490, "bf", listOf("Navy", "Black"), 4.5),
    P(8, "Chino Pant", "চিনো প্যান্ট", "Pant", 1690, 0, "", listOf("Beige", "Olive", "Navy"), 4.3),
    P(9, "Bomber Jacket", "বোম্বার জ্যাকেট", "Jacket", 3490, 4990, "btf", listOf("Black", "Olive"), 4.9),
    P(10, "Denim Jacket", "ডেনিম জ্যাকেট", "Jacket", 2990, 0, "nt", listOf("Navy", "Black"), 4.4),
    P(11, "Oxford Shirt", "অক্সফোর্ড শার্ট", "Shirt", 1390, 1890, "f", listOf("White", "Navy"), 4.5),
    P(12, "Graphic Tee", "গ্রাফিক টি-শার্ট", "T-Shirt", 790, 1090, "f", listOf("White", "Black"), 4.2)
)

val liveProducts = mutableStateListOf<P>().apply { addAll(PRODUCTS) }

fun pr(id: Int) = liveProducts.firstOrNull { it.id == id } ?: PRODUCTS.first { it.id == id }
fun pn(p: P) = if (L.bn) p.bn else p.n
fun cn(c: String) = if (L.bn) CATS.first { it.first == c }.second else c
fun tk(v: Int) = "৳$v"
fun f1(d: Double): String = "%.1f".format(java.util.Locale.US, d)
// "M/Black" -> "M · Black" (colour name follows the chosen language)
fun varLabel(v: String): String {
    val z = v.substringBefore("/"); val c = v.substringAfter("/", "")
    return if (c.isEmpty()) z else "$z · ${colName(c)}"
}
fun colName(c: String) = if (L.bn) CL[c]?.second ?: c else c
// Short product text per category. Sample copy written for the demo; replace with the shop's real descriptions.
fun descOf(p: P) = when (p.c) {
    "T-Shirt" -> t("Soft cotton tee with a clean cut. Easy to wear every day.", "নরম কটনের টি-শার্ট, পরিচ্ছন্ন কাট। প্রতিদিন পরার জন্য আরামদায়ক।")
    "Shirt" -> t("Neat shirt that works for office and casual days.", "অফিস ও ক্যাজুয়াল দুই ক্ষেত্রেই মানানসই সুন্দর শার্ট।")
    "Hoodie" -> t("Warm, heavy fabric with a relaxed fit for cool weather.", "শীতের জন্য ভারী ও গরম কাপড়ের হুডি, ঢিলেঢালা ফিট।")
    "Pant" -> t("Comfortable stretch fabric with a modern fit.", "আরামদায়ক স্ট্রেচ কাপড়ের আধুনিক ফিটের প্যান্ট।")
    else -> t("Layer-ready jacket with a sharp, premium finish.", "লেয়ারিংয়ের উপযোগী জ্যাকেট, প্রিমিয়াম ফিনিশ।")
}

fun listFor(key: String): List<P> {
    val src = if (liveProducts.isNotEmpty()) liveProducts else PRODUCTS
    return when (key) {
        "all" -> src; "new" -> src.filter { 'n' in it.tag }; "best" -> src.filter { 'b' in it.tag }
        "trending" -> src.filter { 't' in it.tag }; "flash" -> src.filter { 'f' in it.tag }
        "offers" -> src.filter { it.old > 0 }; "rec" -> src.filter { it.rate >= 4.5 }
        else -> src.filter { it.c == key }
    }
}
fun titleFor(key: String) = when (key) {
    "all" -> t("All Products", "সব পণ্য"); "new" -> t("New Arrivals", "নতুন কালেকশন"); "best" -> t("Best Sellers", "বেস্ট সেলার")
    "trending" -> t("Trending", "ট্রেন্ডিং"); "flash" -> t("Flash Sale", "ফ্ল্যাশ সেল"); "offers" -> t("Special Offers", "বিশেষ অফার")
    "rec" -> t("Recommended", "আপনার জন্য"); else -> cn(key)
}

// ---- Reusable components ----
@Composable fun Btn(txt: String, m: Modifier = Modifier, on: () -> Unit) =
    Button(on, m.height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(Gold, OnGold)) { Text(txt, fontWeight = FontWeight.Bold) }

@Composable fun Chip(txt: String, sel: Boolean, on: () -> Unit) =
    Text(txt, color = if (sel) OnGold else Tx, fontSize = 14.sp, modifier = Modifier.clip(RoundedCornerShape(50))
        .background(if (sel) Gold else CardC).clickable(onClick = on).padding(14.dp, 8.dp))

@Composable fun Round(txt: String, on: () -> Unit) =
    Text(txt, color = Gold, textAlign = TextAlign.Center, fontSize = 18.sp, modifier = Modifier.size(34.dp).border(1.dp, Gold, CircleShape)
        .clip(CircleShape).clickable(onClick = on).wrapContentSize())

@Composable fun tfc() = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = Gold.copy(.35f),
    focusedTextColor = Tx, unfocusedTextColor = Tx, cursorColor = Gold, focusedLabelColor = Gold, unfocusedLabelColor = Tx2,
    focusedPlaceholderColor = Tx2, unfocusedPlaceholderColor = Tx2, focusedLeadingIconColor = Gold, unfocusedLeadingIconColor = Tx2)


@Composable fun Head(title: String, back: () -> Unit) = Row(Modifier.fillMaxWidth().padding(4.dp, 4.dp, 16.dp, 4.dp), verticalAlignment = Alignment.CenterVertically) {
    IconButton(back) { Icon(Icons.Default.ArrowBack, t("Back", "পেছনে"), tint = Gold) }
    Text(title, color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 24.sp)
}

@Composable fun Empty(icon: String, en: String, bn: String, btn: String? = null, on: () -> Unit = {}) =
    Column(Modifier.fillMaxSize().padding(32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(icon, fontSize = 48.sp)
        Text(t(en, bn), color = Tx2, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 14.dp))
        if (btn != null) Btn(btn, Modifier.fillMaxWidth(), on)
    }

// Placeholder product picture: shaded in the product's first colour. Swap for real photos (Coil + Storage) later.
@Composable fun Tile(p: P, v: Int, m: Modifier, fs: Int = 56) {
    val col = Color(CL[p.cols[v % p.cols.size]]!!.first)
    val ink = if (col.luminance() > .5f) Color(0xFF1B1B1B) else GoldBright
    Box(m.background(Brush.verticalGradient(listOf(col, Color(0xFF0C0C0C)))), Alignment.Center) {
        Text("N", color = ink, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = fs.sp)
        if (fs > 40) Text(cn(p.c), color = ink.copy(.8f), fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp))
    }
}
