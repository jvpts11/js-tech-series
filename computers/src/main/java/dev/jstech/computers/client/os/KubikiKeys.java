/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.GameMusicPayload;
import dev.jstech.computers.program.KubikiGame;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Kubiki at a terminal, for a system with no desktop to open the window in: UNIX System V on a Vintage machine, whose
 * games came with the system and took the whole glass. The rules are the pure {@link KubikiGame} the window plays too;
 * this draws the well in characters, two to a cell so a cell is as wide as it is tall, with the next piece and the
 * score beside it, takes the keys, and lets the piece fall on the clock, since a terminal program is drawn every
 * frame and has no tick of its own.
 *
 * <p>While a game runs it asks the machine for its music, as the window does, and tells it to stop when the game is
 * over, paused or left.
 */
@PaletteHolder
public final class KubikiKeys implements TtyEditor.IKeys {

    private KubikiGame game = new KubikiGame(System.nanoTime());
    private long lastFallMs = Util.getMillis();
    private long lastFrameMs = Util.getMillis();
    private long lastAskMs;
    private boolean started;
    private boolean paused;
    private boolean music = true;
    private boolean asking;
    private int best;
    private IHostAddress machine;
    /* How long this game has been played, the time it was paused or out of sight left out: where its tune is. */
    private long playedMs;

    /* The CGA colours: the ground, the frame and words, the dim words, and the seven shapes. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "game/kubiki_text",
            new Colours(TextScreen.cga(TextScreen.BLACK), TextScreen.cga(TextScreen.GREY),
                    TextScreen.cga(TextScreen.DARK_GREY), TextScreen.cga(TextScreen.LIGHT_RED),
                    TextScreen.cga(TextScreen.CYAN), TextScreen.cga(TextScreen.YELLOW),
                    TextScreen.cga(TextScreen.GREEN), TextScreen.cga(TextScreen.MAGENTA),
                    TextScreen.cga(TextScreen.LIGHT_BLUE), TextScreen.cga(TextScreen.BROWN)));
    /* Each cell of the well is two characters wide, so the well is twice as tall as it is wide, as it should be. */
    private static final int CELL_W = 2;
    private static final String SQUARE = "██";
    private static final String LANDING = "░░";
    /* How often a running game asks the machine for its music again, and how long unseen it waits where it was. */
    private static final long ASK_EVERY_MS = 2_000L;
    private static final long UNSEEN_MS = 1_000L;
    private static final int MOST_FALLS = 4;
    /* The columns between the well and the panel beside it, and the panel's width. */
    private static final int PANEL_GAP = 3;
    private static final int PANEL_W = 14;

    @Override
    public String status(final TtyEditor editor) {
        return "";
    }

