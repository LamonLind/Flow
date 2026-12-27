package io.github.aedev.flow.ui.components.musicplayer.full

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import io.github.aedev.flow.R
import io.github.aedev.flow.data.lyrics.LyricsEntry
import io.github.aedev.flow.ui.components.musicplayer.lyrics.PlayerLyricLine
import io.github.aedev.flow.ui.components.musicplayer.lyrics.PlayerLyricLineMinHeight
import io.github.aedev.flow.ui.components.musicplayer.lyrics.SyncedLines
import io.github.aedev.flow.ui.components.musicplayer.lyrics.playerLyricLineEntries
import io.github.aedev.flow.ui.screens.music.MusicPlayerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The reserved height of the lyrics row, including its breathing room. */
internal val PlayerLyricLineSpace = PlayerLyricLineMinHeight + 12.dp

/** Every player layout can fit the line between its header and seek bar. */
internal fun lyricLineHasRoom(
    enabled: Boolean,
    @Suppress("UNUSED_PARAMETER")
    layout: MusicPlayerLayout,
): Boolean = enabled

/** The reserved space stays in the artwork measure even though the row now sits under the artist. */
@Composable
internal fun lyricLineSpace(hasRoom: Boolean): Dp {
    if (!hasRoom) return 0.dp
    val fontLineHeight =
        with(LocalDensity.current) {
            MaterialTheme.typography.titleMedium.lineHeight
                .toDp()
        }
    return maxOf(PlayerLyricLineSpace, fontLineHeight + 12.dp)
}

/** The line follows the song only while someone can see it: not collapsed, not under the lyrics, the queue or a video. */
internal fun lyricLineActive(
    expanded: Boolean,
    lyricsShown: Boolean,
    queueCovers: Boolean,
    videoShowing: Boolean,
): Boolean = expanded && !lyricsShown && !queueCovers && !videoShowing

/** The current song's synced lines as the lyric line shows them, or null when it has none. */
internal fun lyricLineLines(
    syncedLyrics: List<LyricsEntry>,
    offsetMs: Long,
    isLoading: Boolean = false,
): SyncedLines? =
    if (isLoading) {
        null
    } else {
        playerLyricLineEntries(syncedLyrics)
            .takeIf { lines ->
                lines.any { it.text.isNotBlank() }
            }?.let { SyncedLines(it, offsetMs) }
    }

/** The line's slot between the artist and seek bar. */
internal fun nowPlayingLyricLineSlot(
    hasRoom: Boolean,
    viewModel: MusicPlayerViewModel,
    isPlaying: Boolean,
    positionState: State<Long>,
    active: Boolean,
    showLine: Boolean,
    color: Color,
    onClick: () -> Unit,
): (@Composable (Modifier) -> Unit)? =
    if (hasRoom) {
        { modifier -> NowPlayingLyricLine(viewModel, isPlaying, positionState, active, showLine, color, onClick, modifier) }
    } else {
        null
    }

/**
 * The player reads the lyrics it already holds and never looks any up. Its row keeps the same height
 * while lyrics load, between lines, and when the track has no synced lyrics.
 */
@Composable
internal fun NowPlayingLyricLine(
    viewModel: MusicPlayerViewModel,
    isPlaying: Boolean,
    positionState: State<Long>,
    active: Boolean,
    showLine: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lines by rememberLyricLineLines(viewModel)
    val positionKey by rememberLyricLinePositionKey(positionState)
    val shown = lines?.takeIf { showLine }
    var sung by remember(shown) { mutableStateOf(false) }
    Box(
        modifier =
            modifier
                .height(lyricLineSpace(hasRoom = true))
                .fillMaxWidth()
                .clickable(
                    enabled = shown != null,
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.lyrics),
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (shown != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (sung) PlayerLyricsEqualizer(isPlaying = isPlaying, active = active, color = color)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    PlayerLyricLine(
                        lyrics = shown,
                        isPlaying = isPlaying,
                        positionKey = positionKey,
                        active = active,
                        color = color,
                        unsungColor = MaterialTheme.colorScheme.onSurface,
                        lineLevelHighlight = true,
                        singleLineMarquee = true,
                        slideOnChange = true,
                        textAlign = TextAlign.Center,
                        onSungChange = { sung = it },
                    )
                }
                if (sung) PlayerLyricsEqualizer(isPlaying = isPlaying, active = active, color = color)
            }
        }
    }
}

