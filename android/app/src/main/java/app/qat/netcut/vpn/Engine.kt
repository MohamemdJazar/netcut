package app.qat.netcut.vpn

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.VpnService
import android.os.PowerManager
import androidx.core.content.ContextCompat
import app.qat.netcut.data.Store
import java.time.LocalDateTime

object Engine {
    /** Set by the service when "cut in background" rules exist. */
    @Volatile var foreground: String? = null

    const val WIFI = 1
    const val CELL = 2

    fun transport(ctx: Context): Int {
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return 0
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> CELL
            else -> 0
        }
    }

    /** Packages whose traffic must be dropped right now. */
    fun blockedNow(ctx: Context): Set<String> {
        val s = Store.get(ctx)
        val base = when (transport(ctx)) {
            WIFI -> s.blockedWifi
            CELL -> s.blockedData
            else -> s.blockedWifi + s.blockedData
        }
        val now = LocalDateTime.now()
        val scheduled = s.schedules.filter { it.isActive(now) }.flatMap { it.pkgs }
        val screenOn = ctx.getSystemService(PowerManager::class.java).isInteractive
        val offRule = if (screenOn) emptySet() else s.screenOffRule
        val bgRule = when {
            s.bgRule.isEmpty() || !UsageAccess.granted(ctx) -> emptySet()
            !screenOn -> s.bgRule
            else -> s.bgRule - (foreground ?: "")
        }
        return (base + scheduled + offRule + bgRule) - ctx.packageName
    }

    fun shouldRun(ctx: Context): Boolean {
        val s = Store.get(ctx)
        return s.blockedWifi.isNotEmpty() || s.blockedData.isNotEmpty() || s.bgRule.isNotEmpty() ||
            s.screenOffRule.isNotEmpty() || s.schedules.any { it.enabled }
    }

    /** Starts or stops the service to match the saved rules. Needs the VPN permission to have been granted. */
    fun sync(ctx: Context) {
        val intent = Intent(ctx, QatVpnService::class.java)
        if (shouldRun(ctx) && VpnService.prepare(ctx) == null) {
            runCatching { ContextCompat.startForegroundService(ctx, intent) }
        } else {
            ctx.stopService(intent)
        }
    }
}
