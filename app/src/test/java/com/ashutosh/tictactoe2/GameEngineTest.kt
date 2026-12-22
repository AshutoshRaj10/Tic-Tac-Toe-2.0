package com.ashutosh.tictactoe2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun newGame_startsWithGivenPlayerAndAllBoardsPlayable() {
        val state = GameEngine.newGame(Player.O)
        assertEquals(Player.O, state.currentPlayer)
        assertEquals(GameResult.IN_PROGRESS, state.gameResult)
        assertNull(state.activeBigBoardIndex)
        assertNull(state.lastMove)
        assertEquals(0, state.xScore)
        assertEquals(0, state.oScore)
        for (i in 0..8) {
            assertTrue(state.isBoardPlayable(i))
        }
    }

    @Test
    fun makeMove_updatesCellSwitchesPlayerAndTargetsNextBoard() {
        val initial = GameEngine.newGame(Player.X)
        val after = GameEngine.makeMove(initial, bigIndex = 4, smallIndex = 2)

        assertEquals(Player.X, after.boards[4].cells[2])
        assertEquals(Player.O, after.currentPlayer)
        assertEquals(2, after.activeBigBoardIndex)
        assertEquals(4 to 2, after.lastMove)
        assertTrue(after.isBoardPlayable(2))
        assertFalse(after.isBoardPlayable(4))
    }

    @Test
    fun makeMove_ignoresOutOfBoundsWrongBoardAndOccupiedCells() {
        val initial = GameEngine.newGame(Player.X)
        assertEquals(initial, GameEngine.makeMove(initial, -1, 0))
        assertEquals(initial, GameEngine.makeMove(initial, 9, 0))
        assertEquals(initial, GameEngine.makeMove(initial, 0, -1))
        assertEquals(initial, GameEngine.makeMove(initial, 0, 9))

        val afterFirst = GameEngine.makeMove(initial, 0, 4)
        // Wrong big board (must play in 4)
        assertEquals(afterFirst, GameEngine.makeMove(afterFirst, 1, 0))
        // Occupied cell in board 0
        val afterSecond = GameEngine.makeMove(afterFirst, 4, 0)
        assertEquals(afterSecond, GameEngine.makeMove(afterSecond, 0, 4))
    }

    @Test
    fun smallBoardWin_updatesStatusAndScore() {
        val wonState = GameEngine.makeMove(
            GameState(
                boards = List(9) { idx ->
                    if (idx == 0) {
                        SmallBoard(
                            cells = listOf(Player.X, Player.X, null, Player.O, Player.O, null, null, null, null),
                            status = BoardStatus.IN_PROGRESS
                        )
                    } else {
                        SmallBoard()
                    }
                },
                currentPlayer = Player.X,
                activeBigBoardIndex = 0
            ),
            bigIndex = 0,
            smallIndex = 2
        )

        assertEquals(BoardStatus.WON_X, wonState.boards[0].status)
        assertEquals(1, wonState.xScore)
        assertEquals(0, wonState.oScore)
        assertFalse(wonState.isBoardPlayable(0))
        assertEquals(2, wonState.activeBigBoardIndex)
    }

    @Test
    fun sendingOpponentToFinishedBoard_grantsFreeMove() {
        val preState = GameState(
            boards = List(9) { idx ->
                when (idx) {
                    2 -> SmallBoard(status = BoardStatus.WON_O)
                    4 -> SmallBoard()
                    else -> SmallBoard()
                }
            },
            currentPlayer = Player.X,
            activeBigBoardIndex = 4
        )

        val next = GameEngine.makeMove(preState, bigIndex = 4, smallIndex = 2)
        assertNull(next.activeBigBoardIndex)
        assertTrue(next.isBoardPlayable(0))
        assertFalse(next.isBoardPlayable(2))
    }

    @Test
    fun smallBoardDraw_detectedAndGrantsFreeMoveWhenTargeted() {
        val preState = GameState(
            boards = List(9) { idx ->
                if (idx == 1) {
                    SmallBoard(
                        cells = listOf(
                            Player.X, Player.O, Player.X,
                            Player.X, Player.O, Player.O,
                            Player.O, Player.X, null
                        ),
                        status = BoardStatus.IN_PROGRESS
                    )
                } else {
                    SmallBoard()
                }
            },
            currentPlayer = Player.X,
            activeBigBoardIndex = 1
        )

        val next = GameEngine.makeMove(preState, bigIndex = 1, smallIndex = 8)
        assertEquals(BoardStatus.DRAW, next.boards[1].status)
        assertEquals(0, next.xScore)
        assertEquals(0, next.oScore)
        assertEquals(GameResult.IN_PROGRESS, next.gameResult)
        assertEquals(8, next.activeBigBoardIndex)

        // Now send X to drawn board 1 -> free move
        val afterRedirect = GameEngine.makeMove(next, bigIndex = 8, smallIndex = 1)
        assertNull(afterRedirect.activeBigBoardIndex)
        assertFalse(afterRedirect.isBoardPlayable(1))
    }

    @Test
    fun overallWin_detectedByThreeSmallBoardsInRow() {
        val preState = GameState(
            boards = List(9) { idx ->
                when (idx) {
                    0 -> SmallBoard(status = BoardStatus.WON_X)
                    4 -> SmallBoard(status = BoardStatus.WON_X)
                    8 -> SmallBoard(
                        cells = listOf(Player.X, Player.X, null, null, null, null, null, null, null),
                        status = BoardStatus.IN_PROGRESS
                    )
                    else -> SmallBoard()
                }
            },
            currentPlayer = Player.X,
            activeBigBoardIndex = 8
        )

        val winState = GameEngine.makeMove(preState, bigIndex = 8, smallIndex = 2)
        assertEquals(GameResult.WON_X, winState.gameResult)
        assertEquals(listOf(0, 4, 8), GameEngine.findWinningLine(winState.boards))
        assertNull(winState.activeBigBoardIndex)
        assertEquals(Player.X, winState.currentPlayer)
        assertFalse(winState.isBoardPlayable(1))
    }

    @Test
    fun allBoardsFinished_tieBreaksByBoxCountOrDraws() {
        // Tie: 3 X wins, 3 O wins, 3 draws (final board completes as DRAW)
        val preDraw = GameState(
            boards = listOf(
                SmallBoard(status = BoardStatus.WON_X),
                SmallBoard(status = BoardStatus.WON_X),
                SmallBoard(status = BoardStatus.WON_O),
                SmallBoard(status = BoardStatus.WON_O),
                SmallBoard(status = BoardStatus.WON_X),
                SmallBoard(status = BoardStatus.DRAW),
                SmallBoard(status = BoardStatus.DRAW),
                SmallBoard(status = BoardStatus.WON_O),
                SmallBoard(
                    cells = listOf(
                        Player.X, Player.O, Player.X,
                        Player.X, Player.O, Player.O,
                        Player.O, Player.X, null
                    ),
                    status = BoardStatus.IN_PROGRESS
                )
            ),
            currentPlayer = Player.X,
            activeBigBoardIndex = 8
        )
        val drawState = GameEngine.makeMove(preDraw, 8, 8)
        assertEquals(GameResult.DRAW, drawState.gameResult)
        assertNull(GameEngine.findWinningLine(drawState.boards))

        // Box-count win without 3-in-a-row: O gets 4 boxes vs X 3 boxes
        val preBoxWin = preDraw.copy(
            boards = preDraw.boards.toMutableList().apply {
                this[8] = SmallBoard(
                    cells = listOf(Player.O, Player.O, null, Player.X, Player.X, null, null, null, null),
                    status = BoardStatus.IN_PROGRESS
                )
            },
            currentPlayer = Player.O
        )
        val boxWinState = GameEngine.makeMove(preBoxWin, 8, 2)
        assertEquals(GameResult.WON_O, boxWinState.gameResult)
        assertNull(GameEngine.findWinningLine(boxWinState.boards))
        assertEquals(3, boxWinState.xScore)
        assertEquals(4, boxWinState.oScore)
    }

    @Test
    fun replayHistory_reconstructsExactStatesAndSkipsInvalidMoves() {
        val moves = listOf(
            4 * 9 + 2, // X at (4,2)
            2 * 9 + 4, // O at (2,4)
            1 * 9 + 0, // Invalid (must play in 4)
            4 * 9 + 0  // X at (4,0)
        )
        val history = GameEngine.replayHistory(Player.X, moves)
        assertEquals(4, history.size)
        assertEquals(Player.X, history[1].boards[4].cells[2])
        assertEquals(Player.O, history[2].boards[2].cells[4])
        assertEquals(Player.X, history[3].boards[4].cells[0])
        assertEquals(4 to 0, history[3].lastMove)
    }
}
