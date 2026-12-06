package com.nclothes.core

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Ok: Color get() = if (Thm.dark) Color(0xFF5BBF7A) else Color(0xFF237A45)
val Bad: Color get() = if (Thm.dark) Color(0xFFE5675F) else Color(0xFFC0392B)
val Warn: Color get() = if (Thm.dark) Color(0xFFE8B04B) else Color(0xFF9A6200)

@Composable fun Loading() = Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Gold) }

@Composable fun ErrorBox(msg: String, retry: (() -> Unit)? = null) =
    Column(Modifier.fillMaxSize().padding(32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.Warning, null, tint = Bad, modifier = Modifier.size(44.dp))
        Text(msg, color = Tx2, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 14.dp))
        if (retry != null) Btn(t("Try again", "আবার চেষ্টা করুন"), Modifier.fillMaxWidth(), retry)
    }

@Composable fun Banner(msg: String, good: Boolean, m: Modifier = Modifier) {
    val c = if (good) Ok else Bad
    Row(m.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.copy(.14f)).border(1.dp, c.copy(.5f), RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (good) Icons.Default.CheckCircle else Icons.Default.Warning, null, tint = c, modifier = Modifier.size(20.dp))
        Text(msg, color = Tx, fontSize = 14.sp, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable fun Note(msg: String, m: Modifier = Modifier) =
    Row(m.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Gold.copy(.10f)).padding(12.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.Info, null, tint = Gold, modifier = Modifier.size(18.dp))
        Text(msg, color = Tx2, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
    }

@Composable fun Pill(txt: String, c: Color) =
    Text(txt, color = c, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(RoundedCornerShape(50)).background(c.copy(.16f)).padding(10.dp, 4.dp))

fun stColor(s: Int) = when { s < 0 -> Bad; s == 4 -> Ok; s == 0 -> Warn; else -> Gold }

@Composable fun NCard(m: Modifier = Modifier, on: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val sh = RoundedCornerShape(16.dp)
    Column(m.fillMaxWidth().clip(sh).background(CardC).border(1.dp, Gold.copy(.22f), sh).let { if (on != null) it.clickable(onClick = on) else it }.padding(14.dp), content = content)
}

@Composable fun H2(txt: String, m: Modifier = Modifier) = Text(txt, color = Gold2, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = m.padding(top = 14.dp, bottom = 6.dp))

@Composable fun KV(k: String, v: String, bold: Boolean = false, c: Color = Tx) =
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), Arrangement.SpaceBetween) {
        Text(k, color = if (bold) Tx else Tx2, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(v, color = if (bold) Gold else c, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, fontSize = if (bold) 18.sp else 15.sp)
    }

@Composable fun Field(v: String, on: (String) -> Unit, label: String, err: String? = null, kb: KeyboardType = KeyboardType.Text, lines: Int = 1,
                      icon: ImageVector? = null, m: Modifier = Modifier.fillMaxWidth()) =
    OutlinedTextField(v, on, m.padding(vertical = 4.dp), label = { Text(label) }, singleLine = lines == 1, minLines = lines, colors = tfc(),
        keyboardOptions = KeyboardOptions(keyboardType = kb), isError = err != null, leadingIcon = if (icon != null) ({ Icon(icon, null) }) else null,
        supportingText = { if (err != null) Text(err) })

@Composable fun Ask(title: String, body: String, yes: String, no: String, onYes: () -> Unit, onNo: () -> Unit) =
    AlertDialog(onNo, confirmButton = { TextButton(onYes) { Text(yes, color = Gold, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onNo) { Text(no, color = Tx2) } }, title = { Text(title, color = Tx) }, text = { Text(body, color = Tx2) },
        containerColor = CardC)

@Composable fun Radio(sel: Boolean) = Box(Modifier.size(22.dp).border(2.dp, if (sel) Gold else Tx2, CircleShape).padding(4.dp)) { if (sel) Box(Modifier.fillMaxSize().clip(CircleShape).background(Gold)) }

@Composable fun Menu(icon: ImageVector, txt: String, sub: String? = null, badge: String? = null, on: () -> Unit) =
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardC).clickable(onClick = on).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Gold)
        Column(Modifier.weight(1f).padding(start = 14.dp)) { Text(txt, color = Tx, fontWeight = FontWeight.SemiBold); if (sub != null) Text(sub, color = Tx2, fontSize = 12.sp) }
        if (badge != null) Pill(badge, Gold)
        Icon(Icons.Default.KeyboardArrowRight, null, tint = Tx2)
    }

@Composable fun Stepper(v: Int, on: (Int) -> Unit) = Row(verticalAlignment = Alignment.CenterVertically) {
    Round("−") { if (v > 0) on(v - 1) }; Text("$v", color = Tx, modifier = Modifier.widthIn(min = 34.dp), textAlign = TextAlign.Center); Round("+") { on(v + 1) }
}

@Composable fun Sw(on: Boolean, change: (Boolean) -> Unit) = Switch(on, change, colors = SwitchDefaults.colors(checkedThumbColor = OnGold, checkedTrackColor = Gold, checkedBorderColor = Gold,
    uncheckedThumbColor = Tx2, uncheckedTrackColor = Tx2.copy(.18f), uncheckedBorderColor = Tx2))

// Standard page: header, scrolling body, optional pinned bottom action.
@Composable fun Page(title: String, back: () -> Unit, bottom: (@Composable ColumnScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().imePadding()) {
        Head(title, back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), content = content)
        if (bottom != null) Column(Modifier.fillMaxWidth().background(Bg).padding(16.dp), content = bottom)
    }

// Theme chooser: System / Light / Dark. `saved` is called after the mode changes so the caller can store it.
@Composable fun ThemeRow(saved: (Int) -> Unit) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(0 to t("System", "সিস্টেম"), 1 to t("Light", "লাইট"), 2 to t("Dark", "ডার্ক")).forEach { (m, l) -> Chip(l, Thm.mode == m) { Thm.mode = m; saved(m) } }
}

// Read-only star row (rating 0..5, half-star rounds up).
@Composable fun Stars(r: Double, size: Dp = 16.dp) = Row {
    (1..5).forEach { i -> Icon(Icons.Default.Star, null, tint = if (r >= i - 0.5) Gold else Tx2.copy(.35f), modifier = Modifier.size(size)) }
}

// Tap-to-choose star row for writing a review.
@Composable fun StarPicker(v: Int, on: (Int) -> Unit) = Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    (1..5).forEach { i ->
        Icon(Icons.Default.Star, t("$i star", "$i স্টার"), tint = if (v >= i) Gold else Tx2.copy(.35f),
            modifier = Modifier.size(44.dp).clip(CircleShape).clickable { on(i) }.padding(4.dp))
    }
}
