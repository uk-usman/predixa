package com.circleworld.predixa.ui
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import com.circleworld.predixa.data.Session
import kotlinx.coroutines.delay

@Composable fun PredixaNav(vm: AppVm) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "splash", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) {
        composable("splash") { Splash { nav.navigate(when { Session.loggedIn -> "main"; Session.onboarded -> "auth"; else -> "onboard" }) { popUpTo("splash") { inclusive = true } } } }
        composable("onboard") { Onboarding { Session.onboarded = true; nav.navigate("auth") { popUpTo("onboard") { inclusive = true } } } }
        composable("auth") { AuthScreen(vm) { nav.navigate("main") { popUpTo("auth") { inclusive = true } } } }
        composable("main") { MainShell(vm, nav) }
        composable("match/{id}") { MatchScreen(vm, it.arguments!!.getString("id")!!.toInt(), nav) }
        composable("plans") { PlansScreen(vm) { nav.popBackStack() } }
        composable("league/{code}") { LeagueScreen(vm, it.arguments!!.getString("code")!!) { nav.popBackStack() } }
        composable("notices") { NoticesScreen(vm) { nav.popBackStack() } }
        composable("legal") { LegalScreen { nav.popBackStack() } }
    }
}

@Composable fun Splash(done: () -> Unit) {
    LaunchedEffect(Unit) { delay(1800); done() }
    Box(Modifier.fillMaxSize().background(bgBrush), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon3D("football", Ic.fixtures, 120.dp); Spacer(Modifier.height(16.dp))
        Text("PREDIXA", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text("FOOTBALL INTELLIGENCE", color = Cyan, letterSpacing = 3.sp, fontSize = 12.sp); Spacer(Modifier.height(10.dp))
        Text("Predict Smarter. Understand Football.", color = Grey); Spacer(Modifier.height(30.dp)); CircularProgressIndicator(color = Cyan, modifier = Modifier.size(28.dp)) } }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable fun Onboarding(done: () -> Unit) {
    val pages = listOf(Triple("brain", "AI Football Intelligence", "Predixa analyses matches with statistical models — Poisson goal models and Elo team strength — across the top five European leagues."),
        Triple("ticket", "Smarter Predictions", "Daily prediction tickets, win probabilities and match insights. Every number is a model estimate, never a guarantee."),
        Triple("crown", "Your Football Experience", "Free, Subscription and VIP memberships unlock deeper markets and a custom ticket builder."))
    val st = rememberPagerState { 3 }
    Column(Modifier.fillMaxSize().background(bgBrush).systemBarsPadding().padding(24.dp)) {
        HorizontalPager(st, Modifier.weight(1f)) { i -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon3D(pages[i].first, when (i) { 0 -> Ic.picks; 1 -> Ic.ticket; else -> Ic.crown }, 140.dp, vip = i == 2); Spacer(Modifier.height(24.dp))
            Text(pages[i].second, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center); Spacer(Modifier.height(10.dp)); Text(pages[i].third, color = Grey, textAlign = TextAlign.Center) } }
        Row(Modifier.align(Alignment.CenterHorizontally).padding(8.dp)) { repeat(3) { Box(Modifier.padding(3.dp).size(if (it == st.currentPage) 18.dp else 8.dp, 8.dp).clip(RoundedCornerShape(4.dp)).background(if (it == st.currentPage) Cyan else Grey.copy(.4f))) } }
        PrimaryButton("Get Started", onClick = done)
    }
}

@Composable fun Field(v: String, onChange: (String) -> Unit, label: String, pw: Boolean = false, kb: KeyboardType = KeyboardType.Text) =
    OutlinedTextField(v, onChange, label = { Text(label) }, singleLine = true, visualTransformation = if (pw) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (pw) KeyboardType.Password else kb), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(14.dp))

