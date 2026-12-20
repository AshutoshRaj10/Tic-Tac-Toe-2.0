package com.ashutosh.tictactoe2

enum class Player {
    X, O;

    fun other(): Player = if (this == X) O else X
}

enum class BoardStatus {
    IN_PROGRESS,
    WON_X,
    WON_O,
    DRAW;

    fun isFinished(): Boolean = this != IN_PROGRESS
}

enum class GameResult {
    IN_PROGRESS,
    WON_X,
    WON_O,
    DRAW
}

enum class TimeControl(
    val label: String,
    val category: String,
    val initialSeconds: Int?,
    val incrementSeconds: Int
) {
    BLITZ_5("5 min", "Blitz", 300, 0),
    BLITZ_5_5("5 + 5", "Blitz", 300, 5),
    RAPID_10("10 min", "Rapid", 600, 0),
    RAPID_10_10("10 + 10", "Rapid", 600, 10),
    NO_TIMER("No Timer", "Casual", null, 0)
}

data class SmallBoard(
    val cells: List<Player?> = List(9) { null },
    val status: BoardStatus = BoardStatus.IN_PROGRESS
)

data class GameState(
    val boards: List<SmallBoard> = List(9) { SmallBoard() },
    val currentPlayer: Player = Player.X,
    val activeBigBoardIndex: Int? = null,
    val gameResult: GameResult = GameResult.IN_PROGRESS,
    val lastMove: Pair<Int, Int>? = null
) {
    val xScore: Int get() = boards.count { it.status == BoardStatus.WON_X }
    val oScore: Int get() = boards.count { it.status == BoardStatus.WON_O }

    fun isBoardPlayable(bigIndex: Int): Boolean {
        if (gameResult != GameResult.IN_PROGRESS) return false
        if (boards[bigIndex].status.isFinished()) return false
        return activeBigBoardIndex == null || activeBigBoardIndex == bigIndex
    }
}

object GameEngine {

    private val winningLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    fun newGame(startingPlayer: Player): GameState {
        return GameState(currentPlayer = startingPlayer)
    }

    fun makeMove(state: GameState, bigIndex: Int, smallIndex: Int): GameState {
        if (!state.isBoardPlayable(bigIndex)) return state
        val targetBoard = state.boards[bigIndex]
        if (targetBoard.cells[smallIndex] != null) return state

        val updatedCells = targetBoard.cells.toMutableList().apply {
            this[smallIndex] = state.currentPlayer
        }

        val updatedStatus = evaluateSmallBoard(updatedCells)
        val updatedBoards = state.boards.toMutableList().apply {
            this[bigIndex] = SmallBoard(cells = updatedCells, status = updatedStatus)
        }

        val result = evaluateGameResult(updatedBoards)

        val nextActiveBigBoard = if (result != GameResult.IN_PROGRESS) {
            null
        } else if (updatedBoards[smallIndex].status.isFinished()) {
            null
        } else {
            smallIndex
        }

        return state.copy(
            boards = updatedBoards,
            currentPlayer = if (result == GameResult.IN_PROGRESS) state.currentPlayer.other() else state.currentPlayer,
            activeBigBoardIndex = nextActiveBigBoard,
            gameResult = result,
            lastMove = bigIndex to smallIndex
        )
    }

    private fun evaluateSmallBoard(cells: List<Player?>): BoardStatus {
        for (line in winningLines) {
            val a = cells[line[0]]
            val b = cells[line[1]]
            val c = cells[line[2]]
            if (a != null && a == b && b == c) {
                return if (a == Player.X) BoardStatus.WON_X else BoardStatus.WON_O
            }
        }
        return if (cells.none { it == null }) BoardStatus.DRAW else BoardStatus.IN_PROGRESS
    }

    private fun evaluateGameResult(boards: List<SmallBoard>): GameResult {
        for (line in winningLines) {
            val a = boards[line[0]].status
            val b = boards[line[1]].status
            val c = boards[line[2]].status
            if (a == BoardStatus.WON_X && b == BoardStatus.WON_X && c == BoardStatus.WON_X) {
                return GameResult.WON_X
            }
            if (a == BoardStatus.WON_O && b == BoardStatus.WON_O && c == BoardStatus.WON_O) {
                return GameResult.WON_O
            }
        }

        if (boards.all { it.status.isFinished() }) {
            val xWins = boards.count { it.status == BoardStatus.WON_X }
            val oWins = boards.count { it.status == BoardStatus.WON_O }
            return when {
                xWins > oWins -> GameResult.WON_X
                oWins > xWins -> GameResult.WON_O
                else -> GameResult.DRAW
            }
        }

        return GameResult.IN_PROGRESS
    }
}
