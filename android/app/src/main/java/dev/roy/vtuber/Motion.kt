package dev.roy.vtuber

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier

@OptIn(ExperimentalSharedTransitionApi::class)
private val LocalStage = compositionLocalOf<SharedTransitionScope?> { null }
private val LocalPage = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Registration lasts for one visible page, keyed by channel, never by changing rank. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ArtistTransition(ui: Ui, content: @Composable (Ui) -> Unit) {
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        val stage = this
        AnimatedContent(
            targetState = ui,
            contentKey = { it.detail?.artist?.id ?: "list" },
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(130)) },
            label = "Artist detail"
        ) { page ->
            CompositionLocalProvider(LocalStage provides stage, LocalPage provides this) { content(page) }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedPortrait(id: String): Modifier {
    val stage = LocalStage.current ?: return this
    val page = LocalPage.current ?: return this
    return with(stage) {
        sharedElement(rememberSharedContentState("portrait-$id"), animatedVisibilityScope = page)
    }
}
