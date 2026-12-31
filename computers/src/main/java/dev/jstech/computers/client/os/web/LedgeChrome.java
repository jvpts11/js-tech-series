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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Midsoft Ledge, Frames 10's to 12's browser (computers/docs/design/internet.md), as Edge: its tabs on the title bar,
 * the toolbar with its framed address, Autopilot's button at its end on Frames 12; "Hmmm... can't reach this page"
 * for what went wrong, "Your connection isn't private" for a certificate, and its pale blue New tab.
 */
@TextHolder
@PaletteHolder
final class LedgeChrome implements IBrowserChrome {

    private final BrowserLayout.Look look;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/ledge",
            new Colours(0xFFF7F7F7, 0xFFFFFFFF, 0xFF1B1B1F, 0xFF5A5A60, 0xFFEAEAEA, 0xFFD0D0D4, 0xFF0F6CBD,
                    0xFFC42B1C, 0xFFE8F0F8, 0xFFE4ECFB, 0xFF2B7DE9, 0xFFC8D0DC, 0xFFF1F1F2));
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
    private static final String[] DOTS = {"#.#.#"};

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
        g.fill(x, y, x + w, y + 21, c.ground());
        ChromeKit.hovered(g, parts, x, y, view, c.ink(), BrowserLayout.Button.AUTOPILOT,
                BrowserLayout.Button.BOOKMARK);
        icon(g, parts, BrowserLayout.Button.BACK, ChromeKit.LEFT, x, y, view.canBack() ? c.dim() : c.edge());
        icon(g, parts, BrowserLayout.Button.FORWARD, ChromeKit.RIGHT, x, y, view.canForward() ? c.dim() : c.edge());
        icon(g, parts, BrowserLayout.Button.RELOAD, ChromeKit.RELOAD, x, y, c.dim());
        final BrowserLayout.Box address = parts.address().moved(x, y);
        final BrowserLayout.Box star = parts.buttons().get(BrowserLayout.Button.BOOKMARK).moved(x, y);
        // The star that keeps the page stands at the address's end, in the one field.
        ChromeKit.field(g, new BrowserLayout.Box(address.x(), address.y(), address.width() + star.width(),
                address.height()), c.white(), view.typing() ? c.accent() : c.edge());
        ChromeKit.glyph(g, ChromeKit.STAR, star.x() + 3, star.y() + 4, 1, view.bookmarked() ? c.accent() : c.edge());
        int tx = address.x() + 5;
        if (view.security() != BrowserView.Security.PLAIN) {
            ChromeKit.glyph(g, view.security() == BrowserView.Security.SECURE ? ChromeKit.LOCK : ChromeKit.WARN,
                    tx, address.y() + 4, 1, view.security() == BrowserView.Security.SECURE ? c.dim() : c.red());
            tx += 11;
        }
        ChromeKit.address(g, font, view, view.address(), tx, address.y() + 4,
                address.width() - (tx - address.x()) - 4, c.ink());
        final BrowserLayout.Box menu = parts.buttons().get(BrowserLayout.Button.MENU).moved(x, y);
        ChromeKit.glyph(g, DOTS, menu.x() + 3, menu.y() + 6, 2, c.dim());
        final BrowserLayout.Box autopilot = parts.buttons().get(BrowserLayout.Button.AUTOPILOT);
        if (autopilot != null) {
            final BrowserLayout.Box box = autopilot.moved(x, y);
            g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), c.autopilotFace());
            ChromeKit.glyph(g, AUTOPILOT, box.x() + 5, box.y() + 1, 2, c.autopilot());
        }
        g.fill(x, y + 21, x + w, y + 22, c.edge());
    }

    @Override
    public void drawTitle(final GuiGraphics g, final Font font, final int x, final int y,
                          final BrowserLayout.Parts parts, final BrowserView view) {
        final Colours c = PALETTE.get();
        ChromeKit.tabs(g, font, x, y, parts, view, BrowserKind.LEDGE,
                new ChromeKit.TabLook(c.ground(), c.strip(), c.tabOver(), 0, c.ink(), c.dim()));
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
        final int half = Math.min(150, page.width() / 2 - 10);
        final BrowserLayout.Box search = new BrowserLayout.Box(cx - half, page.y() + 50, 2 * half, 20);
        ChromeKit.field(g, search, c.white(), view.typing() ? c.accent() : c.searchEdge());
        ChromeKit.glyph(g, ChromeKit.SEARCH, search.x() + 7, search.y() + 6, 1, c.accent());
        ChromeKit.searchBox(g, font, view, GameText.resolve(SEARCH_WEB), search.x() + 20, search.y() + 6,
                search.width() - 26, c.ink(), c.dim());
        final List<PageButton> out = new ArrayList<>(Tiles.draw(g, font, cx, page.y() + 92, view.sites(), 5,
                c.white(), c.ink(), c.accent()));
        // What is typed in the box is typed in the address, which goes to a site or searches for the words.
        out.add(PageButton.of(search, PageButton.Action.TYPE));
        return out;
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
     * pale blue, Autopilot's face and its blue, the search box's edge, a tab under the cursor. */
    private record Colours(int ground, int white, int ink, int dim, int strip, int edge, int accent, int red,
                           int newTab, int autopilotFace, int autopilot, int searchEdge, int tabOver) {
    }
}
