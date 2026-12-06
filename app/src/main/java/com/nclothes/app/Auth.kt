package com.nclothes.app

import com.nclothes.core.*

import android.util.Patterns
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable fun Splash(done: () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(1100)); delay(700); done() }
    Box(Modifier.fillMaxSize().background(Color(0xFF080808)), Alignment.Center) {   // splash is always black: the logo has a black background
        Image(painterResource(R.drawable.logo), "N Clothes", Modifier.size(280.dp).graphicsLayer {
            alpha = a.value; scaleX = .85f + .15f * a.value; scaleY = .85f + .15f * a.value
        })
    }
}

@Composable fun Onboarding(s: Store, done: () -> Unit) {
    val pg = rememberPagerState { 3 }; val sc = rememberCoroutineScope()
    val pages = listOf(
        t("Wear the Best", "সেরাটাই পরুন") to t("Premium fashion for men and women, picked with care.", "যত্ন করে বাছাই করা প্রিমিয়াম ফ্যাশন।"),
        t("New styles every week", "প্রতি সপ্তাহে নতুন স্টাইল") to t("Fresh arrivals, best sellers and flash sales in one place.", "নতুন কালেকশন, বেস্ট সেলার ও ফ্ল্যাশ সেল এক জায়গায়।"),
        t("Order in a few taps", "কয়েক ট্যাপেই অর্ডার") to t("Cash on Delivery, bKash or Nagad. Delivered to your door.", "ক্যাশ অন ডেলিভারি, বিকাশ বা নগদ। বাসায় ডেলিভারি।"))
    Column(Modifier.fillMaxSize().background(Bg).safeDrawingPadding().padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            LangChip(s); Text(t("Skip", "এড়িয়ে যান"), color = Tx2, modifier = Modifier.clickable(onClick = done).padding(8.dp))
        }
        HorizontalPager(pg, Modifier.weight(1f)) { i ->
            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.logo), null, Modifier.size(220.dp).clip(CircleShape))
                Text(pages[i].first, color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 30.sp, textAlign = TextAlign.Center)
                Text(pages[i].second, color = Tx2, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp, start = 16.dp, end = 16.dp))
            }
        }
        Row(Modifier.align(Alignment.CenterHorizontally).padding(12.dp)) {
            repeat(3) { Box(Modifier.padding(3.dp).size(8.dp).clip(CircleShape).background(if (pg.currentPage == it) Gold else Tx2)) }
        }
        val last = pg.currentPage == 2
        Btn(if (last) t("Get Started", "শুরু করুন") else t("Next", "পরবর্তী"), Modifier.fillMaxWidth()) {
            if (last) done() else sc.launch { pg.animateScrollToPage(pg.currentPage + 1) }
        }
    }
}

@Composable fun AuthFrame(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        IconButton(back) { Icon(Icons.Default.ArrowBack, t("Back", "পেছনে"), tint = Gold) }
        Image(painterResource(R.drawable.logo), null, Modifier.size(120.dp).clip(CircleShape).align(Alignment.CenterHorizontally))
        Text(title, color = Gold, fontFamily = H, fontWeight = FontWeight.Bold, fontSize = 30.sp, modifier = Modifier.padding(vertical = 8.dp))
        content()
    }

@Composable fun Demo() = Text(t("Demo mode: there is no real account system yet, so nothing is checked or stored online.",
    "ডেমো মোড: এখনো আসল অ্যাকাউন্ট সিস্টেম নেই, তাই কিছু অনলাইনে যাচাই বা সংরক্ষণ হয় না।"), color = Tx2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))

@Composable fun Login(s: Store, back: () -> Unit, reg: () -> Unit, forgot: () -> Unit, ok: () -> Unit) {
    var e by remember { mutableStateOf("") }; var pw by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }; var load by remember { mutableStateOf(false) }
    val okE = Patterns.EMAIL_ADDRESS.matcher(e.trim()).matches(); val okP = pw.length >= 6
    if (load) LaunchedEffect(Unit) { delay(900); s.login(e.trim().substringBefore("@"), e.trim()); ok() }
    AuthFrame(t("Welcome back", "আবার স্বাগতম"), back) {
        Demo()
        OutlinedTextField(e, { e = it }, Modifier.fillMaxWidth(), label = { Text(t("Email", "ইমেইল")) }, singleLine = true, colors = tfc(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), isError = tried && !okE,
            supportingText = { if (tried && !okE) Text(t("Enter a valid email", "সঠিক ইমেইল দিন")) })
        OutlinedTextField(pw, { pw = it }, Modifier.fillMaxWidth(), label = { Text(t("Password", "পাসওয়ার্ড")) }, singleLine = true, colors = tfc(),
            visualTransformation = PasswordVisualTransformation(), isError = tried && !okP,
            supportingText = { if (tried && !okP) Text(t("At least 6 characters", "কমপক্ষে ৬ অক্ষর")) })
        Text(t("Forgot password?", "পাসওয়ার্ড ভুলে গেছেন?"), color = Gold, modifier = Modifier.clickable(onClick = forgot).padding(vertical = 8.dp))
        if (load) Box(Modifier.fillMaxWidth().height(50.dp), Alignment.Center) { CircularProgressIndicator(color = Gold) }
        else Btn(t("Log in", "লগইন"), Modifier.fillMaxWidth()) { tried = true; if (okE && okP) load = true }
        Text(t("New here? Create an account", "নতুন? অ্যাকাউন্ট খুলুন"), color = Gold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().clickable(onClick = reg).padding(16.dp))
        Text(t("Continue as guest", "অতিথি হিসেবে চালিয়ে যান"), color = Tx2, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().clickable(onClick = back).padding(8.dp))
    }
}

