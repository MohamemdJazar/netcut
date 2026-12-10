package app.qat.netcut.ui

import android.app.Application
import android.content.Intent
import android.net.VpnService
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.qat.netcut.data.Schedule
import app.qat.netcut.data.Store
import app.qat.netcut.data.UpdateChecker
import app.qat.netcut.data.UpdateInfo
import app.qat.netcut.vpn.Engine
import app.qat.netcut.vpn.UsageAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppItem(val pkg: String, val label: String, val icon: ImageBitmap, val isSystem: Boolean)

enum class Filter { All, Cut, Online }

class MainVM(private val app: Application) : AndroidViewModel(app) {
    private val store = Store.get(app)

    var apps by mutableStateOf<List<AppItem>>(emptyList())
    var bw by mutableStateOf(store.blockedWifi)
    var bd by mutableStateOf(store.blockedData)
    var schedules by mutableStateOf(store.schedules)
    var theme by mutableIntStateOf(store.theme)
    var autostart by mutableStateOf(store.autostart)
    var filter by mutableStateOf(Filter.All)
    var query by mutableStateOf("")
    var tab by mutableIntStateOf(0)
    var detail by mutableStateOf<String?>(null)
    var vpnIntent by mutableStateOf<Intent?>(null)
    var vpnOk by mutableStateOf(true)
    var bgSet by mutableStateOf(store.bgRule)
    var soSet by mutableStateOf(store.screenOffRule)
    var onboarded by mutableStateOf(store.onboarded)
    var usageGranted by mutableStateOf(false)
    var usage by mutableStateOf<UsageData?>(null)
    var update by mutableStateOf<UpdateInfo?>(null)
    private var lastUpdateCheck = 0L

    init {
        viewModelScope.launch(Dispatchers.IO) { apps = loadApps(); usageGranted = UsageAccess.granted(app); if (usageGranted) usage = runCatching { UsageLoader.load(app, apps) }.getOrNull() }
        checkUpdate()
        refreshVpn()
        Engine.sync(app)
    }

    private fun loadApps(): List<AppItem> {
        val pm = app.packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(main, 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != app.packageName }
            .map {
                AppItem(
                    it.activityInfo.packageName,
                    it.loadLabel(pm).toString(),
                    it.loadIcon(pm).toBitmap(96, 96).asImageBitmap(),
                    it.activityInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0,
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun isCut(pkg: String) = pkg in bw && pkg in bd

    fun setRule(pkg: String, wifi: Boolean? = null, data: Boolean? = null) {
        if (wifi != null) bw = if (wifi) bw + pkg else bw - pkg
        if (data != null) bd = if (data) bd + pkg else bd - pkg
        persistRules()
    }

    fun setBgRule(pkg: String, on: Boolean) {
        bgSet = if (on) bgSet + pkg else bgSet - pkg
        store.bgRule = bgSet; sync()
    }

    fun setScreenRule(pkg: String, on: Boolean) {
        soSet = if (on) soSet + pkg else soSet - pkg
        store.screenOffRule = soSet; sync()
    }

    /** Called when the app returns to the front: usage permission may have changed. */
    /** Looks for a newer GitHub release, at most once every 6 hours. Silent when offline. */
    private fun checkUpdate() {
        val now = System.currentTimeMillis()
        if (now - lastUpdateCheck < 6 * 3600_000L) return
        lastUpdateCheck = now
        viewModelScope.launch(Dispatchers.IO) { update = UpdateChecker.check(app) }
    }

    fun dismissUpdate() { update = null }

    fun onResume() {
        checkUpdate()
        refreshVpn()
        usageGranted = UsageAccess.granted(app)
        if (apps.isNotEmpty()) viewModelScope.launch(Dispatchers.IO) { apps = loadApps() }
        if (usageGranted && apps.isNotEmpty()) loadUsage()
    }

    fun loadUsage() {
        viewModelScope.launch(Dispatchers.IO) { usage = runCatching { UsageLoader.load(app, apps) }.getOrNull() }
    }

    fun cutAll(cut: Boolean) {
        val all = apps.map { it.pkg }.toSet()
        bw = if (cut) all else emptySet()
        bd = if (cut) all else emptySet()
        persistRules()
    }

    private fun persistRules() { store.blockedWifi = bw; store.blockedData = bd; sync() }

    fun saveSchedules(list: List<Schedule>) { schedules = list; store.schedules = list; sync() }

    fun finishOnboarding() { onboarded = true; store.onboarded = true }
    fun updateTheme(t: Int) { theme = t; store.theme = t }
    fun updateAutostart(v: Boolean) { autostart = v; store.autostart = v }

    fun refreshVpn() { vpnOk = VpnService.prepare(app) == null }

    /** Applies the rules; asks for the VPN permission first if it was never granted. */
    fun sync() {
        refreshVpn()
        if (Engine.shouldRun(app) && !vpnOk) vpnIntent = VpnService.prepare(app) else Engine.sync(app)
    }

    fun onVpnResult(ok: Boolean) {
        vpnIntent = null
        refreshVpn()
        if (ok) Engine.sync(app)
    }
}
