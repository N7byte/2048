package com.example.game

enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

enum class GameMode {
    CLASSIC,
    DAILY,
}

data class Tile(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val isNew: Boolean = false,
    val isMerged: Boolean = false,
    val fromRow: Int = row,
    val fromCol: Int = col,
)

data class BoardSnapshot(
    val tiles: List<Tile>,
    val score: Int,
    val moves: Int,
    val hasWon: Boolean = false,
    val hasReached2048: Boolean = false,
    val keepGoing: Boolean = false,
)

data class MoveResult(
    val moved: Boolean,
    val tiles: List<Tile>,
    val ghostTiles: List<Tile>,
    val scoreGained: Int,
    val mergedValues: List<Int>,
)

data class GameState(
    val mode: GameMode = GameMode.CLASSIC,
    val tiles: List<Tile> = emptyList(),
    val ghostTiles: List<Tile> = emptyList(),
    val score: Int = 0,
    val bestScore: Int = 0,
    val moves: Int = 0,
    val hasWon: Boolean = false,
    val hasReached2048: Boolean = false,
    val keepGoing: Boolean = false,
    val isGameOver: Boolean = false,
    val undoStack: List<BoardSnapshot> = emptyList(),
    val dailyDateKey: String = "",
    val dailyTargetTile: Int = 512,
    val dailyMaxMoves: Int = 150,
) {
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val highestTile: Int get() = tiles.maxOfOrNull { it.value } ?: 0
    val showWinOverlay: Boolean get() = hasWon && !keepGoing
    val showGameOverOverlay: Boolean get() = isGameOver && !showWinOverlay
}
