package io.github.aedev.flow.ui.components.musicplayer.full

import androidx.compose.ui.unit.dp
import io.github.aedev.flow.data.lyrics.LyricsEntry
import io.github.aedev.flow.data.lyrics.WordTimestamp
import io.github.aedev.flow.ui.components.musicplayer.lyrics.findExactLyricLineIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NowPlayingLyricLineTest {
    @Test
    fun `the line has room in every player layout when switched on`() {
        MusicPlayerLayout.entries.forEach { layout ->
            assertTrue("$layout", lyricLineHasRoom(true, layout))
            assertFalse("$layout", lyricLineHasRoom(false, layout))
        }
    }

    @Test
    fun `the line follows the song only while it can be seen`() {
        assertTrue(lyricLineActive(expanded = true, lyricsShown = false, queueCovers = false, videoShowing = false))
        assertFalse(lyricLineActive(expanded = false, lyricsShown = false, queueCovers = false, videoShowing = false))
        assertFalse(lyricLineActive(expanded = true, lyricsShown = true, queueCovers = false, videoShowing = false))
        assertFalse(lyricLineActive(expanded = true, lyricsShown = false, queueCovers = true, videoShowing = false))
        assertFalse(lyricLineActive(expanded = true, lyricsShown = false, queueCovers = false, videoShowing = true))
    }

    @Test
    fun `credits, background vocals and short blank breaks are dropped and lines are sorted`() {
        val lines =
            lyricLineLines(
                listOf(
                    LyricsEntry(time = 9_000, text = "second line"),
                    LyricsEntry(time = 0, text = "Lyrics by Someone"),
                    LyricsEntry(time = 4_000, text = "first line"),
                    LyricsEntry(time = 5_000, text = "(echo)", isBackground = true),
                    LyricsEntry(time = 7_000, text = "   "),
                ),
                offsetMs = 250,
            )
        assertEquals(listOf("first line", "second line"), lines?.lines?.map { it.text })
        assertEquals(250L, lines?.offsetMs)
    }

    @Test
    fun `a long blank break stays as a marker, so lyrics timed by line clear in it`() {
        val lines =
            lyricLineLines(
                listOf(
                    LyricsEntry(time = 0, text = "first line"),
                    LyricsEntry(time = 4_000, text = ""),
                    LyricsEntry(time = 20_000, text = "second line"),
                    LyricsEntry(time = 24_000, text = ""),
                ),
                offsetMs = 0,
            )
        assertEquals(listOf("first line", "", "second line", ""), lines?.lines?.map { it.text })
    }

    @Test
    fun `a song with nothing left to sing has no line`() {
        assertNull(lyricLineLines(emptyList(), 0))
        assertNull(lyricLineLines(listOf(LyricsEntry(time = 0, text = "Synced by Someone")), 0))
    }

    @Test
    fun `loading lyrics never leaves the previous line visible`() {
        assertNull(lyricLineLines(listOf(LyricsEntry(time = 0, text = "old line")), offsetMs = 0, isLoading = true))
    }

    @Test
    fun `the active line follows its exact timestamp without an early lead`() {
        val lines =
            listOf(
                LyricsEntry(time = 1_000, text = "first"),
                LyricsEntry(time = 2_500, text = "second"),
            )
        assertEquals(-1, findExactLyricLineIndex(lines, 999))
        assertEquals(0, findExactLyricLineIndex(lines, 1_000))
        assertEquals(0, findExactLyricLineIndex(lines, 2_499))
        assertEquals(1, findExactLyricLineIndex(lines, 2_500))
    }

    @Test
    fun `word timestamps are kept as supplied`() {
        val words = listOf(WordTimestamp(text = "hello", startTime = 1_200, endTime = 1_650))
        val line = lyricLineLines(listOf(LyricsEntry(time = 1_000, text = "hello", words = words)), offsetMs = 0)
        assertEquals(words, line?.lines?.single()?.words)
    }

    @Test
    fun `the line keeps room for two rows and its gap above the title`() {
        assertEquals(60f, PlayerLyricLineSpace.value)
        assertEquals(84f, wrappedLyricLineSpace(36.dp).value)
        assertEquals(117.6f, wrappedLyricLineSpace(52.8f.dp).value, 0.01f)
    }
}
