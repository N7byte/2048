package com.example

import com.example.data.UserSettings
import com.example.feedback.SoundEffect
import com.example.feedback.SoundEventResolver
import com.example.game.Direction
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameState
import com.example.game.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SoundEventResolverTest {
    @Test
    fun `invalid move triggers no sound`() {
        val effect = SoundEventResolver.resolveMoveEffect(
            moved = false,
            mergedValues = emptyList(),
            reached2048FirstTime = false,
            gameOverJustNow = false,
        )
        assertNull(effect)
    }

    @Test
    fun `slide without merge triggers tile slide sound`() {
        val effect = SoundEventResolver.resolveMoveEffect(
            moved = true,
            mergedValues = emptyList(),
            reached2048FirstTime = false,
            gameOverJustNow = false,
        )
        assertEquals(SoundEffect.TILE_SLIDE, effect)
    }

    @Test
    fun `tier specific merge sounds map from 4 through 1024 and generic fallback`() {
        val expected = mapOf(
            4 to SoundEffect.MERGE_4,
            8 to SoundEffect.MERGE_8,
            16 to SoundEffect.MERGE_16,
            32 to SoundEffect.MERGE_32,
            64 to SoundEffect.MERGE_64,
            128 to SoundEffect.MERGE_128,
            256 to SoundEffect.MERGE_256,
            512 to SoundEffect.MERGE_512,
            1024 to SoundEffect.MERGE_1024,
            4096 to SoundEffect.TILE_MERGE,
        )
        for ((value, expectedEffect) in expected) {
            val resolved = SoundEventResolver.resolveMoveEffect(
                moved = true,
                mergedValues = listOf(4, value),
                reached2048FirstTime = false,
                gameOverJustNow = false,
            )
            assertEquals("Expected $expectedEffect for tile $value", expectedEffect, resolved)
        }
    }

    @Test
    fun `2048 victory sound triggers only on first 2048 creation`() {
        val initial = listOf(
            Tile(1, 1024, 0, 0),
            Tile(2, 1024, 0, 1),
            Tile(3, 1024, 1, 0),
            Tile(4, 1024, 1, 1),
        )
        val state = GameState(mode = GameMode.CLASSIC, tiles = initial)
        val (firstWinState, firstResult) = GameEngine.applyMove(state, Direction.LEFT, Random(7))
        assertTrue(firstWinState.hasReached2048)

        val firstEffect = SoundEventResolver.resolveMoveEffect(
            moved = firstResult.moved,
            mergedValues = firstResult.mergedValues,
            reached2048FirstTime = !state.hasReached2048 && firstWinState.hasReached2048,
            gameOverJustNow = false,
        )
        assertEquals(SoundEffect.VICTORY_2048, firstEffect)

        // Continue playing and create another 2048 -> must NOT trigger victory sound again
        val continued = firstWinState.copy(
            keepGoing = true,
            tiles = listOf(
                Tile(10, 2048, 0, 0),
                Tile(11, 1024, 1, 0),
                Tile(12, 1024, 1, 1),
            ),
        )
        val (secondState, secondResult) = GameEngine.applyMove(continued, Direction.LEFT, Random(7))
        assertTrue(secondState.hasReached2048)
        val secondEffect = SoundEventResolver.resolveMoveEffect(
            moved = secondResult.moved,
            mergedValues = secondResult.mergedValues,
            reached2048FirstTime = !continued.hasReached2048 && secondState.hasReached2048,
            gameOverJustNow = false,
        )
        assertEquals(SoundEffect.TILE_MERGE, secondEffect)
    }

    @Test
    fun `game over triggers game over sound`() {
        val effect = SoundEventResolver.resolveMoveEffect(
            moved = true,
            mergedValues = emptyList(),
            reached2048FirstTime = false,
            gameOverJustNow = true,
        )
        assertEquals(SoundEffect.GAME_OVER, effect)
    }

    @Test
    fun `sound settings effective volumes respect master and channel toggles`() {
        val allOn = UserSettings(
            masterSoundEnabled = true,
            soundEnabled = true,
            musicEnabled = true,
            sfxVolume = 0.8f,
            musicVolume = 0.35f,
        )
        assertEquals(0.8f, allOn.effectiveSfxVolume, 0.001f)
        assertEquals(0.35f, allOn.effectiveMusicVolume, 0.001f)

        val masterOff = allOn.copy(masterSoundEnabled = false)
        assertEquals(0f, masterOff.effectiveSfxVolume, 0.001f)
        assertEquals(0f, masterOff.effectiveMusicVolume, 0.001f)

        val sfxOff = allOn.copy(soundEnabled = false)
        assertEquals(0f, sfxOff.effectiveSfxVolume, 0.001f)
        assertEquals(0.35f, sfxOff.effectiveMusicVolume, 0.001f)

        val musicOff = allOn.copy(musicEnabled = false)
        assertEquals(0.8f, musicOff.effectiveSfxVolume, 0.001f)
        assertEquals(0f, musicOff.effectiveMusicVolume, 0.001f)
        assertFalse(musicOff.effectiveMusicVolume > 0f)
    }
}
