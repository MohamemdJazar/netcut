package app.qat.netcut.ui

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.Formatter
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import app.qat.netcut.R
import app.qat.netcut.data.Schedule
import app.qat.netcut.vpn.QatVpnService
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
fun QatRoot(vm: MainVM) {
    val c = Q.c
    BackHandler(vm.detail != null) { vm.detail = null }
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Box(Modifier.weight(1f)) {
            val d = vm.detail
            if (d != null) DetailScreen(vm, d)
            else when (vm.tab) {
                0 -> HomeScreen(vm)
                1 -> SchedulesScreen(vm)
                2 -> UsageScreen(vm)
                else -> SettingsScreen(vm)
            }
        }
        if (vm.detail == null) TabBar(vm)
    }
}

private val ChartIcon: ImageVector = materialIcon(name = "Chart") {
    materialPath {
        moveTo(5f, 9.2f); horizontalLineToRelative(3f); verticalLineTo(19f); horizontalLineTo(5f); close()
        moveTo(10.6f, 5f); horizontalLineToRelative(2.8f); verticalLineTo(19f); horizontalLineToRelative(-2.8f); close()
        moveTo(16.2f, 13f); horizontalLineTo(19f); verticalLineToRelative(6f); horizontalLineToRelative(-2.8f); close()
    }
}

@Composable
private fun TabBar(vm: MainVM) {
    val c = Q.c
    Row(
        Modifier.fillMaxWidth().background(c.s1).border(1.dp, c.line, RoundedCornerShape(0.dp)).padding(horizontal = 12.dp),
    ) {
        @Composable
        fun Tab(i: Int, icon: ImageVector, label: String) {
            val on = vm.tab == i
            Column(
                Modifier.weight(1f).heightIn(min = 64.dp).clickable(role = Role.Tab) { vm.tab = i },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Icon(icon, null, tint = if (on) c.mint else c.mu, modifier = Modifier.size(24.dp))
                Text(label, color = if (on) c.mint else c.mu, fontSize = 11.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium)
            }
        }
        Tab(0, Icons.Filled.List, stringResource(R.string.tab_apps))
        Tab(1, Icons.Filled.Notifications, stringResource(R.string.tab_schedules))
        Tab(2, ChartIcon, stringResource(R.string.tab_usage))
        Tab(3, Icons.Filled.Settings, stringResource(R.string.tab_settings))
    }
}

@Composable
fun Brand() {
    val c = Q.c
    Row(Modifier.heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Image(painterResource(R.drawable.ic_logo), null, Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)))
        Text(stringResource(R.string.app_name), color = c.tx, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, fontFamily = Display)
    }
}

@Composable
fun Title(text: String) {
    Text(text, color = Q.c.tx, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, fontFamily = Display)
}

