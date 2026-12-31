/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/** What the file managers of GNOME, KDE Plasma and Cinnamon share: their theme's colours. */
abstract class UnixFiles extends FilesFace {

    private final UnixInk.Desk desk;

    protected UnixFiles(final IFilesWindow window, final OsSkin skin, final UnixInk.Desk desk) {
        super(window, skin);
        this.desk = desk;
    }

    @Override
    final boolean suits(final OsSkin now, final boolean droidix) {
        return !droidix && now.unixInk() != null && now.unixInk().desk() == this.desk;
    }

    @Override
    final ShellPen pen(final GuiGraphics g, final Font font, @Nullable final List<ShellPen.Hit> to, final int mouseX,
                       final int mouseY) {
        return new UnixPen(g, font, this.ink(), to, mouseX, mouseY);
    }

    protected final UnixInk ink() {
        return this.skin.unixInk();
    }

    protected final UnixInk.Colours colours() {
        return this.ink().colours();
    }

    protected final boolean old() {
        return this.ink().face() == UnixInk.Face.STANDARD;
    }

    /** A cell in its theme's colours, lit along its foot where the theme is of glass. */
    protected final void picked(final UnixPen pen, final float x, final float y, final float w, final float h,
                                final boolean over, final boolean chosen) {
        if (!over && !chosen) {
            return;
        }
        pen.rect(x, y, w, h, chosen ? this.colours().picked() : pen.hover());
        if (chosen && this.ink().glass()) {
            pen.light(x, y + h - ShellPen.EDGE, w, ShellPen.EDGE);
        }
    }

    /** A sign of a bar that does something, dim when it cannot now. */
    protected final void sign(final UnixPen pen, final String id, final String[] mark, final float x, final float y,
                              final boolean can, final Runnable pressed) {
        if (can && pen.over(x - 4, y - 4, mark[0].length() + 8, mark.length + 8)) {
            pen.rect(x - 4, y - 4, mark[0].length() + 8, mark.length + 8, pen.hover());
        }
        pen.glyph(mark, x, y, can ? this.colours().ink() : this.colours().dim());
        pen.hit(id, x - 4, y - 5, mark[0].length() + 8, mark.length + 10, can ? pressed : () -> { });
    }
}
