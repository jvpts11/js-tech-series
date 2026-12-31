/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Frames 95's Close Program, which stood where the later editions have a Task Manager: the programs that are open, the
 * warning under them, and End Task, Shut Down and Cancel.
 */
@PaletteHolder
final class CloseProgramFace extends TaskFace {

    private int picked;
    private int scroll;

    private static final int PAD = 11;
    private static final int ROW_H = 12;
    private static final int BUTTON_H = 18;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/close_program",
            new Colours(0xFF000080, 0xFFFFFFFF, 0xFF000000));

    CloseProgramFace(final TaskMachine machine, final IWindow window) {
        super(machine, window);
    }

    @Override
    List<TextKey> pages() {
        return List.of();
    }

    @Override
    int defaultWidth() {
        return 270;
    }

    @Override
    int defaultHeight() {
        return 231;
    }

    @Override
    int minHeight() {
        return 170;
    }

    @Override
    TextKey title() {
        return TaskManagerTexts.TITLE_CLOSE_PROGRAM;
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final int listH = h - BUTTON_H - 2 * PAD - 42;
        this.skin().field(g, x + PAD, y + PAD, w - 2 * PAD, listH, false);
        final List<LiveProcess> open = this.programs();
        if (open.stream().noneMatch(one -> one.pid() == this.picked)) {
            this.picked = open.isEmpty() ? 0 : open.getFirst().pid();
        }
        final int rows = (listH - 4) / ROW_H;
        this.scroll = Math.max(0, Math.min(this.scroll, open.size() - rows));
        for (int i = 0; i < Math.min(rows, open.size() - this.scroll); i++) {
            final LiveProcess one = open.get(this.scroll + i);
            final int ry = y + PAD + 2 + i * ROW_H;
            final boolean lit = one.pid() == this.picked;
            if (lit) {
                g.fill(x + PAD + 2, ry, x + w - PAD - 2, ry + ROW_H, c.picked());
            }
            Draw.text(g, this.font(), Texts.clip(this.font(), one.name(), w - 2 * PAD - 10), x + PAD + 5,
                    ry + 2, lit ? c.pickedInk() : c.ink());
            this.hits().add("row:" + one.name(), x + PAD + 2, ry, w - 2 * PAD - 4, ROW_H,
                    () -> this.picked = one.pid());
        }
        TextWall.paragraph(g, this.font(), GameText.resolve(FramesTaskTexts.CLOSE_WARNING), x + PAD,
                y + PAD + listH + 6, w - 2 * PAD, this.skin().text());
        final int bw = (w - 2 * PAD - 12) / 3;
        final int by = y + h - PAD - BUTTON_H + 4;
        Draw.outline(g, x + PAD - 1, by - 1, bw + 2, BUTTON_H + 2, c.ink());
        this.button(g, "end", x + PAD, by, bw, BUTTON_H, TaskManagerTexts.END_TASK, this.picked != 0,
                () -> this.window().end(this.picked));
        this.button(g, "shut_down", x + PAD + bw + 6, by, bw, BUTTON_H, TaskManagerTexts.SHUT_DOWN, true,
                CloseProgramFace::askToShutDown);
        this.button(g, "cancel", x + PAD + 2 * (bw + 6), by, bw, BUTTON_H, TaskManagerTexts.CANCEL, true,
                () -> this.window().close());
    }

    @Override
    List<String> listed() {
        return this.programs().stream().map(LiveProcess::name).toList();
    }

    /** A notch of the wheel over the list. */
    @Override
    void scrollBy(final int rows) {
        this.scroll = Math.max(0, this.scroll + rows);
    }

    /* The windows, then what else of the player's runs with no window: the Explorer and the tray, as 95 listed them. */
    private List<LiveProcess> programs() {
        final List<LiveProcess> out = new ArrayList<>(this.machine().feed().windows());
        for (final LiveProcess one : this.machine().feed().rows()) {
            if (ProcessDef.PLAYER.equals(one.user()) && this.machine().feed().windowKey(one.pid()).isEmpty()) {
                out.add(one);
            }
        }
        return out;
    }

    private static void askToShutDown() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.power().open();
        }
    }

    /** The bar of what is picked, its words, and the words of the rest. */
    private record Colours(int picked, int pickedInk, int ink) {
    }
}
