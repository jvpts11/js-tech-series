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
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Midsoft Internet Expedition, of the Legacy (computers/docs/design/internet.md), as IE 6 was on Frames XP: the menus,
 * the toolbar of round buttons, the Address bar with Go, the status line with its zone; "The page cannot be displayed"
 * for what went wrong, the Security Alert for a certificate, and the Midsoft Network as its start.
 */
@TextHolder
@PaletteHolder
final class ExpeditionChrome implements IBrowserChrome {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/expedition",
            new Colours(0xFFECE9D8, 0xFFFFFFFF, 0xFFACA899, 0xFF000000, 0xFF3C9A3C, 0xFFC0392B, 0xFF2F6AD0,
                    0xFFE0A020, 0xFF7F9DB9, 0xFF0000CC, 0xFF0A246A, 0xFF0A3C8C, 0xFFF2B632, 0xFFC09000,
                    0xFF2E8B3A));
    private static final TextKey CANNOT = TextKey.of("jsc.browser.expedition.cannot", "The page cannot be displayed");
    private static final TextKey UNAVAILABLE = TextKey.of("jsc.browser.expedition.unavailable",
            "The page you are looking for is currently unavailable. The Web site might be having technical "
                    + "difficulties, or you may need to adjust your settings.");
    private static final TextKey TRY = TextKey.of("jsc.browser.expedition.try", "Please try the following:");
    private static final TextKey TIP_REFRESH = TextKey.of("jsc.browser.expedition.tip_refresh",
            "Click the Refresh button, or try again later.");
    private static final TextKey TIP_SPELLING = TextKey.of("jsc.browser.expedition.tip_spelling",
            "If you typed the page address in the Address bar, make sure that it is spelled correctly.");
    private static final TextKey TIP_CABLE = TextKey.of("jsc.browser.expedition.tip_cable",
            "Check that your computer's network cable is plugged in and its address is not refused.");
    private static final TextKey CAUSE_DNS = TextKey.of("jsc.browser.expedition.cause_dns",
            "Cannot find server or DNS Error");
    private static final TextKey CAUSE_REFUSED = TextKey.of("jsc.browser.expedition.cause_refused",
            "The server refused the connection");
    private static final TextKey CAUSE_TIMED_OUT = TextKey.of("jsc.browser.expedition.cause_timed_out",
            "The connection timed out");
    private static final TextKey ALERT = TextKey.of("jsc.browser.expedition.alert", "Security Alert");
    private static final TextKey PRIVATE = TextKey.of("jsc.browser.expedition.private",
            "Information you exchange with this site cannot be viewed or changed by others.");
    private static final TextKey PROBLEM = TextKey.of("jsc.browser.expedition.problem",
            "However, there is a problem with the site's security certificate.");
    private static final TextKey TRUSTED = TextKey.of("jsc.browser.expedition.trusted",
            "The certificate is from an authority you trust.");
    private static final TextKey NOT_TRUSTED = TextKey.of("jsc.browser.expedition.not_trusted",
            "The certificate is from an authority you have not chosen to trust.");
    private static final TextKey VALID = TextKey.of("jsc.browser.expedition.valid",
            "The certificate date is valid.");
    private static final TextKey NOT_VALID = TextKey.of("jsc.browser.expedition.not_valid",
            "The certificate has expired or is not yet valid.");
    private static final TextKey NAME_OK = TextKey.of("jsc.browser.expedition.name_ok",
            "The name on the certificate matches the name of the page.");
    private static final TextKey NAME_BAD = TextKey.of("jsc.browser.expedition.name_bad",
            "The name on the certificate does not match the name of the page.");
    private static final TextKey PROCEED = TextKey.of("jsc.browser.expedition.proceed", "Do you want to proceed?");
    private static final TextKey NETWORK = TextKey.of("jsc.browser.expedition.network", "Midsoft Network");
    private static final TextKey NEWS = TextKey.of("jsc.browser.expedition.news", "News");
    private static final TextKey SHOPPING = TextKey.of("jsc.browser.expedition.shopping", "Shopping");
    private static final TextKey COMMUNICATE = TextKey.of("jsc.browser.expedition.communicate", "Communicate");
    private static final TextKey MORE = TextKey.of("jsc.browser.expedition.more", "More on this network");
    /* The Security Alert's words: where they start, what its sides take, and what stands under the last of them. */
    private static final int ALERT_TOP = 20;
    private static final int ALERT_SIDES = 42;
    private static final int ALERT_FOOT = 33;
    private static final String[] TICK = {".....#", "....#.", "#..#..", ".##...", "..#..."};

    @Override
    public BrowserLayout.Look look() {
        return BrowserLayout.Look.EXPEDITION;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.white(), c.ink(), c.shade(), c.link(), c.ink(), c.white(), c.edge(), c.face(),
                c.shade(), c.face(), 1.5f, 1.25f);
    }

    @Override
    public int defaultWidth() {
        return 430;
    }

    @Override
    public int defaultHeight() {
        return 300;
    }

    @Override
    public List<BrowserMenus.Title> menus() {
        return List.of(BrowserMenus.Title.FILE, BrowserMenus.Title.EDIT, BrowserMenus.Title.VIEW,
                BrowserMenus.Title.FAVORITES, BrowserMenus.Title.TOOLS, BrowserMenus.Title.HELP);
    }

    @Override
    public void drawChrome(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
        final Colours c = PALETTE.get();
        final int w = parts.toolbar().width();
        g.fill(x, y, x + w, y + 54, c.face());
        ChromeKit.menus(g, font, menus(), x, y, view, c.ink());
        g.fill(x, y + 12, x + w, y + 13, c.shade());
        ChromeKit.hovered(g, parts, x, y, view, c.ink(), BrowserLayout.Button.GO);
        toolbar(g, font, x, y, view, c);
        g.fill(x, y + 34, x + w, y + 35, c.shade());
        Draw.text(g, font, GameText.resolve(BrowserTexts.ADDRESS), x + 4, y + 40, c.shade());
        final BrowserLayout.Box address = parts.address().moved(x, y);
        ChromeKit.field(g, address, c.white(), c.edge());
        ChromeKit.mark(g, BrowserKind.EXPEDITION, address.x() + 3, address.y() + 3, 1);
        ChromeKit.address(g, font, view, view.address(), address.x() + 14, address.y() + 3, address.width() - 18,
                c.ink());
        final BrowserLayout.Box go = parts.buttons().get(BrowserLayout.Button.GO).moved(x, y);
        g.fill(go.x(), go.y(), go.x() + go.width(), go.y() + go.height(), c.green());
        Draw.textCentered(g, font, GameText.resolve(BrowserTexts.GO), go.x() + go.width() / 2, go.y() + 3, c.white());
        if (parts.status() != null) {
            final BrowserLayout.Box status = parts.status().moved(x, y);
            g.fill(status.x(), status.y(), status.x() + status.width(), status.y() + status.height(), c.face());
            g.fill(status.x(), status.y(), status.x() + status.width(), status.y() + 1, c.shade());
            ChromeKit.fitted(g, font, view.status(), status.x() + 5, status.y() + 3, status.width() - 80, c.ink());
            if (view.security() == BrowserView.Security.SECURE) {
                ChromeKit.glyph(g, ChromeKit.LOCK, status.x() + status.width() - 72, status.y() + 4, 1, c.gold());
            }
            final String zone = GameText.resolve(BrowserTexts.INTERNET);
            Draw.text(g, font, zone, status.x() + status.width() - 6 - font.width(zone), status.y() + 3, c.ink());
        }
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.white());
        if (view.refusal().certificate()) {
            return alert(g, font, page, view, c);
        }
        ChromeKit.glyph(g, ChromeKit.CROSS, page.x() + 12, page.y() + 12, 2, c.red());
        Draw.textScaled(g, font, GameText.resolve(CANNOT), page.x() + 34, page.y() + 12, c.ink(), 1.25f);
        final int width = page.width() - 46;
        int y = ChromeKit.wrapped(g, font, GameText.resolve(UNAVAILABLE), page.x() + 34, page.y() + 30, width,
                c.ink()) + 4;
        g.fill(page.x() + 34, y, page.x() + 34 + width, y + 1, c.shade());
        Draw.text(g, font, GameText.resolve(TRY), page.x() + 34, y + 6, c.ink());
        y += 18;
        for (final TextKey tip : List.of(TIP_REFRESH, TIP_SPELLING, TIP_CABLE)) {
            g.fill(page.x() + 40, y + 4, page.x() + 44, y + 5, c.ink());
            y = ChromeKit.wrapped(g, font, GameText.resolve(tip), page.x() + 48, y, width - 14, c.ink()) + 2;
        }
        final TextKey cause = switch (view.refusal()) {
            case NO_HOST, BAD_URL -> CAUSE_DNS;
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> CAUSE_REFUSED;
            default -> CAUSE_TIMED_OUT;
        };
        Draw.text(g, font, GameText.resolve(cause), page.x() + 34, y + 8, c.ink());
        return List.of();
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.white());
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + 24, c.band());
        Draw.textScaled(g, font, GameText.resolve(NETWORK), page.x() + 8, page.y() + 7, c.white(), 1.5f);
        final List<PageButton> out = new ArrayList<>();
        int y = page.y() + 34;
        final TextKey[] heads = {NEWS, SHOPPING, COMMUNICATE, MORE};
        for (final TextKey head : heads) {
            final List<BrowserEngine.Site> under = view.sites().stream().filter(site -> headOf(site) == head).toList();
            if (!under.isEmpty() && y + 25 <= page.y() + page.height()) {
                Draw.textScaled(g, font, GameText.resolve(head), page.x() + 8, y, c.band(), 1.25f);
                y = Tiles.links(g, font, page.x() + 16, y + 15, page.width() - 24, page.y() + page.height(), under,
                        c.link(), c.ink(), out) + 4;
            }
        }
        if (view.sites().isEmpty()) {
            Tiles.links(g, font, page.x() + 8, y, page.width() - 16, page.y() + page.height(), List.of(), c.link(),
                    c.ink(), out);
        }
        return out;
    }

    /* Which of the page's headings a site goes under, by the name its machine has. */
    private static TextKey headOf(final BrowserEngine.Site site) {
        final String host = site.host().toLowerCase(Locale.ROOT);
        return host.contains("portal") || host.contains("news") ? NEWS
                : host.contains("shop") || host.contains("store") || host.contains("souk") ? SHOPPING
                : host.contains("board") || host.contains("forum") || host.contains("chat") ? COMMUNICATE : MORE;
    }

    /* The Security Alert over the page: what is wrong with the certificate, each of its three checks, Yes and No. */
    private static List<PageButton> alert(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                          final BrowserView view, final Colours c) {
        final int w = Math.min(page.width() - 8, 400);
        final boolean trusted = view.refusal() != HttpRefusal.CERT_UNTRUSTED
                && view.refusal() != HttpRefusal.CERT_SELF_SIGNED;
        final boolean dated = view.refusal() != HttpRefusal.CERT_EXPIRED;
        final boolean named = view.refusal() != HttpRefusal.CERT_NAME;
        final List<TextKey> checks = List.of(trusted ? TRUSTED : NOT_TRUSTED, dated ? VALID : NOT_VALID,
                named ? NAME_OK : NAME_BAD);
        // Its Yes and No stay on the page however small it is: the sentence that only reassures goes first.
        final String both = GameText.resolve(PRIVATE) + " " + GameText.resolve(PROBLEM);
        final boolean whole = alertHeight(font, both, checks, w) <= page.height() - 4;
        final String problem = whole ? both : GameText.resolve(PROBLEM);
        final int h = alertHeight(font, problem, checks, w);
        final int x = page.x() + (page.width() - w) / 2;
        final int y = page.y() + Math.max(2, (page.height() - h) / 2);
        ChromeKit.bevel(g, new BrowserLayout.Box(x, y, w, h), c.face(), c.white(), c.shade(), true);
        g.fill(x + 2, y + 2, x + w - 2, y + 13, c.title());
        Draw.text(g, font, GameText.resolve(ALERT), x + 5, y + 4, c.white());
        ChromeKit.glyph(g, ChromeKit.LOCK, x + 10, y + 22, 3, c.amberLock());
        int ly = ChromeKit.wrapped(g, font, problem, x + 34, y + ALERT_TOP, w - ALERT_SIDES, c.ink()) + 4;
        ly = check(g, font, x + 34, ly, trusted, checks.get(0), w, c);
        ly = check(g, font, x + 34, ly, dated, checks.get(1), w, c);
        ly = check(g, font, x + 34, ly, named, checks.get(2), w, c);
        Draw.text(g, font, GameText.resolve(PROCEED), x + 34, ly + 4, c.ink());
        final List<PageButton> out = new ArrayList<>();
        int bx = x + w / 2 - 50;
        for (final TextKey label : List.of(BrowserTexts.YES, BrowserTexts.NO)) {
            final BrowserLayout.Box box = new BrowserLayout.Box(bx, y + h - 18, 44, 13);
            ChromeKit.bevel(g, box, c.face(), c.white(), c.shade(), true);
            Draw.textCentered(g, font, GameText.resolve(label), bx + 22, y + h - 15, c.ink());
            out.add(PageButton.of(box, label == BrowserTexts.YES ? PageButton.Action.PROCEED
                    : PageButton.Action.GO_BACK));
            bx += 52;
        }
        return out;
    }

    private static int check(final GuiGraphics g, final Font font, final int x, final int y, final boolean good,
                             final TextKey words, final int w, final Colours c) {
        ChromeKit.glyph(g, good ? TICK : ChromeKit.CROSS, x, y + 1, 1, good ? c.tick() : c.amberLock());
        return ChromeKit.wrapped(g, font, GameText.resolve(words), x + 10, y, w - ALERT_SIDES - 10, c.ink()) + 1;
    }

    /* How tall the Security Alert is with that said in it, {@code w} wide: its words, its checks and its buttons. */
    private static int alertHeight(final Font font, final String problem, final List<TextKey> checks, final int w) {
        int rows = font.split(Component.literal(problem), w - ALERT_SIDES).size() + 1;
        for (final TextKey check : checks) {
            rows += font.split(Component.literal(GameText.resolve(check)), w - ALERT_SIDES - 10).size();
        }
        return ALERT_TOP + rows * 10 + ALERT_FOOT;
    }

    private static void toolbar(final GuiGraphics g, final Font font, final int x, final int y,
                                final BrowserView view, final Colours c) {
        round(g, x + 4, y + 15, view.canBack() ? c.green() : c.shade(), ChromeKit.LEFT, c);
        Draw.text(g, font, GameText.resolve(BrowserTexts.BACK), x + 22, y + 19, c.ink());
        round(g, x + 46, y + 15, view.canForward() ? c.green() : c.shade(), ChromeKit.RIGHT, c);
        ChromeKit.glyph(g, ChromeKit.CROSS, x + 70, y + 18, 1, c.red());
        ChromeKit.glyph(g, ChromeKit.RELOAD, x + 88, y + 18, 1, c.green());
        ChromeKit.glyph(g, ChromeKit.HOME, x + 106, y + 18, 1, c.homeRed());
        g.fill(x + 122, y + 15, x + 123, y + 31, c.shade());
        ChromeKit.glyph(g, ChromeKit.SEARCH, x + 127, y + 18, 1, c.blue());
        Draw.text(g, font, GameText.resolve(BrowserTexts.SEARCH), x + 137, y + 19, c.ink());
    }

    private static void round(final GuiGraphics g, final int x, final int y, final int face, final String[] arrow,
                              final Colours c) {
        g.fill(x + 2, y, x + 14, y + 16, face);
        g.fill(x, y + 2, x + 16, y + 14, face);
        ChromeKit.glyph(g, arrow, x + 4, y + 4, 1, c.white());
    }

    /* XP's face, white, the shade of its lines and dim words, ink, the green of Back and Go, Stop's red, the blue
     * of Search, the gold padlock, the fields' blue edge, links, the dialog's navy title, the start page's band and
     * its gold button, the alert's amber, a check's green tick; Home's red is the stop's. */
    private record Colours(int face, int white, int shade, int ink, int green, int red, int blue, int gold, int edge,
                           int link, int title, int band, int bandGold, int amberLock, int tick) {

        int homeRed() {
            return red;
        }
    }
}
