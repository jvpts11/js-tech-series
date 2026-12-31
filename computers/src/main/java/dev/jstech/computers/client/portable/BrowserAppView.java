/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.web.BrowserEngine;
import dev.jstech.computers.client.os.web.BrowserTexts;
import dev.jstech.computers.client.os.web.BrowserView;
import dev.jstech.computers.client.os.web.PagePictures;
import dev.jstech.computers.client.os.web.PageStyle;
import dev.jstech.computers.client.os.web.Tiles;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import org.jetbrains.annotations.Nullable;

/**
 * A portable's browser (computers/docs/design/internet.md), the browsers' one engine in each family's own: Safaro on
 * qOS, its address at the top and its toolbar at the foot; Chromo on Droidix, the omnibox with the count of tabs and
 * the menu; Expedition Mobile on Frames Pocket, the address with its green Go and the soft keys. The page is the one a
 * computer's browser lays out, at a phone's width, and its own page says why none came.
 */
@TextHolder
@PaletteHolder
final class BrowserAppView implements IMobileAppView {

    static final TextKey CANT_OPEN = TextKey.of("jsc.mobile.browser.cant_open", "Can't open the page");
    static final TextKey NO_HOST = TextKey.of("jsc.mobile.browser.no_host", "No computer answers to the name %s.");
    static final TextKey NO_NETWORK = TextKey.of("jsc.mobile.browser.no_network",
            "This device is on no network. Join a Wi-Fi network in its settings.");
    static final TextKey REFUSED = TextKey.of("jsc.mobile.browser.refused", "%s refused the connection.");
    static final TextKey TIMED_OUT = TextKey.of("jsc.mobile.browser.timed_out", "%s took too long to answer.");
    static final TextKey BLOCKED = TextKey.of("jsc.mobile.browser.blocked",
            "A firewall on the way blocked the connection.");
    static final TextKey UNREACHABLE = TextKey.of("jsc.mobile.browser.unreachable",
            "%s can't be reached from this network.");
    static final TextKey BROKEN = TextKey.of("jsc.mobile.browser.broken",
            "%s sent nothing this browser can show.");
    static final TextKey BAD_ADDRESS = TextKey.of("jsc.mobile.browser.bad_address", "That address can't be opened.");
    static final TextKey NOT_PRIVATE = TextKey.of("jsc.mobile.browser.not_private", "This connection is not private");
    static final TextKey UNTRUSTED = TextKey.of("jsc.mobile.browser.untrusted",
            "The certificate of %s can't be trusted: someone may be pretending to be it.");
    static final TextKey VISIT_ANYWAY = TextKey.of("jsc.mobile.browser.visit_anyway", "Visit anyway");
    static final TextKey FAVOURITES = TextKey.of("jsc.mobile.browser.favourites", "Favourites");

