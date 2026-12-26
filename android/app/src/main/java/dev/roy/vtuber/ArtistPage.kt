package dev.roy.vtuber

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ArtistPage(ui: Ui, d: Detail, send: Send, pick: (Track) -> Unit, sources: () -> Unit) {
    val context = LocalContext.current
    val a = d.artist
    val list = rememberLazyListState()
    LaunchedEffect(d.panel) { list.scrollToItem(0) }
    val tabs = listOf("trend" to "趋势", "songs" to "歌曲", "releases" to "发行")
    LazyColumn(state = list, modifier = Modifier.fillMaxSize().testTag("detail-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        item(key = "artist") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)).background(
                    Brush.linearGradient(listOf(lerp(card, personColor(a), .19f), card))
                ).padding(horizontal = 15.dp, vertical = 8.dp)) {
                Box(Modifier.clip(CircleShape).background(card).padding(3.dp)) { Portrait(a, 52.dp) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 25.sp,
                        color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() })
                    if (a.name != a.alias && a.alias.isNotBlank()) {
                        Text(a.alias, color = muted, fontSize = 13.sp, maxLines = 2, lineHeight = 18.sp)
                    }
                }
            }
        }
        item(key = "panel") { Selector(tabs, d.panel) { send("panel", it) } }
        if (ui.message != null || ui.warning || ui.partial) item { Notice(ui, send) }
        when (d.panel) {
            "trend" -> {
                item(key = "metric") {
                    val channel = listOf("subs", "views")
                    val music = if (a.spotify.isBlank()) listOf("originals")
                        else listOf("listeners", "originals", "followers")
                    val metrics = if (ui.tab == "music") music + channel else channel + music
                    MetricChips(metrics, d.metric) { send("trendMetric", it) }
                }
                item(key = "plot") { ChartCard(ui, d, send) }
                item(key = "note") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val source = when {
                            d.metric == "originals" && d.originals > 0 -> sourceFor(d.metric) + " · " + d.originals + " 支 MV"
                            else -> sourceFor(d.metric)
                        }
                        Text(source, color = muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        val note = when {
                            d.metric == "originals" -> "从首次完整采集起按日记录，不补算采集前的播放历史。"
                            d.trend.points.any { it.gap } -> "圆点为实际观测，虚线跨越缺失日期。可拖动查看各日数值。"
                            d.metric == "listeners" -> "每月听众为各观测日的月听众快照。"
                            else -> "拖动图表或使用左右按钮逐日查看。"
                        }
                        Text(note, color = muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            "songs" -> {
                item(key = "kind") { Selector(categories.toList(), d.kind) { send("kind", it) } }
                if (d.songs.isEmpty()) {
                    item { EmptyState(if (ui.busy) "正在获取曲目" else "该分类暂无记录",
                        if (!ui.connected) "来源不覆盖全部演出。连接 Holodex 可补充 Musicdex 曲目。" else "资料不完整的曲目保留在「全部」。",
                        busy = ui.busy, action = if (!ui.connected) "查看数据源" else null, retry = sources) }
                } else {
                    items(d.songs, key = { it.video + "@" + it.start }) { t -> TrackRow(t) { pick(t) } }
                    item(key = "paging") {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            ActionIcon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "上一页", d.page > 0) { send("page", -1) }
                            Text("第 " + (d.page + 1) + " / " + d.pages + " 页 · " + d.count + " 条",
                                fontSize = 14.sp, color = muted, fontWeight = FontWeight.Medium)
                            ActionIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "下一页", d.page + 1 < d.pages) { send("page", 1) }
                        }
                    }
                }
                if (d.more) item { OutlinedButton(onClick = { send("more") }, enabled = !ui.busy, modifier = Modifier.fillMaxWidth()) { Text("加载更多演出") } }
                item {
                    Text(if (ui.connected) "来源为 Chart Log 与 Musicdex，未知分类保留在「全部」。"
                        else "来源为 Chart Log，歌回为整场录播。点击曲目可选择官方播放入口。", color = muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            "releases" -> {
                if (d.releases.isEmpty()) item {
                    EmptyState(if (ui.busy) "正在读取发行记录" else "暂无官方发行",
                        "仅列出艺人官方页面可核实的发行条目。", ui.busy)
                }
                items(d.releases, key = { it.slug }) { release ->
                    Surface(onClick = { context.openSite("https://hololive.hololivepro.com/en/music/" + release.slug + "/") },
                        color = card, shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                            Artwork(release.cover, Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)).background(palette.primaryContainer)) {
                                Glyph("music", color = palette.onPrimaryContainer)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(release.title, fontWeight = FontWeight.SemiBold)
                                Text("在 hololive 官网查看", fontSize = 12.sp, color = muted)
                            }
                            Glyph("external", Modifier.size(18.dp), muted)
                        }
                    }
                }
            }
        }
        item(key = "links") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { context.openSite("https://www.youtube.com/channel/" + a.id) }, modifier = Modifier.weight(1f)) {
                    Text("YouTube"); Spacer(Modifier.width(7.dp)); Glyph("external", Modifier.size(15.dp))
                }
                if (a.spotify.isNotBlank()) OutlinedButton(
                    onClick = { context.openSite("https://open.spotify.com/artist/" + a.spotify) }, modifier = Modifier.weight(1f)
                ) { Text("Spotify"); Spacer(Modifier.width(7.dp)); Glyph("external", Modifier.size(15.dp)) }
            }
        }
    }
}

