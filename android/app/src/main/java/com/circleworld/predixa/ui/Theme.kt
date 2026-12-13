package com.circleworld.predixa.ui
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF07111F); val Navy2 = Color(0xFF0D1B2E); val Blue = Color(0xFF1769FF); val Cyan = Color(0xFF35C8FF)
val Grey = Color(0xFF91A7C5); val Purple = Color(0xFF8B5CF6); val Gold = Color(0xFFF5C451); val Green = Color(0xFF2ECC71); val Red = Color(0xFFFF5470)

@Composable fun PredixaTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = darkColorScheme(primary = Blue, secondary = Cyan, background = Navy, surface = Navy2, onBackground = Color.White, onSurface = Color.White, tertiary = Gold), content = content)

val bgBrush = Brush.verticalGradient(listOf(Color(0xFF0A1A33), Navy))
val blueBrush = Brush.horizontalGradient(listOf(Blue, Cyan))
val goldBrush = Brush.horizontalGradient(listOf(Gold, Color(0xFFE09A1F)))

/** 3D icon slot. Drop transparent PNG/WebP assets named ic3d_<name> into res/drawable-nodpi (see assets/ICONS.md).
 *  Until an asset exists, a glowing Material fallback is drawn so nothing is ever broken or replaced by emoji. */
@Composable fun Icon3D(name: String, fallback: ImageVector, size: Dp = 28.dp, vip: Boolean = false) {
    val ctx = LocalContext.current
    val id = ctx.resources.getIdentifier("ic3d_$name", "drawable", ctx.packageName)
    if (id != 0) androidx.compose.foundation.Image(painterResource(id), name, Modifier.size(size))
    else Box(Modifier.size(size).clip(RoundedCornerShape(size / 3.2f)).background(Brush.linearGradient(if (vip) listOf(Purple, Gold) else listOf(Blue, Cyan))), contentAlignment = Alignment.Center) {
        Icon(fallback, null, tint = Color.White, modifier = Modifier.size(size * 0.62f)) }
}
object Ic { // name -> fallback
    val home = Icons.Filled.Home; val picks = Icons.Filled.Psychology; val fixtures = Icons.Filled.SportsSoccer; val history = Icons.Filled.History; val profile = Icons.Filled.Person
    val crown = Icons.Filled.WorkspacePremium; val bell = Icons.Filled.Notifications; val trophy = Icons.Filled.EmojiEvents; val chart = Icons.Filled.BarChart; val ticket = Icons.Filled.ConfirmationNumber
    val settings = Icons.Filled.Settings; val shield = Icons.Filled.Shield; val wallet = Icons.Filled.AccountBalanceWallet
}

@Composable fun GlassCard(modifier: Modifier = Modifier, vip: Boolean = false, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.verticalGradient(listOf(Color(0x331769FF), Color(0x660D1B2E))))
        .border(1.dp, if (vip) Gold.copy(.6f) else Blue.copy(.5f), RoundedCornerShape(18.dp)).padding(14.dp), content = content)

@Composable fun PrimaryButton(text: String, modifier: Modifier = Modifier, gold: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(14.dp)).background(if (!enabled) Brush.linearGradient(listOf(Color.Gray, Color.DarkGray)) else if (gold) goldBrush else blueBrush)
        .clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) { Text(text, color = if (gold) Navy else Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}
@Composable fun Pill(text: String, color: Color = Blue) = Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 10.dp, vertical = 3.dp))
@Composable fun Title(t: String, sub: String? = null) { Column(Modifier.padding(bottom = 8.dp)) { Text(t, fontSize = 26.sp, fontWeight = FontWeight.Bold); if (sub != null) Text(sub, color = Grey, fontSize = 14.sp) } }
@Composable fun Loading() = Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Cyan) }
@Composable fun ErrorBox(msg: String, retry: () -> Unit) = GlassCard { Text(msg, color = Red); Spacer(Modifier.height(8.dp)); PrimaryButton("Retry", onClick = retry) }
@Composable fun Disclaimer() = Text("Model estimates only. No outcome is guaranteed. 18+ · Predixa is football analytics, not a bookmaker. Please use responsibly.", color = Grey, fontSize = 11.sp, modifier = Modifier.padding(vertical = 10.dp))
