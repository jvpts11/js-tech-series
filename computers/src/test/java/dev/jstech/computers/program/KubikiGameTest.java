/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.KubikiGame.Shape;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class KubikiGameTest {

    @Test
    void newGame_startsWithAPieceAtTheTopAndNothingScored() {
        final KubikiGame game = new KubikiGame(42L);
        assertEquals(KubikiGame.State.PLAYING, game.state());
        assertEquals(0, game.score());
        assertEquals(0, game.level());
        assertTrue(pieceCellsInRow(game, 0) > 0, "the first piece comes in on the top row");
    }

    @Test
    void read_goesOnFromWhereTheGameWasWritten() {
        final KubikiGame game = new KubikiGame(42L);
        game.slide(-1);
        game.drop();
        game.turn(true);
        game.push();
        final KubikiGame twin = KubikiGame.read(game.write()).orElseThrow();
        assertEquals(game.write(), twin.write());
        assertEquals(game.landingRow(), twin.landingRow());
        assertEquals(game.score(), twin.score());
        assertEquals(game.next(), twin.next());
    }

    @Test
    void read_refusesWhatNoGameWrote() {
        assertTrue(KubikiGame.read("").isEmpty());
        assertTrue(KubikiGame.read("300").isEmpty());
        final String written = new KubikiGame(1L).write();
        assertTrue(KubikiGame.read(written.substring(1)).isEmpty());
        assertTrue(KubikiGame.read(written + "I").isEmpty());
    }

    @Test
    void deal_givesEverySevenShapesBeforeAnyComesAgain() {
        final KubikiGame game = new KubikiGame(7L);
        final Set<Shape> seen = EnumSet.noneOf(Shape.class);
        seen.add(game.piece());
        for (int piece = 1; piece < Shape.values().length; piece++) {
            // Each to a wall in turn, so seven pieces never pile up to the top.
            slideAll(game, piece % 2 == 0 ? -1 : 1);
            game.drop();
            assertFalse(game.isOver());
            assertTrue(seen.add(game.piece()), "a shape came twice in one bag: " + game.piece());
        }
        assertEquals(EnumSet.allOf(Shape.class), seen);
    }

    @Test
    void sameSeed_dealsTheSameGame() {
        final KubikiGame one = new KubikiGame(99L);
        final KubikiGame two = new KubikiGame(99L);
        for (int piece = 0; piece < 20; piece++) {
            assertEquals(one.piece(), two.piece());
            one.drop();
            two.drop();
        }
    }

    @Test
    void slide_stopsAtTheWalls() {
        final KubikiGame game = KubikiGame.dealing(Shape.O);
        int moved = 0;
        while (game.slide(-1)) {
            moved++;
        }
        assertEquals(4, moved, "the square comes in at the middle, four cells from the left wall");
        assertFalse(game.slide(-1));
        assertTrue(game.isPiece(0, 0));
    }

    @Test
    void turn_againstAWall_isNudgedOffItAndStillTurns() {
        final KubikiGame game = KubikiGame.dealing(Shape.I);
        assertTrue(game.turn(true), "standing up");
        while (game.slide(1)) {
            // to the right wall
        }
        assertTrue(game.turn(true), "lying down against the wall, nudged back in");
        int lying = -1;
        for (int row = 0; row < KubikiGame.ROWS; row++) {
            if (game.isPiece(KubikiGame.COLS - 1, row)) {
                lying = row;
            }
        }
        assertTrue(lying >= 0, "the piece reaches the right wall");
        for (int column = KubikiGame.COLS - 4; column < KubikiGame.COLS; column++) {
            assertTrue(game.isPiece(column, lying), "the long piece lies across the last four columns: " + column);
        }
    }

    @Test
    void square_doesNotMoveWhenItTurns() {
        final KubikiGame game = KubikiGame.dealing(Shape.O);
        assertTrue(game.turn(true));
        assertTrue(game.isPiece(4, 0) && game.isPiece(5, 0) && game.isPiece(4, 1) && game.isPiece(5, 1));
    }

    @Test
    void drop_settlesThePieceOnTheFloorAndScoresTwoARow() {
        final KubikiGame game = KubikiGame.dealing(Shape.O);
        final int rows = game.drop();
        assertEquals(KubikiGame.ROWS - 2, rows);
        assertEquals(rows * 2, game.score());
        assertEquals(Shape.O, game.at(4, KubikiGame.ROWS - 1), "the square lies on the floor");
    }

    @Test
    void push_movesARowDownAndScoresOne() {
        final KubikiGame game = KubikiGame.dealing(Shape.T);
        assertTrue(game.push());
        assertEquals(1, game.score());
    }

    @Test
    void fullRow_isClearedAndScoredByTheLevel() {
        // Two long pieces lying side by side and a square fill the floor row from wall to wall.
        final KubikiGame game = KubikiGame.dealing(Shape.I, Shape.I, Shape.O);
        slideAll(game, -1);
        game.drop();
        slideAll(game, 1);
        game.slide(-1);
        game.slide(-1);
        game.drop();
        slideAll(game, 1);
        final int before = game.score();
        game.drop();
        assertEquals(1, game.lastCleared());
        assertEquals(1, game.lines());
        assertTrue(game.score() - before >= 100, "one row is worth a hundred at the first level");
        for (int column = 0; column < 8; column++) {
            assertNull(game.at(column, KubikiGame.ROWS - 1), "the floor row went and what was above dropped");
        }
        assertEquals(Shape.O, game.at(9, KubikiGame.ROWS - 1), "the square's top half is now on the floor");
    }

    @Test
    void fallMillisAt_quickensEveryLevelDownToTheFastest() {
        assertEquals(800L, KubikiGame.fallMillisAt(0));
        assertTrue(KubikiGame.fallMillisAt(1) < KubikiGame.fallMillisAt(0));
        assertTrue(KubikiGame.fallMillisAt(9) < KubikiGame.fallMillisAt(5));
        assertEquals(50L, KubikiGame.fallMillisAt(40));
    }

    @Test
    void stackToTheTop_endsTheGame() {
        final KubikiGame game = KubikiGame.dealing(Shape.O);
        int pieces = 0;
        while (!game.isOver() && pieces < 100) {
            game.drop();
            pieces++;
        }
        assertTrue(game.isOver(), "squares piled in one place reach the top");
        assertEquals(KubikiGame.ROWS / 2, pieces, "ten squares fill the middle columns from floor to top");
        assertFalse(game.slide(1), "nothing moves once it is over");
    }

    private static void slideAll(final KubikiGame game, final int way) {
        while (game.slide(way)) {
            // as far as it goes
        }
    }

    private static int pieceCellsInRow(final KubikiGame game, final int row) {
        int cells = 0;
        for (int column = 0; column < KubikiGame.COLS; column++) {
            if (game.isPiece(column, row)) {
                cells++;
            }
        }
        return cells;
    }
}
