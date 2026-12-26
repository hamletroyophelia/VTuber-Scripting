package dev.roy.vtuber

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** A single typed snapshot boundary, with no native pointers held by the Activity. */
internal object NativeBridge {
    init { System.loadLibrary("vtuber") }
    external fun dispatch(root: String, input: String): String
    external fun work(epoch: Long): Boolean
    external fun artwork(root: String, url: String): String
}

@Serializable
data class Artist(
    val id: String,
    val name: String,
    val alias: String = "",
    val avatar: String = "",
    val official: String = "",
    val chart: String = "",
    val spotify: String = "",
    val color: String = "",
)

@Serializable
data class RankRow(
    val artist: Artist, val rank: Int, val total: Long, val score: Long, val change: Long?,
    val published: Boolean, val pending: Boolean = false, val movement: Int, val ratio: Float,
)

@Serializable
data class Track(
    val video: String, val title: String, val start: Int, val end: Int? = null,
    val date: String? = null, val views: Long? = null, val kind: String, val credit: String = "",
)

@Serializable
data class Selection(val artist: String, val label: String, val track: Track)
@Serializable
data class Release(val slug: String, val title: String, val cover: String)
@Serializable
data class Event(val video: String, val title: String, val artist: String, val start: Long, val live: Boolean)
@Serializable
data class Dot(
    val date: String, val value: Long, val delta: Long, val x: Float, val y: Float, val gap: Boolean,
)
@Serializable
data class Trend(
    val points: List<Dot> = emptyList(), val min: Long = 0, val max: Long = 0,
    val zero: Float? = null, val index: Int = 0,
)
@Serializable
data class Detail(
    val artist: Artist, val metric: String, val panel: String, val all: Boolean, val relative: Boolean,
    val kind: String, val page: Int, val pages: Int, val count: Int, val more: Boolean, val originals: Int,
    val trend: Trend = Trend(), val songs: List<Track> = emptyList(), val releases: List<Release> = emptyList(),
)
@Serializable
data class Ui(
    val tab: String = "now", val org: Int = 0, val groups: List<String> = emptyList(),
    val connected: Boolean = false, val epoch: Long = 0, val metric: String = "subs",
    val growth: Boolean = false, val period: Int = 7, val all: Boolean = false,
    val playing: Boolean = false, val busy: Boolean = false, val done: Int = 0,
    val total: Int = 0, val errors: Int = 0, val message: String? = null, val fatal: Boolean = false,
    val at: Long = 0, val warning: Boolean = false, val partial: Boolean = false,
    val day: String? = null, val index: Int = 0, val days: Int = 0, val playable: Boolean = false,
    val ranked: Int = 0, val roster: Int = 0, val missing: Int = 0, val query: String = "",
    val rows: List<RankRow> = emptyList(), val detail: Detail? = null, val events: List<Event> = emptyList(),
    val favorites: Set<String> = emptySet(), val artists: List<Artist> = emptyList(),
    val recent: List<Selection> = emptyList(), val selection: Selection? = null,
    val canPrevious: Boolean = false, val canNext: Boolean = false,
)
internal val snapshotJson = Json { ignoreUnknownKeys = true }

class EngineViewModel(application: Application) : AndroidViewModel(application) {
    private val state = MutableStateFlow<Ui?>(null)
    val ui = state.asStateFlow()
    private val commands = Channel<String>(Channel.UNLIMITED)
    private val root = application.filesDir.absolutePath

    init {
        // Resume on Android's main dispatcher before publishing. This keeps a
        // late result from racing view teardown, including in Compose tests
        // where an unconfined collector can resume on the emitting thread.
        viewModelScope.launch {
            for (intent in commands) {
                state.value = withContext(Dispatchers.Default) {
                    try {
                        snapshotJson.decodeFromString<Ui>(NativeBridge.dispatch(root, intent))
                    } catch (_: Exception) {
                        Ui(fatal = true, message = "无法读取本地数据，请重新打开应用")
                    } catch (_: UnsatisfiedLinkError) {
                        Ui(fatal = true, message = "此安装包缺少适合当前设备的 Rust 组件")
                    }
                }
            }
        }
        send("open")
    }

    fun send(name: String, value: Any? = null) {
        commands.trySend(buildJsonObject {
            put("cmd", name)
            when (value) {
                is Number -> put("value", value)
                is String -> put(if (name == "artist" || name == "star") "id" else "value", value)
                is Track -> {
                    put("video", value.video)
                    put("start", value.start)
                }
            }
        }.toString())
    }

    // Lifecycle-scoped pump. The native session owns the queue, retries, request
    // permissions and invalidation. One source operation runs at a time.
    suspend fun pump(epoch: Long) {
        while (withContext(Dispatchers.IO) { NativeBridge.work(epoch) }) {
            send("view")
            delay(400)
        }
        send("view")
    }

    override fun onCleared() {
        commands.close()
    }
}

fun interface Send {
    operator fun invoke(name: String, value: Any?)
    operator fun invoke(name: String) = invoke(name, null)
}
