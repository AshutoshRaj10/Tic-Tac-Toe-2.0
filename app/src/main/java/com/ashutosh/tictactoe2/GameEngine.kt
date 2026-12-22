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
        if (bigIndex !in boards.indices) return false
        if (boards[bigIndex].status.isFinished()) return false
        return activeBigBoardIndex == null || activeBigBoardIndex == bigIndex
    }
}

object GameEngine {

    private val winningLines: List<List<Int>> = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    fun newGame(startingPlayer: Player): GameState {
        return GameState(currentPlayer = startingPlayer)
    }

    fun makeMove(state: GameState, bigIndex: Int, smallIndex: Int): GameState {
        if (!state.isBoardPlayable(bigIndex)) return state
        if (smallIndex !in 0..8) return state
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

    /**
     * Reconstructs the full history of GameStates from an ordered list of encoded moves
     * (each move stored as bigIndex * 9 + smallIndex). Useful for compact state restoration.
     */
    fun replayHistory(startingPlayer: Player, encodedMoves: List<Int>): List<GameState> {
        val states = mutableListOf(newGame(startingPlayer))
        var current = states.last()
        for (encoded in encodedMoves) {
            if (encoded !in 0..80) continue
            val bigIndex = encoded / 9
            val smallIndex = encoded % 9
            val next = makeMove(current, bigIndex, smallIndex)
            if (next != current) {
                states.add(next)
                current = next
            }
        }
        return states
    }

    /**
     * Returns the 3 winning big-board indices if a player won by 3-in-a-row, or null otherwise.
     */
    fun findWinningLine(boards: List<SmallBoard>): List<Int>? {
        for (line in winningLines) {
            val a = boards[line[0]].status
            val b = boards[line[1]].status
            val c = boards[line[2]].status
            if ((a == BoardStatus.WON_X || a == BoardStatus.WON_O) && a == b && b == c) {
                return line
            }
        }
        return null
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
        val winningLine = findWinningLine(boards)
        if (winningLine != null) {
            return if (boards[winningLine[0]].status == BoardStatus.WON_X) {
                GameResult.WON_X
            } else {
                GameResult.WON_O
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