@Composable fun AuthScreen(vm: AppVm, done: () -> Unit) {
    var reg by remember { mutableStateOf(false) }; var name by remember { mutableStateOf("") }; var email by remember { mutableStateOf("") }; var phone by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }; var pw2 by remember { mutableStateOf("") }; var age by remember { mutableStateOf(false) }; var local by remember { mutableStateOf<String?>(null) }; var info by remember { mutableStateOf<String?>(null) }
    LazyColumn(Modifier.fillMaxSize().background(bgBrush).systemBarsPadding().imePadding().padding(24.dp)) { item {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { Icon3D("football", Ic.fixtures, 80.dp); Text("PREDIXA", fontSize = 30.sp, fontWeight = FontWeight.Black); Spacer(Modifier.height(16.dp)) }
        Text(if (reg) "Create account" else "Sign in", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        if (reg) { Field(name, { name = it }, "Full name"); Field(phone, { phone = it }, "Phone number", kb = KeyboardType.Phone) }
        Field(email, { email = it }, "Email", kb = KeyboardType.Email); Field(pw, { pw = it }, "Password (min 8)", pw = true)
        if (reg) { Field(pw2, { pw2 = it }, "Confirm password", pw = true); Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(age, { age = it }); Text("I am 18+ and accept the Terms. I understand predictions are estimates, not guarantees.", fontSize = 12.sp, color = Grey) } }
        (local ?: vm.authError)?.let { Text(it, color = Red, modifier = Modifier.padding(top = 6.dp)) }; info?.let { Text(it, color = Cyan) }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(if (vm.busy) "Please wait…" else if (reg) "Create Account" else "Sign In", enabled = !vm.busy) {
            local = null
            if (reg && (pw != pw2 || !age)) { local = if (pw != pw2) "Passwords do not match" else "You must confirm you are 18+"; return@PrimaryButton }
            vm.auth(reg, if (reg) mapOf("full_name" to name, "email" to email, "phone" to phone, "password" to pw) else mapOf("email" to email, "password" to pw), done) }
        TextButton({ reg = !reg; local = null; vm.authError = null }, Modifier.align(Alignment.CenterHorizontally)) { Text(if (reg) "Have an account? Sign in" else "New here? Create account", color = Cyan) }
        if (!reg) TextButton({ if (email.isNotBlank()) vm.forgot(email) { info = "If that email exists, a reset code was sent." } else local = "Enter your email first" }, Modifier.align(Alignment.CenterHorizontally)) { Text("Forgot password?", color = Grey) }
    } }
}

data class Tab(val route: String, val label: String, val icon: String)
@Composable fun MainShell(vm: AppVm, nav: androidx.navigation.NavController) {
    LaunchedEffect(Unit) { vm.refreshUser() }
    val tabs = listOf(Tab("home", "Home", "home"), Tab("picks", "AI Picks", "chart"), Tab("fixtures", "Fixtures", "trophy"), Tab("history", "History", "history"), Tab("profile", "Profile", "settings"))
    var sel by remember { mutableStateOf("home") }
    Scaffold(containerColor = Navy, bottomBar = { NavigationBar(containerColor = Navy2) { tabs.forEach { t -> NavigationBarItem(sel == t.route, { sel = t.route },
        icon = { Icon3D(t.icon, when (t.route) { "home" -> Ic.home; "picks" -> Ic.picks; "fixtures" -> Ic.fixtures; "history" -> Ic.history; else -> Ic.profile }, if (sel == t.route) 30.dp else 24.dp) },
        label = { Text(t.label, fontSize = 11.sp) }, colors = NavigationBarItemDefaults.colors(indicatorColor = Blue.copy(.25f), selectedTextColor = Cyan, unselectedTextColor = Grey)) } } }) { pad ->
        Box(Modifier.padding(pad).fillMaxSize().background(bgBrush)) { AnimatedContent(sel, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tab") { s -> when (s) {
            "home" -> HomeScreen(vm, nav) { sel = it }; "picks" -> PicksScreen(vm, nav); "fixtures" -> FixturesScreen(vm, nav); "history" -> HistoryScreen(vm); else -> ProfileScreen(vm, nav) { nav.navigate("auth") { popUpTo("main") { inclusive = true } } } } } }
    }
}
@Composable fun BackBar(title: String, back: () -> Unit) = Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
    IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }; Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
