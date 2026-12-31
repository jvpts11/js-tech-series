/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.UiContext;

/** Asks what a drawing is called, and what is written under that. */
final class ParadoxTitleDialog extends ParadoxDialog {

    private final ParadoxPage page;
    private String title;
    private String about;
    private boolean begun;

    ParadoxTitleDialog(final ParadoxPage page) {
        super(page.app(), PagePen.say(ParadoxDialogTexts.NAME_TITLE), 220, 72);
        this.page = page;
        this.title = page.drawing().title();
        this.about = page.drawing().about();
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        pen.text(PagePen.say(ParadoxTexts.NAME), x + EDGE, y + 11, pen.page().dim(), ShellPen.SMALL);
        this.field(pen, ctx, "title", this.title, x + 56, y + 8, w - 66, words -> this.title = words);
        pen.text(PagePen.say(ParadoxTexts.UNDER), x + EDGE, y + 28, pen.page().dim(), ShellPen.SMALL);
        this.field(pen, ctx, "about", this.about, x + 56, y + 25, w - 66, words -> this.about = words);
        if (!this.begun) {
            this.begun = true;
            this.fields().enter("title");
        }
    }

    @Override
    void entered() {
        this.fields().leave();
        this.close();
        this.page.change(() -> {
            this.page.drawing().title(this.title);
            this.page.drawing().about(this.about);
        });
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        final int left = this.footButton(pen, "ok", x + w - 8, y, PagePen.say(ParadoxTexts.OK), true, this::entered);
        this.footButton(pen, "cancel", left, y, PagePen.say(ParadoxTexts.CANCEL), false, this::close);
    }
}
