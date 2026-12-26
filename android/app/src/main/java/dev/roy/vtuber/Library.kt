package dev.roy.vtuber

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.ZoneId
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LibraryPage(ui: Ui, state: LazyListState, send: Send, pick: (Track) -> Unit, recent: Boolean, change: (Boolean) -> Unit) {
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false }, title = { Text("清空最近选择？") },
        text = { Text("这会删除此组织在本机的选曲记录，并关闭底部曲目栏。") },
        confirmButton = { TextButton(onClick = { send("clearRecent"); confirm = false }) { Text("清空") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("取消") } },
    )
    LazyColumn(Modifier.fillMaxSize().testTag("artist-list"), state,
        contentPadding = PaddingValues(14.dp, 10.dp, 14.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Selector(listOf("artists" to "全部艺人", "recent" to "最近选择"),
            if (recent) "recent" else "artists") { change(it == "recent"); scope.launch { state.scrollToItem(0) } } }
        if (ui.message != null || ui.warning || ui.partial) item { Notice(ui, send) }
        if (recent) {
            if (ui.recent.isEmpty()) item { EmptyState("还没有选曲", "打开艺人的歌曲页，点选一首歌即可在这里找回。") }
            else {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("仅保存在此设备", color = muted, modifier = Modifier.weight(1f).padding(start = 8.dp))
                        TextButton(onClick = { confirm = true }) { Text("清空记录") }
                    }
                }
                items(ui.recent, key = { it.track.video + "@" + it.track.start }) {
                    TrackRow(it.track, it.label) { pick(it.track) }
                }
            }
        } else {
            item {
                Text("共 " + ui.artists.size + " 个频道  ·  已关注的艺人置顶", color = muted, fontSize = 13.sp,
                    modifier = Modifier.padding(start = 7.dp, top = 4.dp, bottom = 4.dp))
            }
            if (ui.artists.isEmpty()) item {
                EmptyState(if (ui.busy) "正在更新艺人列表" else "暂无匹配的艺人",
                    if (ui.query.isEmpty()) "请在右上角选择组织或连接 Holodex。" else "试试艺人的其他名称或频道 ID。", ui.busy)
            }
            items(ui.artists, key = { it.id }) { a ->
                Surface(onClick = { send("artist", a.id) }, shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().animateItem(), color = card) {
                    Row(Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Portrait(a)
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(a.name, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (a.alias.isNotBlank()) Text(a.alias, color = muted, fontSize = 12.sp,
                                lineHeight = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        val on = a.id in ui.favorites
                        ActionIcon(if (on) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            (if (on) "取消关注 " else "关注 ") + a.name, tint = if (on) accent else muted) { send("star", a.id) }
                    }
                }
            }
        }
    }
}

