package com.nclothes.app

import com.nclothes.core.*

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable fun Countdown(): String {
    var sec by remember { mutableIntStateOf(6 * 3600) }
    LaunchedEffect(Unit) { while (sec > 0) { delay(1000); sec-- } }
    return "%02d:%02d:%02d".format(sec / 3600, sec % 3600 / 60, sec % 60)
}

@Composable fun Home(s: Store, open: (Int) -> Unit, all: (String) -> Unit, cats: () -> Unit, search: () -> Unit) {
    val banners = listOf(
        Triple(t("Up to 30% OFF", "৩০% পর্যন্ত ছাড়"), t("Flash Sale today", "আজই ফ্ল্যাশ সেল"), "flash"),
        Triple(t("New Collection", "নতুন কালেকশন"), t("Fresh styles just landed", "নতুন স্টাইল এসেছে"), "new"),
        Triple(t("Best Sellers", "বেস্ট সেলার"), t("What everyone is wearing", "সবাই যা পরছে"), "best"))
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { Column {
            Row(Modifier.fillMaxWidth().padding(16.dp, 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.logo), null, Modifier.size(44.dp).clip(CircleShape))
                    Text("N CLOTHES", color = Gold2, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 2.sp, modifier = Modifier.padding(start = 10.dp))
                }
                LangChip(s)
            }
            Row(Modifier.fillMaxWidth().padding(16.dp, 4.dp).clip(RoundedCornerShape(14.dp)).background(CardC).border(1.dp, Gold.copy(.35f), RoundedCornerShape(14.dp))
                .clickable(onClick = search).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, null, tint = Gold); Text(t("Search clothes", "পোশাক খুঁজুন"), color = Tx2, modifier = Modifier.padding(start = 10.dp))
            }
        } }
        item {
            val pg = rememberPagerState { 3 }
            LaunchedEffect(Unit) { while (true) { delay(4000); pg.animateScrollToPage((pg.currentPage + 1) % 3) } }
            HorizontalPager(pg, Modifier.fillMaxWidth().padding(top = 12.dp), contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 12.dp) { i ->
                val b = banners[i]
                Column(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF3A2F18), Color(0xFF0C0C0C)))).border(1.dp, Gold.copy(.4f), RoundedCornerShape(20.dp))
                    .clickable { all(b.third) }.padding(20.dp), Arrangement.Center) {
                    Text(b.first, color = GoldBright, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                    Text(b.second, color = TxOnDark, modifier = Modifier.padding(vertical = 6.dp))
                    Text(t("Shop now", "এখনই কিনুন"), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(GoldBright).padding(14.dp, 6.dp))
                }
            }
        }
        item { Column {
            Row(Modifier.fillMaxWidth().padding(20.dp, 18.dp, 20.dp, 8.dp), Arrangement.SpaceBetween) {
                Text(t("Categories", "ক্যাটাগরি"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(t("See all", "সব দেখুন"), color = Gold, modifier = Modifier.clickable(onClick = cats))
            }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(CATS) { c ->
                    Column(Modifier.clickable { all(c.first) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(64.dp).clip(CircleShape).background(CardC).border(1.dp, Gold.copy(.5f), CircleShape), Alignment.Center) { Text(CAT_ICON[c.first]!!, fontSize = 26.sp) }
                        Text(if (L.bn) c.second else c.first, color = Tx, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        } }
        item { Sec(t("New Arrivals", "নতুন কালেকশন"), "new", listFor("new"), s, open, all) }
        item {
            Column(Modifier.padding(top = 18.dp).fillMaxWidth().background(CardC).padding(bottom = 12.dp)) {
                Row(Modifier.padding(20.dp, 14.dp, 20.dp, 0.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("Flash Sale", "ফ্ল্যাশ সেল"), color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(Countdown(), color = OnGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp).clip(RoundedCornerShape(8.dp)).background(Gold).padding(8.dp, 3.dp))
                }
                Sec("", "flash", listFor("flash"), s, open, all)
            }
        }
        item { Sec(t("Best Sellers", "বেস্ট সেলার"), "best", listFor("best"), s, open, all) }
        item { Sec(t("Trending", "ট্রেন্ডিং"), "trending", listFor("trending"), s, open, all) }
        item { Sec(t("Special Offers", "বিশেষ অফার"), "offers", listFor("offers"), s, open, all) }
        item { Sec(t("Recommended for you", "আপনার জন্য"), "rec", listFor("rec"), s, open, all) }
    }
}

@Composable fun Grid(l: List<P>, s: Store, open: (Int) -> Unit) =
    LazyVerticalGrid(GridCells.Adaptive(155.dp), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(l) { PCard(it, s, Modifier.fillMaxWidth(), open) }
    }

@Composable fun Search(s: Store, open: (Int) -> Unit, cat: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    val k = q.trim()
    val l = if (k.isEmpty()) emptyList() else PRODUCTS.filter { it.n.contains(k, true) || it.bn.contains(k) || it.c.contains(k, true) }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth().padding(16.dp, 12.dp), singleLine = true, shape = RoundedCornerShape(14.dp), colors = tfc(),
            placeholder = { Text(t("Search clothes", "পোশাক খুঁজুন")) }, leadingIcon = { Icon(Icons.Default.Search, null) })
        if (k.isEmpty()) {
            Text(t("Popular searches", "জনপ্রিয় সার্চ"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(20.dp, 8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Hoodie", "Polo", "Jacket", "Jeans", "Tee")) { w -> Chip(w, false) { q = w } }
            }
            Text(t("Browse by category", "ক্যাটাগরি অনুযায়ী দেখুন"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CATS) { c -> Chip(CAT_ICON[c.first] + " " + (if (L.bn) c.second else c.first), false) { cat(c.first) } }
            }
        } else if (l.isEmpty()) Empty("🔍", "No products found. Try another word.", "কোনো পণ্য পাওয়া যায়নি। অন্য শব্দ লিখুন।")
        else Grid(l, s, open)
    }
}

@Composable fun Cats(back: () -> Unit, cat: (String) -> Unit) = Column(Modifier.fillMaxSize()) {
    Head(t("Categories", "ক্যাটাগরি"), back)
    LazyVerticalGrid(GridCells.Adaptive(150.dp), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(CATS) { c ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CardC).border(1.dp, Gold.copy(.3f), RoundedCornerShape(16.dp))
                .clickable { cat(c.first) }.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(CAT_ICON[c.first]!!, fontSize = 36.sp)
                Text(if (L.bn) c.second else c.first, color = Tx, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Text("${listFor(c.first).size} " + t("items", "টি পণ্য"), color = Tx2, fontSize = 12.sp)
            }
        }
    }
}

@Composable fun Listing(s: Store, key: String, back: () -> Unit, open: (Int) -> Unit) {
    var so by remember { mutableIntStateOf(0) }
    val base = listFor(key)
    val l = when (so) { 1 -> base.sortedBy { it.p }; 2 -> base.sortedByDescending { it.p }; else -> base }
    Column(Modifier.fillMaxSize()) {
        Head(titleFor(key), back)
        Row(Modifier.fillMaxWidth().padding(16.dp, 0.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("${l.size} " + t("items", "টি পণ্য"), color = Tx2)
            Chip(t("Sort: ", "সাজান: ") + listOf(t("Default", "ডিফল্ট"), t("Price low-high", "দাম কম-বেশি"), t("Price high-low", "দাম বেশি-কম"))[so], false) { so = (so + 1) % 3 }
        }
        if (l.isEmpty()) Empty("👕", "Nothing here yet.", "এখানে এখনো কিছু নেই।") else Grid(l, s, open)
    }
}

@Composable fun Wish(s: Store, open: (Int) -> Unit, shop: () -> Unit) = Column(Modifier.fillMaxSize()) {
    Text(t("Wishlist", "পছন্দের তালিকা") + if (s.wish.isNotEmpty()) " (${s.wish.size})" else "", color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 28.sp, modifier = Modifier.padding(16.dp, 12.dp))
    val l = s.wish.toList().map { pr(it) }
    if (l.isEmpty()) Empty("♡", "Tap the heart on any product to save it here.", "যেকোনো পণ্যের হার্টে ট্যাপ করে এখানে সেভ করুন।", t("Start shopping", "কেনাকাটা শুরু করুন"), shop)
    else Grid(l, s, open)
}

@Composable fun Detail(s: Store, p: P, back: () -> Unit, reviews: () -> Unit) {
    var sz by remember { mutableStateOf("M") }; var col by remember { mutableStateOf(p.cols[0]) }
    var qty by remember { mutableIntStateOf(1) }; var added by remember { mutableStateOf(false) }
    val pg = rememberPagerState { 3 }
    val w = p.id in s.wish
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            IconButton(back) { Icon(Icons.Default.ArrowBack, t("Back", "পেছনে"), tint = Gold) }
            IconButton({ s.toggleWish(p.id) }) { Icon(if (w) Icons.Default.Favorite else Icons.Default.FavoriteBorder, t("Wishlist", "উইশলিস্ট"), tint = Gold) }
        }
        HorizontalPager(pg, Modifier.fillMaxWidth().aspectRatio(1f).padding(horizontal = 16.dp).clip(RoundedCornerShape(20.dp))) { i ->
            Tile(p.copy(cols = listOf(col)), i, Modifier.fillMaxSize(), 96)
        }
        Row(Modifier.align(Alignment.CenterHorizontally).padding(10.dp)) {
            repeat(3) { Box(Modifier.padding(3.dp).size(8.dp).clip(CircleShape).background(if (pg.currentPage == it) Gold else Tx2)) }
        }
        Column(Modifier.padding(20.dp, 0.dp, 20.dp, 24.dp)) {
            Text(pn(p), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 30.sp)
            val (avg, n) = s.ratingOf(p.id)
            Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = reviews).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Stars(avg, 18.dp)
                Text(f1(avg), color = Gold2, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                Text("  (" + n + " " + t(if (n == 1) "review" else "reviews", "টি রিভিউ") + ")", color = Tx2, fontSize = 13.sp)
                Icon(Icons.Default.KeyboardArrowRight, null, tint = Tx2)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tk(p.p), color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (p.old > 0) {
                    Text(tk(p.old), color = Tx2, textDecoration = TextDecoration.LineThrough, modifier = Modifier.padding(start = 8.dp))
                    Text("-${(p.old - p.p) * 100 / p.old}%", color = OnGold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(8.dp)).background(Gold).padding(6.dp, 2.dp))
                }
            }
            Text(descOf(p), color = Tx2, modifier = Modifier.padding(top = 10.dp))
            Text(t("Color", "রং") + ": " + colName(col), color = Tx2, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                p.cols.forEach { c ->
                    Box(Modifier.size(38.dp).clip(CircleShape).background(Color(CL[c]!!.first)).border(if (c == col) 3.dp else 1.dp, if (c == col) Gold else Tx2, CircleShape)
                        .clickable { col = c; added = false })
                }
            }
            Text(t("Size", "সাইজ"), color = Tx2, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { SIZES.forEach { z -> Chip(z, z == sz) { sz = z; added = false } } }
            Text(t("Quantity", "পরিমাণ"), color = Tx2, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Round("−") { if (qty > 1) { qty--; added = false } }
                Text("$qty", color = Tx, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 18.dp))
                Round("+") { if (qty < 10) { qty++; added = false } }
            }
            Spacer(Modifier.height(24.dp))
            Btn(if (added) t("Added to cart ✓", "কার্টে যোগ হয়েছে ✓") else t("Add to Cart", "কার্টে যোগ করুন"), Modifier.fillMaxWidth()) { s.add(p.id, "$sz/$col", qty); added = true }
            H2(t("Ratings & Reviews", "রেটিং ও রিভিউ"))
            s.reviewsOf(p.id).take(2).forEach { ReviewCard(it) }
            OutlinedButton(reviews, Modifier.fillMaxWidth().padding(top = 6.dp).height(48.dp), shape = RoundedCornerShape(14.dp)) {
                Text(t("See all reviews and rate this product", "সব রিভিউ দেখুন ও রেটিং দিন"), color = Gold) }
        }
    }
}

