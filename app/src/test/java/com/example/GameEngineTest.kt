package com.example

import com.example.game.Direction
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameState
import com.example.game.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {
    @Test
    fun `slide left merges equal adjacent tiles once per move`() {
        // Row 0: [2, 2, 4, 0] -> Left -> [4, 4, 0, 0] (score +4)
        val initial = listOf(
            Tile(1, 2, 0, 0),
            Tile(2, 2, 0, 1),
            Tile(3, 4, 0, 2),
        )
        val result = GameEngine.slide(initial, Direction.LEFT, Random(42))
        assertTrue(result.moved)
        assertEquals(4, result.scoreGained)
        val row0 = result.tiles.filter { !it.isNew && it.row == 0 }.sortedBy { it.col }
        assertEquals(listOf(4, 4), row0.map { it.value })
        assertEquals(listOf(0, 1), row0.map { it.col })
    }

    @Test
    fun `four equal tiles merge into two pairs`() {
        val initial = listOf(
            Tile(1, 2, 1, 0),
            Tile(2, 2, 1, 1),
            Tile(3, 2, 1, 2),
            Tile(4, 2, 1, 3),
        )
        val result = GameEngine.slide(initial, Direction.RIGHT, Random(42))
        assertTrue(result.moved)
        assertEquals(8, result.scoreGained)
        val row1 = result.tiles.filter { !it.isNew && it.row == 1 }.sortedBy { it.col }
        assertEquals(listOf(4, 4), row1.map { it.value })
        assertEquals(listOf(2, 3), row1.map { it.col })
    }

    @Test
    fun `invalid move does not spawn tile or advance state`() {
        val initial = listOf(
            Tile(1, 2, 0, 0),
            Tile(2, 4, 0, 1),
        )
        val state = GameState(mode = GameMode.CLASSIC, tiles = initial)
        val (next, result) = GameEngine.applyMove(state, Direction.LEFT, Random(42))
        assertFalse(result.moved)
        assertEquals(0, next.moves)
        assertEquals(2, next.tiles.size)
        assertFalse(next.canUndo)
    }

    @Test
    fun `reaching 2048 triggers win state and keepGoing allows continuing`() {
        val initial = listOf(
            Tile(1, 1024, 0, 0),
            Tile(2, 1024, 0, 1),
        )
        val state = GameState(mode = GameMode.CLASSIC, tiles = initial)
        val (wonState, result) = GameEngine.applyMove(state, Direction.LEFT, Random(42))
        assertTrue(result.moved)
        assertTrue(wonState.hasWon)
        assertTrue(wonState.showWinOverlay)
        assertEquals(2048, wonState.score)

        val continued = wonState.copy(keepGoing = true)
        assertFalse(continued.showWinOverlay)
    }

    @Test
    fun `undo restores previous board score and moves`() {
        val initial = listOf(
            Tile(1, 4, 0, 0),
            Tile(2, 4, 0, 1),
        )
        val state = GameState(mode = GameMode.CLASSIC, tiles = initial, score = 120, moves = 5)
        val (afterMove, _) = GameEngine.applyMove(state, Direction.LEFT, Random(42))
        assertEquals(128, afterMove.score)
        assertEquals(6, afterMove.moves)
        assertTrue(afterMove.canUndo)

        val undone = GameEngine.undo(afterMove)
        assertEquals(120, undone.score)
        assertEquals(5, undone.moves)
        assertEquals(2, undone.tiles.size)
        assertFalse(undone.canUndo)
    }

    @Test
    fun `game over detected when board full with no adjacent equal tiles`() {
        val fullGrid = mutableListOf<Tile>()
        var id = 1L
        val values = listOf(
            listOf(2, 4, 8, 16),
            listOf(32, 64, 128, 256),
            listOf(2, 4, 8, 16),
            listOf(32, 64, 128, 256),
        )
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                fullGrid.add(Tile(id++, values[r][c], r, c))
            }
        }
        assertFalse(GameEngine.hasAvailableMoves(fullGrid))
    }

    @Test
    fun `daily board is deterministic for same date key`() {
        val boardA = GameEngine.createDailyBoard("2026-12-08").map { Triple(it.row, it.col, it.value) }
        val boardB = GameEngine.createDailyBoard("2026-12-08").map { Triple(it.row, it.col, it.value) }
        assertEquals(boardA, boardB)
    }

    @Test
    fun `undo after reaching 2048 restores pre-win state`() {
        val initial = listOf(
            Tile(1, 1024, 0, 0),
            Tile(2, 1024, 0, 1),
        )
        val state = GameState(mode = GameMode.CLASSIC, tiles = initial)
        val (wonState, _) = GameEngine.applyMove(state, Direction.LEFT, Random(42))
        assertTrue(wonState.hasWon)
        assertTrue(wonState.showWinOverlay)

        val undone = GameEngine.undo(wonState)
        assertFalse(undone.hasWon)
        assertFalse(undone.hasReached2048)
        assertFalse(undone.showWinOverlay)
        assertEquals(2, undone.tiles.size)
    }

    @Test
    fun `ghost tiles retain source coordinates when merging`() {
        val initial = listOf(
            Tile(1, 4, 2, 1),
            Tile(2, 4, 2, 3),
        )
        val result = GameEngine.slide(initial, Direction.LEFT, Random(42))
        assertTrue(result.moved)
        assertEquals(2, result.ghostTiles.size)
        assertEquals(listOf(1, 3), result.ghostTiles.map { it.fromCol }.sorted())
        assertEquals(listOf(0, 0), result.ghostTiles.map { it.col })
    }
}
