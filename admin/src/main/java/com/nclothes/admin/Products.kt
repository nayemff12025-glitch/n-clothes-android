package com.nclothes.admin

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*
import kotlinx.coroutines.delay

// 4. Edit and Delete Product (product list)
@Composable fun ProductList(a: AdminStore, add: () -> Unit, edit: (Int) -> Unit, sub: (String, Int) -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var q by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("") }
    var del by remember { mutableStateOf<AP?>(null) }
    LaunchedEffect(Unit) { delay(500); loading = false }
    val list = a.products.filter { (cat.isEmpty() || it.cat == cat) && (q.isBlank() || it.en.contains(q, true) || it.bn.contains(q)) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp, 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(t("Products", "পণ্য"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Btn(t("Add", "যোগ করুন"), Modifier.height(44.dp), add)
        }
        Field(q, { q = it }, t("Search products", "পণ্য খুঁজুন"), icon = Icons.Default.Search, m = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(16.dp, 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(t("All", "সব"), cat.isEmpty()) { cat = "" }; a.cats.forEach { c -> Chip(if (L.bn) c.second else c.first, cat == c.first) { cat = c.first } } }
        when {
            loading -> Loading()
            list.isEmpty() -> Empty("👕", "No products found.", "কোনো পণ্য পাওয়া যায়নি।", t("Add product", "পণ্য যোগ করুন"), add)
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEach { p ->
                    NCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProdPic(p, 64)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(if (L.bn) p.bn else p.en, color = Tx, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Row(verticalAlignment = Alignment.CenterVertically) { Text(tk(p.price), color = Gold, fontWeight = FontWeight.Bold)
                                    if (p.old > 0) Text(" −${(p.old - p.price) * 100 / p.old}%", color = Ok, fontSize = 12.sp) }
                                Text(t("Stock", "স্টক") + ": ${p.totalStock}", color = if (p.totalStock == 0) Bad else if (p.low) Warn else Tx2, fontSize = 12.sp)
                            }
                            IconButton({ edit(p.id) }) { Icon(Icons.Default.Edit, t("Edit", "এডিট"), tint = Gold) }
                            IconButton({ del = p }) { Icon(Icons.Default.Delete, t("Delete", "মুছুন"), tint = Tx2) }
                        }
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Chip(t("Photos", "ছবি"), false) { sub("pimg", p.id) }; Chip(t("Price", "দাম"), false) { sub("pprice", p.id) }; Chip(t("Stock", "স্টক"), false) { sub("pstock", p.id) }
                            Text(t("Visible", "দৃশ্যমান"), color = Tx2, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp)); Sw(p.active) { a.saveProduct(p.copy(active = it)) }
                        }
                    }
                }
            }
        }
    }
    del?.let { p -> Ask(t("Delete product?", "পণ্য মুছবেন?"), if (L.bn) p.bn else p.en, t("Delete", "মুছুন"), t("Cancel", "বাতিল"), { a.deleteProduct(p); del = null }, { del = null }) }
}

