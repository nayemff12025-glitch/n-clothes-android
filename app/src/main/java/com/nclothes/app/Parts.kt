package com.nclothes.app

import com.nclothes.core.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun LangChip(s: Store) = Chip(if (L.bn) "English" else "বাংলা", false) { s.toggleLang() }
@Composable fun PCard(p: P, s: Store, m: Modifier, open: (Int) -> Unit) {
    val sh = RoundedCornerShape(16.dp); val w = p.id in s.wish
    Column(m.clip(sh).background(CardC).border(1.dp, Gold.copy(.25f), sh).clickable { open(p.id) }) {
        Box {
            Tile(p, 0, Modifier.fillMaxWidth().aspectRatio(1f))
            if (p.old > 0) Text("-${(p.old - p.p) * 100 / p.old}%", color = OnGold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp).clip(RoundedCornerShape(8.dp)).background(Gold).padding(6.dp, 2.dp))
            Icon(if (w) Icons.Default.Favorite else Icons.Default.FavoriteBorder, t("Wishlist", "উইশলিস্ট"), tint = if (w) GoldBright else Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(34.dp).clip(CircleShape).background(Color(0x66000000))
                    .clickable { s.toggleWish(p.id) }.padding(7.dp))
        }
        Column(Modifier.padding(12.dp)) {
            Text(pn(p), color = Tx, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tk(p.p), color = Gold, fontWeight = FontWeight.Bold)
                if (p.old > 0) Text(tk(p.old), color = Tx2, fontSize = 12.sp, textDecoration = TextDecoration.LineThrough, modifier = Modifier.padding(start = 6.dp))
            }
            val (avg, n) = s.ratingOf(p.id)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                Icon(Icons.Default.Star, null, tint = Gold, modifier = Modifier.size(14.dp))
                Text(" " + f1(avg) + if (n > 0) " ($n)" else "", color = Tx2, fontSize = 12.sp)
            }
        }
    }
}

@Composable fun Sec(title: String, key: String, l: List<P>, s: Store, open: (Int) -> Unit, all: (String) -> Unit) = Column {
    Row(Modifier.fillMaxWidth().padding(20.dp, 18.dp, 20.dp, 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(title, color = Tx, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(t("See all", "সব দেখুন"), color = Gold, modifier = Modifier.clickable { all(key) })
    }
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(l) { PCard(it, s, Modifier.width(160.dp), open) }
    }
}

