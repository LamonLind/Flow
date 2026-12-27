package io.github.aedev.flow.ui.components.musicplayer.lyrics

import androidx.compose.ui.unit.Constraints

internal fun karaokeLayoutWidth(
    maxWidth: Int,
    naturalTextWidth: Int,
): Int = if (maxWidth == Constraints.Infinity) naturalTextWidth else maxWidth
