package dev.roy.vtuber

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val Light = lightColorScheme(
    primary = Color(0xff1558bb), onPrimary = Color.White,
    primaryContainer = Color(0xffdceaff), onPrimaryContainer = Color(0xff062f70),
    secondary = Color(0xff435d84), secondaryContainer = Color(0xffdfebff),
    onSecondaryContainer = Color(0xff124584), background = Color(0xfff5f7fc),
    surface = Color(0xfff5f7fc), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xfff0f3f9), surfaceContainer = Color(0xffeaeff7),
    surfaceContainerHigh = Color(0xffe6ebf3), surfaceContainerHighest = Color(0xffdfe6f1),
    onSurface = Color(0xff131e30), onSurfaceVariant = Color(0xff536074), outlineVariant = Color(0xffdce3ee),
)
private val Dark = darkColorScheme(
    primary = Color(0xffa5c8ff), onPrimary = Color(0xff002e6b),
    primaryContainer = Color(0xff16458a), onPrimaryContainer = Color(0xffdbe9ff),
    secondaryContainer = Color(0xff273e63), onSecondaryContainer = Color(0xffdbeaff),
    background = Color(0xff0f131a), surface = Color(0xff0f131a),
    surfaceContainerLowest = Color(0xff181e29), surfaceContainerLow = Color(0xff1d2531),
    surfaceContainer = Color(0xff212938), surfaceContainerHigh = Color(0xff273044),
    surfaceContainerHighest = Color(0xff2d374b), onSurface = Color(0xffe9effd),
    onSurfaceVariant = Color(0xffb5c1d5), outlineVariant = Color(0xff324154),
)

