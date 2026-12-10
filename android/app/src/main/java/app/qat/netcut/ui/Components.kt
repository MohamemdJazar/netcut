package app.qat.netcut.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Modifier.card(radius: Dp = 20.dp): Modifier {
    val c = Q.c
    val s = RoundedCornerShape(radius)
    return this.clip(s).background(c.s1).border(1.dp, c.line, s)
}

@Composable
fun QSwitch(checked: Boolean, label: String, onChange: (Boolean) -> Unit) {
    val c = Q.c
    Box(
        Modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = label }
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
    ) {
        Box(
            Modifier
                .size(52.dp, 32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (checked) c.mint else c.offTrack)
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(if (checked) c.ink else c.coral))
        }
    }
}

@Composable
fun AppIcon(icon: ImageBitmap, size: Dp = 44.dp) {
    Image(
        bitmap = icon, contentDescription = null,
        modifier = Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)),
    )
}

@Composable
fun Ring(frac: Float, number: String, label: String) {
    val c = Q.c
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = 9.dp.toPx()
            val inset = w / 2
            val sz = Size(size.width - w, size.height - w)
            drawArc(c.s2, 0f, 360f, false, Offset(inset, inset), sz, style = Stroke(w))
            if (frac > 0f) drawArc(c.coral, -90f, 360f * frac, false, Offset(inset, inset), sz, style = Stroke(w, cap = StrokeCap.Butt))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(number, color = c.tx, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, fontFamily = Display)
            Text(label, color = c.mu, fontSize = 11.5.sp)
        }
    }
}

@Composable
fun Chip(text: String, active: Boolean, onClick: () -> Unit) {
    val c = Q.c
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (active) c.tx else c.s1)
            .border(1.dp, if (active) c.tx else c.line, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (active) c.ink else c.mu, fontSize = 13.5.sp, fontWeight = FontWeight.Medium) }
}

@Composable
fun PrimaryButton(text: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Q.c
    Box(
        modifier
            .fillMaxWidth().height(48.dp)
            .clip(RoundedCornerShape(15.dp)).background(color)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = c.ink, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = Q.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.s2).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, t ->
            val on = i == selected
            Box(
                Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) c.tx else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) { Text(t, color = if (on) c.ink else c.mu, fontSize = 14.5.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium) }
        }
    }
}

@Composable
fun Label(text: String) {
    Text(text, color = Q.c.mu, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
}
