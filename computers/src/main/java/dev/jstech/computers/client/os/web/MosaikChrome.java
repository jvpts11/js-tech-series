/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.internet.MosaikPages;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mosaik, the Vintage's browser (computers/docs/design/internet.md), as NCSA's was on the Mac: a row of word buttons,
 * the Title and URL fields, the globe turning in its black box while a page comes, the grey page with blue links; its
 * error a small dialog, and its start page Welcome to Mosaik.
 */
@TextHolder
@PaletteHolder
final class MosaikChrome implements IBrowserChrome {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/mosaik",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF808080, 0xFF40A0FF, 0xFFBFBFBF, 0xFF0000EE, 0xFF606060,
                    0xFFA0A0A0));
    private static final TextKey ERROR = TextKey.of("jsc.browser.mosaik.error", "Mosaik: Error");
    private static final TextKey NO_PROTOCOL = TextKey.of("jsc.browser.mosaik.no_protocol",
            "Mosaik does not know the protocol \"https\".");
    private static final TextKey CANNOT_OPEN = TextKey.of("jsc.browser.mosaik.cannot_open", "It cannot open %s.");
    private static final TextKey DNS = TextKey.of("jsc.browser.mosaik.dns", "Failed DNS lookup.");
    private static final TextKey NO_HOST = TextKey.of("jsc.browser.mosaik.no_host", "Unable to locate host \"%s\".");
    private static final TextKey CONNECT = TextKey.of("jsc.browser.mosaik.connect", "Failed to connect.");
    private static final TextKey REFUSED = TextKey.of("jsc.browser.mosaik.refused", "%s refused the connection.");
    private static final TextKey TIMED_OUT = TextKey.of("jsc.browser.mosaik.timed_out",
            "The connection to %s timed out.");
    private static final TextKey WELCOME = TextKey.of("jsc.browser.mosaik.welcome", "Welcome to Mosaik");
    private static final TextKey ABOUT = TextKey.of("jsc.browser.mosaik.about",
            "Mosaik is a browser for the World Wide Web. Underlined words are links: click one to go there.");
    private static final TextKey WHATS_NEW = TextKey.of("jsc.browser.mosaik.whats_new",
            "What's New on the World Wide Web");
    private static final TextKey STARTING = TextKey.of("jsc.browser.mosaik.starting", "Starting Points");
    private static final TextKey MANUAL = TextKey.of("jsc.browser.mosaik.manual", "The Mosaik Manual");
    private static final String HOME_SITE = "http://" + MosaikPages.HOST + "/";
    private static final int TURN_MS = 160;
    /* What each button of the row does, in the order their words are in. */
    private static final BrowserLayout.Button[] DOES = {BrowserLayout.Button.BACK, BrowserLayout.Button.FORWARD,
        BrowserLayout.Button.HOME, BrowserLayout.Button.RELOAD, BrowserLayout.Button.OPEN, BrowserLayout.Button.SAVE,
        BrowserLayout.Button.CLONE, BrowserLayout.Button.CLOSE};

    @Override
    public BrowserLayout.Look look() {
        return BrowserLayout.Look.MOSAIK;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.page(), c.ink(), c.grey(), c.link(), c.ink(), c.white(), c.ink(), c.white(), c.grey(),
                c.header(), 1.5f, 1.25f);
    }

    @Override
    public int defaultWidth() {
        return 400;
    }

    @Override
    public int defaultHeight() {
        return 300;
    }

    @Override
    public void drawChrome(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
        final Colours c = PALETTE.get();
        final BrowserLayout.Box bar = parts.toolbar().moved(x, y);
        g.fill(bar.x(), bar.y(), bar.x() + bar.width(), bar.y() + bar.height(), c.white());
        for (int i = 0; i < DOES.length; i++) {
            // The row ends at the last button that fits before the globe, as the layout says.
            final BrowserLayout.Box at = parts.buttons().get(DOES[i]);
            if (at == null) {
                break;
            }
            final BrowserLayout.Box box = at.moved(x, y);
            final boolean dim = DOES[i] == BrowserLayout.Button.FORWARD && !view.canForward()
                    || DOES[i] == BrowserLayout.Button.BACK && !view.canBack()
                    || DOES[i] == BrowserLayout.Button.SAVE && view.phase() != BrowserView.Phase.PAGE;
            // The Mac's buttons turned black under a press; one under the pointer here has the thicker line of its day.
            ChromeKit.field(g, box, c.white(), c.ink());
            if (!dim && at.contains(view.mouseX(), view.mouseY())) {
                Draw.outline(g, box.x() + 1, box.y() + 1, box.width() - 2, box.height() - 2, c.ink());
            }
            Draw.text(g, font, BrowserTexts.label(BrowserLayout.MOSAIK_BUTTONS.get(i)), box.x() + 5, y + 7,
                    dim ? c.grey() : c.ink());
        }
        field(g, font, x, y + 21, parts, GameText.resolve(BrowserTexts.TITLE_FIELD), view.title(), c);
        field(g, font, x, y + 37, parts, GameText.resolve(BrowserTexts.URL_FIELD), "", c);
        // The address goes into its field apart from the label, so a selection of it is washed where it stands.
        ChromeKit.address(g, font, view, view.address(), x + 42, y + 40, parts.address().width() - 8, c.ink());
        globe(g, x + parts.toolbar().width() - 45, y + 3, view.phase() == BrowserView.Phase.LOADING, c);
        g.fill(x, y + 55, x + parts.toolbar().width(), y + 56, c.ink());
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.page());
        final List<String> lines = switch (view.refusal()) {
            case BAD_URL -> List.of(GameText.resolve(NO_PROTOCOL), GameText.resolve(CANNOT_OPEN.with(view.address())));
            case NO_HOST -> List.of(GameText.resolve(DNS), GameText.resolve(NO_HOST.with(view.host())));
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> List.of(GameText.resolve(CONNECT),
                    GameText.resolve(REFUSED.with(view.host())));
            default -> List.of(GameText.resolve(CONNECT), GameText.resolve(TIMED_OUT.with(view.host())));
        };
        final PageDialog.Look look = new PageDialog.Look(c.page(), c.white(), c.ink(), c.dialogTitle(), c.white(),
                c.ink());
        return PageDialog.draw(g, font, page, look, GameText.resolve(ERROR), ChromeKit.CROSS, c.ink(), lines,
                List.of(new PageDialog.Choice(GameText.resolve(BrowserTexts.OK), PageButton.Action.DISMISS)));
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.page());
        ChromeKit.glyph(g, ChromeKit.GLOBE, page.x() + 14, page.y() + 10, 4, c.globe());
        Draw.textScaled(g, font, GameText.resolve(WELCOME), page.x() + 54, page.y() + 16, c.ink(), 1.5f);
        int y = ChromeKit.wrapped(g, font, GameText.resolve(ABOUT), page.x() + 14, page.y() + 46, page.width() - 28,
                c.ink()) + 6;
        final List<PageButton> out = new ArrayList<>();
        final String[] paths = {"whats-new.html", "starting-points.html", "manual/"};
        final TextKey[] words = {WHATS_NEW, STARTING, MANUAL};
        for (int i = 0; i < words.length; i++) {
            final String word = GameText.resolve(words[i]);
            final int w = font.width(word);
            Draw.text(g, font, word, page.x() + 24, y, c.link());
            g.fill(page.x() + 24, y + 9, page.x() + 24 + w, y + 10, c.link());
            out.add(new PageButton(new BrowserLayout.Box(page.x() + 24, y, w, 10), PageButton.Action.OPEN,
                    HOME_SITE + paths[i]));
            y += 14;
        }
        return out;
    }

    private static void field(final GuiGraphics g, final Font font, final int x, final int y,
                              final BrowserLayout.Parts parts, final String label, final String value,
                              final Colours c) {
        Draw.text(g, font, label, x + 5, y + 3, c.ink());
        final BrowserLayout.Box box = new BrowserLayout.Box(x + 38, y, parts.address().width(), 13);
        ChromeKit.field(g, box, c.white(), c.ink());
        ChromeKit.fitted(g, font, value, box.x() + 4, y + 3, box.width() - 8, c.ink());
    }

    /* The globe in its black box, turning a step every so often while a page comes. */
    private static void globe(final GuiGraphics g, final int x, final int y, final boolean turning,
                              final Colours c) {
        g.fill(x, y, x + 40, y + 49, c.ink());
        final int step = turning ? (int) (Util.getMillis() / TURN_MS % 3) : 0;
        ChromeKit.glyph(g, ChromeKit.GLOBE, x + 8 + step, y + 11, 3, c.globe());
    }

    /* White and black, the grey of what cannot be clicked, the globe's blue, the page's grey, its links' blue, the
     * error dialog's title bar and a table's heading row. */
    private record Colours(int white, int ink, int grey, int globe, int page, int link, int dialogTitle,
                           int header) {
    }
}
