package dev.roy.vtuber

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun trackParts(t: Track, compactRow: Boolean = false) = listOfNotNull(
    categories[t.kind] ?: "歌曲",
    t.date?.replace("-", "."),
    t.views?.let { compact(it) + if (compactRow) "次" else " 次观看" },
    if (t.start > 0) timestamp(t.start) else null,
)

private fun trackInfo(t: Track) = trackParts(t).joinToString("  ·  ")

@Composable
private fun Cover(t: Track, modifier: Modifier) {
    // Abstract record icon when the provider has no available thumbnail.
    // No album art is inferred from a title or an original artist credit.
    val seed = t.video.hashCode().ushr(1)
    val shade = Color.hsl((seed % 360).toFloat(), .48f, .50f)
    val color = lerp(accent, shade, .48f)
    val dark = palette.surface.luminance() < .35f
    Artwork(if (t.video.length == 11) thumbnail(t.video) else "", modifier.clip(RoundedCornerShape(12.dp)).background(
        Brush.linearGradient(listOf(lerp(card, color, .19f), lerp(card, color, .50f)))
    )) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * .40f
            val vinyl = if (dark) Color(0xff0c101b) else Color(0xff232336)
            drawCircle(vinyl, radius)
            for (i in 0..3) drawCircle(Color.White.copy(.20f), radius * (.57f + i * .105f),
                style = Stroke(width = radius * .018f))
            for (i in 0..1) drawArc(Color.White.copy(.13f), startAngle = -75f + i * 180, sweepAngle = 33f,
                useCenter = true, topLeft = center - Offset(radius, radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2))
            drawCircle(lerp(color, Color.White, .24f), radius * .43f)
            drawCircle(vinyl, radius * .105f)
        }
    }
}

@Composable
fun TrackRow(t: Track, artist: String? = null, pick: () -> Unit) {
    Surface(onClick = pick, shape = RoundedCornerShape(20.dp), color = card,
        modifier = Modifier.fillMaxWidth().testTag("track-" + t.video + "-" + t.start)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Cover(t, Modifier.size(64.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(t.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                val label = artist ?: t.credit.takeIf { it.isNotBlank() }
                if (label != null) Text(label, color = muted, fontSize = 12.sp, lineHeight = 17.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                FlowRow(
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = trackInfo(t) },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Wrap at a field boundary so the unit stays with the view count.
                    for (field in trackParts(t, compactRow = true)) {
                        Text(field, fontSize = 12.sp, lineHeight = 17.sp, color = muted)
                    }
                }
            }
            Glyph("play", Modifier.size(21.dp).semantics { contentDescription = "查看播放选项" }, accent)
        }
    }
}

/** A persistent launch surface. Only the external provider can report playback state. */
@Composable
fun MiniPlayer(selection: Selection, send: Send, openSheet: () -> Unit) {
    val context = LocalContext.current
    val t = selection.track
    Box(Modifier.fillMaxWidth().background(card).padding(start = 10.dp, end = 10.dp, top = 7.dp)) {
        Surface(onClick = openSheet, shape = RoundedCornerShape(18.dp), color = palette.primaryContainer,
            modifier = Modifier.fillMaxWidth().testTag("mini-player")) {
            Row(Modifier.padding(start = 10.dp, end = 1.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Cover(t, Modifier.size(44.dp))
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(t.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 19.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(selection.label + "  ·  YouTube", fontSize = 12.sp, lineHeight = 17.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledIconButton(onClick = { context.openSite(youtube(t.video, t.start)) },
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "在 YouTube 打开所选歌曲" }) {
                    Glyph("play")
                }
                ActionIcon(Icons.Rounded.Close, "关闭所选曲目", tint = palette.onPrimaryContainer) { send("dismiss") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackSheet(selection: Selection, previous: Boolean, next: Boolean, send: Send, dismiss: () -> Unit) {
    val t = selection.track
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = dismiss, containerColor = card,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
            .padding(bottom = 20.dp).testTag("play-options"),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("播放选项", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).semantics { heading() })
                ActionIcon(Icons.Rounded.Close, "收起播放选项", action = dismiss)
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Cover(t, Modifier.widthIn(max = 420.dp).fillMaxWidth().aspectRatio(16f / 9f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(t.title, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 27.sp)
                    Text(selection.label, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
                if (previous || next) {
                    ActionIcon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "选择上一首", previous) { send("skip", -1) }
                    ActionIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "选择下一首", next) { send("skip", 1) }
                }
            }
            Text(trackInfo(t), color = muted, style = MaterialTheme.typography.bodyMedium)
            if (t.credit.isNotBlank() && t.credit != selection.label) Text(t.credit, color = muted)
            Button(onClick = { context.openSite(youtube(t.video, t.start)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("open-youtube")) {
                Glyph("external", Modifier.size(18.dp))
                Spacer(Modifier.width(9.dp))
                Text(if (t.start == 0) "在 YouTube 播放" else "在 YouTube 从 " + timestamp(t.start) + " 播放")
            }
            OutlinedButton(onClick = { context.openSite(youtube(t.video, t.start, true)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Glyph("music", Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("在 YouTube Music 打开")
            }
            Text("播放由官方应用或浏览器控制。曲目可用性、起播位置和地区限制以所选平台为准。",
                style = MaterialTheme.typography.bodySmall, color = muted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { dismiss(); send("artist", selection.artist) }) { Text("查看艺人") }
                TextButton(onClick = dismiss) { Text("收起到下方") }
            }
        }
    }
}
