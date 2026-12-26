package dev.roy.vtuber

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import android.widget.Toast
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.absoluteValue

val metricNames = linkedMapOf(
    "subs" to "订阅数", "views" to "视频播放", "listeners" to "每月听众",
    "followers" to "关注者", "originals" to "原创曲播放", "streams" to "直播场次", "duration" to "直播时长",
)
val categories = linkedMapOf("original" to "原创", "cover" to "翻唱", "karaoke" to "歌回", "all" to "全部")
fun sourceFor(metric: String) = when (metric) {
    "listeners", "followers" -> "Hololive Spotify Stats"
    "originals" -> "VTUBER CHART LOG · 含合作曲"
    "streams", "duration" -> "Holodex · 完结直播"
    else -> "DigitalCreators"
}

fun exact(n: Long): String = String.format(Locale.US, "%,d", n)
fun compact(n: Long): String {
    val a = n.absoluteValue
    val digits = when {
        a >= 100_000_000L -> 8
        a >= 10_000L -> 4
        else -> 0
    }
    val number = BigDecimal.valueOf(a, digits).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    return (if (n < 0) "−" else "") + number + when (digits) { 8 -> " 亿"; 4 -> " 万"; else -> "" }
}
fun signed(n: Long, short: Boolean = true): String {
    val sign = when { n > 0 -> "+"; n < 0 -> "−"; else -> "" }
    return sign + if (short) compact(n.absoluteValue) else exact(n.absoluteValue)
}
fun displayScore(n: Long, metric: String, growth: Boolean): String = when {
    metric == "duration" -> String.format(Locale.US, "%.1f 小时", n / 3600.0)
    metric == "streams" -> "$n 场"
    growth -> signed(n)
    else -> compact(n)
}
fun clock(time: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofPattern("MM/dd HH:mm", Locale.US).withZone(zone).format(Instant.ofEpochSecond(time))

fun timestamp(sec: Int): String {
    val minutes = (sec / 60 % 60).toString().padStart(2, '0')
    val seconds = (sec % 60).toString().padStart(2, '0')
    return (if (sec >= 3600) (sec / 3600).toString() + ":" else "") + "$minutes:$seconds"
}

fun youtube(video: String, start: Int = 0, music: Boolean = false): String {
    val site = if (music) "music" else "www"
    val offset = if (start > 0) "&t=$start" else ""
    return "https://$site.youtube.com/watch?v=$video$offset"
}
fun thumbnail(video: String) = "https://i.ytimg.com/vi/$video/mqdefault.jpg"

private val allowedHosts = setOf(
    "www.youtube.com", "music.youtube.com", "open.spotify.com", "hololive.hololivepro.com",
    "holodex.net", "docs.holodex.net", "vtuber.lunaety.com", "digitalcreators.jp",
    "holo-spotify-stats.jirikunes.eu", "schedule.hololive.tv", "github.com",
)
fun Context.openSite(url: String) {
    val uri = url.toUri()
    if (uri.scheme != "https" || uri.host !in allowedHosts || uri.userInfo != null || uri.port != -1) return
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "请先安装可打开此链接的官方应用或浏览器", Toast.LENGTH_LONG).show()
    }
}
