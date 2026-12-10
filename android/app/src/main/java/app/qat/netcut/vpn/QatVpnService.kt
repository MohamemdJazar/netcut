package app.qat.netcut.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.VpnService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import app.qat.netcut.data.Store
import app.qat.netcut.R
import java.io.FileInputStream

/**
 * Black-hole VPN. Only the apps that must be blocked are routed into the tunnel
 * (addAllowedApplication); every packet read from the tunnel is dropped, so those apps
 * have no internet while all other apps keep using the normal network.
 */
class QatVpnService : VpnService() {
    private val handler = Handler(Looper.getMainLooper())
    private var tun: ParcelFileDescriptor? = null
    private var reader: Thread? = null
    private var current: Set<String> = emptySet()

    private val tick = object : Runnable {
        override fun run() {
            val bg = Store.get(this@QatVpnService).bgRule.isNotEmpty()
            Engine.foreground = if (bg) UsageAccess.foreground(this@QatVpnService) else null
            refresh()
            handler.postDelayed(this, if (bg) 5_000 else 30_000)
        }
    }
    private val screenCb = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { handler.removeCallbacks(tick); handler.post(tick) }
    }
    private val netCb = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(n: Network, c: NetworkCapabilities) { handler.post { refresh() } }
        override fun onLost(n: Network) { handler.post { refresh() } }
    }

    override fun onCreate() {
        super.onCreate()
        running = true
        getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(netCb)
        ContextCompat.registerReceiver(
            this, screenCb,
            IntentFilter().apply { addAction(Intent.ACTION_SCREEN_ON); addAction(Intent.ACTION_SCREEN_OFF) },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        handler.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground()
        refresh()
        return START_STICKY
    }

    private fun startInForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("qat", getString(R.string.app_name), NotificationManager.IMPORTANCE_MIN)
        )
        val n: Notification = NotificationCompat.Builder(this, "qat")
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notif_text))
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
    }

    private fun refresh() {
        val want = Engine.blockedNow(this)
        if (want == current && (tun != null || want.isEmpty())) return
        if (want.isEmpty()) { closeTunnel(); current = want; return }

        val b = Builder()
            .setSession(getString(R.string.app_name))
            .addAddress("10.17.0.1", 32)
            .addAddress("fd17:17::1", 128)
            .addRoute("0.0.0.0", 0)
            .addRoute("::", 0)
            .setMtu(1500)
            .setBlocking(true)
        var added = 0
        want.forEach { pkg -> runCatching { b.addAllowedApplication(pkg); added++ } }
        // With zero allowed apps the tunnel would capture EVERY app, so never establish it then.
        if (added == 0) { closeTunnel(); current = want; return }

        val fresh = runCatching { b.establish() }.getOrNull() ?: return
        closeTunnel()
        tun = fresh
        current = want
        reader = Thread {
            val input = FileInputStream(fresh.fileDescriptor)
            val buf = ByteArray(32767)
            try {
                while (!Thread.currentThread().isInterrupted) {
                    if (input.read(buf) < 0) break // read and drop: the black hole
                }
            } catch (_: Exception) { }
        }.also { it.isDaemon = true; it.start() }
    }

    private fun closeTunnel() {
        reader?.interrupt(); reader = null
        runCatching { tun?.close() }; tun = null
    }

    override fun onRevoke() {
        closeTunnel(); current = emptySet()
        stopSelf()
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        runCatching { getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(netCb) }
        runCatching { unregisterReceiver(screenCb) }
        closeTunnel()
        super.onDestroy()
    }

    companion object {
        @Volatile var running = false
    }
}
