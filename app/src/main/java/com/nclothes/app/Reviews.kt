package com.nclothes.app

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nclothes.core.*

// One review card. `onDelete` is shown only for the customer's own review.
@Composable fun ReviewCard(r: Review, onDelete: (() -> Unit)? = null) {
    NCard(Modifier.padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(r.user, color = Tx, fontWeight = FontWeight.SemiBold)
                Text(fmtDate(r.ts).substringBefore(","), color = Tx2, fontSize = 12.sp)
            }
            if (r.mine) Pill(t("Your review", "আপনার রিভিউ"), Gold)
            if (onDelete != null) IconButton(onDelete) { Icon(Icons.Default.Delete, t("Delete", "মুছুন"), tint = Tx2) }
        }
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Stars(r.rating.toDouble(), 16.dp)
            Text(rateWord(r.rating), color = Tx2, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
            if (r.verified) { Spacer(Modifier.width(8.dp)); Pill(t("Verified purchase", "যাচাইকৃত ক্রেতা"), Ok) }
        }
        Text(r.body(), color = Tx, modifier = Modifier.padding(top = 8.dp))
    }
}

// Ratings and reviews for one product: summary, filter, sort, list.
@Composable fun ReviewsScreen(s: Store, pid: Int, back: () -> Unit, write: () -> Unit, login: () -> Unit) {
    val p = pr(pid)
    val all = s.reviewsOf(pid)
    var f by remember { mutableIntStateOf(0) }    // 0 = all, 1..5 = only that many stars
    var so by remember { mutableIntStateOf(0) }   // 0 newest, 1 highest, 2 lowest
    var del by remember { mutableStateOf(false) }
    val (avg, n) = s.ratingOf(pid)
    val mine = s.myReview(pid)
    val shown = all.filter { f == 0 || it.rating == f }.let { l ->
        when (so) { 1 -> l.sortedByDescending { it.rating }; 2 -> l.sortedBy { it.rating }; else -> l }
    }
    Page(t("Ratings & Reviews", "রেটিং ও রিভিউ"), back, bottom = {
        Btn(when { !s.loggedIn -> t("Log in to write a review", "রিভিউ লিখতে লগইন করুন"); mine != null -> t("Edit your review", "রিভিউ এডিট করুন"); else -> t("Write a review", "রিভিউ লিখুন") },
            Modifier.fillMaxWidth()) { if (s.loggedIn) write() else login() }
    }) {
        Row(Modifier.padding(top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Tile(p, 0, Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)), 20)
            Text(pn(p), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(start = 12.dp))
        }
        NCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 18.dp)) {
                    Text(f1(avg), color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 44.sp)
                    Stars(avg, 16.dp)
                    Text("$n " + t(if (n == 1) "review" else "reviews", "টি রিভিউ"), color = Tx2, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Column(Modifier.weight(1f)) {
                    (5 downTo 1).forEach { star ->
                        val c = all.count { it.rating == star }
                        val frac = if (all.isEmpty()) 0f else c.toFloat() / all.size
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("$star", color = Tx2, fontSize = 12.sp, modifier = Modifier.width(14.dp))
                            Box(Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Tx2.copy(.25f))) {
                                Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(Gold))
                            }
                            Text("$c", color = Tx2, fontSize = 12.sp, modifier = Modifier.width(28.dp).padding(start = 6.dp))
                        }
                    }
                }
            }
        }
        Note(t("Sample reviews are shown for the demo. Reviews you write are saved on this phone only.", "ডেমোর জন্য নমুনা রিভিউ দেখানো হচ্ছে। আপনার লেখা রিভিউ শুধু এই ফোনে সেভ থাকে।"), Modifier.padding(top = 10.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(t("All", "সব"), f == 0) { f = 0 }
            (5 downTo 1).forEach { star -> Chip("$star ★", f == star) { f = star } }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("${shown.size} " + t("reviews", "টি রিভিউ"), color = Tx2)
            Chip(t("Sort: ", "সাজান: ") + listOf(t("Newest", "নতুন আগে"), t("Highest", "সর্বোচ্চ রেটিং"), t("Lowest", "সর্বনিম্ন রেটিং"))[so], false) { so = (so + 1) % 3 }
        }
        if (shown.isEmpty()) Box(Modifier.height(240.dp)) { Empty("⭐", "No reviews match this filter.", "এই ফিল্টারে কোনো রিভিউ নেই।") }
        shown.forEach { r -> ReviewCard(r, if (r.mine) ({ del = true }) else null) }
        Spacer(Modifier.height(12.dp))
    }
    if (del) Ask(t("Delete your review?", "রিভিউ মুছবেন?"), t("This cannot be undone.", "এটি আর ফেরানো যাবে না।"), t("Delete", "মুছুন"), t("Cancel", "বাতিল"),
        { s.deleteReview(pid); del = false }, { del = false })
}

