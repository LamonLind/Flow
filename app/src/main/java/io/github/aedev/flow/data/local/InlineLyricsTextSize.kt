package io.github.aedev.flow.data.local

internal const val DEFAULT_INLINE_LYRICS_TEXT_SIZE = 30f
internal const val MIN_INLINE_LYRICS_TEXT_SIZE = 20f
internal const val MAX_INLINE_LYRICS_TEXT_SIZE = 44f
internal const val INLINE_LYRICS_TEXT_SIZE_STEP = 2f

internal fun normalizeInlineLyricsTextSize(size: Float): Float =
    if (size.isFinite()) {
        size.coerceIn(MIN_INLINE_LYRICS_TEXT_SIZE, MAX_INLINE_LYRICS_TEXT_SIZE)
    } else {
        DEFAULT_INLINE_LYRICS_TEXT_SIZE
    }

internal fun stepInlineLyricsTextSize(
    size: Float,
    steps: Int,
): Float = normalizeInlineLyricsTextSize(size + steps * INLINE_LYRICS_TEXT_SIZE_STEP)
