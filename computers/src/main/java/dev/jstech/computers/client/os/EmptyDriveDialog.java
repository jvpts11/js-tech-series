/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;
import org.lwjgl.glfw.GLFW;

/**
 * What the Frames say when a drive with nothing in it is opened. Frames 95 calls it not accessible, the device not
 * ready, with Retry and Cancel; the later editions ask for a disk, with OK and Cancel. Retry and OK look again, and
 * open the drive once something is in it.
 */
@PaletteHolder
@TextHolder
final class EmptyDriveDialog {

    private boolean open;
    private boolean classic;
    private String driveName = "";
    private String letter = "";
    private String key = "";
    /* Where the dialog stood when last drawn, so a click lands where it was drawn. */
    private int dx;
    private int dy;
    /* Where the pointer was as it was drawn. */
    private int pointerX;
    private int pointerY;

    private static final float HOVER = 0.14F;
    private static final int W = 170;
    private static final int H = 72;
    private static final int TITLE_H = 13;
    private static final int BUTTON_W = 40;
    private static final int BUTTON_H = 12;
    /** The later editions' dialog, as the approved picture draws it. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/frames_insert_disk",
            new Colours(0xFFFFFFFF, 0xFF1883D7, 0xFFF0F0F0, 0xFF000000, 0xFF1E64C8, 0xFFE1E1E1, 0xFFADADAD,
                    0xFF0078D7, 0xFFE00000, 0x30000000));

    private static final TextKey INSERT_TITLE = TextKey.of("jsc.files.empty_drive.insert_title", "Insert disk");
    private static final TextKey INSERT = TextKey.of("jsc.files.empty_drive.insert", "Please insert a disk into");
    private static final TextKey DRIVE = TextKey.of("jsc.files.empty_drive.drive", "%s (%s:).");
    private static final TextKey NOT_ACCESSIBLE = TextKey.of("jsc.files.empty_drive.not_accessible",
            "%s:\\ is not accessible.");
    private static final TextKey NOT_READY = TextKey.of("jsc.files.empty_drive.not_ready", "The device is not ready.");
    private static final TextKey OK = TextKey.of("jsc.files.empty_drive.ok", "OK");
    private static final TextKey RETRY = TextKey.of("jsc.files.empty_drive.retry", "Retry");
    private static final TextKey CANCEL = TextKey.of("jsc.files.empty_drive.cancel", "Cancel");

    boolean isOpen() {
        return open;
    }

    /** Opens on the empty drive {@code driveName} at {@code letter}, volume {@code key}, in that edition's way. */
    void open(final String driveName, final String letter, final String key, final boolean classic) {
        this.open = true;
        this.classic = classic;
        this.driveName = driveName;
        this.letter = letter;
        this.key = key;
    }

    void close() {
        open = false;
    }

    /** The volume the dialog is about. */
    String key() {
        return key;
    }

    /** Draws the dialog centred over the window's content {@code (x, y, w, h)}. */
    void render(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w,
                final int h, final int mouseX, final int mouseY) {
        if (!open) {
            return;
        }
        pointerX = mouseX;
        pointerY = mouseY;
        dx = x + Math.max(0, (w - W) / 2);
        dy = y + Math.max(0, (h - H) / 2);
        final Colours c = PALETTE.get();
        if (classic) {
            skin.windowFrame(g, dx, dy, W, H);
            skin.titleBar(g, dx, dy, W, TITLE_H + 1);
            Draw.text(g, font, letter + ":\\", dx + 5, dy + 4, skin.titleText());
            errorMark(g, c, dx + 10, dy + TITLE_H + 8);
            Draw.text(g, font, GameText.resolve(NOT_ACCESSIBLE.with(letter)), dx + 36, dy + TITLE_H + 8, skin.text());
            Draw.text(g, font, GameText.resolve(NOT_READY), dx + 36, dy + TITLE_H + 20, skin.text());
            skin.button(g, font, okX(), buttonY(), BUTTON_W, BUTTON_H, GameText.resolve(RETRY),
                    in(mouseX, mouseY, okX(), buttonY()), false, true);
            skin.button(g, font, cancelX(), buttonY(), BUTTON_W, BUTTON_H, GameText.resolve(CANCEL),
                    in(mouseX, mouseY, cancelX(), buttonY()), false, false);
            return;
        }
        g.fill(dx + 3, dy + 3, dx + W + 3, dy + H + 3, c.shadow());
        g.fill(dx, dy, dx + W, dy + H, c.face());
        Draw.outline(g, dx, dy, W, H, c.edge());
        Draw.text(g, font, GameText.resolve(INSERT_TITLE), dx + 5, dy + 3, c.ink());
        Draw.text(g, font, "x", dx + W - 9, dy + 3, c.ink());
        infoMark(g, c, dx + 9, dy + TITLE_H + 8);
        Draw.text(g, font, GameText.resolve(INSERT), dx + 32, dy + TITLE_H + 8, c.ink());
        Draw.text(g, font, GameText.resolve(DRIVE.with(driveName, letter)), dx + 32, dy + TITLE_H + 17, c.ink());
        g.fill(dx + 1, dy + H - 20, dx + W - 1, dy + H - 1, c.footer());
        button(g, font, c, okX(), GameText.resolve(OK), true);
        button(g, font, c, cancelX(), GameText.resolve(CANCEL), false);
    }

