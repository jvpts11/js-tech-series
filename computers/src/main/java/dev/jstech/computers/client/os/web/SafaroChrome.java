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
import dev.jstech.computers.internet.HttpRefusal;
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
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Safaro, the Quince's browser (computers/docs/design/internet.md), as Safari: the window's three lights, back and
 * forward, the address in a pill in the middle of one toolbar, which turns to glass on quinceOS 30; its pages
 * centred, "Safaro Can't Find the Server" and "This Connection Is Not Private", and its Favourites.
 */
@TextHolder
@PaletteHolder
final class SafaroChrome implements IBrowserChrome {

    private final BrowserLayout.Look look;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/safaro",
            new Colours(0xFFFFFFFF, 0xFF1D1D1F, 0xFF6E6E73, 0xFFECECEC, 0xFFDCDCDC, 0xFFD0D0D0, 0xFFF4F0FA,
                    0xFFFFFFFF, 0xFFFF5F57, 0xFFFEBC2E, 0xFF28C840, 0xFF0A66D0, 0xFFF2F2F2, 0xFFF5F5F7, 0xFF8A8A8E,
                    0xFFC8C8CC, 0xFFDCDCE0));
    private static final TextKey CANT_FIND = TextKey.of("jsc.browser.safaro.cant_find",
            "Safaro Can't Find the Server");
    private static final TextKey CANT_FIND_ABOUT = TextKey.of("jsc.browser.safaro.cant_find_about",
            "Safaro can't open the page because it can't find the server \"%s\".");
    private static final TextKey CANT_OPEN = TextKey.of("jsc.browser.safaro.cant_open",
            "Safaro Can't Open the Page");
    private static final TextKey REFUSED_ABOUT = TextKey.of("jsc.browser.safaro.refused_about",
            "Safaro can't open the page because the server \"%s\" refused the connection.");
    private static final TextKey TIMED_OUT_ABOUT = TextKey.of("jsc.browser.safaro.timed_out_about",
            "Safaro can't open the page because the server \"%s\" stopped responding.");
    private static final TextKey NOT_PRIVATE = TextKey.of("jsc.browser.safaro.not_private",
            "This Connection Is Not Private");
    private static final TextKey PRETENDING = TextKey.of("jsc.browser.safaro.pretending",
            "This website may be pretending to be \"%s\" to steal your personal or financial information.");
    private static final TextKey SHOW_DETAILS = TextKey.of("jsc.browser.safaro.show_details", "Show Details");
    private static final TextKey HIDE_DETAILS = TextKey.of("jsc.browser.safaro.hide_details", "Hide Details");
    private static final TextKey WHY_EXPIRED = TextKey.of("jsc.browser.safaro.why_expired",
            "The certificate of \"%s\" has expired.");
    private static final TextKey WHY_NAME = TextKey.of("jsc.browser.safaro.why_name",
            "The certificate was issued for another name, not for \"%s\".");
    private static final TextKey WHY_SELF_SIGNED = TextKey.of("jsc.browser.safaro.why_self_signed",
            "\"%s\" signed its certificate itself: no authority vouches for it.");
    private static final TextKey WHY_REVOKED = TextKey.of("jsc.browser.safaro.why_revoked",
            "The authority that issued the certificate of \"%s\" has taken it back.");
    private static final TextKey WHY_UNTRUSTED = TextKey.of("jsc.browser.safaro.why_untrusted",
            "No authority this computer trusts issued the certificate of \"%s\".");
    private static final TextKey VISIT_ANYWAY = TextKey.of("jsc.browser.safaro.visit_anyway",
            "I understand the risks: visit this website");
    private static final TextKey FAVOURITES = TextKey.of("jsc.browser.safaro.favourites", "Favourites");

    SafaroChrome(final BrowserLayout.Look look) {
        this.look = look;
    }

    @Override
    public BrowserLayout.Look look() {
        return look;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.white(), c.ink(), c.dim(), c.accent(), c.ink(), c.white(), c.edge(), c.bar(),
                c.edge(), c.bar(), 1.5f, 1.25f);
    }

    @Override
    public int defaultWidth() {
        return 460;
    }

    @Override
    public int defaultHeight() {
        return 300;
    }

    @Override
    public void drawChrome(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
        final Colours c = PALETTE.get();
        final boolean glass = look == BrowserLayout.Look.SAFARO_GLASS;
        final int w = parts.toolbar().width();
        g.fill(x, y, x + w, y + 23, glass ? c.glass() : c.bar());
        Draw.outline(g, x, y, w, parts.page().y() + parts.page().height() + 1, c.edge());
        light(g, parts, BrowserLayout.Button.CLOSE, x, y, c.red());
        light(g, parts, BrowserLayout.Button.MINIMIZE, x, y, c.yellow());
        light(g, parts, BrowserLayout.Button.MAXIMIZE, x, y, c.green());
        final BrowserLayout.Box back = parts.buttons().get(BrowserLayout.Button.BACK).moved(x, y);
        final BrowserLayout.Box forward = parts.buttons().get(BrowserLayout.Button.FORWARD).moved(x, y);
        if (glass) {
            g.fill(back.x() - 3, back.y() - 2, forward.x() + forward.width() + 1, back.y() + back.height() + 2,
                    c.glassPill());
        }
        ChromeKit.glyph(g, ChromeKit.LEFT, back.x() + 2, back.y() + 2, 1, view.canBack() ? c.dim() : c.edge());
        ChromeKit.glyph(g, ChromeKit.RIGHT, forward.x() + 2, forward.y() + 2, 1,
                view.canForward() ? c.dim() : c.edge());
        final BrowserLayout.Box address = parts.address().moved(x, y);
        final BrowserLayout.Box pill = new BrowserLayout.Box(address.x(), address.y(),
                address.width() + BrowserLayout.PILL_END, address.height());
        g.fill(pill.x(), pill.y(), pill.x() + pill.width(), pill.y() + pill.height(), glass ? c.glassPill()
                : c.pill());
        final String shown = view.typing() ? view.address() : view.address().replaceFirst("^https?://", "");
        final int textW = Math.min(font.width(shown), address.width() - 16);
        int tx = address.x() + (address.width() - textW) / 2;
        if (view.typing()) {
            tx = address.x() + 6;
        } else if (view.security() == BrowserView.Security.SECURE) {
            ChromeKit.glyph(g, ChromeKit.LOCK, tx - 9, address.y() + 5, 1, c.dim());
        }
        ChromeKit.fitted(g, font, shown, tx, address.y() + 4, address.width() - 12, c.ink());
        if (view.typing() && Util.getMillis() / 530 % 2 == 0) {
            final int cx = tx + font.width(font.plainSubstrByWidth(shown, address.width() - 12, true));
            g.fill(cx, address.y() + 3, cx + 1, address.y() + address.height() - 3, c.ink());
        }
        final BrowserLayout.Box reload = parts.buttons().get(BrowserLayout.Button.RELOAD).moved(x, y);
        ChromeKit.glyph(g, ChromeKit.RELOAD, reload.x() + 2, reload.y() + 2, 1, c.dim());
        g.fill(x + 1, y + 23, x + w - 1, y + 24, c.rule());
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.pageGround());
        final int cx = page.x() + page.width() / 2;
        if (view.refusal().certificate()) {
            ChromeKit.glyph(g, ChromeKit.LOCK_OPEN, cx - 10, page.y() + 24, 4, c.lockGrey());
            centredHeading(g, font, GameText.resolve(NOT_PRIVATE), cx, page.y() + 60, c);
            final int ty = centredLines(g, font, GameText.resolve(PRETENDING.with(view.host())), cx,
                    page.y() + 84, page.width() - 60, c.dim());
            final List<PageButton> out = new ArrayList<>();
            out.add(button(g, font, cx - 110, ty + 10, GameText.resolve(view.details() ? HIDE_DETAILS : SHOW_DETAILS),
                    false, PageButton.Action.DETAILS, c));
            out.add(button(g, font, cx + 10, ty + 10, GameText.resolve(BrowserTexts.GO_BACK), true,
                    PageButton.Action.GO_BACK, c));
            if (view.details()) {
                out.addAll(details(g, font, page, view, ty + 32, c));
            }
            return out;
        }
        ChromeKit.mark(g, BrowserKind.SAFARO, cx - 16, page.y() + 24, 4);
        final boolean noHost = view.refusal() == HttpRefusal.NO_HOST || view.refusal() == HttpRefusal.BAD_URL;
        centredHeading(g, font, GameText.resolve(noHost ? CANT_FIND : CANT_OPEN), cx, page.y() + 64, c);
        final TextKey about = noHost ? CANT_FIND_ABOUT : switch (view.refusal()) {
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> REFUSED_ABOUT;
            default -> TIMED_OUT_ABOUT;
        };
        centredLines(g, font, GameText.resolve(about.with(view.host())), cx, page.y() + 88, page.width() - 60,
                c.dim());
        return List.of();
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.favourites());
        Draw.textScaled(g, font, GameText.resolve(FAVOURITES), page.x() + 30, page.y() + 20, c.ink(), 1.5f);
        return Tiles.draw(g, font, page.x() + page.width() / 2, page.y() + 50, 5, c.white(), c.ink(), c.accent());
    }

    /*
     * What Show Details shows under the buttons: what is wrong with the certificate, and under it the one way on to
     * the site, a link of its own that nobody presses to read more.
     */
    private static List<PageButton> details(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                            final BrowserView view, final int y, final Colours c) {
        final int cx = page.x() + page.width() / 2;
        final TextKey why = switch (view.refusal()) {
            case CERT_EXPIRED -> WHY_EXPIRED;
            case CERT_NAME -> WHY_NAME;
            case CERT_SELF_SIGNED -> WHY_SELF_SIGNED;
            case CERT_REVOKED -> WHY_REVOKED;
            default -> WHY_UNTRUSTED;
        };
        Draw.pushScissor(g, page.x(), page.y(), page.x() + page.width(), page.y() + page.height());
        final int under = centredLines(g, font, GameText.resolve(why.with(view.host())), cx, y, page.width() - 60,
                c.dim());
        final String link = GameText.resolve(VISIT_ANYWAY);
        final int lx = cx - font.width(link) / 2;
        Draw.text(g, font, link, lx, under + 4, c.accent());
        g.fill(lx, under + 13, lx + font.width(link), under + 14, c.accent());
        Draw.popScissor(g);
        return List.of(PageButton.of(new BrowserLayout.Box(lx, under + 3, font.width(link), 11),
                PageButton.Action.PROCEED));
    }

    private static void light(final GuiGraphics g, final BrowserLayout.Parts parts, final BrowserLayout.Button button,
                              final int x, final int y, final int colour) {
        final BrowserLayout.Box box = parts.buttons().get(button).moved(x, y);
        g.fill(box.x() + 1, box.y(), box.x() + box.width() - 1, box.y() + box.height(), colour);
        g.fill(box.x(), box.y() + 1, box.x() + box.width(), box.y() + box.height() - 1, colour);
    }

    private static void centredHeading(final GuiGraphics g, final Font font, final String text, final int cx,
                                       final int y, final Colours c) {
        Draw.textScaled(g, font, text, cx - Math.round(font.width(text) * 0.65f), y, c.ink(), 1.3f);
    }

    private static int centredLines(final GuiGraphics g, final Font font, final String text, final int cx,
                                    final int y, final int width, final int colour) {
        int at = y;
        for (final FormattedCharSequence line : font.split(Component.literal(text), width)) {
            Draw.text(g, font, line, cx - font.width(line) / 2, at, colour);
            at += 10;
        }
        return at;
    }

    private static PageButton button(final GuiGraphics g, final Font font, final int x, final int y,
                                     final String label, final boolean main, final PageButton.Action action,
                                     final Colours c) {
        final BrowserLayout.Box box = new BrowserLayout.Box(x, y, Math.max(100, font.width(label) + 16), 15);
        if (main) {
            g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), c.accent());
        } else {
            ChromeKit.field(g, box, c.pageGround(), c.buttonEdge());
        }
        Draw.textCentered(g, font, label, box.x() + box.width() / 2, box.y() + 4, main ? c.white() : c.accent());
        return PageButton.of(box, action);
    }

    /* White and ink, dim words, the toolbar and its pill, edges, quinceOS 30's glass and its pill, the three
     * lights, the accent blue, the error page's ground, the Favourites' ground, the open padlock's grey, a button's
     * edge, the rule under the toolbar. */
    private record Colours(int white, int ink, int dim, int bar, int pill, int edge, int glass, int glassPill,
                           int red, int yellow, int green, int accent, int pageGround, int favourites, int lockGrey,
                           int buttonEdge, int rule) {
    }
}
