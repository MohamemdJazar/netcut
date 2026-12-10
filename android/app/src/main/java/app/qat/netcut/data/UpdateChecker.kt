package app.qat.netcut.data

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** A newer GitHub release than the installed version. */
data class UpdateInfo(val version: String, val url: String)

object UpdateChecker {
    private const val REPO = "MohamemdJazar/netcut"

    /** Returns the newest release if it is newer than this install; null when up to date or offline. */
    fun check(ctx: Context): UpdateInfo? = runCatching {
        val current = ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: return null
        val c = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
        c.connectTimeout = 8000; c.readTimeout = 8000
        c.setRequestProperty("Accept", "application/vnd.github+json")
        if (c.responseCode != 200) return null
        val j = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
        val tag = j.getString("tag_name").removePrefix("v")
        if (!isNewer(tag, current)) return null
        val assets = j.optJSONArray("assets")
        var apk: String? = null
        if (assets != null) for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            if (a.getString("name").endsWith(".apk", true)) { apk = a.getString("browser_download_url"); break }
        }
        UpdateInfo(tag, apk ?: j.getString("html_url"))
    }.getOrNull()

    /** "1.10.0" > "1.9" by numeric parts; anything unparsable counts as 0. */
    fun isNewer(latest: String, current: String): Boolean {
        val a = latest.split('.', '-').map { it.toIntOrNull() ?: 0 }
        val b = current.split('.', '-').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