@Composable fun Register(s: Store, back: () -> Unit, ok: () -> Unit) {
    var n by remember { mutableStateOf("") }; var ph by remember { mutableStateOf("") }; var e by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }; var pw2 by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }; var load by remember { mutableStateOf(false) }
    val a = n.trim().length >= 2; val b = Regex("^(\\+?88)?01[3-9]\\d{8}$").matches(ph.trim())
    val c = Patterns.EMAIL_ADDRESS.matcher(e.trim()).matches(); val d = pw.length >= 6; val f = pw == pw2 && pw2.isNotEmpty()
    if (load) LaunchedEffect(Unit) { delay(900); s.login(n.trim(), e.trim(), ph.trim()); ok() }
    AuthFrame(t("Create account", "অ্যাকাউন্ট খুলুন"), back) {
        Demo()
        OutlinedTextField(n, { n = it }, Modifier.fillMaxWidth(), label = { Text(t("Full name", "পুরো নাম")) }, singleLine = true, colors = tfc(), isError = tried && !a)
        OutlinedTextField(ph, { ph = it }, Modifier.fillMaxWidth(), label = { Text(t("Mobile (01XXXXXXXXX)", "মোবাইল (01XXXXXXXXX)")) }, singleLine = true, colors = tfc(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), isError = tried && !b)
        OutlinedTextField(e, { e = it }, Modifier.fillMaxWidth(), label = { Text(t("Email", "ইমেইল")) }, singleLine = true, colors = tfc(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), isError = tried && !c)
        OutlinedTextField(pw, { pw = it }, Modifier.fillMaxWidth(), label = { Text(t("Password (6+ characters)", "পাসওয়ার্ড (৬+ অক্ষর)")) }, singleLine = true, colors = tfc(),
            visualTransformation = PasswordVisualTransformation(), isError = tried && !d)
        OutlinedTextField(pw2, { pw2 = it }, Modifier.fillMaxWidth(), label = { Text(t("Confirm password", "পাসওয়ার্ড আবার দিন")) }, singleLine = true, colors = tfc(),
            visualTransformation = PasswordVisualTransformation(), isError = tried && !f,
            supportingText = { if (tried && !(a && b && c && d && f)) Text(t("Please fix the fields marked in red", "লাল চিহ্নিত ঘরগুলো ঠিক করুন")) })
        Spacer(Modifier.height(8.dp))
        if (load) Box(Modifier.fillMaxWidth().height(50.dp), Alignment.Center) { CircularProgressIndicator(color = Gold) }
        else Btn(t("Create account", "অ্যাকাউন্ট খুলুন"), Modifier.fillMaxWidth()) { tried = true; if (a && b && c && d && f) load = true }
    }
}

@Composable fun Forgot(back: () -> Unit) {
    var e by remember { mutableStateOf("") }; var tried by remember { mutableStateOf(false) }; var sent by remember { mutableStateOf(false) }
    val ok = Patterns.EMAIL_ADDRESS.matcher(e.trim()).matches()
    AuthFrame(t("Reset password", "পাসওয়ার্ড রিসেট"), back) {
        if (sent) {
            Text(t("Done (demo)", "সম্পন্ন (ডেমো)"), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(t("No email was sent because there is no backend yet. Real reset emails will work once Firebase Authentication is connected.",
                "এখনো ব্যাকএন্ড নেই, তাই কোনো ইমেইল পাঠানো হয়নি। Firebase Authentication যুক্ত হলে আসল রিসেট ইমেইল যাবে।"), color = Tx2, modifier = Modifier.padding(vertical = 12.dp))
            Btn(t("Back to login", "লগইনে ফিরুন"), Modifier.fillMaxWidth(), back)
        } else {
            Text(t("Enter your email and we will help you set a new password.", "আপনার ইমেইল দিন, নতুন পাসওয়ার্ড সেট করতে সাহায্য করব।"), color = Tx2, modifier = Modifier.padding(bottom = 12.dp))
            OutlinedTextField(e, { e = it }, Modifier.fillMaxWidth(), label = { Text(t("Email", "ইমেইল")) }, singleLine = true, colors = tfc(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), isError = tried && !ok,
                supportingText = { if (tried && !ok) Text(t("Enter a valid email", "সঠিক ইমেইল দিন")) })
            Btn(t("Send reset link", "রিসেট লিংক পাঠান"), Modifier.fillMaxWidth()) { tried = true; if (ok) sent = true }
        }
    }
}