@Composable
private fun MetricChips(keys: List<String>, selected: String, choose: (String) -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(selected) {
        val index = keys.indexOf(selected)
        if (index >= 0 && listState.layoutInfo.visibleItemsInfo.none { it.index == index &&
                it.offset + it.size <= listState.layoutInfo.viewportEndOffset }) listState.scrollToItem(index)
    }
    LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(keys, key = { it }) { key ->
            FilterChip(selected == key, onClick = { choose(key) },
                label = { Text(metricNames.getValue(key)) }, shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accent, selectedLabelColor = palette.onPrimary),
                modifier = Modifier.testTag("trend-$key"))
        }
    }
}

@Composable
private fun ChartCard(ui: Ui, d: Detail, send: Send) {
    val graph = d.trend
    val dot = graph.points.getOrNull(graph.index)
    Surface(color = card, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().testTag("chart-card")) {
        Column(Modifier.padding(horizontal = 17.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(metricNames[d.metric].orEmpty() + if (graph.points.isEmpty()) "" else "  ·  " + graph.points.size + " 条记录", Modifier.weight(1f), color = muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                SmallMenu(if (d.all) "全部日期" else "近 30 天",
                    listOf("month" to "近 30 天", "all" to "全部日期"),
                    if (d.all) "all" else "month") { if ((it == "all") != d.all) send("trendRange") }
            }
            if (dot == null) {
                EmptyState(if (ui.busy) "正在读取趋势" else "暂无观测值", "没有数据的日期不会记为零。", ui.busy)
                return@Column
            }
            Text(if (d.relative) signed(dot.delta, false) else exact(dot.value),
                color = if (d.relative) deltaColor(dot.delta) else ink, style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp, modifier = Modifier.testTag("chart-value"))
            if (graph.points.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (d.relative) "总量" else "较 " + graph.points.first().date, color = muted, fontSize = 13.sp)
                    Text(if (d.relative) exact(dot.value) else signed(dot.delta, false),
                        color = if (d.relative) ink else deltaColor(dot.delta), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Plot(graph, d, send)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(graph.points.first().date, fontSize = 12.sp, color = muted)
                if (graph.points.size > 1) Text(graph.points.last().date, fontSize = 12.sp, color = muted)
            }
            if (graph.points.size > 1) {
                Row(Modifier.fillMaxWidth().padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    ActionIcon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "上一条观测", graph.index > 0) { send("move", -1) }
                    Text(dot.date, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.testTag("chart-day"))
                    ActionIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "下一条观测", graph.index < graph.points.lastIndex) { send("move", 1) }
                }
                Selector(listOf("total" to "总量", "delta" to "较首日增减"), if (d.relative) "delta" else "total",
                    modifier = Modifier.padding(top = 4.dp)) { send("relative") }
            } else Text("仅有一个观测日", color = muted, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        }
    }
}

