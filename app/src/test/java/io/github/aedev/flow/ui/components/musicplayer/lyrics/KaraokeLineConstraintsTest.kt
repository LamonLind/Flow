package io.github.aedev.flow.ui.components.musicplayer.lyrics

import androidx.compose.ui.unit.Constraints
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class KaraokeLineConstraintsTest {
    @Test
    fun `unbounded width uses the natural lyric width`() {
        assertThat(karaokeLayoutWidth(Constraints.Infinity, 720)).isEqualTo(720)
    }

    @Test
    fun `bounded width remains constrained to the available space`() {
        assertThat(karaokeLayoutWidth(480, 720)).isEqualTo(480)
    }
}