// Write or edit the customer's review of a product (one review per product).
@Composable fun WriteReview(s: Store, pid: Int, back: () -> Unit) {
    val p = pr(pid)
    val old = s.myReview(pid)
    var r by remember { mutableIntStateOf(old?.rating ?: 0) }
    var txt by remember { mutableStateOf(old?.text ?: "") }
    var tried by remember { mutableStateOf(false) }
    if (!s.loggedIn) { Column { Head(t("Write a Review", "রিভিউ লিখুন"), back); ErrorBox(t("Please log in to write a review.", "রিভিউ লিখতে লগইন করুন।"), back) }; return }
    val eT = if (tried && txt.trim().length < 10) t("Write at least 10 characters", "কমপক্ষে ১০টি অক্ষর লিখুন") else null
    Page(if (old == null) t("Write a Review", "রিভিউ লিখুন") else t("Edit Review", "রিভিউ এডিট"), back, bottom = {
        Btn(if (old == null) t("Submit review", "রিভিউ জমা দিন") else t("Save changes", "পরিবর্তন সেভ করুন"), Modifier.fillMaxWidth()) {
            tried = true
            if (r in 1..5 && txt.trim().length >= 10) { s.saveReview(pid, r, txt.trim()); back() }
        }
    }) {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Tile(p, 0, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)), 22)
            Column(Modifier.padding(start = 12.dp)) {
                Text(pn(p), color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                if (s.delivered(pid)) Pill(t("Verified purchase", "যাচাইকৃত ক্রেতা"), Ok)
            }
        }
        H2(t("Your rating", "আপনার রেটিং"))
        StarPicker(r) { r = it }
        Text(if (r == 0) t("Tap a star", "একটি স্টারে ট্যাপ করুন") else rateWord(r), color = if (tried && r == 0) Bad else Tx2, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        H2(t("Your review", "আপনার রিভিউ"))
        Field(txt, { txt = it.take(500) }, t("What did you like or dislike?", "কী ভালো বা খারাপ লেগেছে?"), eT, lines = 5)
        Text("${txt.length}/500", color = Tx2, fontSize = 12.sp, modifier = Modifier.align(Alignment.End))
        Note(t("Your name and review will be shown on the product page of this phone.", "আপনার নাম ও রিভিউ এই ফোনের পণ্যের পাতায় দেখা যাবে।"), Modifier.padding(top = 10.dp))
        Spacer(Modifier.height(16.dp))
    }
}

// All reviews the customer wrote. Tap a card to open the product; edit or delete from here.
@Composable fun MyReviews(s: Store, back: () -> Unit, open: (Int) -> Unit, edit: (Int) -> Unit) {
    var del by remember { mutableStateOf<Review?>(null) }
    Page(t("My Reviews", "আমার রিভিউ"), back) {
        if (s.myReviews.isEmpty()) Box(Modifier.height(420.dp)) { Empty("⭐", "You have not written any review yet. Open a delivered order to rate its products.", "আপনি এখনো কোনো রিভিউ লেখেননি। পৌঁছে যাওয়া অর্ডার থেকে পণ্যে রেটিং দিন।") }
        s.myReviews.toList().forEach { r ->
            val p = pr(r.pid)
            Column(Modifier.padding(top = 8.dp)) {
                Text(pn(p), color = Gold, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { open(r.pid) }.padding(vertical = 4.dp))
                ReviewCard(r) { del = r }
                TextButton({ edit(r.pid) }) { Icon(Icons.Default.Edit, null, tint = Gold, modifier = Modifier.size(18.dp)); Text(t("Edit", "এডিট"), color = Gold, modifier = Modifier.padding(start = 6.dp)) }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    del?.let { r -> Ask(t("Delete your review?", "রিভিউ মুছবেন?"), pn(pr(r.pid)), t("Delete", "মুছুন"), t("Cancel", "বাতিল"), { s.deleteReview(r.pid); del = null }, { del = null }) }
}