@Composable
private fun Plot(graph: Trend, d: Detail, send: Send) {
    val selected = graph.points[graph.index]
    val color = if (d.relative) deltaColor(selected.delta) else accent
    val grid = palette.outlineVariant
    val bg = card
    val shade = Brush.verticalGradient(listOf(color.copy(alpha = .26f), color.copy(alpha = .015f)))
    val latestSend by rememberUpdatedState(send)
    val latestIndex by rememberUpdatedState(graph.index)
    val points = graph.points
    val count = points.size
    var appear by remember(d.metric, d.all, d.relative) { mutableStateOf(false) }
    LaunchedEffect(d.metric, d.all, d.relative) { appear = true }
    val fraction by animateFloatAsState(if (appear) 1f else 0f, tween(450), label = "trend reveal")
    val mode = if (d.relative) "较首日增减" else "总量"
    Canvas(Modifier.fillMaxWidth().height(128.dp).testTag("trend-plot")
        .semantics {
            contentDescription = metricNames[d.metric] + "趋势图，共" + count + "条记录"
            stateDescription = selected.date + "，" + mode + (if (d.relative) signed(selected.delta, false) else exact(selected.value))
            customActions = listOf(
                CustomAccessibilityAction("上一条观测") {
                    if (latestIndex > 0) { latestSend("move", -1); true } else false
                },
                CustomAccessibilityAction("下一条观测") {
                    if (latestIndex < count - 1) { latestSend("move", 1); true } else false
                }
            )
        }
        .pointerInput(d.metric, d.all) {
            detectTapGestures { latestSend("inspect", ((it.x - 7.dp.toPx()) / (size.width - 14.dp.toPx())).coerceIn(0f, 1f)) }
        }
        .pointerInput(d.metric, d.all) {
            var previous = 0L
            detectHorizontalDragGestures { change, _ ->
                if (change.uptimeMillis - previous > 40) {
                    latestSend("inspect", ((change.position.x - 7.dp.toPx()) / (size.width - 14.dp.toPx())).coerceIn(0f, 1f))
                    previous = change.uptimeMillis
                }
            }
        }) {
        val pad = 7.dp.toPx()
        val width = size.width - 2 * pad
        val height = size.height - 2 * pad
        val base = graph.zero ?: 1f
        fun y(v: Float) = pad + height * v
        fun pos(p: Dot) = Offset(pad + width * p.x, y(base + (p.y - base) * fraction))
        for (i in 0..3) {
            val at = y(i / 3f)
            drawLine(grid.copy(alpha = .7f), Offset(pad, at), Offset(size.width - pad, at), 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
        }
        if (d.relative) graph.zero?.let { drawLine(grid, Offset(pad, y(it)), Offset(size.width - pad, y(it)), 1.5.dp.toPx()) }
        var start = 0
        while (start < count) {
            var end = start
            while (end + 1 < count && !points[end + 1].gap) end++
            val first = pos(points[start])
            if (end == start) drawCircle(color, 2.5.dp.toPx(), first)
            else {
                val path = Path().apply {
                    moveTo(first.x, first.y)
                    for (i in start + 1..end) {
                        val p = pos(points[i])
                        lineTo(p.x, p.y)
                    }
                }
                val fill = Path().apply {
                    addPath(path)
                    lineTo(pos(points[end]).x, y(base))
                    lineTo(first.x, y(base))
                    close()
                }
                drawPath(fill, shade)
                drawPath(path, color, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            start = end + 1
        }
        for (i in 1 until count) {
            if (points[i].gap) drawLine(color.copy(alpha = .6f), pos(points[i - 1]), pos(points[i]),
                strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx())))
        }
        if (count <= 36) for (p in points) {
            drawCircle(color, if (count <= 15) 3.3.dp.toPx() else 2.1.dp.toPx(), pos(p))
            if (count <= 15) drawCircle(bg, 1.3.dp.toPx(), pos(p))
        }
        val focus = pos(selected)
        drawLine(color.copy(alpha = .42f), Offset(focus.x, pad), Offset(focus.x, y(1f)), 1.dp.toPx())
        drawCircle(color, 6.dp.toPx(), focus)
        drawCircle(bg, 3.dp.toPx(), focus)
    }
}