    /**
     * A click while the dialog is up: Retry or OK looks again, Cancel or the cross gives up. Returns what came of
     * it: {@link Answer#AGAIN} to look at the drive again, {@link Answer#CLOSE}, or {@link Answer#NONE}.
     */
    Answer click(final double mx, final double my) {
        if (!open) {
            return Answer.NONE;
        }
        if (in(mx, my, okX(), buttonY())) {
            return Answer.AGAIN;
        }
        if (in(mx, my, cancelX(), buttonY()) || mx >= dx + W - 12 && mx < dx + W && my >= dy && my < dy + TITLE_H) {
            close();
            return Answer.CLOSE;
        }
        return Answer.NONE;
    }

    /** Enter looks again, Escape gives up. */
    Answer keyPressed(final int key) {
        if (!open) {
            return Answer.NONE;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            return Answer.AGAIN;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return Answer.CLOSE;
        }
        return Answer.NONE;
    }

    private int okX() {
        return dx + W - 2 * BUTTON_W - 10;
    }

    private int cancelX() {
        return dx + W - BUTTON_W - 5;
    }

    private int buttonY() {
        return dy + H - BUTTON_H - 4;
    }

    private boolean in(final double mx, final double my, final int bx, final int by) {
        return mx >= bx && mx < bx + BUTTON_W && my >= by && my < by + BUTTON_H;
    }

    private void button(final GuiGraphics g, final Font font, final Colours c, final int x, final String words,
                        final boolean primary) {
        final int y = buttonY();
        final boolean over = in(pointerX, pointerY, x, y);
        g.fill(x, y, x + BUTTON_W, y + BUTTON_H, over ? FastColor.ARGB32.lerp(HOVER, c.button(), c.primary())
                : c.button());
        Draw.outline(g, x, y, BUTTON_W, BUTTON_H, primary || over ? c.primary() : c.buttonEdge());
        Draw.text(g, font, words, x + (BUTTON_W - font.width(words)) / 2, y + 2, c.ink());
    }

    /* The later editions' information mark: a blue ring with the i in it. */
    private static void infoMark(final GuiGraphics g, final Colours c, final int x, final int y) {
        g.fill(x + 3, y, x + 9, y + 12, c.info());
        g.fill(x, y + 3, x + 12, y + 9, c.info());
        g.fill(x + 1, y + 1, x + 11, y + 11, c.info());
        g.fill(x + 5, y + 2, x + 7, y + 4, c.face());
        g.fill(x + 5, y + 5, x + 7, y + 10, c.face());
    }

    /* Frames 95's error mark: a red disc with a white cross. */
    private static void errorMark(final GuiGraphics g, final Colours c, final int x, final int y) {
        g.fill(x + 4, y, x + 12, y + 16, c.error());
        g.fill(x, y + 4, x + 16, y + 12, c.error());
        g.fill(x + 1, y + 1, x + 15, y + 15, c.error());
        for (int i = 0; i < 6; i++) {
            g.fill(x + 5 + i, y + 5 + i, x + 6 + i, y + 6 + i, c.face());
            g.fill(x + 10 - i, y + 5 + i, x + 11 - i, y + 6 + i, c.face());
        }
    }

    /** What a click or key came to. */
    enum Answer {
        NONE,
        AGAIN,
        CLOSE
    }

    /** The dialog's colours, as the palette names them. */
    private record Colours(int face, int edge, int footer, int ink, int info, int button, int buttonEdge, int primary,
                           int error, int shadow) {
    }
}