@Composable
fun LivePage(ui: Ui, state: LazyListState, send: Send, sources: () -> Unit) {
    val context = LocalContext.current
    val needsKey = !ui.connected && ui.org != 0
    LazyColumn(Modifier.fillMaxSize().testTag("live"), state, contentPadding = PaddingValues(14.dp, 10.dp, 14.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text((if (ui.org == 0 && !ui.connected) "ホロジュール" else "Holodex") + "  ·  " + ZoneId.systemDefault().id +
                if (ui.at > 0) "  ·  更新于 " + clock(ui.at) else "",
                color = muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 6.dp))
        }
        if (ui.message != null || ui.warning || ui.partial) item { Notice(ui, send) }
        if (ui.events.isEmpty()) item {
            EmptyState(if (ui.busy) "正在读取日程" else "暂时没有可显示的直播",
                if (needsKey) "此组织的日程需连接 Holodex。" else "已结束或过期的直播会自动隐藏。",
                ui.busy, if (needsKey) "组织与数据源" else "刷新") { if (needsKey) sources() else send("refresh") }
        }
        items(ui.events, key = { it.video }) { event ->
            Surface(onClick = { context.openSite(youtube(event.video)) }, shape = RoundedCornerShape(20.dp), color = card) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (event.live) {
                            Glyph("live", Modifier.size(19.dp), palette.error)
                            Text("  直播中", color = palette.error, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(clock(event.start), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = accent,
                            modifier = Modifier.weight(1f))
                        Glyph("external", Modifier.size(18.dp).semantics { contentDescription = "在 YouTube 打开" }, muted)
                    }
                    if (event.artist.isNotBlank()) Text(event.artist, color = muted, style = MaterialTheme.typography.bodyMedium)
                    if (event.title.isNotBlank()) Text(event.title, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceSheet(ui: Ui, send: Send, dismiss: () -> Unit) {
    val context = LocalContext.current
    // Never use rememberSaveable, a persisted preference, or the navigation stack for a key.
    var token by remember { mutableStateOf("") }
    var licenses by remember { mutableStateOf(false) }
    if (licenses) Notices { licenses = false }
    ModalBottomSheet(onDismissRequest = dismiss, containerColor = card,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp).padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("组织与数据源", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() })
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("当前组织", Modifier.weight(1f))
                SmallMenu(ui.groups.getOrNull(ui.org).orEmpty(), ui.groups.mapIndexed { i, s -> i.toString() to s },
                    ui.org.toString()) { send("org", it.toInt()); dismiss() }
            }
            Text("Hololive 的频道、音乐和日程可使用公开数据。其他组织、直播统计和更多演出需要自己的 Holodex API 密钥。",
                style = MaterialTheme.typography.bodyMedium, color = muted)
            if (ui.connected) {
                OutlinedButton(onClick = { send("key", ""); dismiss() }, modifier = Modifier.fillMaxWidth()) {
                    Text("清除本次会话的密钥")
                }
            } else {
                OutlinedTextField(value = token, onValueChange = { token = it.take(512) },
                    label = { Text("Holodex API 密钥（可选）") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                    visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().testTag("api-key"))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { context.openSite("https://holodex.net/login") }) { Text("前往 Holodex") }
                    Button(onClick = { send("key", token); token = ""; dismiss() }, enabled = token.isNotBlank()) {
                        Text("本次使用")
                    }
                }
            }
            Text("密钥仅发送给 Holodex，仅保留在当前应用进程中。公开数据、关注与选曲记录保存在此设备上。",
                style = MaterialTheme.typography.bodySmall, color = muted)
            HorizontalDivider()
            Text("公开元数据", fontWeight = FontWeight.Bold)
            Text("频道历史来自 DigitalCreators。听众与关注者来自 Hololive Spotify Stats。原创曲及演出来自 VTUBER CHART LOG。发行和日程来自 hololive 官方网站。",
                style = MaterialTheme.typography.bodyMedium, color = muted)
            Text("本应用由社区独立开发，与艺人、所属团体及 Holodex 无官方关联。所有权利归原权利人。",
                style = MaterialTheme.typography.bodySmall, color = muted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { context.openSite("https://docs.holodex.net/#section/LICENSE") }) { Text("Holodex 许可") }
                TextButton(onClick = { context.openSite("https://github.com/hamletroyophelia/VTuber-Scripting/tree/main/android") }) { Text("项目与数据说明") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { context.openSite("https://github.com/hamletroyophelia/VTuber-Scripting/blob/main/android/PRIVACY.md") }) {
                    Text("隐私与本地记录")
                }
                TextButton(onClick = { licenses = true }) { Text("第三方软件许可") }
            }
        }
    }
}

@Composable
private fun Notices(close: () -> Unit) {
    val context = LocalContext.current
    val paragraphs by produceState<List<String>?>(null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("third-party.txt").bufferedReader().use { reader ->
                    reader.readText().split("\n\n").filter(String::isNotBlank)
                }
            }.getOrElse { listOf("无法读取许可文本，请查看项目仓库。") }
        }
    }
    AlertDialog(
        onDismissRequest = close, title = { Text("第三方软件许可") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (paragraphs == null) item { CircularProgressIndicator() }
                items(paragraphs.orEmpty()) { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("关闭") } },
    )
}
