package com.example.game

import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

object GameEngine {
    const val GRID_SIZE = 4
    const val CLASSIC_WIN_TILE = 2048
    const val DAILY_WIN_TILE = 512
    const val DAILY_MAX_MOVES = 150
    private const val MAX_UNDO_STEPS = 25

    private val idCounter = AtomicLong(1L)

    fun nextTileId(): Long = idCounter.getAndIncrement()

    fun ensureMinTileId(minId: Long) {
        while (true) {
            val current = idCounter.get()
            if (current > minId) break
            if (idCounter.compareAndSet(current, minId + 1)) break
        }
    }

    fun createClassicBoard(random: Random = Random.Default): List<Tile> {
        val cells = (0 until GRID_SIZE * GRID_SIZE).shuffled(random)
        val first = cells[0]
        val second = cells[1]
        return listOf(
            Tile(
                id = nextTileId(),
                value = if (random.nextFloat() < 0.9f) 2 else 4,
                row = first / GRID_SIZE,
                col = first % GRID_SIZE,
                isNew = true,
            ),
            Tile(
                id = nextTileId(),
                value = if (random.nextFloat() < 0.9f) 2 else 4,
                row = second / GRID_SIZE,
                col = second % GRID_SIZE,
                isNew = true,
            ),
        )
    }

    fun createDailyBoard(dateKey: String): List<Tile> {
        val seed = dateKey.fold(1125899906842597L) { acc, c -> acc * 31L + c.code }
        val seededRandom = Random(seed)
        val positions = (0 until GRID_SIZE * GRID_SIZE).shuffled(seededRandom).take(4)
        val starterValues = listOf(2, 2, 4, 8)
        return positions.mapIndexed { index, pos ->
            Tile(
                id = nextTileId(),
                value = starterValues[index],
                row = pos / GRID_SIZE,
                col = pos % GRID_SIZE,
                isNew = true,
            )
        }
    }

    fun slide(
        currentTiles: List<Tile>,
        direction: Direction,
        random: Random = Random.Default,
    ): MoveResult {
        val grid = Array<Array<Tile?>>(GRID_SIZE) { arrayOfNulls(GRID_SIZE) }
        for (tile in currentTiles) {
            if (tile.row in 0 until GRID_SIZE && tile.col in 0 until GRID_SIZE) {
                grid[tile.row][tile.col] = tile.copy(isNew = false, isMerged = false)
            }
        }

        val nextTiles = mutableListOf<Tile>()
        val ghosts = mutableListOf<Tile>()
        var scoreGained = 0
        val mergedValues = mutableListOf<Int>()
        var moved = false

        for (lineIndex in 0 until GRID_SIZE) {
            val line = extractLine(grid, direction, lineIndex)
            val nonEmpty = line.filterNotNull()
            val compacted = mutableListOf<Tile>()

            var i = 0
            while (i < nonEmpty.size) {
                val first = nonEmpty[i]
                val targetPos = mapLineIndexToCoord(direction, lineIndex, compacted.size)
                if (i + 1 < nonEmpty.size && nonEmpty[i + 1].value == first.value) {
                    val second = nonEmpty[i + 1]
                    val newValue = first.value * 2
                    scoreGained += newValue
                    mergedValues.add(newValue)
                    moved = true

                    // Both source tiles slide from their origin to targetPos as ghosts underneath the merged tile
                    ghosts.add(
                        first.copy(
                            fromRow = first.row,
                            fromCol = first.col,
                            row = targetPos.first,
                            col = targetPos.second,
                            isNew = false,
                            isMerged = false,
                        ),
                    )
                    ghosts.add(
                        second.copy(
                            fromRow = second.row,
                            fromCol = second.col,
                            row = targetPos.first,
                            col = targetPos.second,
                            isNew = false,
                            isMerged = false,
                        ),
                    )

                    compacted.add(
                        Tile(
                            id = nextTileId(),
                            value = newValue,
                            row = targetPos.first,
                            col = targetPos.second,
                            isNew = false,
                            isMerged = true,
                        ),
                    )
                    i += 2
                } else {
                    if (first.row != targetPos.first || first.col != targetPos.second) {
                        moved = true
                    }
                    compacted.add(
                        first.copy(
                            fromRow = first.row,
                            fromCol = first.col,
                            row = targetPos.first,
                            col = targetPos.second,
                            isNew = false,
                            isMerged = false,
                        ),
                    )
                    i += 1
                }
            }
            nextTiles.addAll(compacted)
        }

        if (!moved) {
            return MoveResult(
                moved = false,
                tiles = currentTiles.map { it.copy(isNew = false, isMerged = false) },
                ghostTiles = emptyList(),
                scoreGained = 0,
                mergedValues = emptyList(),
            )
        }

        val occupied = nextTiles.map { it.row * GRID_SIZE + it.col }.toSet()
        val emptyCells = (0 until GRID_SIZE * GRID_SIZE).filter { it !in occupied }
        if (emptyCells.isNotEmpty()) {
            val spawnCell = emptyCells[random.nextInt(emptyCells.size)]
            val spawnValue = if (random.nextFloat() < 0.9f) 2 else 4
            nextTiles.add(
                Tile(
                    id = nextTileId(),
                    value = spawnValue,
                    row = spawnCell / GRID_SIZE,
                    col = spawnCell % GRID_SIZE,
                    isNew = true,
                    isMerged = false,
                ),
            )
        }

        return MoveResult(
            moved = true,
            tiles = nextTiles,
            ghostTiles = ghosts,
            scoreGained = scoreGained,
            mergedValues = mergedValues,
        )
    }

