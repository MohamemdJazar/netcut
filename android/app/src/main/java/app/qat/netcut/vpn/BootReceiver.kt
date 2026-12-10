package app.qat.netcut.vpn

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.qat.netcut.data.Store

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Store.get(context).autostart) Engine.sync(context)
    }
}