// ───────────────────────── Home ─────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: MainVM) {
    val c = Q.c
    val nf = remember { NumberFormat.getInstance() }
    val ctx = LocalContext.current
    val total = vm.apps.size
    val cut = vm.apps.count { vm.isCut(it.pkg) }
    val needsVpn = !vm.vpnOk && (vm.bw.isNotEmpty() || vm.bd.isNotEmpty() || vm.schedules.any { it.enabled })
    var confirm by remember { mutableStateOf(false) }

    val list = vm.apps.filter {
        when (vm.filter) { Filter.All -> true; Filter.Cut -> vm.isCut(it.pkg); Filter.Online -> !vm.isCut(it.pkg) }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Brand() }
        vm.update?.let { up ->
            item {
                Row(
                    Modifier.fillMaxWidth().card().background(c.s2).padding(start = 14.dp, top = 6.dp, end = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(stringResource(R.string.update_available, up.version), color = c.tx, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(up.url))) }) { Text(stringResource(R.string.update_get), color = c.mint, fontWeight = FontWeight.SemiBold) }
                    TextButton(onClick = { vm.dismissUpdate() }) { Text(stringResource(R.string.update_later), color = c.mu) }
                }
            }
        }
        if (needsVpn) item {
            Row(
                Modifier.fillMaxWidth().card().background(c.coralBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.vpn_needed), color = c.coralText, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.sync() }) { Text(stringResource(R.string.vpn_allow), color = c.coralText, fontWeight = FontWeight.SemiBold) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().card(24.dp).padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Ring(if (total == 0) 0f else cut.toFloat() / total, nf.format(cut), stringResource(R.string.ring_cut))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val (t, s) = when {
                            cut == 0 -> stringResource(R.string.hero_all) to stringResource(R.string.hero_all_s)
                            cut == total -> stringResource(R.string.hero_none) to stringResource(R.string.hero_none_s)
                            else -> stringResource(R.string.hero_some, nf.format(cut), nf.format(total)) to stringResource(R.string.hero_some_s)
                        }
                        Text(t, color = c.tx, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp, fontFamily = Display)
                        Text(s, color = c.mu, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
                val canCut = cut < total
                PrimaryButton(
                    stringResource(if (canCut) R.string.cut_all else R.string.restore_all),
                    if (canCut) c.coral else c.mint,
                    { if (canCut) confirm = true else vm.cutAll(false) },
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("${stringResource(R.string.chip_all)} ${nf.format(total)}", vm.filter == Filter.All) { vm.filter = Filter.All }
                Chip("${stringResource(R.string.chip_cut)} ${nf.format(cut)}", vm.filter == Filter.Cut) { vm.filter = Filter.Cut }
                Chip("${stringResource(R.string.chip_on)} ${nf.format(total - cut)}", vm.filter == Filter.Online) { vm.filter = Filter.Online }
            }
        }
        items(list, key = { it.pkg }) { a ->
            val wCut = a.pkg in vm.bw
            val dCut = a.pkg in vm.bd
            val full = wCut && dCut
            Column(Modifier.fillMaxWidth().card(18.dp).padding(horizontal = 14.dp).padding(top = 4.dp, bottom = 12.dp)) {
                Row(Modifier.heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f).heightIn(min = 48.dp).clickable { vm.detail = a.pkg },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppIcon(a.icon)
                        Column(Modifier.weight(1f, fill = false)) {
                            Text(a.label, color = c.tx, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            val (sub, col) = when {
                                full -> stringResource(R.string.cut) to c.coralText
                                wCut -> stringResource(R.string.wifi_cut) to c.coralText
                                dCut -> stringResource(R.string.data_cut) to c.coralText
                                else -> stringResource(R.string.online) to c.mu
                            }
                            Text(sub, color = col, fontSize = 12.5.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.mu, modifier = Modifier.size(20.dp))
                    }
                    QSwitch(!full, a.label) { online -> vm.setRule(a.pkg, wifi = !online, data = !online) }
                }
                FlowRow(
                    Modifier.fillMaxWidth().padding(start = 56.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NetChip(stringResource(R.string.wifi_short), !wCut) { vm.setRule(a.pkg, wifi = !wCut) }
                    NetChip(stringResource(R.string.data_short), !dCut) { vm.setRule(a.pkg, data = !dCut) }
                    if (!a.isSystem) {
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            Modifier.heightIn(min = 40.dp).clip(shape).border(1.dp, c.coralLine, shape)
                                .clickable(role = Role.Button) {
                                    ctx.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:" + a.pkg)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(stringResource(R.string.uninstall), color = c.coralText, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }

    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        containerColor = c.s1,
        title = { Text(stringResource(R.string.confirm_title), color = c.tx) },
        text = { Text(stringResource(R.string.confirm_body), color = c.mu) },
        confirmButton = { TextButton(onClick = { confirm = false; vm.cutAll(true) }) { Text(stringResource(R.string.confirm_yes), color = c.coralText) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel), color = c.mu) } },
    )
}

@Composable
private fun NetChip(label: String, allowed: Boolean, onClick: () -> Unit) {
    val c = Q.c
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.heightIn(min = 40.dp).clip(shape)
            .background(if (allowed) c.s2 else c.coralBg)
            .border(1.dp, if (allowed) c.line else c.coralLine, shape)
            .clickable(role = Role.Switch, onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(if (allowed) c.mint else c.coral))
        Text(label, color = if (allowed) c.tx else c.coralText, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
    }
}

// ───────────────────────── Detail ─────────────────────────

@Composable
fun DetailScreen(vm: MainVM, pkg: String) {
    val c = Q.c
    val a = vm.apps.firstOrNull { it.pkg == pkg } ?: run { vm.detail = null; return }
    val wifiOn = pkg !in vm.bw
    val dataOn = pkg !in vm.bd
    val online = wifiOn || dataOn

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp, 12.dp, 20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.heightIn(min = 44.dp).clickable { vm.detail = null }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = c.mu)
            Text(stringResource(R.string.back), color = c.mu, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AppIcon(a.icon, 64.dp)
            Column {
                Text(a.label, color = c.tx, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                Text(a.pkg, color = c.mu, fontSize = 12.sp)
            }
        }
        val shape = RoundedCornerShape(22.dp)
        Row(
            Modifier.fillMaxWidth().clip(shape).background(if (online) c.s1 else c.coralBg)
                .border(1.dp, if (online) c.line else c.coralLine, shape).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(if (online) R.string.detail_on else R.string.detail_off), color = if (online) c.mint else c.coralText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(stringResource(if (online) R.string.detail_on_s else R.string.detail_off_s), color = c.mu, fontSize = 12.5.sp, lineHeight = 18.sp)
            }
            QSwitch(online, a.label) { on -> vm.setRule(pkg, wifi = !on, data = !on) }
        }
        Label(stringResource(R.string.conn_type))
        Column(Modifier.fillMaxWidth().card()) {
            SwitchRow(stringResource(R.string.wifi), stringResource(R.string.wifi_s), wifiOn) { vm.setRule(pkg, wifi = !it) }
            HorizontalDivider(color = c.line, modifier = Modifier.padding(horizontal = 16.dp))
            SwitchRow(stringResource(R.string.data), stringResource(R.string.data_s), dataOn) { vm.setRule(pkg, data = !it) }
        }
        Label(stringResource(R.string.rules))
        val ctx = LocalContext.current
        Column(Modifier.fillMaxWidth().card()) {
            SwitchRow(stringResource(R.string.rule_bg), stringResource(R.string.rule_bg_s), pkg in vm.bgSet) { on ->
                vm.setBgRule(pkg, on)
                if (on && !vm.usageGranted) ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            HorizontalDivider(color = c.line, modifier = Modifier.padding(horizontal = 16.dp))
            SwitchRow(stringResource(R.string.rule_screen), stringResource(R.string.rule_screen_s), pkg in vm.soSet) { vm.setScreenRule(pkg, it) }
        }
        if (pkg in vm.bgSet && !vm.usageGranted) {
            Text(stringResource(R.string.usage_perm_body), color = c.coralText, fontSize = 12.5.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun SwitchRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = Q.c
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = c.tx, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = c.mu, fontSize = 12.5.sp)
        }
        QSwitch(checked, title, onChange)
    }
}

// ───────────────────────── Schedules ─────────────────────────

private fun fmtTime(min: Int): String =
    LocalTime.of(min / 60, min % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

private fun dayLetter(i: Int): String =
    DayOfWeek.of(i + 1).getDisplayName(TextStyle.NARROW, Locale.getDefault())

@Composable
private fun DayDots(days: Int, onToggle: ((Int) -> Unit)? = null) {
    val c = Q.c
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (i in 0..6) {
            val on = (days shr i) and 1 == 1
            val m = Modifier.size(if (onToggle != null) 36.dp else 26.dp).clip(CircleShape)
                .then(if (on) Modifier.background(c.mint) else Modifier.border(1.dp, c.line, CircleShape))
                .then(if (onToggle != null) Modifier.clickable { onToggle(i) } else Modifier)
            Box(m, contentAlignment = Alignment.Center) {
                Text(dayLetter(i), color = if (on) c.ink else c.mu, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun SchedulesScreen(vm: MainVM) {
    val c = Q.c
    val nf = remember { NumberFormat.getInstance() }
    var editing by remember { mutableStateOf<Schedule?>(null) }
    var isNew by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Brand() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Title(stringResource(R.string.sched_title))
                Text(stringResource(R.string.sched_sub), color = c.mu, fontSize = 14.sp, lineHeight = 21.sp)
            }
        }
        items(vm.schedules, key = { it.id }) { s ->
            Column(
                Modifier.fillMaxWidth().card(22.dp).clickable { editing = s; isNew = false }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s.name, color = c.tx, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("${fmtTime(s.startMin)} – ${fmtTime(s.endMin)}", color = c.mu, fontSize = 13.5.sp)
                    }
                    QSwitch(s.enabled, s.name) { on -> vm.saveSchedules(vm.schedules.map { if (it.id == s.id) it.copy(enabled = on) else it }) }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    DayDots(s.days)
                    Text(stringResource(R.string.apps_count, nf.format(s.pkgs.size)), color = c.mu, fontSize = 12.5.sp)
                }
            }
        }
        item {
            val shape = RoundedCornerShape(18.dp)
            Row(
                Modifier.fillMaxWidth().height(54.dp).clip(shape).border(1.5.dp, c.line, shape).clickable {
                    editing = Schedule(UUID.randomUUID().toString(), "", 23 * 60, 6 * 60, 127, emptySet(), true); isNew = true
                },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Filled.Add, null, tint = c.mint)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.add_sched), color = c.tx, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }

    editing?.let { init ->
        ScheduleEditor(vm, init, isNew, onDismiss = { editing = null })
    }
}

@Composable
private fun ScheduleEditor(vm: MainVM, init: Schedule, isNew: Boolean, onDismiss: () -> Unit) {
    val c = Q.c
    val ctx = LocalContext.current
    val defaultName = stringResource(R.string.sched_default)
    var name by remember { mutableStateOf(init.name) }
    var start by remember { mutableIntStateOf(init.startMin) }
    var end by remember { mutableIntStateOf(init.endMin) }
    var days by remember { mutableIntStateOf(init.days) }
    var pkgs by remember { mutableStateOf(init.pkgs) }

    fun pick(initial: Int, set: (Int) -> Unit) {
        TimePickerDialog(ctx, { _, h, m -> set(h * 60 + m) }, initial / 60, initial % 60, DateFormat.is24HourFormat(ctx)).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.s1,
        title = { Text(stringResource(R.string.tab_schedules), color = c.tx) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    label = { Text(stringResource(R.string.name)) }, modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { pick(start) { start = it } }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("${stringResource(R.string.from)} ${fmtTime(start)}", color = c.tx, fontSize = 13.sp)
                    }
                    OutlinedButton(onClick = { pick(end) { end = it } }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("${stringResource(R.string.to)} ${fmtTime(end)}", color = c.tx, fontSize = 13.sp)
                    }
                }
                Label(stringResource(R.string.days))
                DayDots(days) { i -> days = days xor (1 shl i) }
                Label(stringResource(R.string.pick_apps))
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    LazyColumn {
                        items(vm.apps, key = { it.pkg }) { a ->
                            val on = a.pkg in pkgs
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { pkgs = if (on) pkgs - a.pkg else pkgs + a.pkg },
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Checkbox(checked = on, onCheckedChange = null)
                                AppIcon(a.icon, 32.dp)
                                Text(a.label, color = c.tx, fontSize = 14.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val s = init.copy(name = name.ifBlank { defaultName }, startMin = start, endMin = end, days = days, pkgs = pkgs)
                vm.saveSchedules(if (isNew) vm.schedules + s else vm.schedules.map { if (it.id == s.id) s else it })
                onDismiss()
            }) { Text(stringResource(R.string.save), color = c.mint, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            Row {
                if (!isNew) TextButton(onClick = { vm.saveSchedules(vm.schedules.filter { it.id != init.id }); onDismiss() }) {
                    Text(stringResource(R.string.delete), color = c.coralText)
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = c.mu) }
            }
        },
    )
}

// ───────────────────────── Usage ─────────────────────────

@Composable
fun UsageScreen(vm: MainVM) {
    val c = Q.c
    val ctx = LocalContext.current
    LaunchedEffect(vm.tab, vm.apps.size) { if (vm.usageGranted && vm.apps.isNotEmpty()) vm.loadUsage() }
    val DATA = Color(0xFF5AB8FF)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Brand() }
        item { Title(stringResource(R.string.usage_title)) }
        val u = vm.usage
        if (!vm.usageGranted) item {
            Column(Modifier.fillMaxWidth().card(22.dp).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.usage_perm_title), color = c.tx, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.usage_perm_body), color = c.mu, fontSize = 13.5.sp, lineHeight = 20.sp)
                PrimaryButton(stringResource(R.string.usage_perm_btn), c.mint, {
                    ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                })
            }
        } else if (u == null || u.total == 0L) item {
            Text(stringResource(R.string.usage_empty), color = c.mu, fontSize = 14.sp)
        } else {
            item {
                Column(Modifier.fillMaxWidth().card(24.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.usage_period), color = c.mu, fontSize = 13.sp)
                    Text(Formatter.formatFileSize(ctx, u.total), color = c.tx, fontSize = 34.sp, fontWeight = FontWeight.SemiBold, fontFamily = Display)
                    val maxDay = (u.days.maxOrNull() ?: 1L).coerceAtLeast(1L)
                    Row(Modifier.fillMaxWidth().height(84.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        u.days.forEachIndexed { i, b ->
                            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                val h = (56 * (b.toFloat() / maxDay)).coerceAtLeast(3f)
                                Box(Modifier.width(24.dp).height(h.dp).clip(RoundedCornerShape(8.dp)).background(c.mint.copy(alpha = if (i == u.days.lastIndex) 1f else 0.42f)))
                                Spacer(Modifier.height(6.dp))
                                Text(u.dayNames[i].dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()), color = c.mu, fontSize = 11.5.sp)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(u.wifi.coerceAtLeast(1L).toFloat()).fillMaxHeight().background(c.mint))
                        Box(Modifier.weight(u.data.coerceAtLeast(1L).toFloat()).fillMaxHeight().background(DATA))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(c.mint))
                            Text("${stringResource(R.string.wifi_short)} · ${Formatter.formatFileSize(ctx, u.wifi)}", color = c.tx, fontSize = 12.5.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(DATA))
                            Text("${stringResource(R.string.data)} · ${Formatter.formatFileSize(ctx, u.data)}", color = c.tx, fontSize = 12.5.sp)
                        }
                    }
                }
            }
            item { Label(stringResource(R.string.top_apps)) }
            val maxApp = (u.top.firstOrNull()?.bytes ?: 1L).coerceAtLeast(1L)
            items(u.top, key = { it.app.pkg }) { t ->
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppIcon(t.app.icon, 40.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(t.app.label, color = c.tx, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                                if (vm.isCut(t.app.pkg)) {
                                    val sh = RoundedCornerShape(10.dp)
                                    Text(stringResource(R.string.chip_cut), color = c.coralText, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.border(1.dp, c.coralLine, sh).padding(horizontal = 8.dp, vertical = 1.dp))
                                }
                            }
                            Text(Formatter.formatFileSize(ctx, t.bytes), color = c.mu, fontSize = 13.5.sp)
                        }
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.s2)) {
                            Box(Modifier.fillMaxWidth(t.bytes.toFloat() / maxApp).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(c.mint))
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── Settings ─────────────────────────

@Composable
fun SettingsScreen(vm: MainVM) {
    val c = Q.c
    val ctx = LocalContext.current
    val lang = LocalConfiguration.current.locales[0].language
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0" }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp, 12.dp, 20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Brand()
        Title(stringResource(R.string.settings_title))
        Label(stringResource(R.string.language))
        Column(Modifier.fillMaxWidth().card().padding(10.dp)) {
            Segmented(listOf("عربي", "English"), if (lang == "ar") 0 else 1) { i ->
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(if (i == 0) "ar" else "en"))
            }
        }
        Label(stringResource(R.string.appearance))
        Column(Modifier.fillMaxWidth().card().padding(10.dp)) {
            Segmented(
                listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_dark), stringResource(R.string.theme_light)),
                vm.theme,
            ) { vm.updateTheme(it) }
        }
        Label(stringResource(R.string.protection))
        Column(Modifier.fillMaxWidth().card()) {
            SwitchRow(stringResource(R.string.autostart), stringResource(R.string.autostart_s), vm.autostart) { vm.updateAutostart(it) }
        }
        Label(stringResource(R.string.about))
        Column(Modifier.fillMaxWidth().card().padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.vpn_status), color = c.tx, fontSize = 15.sp)
                val active = QatVpnService.running
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (active) c.mint else c.mu))
                    Text(stringResource(if (active) R.string.active else R.string.idle), color = if (active) c.mint else c.mu, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider(color = c.line)
            Row(Modifier.fillMaxWidth().heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.version), color = c.tx, fontSize = 15.sp)
                Text(version, color = c.mu, fontSize = 15.sp)
            }
        }
    }
}
