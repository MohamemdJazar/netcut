package app.qat.netcut.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import app.qat.netcut.R

@Composable
fun WifiGlyph(color: Color, size: androidx.compose.ui.unit.Dp = 24.dp) {
    Canvas(Modifier.size(size)) {
        val w = size.toPx() * 0.09f
        val cx = this.size.width / 2
        val cy = this.size.height * 0.78f
        for (r in listOf(0.22f, 0.4f, 0.58f)) {
            val rr = this.size.width * r
            drawArc(color, -135f, 90f, false, Offset(cx - rr, cy - rr), Size(rr * 2, rr * 2), style = Stroke(w, cap = StrokeCap.Round))
        }
        drawCircle(color, w * 0.9f, Offset(cx, cy))
    }
}

@Composable
private fun LangPill() {
    val c = Q.c
    val ar = LocalConfiguration.current.locales[0].language == "ar"
    val shape = RoundedCornerShape(20.dp)
    Row(Modifier.clip(shape).background(c.s1).border(1.dp, c.line, shape).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        @Composable
        fun Seg(t: String, on: Boolean, tag: String) {
            Box(
                Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(16.dp))
                    .then(if (on) Modifier.padding(vertical = 7.dp).background(c.tx, RoundedCornerShape(16.dp)) else Modifier)
                    .clickable(role = Role.Tab) { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Text(t, color = if (on) c.ink else c.mu, fontSize = 13.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium) }
        }
        Seg("عربي", ar, "ar")
        Seg("EN", !ar, "en")
    }
}

@Composable
private fun OrbitArt(vm: MainVM) {
    val c = Q.c
    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2
            val cy = size.height / 2
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 16f))
            drawCircle(c.line, 44.dp.toPx(), Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
            drawCircle(c.line, 72.dp.toPx(), Offset(cx, cy), style = Stroke(1.5.dp.toPx(), pathEffect = dash))
            drawCircle(c.line, 100.dp.toPx(), Offset(cx, cy), style = Stroke(1.5.dp.toPx(), pathEffect = dash))
            val tile = 64.dp.toPx()
            drawRoundRect(c.s2, Offset(cx - tile / 2, cy - tile / 2), Size(tile, tile), CornerRadius(22.dp.toPx()))
            drawRoundRect(c.line, Offset(cx - tile / 2, cy - tile / 2), Size(tile, tile), CornerRadius(22.dp.toPx()), style = Stroke(1.dp.toPx()))
            val g = 36.dp.toPx()
            val gw = g * 0.09f
            val gcx = cx
            val gcy = cy - g / 2 + g * 0.78f
            for (r in listOf(0.22f, 0.4f, 0.58f)) {
                val rr = g * r
                drawArc(c.mu, -135f, 90f, false, Offset(gcx - rr, gcy - rr), Size(rr * 2, rr * 2), style = Stroke(gw, cap = StrokeCap.Round))
            }
            drawCircle(c.mu, gw * 0.9f, Offset(gcx, gcy))
            val a = Offset(cx - 22.dp.toPx(), cy + 22.dp.toPx())
            val b = Offset(cx + 22.dp.toPx(), cy - 22.dp.toPx())
            drawLine(c.s2, a, b, 9.dp.toPx(), StrokeCap.Round)
            drawLine(c.coral, a, b, 4.5.dp.toPx(), StrokeCap.Round)
        }
        val spots = listOf(-86 to -52, 92 to -44, 98 to 46, -92 to 50)
        vm.apps.take(4).forEachIndexed { i, app ->
            Box(Modifier.offset(spots[i].first.dp, spots[i].second.dp)) { AppIcon(app.icon, 36.dp) }
        }
    }
}

@Composable
fun OnboardingScreen(vm: MainVM) {
    val c = Q.c
    Column(
        Modifier.fillMaxSize().background(c.bg).verticalScroll(rememberScrollState()).padding(20.dp, 12.dp, 20.dp, 20.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Brand(); LangPill()
        }
        OrbitArt(vm)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.onb_title), color = c.tx, fontSize = 31.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold, fontFamily = Display)
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.onb_sub), color = c.mu, fontSize = 15.sp, lineHeight = 24.sp)
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Feature(stringResource(R.string.onb_f1), stringResource(R.string.onb_f1s)) { Icon(Icons.Filled.Lock, null, tint = c.mint, modifier = Modifier.size(22.dp)) }
            Feature(stringResource(R.string.onb_f2), stringResource(R.string.onb_f2s)) { WifiGlyph(c.mint, 24.dp) }
            Feature(stringResource(R.string.onb_f3), stringResource(R.string.onb_f3s)) { Icon(Icons.Filled.Notifications, null, tint = c.mint, modifier = Modifier.size(22.dp)) }
        }
        Spacer(Modifier.height(28.dp))
        Box(
            Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp)).background(c.mint)
                .clickable(role = Role.Button) { vm.finishOnboarding() },
            contentAlignment = Alignment.Center,
        ) { Text(stringResource(R.string.onb_cta), color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, fontFamily = Display) }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.onb_note), color = c.mu, fontSize = 12.5.sp, lineHeight = 19.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun Feature(title: String, sub: String, icon: @Composable () -> Unit) {
    val c = Q.c
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(c.s2), contentAlignment = Alignment.Center) { icon() }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = c.tx, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(sub, color = c.mu, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}
