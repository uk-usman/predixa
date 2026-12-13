package com.circleworld.predixa.ui
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.circleworld.predixa.data.*
import java.time.*
import java.time.format.DateTimeFormatter

fun localTime(iso: String): String = runCatching { OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm")) }.getOrDefault("--:--")
fun tierColor(t: String) = if (t == "vip") Gold else if (t == "subscription") Cyan else Grey
@Composable fun Crest(url: String?, size: Int = 28) = AsyncImage(url, null, Modifier.size(size.dp))
@Composable fun <T> Show(l: Loader<T>, content: @Composable (T) -> Unit) { LaunchedEffect(Unit) { if (l.state is UiState.Loading) l.load() }
    when (val s = l.state) { is UiState.Loading -> Loading(); is UiState.Err -> ErrorBox(s.msg) { l.load() }; is UiState.Ok -> content(s.v) } }

@Composable fun FixtureRow(f: Fixture, onClick: () -> Unit) = Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(Navy2.copy(.8f)).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) { Row(verticalAlignment = Alignment.CenterVertically) { Crest(f.home.crest); Spacer(Modifier.width(8.dp)); Text(f.home.name, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(6.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Crest(f.away.crest); Spacer(Modifier.width(8.dp)); Text(f.away.name, fontWeight = FontWeight.SemiBold) } }
    Column(horizontalAlignment = Alignment.End) { if (f.score != null) Text("${f.score.home} - ${f.score.away}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Cyan) else Text(localTime(f.kickoff), fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(when (f.status) { "IN_PLAY", "PAUSED" -> "LIVE"; "FINISHED" -> "FT"; "POSTPONED" -> "Postponed"; else -> "" }, color = if (f.status == "IN_PLAY") Red else Grey, fontSize = 11.sp) } }

@Composable fun TicketCard(t: Ticket, expand: Boolean = true) = GlassCard(vip = t.tier == "subscription" || t.kind == "custom") {
    Row(verticalAlignment = Alignment.CenterVertically) { Text(t.name ?: (if (t.tier == "subscription") "Subscription ticket" else "Free ticket"), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Pill(t.status.uppercase(), when (t.status) { "won" -> Green; "lost" -> Red; "void" -> Grey; else -> Blue }) }
    Text("${t.date} · model odds %.2fx".format(t.odds), color = Grey, fontSize = 12.sp); Spacer(Modifier.height(6.dp))
    if (t.locked == true) Text("🔒 Upgrade to view this ticket", color = Gold) else if (expand) t.selections.forEach { s ->
        Row(Modifier.padding(vertical = 3.dp)) { Text(s.label, Modifier.weight(1f), fontSize = 13.sp); Text("%.2f".format(s.odds), color = Cyan, fontWeight = FontWeight.Bold); Text(" " + (when (s.result) { "won" -> "✓"; "lost" -> "✗"; "void" -> "–"; else -> "·" }), color = when (s.result) { "won" -> Green; "lost" -> Red; else -> Grey }) } } }

// ---------------- HOME ----------------
@Composable fun HomeScreen(vm: AppVm, nav: NavController, goTab: (String) -> Unit) {
    val today = remember { vm.loader { Net.api.today() } }; val fx = remember { vm.loader { Net.api.fixtures(LocalDate.now().toString()) } }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("PREDIXA", fontWeight = FontWeight.Black, fontSize = 22.sp); Text("Hi, ${vm.user?.fullName?.substringBefore(' ') ?: ""}", color = Grey) }
            IconButton({ nav.navigate("notices") }) { Icon3D("bell", Ic.bell, 30.dp) } }
            Spacer(Modifier.height(10.dp)); Text("Football, understood.", fontSize = 28.sp, fontWeight = FontWeight.Bold); Text("Your match intelligence starts here.", color = Grey); Spacer(Modifier.height(14.dp))
            GlassCard(vip = vm.tier == "vip") { Row(verticalAlignment = Alignment.CenterVertically) { Icon3D("crown", Ic.crown, 44.dp, vip = vm.tier != "free"); Spacer(Modifier.width(10.dp))
                Column { Text("Your plan", color = Grey, fontSize = 12.sp); Text(vm.tier.uppercase(), fontWeight = FontWeight.Black, fontSize = 20.sp, color = tierColor(vm.tier)) } }
                Text(when (vm.tier) { "vip" -> "VIP builder · all advanced markets"; "subscription" -> "Daily ticket · target 5.00–10.00 · more markets"; else -> "1 daily ticket · target ~2.00" }, color = Grey, modifier = Modifier.padding(vertical = 6.dp))
                if (vm.tier != "vip") PrimaryButton("Upgrade", gold = true) { nav.navigate("plans") } else PrimaryButton("Open VIP Builder", gold = true) { goTab("picks") } }
            Spacer(Modifier.height(14.dp)); Text("Today's prediction", fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(6.dp)) }
        item { Show(today) { t -> if (t.tickets.isEmpty()) GlassCard { Text("Today's ticket hasn't been published yet. Check back later.", color = Grey) } else t.tickets.forEach { TicketCard(it); Spacer(Modifier.height(8.dp)) }; Disclaimer() } }
        item { Text("Today's fixtures", fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(6.dp)) }
        item { Show(fx) { r -> if (r.stale) Text("Data may be out of date.", color = Gold, fontSize = 12.sp); if (r.fixtures.isEmpty()) Text("No fixtures today in the five supported leagues.", color = Grey) else r.fixtures.take(6).forEach { f -> FixtureRow(f) { nav.navigate("match/${f.id}") } } } }
        item { Spacer(Modifier.height(12.dp)); Text("Competitions", fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(listOf("PL" to "Premier League", "PD" to "La Liga", "SA" to "Serie A", "BL1" to "Bundesliga", "FL1" to "Ligue 1")) { (c, n) -> AssistChip({ nav.navigate("league/$c") }, { Text(n) }) } } }
    }
}

// ---------------- FIXTURES ----------------
@Composable fun FixturesScreen(vm: AppVm, nav: NavController) {
    var day by remember { mutableIntStateOf(0) }; var q by remember { mutableStateOf("") }; var lg by remember { mutableStateOf<String?>(null) }
    val date = LocalDate.now().plusDays(day.toLong()).toString()
    val l = remember(date, q, lg) { vm.loader { Net.api.fixtures(date, lg, q.ifBlank { null }) } }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Title("Fixtures", "Premier League · La Liga · Serie A · Bundesliga · Ligue 1")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(-1 to "Yesterday", 0 to "Today", 1 to "Tomorrow", 2 to "+2d").forEach { (d, n) -> FilterChip(day == d, { day = d }, { Text(n) }) } }
        OutlinedTextField(q, { q = it }, placeholder = { Text("Search team…") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { item { FilterChip(lg == null, { lg = null }, { Text("All") }) }; items(listOf("PL", "PD", "SA", "BL1", "FL1")) { FilterChip(lg == it, { _ -> lg = it }, { Text(it) }) } }
        LazyColumn(Modifier.weight(1f).padding(top = 8.dp)) { item { Show(l) { r -> if (r.stale) Text("Data may be out of date — last sync was over 24h ago.", color = Gold, fontSize = 12.sp)
            if (r.fixtures.isEmpty()) Text("No matches for this selection.", color = Grey) else r.fixtures.groupBy { it.league }.forEach { (lgName, list) -> Text(lgName, fontWeight = FontWeight.Bold, color = Cyan, modifier = Modifier.padding(top = 10.dp)); list.forEach { f -> FixtureRow(f) { nav.navigate("match/${f.id}") } } } } } }
    }
}

// ---------------- MATCH CENTRE ----------------
@Composable fun FormRow(title: String, f: List<FormItem>) { Text(title, color = Grey, fontSize = 12.sp); Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 6.dp)) { f.forEach { Pill(it.result, when (it.result) { "W" -> Green; "L" -> Red; else -> Grey }) } } }
@Composable fun MatchScreen(vm: AppVm, id: Int, nav: NavController) {
    val l = remember { vm.loader { Net.api.match(id) } }; var ai by remember { mutableStateOf<String?>(null) }; val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(bgBrush)) { BackBar("Match Analysis") { nav.popBackStack() }
        LazyColumn(Modifier.padding(16.dp)) { item { Show(l) { m ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Crest(m.home.crest, 64); Text(m.home.name, fontWeight = FontWeight.Bold) }; Text("VS", fontSize = 24.sp, color = Cyan, fontWeight = FontWeight.Black); Column(horizontalAlignment = Alignment.CenterHorizontally) { Crest(m.away.crest, 64); Text(m.away.name, fontWeight = FontWeight.Bold) } }
            Text("${m.league} · ${localTime(m.kickoff)}", color = Grey, modifier = Modifier.padding(vertical = 8.dp)); FormRow("${m.home.name} form", m.homeForm); FormRow("${m.away.name} form", m.awayForm)
            if (!m.dataAvailable || m.analysis == null) GlassCard { Text("Analysis unavailable: not enough verified data for this competition yet.", color = Gold) } else { val a = m.analysis
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Home" to a.p1x2.h, "Draw" to a.p1x2.d, "Away" to a.p1x2.a).forEach { (n, p) -> GlassCard(Modifier.weight(1f)) { Text("${Math.round(p * 100)}%", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Cyan); Text(n, color = Grey) } } }
                Text("Expected goals: %.2f – %.2f · Confidence: ${a.confidence}".format(a.xgHome, a.xgAway), color = Grey, modifier = Modifier.padding(vertical = 8.dp))
                a.keyMarkets.forEach { km -> GlassCard(Modifier.padding(bottom = 8.dp)) { Text(km.market, fontWeight = FontWeight.Bold); km.outcomes.forEach { Row { Text(it.label, Modifier.weight(1f)); Text("${Math.round(it.prob * 100)}%", color = Cyan, fontWeight = FontWeight.Bold) } } } }
                GlassCard { Text("AI insight", fontWeight = FontWeight.Bold); Text(ai ?: "Tap to get a plain-English explanation of the model's numbers.", color = Grey); Spacer(Modifier.height(6.dp))
                    PrimaryButton("Explain this prediction") { ai = "Thinking…"; scope.launch { ai = try { Net.api.explain(id).text } catch (e: Exception) { e.friendly() } } } }
                Spacer(Modifier.height(8.dp)); if (vm.tier == "vip") PrimaryButton("Open VIP markets", gold = true) { nav.navigate("main") } else PrimaryButton("Unlock VIP markets", gold = true) { nav.navigate("plans") }
                Text(a.disclaimer, color = Grey, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp)) } } } } }
}