@Composable
fun VTuberTheme(music: Boolean, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val system = remember(context, dark) {
        when {
            Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(context)
            Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(context)
            dark -> Dark
            else -> Light
        }
    }
    val colors = when {
        !music -> system
        Build.VERSION.SDK_INT >= 31 -> system.copy(
            primary = system.tertiary, onPrimary = system.onTertiary,
            primaryContainer = system.tertiaryContainer, onPrimaryContainer = system.onTertiaryContainer,
        )
        dark -> system.copy(
            primary = Color(0xffffb1c8), onPrimary = Color(0xff610025),
            primaryContainer = Color(0xff852444), onPrimaryContainer = Color(0xffffd9e3),
        )
        else -> system.copy(
            primary = Color(0xffb51e53), onPrimary = Color.White,
            primaryContainer = Color(0xffffdde8), onPrimaryContainer = Color(0xff76002e),
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
val palette: ColorScheme @Composable get() = MaterialTheme.colorScheme
val ink: Color @Composable get() = palette.onSurface
val muted: Color @Composable get() = palette.onSurfaceVariant
val accent: Color @Composable get() = palette.primary
val card: Color @Composable get() = palette.surfaceContainerLowest

@Composable
fun deltaColor(n: Long?): Color {
    val dark = palette.surface.luminance() < .35f
    return when {
        n == null || n == 0L -> muted
        n > 0 -> if (dark) Color(0xff66e0c2) else Color(0xff006d57)
        else -> if (dark) Color(0xffffa4ac) else Color(0xffb0223c)
    }
}

@Composable
fun Glyph(name: String, modifier: Modifier = Modifier, color: Color = LocalContentColor.current) {
    Canvas(modifier.size(24.dp)) {
        val k = size.minDimension / 24f
        fun p(x: Int, y: Int) = Offset(x * k, y * k)
        val stroke = Stroke(2 * k, cap = StrokeCap.Round)
        fun line(x: Int, y: Int, xx: Int, yy: Int, width: Float = 2f) =
            drawLine(color, p(x, y), p(xx, yy), width * k, StrokeCap.Round)
        when (name) {
            "now" -> {
                line(5, 19, 5, 12, 3.5f)
                line(12, 19, 12, 4, 3.5f)
                line(19, 19, 19, 8, 3.5f)
            }
            "music" -> {
                line(9, 17, 9, 6); line(9, 6, 20, 3, 3f); line(20, 3, 20, 14)
                drawCircle(color, 3.7f * k, p(6, 17)); drawCircle(color, 3.7f * k, p(17, 14))
            }
            "live" -> {
                drawCircle(color, 2.7f * k, center)
                for (r in listOf(6f, 10f)) for (a in listOf(-44f, 136f)) {
                    drawArc(color, a, 88f, false, center - Offset(r * k, r * k), Size(2 * r * k, 2 * r * k), style = stroke)
                }
            }
            "library" -> {
                drawCircle(color, 4 * k, p(12, 7), style = stroke)
                drawArc(color, 180f, 180f, false, p(4, 14), Size(16 * k, 12 * k), style = stroke)
                line(4, 20, 20, 20)
            }
            "pause" -> { line(8, 6, 8, 18, 4f); line(16, 6, 16, 18, 4f) }
            "play" -> drawPath(Path().apply { moveTo(k * 6, k * 3); lineTo(k * 20, k * 12); lineTo(k * 6, k * 21); close() }, color)
            "external" -> {
                line(12, 4, 20, 4); line(20, 4, 20, 12); line(20, 4, 9, 15)
                line(8, 6, 4, 6); line(4, 6, 4, 20); line(4, 20, 18, 20); line(18, 20, 18, 16)
            }
            "trend" -> { line(3, 18, 9, 10); line(9, 10, 14, 14); line(14, 14, 21, 5); line(16, 5, 21, 5); line(21, 5, 21, 10) }
            else -> drawRoundRect(color, cornerRadius = CornerRadius(k * 5), style = stroke)
        }
    }
}

@Composable
fun ActionIcon(icon: ImageVector, label: String, enabled: Boolean = true, tint: Color = ink, action: () -> Unit) {
    IconButton(onClick = action, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(icon, contentDescription = label, tint = if (enabled) tint else tint.copy(alpha = .34f))
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
private val images = Dispatchers.IO.limitedParallelism(3)

@Composable
fun Artwork(uri: String, modifier: Modifier, fallback: @Composable BoxScope.() -> Unit) {
    val context = LocalContext.current
    val path by produceState<String?>(null, uri) {
        value = null
        if (uri.isNotBlank()) {
            value = withContext(images) { NativeBridge.artwork(context.filesDir.absolutePath, uri) }.ifBlank { null }
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        var failed by remember(path) { mutableStateOf(false) }
        if (path == null || failed) fallback()
        path?.takeUnless { failed }?.let {
            AsyncImage(model = File(it), onError = { failed = true }, contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun personColor(artist: Artist): Color {
    val color = artist.color.takeIf { it.length == 6 }?.toLongOrNull(16)?.let { Color((it or 0xff000000).toInt()) }
    return if (color == null) accent else lerp(color, accent, .20f)
}

@Composable
fun Portrait(artist: Artist, size: Dp = 46.dp) {
    val base = personColor(artist)
    Artwork(artist.avatar, Modifier.sharedPortrait(artist.id).size(size).clip(CircleShape).background(lerp(card, base, .16f))) {
        Text(artist.name.take(1), color = ink, fontSize = (size.value * .4f).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Selector(options: List<Pair<String, String>>, selected: String, modifier: Modifier = Modifier, change: (String) -> Unit) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(RoundedCornerShape(20.dp))
        .background(palette.surfaceContainer).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for ((key, name) in options) {
            val on = key == selected
            val bg by animateColorAsState(if (on) card else Color.Transparent, label = "selected option")
            Surface(selected = on, onClick = { if (!on) change(key) },
                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp)
                    .semantics { role = Role.Tab }.testTag("choice-$key"),
                shape = RoundedCornerShape(16.dp), color = bg,
                contentColor = if (on) accent else muted,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 3.dp, vertical = 5.dp)) {
                    Text(name, fontSize = 14.sp, lineHeight = 18.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                        style = LocalTextStyle.current.copy(lineBreak = LineBreak.Heading),
                        textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun SmallMenu(text: String, options: List<Pair<String, String>>, selected: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }, contentPadding = PaddingValues(start = 10.dp, end = 3.dp)) {
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 145.dp))
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(19.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onChange(key) },
                    trailingIcon = { if (selected == key) Icon(Icons.Rounded.Check, "当前选择") })
            }
        }
    }
}

@Composable
fun Notice(ui: Ui, send: Send) {
    val issue = when {
        ui.warning -> "部分本地记录无法读写"
        ui.message != null -> ui.message
        ui.partial -> "数据未全部返回，仅显示已核实的记录"
        ui.missing > 0 -> "另有 " + ui.missing + " 场缺少时长，仅统计已知部分"
        else -> return
    }
    Surface(shape = RoundedCornerShape(16.dp), color = palette.errorContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp)) {
            Text(issue + if (ui.at > 0 && ui.message != null) " · 已保留缓存" else "",
                Modifier.weight(1f).padding(vertical = 10.dp).semantics { liveRegion = LiveRegionMode.Polite },
                fontSize = 13.sp, lineHeight = 19.sp, color = palette.onErrorContainer)
            if (!ui.busy) ActionIcon(Icons.Rounded.Refresh, "重试", tint = palette.onErrorContainer) { send("refresh") }
        }
    }
}

@Composable
fun EmptyState(title: String, subtitle: String, busy: Boolean = false, action: String? = null, retry: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 20.dp).testTag("empty"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (busy) CircularProgressIndicator(Modifier.size(32.dp), strokeWidth = 3.dp)
        else Glyph("trend", Modifier.size(34.dp), accent)
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ink)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (!busy && action != null) OutlinedButton(onClick = retry) { Text(action) }
    }
}
