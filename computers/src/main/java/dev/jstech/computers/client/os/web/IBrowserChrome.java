/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * One browser's look (computers/docs/design/internet.md): its bars, buttons and address, the ground its pages are drawn
 * on, and the pages it draws itself, for why no page came and for its start. The engine is the same in every browser;
 * what the player sees of it is the chrome's.
 */
public interface IBrowserChrome {

    /** Which look it is, for where its parts sit. */
    BrowserLayout.Look look();

    /** How it draws a page. */
    PageStyle style();

    /** The window's default width. */
    int defaultWidth();

    /** The window's default height. */
    int defaultHeight();

    /** The titles of its menu bar, in their order; none for a browser that has no menu bar. */
    default List<BrowserMenus.Title> menus() {
        return List.of();
    }

    /**
     * Draws everything inside the window but the page: the menus, the toolbar, the address, the tabs, the status line.
     * {@code x} and {@code y} are the window's content corner.
     */
    void drawChrome(GuiGraphics g, Font font, int x, int y, BrowserLayout.Parts parts, BrowserView view);

    /**
     * Draws what it keeps on the window's title bar, for one whose look has {@link BrowserLayout.Look#titleRoom room}
     * there: its tabs, or its toolbar. {@code x} and {@code y} are the content corner still, the bar standing over it.
     */
    default void drawTitle(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
    }

    /** Draws its own page for why no page came, on {@code page}; what on it can be clicked. */
    List<PageButton> drawRefusal(GuiGraphics g, Font font, BrowserLayout.Box page, BrowserView view);

    /** Draws its start page on {@code page}; what on it can be clicked. */
    List<PageButton> drawStart(GuiGraphics g, Font font, BrowserLayout.Box page, BrowserView view);
}