// 3. Add Product / Edit Product (includes images, price and stock sections)
@Composable fun ProductForm(a: AdminStore, id: Int, back: () -> Unit) {
    val old = a.products.firstOrNull { it.id == id }
    var en by remember { mutableStateOf(old?.en ?: "") }; var bn by remember { mutableStateOf(old?.bn ?: "") }
    var cat by remember { mutableStateOf(old?.cat ?: a.cats.firstOrNull()?.first ?: "") }
    var desc by remember { mutableStateOf(old?.desc ?: "") }
    var reg by remember { mutableStateOf(old?.let { if (it.old > 0) it.old else it.price }?.toString() ?: "") }
    var pct by remember { mutableStateOf(old?.let { if (it.old > 0) ((it.old - it.price) * 100 / it.old).toString() else "0" } ?: "0") }
    var sizes by remember { mutableStateOf(old?.sizes ?: listOf("M", "L")) }; var colors by remember { mutableStateOf(old?.colors ?: listOf("Black")) }
    var stock by remember { mutableStateOf(old?.stock ?: emptyMap()) }; var imgs by remember { mutableStateOf(old?.images ?: emptyList()) }
    var tried by remember { mutableStateOf(false) }; var saved by remember { mutableStateOf(false) }
    val d = pct.toIntOrNull() ?: 0; val r = reg.toIntOrNull() ?: 0
    val ok = en.trim().length >= 2 && bn.trim().length >= 2 && cat.isNotEmpty() && r > 0 && d in 0..90 && sizes.isNotEmpty() && colors.isNotEmpty()
    Page(if (old == null) t("Add Product", "পণ্য যোগ করুন") else t("Edit Product", "পণ্য এডিট"), back, bottom = {
        if (tried && !ok) Banner(t("Please fix the highlighted fields.", "চিহ্নিত ঘরগুলো ঠিক করুন।"), false, Modifier.padding(bottom = 8.dp))
        Btn(t("Save product", "পণ্য সেভ করুন"), Modifier.fillMaxWidth()) {
            tried = true
            if (ok) { a.saveProduct(AP(old?.id ?: a.nextId(), en.trim(), bn.trim(), cat, r * (100 - d) / 100, if (d > 0) r else 0, desc.trim(), colors, sizes, stock, imgs, old?.active ?: true)); saved = true; back() }
        }
    }) {
        H2(t("Basic details", "মূল তথ্য"))
        Field(en, { en = it }, t("Name (English)", "নাম (ইংরেজি)"), if (tried && en.trim().length < 2) t("Enter a name", "নাম লিখুন") else null)
        Field(bn, { bn = it }, t("Name (Bangla)", "নাম (বাংলা)"), if (tried && bn.trim().length < 2) t("Enter a name", "নাম লিখুন") else null)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { a.cats.forEach { c -> Chip(if (L.bn) c.second else c.first, cat == c.first) { cat = c.first } } }
        if (a.cats.isEmpty()) Banner(t("Add a category first.", "আগে একটি ক্যাটাগরি যোগ করুন।"), false)
        Field(desc, { desc = it }, t("Description", "বিবরণ"), lines = 3)
        H2(t("Photos", "ছবি")); ImagesSection(imgs) { imgs = it }
        H2(t("Price and discount", "দাম ও ছাড়")); PriceSection(reg, pct, { reg = it }, { pct = it }, tried)
        H2(t("Sizes, colors and stock", "সাইজ, রঙ ও স্টক")); StockSection(sizes, colors, stock, { sizes = it }, { colors = it }, { stock = it }, tried)
        Spacer(Modifier.height(16.dp))
    }
}

// 5/6/7 as single-purpose screens (opened from the product list)
@Composable fun ProductSub(a: AdminStore, kind: String, id: Int, back: () -> Unit) {
    val p = a.products.firstOrNull { it.id == id }
    if (p == null) { Column { Head(t("Product", "পণ্য"), back); ErrorBox(t("Product not found.", "পণ্য পাওয়া যায়নি।"), back) }; return }
    var imgs by remember { mutableStateOf(p.images) }
    var reg by remember { mutableStateOf((if (p.old > 0) p.old else p.price).toString()) }
    var pct by remember { mutableStateOf(if (p.old > 0) ((p.old - p.price) * 100 / p.old).toString() else "0") }
    var sizes by remember { mutableStateOf(p.sizes) }; var colors by remember { mutableStateOf(p.colors) }; var stock by remember { mutableStateOf(p.stock) }
    var tried by remember { mutableStateOf(false) }; var saved by remember { mutableStateOf(false) }
    val r = reg.toIntOrNull() ?: 0; val d = pct.toIntOrNull() ?: 0
    val title = when (kind) { "pimg" -> t("Product Photos", "পণ্যের ছবি"); "pprice" -> t("Price and Discount", "দাম ও ছাড়"); else -> t("Stock, Size, Color", "স্টক, সাইজ, রঙ") }
    Page(title, back, bottom = {
        Btn(t("Save", "সেভ করুন"), Modifier.fillMaxWidth()) {
            tried = true
            when (kind) {
                "pimg" -> { a.saveProduct(p.copy(images = imgs)); saved = true }
                "pprice" -> if (r > 0 && d in 0..90) { a.saveProduct(p.copy(price = r * (100 - d) / 100, old = if (d > 0) r else 0)); saved = true }
                else -> if (sizes.isNotEmpty() && colors.isNotEmpty()) { a.saveProduct(p.copy(sizes = sizes, colors = colors, stock = stock)); saved = true }
            }
        }
    }) {
        Text(if (L.bn) p.bn else p.en, color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.padding(vertical = 10.dp))
        if (saved) Banner(t("Saved.", "সেভ হয়েছে।"), true, Modifier.padding(bottom = 8.dp))
        when (kind) {
            "pimg" -> ImagesSection(imgs) { imgs = it; saved = false }
            "pprice" -> PriceSection(reg, pct, { reg = it; saved = false }, { pct = it; saved = false }, tried)
            else -> StockSection(sizes, colors, stock, { sizes = it; saved = false }, { colors = it; saved = false }, { stock = it; saved = false }, tried)
        }
        Spacer(Modifier.height(16.dp))
    }
}
