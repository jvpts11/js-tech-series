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
import dev.jstech.core.client.gui.component.TypedText;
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
 * Fireferret, the Transition's browser and the Linux desktops' (computers/docs/design/internet.md): as Firefox 3 on
 * the desktops of its time (the menus, the round back button, the tabs under the toolbar), and as today's on GNOME
 * (its tabs in the title, as GNOME draws its windows), KDE Plasma and Cinnamon; its error pages its boxed panel, and
 * its certificate page "This Connection is Untrusted".
 */
@TextHolder
@PaletteHolder
final class FireferretChrome implements IBrowserChrome {

    private final BrowserLayout.Look look;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/fireferret",
            new Colours(0xFFFFFFFF, 0xFF15141A, 0xFF5B5B66, 0xFFE3E3E8, 0xFFF0F0F4, 0xFFD0D0D8, 0xFFDFE8F3,
                    0xFFEEF3FA, 0xFF3F7AD0, 0xFF8EA4C2, 0xFFC7D4E6, 0xFFF6F6F2, 0xFFC4C4BB, 0xFF5A7AA8, 0xFFC08000,
                    0xFF0000EE, 0xFFE8E8E2, 0xFFA0A098, 0xFF2F8A2F, 0xFFE0B020, 0xFF333333));
    private static final TextKey UNTRUSTED = TextKey.of("jsc.browser.fireferret.untrusted",
            "This Connection is Untrusted");
    private static final TextKey UNTRUSTED_ABOUT = TextKey.of("jsc.browser.fireferret.untrusted_about",
            "You have asked Fireferret to connect securely to %s, but we cannot confirm that your connection is "
                    + "secure.");
    private static final TextKey WHAT_TO_DO = TextKey.of("jsc.browser.fireferret.what_to_do", "What Should I Do?");
    private static final TextKey PRETENDING = TextKey.of("jsc.browser.fireferret.pretending",
            "If you usually connect to this site without problems, someone may be pretending to be it.");
    private static final TextKey GET_OUT = TextKey.of("jsc.browser.fireferret.get_out", "Get me out of here!");
    private static final TextKey RISKS = TextKey.of("jsc.browser.fireferret.risks", "I Understand the Risks");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.browser.fireferret.not_found", "Server not found");
    private static final TextKey NOT_FOUND_ABOUT = TextKey.of("jsc.browser.fireferret.not_found_about",
            "Fireferret can't find the server at %s.");
    private static final TextKey TIP_TYPO = TextKey.of("jsc.browser.fireferret.tip_typo",
            "Check the address for typing errors such as ww.example.com instead of www.example.com");
    private static final TextKey TIP_NETWORK = TextKey.of("jsc.browser.fireferret.tip_network",
            "If you are unable to load any pages, check your computer's network connection.");
    private static final TextKey UNABLE = TextKey.of("jsc.browser.fireferret.unable", "Unable to connect");
    private static final TextKey UNABLE_ABOUT = TextKey.of("jsc.browser.fireferret.unable_about",
            "Fireferret can't establish a connection to the server at %s.");
    private static final TextKey TIMED_OUT = TextKey.of("jsc.browser.fireferret.timed_out",
            "The connection has timed out");
    private static final TextKey TIMED_OUT_ABOUT = TextKey.of("jsc.browser.fireferret.timed_out_about",
            "The server at %s is taking too long to respond. A firewall on the way may be dropping what Fireferret "
                    + "sends.");
    private static final TextKey START = TextKey.of("jsc.browser.fireferret.start", "Fireferret Start");

    FireferretChrome(final BrowserLayout.Look look) {
        this.look = look;
    }

    @Override
    public BrowserLayout.Look look() {
        return look;
    }

    @Override
    public PageStyle style() {
        final Colours c = PALETTE.get();
        return new PageStyle(c.white(), c.ink(), c.dim(), c.link(), c.ink(), c.white(), c.edge(), c.tab(), c.edge(),
                c.panel(), 1.5f, 1.25f);
    }

    @Override
    public int defaultWidth() {
        return 440;
    }

    @Override
    public int defaultHeight() {
        return 300;
    }

    @Override
    public void drawChrome(final GuiGraphics g, final Font font, final int x, final int y,
                           final BrowserLayout.Parts parts, final BrowserView view) {
        if (look == BrowserLayout.Look.FIREFERRET_CLASSIC) {
            classic(g, font, x, y, parts, view, PALETTE.get());
        } else {
            modern(g, font, x, y, parts, view, PALETTE.get());
        }
    }

    @Override
    public void drawTitle(final GuiGraphics g, final Font font, final int x, final int y,
                          final BrowserLayout.Parts parts, final BrowserView view) {
        modernTabs(g, font, x, y, parts, view, PALETTE.get());
    }

    @Override
    public List<BrowserMenus.Title> menus() {
        return look != BrowserLayout.Look.FIREFERRET_CLASSIC ? List.of() : List.of(BrowserMenus.Title.FILE,
                BrowserMenus.Title.EDIT, BrowserMenus.Title.VIEW, BrowserMenus.Title.HISTORY,
                BrowserMenus.Title.BOOKMARKS, BrowserMenus.Title.TOOLS, BrowserMenus.Title.HELP);
    }

    @Override
    public List<PageButton> drawRefusal(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                        final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.white());
        final BrowserLayout.Box box = new BrowserLayout.Box(page.x() + 30, page.y() + 14, page.width() - 60,
                Math.min(page.height() - 28, 150));
        ChromeKit.field(g, box, c.panel(), c.panelEdge());
        final int tx = box.x() + 44;
        final int width = box.width() - 54;
        final List<PageButton> out = new ArrayList<>();
        if (view.refusal().certificate()) {
            ChromeKit.glyph(g, ChromeKit.SHIELD, box.x() + 10, box.y() + 10, 4, c.amber());
            Draw.textScaled(g, font, GameText.resolve(UNTRUSTED), tx, box.y() + 12, c.ink(), 1.25f);
            int ty = ChromeKit.wrapped(g, font, GameText.resolve(UNTRUSTED_ABOUT.with(view.host())), tx,
                    box.y() + 30, width, c.body()) + 4;
            Draw.text(g, font, GameText.resolve(WHAT_TO_DO), tx, ty, c.ink());
            ty = ChromeKit.wrapped(g, font, GameText.resolve(PRETENDING), tx, ty + 12, width, c.body()) + 4;
            out.add(button(g, font, tx, ty, GameText.resolve(GET_OUT), PageButton.Action.GO_BACK, c));
            final String risks = GameText.resolve(RISKS);
            Draw.text(g, font, risks, tx, ty + 22, c.link());
            out.add(PageButton.of(new BrowserLayout.Box(tx, ty + 22, font.width(risks), 10),
                    PageButton.Action.PROCEED));
            return out;
        }
        final Page words = pageFor(view.refusal());
        ChromeKit.glyph(g, words.icon(), box.x() + 10, box.y() + 10, 4, c.globe());
        Draw.textScaled(g, font, GameText.resolve(words.title()), tx, box.y() + 12, c.ink(), 1.25f);
        int ty = ChromeKit.wrapped(g, font, GameText.resolve(words.about().with(view.host())), tx, box.y() + 30,
                width, c.body()) + 4;
        if (view.refusal() == HttpRefusal.NO_HOST) {
            for (final TextKey tip : List.of(TIP_TYPO, TIP_NETWORK)) {
                g.fill(tx + 4, ty + 4, tx + 8, ty + 5, c.body());
                ty = ChromeKit.wrapped(g, font, GameText.resolve(tip), tx + 12, ty, width - 12, c.body()) + 2;
            }
        }
        out.add(button(g, font, tx, ty + 6, GameText.resolve(BrowserTexts.TRY_AGAIN), PageButton.Action.TRY_AGAIN,
                c));
        return out;
    }

    @Override
    public List<PageButton> drawStart(final GuiGraphics g, final Font font, final BrowserLayout.Box page,
                                      final BrowserView view) {
        final Colours c = PALETTE.get();
        g.fill(page.x(), page.y(), page.x() + page.width(), page.y() + page.height(), c.white());
        final int cx = page.x() + page.width() / 2;
        ChromeKit.mark(g, BrowserKind.FIREFERRET, cx - 16, page.y() + 20, 4);
        final String start = GameText.resolve(START);
        Draw.textScaled(g, font, start, cx - Math.round(font.width(start) * 0.75f), page.y() + 58, c.body(), 1.5f);
        final BrowserLayout.Box search = new BrowserLayout.Box(cx - 110, page.y() + 82, 160, 14);
        ChromeKit.field(g, search, c.white(), view.typing() ? c.fieldEdge() : c.panelEdge());
        ChromeKit.searchBox(g, font, view, GameText.resolve(BrowserTexts.DOODLE), search.x() + 4, search.y() + 3,
                search.width() - 8, c.ink(), c.dim());
        // The box hands what is typed to the address, and the button goes to it.
        return List.of(PageButton.of(search, PageButton.Action.TYPE), button(g, font, cx + 56, page.y() + 82,
                GameText.resolve(BrowserTexts.SEARCH), PageButton.Action.SEARCH, c));
    }

    /* Firefox 3: its menus, the toolbar with the round back button, the address with its star, the search box,
     * the tabs under them. */
    private void classic(final GuiGraphics g, final Font font, final int x, final int y,
                         final BrowserLayout.Parts parts, final BrowserView view, final Colours c) {
        final int w = parts.toolbar().width();
        g.fill(x, y, x + w, y + 12, c.menu());
        ChromeKit.menus(g, font, menus(), x, y, view, c.ink());
        g.fill(x, y + 12, x + w, y + 36, c.toolbar());
        ChromeKit.hovered(g, parts, x, y, view, c.ink(), BrowserLayout.Button.BACK, BrowserLayout.Button.SEARCH,
                BrowserLayout.Button.BOOKMARK);
        final BrowserLayout.Box back = parts.buttons().get(BrowserLayout.Button.BACK).moved(x, y);
        g.fill(back.x() + 2, back.y(), back.x() + back.width() - 2, back.y() + back.height(), c.round());
        g.fill(back.x(), back.y() + 2, back.x() + back.width(), back.y() + back.height() - 2, c.round());
        ChromeKit.glyph(g, ChromeKit.LEFT, back.x() + 4, back.y() + 4, 1, c.white());
        icon(g, parts, BrowserLayout.Button.FORWARD, ChromeKit.RIGHT, x, y, view.canForward() ? c.dim() : c.tab());
        icon(g, parts, BrowserLayout.Button.RELOAD, ChromeKit.RELOAD, x, y, c.green());
        icon(g, parts, BrowserLayout.Button.STOP, ChromeKit.CROSS, x, y,
                view.phase() == BrowserView.Phase.LOADING ? c.amber() : c.tab());
        icon(g, parts, BrowserLayout.Button.HOME, ChromeKit.HOME, x, y, c.dim());
        address(g, font, parts, x, y, view, c, false);
        final BrowserLayout.Box search = parts.buttons().get(BrowserLayout.Button.SEARCH).moved(x, y);
        ChromeKit.field(g, search, c.white(), c.fieldEdge());
        ChromeKit.glyph(g, ChromeKit.SEARCH, search.x() + 3, search.y() + 3, 1, c.dim());
        if (view.searching() || !view.search().isEmpty()) {
            view.search().draw(g, font, search.x() + 14, search.y() + 3, search.width() - 18, c.ink(),
                    view.searching() && TypedText.blinks());
        } else {
            Draw.text(g, font, GameText.resolve(BrowserTexts.DOODLE), search.x() + 14, search.y() + 3, c.dim());
        }
        final BrowserLayout.Box row = parts.tabRow().moved(x, y);
        g.fill(row.x(), row.y(), row.x() + row.width(), row.y() + row.height(), c.tabStrip());
        ChromeKit.tabs(g, font, x, y, parts, view, BrowserKind.FIREFERRET,
                new ChromeKit.TabLook(c.white(), c.menu(), c.panel(), c.fieldEdge(), c.ink(), c.dim()));
    }

    /* Today's Fireferret: the tab row, on the window's title bar on GNOME, the toolbar with the padlock in the
     * address and the menu of three lines. */
    private void modern(final GuiGraphics g, final Font font, final int x, final int y,
                        final BrowserLayout.Parts parts, final BrowserView view, final Colours c) {
        final int w = parts.toolbar().width();
        if (look == BrowserLayout.Look.FIREFERRET) {
            g.fill(x, y, x + w, y + parts.toolbar().y(), c.tab());
            modernTabs(g, font, x, y, parts, view, c);
        }
        final int top = y + parts.toolbar().y();
        g.fill(x, top, x + w, top + parts.toolbar().height(), c.bar());
        ChromeKit.hovered(g, parts, x, y, view, c.ink(), BrowserLayout.Button.BOOKMARK);
        icon(g, parts, BrowserLayout.Button.BACK, ChromeKit.LEFT, x, y, view.canBack() ? c.ink() : c.tabEdge());
        icon(g, parts, BrowserLayout.Button.FORWARD, ChromeKit.RIGHT, x, y,
                view.canForward() ? c.ink() : c.tabEdge());
        icon(g, parts, BrowserLayout.Button.RELOAD, ChromeKit.RELOAD, x, y, c.ink());
        address(g, font, parts, x, y, view, c, true);
        ChromeKit.glyph(g, ChromeKit.MENU, x + parts.buttons().get(BrowserLayout.Button.MENU).x() + 2,
                y + parts.buttons().get(BrowserLayout.Button.MENU).y() + 1, 2, c.ink());
        g.fill(x, y + parts.page().y() - 1, x + w, y + parts.page().y(), c.edge());
    }

    private static void modernTabs(final GuiGraphics g, final Font font, final int x, final int y,
                                   final BrowserLayout.Parts parts, final BrowserView view, final Colours c) {
        ChromeKit.tabs(g, font, x, y, parts, view, BrowserKind.FIREFERRET,
                new ChromeKit.TabLook(c.white(), c.tab(), c.bar(), c.tabEdge(), c.ink(), c.dim()));
    }

    /* The address with the star that keeps the page at its end, in the one field: framed on Firefox 3, flat after. */
    private static void address(final GuiGraphics g, final Font font, final BrowserLayout.Parts parts, final int x,
                                final int y, final BrowserView view, final Colours c, final boolean padlock) {
        final BrowserLayout.Box box = parts.address().moved(x, y);
        final BrowserLayout.Box star = parts.buttons().get(BrowserLayout.Button.BOOKMARK).moved(x, y);
        final BrowserLayout.Box whole = new BrowserLayout.Box(box.x(), box.y(), box.width() + star.width(),
                box.height());
        if (padlock) {
            g.fill(whole.x(), whole.y(), whole.x() + whole.width(), whole.y() + whole.height(), c.field());
        } else {
            ChromeKit.field(g, whole, c.white(), c.fieldEdge());
        }
        ChromeKit.glyph(g, ChromeKit.STAR, star.x() + 3, star.y() + (star.height() - 6) / 2, 1,
                view.bookmarked() ? c.star() : c.edge());
        int tx = box.x() + 4;
        if (padlock && view.security() != BrowserView.Security.PLAIN) {
            ChromeKit.glyph(g, view.security() == BrowserView.Security.SECURE ? ChromeKit.LOCK : ChromeKit.LOCK_OPEN,
                    tx, box.y() + 4, 1, view.security() == BrowserView.Security.SECURE ? c.ink() : c.amber());
            tx += 9;
        }
        ChromeKit.address(g, font, view, view.address(), tx, box.y() + (box.height() - 8) / 2,
                box.width() - (tx - box.x()) - 4, c.ink());
    }

    private static void icon(final GuiGraphics g, final BrowserLayout.Parts parts, final BrowserLayout.Button button,
                             final String[] glyph, final int x, final int y, final int colour) {
        final BrowserLayout.Box box = parts.buttons().get(button);
        if (box != null) {
            ChromeKit.glyph(g, glyph, x + box.x() + 2, y + box.y() + 2, 1, colour);
        }
    }

    private static PageButton button(final GuiGraphics g, final Font font, final int x, final int y,
                                     final String label, final PageButton.Action action, final Colours c) {
        final BrowserLayout.Box box = new BrowserLayout.Box(x, y, font.width(label) + 14, 14);
        ChromeKit.field(g, box, c.button(), c.buttonEdge());
        Draw.text(g, font, label, x + 7, y + 3, c.ink());
        return PageButton.of(box, action);
    }

    private static Page pageFor(final HttpRefusal refusal) {
        return switch (refusal) {
            case NO_HOST, BAD_URL -> new Page(ChromeKit.GLOBE, NOT_FOUND, NOT_FOUND_ABOUT);
            case REFUSED, EMPTY, RESET, WRONG_VERSION -> new Page(ChromeKit.PLUG, UNABLE, UNABLE_ABOUT);
            default -> new Page(ChromeKit.CLOCK, TIMED_OUT, TIMED_OUT_ABOUT);
        };
    }

    /* An error page's picture, heading and words. */
    private record Page(String[] icon, TextKey title, TextKey about) {
    }

    /* White and ink, the dim of quiet words, the modern tab strip and toolbar and their edges, Firefox 3's menu
     * band, toolbar and round button, the fields' blue edge and tab strip, the error panel and its edge, the error
     * pictures' blue and the warning's amber, links, the panel's button and its edge, the reload green, the star's
     * gold, the panel's body text. */
    private record Colours(int white, int ink, int dim, int tab, int bar, int edge, int menu, int toolbar, int round,
                           int fieldEdge, int tabStrip, int panel, int panelEdge, int globe, int amber, int link,
                           int button, int buttonEdge, int green, int star, int body) {

        int tabEdge() {
            return edge;
        }

        int field() {
            return tab;
        }
    }
}
