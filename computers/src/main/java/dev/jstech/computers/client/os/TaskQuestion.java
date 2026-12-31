/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The question a Task Manager asks before it ends a process its system cannot go without: Shut down stays dead until
 * the box that gives up the unsaved work is ticked.
 */
final class TaskQuestion {

    private static final int MOST_W = 220;
    private static final int H = 92;
    private static final int BUTTON_H = 12;

    private TaskQuestion() {
    }

    /** Draws it over a window's room, its buttons answering in {@code hits}; answers whether the box is ticked. */
    static boolean render(final GuiGraphics g, final Font font, final OsSkin skin, final TaskHits hits,
                          final TaskFeed feed, final boolean ticked, final Consumer<Boolean> tick, final int x,
                          final int y, final int w, final int h) {
        final LiveProcess about = feed.askedAbout();
        if (about == null) {
            return false;
        }
        final int dw = Math.min(w - 10, MOST_W);
        final int dx = x + (w - dw) / 2;
        final int dy = y + (h - H) / 2;
        // What is behind takes no press while it stands.
        hits.add("behind", x, y, w, h, () -> { });
        skin.windowShadow(g, dx, dy, dw, H);
        skin.windowFrame(g, dx, dy, dw, H);
        Texts.small(g, font, Texts.clip(font, GameText.resolve(ProcessTableView.ASK_TITLE.with(
                TaskTable.image(about))), dw - 10), dx + 6, dy + 6, skin.accent());
        TextWall.paragraph(g, font, GameText.resolve(ProcessTableView.ASK_TEXT), dx + 6, dy + 18, dw - 12,
                skin.text());
        final int by = dy + H - 30;
        skin.field(g, dx + 6, by, 8, 8, false);
        if (ticked) {
            g.fill(dx + 8, by + 2, dx + 12, by + 6, skin.text());
        }
        Texts.small(g, font, GameText.resolve(ProcessTableView.ABANDON), dx + 18, by + 1, skin.text());
        hits.add("tick", dx + 6, by - 1, dw - 12, 10, () -> tick.accept(!ticked));
        final int foot = dy + H - 16;
        skin.button(g, font, dx + dw - 104, foot, 50, BUTTON_H, GameText.resolve(ProcessTableView.SHUT_DOWN), false,
                false, ticked);
        hits.add("shut_down", dx + dw - 104, foot, 50, BUTTON_H, () -> {
            if (ticked) {
                feed.endConfirmed(about.pid());
                feed.answered();
                tick.accept(false);
            }
        });
        skin.button(g, font, dx + dw - 52, foot, 46, BUTTON_H, GameText.resolve(ProcessTableView.CANCEL), false,
                false, false);
        hits.add("cancel", dx + dw - 52, foot, 46, BUTTON_H, () -> {
            feed.answered();
            tick.accept(false);
        });
        return ticked;
    }
}
