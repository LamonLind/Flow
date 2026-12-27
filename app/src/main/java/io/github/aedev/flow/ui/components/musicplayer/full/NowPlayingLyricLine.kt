package io.github.aedev.flow.ui.components.musicplayer.full

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.DEFAULT_INLINE_LYRICS_TEXT_SIZE
import io.github.aedev.flow.data.lyrics.LyricsEntry
import io.github.aedev.flow.ui.components.musicplayer.lyrics.PlayerLyricLine
import io.github.aedev.flow.ui.components.musicplayer.lyrics.PlayerLyricLineMinHeight
import io.github.aedev.flow.ui.components.musicplayer.lyrics.SyncedLines
import io.github.aedev.flow.ui.components.musicplayer.lyrics.playerLyricLineEntries
import io.github.aedev.flow.ui.screens.music.MusicPlayerViewModel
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
    val inlineTextSize by rememberInlineLyricsTextSize(viewModel)
    val shown = lines?.takeIf { showLine }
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
                fontSize = inlineTextSize.sp,
            )
        }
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

@Composable
private fun rememberInlineLyricsTextSize(viewModel: MusicPlayerViewModel): State<Float> {
    val textSizeFlow =
        remember(viewModel) {
            viewModel.uiState
                .map { it.inlineLyricsTextSize }
                .distinctUntilChanged()
        }
    return textSizeFlow.collectAsStateWithLifecycle(initialValue = DEFAULT_INLINE_LYRICS_TEXT_SIZE)
}