// ---------------- AI PICKS + VIP BUILDER ----------------
@Composable fun PicksScreen(vm: AppVm, nav: NavController) {
    var mode by remember { mutableStateOf(if (vm.tier == "vip") 2 else 0) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) { Title("AI Picks", "Statistical predictions — model estimates, not guarantees")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Free", "Subscription", "VIP").forEachIndexed { i, n -> FilterChip(mode == i, { mode = i }, { Text(n) }) } }
        Spacer(Modifier.height(8.dp))
        when (mode) { 2 -> if (vm.tier == "vip") VipBuilder(vm) else Locked("VIP Builder", "Build custom tickets with half-time, win-to-nil and Multiple Correct Score markets.", nav)
            else -> { val want = if (mode == 0) "free" else "subscription"; val l = remember { vm.loader { Net.api.today() } }
                LazyColumn { item { Show(l) { t -> val tk = t.tickets.firstOrNull { it.tier == want }; if (tk == null) GlassCard { Text("No $want ticket published yet today.", color = Grey) } else TicketCard(tk); if (want == "subscription" && TIER_RANK[vm.tier]!! < 1) Locked("Subscription tickets", "Target 5.00–10.00 odds with Double Chance, Draw No Bet and Team Goals.", nav); Disclaimer() } } } } } }
}
val TIER_RANK = mapOf("free" to 0, "subscription" to 1, "vip" to 2)
@Composable fun Locked(title: String, desc: String, nav: NavController) = GlassCard(vip = true) { Row(verticalAlignment = Alignment.CenterVertically) { Icon3D("crown", Ic.crown, 40.dp, true); Spacer(Modifier.width(8.dp)); Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp) }; Text(desc, color = Grey, modifier = Modifier.padding(vertical = 8.dp)); PrimaryButton("View plans", gold = true) { nav.navigate("plans") } }

