/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.internet.web.HtmlReader;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebLook;
import dev.jstech.computers.internet.web.WebPage;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A page drawn outside a browser (computers/docs/design/internet.md), as a browser of today draws it and smaller, so a
 * narrow box shows a page as wide as a window: a studio's preview of a site while its style is written. Nothing on it
 * answers a click.
 */
public final class PageView {

    private final PagePictures pictures = new PagePictures();
    private final FormState form = new FormState();
    private String html = "";
    private String sheets = "";
    private WebPage page = WebPage.EMPTY;
    private PageLayout.Laid laid;
    private int laidWidth;
    private int scroll;

    /** The pictures the page shows. */
    public PagePictures pictures() {
        return pictures;
    }

    /** Shows the page {@code source} writes, with the style of {@code sheet}; the same again changes nothing. */
    public void show(final String source, final String sheet) {
        if (Objects.equals(source, html) && Objects.equals(sheet, sheets)) {
            return;
        }
        html = source;
        sheets = sheet;
        page = HtmlReader.read(source, sheet, WebLook.STYLES);
        laid = null;
    }

    /** Lays the page out again on the next draw, a picture of it having come. */
    public void relay() {
        laid = null;
    }

    /** Scrolls the page by {@code by} points, never past its top. */
    public void scroll(final int by) {
        scroll = Math.max(0, scroll + by);
    }

    /** Draws the page in a box, {@code scale} times as big as a browser would. */
    public void draw(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                     final float scale) {
        final PageRenderer renderer = new PageRenderer(font, BrowserChromes.of(BrowserLayout.Look.LEDGE).style(),
                pictures);
        final int wide = Math.max(16, Math.round(w / scale));
        final int tall = Math.max(16, Math.round(h / scale));
        final boolean dressed = page.look() != null;
        if (laid == null || laidWidth != wide) {
            laid = PageLayout.lay(page, wide - (dressed ? 0 : PageRenderer.SIDES), renderer);
            laidWidth = wide;
        }
        scroll = Math.min(scroll, Math.max(0, laid.height() - tall));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1.0f);
        renderer.draw(g, laid, new BrowserLayout.Box(0, 0, wide, tall), dressed, scroll, form, false);
        g.pose().popPose();
    }
}