    /* Each family's browser, its bars and its page, as the C6 pictures drew them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/browser",
            new Colours(0xFFF7F7F7, 0xFFE4E4E8, 0xFF1D1D1F, 0xFF5A5A60, 0xFFD0D0D4, 0xFF007AFF, 0xFFC0C0C8,
                    0xFFFFFFFF, 0xFFF1F3F4, 0xFF202124, 0xFF5F6368, 0xFFDADCE0, 0xFF1A73E8,
                    0xFFDCDCDC, 0xFF7F9DB9, 0xFF3C9A3C, 0xFF0000CC, 0xFFD93025, 0xFF6E6E73, 0xFFF4F4F6,
                    0xFFE8E8EC));
    private static final String[] LOCK = {".XX.", "X..X", "XXXX", "XXXX", "XXXX"};
    private static final String[] RELOAD = {".XXX.X", "X...XX", "X..XXX", "X.....", "X....X", ".XXXX."};
    private static final String[] FORWARD = {"X..", ".X.", "..X", ".X.", "X.."};
    private static final String[] SHARE = {"..X..", ".XXX.", "X.X.X", "..X..", "X.X.X", "X...X", "XXXXX"};
    private static final String[] BOOK = {"XX.XX", "X.X.X", "X.X.X", "X.X.X", "XX.XX"};
    private static final String[] TABS = {".XXXX", ".X..X", "XXX.X", "X.XXX", "X..X.", "XXXX."};
    private static final String[] HOME = {"...X...", "..XXX..", ".XXXXX.", "XXXXXXX", ".X...X.", ".X...X.",
        ".XXXXX."};
    private static final String[] DOTS = {"X", ".", "X", ".", "X"};
    private static final String[] GO = {"..X.", "XXXX", "..X."};
    private static final String[] TEXT_SIZE = {"......X..", "..X..X.X.", ".X.X.XXX.", ".XXX.X.X.", ".X.X.X.X."};
    /* The page's words start this far in from its sides and down from its top. */
    private static final float PAD = 3.0F;
    private static final int CARET_MS = 530;
    private static final int ASK_EVERY = 200;
    /* The bars' heights: Safaro's address and toolbar, Chromo's omnibox, Expedition's address. */
    private static final float SAFARO_BAR = 19.5F;
    private static final float SAFARO_TOOLS = 22.0F;
    private static final float CHROMO_BAR = 23.0F;
    private static final float POCKET_BAR = 16.0F;
    private static final float MENU_ROW = 12.0F;
    /* How many pages a phone's browser has open, which Chromo's square counts: one, that goes back and forward. */
    private static final int OPEN_PAGES = 1;

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        // Its pages come when it asks for them, never on a clock.
        return null;
    }

    @Override
    public void paint(final AppPage page) {
        final MobileBrowser browser = page.browser();
        final BrowserEngine engine = browser.engine();
        final MobileFamily family = page.frame().model().system().family();
        final Area area = switch (family) {
            case QOS -> safaro(page, engine);
            case DROIDIX -> chromo(page, engine);
            case FRAMES_POCKET -> expedition(page, engine);
        };
        browser.shownIn((int) area.h());
        content(page, engine, area, family);
        if (family == MobileFamily.DROIDIX && page.state().menuOpen()) {
            chromoMenu(page, engine);
        }
    }

    /* The room left to the page between the bars. */
    private record Area(float x, float y, float w, float h) {
    }

    /* The page's own colours and each family's bars, as the palette above names them. */
    private record Colours(int qBar, int qField, int qInk, int qLock, int qLine, int qBlue, int qOff,
                           int dBar, int dField, int dInk, int dSoft, int dLine, int dLink,
                           int pStrip, int pFrame, int pGo, int pLink, int warn, int dim, int header,
                           int button) {
    }

    // the families' bars

    /* Safaro: the address at the top, the lock and the host in its middle, the toolbar at the foot. */
    private static Area safaro(final AppPage page, final BrowserEngine engine) {
        final Colours k = COLOURS.get();
        final MobileCanvas c = page.c();
        final float w = c.width();
        final float top = page.top();
        c.rect(0, 0, w, top + SAFARO_BAR, k.qBar());
        c.rounded(6, top + 2.5F, w - 12, 13, 3, k.qField(), null);
        if (engine.typingAddress()) {
            typedAddress(c, engine, 9, top + 6, w - 18, k.qInk());
        } else {
            c.glyph(TEXT_SIZE, 9, top + 6.5F, k.qInk(), 1);
            final String host = engine.host();
            final boolean bare = engine.security() == BrowserView.Security.NOT_SECURE;
            final String shown = c.fit(bare ? GameText.resolve(BrowserTexts.NOT_SECURE) + " - " + host : host,
                    w - 50, MobileCanvas.SMALL);
            final float sw = c.width(shown, MobileCanvas.SMALL);
            if (engine.security() == BrowserView.Security.SECURE) {
                c.glyph(LOCK, w / 2 - sw / 2 - 6, top + 6.5F, k.qLock(), 1);
            }
            c.text(shown, w / 2 - sw / 2, top + 6, bare ? k.warn() : k.qInk(), MobileCanvas.SMALL);
            c.glyph(RELOAD, w - 17, top + 6, k.qInk(), 1);
            c.press(w - 21, top + 2.5F, 15, 13, MobileTap.run(engine::reload));
        }
        c.press(6, top + 2.5F, w - 27, 13, MobileTap.run(engine::retypeAddress));
        c.rect(0, top + SAFARO_BAR, w, 0.5F, k.qLine());
        final float foot = page.bottom() - SAFARO_TOOLS;
        c.rect(0, foot, w, c.height() - foot, k.qBar());
        c.rect(0, foot, w, 0.5F, k.qLine());
        final float gy = foot + 8;
        tool(c, MobileArt.BACK, w / 10, gy, engine.canGoBack() ? k.qBlue() : k.qOff(),
                MobileTap.run(engine::back));
        tool(c, FORWARD, w * 3 / 10, gy, engine.canGoForward() ? k.qBlue() : k.qOff(),
                MobileTap.run(engine::forward));
        // Nothing on the device takes a shared page and one page is open at a time: both are off, as an arrow is with
        // nowhere to go. The bookmarks are the favourites, which the start page lists.
        tool(c, SHARE, w / 2, gy - 1, k.qOff(), null);
        tool(c, BOOK, w * 7 / 10, gy, k.qBlue(), MobileTap.run(() -> engine.go(BrowserEngine.HOME)));
        tool(c, TABS, w * 9 / 10, gy - 0.5F, k.qOff(), null);
        final float y = top + SAFARO_BAR + 0.5F;
        return new Area(0, y, w, foot - y);
    }

    /* Chromo: home, the omnibox with its lock, the count of tabs and the menu's dots. */
    private static Area chromo(final AppPage page, final BrowserEngine engine) {
        final Colours k = COLOURS.get();
        final MobileCanvas c = page.c();
        final float w = c.width();
        final float top = page.top();
        c.rect(0, top, w, CHROMO_BAR, k.dBar());
        c.glyph(HOME, 6, top + 8, k.dSoft(), 1);
        c.press(2, top + 3, 15, 17, MobileTap.run(() -> engine.go(BrowserEngine.HOME)));
        c.rounded(19, top + 3.5F, w - 52, 16, 8, k.dField(), null);
        if (engine.typingAddress()) {
            typedAddress(c, engine, 25, top + 8, w - 64, k.dInk());
        } else {
            float x = 25;
            if (engine.security() == BrowserView.Security.SECURE) {
                c.glyph(LOCK, x, top + 8.5F, k.dSoft(), 1);
                x += 7;
            } else if (engine.security() == BrowserView.Security.NOT_SECURE) {
                x += c.text(GameText.resolve(BrowserTexts.NOT_SECURE), x, top + 8, k.warn(), MobileCanvas.SMALL)
                        + 3;
            }
            c.text(c.fit(engine.shownAddress(), w - 33 - x, MobileCanvas.SMALL), x, top + 8, k.dInk(),
                    MobileCanvas.SMALL);
        }
        c.press(19, top + 3.5F, w - 52, 16, MobileTap.run(engine::retypeAddress));
        c.rect(w - 29, top + 6.5F, 10, 10, k.dSoft());
        c.rect(w - 28.5F, top + 7, 9, 9, k.dBar());
        c.text(String.valueOf(OPEN_PAGES), w - 24, top + 8.5F, k.dInk(), MobileCanvas.SMALL, Align.CENTRE, false);
        c.glyph(DOTS, w - 10, top + 9, k.dSoft(), 1);
        c.press(w - 15, top + 3, 13, 17, MobileTap.run(page.state()::toggleMenu));
        c.rect(0, top + CHROMO_BAR, w, 0.5F, k.dLine());
        final float y = top + CHROMO_BAR + 0.5F;
        return new Area(0, y, w, page.bottom() - y);
    }

    /* Chromo's menu, under its dots: forward, reload and home. */
    private static void chromoMenu(final AppPage page, final BrowserEngine engine) {
        final Colours k = COLOURS.get();
        final MobileCanvas c = page.c();
        final List<MenuRow> rows = List.of(new MenuRow(BrowserTexts.FORWARD, engine::forward),
                new MenuRow(BrowserTexts.REFRESH, engine::reload),
                new MenuRow(BrowserTexts.HOME, () -> engine.go(BrowserEngine.HOME)));
        final float mw = 70;
        final float x = c.width() - mw - 3;
        final float y = page.top() + 4;
        c.rect(x - 0.5F, y - 0.5F, mw + 1, rows.size() * MENU_ROW + 1, k.dLine());
        c.rect(x, y, mw, rows.size() * MENU_ROW, k.dBar());
        for (int n = 0; n < rows.size(); n++) {
            final MenuRow row = rows.get(n);
            final float ry = y + n * MENU_ROW;
            c.text(c.fit(GameText.resolve(row.label()), mw - 10, MobileCanvas.SMALL), x + 6, ry + 3.5F, k.dInk(),
                    MobileCanvas.SMALL);
            c.press(x, ry, mw, MENU_ROW, MobileTap.run(() -> {
                page.state().closeMenu();
                row.action().run();
            }));
        }
    }

    /* A row of Chromo's menu: its words and what it does. */
    private record MenuRow(TextKey label, Runnable action) {
    }

    /* Expedition Mobile: the address under the title with its green Go; Back and the Menu on the soft keys. */
    private static Area expedition(final AppPage page, final BrowserEngine engine) {
        final Colours k = COLOURS.get();
        final MobileCanvas c = page.c();
        final float w = c.width();
        final float top = page.top();
        c.rect(0, top, w, POCKET_BAR, k.pStrip());
        c.rect(3, top + 2.5F, w - 22, 11, k.pFrame());
        c.rect(3.5F, top + 3, w - 23, 10, k.dBar());
        if (engine.typingAddress()) {
            typedAddress(c, engine, 5, top + 5, w - 27, k.qInk());
        } else {
            c.text(c.fit(engine.shownAddress(), w - 27, MobileCanvas.SMALL), 5, top + 5, k.qInk(),
                    MobileCanvas.SMALL);
        }
        c.press(3, top + 2.5F, w - 22, 11, MobileTap.run(engine::retypeAddress));
        c.rect(w - 17, top + 2.5F, 14, 11, k.pGo());
        c.glyph(GO, w - 12, top + 6.5F, k.dBar(), 1);
        c.press(w - 17, top + 2.5F, 14, 11, MobileTap.run(engine::entered));
        page.keys(new IAppKit.Entry(GameText.resolve(BrowserTexts.BACK), MobileTap.BACK), List.of(
                new IAppKit.Entry(GameText.resolve(BrowserTexts.FORWARD), MobileTap.run(engine::forward)),
                new IAppKit.Entry(GameText.resolve(BrowserTexts.REFRESH), MobileTap.run(engine::reload)),
                new IAppKit.Entry(GameText.resolve(BrowserTexts.HOME),
                        MobileTap.run(() -> engine.go(BrowserEngine.HOME)))), -1);
        final float y = top + POCKET_BAR;
        return new Area(0, y, w, page.bottom() - y);
    }

    /* What is being typed into the address, cut to show its end, with the caret after it. */
    private static void typedAddress(final MobileCanvas c, final BrowserEngine engine, final float x, final float y,
                                     final float wide, final int ink) {
        String typed = engine.shownAddress();
        while (!typed.isEmpty() && c.width(typed, MobileCanvas.SMALL) > wide - 2) {
            typed = typed.substring(1);
        }
        final float tw = c.text(typed, x, y, ink, MobileCanvas.SMALL);
        if (caretOn()) {
            c.rect(x + tw + 0.5F, y - 0.5F, 0.5F, 7.5F, ink);
        }
    }

    /* A glyph of a toolbar centred on {@code cx}, and what pressing round it does; null for one that does nothing. */
    private static void tool(final MobileCanvas c, final String[] glyph, final float cx, final float y,
                             final int ink, @Nullable final MobileTap tap) {
        c.glyph(glyph, cx - glyph[0].length() / 2.0F, y, ink, 1);
        if (tap != null) {
            c.press(cx - 9, y - 6, 18, 18, tap);
        }
    }

    // the page

    private static void content(final AppPage page, final BrowserEngine engine, final Area area,
                                final MobileFamily family) {
        final MobileCanvas c = page.c();
        switch (engine.phase()) {
            case PAGE -> laidPage(c, engine, page.browser().pictures(), area, family);
            case START -> favourites(page, engine, area);
            case LOADING -> {
                c.rect(area.x(), area.y(), area.w(), area.h(), page.kit().ink(Tone.SURFACE));
                page.kit().note(c, area.y() + area.h() / 3, GameText.resolve(BrowserTexts.CONNECTING
                        .with(engine.host())), Tone.DIM);
            }
            case REFUSED -> refusal(page, engine, area);
        }
    }

    /* The page laid out at the phone's width; a press on a link follows it, on a field fills or sends it. */
    private static void laidPage(final MobileCanvas c, final BrowserEngine engine, final PagePictures pictures,
                                 final Area area, final MobileFamily family) {
        final MobilePageRenderer renderer = new MobilePageRenderer(c, style(family), pictures);
        final float pad = engine.dressed() ? 0 : PAD;
        final PageLayout.Laid laid = engine.laid((int) (area.w() - 2 * pad), renderer);
        final float ox = area.x() + pad;
        final float oy = area.y() + pad;
        c.press(area.x(), area.y(), area.w(), area.h(), MobileTap.run(() -> engine.pressed(null)));
        renderer.draw(laid, area.x(), area.y(), area.w(), area.h(), pad, engine.scroll(), engine.form(), caretOn());
        for (final PageLayout.Piece piece : laid.pieces()) {
            final float py = oy + piece.y() - engine.scroll();
            final boolean pressable = piece.inline() instanceof WebInline.Field
                    || piece.inline() != null && !piece.inline().href().isEmpty();
            if (pressable && py >= area.y() && py + piece.height() <= area.y() + area.h()) {
                c.press(ox + piece.x(), py, piece.width(), piece.height(), MobileTap.run(() ->
                        engine.pressed(piece)));
            }
        }
    }

    /* The start page: the network's sites, a row each, as a phone's favourites list them. */
    private static void favourites(final AppPage page, final BrowserEngine engine, final Area area) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        // On the kit's own ground, dark with dark mode, as the rows' words are written for it.
        c.rect(area.x(), area.y(), area.w(), area.h(), kit.ink(Tone.SURFACE));
        float y = kit.section(c, area.y() + 3, GameText.resolve(FAVOURITES));
        final List<BrowserEngine.Site> sites = engine.sites(System.currentTimeMillis());
        for (final BrowserEngine.Site site : sites) {
            if (y + kit.rowPitch() > area.y() + area.h()) {
                return;
            }
            y = kit.row(c, y, null, site.name(), site.url(), Tone.DIM, MobileTap.run(() -> engine.go(site.url())),
                    false);
        }
        if (sites.isEmpty()) {
            for (final String line : c.wrap(GameText.resolve(Tiles.NO_SITES), area.w() - 16, MobileCanvas.SMALL)) {
                c.text(line, area.x() + 8, y + 4, kit.ink(Tone.DIM), MobileCanvas.SMALL);
                y += 9;
            }
        }
    }

    /* The browser's own page for why no page came, and what the player can do about it. */
    private static void refusal(final AppPage page, final BrowserEngine engine, final Area area) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final Colours k = COLOURS.get();
        c.rect(area.x(), area.y(), area.w(), area.h(), k.dBar());
        final HttpRefusal refusal = engine.refusal();
        final boolean certificate = refusal.certificate();
        final float w = area.w();
        float y = area.y() + 14;
        c.text(c.fit(GameText.resolve(certificate ? NOT_PRIVATE : CANT_OPEN), w - 12, MobileCanvas.NORMAL), w / 2,
                y, certificate ? k.warn() : k.qInk(), MobileCanvas.NORMAL, Align.CENTRE, true);
        y += 14;
        for (final String line : c.wrap(GameText.resolve(reason(refusal, engine.host())), w - 16,
                MobileCanvas.SMALL)) {
            c.text(line, w / 2, y, k.dim(), MobileCanvas.SMALL, Align.CENTRE, false);
            y += 8;
        }
        y += 6;
        final float bw = Math.min(80, w - 20);
        if (certificate) {
            y = kit.button(c, w / 2 - bw / 2, y, bw, GameText.resolve(BrowserTexts.GO_BACK), true,
                    MobileTap.run(engine::back)) + 4;
            kit.button(c, w / 2 - bw / 2, y, bw, GameText.resolve(VISIT_ANYWAY), false,
                    MobileTap.run(engine::proceed));
            return;
        }
        kit.button(c, w / 2 - bw / 2, y, bw, GameText.resolve(BrowserTexts.TRY_AGAIN), true,
                MobileTap.run(engine::reload));
    }

    /* Why no page came, in a phone's few words. */
    private static Text reason(final HttpRefusal refusal, final String host) {
        return switch (refusal) {
            case NO_NETWORK -> NO_NETWORK.text();
            case BAD_URL -> BAD_ADDRESS.text();
            case NO_HOST -> NO_HOST.with(host);
            case REFUSED -> REFUSED.with(host);
            case TIMED_OUT -> TIMED_OUT.with(host);
            case BLOCKED_HERE -> BLOCKED.text();
            case UNREACHABLE -> UNREACHABLE.with(host);
            case EMPTY, RESET, WRONG_VERSION, NONE -> BROKEN.with(host);
            case CERT_EXPIRED, CERT_NAME, CERT_SELF_SIGNED, CERT_REVOKED, CERT_UNTRUSTED -> UNTRUSTED.with(host);
        };
    }

    /* A page's colours in each family's browser: its links in the family's blue, its headings a little larger. */
    private static PageStyle style(final MobileFamily family) {
        final Colours k = COLOURS.get();
        final int link = switch (family) {
            case QOS -> k.qBlue();
            case DROIDIX -> k.dLink();
            case FRAMES_POCKET -> k.pLink();
        };
        return new PageStyle(k.dBar(), k.qInk(), k.dim(), link, k.qInk(), k.dBar(), k.pFrame(), k.button(),
                k.qLine(), k.header(), 4.0F / 3.0F, 7.0F / 6.0F);
    }

    private static boolean caretOn() {
        return Util.getMillis() / CARET_MS % 2 == 0;
    }
}
