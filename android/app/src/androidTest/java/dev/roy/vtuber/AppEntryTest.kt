package dev.roy.vtuber

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.IdlingPolicies
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Goes through the APK launcher, the actual Rust library and Compose. No seeded values required. */
@RunWith(AndroidJUnit4::class)
class AppEntryTest {
    companion object {
        private val master = IdlingPolicies.getMasterIdlingPolicy()
        private val resource = IdlingPolicies.getDynamicIdlingResourceErrorPolicy()

        // A software-only emulator can take more than Espresso's default
        // idle timeout to compose and animate the first full ranking.
        @BeforeClass @JvmStatic fun allowSoftwareRendering() {
            IdlingPolicies.setMasterPolicyTimeout(180, TimeUnit.SECONDS)
            IdlingPolicies.setIdlingResourceTimeout(120, TimeUnit.SECONDS)
        }

        @AfterClass @JvmStatic fun restoreTimeouts() {
            IdlingPolicies.setMasterPolicyTimeout(master.idleTimeout, master.idleTimeoutUnit)
            IdlingPolicies.setIdlingResourceTimeout(resource.idleTimeout, resource.idleTimeoutUnit)
        }
    }

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun awaitTag(tag: String) {
        rule.waitUntil(120_000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun recreateWhileSwitchingMetrics() {
        awaitTag("nav-now")
        rule.onNodeWithTag("nav-now").performClick()
        awaitTag("choice-views")
        rule.onNodeWithTag("choice-views").performClick()
        rule.activityRule.scenario.recreate()
        awaitTag("rank-list")
        rule.waitUntil(60_000) {
            rule.onAllNodes(hasTestTag("choice-views") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("choice-subs").performClick()
        rule.waitUntil(60_000) {
            rule.onAllNodes(hasTestTag("choice-subs") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun navigateAcrossNativeScreens() {
        awaitTag("nav-now")
        rule.onNodeWithTag("nav-now").performClick()
        awaitTag("choice-subs")
        rule.onNodeWithTag("choice-views").performClick()
        rule.waitUntil(60_000) {
            rule.onAllNodes(hasTestTag("choice-views") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("nav-music").performClick()
        awaitTag("choice-listeners")
        rule.onNodeWithTag("choice-listeners").assertIsSelected()
        rule.onNodeWithTag("nav-library").performClick()
        awaitTag("artist-list")
        rule.onAllNodesWithText("ときのそら").onFirst().performClick()
        awaitTag("chart-card")
        rule.onNodeWithTag("choice-songs").performClick()
        awaitTag("choice-karaoke")
        rule.onNodeWithTag("choice-karaoke").performClick()
        rule.waitUntil(60_000) {
            rule.onAllNodes(hasTestTag("choice-karaoke") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithContentDescription("返回").performClick()
        awaitTag("artist-list")
        rule.onNodeWithTag("nav-now").performClick()
        awaitTag("rank-list")
    }

    /** Opt-in verification on a test device with a populated public cache. */
    @Test fun cachedRankTrendsAndCategories() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("publicCache") == "true")
        awaitTag("nav-now")
        rule.onNodeWithTag("nav-now").performClick()
        awaitTag("choice-views")
        rule.onNodeWithTag("choice-views").performClick()
        awaitTag("rank-1")
        rule.onNodeWithContentDescription("上一期").performClick()
        rule.waitUntil(60_000) {
            rule.onAllNodes(hasContentDescription("下一期") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithContentDescription("下一期").performClick()
        rule.waitUntil(60_000) {
            rule.onAllNodes(hasContentDescription("下一期") and isNotEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("rank-1").performClick()
        awaitTag("trend-plot")
        rule.onNodeWithTag("chart-value").assertIsDisplayed()
        rule.onNodeWithContentDescription("上一条观测").performScrollTo().performClick()
        rule.onNodeWithTag("nav-music").performClick()
        awaitTag("choice-listeners")
        awaitTag("rank-1")
        rule.onNodeWithTag("rank-1").performClick()
        awaitTag("trend-plot")
        rule.onNodeWithTag("trend-listeners").assertIsSelected()
        rule.onNodeWithTag("choice-songs").performClick()
        awaitTag("choice-original")
        for (kind in listOf("cover", "karaoke", "all")) {
            rule.onNodeWithTag("choice-$kind").performClick()
            rule.waitUntil(60_000) {
                rule.onAllNodes(hasTestTag("choice-$kind") and isSelected()).fetchSemanticsNodes().isNotEmpty()
            }
        }
        checkPlaybackHandoff()
        rule.onNodeWithTag("nav-now").performClick()
        awaitTag("rank-list")
    }

    // Capture ACTION_VIEW at the system boundary. Do not load external media.
    private fun checkPlaybackHandoff() {
        val taps = CopyOnWriteArrayList<Intent>()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val capture = object : Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult {
                taps.add(intent)
                return Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null)
            }
        }
        instrumentation.addMonitor(capture)
        try {
            val rows = rule.onAllNodes(hasContentDescription("查看播放选项"))
            rule.waitUntil(60_000) { rows.fetchSemanticsNodes().size >= 2 }
            val second = rows.fetchSemanticsNodes()[1].config[SemanticsProperties.TestTag]
            val expectedVideo = second.removePrefix("track-").substringBeforeLast("-")
            rows.onFirst().performClick()
            awaitTag("play-options")
            rule.onNodeWithContentDescription("选择下一首").performScrollTo().performClick()
            rule.waitUntil(60_000) {
                rule.onAllNodes(hasContentDescription("选择上一首") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
            }
            assertTrue(taps.isEmpty())
            rule.onNodeWithTag("open-youtube").performScrollTo().performClick()
            rule.onNodeWithText("在 YouTube Music 打开").performScrollTo().performClick()
            rule.waitUntil(60_000) { taps.size == 2 }
            assertEquals(listOf("www.youtube.com", "music.youtube.com"), taps.map { it.data?.host })
            for (intent in taps) {
                val link = requireNotNull(intent.data)
                assertEquals(Intent.ACTION_VIEW, intent.action)
                assertTrue(intent.hasCategory(Intent.CATEGORY_BROWSABLE))
                assertEquals("https", link.scheme)
                assertEquals("/watch", link.path)
                assertTrue(link.getQueryParameter("v").orEmpty().matches(Regex("[a-zA-Z0-9_-]{11}")))
                assertEquals(expectedVideo, link.getQueryParameter("v"))
            }
            assertEquals(taps[0].data?.query, taps[1].data?.query)
            rule.onNodeWithContentDescription("收起播放选项").performScrollTo().performClick()
            awaitTag("mini-player")
            rule.onNodeWithContentDescription("在 YouTube 打开所选歌曲").performClick()
            rule.waitUntil(60_000) { taps.size == 3 }
            assertEquals(taps[0].data, taps[2].data)
            rule.onNodeWithContentDescription("关闭所选曲目").performClick()
            rule.waitUntil(60_000) { rule.onAllNodesWithTag("mini-player").fetchSemanticsNodes().isEmpty() }
        } finally {
            instrumentation.removeMonitor(capture)
        }
    }
}
