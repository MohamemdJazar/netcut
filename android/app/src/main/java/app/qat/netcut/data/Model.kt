package app.qat.netcut.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime

/** days: bit 0 = Monday ... bit 6 = Sunday */
data class Schedule(
    val id: String,
    val name: String,
    val startMin: Int,
    val endMin: Int,
    val days: Int,
    val pkgs: Set<String>,
    val enabled: Boolean,
) {
    fun isActive(now: LocalDateTime): Boolean {
        if (!enabled) return false
        val m = now.hour * 60 + now.minute
        val today = now.dayOfWeek.value - 1
        val yesterday = (today + 6) % 7
        fun on(d: Int) = (days shr d) and 1 == 1
        return if (startMin <= endMin) {
            on(today) && m >= startMin && m < endMin
        } else {
            (on(today) && m >= startMin) || (on(yesterday) && m < endMin)
        }
    }
}

class Store private constructor(ctx: Context) {
    private val p = ctx.applicationContext.getSharedPreferences("qat", Context.MODE_PRIVATE)

    var blockedWifi: Set<String>
        get() = p.getStringSet("bw", emptySet())!!.toSet()
        set(v) { p.edit().putStringSet("bw", v).apply() }

    var blockedData: Set<String>
        get() = p.getStringSet("bd", emptySet())!!.toSet()
        set(v) { p.edit().putStringSet("bd", v).apply() }

    var bgRule: Set<String>
        get() = p.getStringSet("bg", emptySet())!!.toSet()
        set(v) { p.edit().putStringSet("bg", v).apply() }

    var screenOffRule: Set<String>
        get() = p.getStringSet("so", emptySet())!!.toSet()
        set(v) { p.edit().putStringSet("so", v).apply() }

    /** 0 = system, 1 = dark, 2 = light */
    var theme: Int
        get() = p.getInt("theme", 0)
        set(v) { p.edit().putInt("theme", v).apply() }

    var onboarded: Boolean
        get() = p.getBoolean("onboarded", false)
        set(v) { p.edit().putBoolean("onboarded", v).apply() }

    var autostart: Boolean
        get() = p.getBoolean("autostart", true)
        set(v) { p.edit().putBoolean("autostart", v).apply() }

    var schedules: List<Schedule>
        get() = runCatching {
            val a = JSONArray(p.getString("sch", "[]"))
            (0 until a.length()).map { i ->
                val o = a.getJSONObject(i)
                val pk = o.getJSONArray("pkgs")
                Schedule(
                    o.getString("id"), o.getString("name"), o.getInt("s"), o.getInt("e"), o.getInt("d"),
                    (0 until pk.length()).map { pk.getString(it) }.toSet(), o.getBoolean("on"),
                )
            }
        }.getOrDefault(emptyList())
        set(v) {
            val a = JSONArray()
            v.forEach { s ->
                a.put(JSONObject().apply {
                    put("id", s.id); put("name", s.name); put("s", s.startMin); put("e", s.endMin)
                    put("d", s.days); put("on", s.enabled); put("pkgs", JSONArray(s.pkgs.toList()))
                })
            }
            p.edit().putString("sch", a.toString()).apply()
        }

    companion object {
        @Volatile private var inst: Store? = null
        fun get(ctx: Context): Store =
            inst ?: synchronized(this) { inst ?: Store(ctx.applicationContext).also { inst = it } }
    }
}
