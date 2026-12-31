/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.DrawingCode;
import dev.jstech.core.client.gui.component.UiContext;
import net.minecraft.client.Minecraft;

/** Takes a drawing somebody shared, from the code of it they copied. */
final class ParadoxCodeDialog extends ParadoxDialog {

    private String code = "";
    private static final int W = 260;

    ParadoxCodeDialog(final ParadoxApp app) {
        super(app, PagePen.say(ParadoxTexts.CODE_TITLE), W, 96);
        final String there = Minecraft.getInstance().keyboardHandler.getClipboard();
        this.code = DrawingCode.read(there) == null ? "" : there;
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        int at = y + 9;
        for (final String line : pen.lines(PagePen.say(ParadoxTexts.CODE_ASKS), w - 2 * EDGE)) {
            pen.text(line, x + EDGE, at, pen.page().ink(), ShellPen.SMALL);
            at += 10;
        }
        final PagePen page = pen.page();
        pen.rect(x + EDGE, at + 3, w - 2 * EDGE - 54, 13, page.page());
        pen.frame(x + EDGE, at + 3, w - 2 * EDGE - 54, 13, page.line(), ShellPen.THIN);
        pen.text(pen.cut(this.code, w - 2 * EDGE - 62, ShellPen.SMALL), x + EDGE + 4, at + 6.4F, page.dim(),
                ShellPen.SMALL);
        page.button("paste", x + w - EDGE - 50, at + 3, 50, PagePen.say(ParadoxTexts.PASTE), false,
                () -> this.code = Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("\\s", ""));
        if (!this.code.isEmpty() && DrawingCode.read(this.code) == null) {
            pen.text(PagePen.say(ParadoxTexts.CODE_WRONG), x + EDGE, at + 21, pen.colours().bad(), ShellPen.SMALL);
        }
    }

    @Override
    void entered() {
        final Drawing read = DrawingCode.read(this.code);
        if (read != null) {
            this.close();
            this.app().show(read, "");
        }
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        final int left = this.footButton(pen, "ok", x + w - 8, y, PagePen.say(ParadoxTexts.OPEN), true, this::entered);
        this.footButton(pen, "cancel", left, y, PagePen.say(ParadoxTexts.CANCEL), false, this::close);
    }
}