@Composable
private fun PlayerLyricsEqualizer(
    isPlaying: Boolean,
    active: Boolean,
    color: Color,
) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val running = active && isPlaying && lifecycle.isAtLeast(Lifecycle.State.STARTED)
    var phase by remember { mutableIntStateOf(0) }
    LaunchedEffect(running) {
        if (!running) {
            phase = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(EQUALIZER_STEP_MS)
            phase = (phase + 1) % EQUALIZER_PHASES
        }
    }
    val heights =
        List(EQUALIZER_BAR_COUNT) { index ->
            val fraction =
                if (!running) {
                    EQUALIZER_REST_HEIGHT
                } else {
                    when ((phase + index) % EQUALIZER_PHASES) {
                        0 -> EQUALIZER_LOW_HEIGHT
                        1 -> EQUALIZER_HIGH_HEIGHT
                        else -> EQUALIZER_MID_HEIGHT
                    }
                }
            androidx.compose.animation.core.animateFloatAsState(
                targetValue = fraction,
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "lyricsEqualizerBar$index",
            )
        }
    Canvas(modifier = Modifier.size(width = EQUALIZER_WIDTH, height = EQUALIZER_HEIGHT)) {
        drawLyricsEqualizer(color, heights)
    }
}

private fun DrawScope.drawLyricsEqualizer(
    color: Color,
    heights: List<State<Float>>,
) {
    val barWidth = EQUALIZER_BAR_WIDTH.toPx()
    val gap = EQUALIZER_BAR_GAP.toPx()
    val totalWidth = heights.size * barWidth + (heights.size - 1) * gap
    val startX = (size.width - totalWidth) / 2f
    heights.forEachIndexed { index, heightState ->
        val fraction = heightState.value
        val height = size.height * fraction
        drawRoundRect(
            color = color,
            topLeft = Offset(startX + index * (barWidth + gap), (size.height - height) / 2f),
            size = Size(barWidth, height),
            cornerRadius = CornerRadius(barWidth / 2f),
        )
    }
}

/** The current song's synced lines from the player, filtered again only when the lyrics or the offset change. */
@Composable
internal fun rememberLyricLineLines(viewModel: MusicPlayerViewModel): State<SyncedLines?> {
    val linesFlow =
        remember(viewModel) {
            viewModel.uiState
                .map { state ->
                    Triple(state.syncedLyrics, state.lyricsSyncOffsetMs, state.isLyricsLoading)
                }.distinctUntilChanged()
                .map { (synced, offsetMs, isLoading) -> lyricLineLines(synced, offsetMs, isLoading) }
        }
    return linesFlow.collectAsStateWithLifecycle(initialValue = null)
}

/** The player's isolated position flow as the lyric line key, without adding it to the full player state. */
@Composable
internal fun rememberLyricLinePositionKey(positionState: State<Long>): State<Long> =
    remember(positionState) { derivedStateOf { positionState.value } }

private val EQUALIZER_HEIGHT = 18.dp
private val EQUALIZER_WIDTH = 12.dp
private val EQUALIZER_BAR_WIDTH = 2.dp
private val EQUALIZER_BAR_GAP = 2.dp
private const val EQUALIZER_BAR_COUNT = 3
private const val EQUALIZER_PHASES = 3
private const val EQUALIZER_STEP_MS = 220L
private const val EQUALIZER_REST_HEIGHT = 0.22f
private const val EQUALIZER_LOW_HEIGHT = 0.35f
private const val EQUALIZER_MID_HEIGHT = 0.62f
private const val EQUALIZER_HIGH_HEIGHT = 1f
