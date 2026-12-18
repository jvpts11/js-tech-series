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
 * Netscope Navigator, of the Legacy (computers/docs/design/internet.md), as Navigator 4 was on Frames 95, the Quince
 * OS 9 and the Unix workstations' CDE: the menus, the big buttons with their pictures and words, the N in its navy box
 * with meteors falling while a page comes, the Location bar, the status line with its padlock; its errors and its
 * certificate warnings as dialogs over the page.
 */
@TextHolder
@PaletteHolder
final class NetscopeChrome implements IBrowserChrome {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/netscope",
            new Colours(0xFFC0C0C0, 0xFFFFFFFF, 0xFF808080, 0xFF000000, 0xFF00007A, 0xFF2F6A9E, 0xFF2F8A2F,
                    0xFFA0522D, 0xFF505050, 0xFFB8860B, 0xFFC03020, 0xFF0000EE, 0xFFE0E0E0, 0xFFC08000));
    private static final TextKey TITLE = TextKey.of("jsc.browser.netscope.title", "Netscope");
    private static final TextKey CANNOT_LOCATE = TextKey.of("jsc.browser.netscope.cannot_locate",
            "Netscope is unable to locate the server:");
    private static final TextKey CHECK_NAME = TextKey.of("jsc.browser.netscope.check_name",
            "Please check the server name and try again.");
    private static final TextKey NETWORK_ERROR = TextKey.of("jsc.browser.netscope.network_error",
            "A network error occurred: unable to connect to server");
    private static final TextKey REFUSED = TextKey.of("jsc.browser.netscope.refused",
            "(TCP Error: Connection refused)");
    private static final TextKey TIMED_OUT = TextKey.of("jsc.browser.netscope.timed_out",
            "(TCP Error: Connection timed out)");
    private static final TextKey DOWN = TextKey.of("jsc.browser.netscope.down",
            "The server may be down or unreachable. Try connecting again later.");
    private static final TextKey CERT_TITLE = TextKey.of("jsc.browser.netscope.cert_title", "Certificate Problem");
    private static final TextKey CERT_EXPIRED_TITLE = TextKey.of("jsc.browser.netscope.cert_expired_title",
            "Certificate Expired");
    private static final TextKey ENCRYPTS = TextKey.of("jsc.browser.netscope.encrypts",
            "%s is a site that uses encryption to protect what you send.");
    private static final TextKey EXPIRED = TextKey.of("jsc.browser.netscope.expired",
            "However, the certificate that identifies it has expired.");
    private static final TextKey UNKNOWN_SIGNER = TextKey.of("jsc.browser.netscope.unknown_signer",
            "However, Netscope does not recognize the authority that signed its certificate.");
    private static final TextKey OTHER_NAME = TextKey.of("jsc.browser.netscope.other_name",
            "However, its certificate is for another site's name.");
    private static final TextKey REVOKED = TextKey.of("jsc.browser.netscope.revoked",
            "However, its certificate has been revoked.");
    private static final TextKey GO_ON = TextKey.of("jsc.browser.netscope.go_on", "Do you want to go on anyway?");
    private static final TextKey NETCENTER = TextKey.of("jsc.browser.netscope.netcenter", "Netscope Netcenter");
    private static final TextKey NETCENTER_ABOUT = TextKey.of("jsc.browser.netscope.netcenter_about",
            "Type a site's address in the Location bar, or start from one of these:");
    private static final TextKey PORTAL = TextKey.of("jsc.browser.netscope.portal", "The Ores Portal");
    private static final TextKey BOARD = TextKey.of("jsc.browser.netscope.board", "The Ores Miners Board");
    private static final TextKey MIRROR = TextKey.of("jsc.browser.netscope.mirror", "The network's mirror");
    private static final int FALL_MS = 120;
    /* Navigator's N, as its mark draws it. */
    private static final String[] LETTER_N = {"#...#", "##..#", "#.#.#", "#..##", "#...#"};

    @Override
    public BrowserLayout.Look look() {
        return BrowserLayout.Look.NETSCOPE;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.white(), c.ink(), c.dark(), c.link(), c.ink(), c.white(), c.dark(), c.face(),
                c.dark(), c.pale(), 1.5f, 1.25f);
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
    public void drawChrome(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
        final Colours c = PALETTE.get();
        final int w = parts.toolbar().width() + 2;
        g.fill(x, y, x + w, y + 65, c.face());
        ChromeKit.menus(g, font, List.of(GameText.resolve(BrowserTexts.MENU_FILE),
                GameText.resolve(BrowserTexts.MENU_EDIT), GameText.resolve(BrowserTexts.MENU_VIEW),
                GameText.resolve(BrowserTexts.MENU_GO), GameText.resolve(BrowserTexts.MENU_COMMUNICATOR),
                GameText.resolve(BrowserTexts.MENU_HELP)), x + 5, y + 2, c.ink());
        ChromeKit.bevel(g, parts.toolbar().moved(x, y), c.face(), c.white(), c.dark(), true);
        buttons(g, font, x, y, view, c);
        logo(g, font, x + w - 41, y + 15, view.phase() == BrowserView.Phase.LOADING, c);
        ChromeKit.bevel(g, new BrowserLayout.Box(x + 1, y + 46, w - 2, 18), c.face(), c.white(), c.dark(), true);
        Draw.text(g, font, GameText.resolve(BrowserTexts.LOCATION), x + 6, y + 51, c.ink());
        final BrowserLayout.Box address = parts.address().moved(x, y);
        ChromeKit.bevel(g, address, c.white(), c.dark(), c.white(), true);
        ChromeKit.fitted(g, font, view.address(), address.x() + 3, address.y() + 2, address.width() - 6, c.ink());
        caret(g, font, address, view, c);
        if (parts.status() != null) {
            final BrowserLayout.Box status = parts.status().moved(x, y);
            ChromeKit.bevel(g, status, c.face(), c.white(), c.dark(), true);
            ChromeKit.glyph(g, ChromeKit.LOCK, status.x() + 5, status.y() + 3, 1,
                    view.security() == BrowserView.Security.SECURE ? c.gold() : c.dark());
            ChromeKit.fitted(g, font, view.status(), status.x() + 16, status.y() + 3, status.width() - 20, c.ink());
        }
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.face());
        final PageDialog.Look look = new PageDialog.Look(c.face(), c.white(), c.dark(), c.navy(), c.white(), c.ink());
        if (view.refusal().certificate()) {
            final TextKey why = switch (view.refusal()) {
                case CERT_EXPIRED -> EXPIRED;
                case CERT_NAME -> OTHER_NAME;
                case CERT_REVOKED -> REVOKED;
                default -> UNKNOWN_SIGNER;
            };
            final TextKey title = view.refusal() == HttpRefusal.CERT_EXPIRED ? CERT_EXPIRED_TITLE : CERT_TITLE;
            return PageDialog.draw(g, font, page, look, GameText.resolve(title), ChromeKit.WARN, c.amber(),
                    List.of(GameText.resolve(ENCRYPTS.with(view.host())), GameText.resolve(why),
                            GameText.resolve(GO_ON)),
                    List.of(new PageDialog.Choice(GameText.resolve(BrowserTexts.CONTINUE), PageButton.Action.PROCEED),
                            new PageDialog.Choice(GameText.resolve(BrowserTexts.CANCEL), PageButton.Action.GO_BACK)));
        }
        final List<String> lines = switch (view.refusal()) {
            case NO_HOST, BAD_URL -> List.of(GameText.resolve(CANNOT_LOCATE), view.host(),
                    GameText.resolve(CHECK_NAME));
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> List.of(GameText.resolve(NETWORK_ERROR),
                    GameText.resolve(REFUSED), GameText.resolve(DOWN));
            default -> List.of(GameText.resolve(NETWORK_ERROR), GameText.resolve(TIMED_OUT), GameText.resolve(DOWN));
        };
        return PageDialog.draw(g, font, page, look, GameText.resolve(TITLE), ChromeKit.CROSS, c.stop(), lines,
                List.of(new PageDialog.Choice(GameText.resolve(BrowserTexts.OK), PageButton.Action.DISMISS)));
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.white());
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + 26, c.navy());
        Draw.textScaled(g, font, GameText.resolve(NETCENTER), page.x() + 10, page.y() + 7, c.white(), 1.5f);
        int y = ChromeKit.wrapped(g, font, GameText.resolve(NETCENTER_ABOUT), page.x() + 10, page.y() + 36,
                page.width() - 20, c.ink()) + 6;
        final List<PageButton> out = new ArrayList<>();
        final String[] urls = {"http://portal/", "http://board/", "http://mirror/"};
        final TextKey[] words = {PORTAL, BOARD, MIRROR};
        for (int i = 0; i < words.length; i++) {
            final String word = GameText.resolve(words[i]);
            Draw.text(g, font, word, page.x() + 18, y, c.link());
            g.fill(page.x() + 18, y + 9, page.x() + 18 + font.width(word), y + 10, c.link());
            out.add(new PageButton(new BrowserLayout.Box(page.x() + 18, y, font.width(word), 10),
                    PageButton.Action.OPEN, urls[i]));
            y += 14;
        }
        return out;
    }

    private static void buttons(final GuiGraphics g, final Font font, final int x, final int y,
                                final BrowserView view, final Colours c) {
        int bx = x + 5;
        for (final String word : BrowserLayout.NETSCOPE_BUTTONS) {
            final String label = BrowserTexts.label(word);
            final int bw = Math.max(font.width(label), 20) + 9;
            final boolean dim = "back".equals(word) && !view.canBack() || "forward".equals(word) && !view.canForward()
                    || "stop".equals(word) && view.phase() != BrowserView.Phase.LOADING;
            final int colour = dim ? c.dark() : iconColour(word, c);
            final String[] icon = switch (word) {
                case "back" -> ChromeKit.LEFT;
                case "forward" -> ChromeKit.RIGHT;
                case "reload" -> ChromeKit.RELOAD;
                case "home" -> ChromeKit.HOME;
                case "search" -> ChromeKit.SEARCH;
                case "print" -> ChromeKit.PRINT;
                case "security" -> ChromeKit.LOCK;
                default -> ChromeKit.CROSS;
            };
            ChromeKit.glyph(g, icon, bx + bw / 2 - icon[0].length(), y + 17, 2, colour);
            Draw.text(g, font, label, bx + bw / 2 - font.width(label) / 2, y + 34, dim ? c.dark() : c.ink());
            bx += bw;
        }
    }

    private static int iconColour(final String word, final Colours c) {
        return switch (word) {
            case "back", "forward", "search" -> c.blue();
            case "reload" -> c.green();
            case "home" -> c.brown();
            case "security" -> c.gold();
            case "stop" -> c.stop();
            default -> c.grey();
        };
    }

    /* The N in its navy box; while a page comes, its meteors fall. */
    private static void logo(final GuiGraphics g, final Font font, final int x, final int y, final boolean loading,
                             final Colours c) {
        g.fill(x, y, x + 36, y + 28, c.navy());
        final int fall = loading ? (int) (Util.getMillis() / FALL_MS % 24) : 4;
        for (final int sx : new int[] {4, 26, 16}) {
            final int sy = y + 2 + (fall + sx) % 24;
            g.fill(x + sx, sy, x + sx + 1, sy + 1, c.white());
        }
        ChromeKit.glyph(g, LETTER_N, x + 11, y + 6, 3, c.white());
    }

    private static void caret(final GuiGraphics g, final Font font, final BrowserLayout.Box address,
                              final BrowserView view, final Colours c) {
        if (view.typing() && Util.getMillis() / 530 % 2 == 0) {
            final int cx = address.x() + 3 + font.width(font.plainSubstrByWidth(view.address(), address.width() - 6,
                    true));
            g.fill(cx, address.y() + 2, cx + 1, address.y() + address.height() - 2, c.ink());
        }
    }

    /* The grey face, its light and dark edges, ink, the navy of the N and the dialogs, the buttons' pictures (blue,
     * green, brown, grey, gold, red), links, a pale heading row, the warning's amber. */
    private record Colours(int face, int white, int dark, int ink, int navy, int blue, int green, int brown, int grey,
                           int gold, int stop, int link, int pale, int amber) {
    }
}
