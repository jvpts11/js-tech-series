/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.program.SnakeGame;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.Util;
import org.lwjgl.glfw.GLFW;

/**
 * Snake at a terminal, for a system with no desktop to open the window in: UNIX System V on a Vintage machine, whose
 * games came with the system and took the whole glass, as BSD's snake and worm did. The rules are the pure
 * {@link SnakeGame} the window plays too; this draws the arena in characters, two to a cell so it is as wide as it is
 * tall, takes the arrows, and steps the game on the clock, since a terminal program is drawn every frame and has no
 * tick of its own.
 */
@PaletteHolder
public final class SnakeKeys implements TtyEditor.IKeys {

    private SnakeGame game = new SnakeGame(System.nanoTime(), true);
    private long lastStepMs = Util.getMillis();
    /* Set on the first arrow, so a fresh game waits for the player instead of walking into a wall alone. */
    private boolean started;
    private int best;

    /* The CGA colours of the arena: the ground, the frame and words, the dim words, the body, the head and the food. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "game/snake_text",
            new Colours(TextScreen.cga(TextScreen.BLACK), TextScreen.cga(TextScreen.GREY),
                    TextScreen.cga(TextScreen.DARK_GREY), TextScreen.cga(TextScreen.GREEN),
                    TextScreen.cga(TextScreen.LIGHT_GREEN), TextScreen.cga(TextScreen.LIGHT_RED)));
    /* A game tick in milliseconds, which is what the engine's speeds are counted in. */
    private static final long TICK_MS = 50L;
    /* How many steps one frame may catch up on: a terminal behind a menu for a minute must not kill the snake. */
    private static final int MOST_STEPS = 4;
    /* Each cell of the arena is two characters wide, so the arena is as wide as it is tall. */
    private static final int CELL_W = 2;
    private static final String BODY = "██";
    private static final String FOOD = "<>";

    @Override
    public String status(final TtyEditor editor) {
        return "";
    }

    /** A game opens on nothing to read: no file, so nothing to say about one. */
    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        this.lastStepMs = Util.getMillis();
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        switch (Character.toLowerCase(c)) {
            case 'q' -> editor.quit();
            case 'n' -> newGame();
            case 'w' -> turn(SnakeGame.Direction.UP);
            case 's' -> turn(SnakeGame.Direction.DOWN);
            case 'a' -> turn(SnakeGame.Direction.LEFT);
            case 'd' -> turn(SnakeGame.Direction.RIGHT);
            default -> {
                // Any other letter is not one of the game's.
            }
        }
        return true;
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_F3, GLFW.GLFW_KEY_ESCAPE -> editor.quit();
            case GLFW.GLFW_KEY_UP -> turn(SnakeGame.Direction.UP);
            case GLFW.GLFW_KEY_DOWN -> turn(SnakeGame.Direction.DOWN);
            case GLFW.GLFW_KEY_LEFT -> turn(SnakeGame.Direction.LEFT);
            case GLFW.GLFW_KEY_RIGHT -> turn(SnakeGame.Direction.RIGHT);
            default -> {
                // Any other key is not one of the game's.
            }
        }
        return true;
    }

    @Override
    public TextScreen screen(final TtyEditor editor, final int columns, final int rows) {
        advance();
        final Colours ink = PALETTE.get();
        final int wide = SnakeGame.COLS * CELL_W + 2;
        final int tall = SnakeGame.ROWS + 2;
        final TextScreen screen = new TextScreen(Math.max(columns, wide), Math.max(rows, tall + 4), ink.words(),
                ink.ground());
        final int left = Math.max(0, (screen.columns() - wide) / 2);
        final int top = Math.max(2, (screen.rows() - tall - 2) / 2);
        screen.put(left, top - 2, ProgramClient.nameOf("snake"), ink.words());
        final String score = GameText.resolve(SnakeTexts.SCORE_AND_BEST.with(game.score(), best));
        screen.put(Math.max(left, left + wide - score.length()), top - 2, score, ink.words());
        screen.box(left, top, wide, tall, ink.words(), ink.ground(), false);
        for (int y = 0; y < SnakeGame.ROWS; y++) {
            for (int x = 0; x < SnakeGame.COLS; x++) {
                final int column = left + 1 + x * CELL_W;
                final int row = top + 1 + y;
                if (game.isHead(x, y)) {
                    screen.put(column, row, BODY, ink.head());
                } else if (game.isBody(x, y)) {
                    screen.put(column, row, BODY, ink.body());
                } else if (game.isFood(x, y)) {
                    screen.put(column, row, FOOD, ink.food());
                }
            }
        }
        final String said = game.isDead()
                ? GameText.resolve(SnakeTexts.GAME_OVER) + "   " + GameText.resolve(SnakeTexts.TTY_AGAIN)
                : started ? "" : GameText.resolve(SnakeTexts.START_HINT);
        if (!said.isEmpty()) {
            screen.put(left + Math.max(0, (wide - said.length()) / 2), top + tall / 2, said, ink.words());
        }
        screen.put(left, top + tall, GameText.resolve(SnakeTexts.TTY_KEYS), ink.dim());
        return screen;
    }

    private void turn(final SnakeGame.Direction to) {
        if (game.isDead()) {
            return;
        }
        if (!started) {
            this.started = true;
            this.lastStepMs = Util.getMillis();
        }
        game.turn(to);
    }

    private void newGame() {
        this.game = new SnakeGame(System.nanoTime(), true);
        this.started = false;
        this.lastStepMs = Util.getMillis();
    }

    /* Steps the game as many times as the clock says have come due since the last frame, a few at most. */
    private void advance() {
        final long now = Util.getMillis();
        if (!started || game.isDead()) {
            this.lastStepMs = now;
            return;
        }
        final long stepMs = SnakeGame.Speed.NORMAL.ticksPerStep() * TICK_MS;
        int budget = MOST_STEPS;
        while (now - lastStepMs >= stepMs && budget-- > 0 && !game.isDead()) {
            game.step();
            this.lastStepMs += stepMs;
        }
        if (now - lastStepMs >= stepMs) {
            this.lastStepMs = now;
        }
        if (game.isDead()) {
            this.best = Math.max(best, game.score());
        }
    }

    /** The arena's colours, as the palette above names them. */
    private record Colours(int ground, int words, int dim, int body, int head, int food) {
    }
}