@Composable fun VipBuilder(vm: AppVm) {
    val today = remember { LocalDate.now().toString() }; val tomorrow = remember { LocalDate.now().plusDays(1).toString() }
    val fxs = remember { vm.loader { Net.api.fixtures(today).fixtures + Net.api.fixtures(tomorrow).fixtures } }
    var chosen by remember { mutableStateOf<Fixture?>(null) }; var mk by remember { mutableStateOf<MarketsResp?>(null) }; var market by remember { mutableStateOf<Market?>(null) }; var err by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(chosen) { mk = null; market = null; err = null; chosen?.let { try { mk = Net.api.markets(it.id) } catch (e: Exception) { err = e.friendly() } } }
    val combined = vm.ticketSel.fold(1.0) { a, s -> a * (s.second.second.odds ?: 1.0) }
    LazyColumn { item {
        Text("1 · Select match", fontWeight = FontWeight.Bold); Show(fxs) { list -> val open = list.filter { it.status == "SCHEDULED" || it.status == "TIMED" }; if (open.isEmpty()) Text("No upcoming fixtures available.", color = Grey)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(open) { f -> FilterChip(chosen?.id == f.id, { chosen = f }, { Text("${f.home.name.take(10)} v ${f.away.name.take(10)}") }) } } }
        err?.let { Text(it, color = Gold) }
        mk?.let { m -> Spacer(Modifier.height(8.dp)); Text("2 · Choose market", fontWeight = FontWeight.Bold); LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(m.markets) { x -> FilterChip(market?.key == x.key, { market = x }, { Text(x.name) }) } }
            market?.let { mkt -> Spacer(Modifier.height(8.dp)); Text("3 · Select outcome", fontWeight = FontWeight.Bold); Text(m.priceNote, color = Grey, fontSize = 11.sp)
                mkt.outcomes.forEach { o -> Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(Navy2).clickable { if (!m.locked) { vm.ticketSel.removeAll { it.first.id == chosen!!.id }; vm.ticketSel.add(chosen!! to (mkt to o)) } }.padding(12.dp)) {
                    Text(o.label, Modifier.weight(1f)); Text("${Math.round(o.prob * 100)}%", color = Grey); Spacer(Modifier.width(10.dp)); Text("%.2f".format(o.odds ?: 0.0), color = Gold, fontWeight = FontWeight.Bold) } } } }
        Spacer(Modifier.height(12.dp)); GlassCard(vip = true) { Text("Your ticket (${vm.ticketSel.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (vm.ticketSel.isEmpty()) Text("Add selections from different matches. One selection per match.", color = Grey)
            vm.ticketSel.toList().forEach { (f, s) -> Row(verticalAlignment = Alignment.CenterVertically) { Text("${f.home.name} v ${f.away.name}\n${s.first.name}: ${s.second.label}", Modifier.weight(1f), fontSize = 13.sp); Text("%.2f".format(s.second.odds), color = Gold); TextButton({ vm.ticketSel.remove(f to s) }) { Text("✕", color = Red) } } }
            if (vm.ticketSel.isNotEmpty()) { Text("Combined model odds: %.2f".format(combined), fontWeight = FontWeight.Black, fontSize = 20.sp, color = Gold); Text("Model-implied prices, not bookmaker odds.", color = Grey, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp)); PrimaryButton("Save ticket", gold = true) { vm.saveSlip("My ticket") }; TextButton({ vm.ticketSel.clear() }) { Text("Clear ticket", color = Grey) } }
            vm.slipMsg?.let { Text(it, color = Cyan) } }
        Disclaimer() } }
}