    fun applyMove(state: GameState, direction: Direction, random: Random = Random.Default): Pair<GameState, MoveResult> {
        if (state.isGameOver || state.showWinOverlay) {
            return state to MoveResult(false, state.tiles, emptyList(), 0, emptyList())
        }

        val result = slide(state.tiles, direction, random)
        if (!result.moved) {
            return state to result
        }

        val snapshot = BoardSnapshot(
            tiles = state.tiles.map {
                it.copy(
                    isNew = false,
                    isMerged = false,
                    fromRow = it.row,
                    fromCol = it.col,
                )
            },
            score = state.score,
            moves = state.moves,
            hasWon = state.hasWon,
            hasReached2048 = state.hasReached2048,
            keepGoing = state.keepGoing,
        )
        val updatedUndo = (state.undoStack + snapshot).takeLast(MAX_UNDO_STEPS)
        val newScore = state.score + result.scoreGained
        val newBest = maxOf(state.bestScore, newScore)
        val newMoves = state.moves + 1
        val maxTile = result.tiles.maxOfOrNull { it.value } ?: 0

        val wonNow = if (state.mode == GameMode.CLASSIC) {
            state.hasWon || maxTile >= CLASSIC_WIN_TILE
        } else {
            state.hasWon || maxTile >= state.dailyTargetTile
        }
        val reached2048Now = state.hasReached2048 || maxTile >= CLASSIC_WIN_TILE

        val boardDead = !hasAvailableMoves(result.tiles)
        val outOfDailyMoves = state.mode == GameMode.DAILY &&
            newMoves >= state.dailyMaxMoves &&
            !wonNow

        val nextState = state.copy(
            tiles = result.tiles,
            ghostTiles = result.ghostTiles,
            score = newScore,
            bestScore = newBest,
            moves = newMoves,
            hasWon = wonNow,
            hasReached2048 = reached2048Now,
            isGameOver = boardDead || outOfDailyMoves,
            undoStack = updatedUndo,
        )
        return nextState to result
    }

    fun undo(state: GameState): GameState {
        val last = state.undoStack.lastOrNull() ?: return state
        return state.copy(
            tiles = last.tiles,
            ghostTiles = emptyList(),
            score = last.score,
            moves = last.moves,
            hasWon = last.hasWon,
            hasReached2048 = last.hasReached2048,
            keepGoing = last.keepGoing,
            isGameOver = false,
            undoStack = state.undoStack.dropLast(1),
        )
    }

    fun hasAvailableMoves(tiles: List<Tile>): Boolean {
        if (tiles.size < GRID_SIZE * GRID_SIZE) return true
        val grid = Array(GRID_SIZE) { IntArray(GRID_SIZE) }
        for (tile in tiles) {
            if (tile.row in 0 until GRID_SIZE && tile.col in 0 until GRID_SIZE) {
                grid[tile.row][tile.col] = tile.value
            }
        }
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                val v = grid[r][c]
                if (v == 0) return true
                if (r + 1 < GRID_SIZE && grid[r + 1][c] == v) return true
                if (c + 1 < GRID_SIZE && grid[r][c + 1] == v) return true
            }
        }
        return false
    }

    private fun extractLine(
        grid: Array<Array<Tile?>>,
        direction: Direction,
        lineIndex: Int,
    ): List<Tile?> = (0 until GRID_SIZE).map { offset ->
        val (r, c) = mapLineIndexToCoord(direction, lineIndex, offset)
        grid[r][c]
    }

    private fun mapLineIndexToCoord(
        direction: Direction,
        lineIndex: Int,
        offset: Int,
    ): Pair<Int, Int> = when (direction) {
        Direction.LEFT -> lineIndex to offset
        Direction.RIGHT -> lineIndex to (GRID_SIZE - 1 - offset)
        Direction.UP -> offset to lineIndex
        Direction.DOWN -> (GRID_SIZE - 1 - offset) to lineIndex
    }
}
