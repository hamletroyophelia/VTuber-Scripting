package dev.roy.vtuber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

class MainActivity : ComponentActivity() {
    private val engine by viewModels<EngineViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by engine.ui.collectAsStateWithLifecycle()
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            val send = remember { Send(engine::send) }
            val ui = state
            VTuberTheme(ui?.tab == "music") {
                if (ui == null) {
                    Surface(Modifier.fillMaxSize()) { Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.semantics { contentDescription = "正在读取本地记录" })
                    } }
                } else if (ui.fatal) {
                    Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
                        EmptyState("加载失败", ui.message.orEmpty(), action = "重试") { send("open") }
                    }
                } else {
                    LaunchedEffect(lifecycle, ui.epoch, ui.busy) {
                        if (ui.busy) lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { engine.pump(ui.epoch) }
                    }
                    LaunchedEffect(lifecycle, ui.playing) {
                        if (ui.playing) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            while (isActive) { delay(850); send("tick") }
                        }
                    }
                    LaunchedEffect(lifecycle, ui.tab) {
                        if (ui.tab == "live") lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            while (isActive) { delay(60_000); send("open") }
                        }
                    }
                    VTuberApp(ui, send)
                }
            }
        }
    }
}

private val navigation = listOf("now" to "Now", "music" to "Music", "live" to "日程", "library" to "艺人")