    /** A game opens on nothing to read: no file, so nothing to say about one. */
    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        machine = editor.machine();
        lastFallMs = Util.getMillis();
        lastFrameMs = lastFallMs;
    }

    @Override
    public void closed(final TtyEditor editor) {
        stopMusic();
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        switch (Character.toLowerCase(c)) {
            case 'q' -> quit(editor);
            case 'n' -> newGame();
            case 'm' -> music = !music;
            case 'p' -> {
                if (started && !game.isOver()) {
                    paused = !paused;
                    lastFallMs = Util.getMillis();
                }
            }
            case 'a' -> play(() -> game.slide(-1));
            case 'd' -> play(() -> game.slide(1));
            case 'w', 'x' -> play(() -> game.turn(true));
            case 'z' -> play(() -> game.turn(false));
            case 's' -> play(this::push);
            case ' ' -> play(this::drop);
            default -> {
                // Any other letter is not one of the game's.
            }
        }
        return true;
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_F3, GLFW.GLFW_KEY_ESCAPE -> quit(editor);
            case GLFW.GLFW_KEY_LEFT -> play(() -> game.slide(-1));
            case GLFW.GLFW_KEY_RIGHT -> play(() -> game.slide(1));
            case GLFW.GLFW_KEY_UP -> play(() -> game.turn(true));
            case GLFW.GLFW_KEY_DOWN -> play(this::push);
            default -> {
                // Any other key is not one of the game's; the space bar arrives typed.
            }
        }
        return true;
    }

    @Override
    public TextScreen screen(final TtyEditor editor, final int columns, final int rows) {
        if (machine == null) {
            machine = editor.machine();
        }
        advance();
        askForMusic();
        final Colours ink = PALETTE.get();
        final int wide = KubikiGame.COLS * CELL_W + 2;
        final int tall = KubikiGame.ROWS + 2;
        final int whole = wide + PANEL_GAP + PANEL_W;
        final TextScreen screen = new TextScreen(Math.max(columns, whole), Math.max(rows, tall + 3), ink.words(),
                ink.ground());
        final int left = Math.max(0, (screen.columns() - whole) / 2);
        final int top = Math.max(1, (screen.rows() - tall - 2) / 2);
        screen.box(left, top, wide, tall, ink.words(), ink.ground(), false);
        for (int y = 0; y < KubikiGame.ROWS; y++) {
            for (int x = 0; x < KubikiGame.COLS; x++) {
                final int column = left + 1 + x * CELL_W;
                final int row = top + 1 + y;
                final KubikiGame.Shape at = game.at(x, y);
                if (at != null) {
                    screen.put(column, row, SQUARE, shapeInk(ink, at));
                } else if (started && !paused && game.isLanding(x, y)) {
                    screen.put(column, row, LANDING, shapeInk(ink, game.piece()));
                }
            }
        }
        drawPanel(screen, ink, left + wide + PANEL_GAP, top);
        final String said = game.isOver()
                ? GameText.resolve(KubikiTexts.GAME_OVER) + "  " + GameText.resolve(KubikiTexts.AGAIN)
                : !started ? GameText.resolve(KubikiTexts.START_HINT)
                : paused ? GameText.resolve(KubikiTexts.PAUSED) : "";
        if (!said.isEmpty()) {
            screen.put(left + Math.max(0, (wide - said.length()) / 2), top + tall / 2, said, ink.words(),
                    ink.ground());
        }
        // The keys line is wider than the well and its panel together: it is centred on the whole glass.
        final String keys = GameText.resolve(KubikiTexts.TTY_KEYS);
        screen.put(Math.max(0, (screen.columns() - keys.length()) / 2), top + tall, keys, ink.dim());
        return screen;
    }

    private void drawPanel(final TextScreen screen, final Colours ink, final int px, final int top) {
        screen.put(px, top, ProgramClient.nameOf("kubiki"), ink.words());
        screen.put(px, top + 2, GameText.resolve(KubikiTexts.NEXT), ink.dim());
        final KubikiGame.Shape next = game.next();
        for (final int[] cell : next.cells(0)) {
            screen.put(px + 1 + cell[0] * CELL_W, top + 3 + cell[1], SQUARE, shapeInk(ink, next));
        }
        int row = top + 8;
        row = stat(screen, ink, px, row, KubikiTexts.SCORE, game.score());
        row = stat(screen, ink, px, row, KubikiTexts.LINES, game.lines());
        row = stat(screen, ink, px, row, KubikiTexts.LEVEL, game.level());
        stat(screen, ink, px, row, KubikiTexts.BEST, Math.max(best, game.score()));
    }

    /* A label and its number under it; the row the next pair starts at. */
    private static int stat(final TextScreen screen, final Colours ink, final int px, final int row,
                            final TextKey label, final int value) {
        screen.put(px, row, GameText.resolve(label), ink.dim());
        screen.put(px, row + 1, String.valueOf(value), ink.words());
        return row + 3;
    }

    /* A move of the player's: it starts a waiting game, does nothing while paused, and begins a new one over an ended. */
    private void play(final Runnable move) {
        if (game.isOver()) {
            return;
        }
        if (!started) {
            started = true;
            lastFallMs = Util.getMillis();
        }
        if (paused) {
            return;
        }
        move.run();
        if (game.isOver()) {
            best = Math.max(best, game.score());
        }
    }

    private void push() {
        game.push();
        lastFallMs = Util.getMillis();
    }

    private void drop() {
        game.drop();
        lastFallMs = Util.getMillis();
    }

    private void newGame() {
        game = new KubikiGame(System.nanoTime());
        started = false;
        paused = false;
        playedMs = 0L;
        lastFallMs = Util.getMillis();
    }

    private void quit(final TtyEditor editor) {
        stopMusic();
        editor.quit();
    }

    /* Lets the piece fall as many rows as the clock says have come due since the last frame, a few at most. */
    private void advance() {
        final long now = Util.getMillis();
        final long since = now - lastFrameMs;
        lastFrameMs = now;
        // Out of sight the game waited where it was: the time it was not seen does not count.
        if (!started || paused || game.isOver() || since > UNSEEN_MS) {
            lastFallMs = now;
            return;
        }
        playedMs += since;
        final long fallMs = game.fallMillis();
        int budget = MOST_FALLS;
        while (now - lastFallMs >= fallMs && budget-- > 0 && !game.isOver()) {
            game.step();
            lastFallMs += fallMs;
        }
        if (now - lastFallMs >= fallMs) {
            lastFallMs = now;
        }
        if (game.isOver()) {
            best = Math.max(best, game.score());
        }
    }

    /* Asks the machine for the music while a game runs, and tells it to stop otherwise, from as far as it may ask. */
    private void askForMusic() {
        final boolean near = machine != null && FaceReach.near(machine);
        final boolean wanted = music && started && !paused && !game.isOver() && near;
        final long now = Util.getMillis();
        if (wanted && (!asking || now - lastAskMs >= ASK_EVERY_MS)) {
            PacketDistributor.sendToServer(new GameMusicPayload(machine, true, playedMs));
            asking = true;
            lastAskMs = now;
        } else if (!wanted && near) {
            stopMusic();
        } else if (!wanted) {
            asking = false;
        }
    }

    private void stopMusic() {
        if (asking && machine != null) {
            PacketDistributor.sendToServer(new GameMusicPayload(machine, false, playedMs));
        }
        asking = false;
    }

    private static int shapeInk(final Colours ink, final KubikiGame.Shape shape) {
        return switch (shape) {
            case I -> ink.shapeI();
            case O -> ink.shapeO();
            case T -> ink.shapeT();
            case S -> ink.shapeS();
            case Z -> ink.shapeZ();
            case J -> ink.shapeJ();
            case L -> ink.shapeL();
        };
    }

    /** The well's colours, as the palette above names them. */
    private record Colours(int ground, int words, int dim, int shapeI, int shapeO, int shapeT, int shapeS, int shapeZ,
                           int shapeJ, int shapeL) {
    }
}
