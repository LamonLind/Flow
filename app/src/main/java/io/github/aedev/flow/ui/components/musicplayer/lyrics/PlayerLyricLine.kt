package io.github.aedev.flow.ui.components.musicplayer.lyrics

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.data.lyrics.LyricsEntry
import io.github.aedev.flow.data.lyrics.LyricsUtils

/** Room for a line that wraps once, so a long line doesn't move the title or the controls. */
internal val PlayerLyricLineMinHeight = 48.dp

/**
 * The lines a single lyric line shows, in time order: credits and background vocals dropped, and blank
 * markers kept only where a break is long enough to clear the line, so lyrics timed by line alone clear too.
 */
internal fun playerLyricLineEntries(entries: List<LyricsEntry>): List<LyricsEntry> {
    val lines = LyricsUtils.filterCreditLines(entries).filterNot { it.isBackground }.sortedBy { it.time }
    return lines.filterIndexed { index, line ->
        line.text.isNotBlank() || (lines.getOrNull(index + 1)?.time ?: Long.MAX_VALUE) - line.time >= LYRIC_GAP_MIN_MS
    }
}

/**
 * The line being sung, as the lock screen and the music player show it: filled word
 * by word with the lyrics animation the user chose, moving between lines and gone before the
 * first line, in breaks of five seconds or more and after the last line (#2439). [positionKey] follows
 * the player's isolated position flow, so seeks are picked up without adding ticks to player UI state. Hosts pass the user's
 * Lyrics colour as [color].
 */
@Composable
internal fun PlayerLyricLine(
    lyrics: SyncedLines,
    isPlaying: Boolean,
    positionKey: Long,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onSurface,
    unsungColor: Color = color.copy(alpha = SYNCED_LINE_UNSUNG_ALPHA),
    lineLevelHighlight: Boolean = false,
    singleLineMarquee: Boolean = false,
    slideOnChange: Boolean = false,
    textAlign: TextAlign = TextAlign.Start,
    fontSize: TextUnit? = null,
    minHeight: Dp = PlayerLyricLineMinHeight,
    onSungChange: (Boolean) -> Unit = {},
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    val style =
        titleStyle.copy(
            fontSize = fontSize ?: titleStyle.fontSize,
            lineHeight = fontSize?.times(1.2f) ?: titleStyle.lineHeight,
            fontWeight = FontWeight.Bold,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            textAlign = textAlign,
        )
    SyncedLyricLine(
        lyrics = lyrics,
        isPlaying = isPlaying,
        positionKey = positionKey,
        style = style,
        sungColor = color,
        unsungColor = unsungColor,
        modifier = modifier.fillMaxWidth().heightIn(min = minHeight),
        active = active,
        clearInGaps = true,
        lineLevelHighlight = lineLevelHighlight,
        singleLine = singleLineMarquee,
        marquee = singleLineMarquee,
        slideOnChange = slideOnChange,
        exactLineTiming = lineLevelHighlight,
        onSungChange = onSungChange,
        empty = {},
    )
}