@Composable
fun VTuberApp(ui: Ui, send: Send) {
    var showSources by rememberSaveable { mutableStateOf(false) }
    var showTrack by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    val nowState = rememberLazyListState()
    val musicState = rememberLazyListState()
    val liveState = rememberLazyListState()
    val libraryState = rememberLazyListState()
    var recent by rememberSaveable { mutableStateOf(false) }
    var lastQuery by remember { mutableStateOf(ui.query) }
    val focus = LocalFocusManager.current
    LaunchedEffect(ui.query) {
        if (lastQuery != ui.query) {
            lastQuery = ui.query
            when (ui.tab) {
                "music" -> musicState
                "library" -> libraryState
                else -> nowState
            }.scrollToItem(0)
        }
    }
    LaunchedEffect(ui.org) {
        if (ui.query.isEmpty()) searching = false
    }
    val back = {
        when {
            ui.detail != null -> send("back")
            searching -> { searching = false; send("query", "") }
            else -> send("tab", "now")
        }
    }
    BackHandler(enabled = ui.detail != null || searching || ui.tab != "now", onBack = back)
    fun navigate(key: String) {
        if (key != ui.tab || ui.detail != null) {
            searching = false
            focus.clearFocus()
            send("tab", key)
        }
    }
    fun openSources() { send("pause"); showSources = true }
    fun pick(track: Track) { send("pick", track); showTrack = true }
    val selection = ui.selection
    if (showSources) SourceSheet(ui, send) { showSources = false }
    if (showTrack && selection != null) TrackSheet(selection, ui.canPrevious, ui.canNext, send) { showTrack = false }
    BoxWithConstraints(Modifier.fillMaxSize().background(palette.surface)) {
        val rail = maxWidth >= 700.dp
        Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            if (rail) NavigationRail(containerColor = card, header = { BrandMark() }) {
                Spacer(Modifier.height(16.dp))
                navigation.forEach { (key, name) ->
                    NavigationRailItem(selected = ui.tab == key, onClick = { navigate(key) },
                        icon = { Glyph(key) }, label = { Text(name) }, modifier = Modifier.testTag("nav-$key"))
                }
            }
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = palette.surface,
                contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical),
                bottomBar = {
                    Column {
                        if (selection != null) MiniPlayer(selection, send) { showTrack = true }
                        if (!rail) NavigationBar(
                            containerColor = card, tonalElevation = 0.dp,
                            windowInsets = NavigationBarDefaults.windowInsets.only(WindowInsetsSides.Bottom)
                        ) {
                            navigation.forEach { (key, name) ->
                                NavigationBarItem(
                                    selected = ui.tab == key, onClick = { navigate(key) },
                                    icon = { Glyph(key) }, label = { Text(name, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = palette.primaryContainer, selectedIconColor = palette.onPrimaryContainer,
                                        selectedTextColor = accent, unselectedIconColor = muted, unselectedTextColor = muted),
                                    modifier = Modifier.testTag("nav-$key")
                                )
                            }
                        } else Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
                    }
                }
            ) { inset ->
                Box(Modifier.fillMaxSize().padding(inset), contentAlignment = Alignment.TopCenter) {
                    Column(Modifier.widthIn(max = 760.dp).fillMaxWidth().imePadding()) {
                        Header(ui, send, searching, back, ::openSources) {
                            searching = !searching
                            if (searching && ui.tab == "library") recent = false
                            send("pause")
                            if (!searching) send("query", "")
                        }
                        if (ui.busy) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp)
                                .semantics { contentDescription = "正在更新 " + ui.done + " / " + ui.total })
                        } else Spacer(Modifier.height(2.dp))
                        if (ui.detail == null && searching) {
                            var search by rememberSaveable(ui.tab) { mutableStateOf(ui.query) }
                            val requester = remember { FocusRequester() }
                            LaunchedEffect(requester) { requester.requestFocus() }
                            LaunchedEffect(search) { delay(120); if (search != ui.query) send("query", search) }
                            OutlinedTextField(value = search, onValueChange = { search = it.take(120) },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                                singleLine = true, placeholder = { Text("按艺人名称或频道 ID 搜索") },
                                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                                trailingIcon = { ActionIcon(Icons.Rounded.Close, "清除搜索") { search = "" } },
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).testTag("search").focusRequester(requester))
                        }
                        ArtistTransition(ui) { page ->
                            val detail = page.detail
                            when {
                                detail != null -> ArtistPage(page, detail, send, ::pick, ::openSources)
                                page.tab == "live" -> LivePage(page, liveState, send, ::openSources)
                                page.tab == "library" -> LibraryPage(page, libraryState, send, ::pick, recent) {
                                    recent = it
                                    if (searching) { searching = false; send("query", "") }
                                }
                                else -> Board(page, if (page.tab == "music") musicState else nowState, send, ::openSources)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandMark() {
    Image(painterResource(R.drawable.ic_mark), contentDescription = null,
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(accent))
}

@Composable
private fun Header(ui: Ui, send: Send, searching: Boolean, back: () -> Unit, sources: () -> Unit, search: () -> Unit) {
    val d = ui.detail
    Row(Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(start = if (d == null) 17.dp else 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (d == null) {
            BrandMark()
            Spacer(Modifier.width(9.dp))
            val name = when (ui.tab) { "now" -> "Now"; "music" -> "Music"; "library" -> "艺人"; else -> "直播日程" }
            BoxWithConstraints(Modifier.weight(1f)) {
                val showBrand = (ui.tab == "now" || ui.tab == "music") &&
                    maxWidth >= 134.dp * LocalDensity.current.fontScale
                Column {
                    Text(if (showBrand) "VTuber $name" else name,
                        fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-.65).sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
                    Text(ui.groups.getOrNull(ui.org).orEmpty(), color = muted, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1)
                }
            }
            if (ui.tab != "live") ActionIcon(if (searching) Icons.Rounded.Close else Icons.Rounded.Search,
                if (searching) "退出搜索" else "搜索艺人", action = search)
        } else {
            ActionIcon(Icons.AutoMirrored.Rounded.ArrowBack, "返回", action = back)
            Text(when (d.panel) { "trend" -> "个人趋势"; "songs" -> "艺人歌曲"; else -> "官方发行" },
                fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f).semantics { heading() })
            val followed = d.artist.id in ui.favorites
            ActionIcon(if (followed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                if (followed) "取消关注" else "关注艺人", tint = if (followed) accent else ink) { send("star", d.artist.id) }
        }
        if (ui.busy) ActionIcon(Icons.Rounded.Close, "停止更新") { send("cancel") }
        else ActionIcon(Icons.Rounded.Refresh, "刷新") { send("refresh") }
        ActionIcon(Icons.Rounded.MoreVert, "组织与数据源", action = sources)
    }
}
