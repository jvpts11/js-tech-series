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

/**
 * Doodle's Chromo, from the Standard on (computers/docs/design/internet.md), as Chrome: its tabs in the title beside
 * the window's three buttons, the omnibox with the padlock or the red "Not secure"; "This site can't be reached" with
 * the error's code for what went wrong, "Your connection is not private" for a certificate, and the New Tab page.
 */
@TextHolder
@PaletteHolder
final class ChromoChrome implements IBrowserChrome {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/chromo",
            new Colours(0xFFFFFFFF, 0xFF202124, 0xFF5F6368, 0xFFDEE1E6, 0xFFF1F3F4, 0xFFDADCE0, 0xFF1A73E8,
                    0xFFC5221F, 0xFFC0C0C0, 0xFF4285F4, 0xFFF8F9FA, 0xFFE81123, 0xFFF1F3F4));
    private static final TextKey CANT_REACH = TextKey.of("jsc.browser.chromo.cant_reach",
            "This site can't be reached");
    private static final TextKey NO_IP = TextKey.of("jsc.browser.chromo.no_ip",
            "%s's server IP address could not be found.");
    private static final TextKey ASK_DNS = TextKey.of("jsc.browser.chromo.ask_dns",
            "Check the address, or ask the network's DNS: nslookup %s");
    private static final TextKey REFUSED = TextKey.of("jsc.browser.chromo.refused", "%s refused to connect.");
    private static final TextKey NOTHING_LISTENS = TextKey.of("jsc.browser.chromo.nothing_listens",
            "Nothing listens on that port, or a firewall turns it away.");
    private static final TextKey TOOK_TOO_LONG = TextKey.of("jsc.browser.chromo.took_too_long",
            "%s took too long to respond.");
    private static final TextKey CHECK_FIREWALL = TextKey.of("jsc.browser.chromo.check_firewall",
            "A firewall on the way may be dropping the connection.");
    private static final TextKey NOT_PRIVATE = TextKey.of("jsc.browser.chromo.not_private",
            "Your connection is not private");
    private static final TextKey ATTACKERS = TextKey.of("jsc.browser.chromo.attackers",
            "Attackers might be trying to steal your information from %s (for example, passwords, messages, or "
                    + "credit cards).");
    private static final TextKey SEARCH_OR_URL = TextKey.of("jsc.browser.chromo.search_or_url",
            "Search Doodle or type a URL");
    private static final String[] PLUS = {"..#..", "..#..", "#####", "..#..", "..#.."};

    @Override
    public BrowserLayout.Look look() {
        return BrowserLayout.Look.CHROMO;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.white(), c.ink(), c.dim(), c.blue(), c.ink(), c.white(), c.edge(), c.omnibox(),
                c.edge(), c.tile(), 1.5f, 1.25f);
    }

    @Override
    public int defaultWidth() {
        return 460;
    }

    @Override
    public int defaultHeight() {
        return 310;
    }

    @Override
    public void drawChrome(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
        final Colours c = PALETTE.get();
        final int w = parts.toolbar().width();
        g.fill(x, y, x + w, y + 19, c.strip());
        tab(g, font, x + 6, y + 3, view, c);
        controls(g, parts, x, y, view, c);
        g.fill(x, y + 19, x + w, y + 42, c.white());
        icon(g, parts, BrowserLayout.Button.BACK, ChromeKit.LEFT, x, y, view.canBack() ? c.dim() : c.grey());
        icon(g, parts, BrowserLayout.Button.FORWARD, ChromeKit.RIGHT, x, y, view.canForward() ? c.dim() : c.grey());
        icon(g, parts, BrowserLayout.Button.RELOAD, ChromeKit.RELOAD, x, y, c.dim());
        omnibox(g, font, parts.address().moved(x, y), view, c);
        final BrowserLayout.Box menu = parts.buttons().get(BrowserLayout.Button.MENU).moved(x, y);
        ChromeKit.glyph(g, ChromeKit.DOTS, menu.x() + 4, menu.y() + 2, 2, c.dim());
        g.fill(x, y + 42, x + w, y + 43, c.edge());
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        final ModernPages.Look look = new ModernPages.Look(c.white(), c.ink(), c.dim(), c.blue(), c.edge(),
                c.white());
        final HttpRefusal refusal = view.refusal();
        if (refusal.certificate()) {
            return ModernPages.draw(g, font, page, look, ChromeKit.WARN, c.red(), GameText.resolve(NOT_PRIVATE),
                    List.of(GameText.resolve(ATTACKERS.with(view.host()))), certCode(refusal),
                    List.of(new ModernPages.Choice(GameText.resolve(BrowserTexts.ADVANCED),
                                    PageButton.Action.PROCEED),
                            new ModernPages.Choice(GameText.resolve(BrowserTexts.GO_BACK),
                                    PageButton.Action.GO_BACK)));
        }
        // What happened, and under it once Details is pressed what may be behind it and what to try.
        final List<String> all = switch (refusal) {
            case NO_HOST, BAD_URL -> List.of(GameText.resolve(NO_IP.with(view.host())),
                    GameText.resolve(ASK_DNS.with(view.host())));
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> List.of(GameText.resolve(REFUSED.with(view.host())),
                    GameText.resolve(NOTHING_LISTENS));
            default -> List.of(GameText.resolve(TOOK_TOO_LONG.with(view.host())), GameText.resolve(CHECK_FIREWALL));
        };
        final List<String> lines = view.details() ? all : all.subList(0, 1);
        return ModernPages.draw(g, font, page, look, ChromeKit.PLUG, c.dim(), GameText.resolve(CANT_REACH), lines,
                errorCode(refusal), List.of(new ModernPages.Choice(GameText.resolve(view.details()
                                ? BrowserTexts.HIDE_DETAILS : BrowserTexts.DETAILS), PageButton.Action.DETAILS),
                        new ModernPages.Choice(GameText.resolve(BrowserTexts.RELOAD), PageButton.Action.TRY_AGAIN)));
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.white());
        final int cx = page.x() + page.width() / 2;
        final String doodle = GameText.resolve(BrowserTexts.DOODLE);
        Draw.textScaled(g, font, doodle, cx - font.width(doodle) * 3 / 2, page.y() + 24, c.logo(), 3.0f);
        final BrowserLayout.Box search = new BrowserLayout.Box(cx - 140, page.y() + 64, 280, 18);
        g.fill(search.x(), search.y(), search.x() + search.width(), search.y() + search.height(), c.omnibox());
        ChromeKit.glyph(g, ChromeKit.SEARCH, search.x() + 6, search.y() + 5, 1, c.dim());
        Draw.text(g, font, GameText.resolve(SEARCH_OR_URL), search.x() + 18, search.y() + 5, c.dim());
        final List<PageButton> out = new ArrayList<>(Tiles.draw(g, font, cx, page.y() + 96, 4, c.tile(), c.ink(),
                c.blue()));
        // The box hands what is typed to the omnibox, as the real New Tab page's does.
        out.add(PageButton.of(search, PageButton.Action.TYPE));
        return out;
    }

    private static void tab(final GuiGraphics g, final Font font, final int x, final int y, final BrowserView view,
                            final Colours c) {
        final String title = view.title().isEmpty() ? hostOrNew(view) : view.title();
        final int w = Math.min(BrowserLayout.TAB_MOST, font.width(title) + 40);
        g.fill(x, y, x + w, y + 16, c.white());
        ChromeKit.mark(g, BrowserKind.CHROMO, x + 5, y + 4, 1);
        ChromeKit.fitted(g, font, title, x + 17, y + 4, w - 30, c.ink());
        ChromeKit.glyph(g, ChromeKit.CROSS, x + w - 11, y + 5, 1, c.dim());
        ChromeKit.glyph(g, PLUS, x + w + 6, y + 5, 1, c.ink());
    }

    private static String hostOrNew(final BrowserView view) {
        return view.host().isEmpty() ? GameText.resolve(BrowserTexts.NEW_TAB) : view.host();
    }

    /* The omnibox: the padlock and the address, or the red "Not secure" before a crossed-out https. */
    private static void omnibox(final GuiGraphics g, final Font font, final BrowserLayout.Box box,
                                final BrowserView view, final Colours c) {
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), c.omnibox());
        int tx = box.x() + 6;
        if (view.security() == BrowserView.Security.NOT_SECURE) {
            ChromeKit.glyph(g, ChromeKit.WARN, tx, box.y() + 3, 1, c.red());
            final String words = GameText.resolve(BrowserTexts.NOT_SECURE);
            Draw.text(g, font, words, tx + 12, box.y() + 4, c.red());
            tx += 18 + font.width(words);
            g.fill(tx - 4, box.y() + 3, tx - 3, box.y() + box.height() - 3, c.grey());
        } else if (view.security() == BrowserView.Security.SECURE) {
            ChromeKit.glyph(g, ChromeKit.LOCK, tx, box.y() + 5, 1, c.dim());
            tx += 10;
        }
        final String shown = view.typing() ? view.address() : view.address().replaceFirst("^https?://", "");
        ChromeKit.fitted(g, font, shown, tx, box.y() + 4, box.width() - (tx - box.x()) - 6, c.ink());
        if (view.typing() && Util.getMillis() / 530 % 2 == 0) {
            final int cx = tx + font.width(font.plainSubstrByWidth(shown, box.width() - (tx - box.x()) - 6, true));
            g.fill(cx, box.y() + 3, cx + 1, box.y() + box.height() - 3, c.ink());
        }
    }

    /* Frames 10's three buttons at the title's right end, the close red when it is held. */
    private static void controls(final GuiGraphics g, final BrowserLayout.Parts parts, final int x, final int y,
                                 final BrowserView view, final Colours c) {
        final BrowserLayout.Box min = parts.buttons().get(BrowserLayout.Button.MINIMIZE).moved(x, y);
        final BrowserLayout.Box max = parts.buttons().get(BrowserLayout.Button.MAXIMIZE).moved(x, y);
        final BrowserLayout.Box close = parts.buttons().get(BrowserLayout.Button.CLOSE).moved(x, y);
        if (view.pressedControl() == 3) {
            g.fill(close.x(), close.y(), close.x() + close.width(), close.y() + close.height(), c.close());
        }
        g.fill(min.x() + 10, min.y() + 9, min.x() + 20, min.y() + 10, c.ink());
        Draw.outline(g, max.x() + 10, max.y() + 5, 9, 9, c.ink());
        ChromeKit.glyph(g, ChromeKit.CROSS, close.x() + 11, close.y() + 6, 1, c.ink());
    }

    private static void icon(final GuiGraphics g, final BrowserLayout.Parts parts, final BrowserLayout.Button button,
                             final String[] glyph, final int x, final int y, final int colour) {
        final BrowserLayout.Box box = parts.buttons().get(button);
        ChromeKit.glyph(g, glyph, x + box.x() + 2, y + box.y() + 2, 1, colour);
    }

    private static String errorCode(final HttpRefusal refusal) {
        return switch (refusal) {
            case NO_HOST, BAD_URL -> "DNS_PROBE_FINISHED_NXDOMAIN";
            case REFUSED -> "ERR_CONNECTION_REFUSED";
            case EMPTY -> "ERR_EMPTY_RESPONSE";
            case RESET -> "ERR_CONNECTION_RESET";
            case WRONG_VERSION -> "ERR_SSL_PROTOCOL_ERROR";
            case NO_NETWORK -> "ERR_INTERNET_DISCONNECTED";
            default -> "ERR_CONNECTION_TIMED_OUT";
        };
    }

    private static String certCode(final HttpRefusal refusal) {
        return switch (refusal) {
            case CERT_EXPIRED -> "NET::ERR_CERT_DATE_INVALID";
            case CERT_NAME -> "NET::ERR_CERT_COMMON_NAME_INVALID";
            case CERT_REVOKED -> "NET::ERR_CERT_REVOKED";
            default -> "NET::ERR_CERT_AUTHORITY_INVALID";
        };
    }

    /* White, ink and dim ink, the tab strip, the omnibox, the edges, the blue of links and the main button, the
     * red of a warning, the grey of what cannot be clicked, the New Tab's logo blue, a tile, the close button held,
     * the tile's ground. */
    private record Colours(int white, int ink, int dim, int strip, int omnibox, int edge, int blue, int red,
                           int grey, int logo, int tile, int close, int tileGround) {
    }
}
