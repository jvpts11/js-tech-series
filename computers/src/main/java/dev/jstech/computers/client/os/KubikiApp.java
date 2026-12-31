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
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Kubiki as a desktop app: the well, the falling piece and where it will land, and beside the well the game's name in
 * Cyrillic, the piece that comes next, the score, the rows cleared, the level and the machine's best.
 *
 * <p>Every rule lives in the pure {@link KubikiGame}; this class draws it, feeds it the keys and lets the piece fall on
 * the clock, since a desktop app is drawn from the render pass and has no tick of its own. A window that has not been
 * drawn for a moment (hidden behind the desktop, its monitor left) finds its game paused when it is looked at again.
 *
 * <p>While a game runs it asks the machine for its music, Korobeiniki, and keeps asking every couple of seconds; the
 * machine plays it from its sound card, or beeps it from the case with none, and stops by itself when the asking
 * stops.
 */
@PaletteHolder
public final class KubikiApp implements IDesktopApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final Button restart;
    private final Button shadowButton;
    private final Button musicButton;
    private OsSkin skin = OsSkin.fallback();
    private KubikiGame game = new KubikiGame(System.nanoTime());
    private int best;
    /* Set on the first key, so a fresh game waits for the player instead of falling alone. */
    private boolean started;
    /* Whether somebody else at the machine has the game's keys, or had them last. */
    private boolean watching;
    private boolean paused;
    private boolean shadow = true;
    private boolean music = true;
    private long lastFallMs = DrawingClock.millis();
    private long lastFrameMs = DrawingClock.millis();
    private long lastAskMs;
    /* Whether the machine has been asked for the music and not yet told to stop it. */
    private boolean asking;
    /* How long this game has been played, the time it was paused or out of sight left out: where its tune is. */
    private long playedMs;

    /* Nine pixels a cell: the well is then wide enough for the words that cross it. */
    private static final int CELL = 9;
    private static final int MARGIN = 4;
    private static final int GAP = 6;
    private static final int PANEL_W = 72;
    /* The room between the panel's ground and its words. */
    private static final int PANEL_PAD = 3;
    private static final int TOOLBAR_H = 15;
    private static final int ROW_H = 11;
    /* How often a running game asks the machine for its music again. */
    private static final long ASK_EVERY_MS = 2_000L;
    /*
     * A window not drawn for this long was out of sight: its game waited where it was, the time it was not seen not
     * counted, and goes on when it is seen again, its tune with it.
     */
    private static final long UNSEEN_MS = 1_000L;
    /* How many rows one frame may catch up on, so a game behind a menu does not drop its piece all at once. */
    private static final int MOST_FALLS = 4;
    /* How much a square's lit and shaded edges are lighter and darker than its face, out of 256. */
    private static final int LIT = 70;
    private static final int SHADED = 70;
    /* How opaque the shadow of where the piece will land is, out of 255. */
    private static final int SHADOW_ALPHA = 0x60;
    /**
     * The well's own colours, which the installed skin does not touch: {@code jsc:game/kubiki}. The seven shapes are
     * the series' own, warm and muted like a poster of the time.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "game/kubiki",
            new Colours(0xFF1C1F27, 0xFF5A5F6E, 0xFF2E323D, 0xFFC8423B, 0xFF3F8F8A, 0xFFD8A23A, 0xFF6E8F3A,
                    0xFF8C4E7E, 0xFF3D6EA8, 0xFFC26A35, 0xFFD9483E, 0xFF9AA2B4, 0xFFEDE6D6, 0xC0000000,
                    0xFFFFFFFF, 0xD014161C, 0xFFE8E0CC));

    public KubikiApp(final IHostAddress host) {
        this.host = host;
        this.restart = root.add(new Button(GameText.resolve(KubikiTexts.NEW), this::newGame));
        this.shadowButton = root.add(new Button(() -> GameText.resolve(KubikiTexts.GHOST), this::toggleShadow));
        this.musicButton = root.add(new Button(() -> GameText.resolve(KubikiTexts.MUSIC), this::toggleMusic));
    }

    @Override
    public String title() {
        return ProgramClient.nameOf("kubiki");
    }

    @Override
    public int defaultWidth() {
        // The window's width, frame included, so the well and the panel beside it get all of theirs inside it.
        return DesktopWindow.windowWidthFor(MARGIN + KubikiGame.COLS * CELL + 2 + GAP + PANEL_W + PANEL_PAD + 1
                + MARGIN);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(TOOLBAR_H + MARGIN + KubikiGame.ROWS * CELL + 2 + MARGIN);
    }

    @Override
    public int minWidth() {
        return defaultWidth();
    }

    @Override
    public int minHeight() {
        return defaultHeight();
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** The best score and the game going on stay with the machine, kept by the computer along with the window. */
    @Override
    public void shares(final SharedFields fields) {
        fields.number("best", () -> best, told -> best = Math.max(0, told))
                .on("shadow", () -> shadow, told -> shadow = told)
                .on("music", () -> music, told -> music = told)
                .on("started", () -> started, told -> started = told)
                .on("paused", () -> paused, told -> paused = told)
                .text("game", () -> game.write(), told -> KubikiGame.read(told).ifPresent(theirs -> {
                    game = theirs;
                    // Whoever has the keys moves the pieces; here they are only seen, until a key is pressed.
                    watching = true;
                }));
    }

    /** Only the best score was kept before the machine kept the game with it. */
    @Override
    public void restoreWords(final String state) {
        try {
            this.best = Math.max(0, Integer.parseInt(state.trim()));
        } catch (final NumberFormatException notANumber) {
            // A state somebody edited into nonsense simply means no best yet.
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        advance();
        askForMusic();
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        layoutToolbar(font, x, y, width);
        root.render(g, ctx);
        final int wellX = x + MARGIN + 1;
        final int wellY = y + TOOLBAR_H + MARGIN + 1;
        drawWell(g, wellX, wellY);
        final int wellW = KubikiGame.COLS * CELL;
        final int wellH = KubikiGame.ROWS * CELL;
        if (game.isOver()) {
            drawOver(g, font, wellX, wellY, wellW, wellH);
        } else if (!started) {
            drawBand(g, font, wellX, wellY, wellW, wellH, GameText.resolve(KubikiTexts.START_HINT));
        } else if (paused) {
            drawBand(g, font, wellX, wellY, wellW, wellH, GameText.resolve(KubikiTexts.PAUSED));
        }
        drawPanel(g, font, wellX + wellW + 1 + GAP, wellY - 1, wellY + wellH + 1);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_N -> {
                newGame();
                return true;
            }
            case GLFW.GLFW_KEY_M -> {
                toggleMusic();
                return true;
            }
            case GLFW.GLFW_KEY_P -> {
                if (started && !game.isOver()) {
                    paused = !paused;
                    lastFallMs = DrawingClock.millis();
                }
                return true;
            }
            default -> {
                return play(key);
            }
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    /** The window closes: the machine is told to stop the music at once rather than when the asking stops. */
    @Override
    public void onClosed() {
        stopMusic();
    }

    /** The game as it stands, for a look at where the keys have taken the piece. */
    public KubikiGame game() {
        return game;
    }

    /** Whether the machine is being asked for the music now. */
    public boolean askingForMusic() {
        return asking;
    }

    /** How long this game has been played, the time it was paused or out of sight left out. */
    public long playedMs() {
        return playedMs;
    }

    /* A key of the game's own: the arrows, the letters beside them and the space bar. */
    private boolean play(final int key) {
        final boolean ours = switch (key) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_UP,
                 GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S,
                 GLFW.GLFW_KEY_SPACE -> true;
            default -> false;
        };
        if (!ours) {
            return false;
        }
        watching = false;
        if (game.isOver()) {
            newGame();
            return true;
        }
        if (!started) {
            started = true;
            lastFallMs = DrawingClock.millis();
        }
        if (paused) {
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> game.slide(-1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> game.slide(1);
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_X -> game.turn(true);
            case GLFW.GLFW_KEY_Z -> game.turn(false);
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> {
                game.push();
                lastFallMs = DrawingClock.millis();
            }
            case GLFW.GLFW_KEY_SPACE -> {
                game.drop();
                lastFallMs = DrawingClock.millis();
            }
            default -> {
                // The keys above are the whole of the game.
            }
        }
        finished();
        return true;
    }

    private void newGame() {
        game = new KubikiGame(System.nanoTime());
        started = false;
        watching = false;
        paused = false;
        playedMs = 0L;
        lastFallMs = DrawingClock.millis();
    }

    private void toggleShadow() {
        shadow = !shadow;
    }

    private void toggleMusic() {
        music = !music;
    }

    private void layoutToolbar(final Font font, final int x, final int y, final int width) {
        int bx = x + MARGIN;
        final int nw = Math.max(30, font.width(GameText.resolve(KubikiTexts.NEW)) + 8);
        restart.setBounds(bx, y + 2, nw, 12);
        bx += nw + 3;
        final int sw = font.width(GameText.resolve(KubikiTexts.GHOST)) + 8;
        shadowButton.setBounds(bx, y + 2, sw, 12);
        shadowButton.setPrimary(shadow);
        final int mw = font.width(GameText.resolve(KubikiTexts.MUSIC)) + 8;
        // Pinned to the right edge, and never left of where the shadow's button ends.
        musicButton.setBounds(Math.max(bx + sw + 3, x + width - MARGIN - mw), y + 2, mw, 12);
        musicButton.setPrimary(music);
    }

    private void drawWell(final GuiGraphics g, final int wx, final int wy) {
        final Colours c = PALETTE.get();
        final int w = KubikiGame.COLS * CELL;
        final int h = KubikiGame.ROWS * CELL;
        g.fill(wx - 1, wy - 1, wx + w + 1, wy + h + 1, c.frame());
        g.fill(wx, wy, wx + w, wy + h, c.well());
        for (int row = 0; row < KubikiGame.ROWS; row++) {
            for (int column = 0; column < KubikiGame.COLS; column++) {
                final int cx = wx + column * CELL;
                final int cy = wy + row * CELL;
                final KubikiGame.Shape at = game.at(column, row);
                if (at != null) {
                    square(g, cx, cy, CELL, shapeColour(c, at));
                } else if (shadow && started && !paused && game.isLanding(column, row)) {
                    g.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1,
                            withAlpha(shapeColour(c, game.piece()), SHADOW_ALPHA));
                } else if ((column + row) % 2 == 0) {
                    // A faint check, so the well reads as cells the pieces fall through rather than a flat box.
                    g.fill(cx + CELL / 2 - 1, cy + CELL / 2 - 1, cx + CELL / 2, cy + CELL / 2, c.grid());
                }
            }
        }
    }

    private void drawPanel(final GuiGraphics g, final Font font, final int px, final int py, final int bottom) {
        final Colours c = PALETTE.get();
        // The panel stands on the well's own ground, so its words read the same on a light skin as on a dark one.
        g.fill(px - PANEL_PAD - 1, py - 1, px + PANEL_W + PANEL_PAD + 1, bottom, c.frame());
        g.fill(px - PANEL_PAD, py, px + PANEL_W + PANEL_PAD, bottom - 1, c.well());
        int at = py + PANEL_PAD;
        centre(g, font, GameText.resolve(KubikiTexts.BANNER), px, at, PANEL_W, c.banner());
        at += ROW_H + 3;
        Draw.text(g, font, GameText.resolve(KubikiTexts.NEXT), px, at, c.label());
        at += ROW_H;
        final int box = 4 * CELL;
        final int bx = px + (PANEL_W - box) / 2;
        g.fill(bx - 1, at - 1, bx + box + 1, at + box + 1, c.frame());
        g.fill(bx, at, bx + box, at + box, c.well());
        final KubikiGame.Shape next = game.next();
        final int[][] cells = next.cells(0);
        final int offset = (4 - next.box()) * CELL / 2;
        for (final int[] cell : cells) {
            square(g, bx + offset + cell[0] * CELL, at + offset + cell[1] * CELL, CELL,
                    shapeColour(c, next));
        }
        at += box + 6;
        at = stat(g, font, px, at, KubikiTexts.SCORE, game.score());
        at = stat(g, font, px, at, KubikiTexts.LINES, game.lines());
        at = stat(g, font, px, at, KubikiTexts.LEVEL, game.level());
        stat(g, font, px, at, KubikiTexts.BEST, Math.max(best, game.score()));
    }

    /* A label and its number under it, right-aligned; where the next pair goes. */
    private int stat(final GuiGraphics g, final Font font, final int px, final int py, final TextKey label,
                     final int value) {
        final Colours c = PALETTE.get();
        Draw.text(g, font, GameText.resolve(label), px, py, c.label());
        final String number = String.valueOf(value);
        Draw.text(g, font, number, px + PANEL_W - font.width(number), py + ROW_H - 1, c.value());
        return py + ROW_H * 2 + 1;
    }

    private void drawOver(final GuiGraphics g, final Font font, final int wx, final int wy, final int w, final int h) {
        final Colours c = PALETTE.get();
        g.fill(wx, wy, wx + w, wy + h, c.overShade());
        centre(g, font, GameText.resolve(KubikiTexts.GAME_OVER), wx, wy + h / 2 - 10, w, c.overInk());
        centre(g, font, String.valueOf(game.score()), wx, wy + h / 2, w, c.value());
        centre(g, font, GameText.resolve(KubikiTexts.AGAIN), wx, wy + h / 2 + 10, w, c.label());
    }

    /* Words on a band of their own across the well, so they read over whatever the well is showing. */
    private void drawBand(final GuiGraphics g, final Font font, final int wx, final int wy, final int w, final int h,
                          final String words) {
        final Colours c = PALETTE.get();
        final int ty = wy + h / 2 - 5;
        g.fill(wx, ty - 2, wx + w, ty + 11, c.hintBand());
        centre(g, font, words, wx, ty + 1, w, c.hint());
    }

    /* Lets the piece fall as many rows as the clock says have come due since the last frame. */
    private void advance() {
        final long now = DrawingClock.millis();
        final long since = now - lastFrameMs;
        lastFrameMs = now;
        // Out of sight the game waited where it was: the time it was not seen does not count.
        if (!started || paused || watching || game.isOver() || since > UNSEEN_MS) {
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
        finished();
    }

    /* A game just ended keeps its score as the machine's best when it beats it. */
    private void finished() {
        if (game.isOver()) {
            best = Math.max(best, game.score());
        }
    }

    /*
     * Asks the machine for the music while a game runs and the music is wanted, and tells it to stop otherwise. A game
     * on a monitor's face asks too, from as far as the face is in sight of its machine: farther off the machine would
     * refuse it, and stops the music by itself once the asking stops.
     */
    private void askForMusic() {
        final boolean near = FaceReach.near(host);
        // Whoever has the keys asks for it, at the place their game is in.
        final boolean wanted = music && started && !paused && !watching && !game.isOver() && near;
        final long now = System.currentTimeMillis();
        if (wanted && (!asking || now - lastAskMs >= ASK_EVERY_MS)) {
            PacketDistributor.sendToServer(new GameMusicPayload(host, true, playedMs));
            asking = true;
            lastAskMs = now;
        } else if (!wanted && near) {
            stopMusic();
        } else if (!wanted) {
            asking = false;
        }
    }

    private void stopMusic() {
        if (asking) {
            PacketDistributor.sendToServer(new GameMusicPayload(host, false, playedMs));
            asking = false;
        }
    }

    /* A square with a lit top and left edge and a shaded bottom and right, so pieces read as blocks. */
    private static void square(final GuiGraphics g, final int x, final int y, final int size, final int colour) {
        g.fill(x, y, x + size, y + size, colour);
        g.fill(x, y, x + size, y + 1, shade(colour, LIT));
        g.fill(x, y, x + 1, y + size, shade(colour, LIT));
        g.fill(x, y + size - 1, x + size, y + size, shade(colour, -SHADED));
        g.fill(x + size - 1, y, x + size, y + size, shade(colour, -SHADED));
    }

    /* The colour lightened (a positive amount) or darkened (a negative one), out of 256, its alpha kept. */
    private static int shade(final int colour, final int amount) {
        final int r = channel((colour >> 16) & 0xFF, amount);
        final int gr = channel((colour >> 8) & 0xFF, amount);
        final int b = channel(colour & 0xFF, amount);
        return withAlpha((r << 16) | (gr << 8) | b, colour >>> 24);
    }

    /* The colour's red, green and blue under the alpha given, from 0 to 255. */
    private static int withAlpha(final int colour, final int alpha) {
        return (alpha << 24) | (colour << 8 >>> 8);
    }

    private static int channel(final int value, final int amount) {
        return amount >= 0 ? value + (255 - value) * amount / 256 : value * (256 + amount) / 256;
    }

    private static int shapeColour(final Colours c, final KubikiGame.Shape shape) {
        return switch (shape) {
            case I -> c.shapeI();
            case O -> c.shapeO();
            case T -> c.shapeT();
            case S -> c.shapeS();
            case Z -> c.shapeZ();
            case J -> c.shapeJ();
            case L -> c.shapeL();
        };
    }

    private static void centre(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                               final int width, final int colour) {
        Draw.text(g, font, text, x + (width - font.width(text)) / 2, y, colour);
    }

    /**
     * The well's colours: its inside, the frame round it and round the next piece's box, the faint check in it, the
     * seven shapes, the game's name over the panel, the panel's labels and numbers, and the end of a game and the band
     * of words across the well.
     */
    private record Colours(int well, int frame, int grid, int shapeI, int shapeO, int shapeT, int shapeS,
                           int shapeZ, int shapeJ, int shapeL, int banner, int label, int value, int overShade,
                           int overInk, int hintBand, int hint) {
    }
}