// ---------------- HISTORY ----------------
@Composable fun HistoryScreen(vm: AppVm) { var f by remember { mutableStateOf("all") }; val l = remember(f) { vm.loader { Net.api.history(f) } }; val st = remember { vm.loader { Net.api.stats() } }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) { item { Title("Prediction History", "Original predictions are never edited after publication")
        Show(st) { s -> GlassCard { Text("Performance", fontWeight = FontWeight.Bold); Text("Settled ${s.settled} · Won ${s.won} · Lost ${s.lost} · Void ${s.void} · Pending ${s.pending}", color = Grey, fontSize = 13.sp)
            Text(s.winRate?.let { "Win rate: $it%" } ?: "Win rate hidden until enough tickets are settled", fontWeight = FontWeight.Bold, color = Cyan); Text(s.note, color = Grey, fontSize = 11.sp) } }
        Spacer(Modifier.height(8.dp)); LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(listOf("all", "won", "lost", "void", "pending")) { FilterChip(f == it, { _ -> f = it }, { Text(it.replaceFirstChar { c -> c.uppercase() }) }) } }; Spacer(Modifier.height(8.dp)) }
        item { Show(l) { r -> if (r.items.isEmpty()) Text("Nothing here yet.", color = Grey); r.items.forEach { TicketCard(it); Spacer(Modifier.height(8.dp)) } } } }
}

// ---------------- LEAGUE / NOTICES / LEGAL ----------------
@Composable fun LeagueScreen(vm: AppVm, code: String, back: () -> Unit) { val l = remember { vm.loader { Net.api.standings(code) } }
    Column(Modifier.fillMaxSize().background(bgBrush)) { BackBar("League table · $code", back); LazyColumn(Modifier.padding(16.dp)) { item { Show(l) { r -> if (r.table.isEmpty()) Text("No results synced yet.", color = Grey)
        r.table.forEachIndexed { i, s -> Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) { Text("${i + 1}", Modifier.width(24.dp), color = Grey); Crest(s.crest, 22); Spacer(Modifier.width(6.dp)); Text(s.team, Modifier.weight(1f), fontSize = 14.sp); Text("${s.p}", Modifier.width(26.dp), color = Grey); Text("${s.gf - s.ga}", Modifier.width(32.dp), color = Grey); Text("${s.pts}", fontWeight = FontWeight.Bold, color = Cyan) } } } } } } }
