package com.example.feedback

enum class SoundEffect {
    TILE_SLIDE,
    TILE_MERGE,
    MERGE_4,
    MERGE_8,
    MERGE_16,
    MERGE_32,
    MERGE_64,
    MERGE_128,
    MERGE_256,
    MERGE_512,
    MERGE_1024,
    VICTORY_2048,
    NEW_GAME,
    BUTTON_CLICK,
    UNDO,
    GAME_OVER,
}

object SoundEventResolver {
    fun resolveMoveEffect(
        moved: Boolean,
        mergedValues: List<Int>,
        reached2048FirstTime: Boolean,
        gameOverJustNow: Boolean,
    ): SoundEffect? {
        if (!moved) return null
        if (reached2048FirstTime) return SoundEffect.VICTORY_2048
        if (gameOverJustNow) return SoundEffect.GAME_OVER
        if (mergedValues.isNotEmpty()) {
            return resolveMergeEffect(mergedValues.max())
        }
        return SoundEffect.TILE_SLIDE
    }

    fun resolveMergeEffect(mergedValue: Int): SoundEffect = when (mergedValue) {
        4 -> SoundEffect.MERGE_4
        8 -> SoundEffect.MERGE_8
        16 -> SoundEffect.MERGE_16
        32 -> SoundEffect.MERGE_32
        64 -> SoundEffect.MERGE_64
        128 -> SoundEffect.MERGE_128
        256 -> SoundEffect.MERGE_256
        512 -> SoundEffect.MERGE_512
        1024 -> SoundEffect.MERGE_1024
        else -> SoundEffect.TILE_MERGE
    }
}
