/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.term;

import dev.jstech.computers.operation.payload.program.ProgramGlassPayload;
import dev.jstech.computers.vm.program.SystemScreen;
import dev.jstech.core.gui.TextScreen;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The glasses programs draw on by themselves, at the terminals of the machine whose screen the player has open: kept
 * by terminal as the machine sends them, and drawn by the terminal over its lines, eighty letters by twenty five fitted
 * to the room it has. They go with the screen they came to.
 */
public final class ProgramGlasses {

    private final TextScreen screen =
            new TextScreen(SystemScreen.COLUMNS, SystemScreen.ROWS, TextScreen.GREY, TextScreen.BLACK);
    private int column;
    private int line;
    private boolean cursor;

    private static final Map<Integer, ProgramGlasses> SHOWN = new HashMap<>();
    /* The menu they came to: another one open is another screen, which is told of its own. */
    private static int menu = -1;

    private static final int OPAQUE = 0xFF << 24;
    private static final int CURSOR_H = 2;
    private static final long BLINK = 500L;
    /** A key that reaches a program: every one the keyboard names and those of a control, none of its shifts. */
    private static final int LAST_KEY = GLFW.GLFW_KEY_F12;

    private ProgramGlasses() {
    }

    /** What the machine says of one of them. */
    public static void accept(final ProgramGlassPayload payload, final Player player) {
        keepTo(player.containerMenu.containerId);
        if (!payload.on()) {
            SHOWN.remove(payload.session());
            return;
        }
        final ProgramGlasses glass = SHOWN.computeIfAbsent(payload.session(), number -> new ProgramGlasses());
        for (final ProgramGlassPayload.Row row : payload.rows()) {
            int at = 0;
            for (final ProgramGlassPayload.Run run : row.runs()) {
                final int end = Math.min(row.text().length(), at + run.length());
                if (at < end) {
                    glass.screen.put(at, row.index(), row.text().substring(at, end), OPAQUE | run.ink(),
                            OPAQUE | run.ground());
                }
                at += run.length();
            }
        }
        glass.column = payload.column();
        glass.line = payload.line();
        glass.cursor = payload.cursor();
    }

    /** The glass a program draws on at that terminal, or null while its lines are what is shown. */
    @Nullable
    public static ProgramGlasses at(final int session) {
        final Player player = Minecraft.getInstance().player;
        if (player != null) {
            keepTo(player.containerMenu.containerId);
        }
        return SHOWN.get(session);
    }

    /**
     * The code a key goes to a program by when it is no letter: the arrows, Enter, Escape and the rest; -1 for a
     * letter's own key, which comes as what it types, and for a shift alone.
     */
    public static int codeOf(final int key) {
        return key >= GLFW.GLFW_KEY_ESCAPE && key <= LAST_KEY ? key : -1;
    }

    /** Its letters, for the tests. */
    public TextScreen screen() {
        return this.screen;
    }

    /** Draws it in the box at {@code (x, y)}, as large as fits there, in its middle, black round it. */
    public void render(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h) {
        final TermFace face = TermFace.SMALL;
        final int across = SystemScreen.COLUMNS * face.width();
        final int down = SystemScreen.ROWS * face.height();
        final float times = Math.min((float) w / across, (float) h / down);
        g.fill(x, y, x + w, y + h, OPAQUE);
        g.pose().pushPose();
        g.pose().translate(x + (w - across * times) / 2.0F, y + (h - down * times) / 2.0F, 0);
        g.pose().scale(times, times, 1.0F);
        TextScreenPainter.paint(g, font, face, this.screen, 0, 0, face.height());
        if (this.cursor && System.currentTimeMillis() / BLINK % 2 == 0) {
            final int cx = Math.min(SystemScreen.COLUMNS - 1, this.column) * face.width();
            final int cy = (this.line + 1) * face.height();
            g.fill(cx, cy - CURSOR_H, cx + face.width(), cy, this.screen.ink(Math.min(SystemScreen.COLUMNS - 1,
                    this.column), this.line) | OPAQUE);
        }
        g.pose().popPose();
    }

    private static void keepTo(final int open) {
        if (menu != open) {
            menu = open;
            SHOWN.clear();
        }
    }
}