@Composable fun NoticesScreen(vm: AppVm, back: () -> Unit) { val l = remember { vm.loader { Net.api.notices() } }
    Column(Modifier.fillMaxSize().background(bgBrush)) { BackBar("Notifications", back); LazyColumn(Modifier.padding(16.dp)) { item { Show(l) { r -> if (r.items.isEmpty()) Text("No notifications.", color = Grey); r.items.forEach { GlassCard(Modifier.padding(bottom = 8.dp)) { Text(it.title, fontWeight = FontWeight.Bold); Text(it.body, color = Grey) } } } } } } }
@Composable fun LegalScreen(back: () -> Unit) { Column(Modifier.fillMaxSize().background(bgBrush)) { BackBar("Responsible use & legal", back); Column(Modifier.padding(16.dp)) {
    Text("Predixa provides football analysis and statistical probability estimates. It is not a bookmaker and does not accept bets. No prediction is guaranteed, and past performance does not indicate future results. You must be 18+ (or the legal age in your country). If gambling is affecting you, seek help from a local support service. Replace this text with your final Privacy Policy and Terms before release.", color = Grey) } } }

// ---------------- PLANS / PAYMENTS ----------------
@Composable fun PlansScreen(vm: AppVm, back: () -> Unit) { val ctx = LocalContext.current; var msg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.refreshUser() }
    Column(Modifier.fillMaxSize().background(bgBrush)) { BackBar("Membership", back); LazyColumn(Modifier.padding(16.dp)) {
        item { GlassCard { Text("Current plan: ${vm.tier.uppercase()}", fontWeight = FontWeight.Bold, color = tierColor(vm.tier)) }; Spacer(Modifier.height(8.dp)) }
        listOf("subscription" to "Subscription — daily 5.00–10.00 ticket, Double Chance, Draw No Bet, Team Goals, detailed AI explanations", "vip" to "VIP — everything, plus Half-time, Win-to-nil, Multiple Correct Score and the custom ticket builder").forEach { (tier, desc) ->
            item { GlassCard(Modifier.padding(bottom = 10.dp), vip = tier == "vip") { Text(tier.uppercase(), fontWeight = FontWeight.Black, color = tierColor(tier)); Text(desc, color = Grey, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))
                vm.plans.filter { it.tier == tier }.forEach { p -> PrimaryButton("%s · ₦%,d".format(p.period.replaceFirstChar { c -> c.uppercase() }, p.price), gold = tier == "vip", modifier = Modifier.padding(top = 6.dp)) {
                    vm.startPay(p.id, { url -> ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }, { msg = it }) } } } }
        item { msg?.let { Text(it, color = Gold) }; Text("Payments are processed by Paystack and verified on our server before your plan activates. Google Play distribution may require Play Billing for digital subscriptions — see the README.", color = Grey, fontSize = 11.sp); Disclaimer() } } }
}

// ---------------- PROFILE ----------------
@Composable fun ProfileScreen(vm: AppVm, nav: NavController, loggedOut: () -> Unit) { var confirm by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) { item {
        Title("Profile"); GlassCard(vip = vm.tier == "vip") { Text(vm.user?.fullName ?: "", fontSize = 20.sp, fontWeight = FontWeight.Bold); Text(vm.user?.email ?: "", color = Grey); Text(vm.user?.phone ?: "", color = Grey); Pill(vm.tier.uppercase(), if (vm.tier == "vip") Purple else Blue) }
        Spacer(Modifier.height(10.dp))
        listOf("Membership & payments" to { nav.navigate("plans") }, "Prediction history" to { }, "Notifications" to { nav.navigate("notices") }, "Responsible use, Privacy & Terms" to { nav.navigate("legal") }).forEach { (t, a) -> TextButton(a, Modifier.fillMaxWidth()) { Text(t, Modifier.fillMaxWidth(), color = Color.White) } }
        PrimaryButton("Log out") { vm.logout(); loggedOut() }; Spacer(Modifier.height(8.dp)); TextButton({ confirm = true }) { Text("Delete account", color = Red) } }
        }
    if (confirm) AlertDialog({ confirm = false }, confirmButton = { TextButton({ vm.deleteAccount(loggedOut) }) { Text("Delete", color = Red) } }, dismissButton = { TextButton({ confirm = false }) { Text("Cancel") } }, title = { Text("Delete account?") }, text = { Text("This permanently removes your account. This cannot be undone.") })
}
