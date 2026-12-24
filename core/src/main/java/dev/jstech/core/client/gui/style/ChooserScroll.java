/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.style;

import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.ScrollState;
import dev.jstech.core.gui.layout.StyleChooserLayout;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import org.jetbrains.annotations.Nullable;

/**
 * How far one of the style chooser's lists is scrolled: the wheel anywhere over the list, and a bar at its right edge
 * while it holds more rows than it shows, which a click or a drag moves.
 */
final class ChooserScroll extends AbstractWidget {

    private final IntSupplier rows;
    private final ScrollBar bar = new ScrollBar(() -> state().maxOffset(), this::first, this::scrollTo);
    private int offset;

    /** How wide the bar is. */
    private static final int BAR = 4;

    /** The scroll of a list of as many rows as {@code rows} says, asked each time. */
    ChooserScroll(final IntSupplier rows) {
        super(0, 0, 0, 0, CommonComponents.EMPTY);
        this.rows = rows;
    }

    /** Puts it over its list, {@code (x, y)} its top left. */
    void placeOver(final int x, final int y, final int width, final int height) {
        setX(x);
        setY(y);
        setSize(width, height);
        bar.setBounds(x + width - BAR - 1, y + 1, BAR, height - 2);
    }

    /** The first row shown. */
    int first() {
        return state().offset();
    }

    /** The room the bar takes at the rows' right end, none while every row fits. */
    int room() {
        return state().isScrollable() ? BAR + 1 : 0;
    }

    /** Scrolls just as far as shows row {@code index}. */
    void show(final int index) {
        offset = state().showing(index).offset();
    }

    /** Whether the bar is there and {@code (x, y)} is on it. */
    boolean onBar(final double x, final double y) {
        return state().isScrollable() && bar.contains(x, y);
    }

    /** Draws the bar over the list, once the list is drawn. */
    void draw(final GuiGraphics g, final UiContext ctx) {
        bar.render(g, ctx);
    }

    @Override
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        if (scrollY == 0 || !state().isScrollable()) {
            return false;
        }
        offset = state().scrolledBy(scrollY > 0 ? -1 : 1).offset();
        return true;
    }

    @Override
    public void onClick(final double x, final double y) {
        bar.mouseClicked(x, y, 0);
    }

    @Override
    public void playDownSound(final SoundManager sounds) {
        // A scroll bar makes no sound.
    }

    /* The list's rows are the screen's own: the keyboard finds nothing here to stop at. */
    @Nullable
    @Override
    public ComponentPath nextFocusPath(final FocusNavigationEvent event) {
        return null;
    }

    @Override
    protected boolean clicked(final double x, final double y) {
        return onBar(x, y);
    }

    @Override
    protected void onDrag(final double x, final double y, final double dragX, final double dragY) {
        bar.mouseDragged(x, y, 0);
    }

    @Override
    protected void renderWidget(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        // The screen draws it itself, over the list it belongs to.
    }

    @Override
    protected void updateWidgetNarration(final NarrationElementOutput narration) {
        // The rows say what they are; the bar beside them has nothing to add.
    }

    private void scrollTo(final int first) {
        offset = first;
    }

    private ScrollState state() {
        return new ScrollState(rows.getAsInt(), StyleChooserLayout.rows(), offset);
    }
}
