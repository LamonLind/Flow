package io.github.aedev.flow.data.local

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class InlineLyricsTextSizeTest {
    @Test
    fun `text size defaults and clamps to supported range`() {
        assertThat(normalizeInlineLyricsTextSize(Float.NaN)).isEqualTo(DEFAULT_INLINE_LYRICS_TEXT_SIZE)
        assertThat(normalizeInlineLyricsTextSize(10f)).isEqualTo(MIN_INLINE_LYRICS_TEXT_SIZE)
        assertThat(normalizeInlineLyricsTextSize(60f)).isEqualTo(MAX_INLINE_LYRICS_TEXT_SIZE)
    }

    @Test
    fun `step adjustment stays within limits`() {
        assertThat(stepInlineLyricsTextSize(DEFAULT_INLINE_LYRICS_TEXT_SIZE, 1)).isEqualTo(32f)
        assertThat(stepInlineLyricsTextSize(MIN_INLINE_LYRICS_TEXT_SIZE, -1)).isEqualTo(MIN_INLINE_LYRICS_TEXT_SIZE)
        assertThat(stepInlineLyricsTextSize(MAX_INLINE_LYRICS_TEXT_SIZE, 1)).isEqualTo(MAX_INLINE_LYRICS_TEXT_SIZE)
    }
}
