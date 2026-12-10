package app.qat.netcut.ui

import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import java.time.LocalDate
import java.time.ZoneId

class TopApp(val app: AppItem, val bytes: Long)

class UsageData(
    val wifi: Long,
    val data: Long,
    val days: List<Long>,
    val dayNames: List<LocalDate>,
    val top: List<TopApp>,
) { val total get() = wifi + data }

object UsageLoader {
    fun load(ctx: Context, apps: List<AppItem>): UsageData {
        val nsm = ctx.getSystemService(NetworkStatsManager::class.java)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val dates = (6 downTo 0).map { today.minusDays(it.toLong()) }
        fun ms(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()
        val start = ms(dates.first())
        val end = System.currentTimeMillis()

        fun device(type: Int, s: Long, e: Long): Long = runCatching {
            nsm.querySummaryForDevice(type, null, s, e).let { it.rxBytes + it.txBytes }
        }.getOrDefault(0L)

        val days = dates.map { d ->
            val s = ms(d); val e = minOf(ms(d.plusDays(1)), end)
            device(ConnectivityManager.TYPE_WIFI, s, e) + device(ConnectivityManager.TYPE_MOBILE, s, e)
        }
        val wifi = device(ConnectivityManager.TYPE_WIFI, start, end)
        val data = device(ConnectivityManager.TYPE_MOBILE, start, end)

        val perUid = HashMap<Int, Long>()
        for (type in listOf(ConnectivityManager.TYPE_WIFI, ConnectivityManager.TYPE_MOBILE)) {
            runCatching {
                val st = nsm.querySummary(type, null, start, end)
                val b = NetworkStats.Bucket()
                while (st.hasNextBucket()) {
                    st.getNextBucket(b)
                    perUid[b.uid] = (perUid[b.uid] ?: 0L) + b.rxBytes + b.txBytes
                }
                st.close()
            }
        }
        val pm = ctx.packageManager
        val top = apps.mapNotNull { a ->
            val uid = runCatching { pm.getApplicationInfo(a.pkg, 0).uid }.getOrNull() ?: return@mapNotNull null
            val bytes = perUid[uid] ?: 0L
            if (bytes > 0) TopApp(a, bytes) else null
        }.sortedByDescending { it.bytes }.take(5)
        return UsageData(wifi, data, days, dates, top)
    }
}
