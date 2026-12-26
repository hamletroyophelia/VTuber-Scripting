package dev.roy.vtuber

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.robolectric.Shadows.shadowOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Deliberately synthetic, isolated UI inputs. No network, cache or production app state.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-normal-port-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComposeTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val artist = Artist("fixture", "测试频道")
    private val commands = mutableListOf<Pair<String, Any?>>()
    private val send = Send { name, value -> commands.add(name to value) }
    private val board = Ui(groups = listOf("Hololive"), day = "2026-02-10", days = 3, index = 1, playable = true,
        rows = listOf(RankRow(artist, 1, 123456, 123456, -25, false, false, 2, .8f)), ranked = 1, roster = 2)
    private val detail = Detail(artist, "views", "trend", false, false, "original", 0, 0, 0, false, 0,
        Trend(listOf(Dot("2026-02-01", 128, 0, 0f, 0f, false), Dot("2026-02-03", 92, -36, 1f, 1f, true)),
            92, 128, null, 1))
    private fun show(ui: Ui, scale: Float = 1f) {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                VTuberTheme(ui.tab == "music") { VTuberApp(ui, send) }
            }
        }
    }

    @Test fun rankAccessibilityAndActions() {
        show(board, 1.6f)
        rule.onNodeWithTag("rank-1").performScrollTo().assertIsDisplayed()
            .assert(hasContentDescription("第1名，测试频道，订阅数123,456，7天变化−25，上升2名")).performClick()
        rule.onNodeWithTag("race").performScrollTo().assertIsEnabled().performClick()
        rule.onNodeWithContentDescription("上一期").performClick()
        rule.onNodeWithTag("nav-music").performClick()
        assertEquals(listOf("artist" to "fixture", "toggle" to null, "step" to -1, "tab" to "music"), commands)
    }

    private fun assertIntactLine(node: SemanticsNodeInteraction) {
        val layouts = mutableListOf<TextLayoutResult>()
        node.assertIsDisplayed().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val text = layouts.single()
        val label = text.layoutInput.text.text
        assertEquals(label, 1, text.lineCount)
        // The semantics paragraph can span the entire constraint (e.g. 172 px)
        // while Text wraps its 135 px line in 137 px. Check the rendered line itself.
        assertFalse(label, text.isLineEllipsized(0) || text.didOverflowHeight)
        assertEquals(label, label.length, text.getLineEnd(0, visibleEnd = true))
        assertTrue(label, text.getLineLeft(0) >= -0.5f && text.getLineRight(0) <= text.size.width + 0.5f)
    }

    @Config(qualifiers = "w320dp-h640dp-normal-port-hdpi")
    @Test fun narrowMusicBoardFitsTitlePeriodAndDate() {
        show(board.copy(tab = "music", metric = "listeners", index = 2, period = 30))
        assertIntactLine(rule.onNodeWithText("30 天变化", substring = true))
        assertIntactLine(rule.onNodeWithTag("board-day"))
        assertIntactLine(rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)))
        rule.onNodeWithTag("race").performClick()
        assertEquals("toggle", commands.single().first)
    }

    @Config(qualifiers = "w320dp-h640dp-normal-port-hdpi")
    @Test fun narrowBoardWithLargeTypeKeepsDateAndPlaybackUsable() {
        show(board.copy(playing = true), 1.6f)
        assertIntactLine(rule.onNodeWithText("7 天变化", substring = true))
        assertIntactLine(rule.onNodeWithTag("board-day"))
        assertIntactLine(rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)))
        rule.onNodeWithContentDescription("暂停排行回放").performClick()
        rule.onNodeWithContentDescription("下一期").performClick()
        assertEquals(listOf("toggle" to null, "step" to 1), commands)
    }

    @Config(qualifiers = "w320dp-h640dp-normal-port-hdpi")
    @Test fun largeFiltersKeepCoverageAndBothMenusReadable() {
        show(board.copy(tab = "music", metric = "listeners", ranked = 51, roster = 79,
            growth = true, period = 30, all = true), 1.6f)
        assertIntactLine(rule.onNodeWithText("入榜 51 / 79").performScrollTo())
        assertIntactLine(rule.onNodeWithText("全部日期").performScrollTo())
        assertIntactLine(rule.onNodeWithText("30 天增量").performScrollTo())
        rule.onNodeWithText("全部日期").performClick()
        rule.onNodeWithText("近 30 天").performClick()
        assertEquals("range", commands.single().first)
    }

    @Config(qualifiers = "w320dp-h640dp-normal-port-hdpi")
    @Test fun narrowTrackMovesDateAndViewCountAsWholeFields() {
        val song = Track(video = "fixture", title = "测试作品", start = 83,
            date = "2026-02-10", kind = "cover", views = 3289500)
        show(board.copy(detail = detail.copy(panel = "songs", songs = listOf(song), pages = 1, count = 1)), 1.6f)
        val row = rule.onNodeWithTag("track-fixture-83").performScrollTo()
        row.assert(hasContentDescription("328.95 万 次观看", substring = true))
        for (field in listOf("2026.02.10", "328.95 万次")) {
            assertIntactLine(rule.onNodeWithText(field, useUnmergedTree = true).performScrollTo())
        }
    }

    @Test fun growthAndMetricButtons() {
        show(board.copy(tab = "music", metric = "listeners", period = 30))
        rule.onNodeWithTag("choice-originals").performClick()
        rule.onNodeWithText("总量").performClick()
        rule.onNodeWithText("7 天增量").assertDoesNotExist()
        rule.onNodeWithText("30 天增量").performClick()
        assertEquals(listOf("metric" to "originals", "sort" to "30"), commands)
    }

    @Test fun missingHistoryShowsNoInventedNumbers() {
        show(Ui(tab = "music", metric = "originals", growth = true, period = 30))
        rule.onNodeWithText("暂无 30 天增量").assertIsDisplayed()
        rule.onNodeWithText("首次完整采集", substring = true).assertIsDisplayed()
        rule.onNodeWithText("月报", substring = true).assertDoesNotExist()
        rule.onNodeWithTag("race").assertIsNotEnabled()
        rule.onNodeWithText("查看总量").performClick()
        assertEquals("sort" to "total", commands.single())
    }

    @Test fun plotOffersKeyboardAndTouchAlternatives() {
        show(board.copy(detail = detail))
        val plot = rule.onNodeWithTag("trend-plot")
        plot.performScrollTo().assertContentDescriptionEquals("视频播放趋势图，共2条记录")
        assertEquals("2026-02-03，总量92", plot.fetchSemanticsNode().config[SemanticsProperties.StateDescription])
        plot.performTouchInput { click(centerLeft) }
        rule.onNodeWithContentDescription("上一条观测").performScrollTo().performClick()
        rule.onNodeWithContentDescription("下一条观测").assertIsNotEnabled()
        rule.onNodeWithTag("choice-delta").performScrollTo().performClick()
        assertEquals(listOf("inspect", "move", "relative"), commands.map { it.first })
    }

    @Test fun loadingCancelAndOfflineRetry() {
        show(Ui(busy = true, total = 3))
        rule.onNodeWithContentDescription("停止更新").performClick()
        rule.onNodeWithText("正在读取排行").assertIsDisplayed()
        assertEquals("cancel", commands.single().first)
    }

    @Test fun offlineKeepsCachedBoardActionable() {
        show(board.copy(message = "网络错误", at = 1234))
        rule.onNodeWithText("网络错误 · 已保留缓存").assertIsDisplayed()
        rule.onNodeWithContentDescription("重试").performClick()
        rule.onNodeWithTag("rank-1").performClick()
        assertEquals(listOf("refresh", "artist"), commands.map { it.first })
    }

    @Test fun tabsAndCategoryActions() {
        show(board.copy(detail = detail.copy(panel = "songs")))
        for (key in listOf("cover", "karaoke", "all")) {
            rule.onNodeWithTag("choice-$key").performClick()
        }
        assertEquals(listOf("cover", "karaoke", "all"), commands.map { it.second })
    }

    @Test fun sharedArtistTransitionKeepsTheRightChannel() {
        var state by mutableStateOf(board)
        rule.setContent {
            VTuberTheme(false) {
                VTuberApp(state, Send { cmd, _ -> state = if (cmd == "artist") board.copy(detail = detail) else board })
            }
        }
        rule.onNodeWithTag("rank-1").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("测试频道").assertIsDisplayed()
        rule.onNodeWithTag("chart-value").assertTextEquals("92")
        rule.onNodeWithContentDescription("返回").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("rank-1").assertIsDisplayed()
    }

    @Test fun externalPlaybackStartsAnOfficialViewIntentOnly() {
        val track = Track(video = "fixture", title = "选中曲目", start = 83, kind = "karaoke")
        val current = Selection(artist.id, artist.name, track)
        show(board.copy(selection = current, canNext = true))
        rule.onNodeWithTag("mini-player").performClick()
        rule.onNodeWithContentDescription("选择上一首").assertIsNotEnabled()
        rule.onNodeWithContentDescription("选择下一首").performClick()
        assertEquals("skip" to 1, commands.single())
        rule.onNodeWithTag("open-youtube").performScrollTo().performClick()
        val intent = shadowOf(rule.activity.application).nextStartedActivity
        assertEquals(android.content.Intent.ACTION_VIEW, intent.action)
        assertEquals("https://www.youtube.com/watch?v=fixture&t=83", intent.data.toString())
        rule.onNodeWithContentDescription("收起播放选项").performScrollTo().performClick()
        rule.onNodeWithContentDescription("关闭所选曲目").performClick()
        assertEquals("dismiss", commands.last().first)
    }

    @Test fun musicPrioritizesOriginalVideosAndUsesTheMusicProvider() {
        val selectedArtist = artist.copy(spotify = "artistId")
        val reel = Track(video = "fixture", title = "选曲", start = 205, kind = "karaoke")
        val music = board.copy(tab = "music", metric = "listeners", period = 30,
            detail = detail.copy(artist = selectedArtist, metric = "listeners"),
            selection = Selection(artist.id, artist.name, reel))
        show(music)
        rule.onNodeWithTag("trend-originals").assertIsDisplayed().performClick()
        assertEquals("trendMetric" to "originals", commands.single())
        rule.onNodeWithTag("mini-player").performClick()
        rule.onNodeWithText("在 YouTube Music 打开").performScrollTo().performClick()
        val intent = shadowOf(rule.activity.application).nextStartedActivity
        assertEquals(android.content.Intent.ACTION_VIEW, intent.action)
        assertEquals("https://music.youtube.com/watch?v=fixture&t=205", intent.data.toString())
    }

    @Test fun weeklyMissingHistoryNeverAdvertisesAMonthlyReport() {
        show(Ui(tab = "now", metric = "views", growth = true, period = 7))
        rule.onNodeWithText("相隔 7 天", substring = true).assertIsDisplayed()
        rule.onNodeWithText("月报", substring = true).assertDoesNotExist()
    }

    @Test fun outOfScopeUrlsDoNotLeaveTheApp() {
        rule.runOnIdle {
            for (url in listOf("javascript:alert(1)", "http://www.youtube.com", "https://malicious.example/",
                "https://www.youtube.com@malicious.example", "https://user@www.youtube.com/",
                "https://www.youtube.com:999/")) {
                rule.activity.openSite(url)
            }
            assertNull(shadowOf(rule.activity.application).nextStartedActivity)
        }
    }

    @Config(qualifiers = "w900dp-h620dp-large-land-night-xxhdpi")
    @Test fun wideDarkNavigationAndSearch() {
        show(Ui(tab = "library", artists = listOf(artist)))
        rule.onNodeWithContentDescription("搜索艺人").performClick()
        rule.onNodeWithTag("search").performTextInput("abc")
        rule.mainClock.advanceTimeBy(300)
        rule.onNodeWithTag("nav-now").performClick()
        assertTrue(commands.contains("query" to "abc"))
        assertEquals("tab" to "now", commands.last())
    }
}