@Composable fun Cart(s: Store, shop: () -> Unit, checkout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(t("Your Cart", "আপনার কার্ট"), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 28.sp, modifier = Modifier.padding(bottom = 12.dp))
        if (s.cart.isEmpty()) Empty("🛍️", "Your cart is empty.", "কার্ট খালি আছে।", t("Start shopping", "কেনাকাটা শুরু করুন"), shop)
        else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(s.cart.toList()) { i, x ->
                    val p = pr(x.first)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CardC).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Tile(p.copy(cols = listOf(x.second.substringAfter("/"))), 0, Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)), 24)
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(pn(p), color = Tx, fontWeight = FontWeight.SemiBold)
                            Text(varLabel(x.second) + " • " + tk(p.p), color = Tx2, fontSize = 13.sp)
                        }
                        Round("−") { s.change(i, -1) }
                        Text("${x.third}", color = Tx, modifier = Modifier.padding(horizontal = 8.dp))
                        Round("+") { s.change(i, 1) }
                        IconButton({ s.remove(i) }) { Icon(Icons.Default.Delete, t("Remove", "মুছুন"), tint = Tx2) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), Arrangement.SpaceBetween) {
                Text(t("Total", "মোট"), color = Tx, fontSize = 18.sp); Text(tk(s.total), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Text(t("Delivery charge and coupons are added at checkout.", "ডেলিভারি চার্জ ও কুপন চেকআউটে যোগ হবে।"), color = Tx2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            Btn(if (s.loggedIn) t("Checkout", "চেকআউট") else t("Log in to checkout", "চেকআউটের জন্য লগইন করুন"), Modifier.fillMaxWidth(), checkout)
        }
    }
}
