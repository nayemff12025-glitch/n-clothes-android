package com.nclothes.admin

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*

@Composable fun Thumb(uri: String, m: Modifier) {
    val ctx = LocalContext.current
    val bmp = remember(uri) { runCatching { ctx.contentResolver.openInputStream(Uri.parse(uri))!!.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 }) } }.getOrNull() }
    if (bmp != null) Image(bmp.asImageBitmap(), null, m, contentScale = ContentScale.Crop)
    else Box(m.background(CardC), Alignment.Center) { Icon(Icons.Default.Warning, null, tint = Bad) }
}

@Composable fun ProdPic(p: AP, size: Int) {
    val m = Modifier.size(size.dp).clip(RoundedCornerShape(12.dp))
    if (p.images.isNotEmpty()) Thumb(p.images[0], m) else Tile(p.asP(), 0, m, 22)
}

// 5. Upload Product Images (picks photos from the phone; they stay on the phone until Firebase Storage is added)
@Composable fun ImagesSection(images: List<String>, change: (List<String>) -> Unit) {
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { l -> change((images + l.map { it.toString() }).distinct().take(8)) }
    Text(t("Up to 8 photos. The first photo is the cover.", "সর্বোচ্চ ৮টি ছবি। প্রথম ছবিটি কভার।"), color = Tx2, fontSize = 13.sp)
    Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        images.forEachIndexed { i, u ->
            Box { Thumb(u, Modifier.size(96.dp).clip(RoundedCornerShape(14.dp)).border(if (i == 0) 2.dp else 0.dp, Gold, RoundedCornerShape(14.dp)))
                Icon(Icons.Default.Close, t("Remove", "সরান"), tint = Tx, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(26.dp).clip(RoundedCornerShape(50)).background(Bg.copy(.75f)).clickable { change(images - u) }.padding(4.dp)) }
        }
        if (images.size < 8) Column(Modifier.size(96.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, Gold, RoundedCornerShape(14.dp)).clickable { pick.launch("image/*") }, Arrangement.Center, Alignment.CenterHorizontally) {
            Icon(Icons.Default.Add, null, tint = Gold); Text(t("Add photo", "ছবি যোগ"), color = Gold, fontSize = 12.sp) }
    }
}

// 6. Price and Discount. Selling price = regular price minus discount percent.
@Composable fun PriceSection(reg: String, pct: String, setReg: (String) -> Unit, setPct: (String) -> Unit, tried: Boolean) {
    val r = reg.toIntOrNull() ?: 0; val d = pct.toIntOrNull() ?: 0
    Field(reg, { setReg(it.filter(Char::isDigit)) }, t("Regular price (৳)", "রেগুলার দাম (৳)"), if (tried && r <= 0) t("Enter a price above 0", "০-এর বেশি দাম দিন") else null, androidx.compose.ui.text.input.KeyboardType.Number)
    Field(pct, { setPct(it.filter(Char::isDigit)) }, t("Discount (%)", "ছাড় (%)"), if (tried && d !in 0..90) t("Discount must be 0–90", "ছাড় ০–৯০ হতে হবে") else null, androidx.compose.ui.text.input.KeyboardType.Number)
    NCard { KV(t("Selling price", "বিক্রয় মূল্য"), tk(r * (100 - d.coerceIn(0, 90)) / 100), bold = true); if (d > 0) KV(t("Customer saves", "গ্রাহকের সাশ্রয়"), tk(r - r * (100 - d) / 100), c = Ok) }
}

// 7. Stock, Size and Color
@Composable fun StockSection(sizes: List<String>, colors: List<String>, stock: Map<String, Int>, setSizes: (List<String>) -> Unit, setColors: (List<String>) -> Unit, setStock: (Map<String, Int>) -> Unit, tried: Boolean) {
    Text(t("Sizes", "সাইজ"), color = Tx2, modifier = Modifier.padding(top = 6.dp))
    Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SIZES.forEach { z -> Chip(z, z in sizes) { setSizes(if (z in sizes) sizes - z else SIZES.filter { it in sizes || it == z }) } } }
    Text(t("Colors", "রঙ"), color = Tx2)
    Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CL.keys.forEach { c -> Chip(if (L.bn) CL[c]!!.second else c, c in colors) { setColors(if (c in colors) colors - c else CL.keys.filter { it in colors || it == c }) } } }
    if (tried && (sizes.isEmpty() || colors.isEmpty())) Banner(t("Pick at least one size and one color.", "অন্তত একটি সাইজ ও একটি রঙ বাছুন।"), false)
    if (sizes.isNotEmpty() && colors.isNotEmpty()) {
        H2(t("Stock per variant", "ভ্যারিয়েন্ট অনুযায়ী স্টক"))
        NCard { sizes.forEach { z -> colors.forEach { c ->
            val q = stock["$z|$c"] ?: 0
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("$z · ${if (L.bn) CL[c]!!.second else c}", color = Tx, modifier = Modifier.weight(1f))
                if (q == 0) Pill(t("Out", "শেষ"), Bad) else if (q < 5) Pill(t("Low", "কম"), Warn)
                Spacer(Modifier.width(8.dp)); Stepper(q) { setStock(stock + ("$z|$c" to it)) }
            }
        } } }
    }
}
