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
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Midsoft Ledge, Frames 10's to 12's browser (computers/docs/design/internet.md), as Edge: the tab row in the title,
 * the toolbar with its framed address, Autopilot's button at its end on Frames 12; "Hmmm... can't reach this page"
 * for what went wrong, "Your connection isn't private" for a certificate, and its pale blue New tab.
 */
@TextHolder
@PaletteHolder
final class LedgeChrome implements IBrowserChrome {

    private final BrowserLayout.Look look;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/ledge",
            new Colours(0xFFF7F7F7, 0xFFFFFFFF, 0xFF1B1B1F, 0xFF5A5A60, 0xFFEAEAEA, 0xFFD0D0D4, 0xFF0F6CBD,
                    0xFFC42B1C, 0xFFE8F0F8, 0xFFE4ECFB, 0xFF2B7DE9, 0xFFC8D0DC, 0xFFE81123));
    private static final TextKey CANT_REACH = TextKey.of("jsc.browser.ledge.cant_reach",
            "Hmmm... can't reach this page");
    private static final TextKey TYPO = TextKey.of("jsc.browser.ledge.typo", "Check if there is a typo in %s.");
    private static final TextKey ASK_DNS = TextKey.of("jsc.browser.ledge.ask_dns",
            "If spelling is correct, try asking the network's DNS: nslookup %s");
    private static final TextKey REFUSED = TextKey.of("jsc.browser.ledge.refused", "%s refused to connect.");
    private static final TextKey TOO_LONG = TextKey.of("jsc.browser.ledge.too_long", "%s took too long to respond.");
    private static final TextKey FIREWALL = TextKey.of("jsc.browser.ledge.firewall",
            "Check that a firewall on the way lets the page through.");
    private static final TextKey NOT_PRIVATE = TextKey.of("jsc.browser.ledge.not_private",
            "Your connection isn't private");
    private static final TextKey ATTACKERS = TextKey.of("jsc.browser.ledge.attackers",
            "Attackers might be trying to steal your information from %s (for example, passwords, messages, or "
                    + "credit cards).");
    private static final TextKey SEARCH_WEB = TextKey.of("jsc.browser.ledge.search_web", "Search the web");
    private static final String[] AUTOPILOT = {"...##...", "..#..#..", "..#..#..", ".######.", "#.#..#.#",
        "##....##", "#......#"};
    private static final String[] PLUS = {"..#..", "..#..", "#####", "..#..", "..#.."};

    LedgeChrome(final BrowserLayout.Look look) {
        this.look = look;
    }

    @Override
    public BrowserLayout.Look look() {
        return look;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.white(), c.ink(), c.dim(), c.accent(), c.ink(), c.white(), c.edge(), c.ground(),
                c.edge(), c.strip(), 1.5f, 1.25f);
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
        g.fill(x, y + 19, x + w, y + 40, c.ground());
        icon(g, parts, BrowserLayout.Button.BACK, ChromeKit.LEFT, x, y, view.canBack() ? c.dim() : c.edge());
        icon(g, parts, BrowserLayout.Button.RELOAD, ChromeKit.RELOAD, x, y, c.dim());
        final BrowserLayout.Box address = parts.address().moved(x, y);
        ChromeKit.field(g, address, c.white(), c.edge());
        int tx = address.x() + 5;
        if (view.security() != BrowserView.Security.PLAIN) {
            ChromeKit.glyph(g, view.security() == BrowserView.Security.SECURE ? ChromeKit.LOCK : ChromeKit.WARN,
                    tx, address.y() + 4, 1, view.security() == BrowserView.Security.SECURE ? c.dim() : c.red());
            tx += 11;
        }
        ChromeKit.fitted(g, font, view.address(), tx, address.y() + 4, address.width() - (tx - address.x()) - 4,
                c.ink());
        if (view.typing() && Util.getMillis() / 530 % 2 == 0) {
            final int cx = tx + font.width(font.plainSubstrByWidth(view.address(),
                    address.width() - (tx - address.x()) - 4, true));
            g.fill(cx, address.y() + 3, cx + 1, address.y() + address.height() - 3, c.ink());
        }
        final BrowserLayout.Box menu = parts.buttons().get(BrowserLayout.Button.MENU).moved(x, y);
        ChromeKit.glyph(g, ChromeKit.DOTS, menu.x() + 3, menu.y() + 2, 2, c.dim());
        final BrowserLayout.Box autopilot = parts.buttons().get(BrowserLayout.Button.AUTOPILOT);
        if (autopilot != null) {
            final BrowserLayout.Box box = autopilot.moved(x, y);
            g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), c.autopilotFace());
            ChromeKit.glyph(g, AUTOPILOT, box.x() + 5, box.y() + 1, 2, c.autopilot());
        }
        g.fill(x, y + 40, x + w, y + 41, c.edge());
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        final ModernPages.Look look = new ModernPages.Look(c.white(), c.ink(), c.dim(), c.accent(), c.edge(),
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
        final List<String> lines = switch (refusal) {
            case NO_HOST, BAD_URL -> List.of(GameText.resolve(TYPO.with(view.host())),
                    GameText.resolve(ASK_DNS.with(view.host())));
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> List.of(GameText.resolve(REFUSED.with(view.host())));
            default -> List.of(GameText.resolve(TOO_LONG.with(view.host())), GameText.resolve(FIREWALL));
        };
        return ModernPages.draw(g, font, page, look, ChromeKit.GLOBE, c.dim(), GameText.resolve(CANT_REACH), lines,
                errorCode(refusal), List.of(new ModernPages.Choice(GameText.resolve(BrowserTexts.REFRESH),
                        PageButton.Action.TRY_AGAIN)));
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.newTab());
        final int cx = page.x() + page.width() / 2;
        final BrowserLayout.Box search = new BrowserLayout.Box(cx - 150, page.y() + 50, 300, 20);
        ChromeKit.field(g, search, c.white(), c.searchEdge());
        ChromeKit.glyph(g, ChromeKit.SEARCH, search.x() + 7, search.y() + 6, 1, c.accent());
        Draw.text(g, font, GameText.resolve(SEARCH_WEB), search.x() + 20, search.y() + 6, c.dim());
        return Tiles.draw(g, font, cx, page.y() + 92, 5, c.white(), c.ink(), c.accent());
    }

    private static void tab(final GuiGraphics g, final Font font, final int x, final int y, final BrowserView view,
                            final Colours c) {
        final String title = view.title().isEmpty() ? GameText.resolve(BrowserTexts.NEW_TAB) : view.title();
        final int w = Math.min(BrowserLayout.TAB_MOST, font.width(title) + 40);
        g.fill(x, y, x + w, y + 16, c.ground());
        ChromeKit.mark(g, BrowserKind.LEDGE, x + 5, y + 4, 1);
        ChromeKit.fitted(g, font, title, x + 17, y + 4, w - 30, c.ink());
        ChromeKit.glyph(g, ChromeKit.CROSS, x + w - 11, y + 5, 1, c.dim());
        ChromeKit.glyph(g, PLUS, x + w + 6, y + 5, 1, c.ink());
    }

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

    /* The toolbar's ground, white, ink, dim, the tab row, edges, the accent blue, a warning's red, the New tab's
     * pale blue, Autopilot's face and its blue, the search box's edge, the close button held. */
    private record Colours(int ground, int white, int ink, int dim, int strip, int edge, int accent, int red,
                           int newTab, int autopilotFace, int autopilot, int searchEdge, int close) {
    }
}
