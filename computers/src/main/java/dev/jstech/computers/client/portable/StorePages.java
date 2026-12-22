/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.client.portable.StoreShelf.Does;
import dev.jstech.computers.client.portable.StoreShelf.Item;
import dev.jstech.computers.client.portable.StoreState.Tab;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The stores of the Advanced's phones and tablets (computers/docs/design/wireless.md), as the approved pages of the
 * qPhone X and the Nebula S10 drew them: the Quince Store with its large title, its rows and its five tabs along its
 * foot, and the Droidix Store with its search over For you, Top charts and Players.
 */
@PaletteHolder
@TextHolder
final class StorePages {

    static final TextKey TODAY = TextKey.of("jsc.mobile.store.today", "Today");
    static final TextKey GAMES = TextKey.of("jsc.mobile.store.games", "Games");
    static final TextKey APPS = TextKey.of("jsc.mobile.store.apps", "Apps");
    static final TextKey UPDATES = TextKey.of("jsc.mobile.store.updates", "Updates");
    static final TextKey SEARCH = TextKey.of("jsc.mobile.store.search", "Search");
    static final TextKey SEE_ALL = TextKey.of("jsc.mobile.store.see_all", "See All");
    static final TextKey FOR_YOU = TextKey.of("jsc.mobile.store.for_you", "For you");
    static final TextKey TOP_CHARTS = TextKey.of("jsc.mobile.store.top_charts", "Top charts");
    static final TextKey PLAYERS = TextKey.of("jsc.mobile.store.players", "Players");
    static final TextKey SEARCH_FOR = TextKey.of("jsc.mobile.store.search_for", "Search for apps & games");
    static final TextKey PUBLISHED = TextKey.of("jsc.mobile.store.published",
            "Published from Virtual Studio onto the network's Mirror.");
    static final TextKey GOT_A_FILE = TextKey.of("jsc.mobile.store.got_a_file",
            "Got an .apk file? Open it in Files (Developer options on).");
    static final TextKey NO_GAMES = TextKey.of("jsc.mobile.store.no_games", "No player has published a game here yet");
    static final TextKey UP_TO_DATE = TextKey.of("jsc.mobile.store.up_to_date", "All apps are up to date");
    static final TextKey NOT_FOUND = TextKey.of("jsc.mobile.store.not_found", "Nothing by that name");

    /** The two stores' colours. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store",
            new Colours(0xFFFFFFFF, 0xFF1C1C1E, 0xFF8E8E93, 0xFF007AFF, 0xFFF0F0F5, 0xFFD1D1D6, 0xFFF9F9F9, 0xFFEEF0F3,
                    0xFF6B7078, 0xFF3B8BFF, 0xFFE2E4E8, 0xFF1A9E5A, 0xFFF4F6F9, 0xFF17181A, 0xFF24262A, 0xFFE8EAED));
    private static final float PITCH = 28;
    private static final float ICON = 22;
    private static final float ICON_X = 7;
    private static final float WORDS_X = 34;
    private static final float FOOT = 22;
    private static final float MAKER = 1.275F;
    private static final float LINE = 1.125F;
    private static final float LARGE = 2.6F;
    private static final String[] DAY = {"XXXXX", "X...X", "X.X.X", "X...X", "XXXXX"};
    private static final String[] PAD = {".X.X.", "XXXXX", "XX.XX", "XXXXX", ".X.X."};
    private static final String[] CARDS = {".XXXX", ".X..X", "XX..X", "X..XX", "XXXX."};
    private static final List<Tab> QOS_TABS = List.of(Tab.OWN_APPS, Tab.GAMES, Tab.PLAYERS, Tab.UPDATES, Tab.SEARCH);
    private static final List<Tab> DROIDIX_TABS = List.of(Tab.OWN_APPS, Tab.TOP, Tab.PLAYERS);

    private StorePages() {
    }

    /** The Quince Store of 2017, its status bar drawn already, down to {@code top}. */
    static void quince(final MobileCanvas c, final MobileFrame f, final float top, final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = f.session() == null ? new StoreState() : f.session().store();
        final float w = c.width();
        final float foot = c.height() - FOOT;
        final float y0 = top + 3;
        c.text(say(titleOf(at.tab())), ICON_X, y0, k.ink(), LARGE, Align.LEFT, true);
        float y = y0 + 17;
        if (at.tab() == Tab.SEARCH) {
            search(c, at, ICON_X - 2, y, w - 2 * ICON_X + 4, k.tint(), k.dim(), k.ink(), k.blue());
            y += 17;
        } else if (at.tab() == Tab.PLAYERS) {
            c.text(say(StoreShelf.MADE_BY_PLAYERS), ICON_X, y + 2, k.ink(), MobileCanvas.SMALL, Align.LEFT, true);
            c.text(say(SEE_ALL), w - 6, y + 3, k.blue(), MAKER, Align.RIGHT, false);
            c.press(w - 36, y, 36, 12, goes(f, Tab.SEARCH));
            y += 14;
        }
        final List<Item> items = StoreShelf.items(f, at.tab(), at.search());
        final int from = Math.min(f.scroll(), Math.max(0, items.size() - 1));
        for (int n = from; n < items.size() && y + PITCH <= foot; n++) {
            final Item item = items.get(n);
            final String word = MobileTexts.say(wordOf(item.does())).toUpperCase(Locale.ROOT);
            final float bw = c.width(word, MAKER) + 11;
            row(c, item, y, w - 6 - bw - 3 - WORDS_X, k.ink(), k.dim(), icons);
            if (item.tap() != null) {
                c.rounded(w - 6 - bw, y + 6, bw, 10, 5, k.tint(), null);
                c.text(word, w - 6 - bw / 2, y + 8.5F, k.blue(), MAKER, Align.CENTRE, false);
                c.press(w - 8 - bw, y + 3, bw + 4, 16, item.tap());
            }
            c.rect(WORDS_X, y + 25, w - WORDS_X, 0.5F, k.line());
            y += PITCH;
        }
        under(c, y + 3, foot, ICON_X, w - 2 * ICON_X, said(f, at.tab(), items, PUBLISHED), k.dim());
        c.rect(0, foot, w, FOOT, k.bar());
        c.rect(0, foot, w, 0.5F, k.line());
        final String[][] marks = {DAY, PAD, CARDS, MobileGlyphs.ROTATE, MobileGlyphs.SEARCH};
        for (int n = 0; n < QOS_TABS.size(); n++) {
            final Tab tab = QOS_TABS.get(n);
            final float cx = (n + 0.5F) * w / QOS_TABS.size();
            final int ink = tab == at.tab() ? k.blue() : k.dim();
            c.glyph(marks[n], cx - MobileGlyphs.width(marks[n]) / 2.0F, foot + 3, ink, 1);
            c.text(say(titleOf(tab)), cx, foot + 10, ink, 1.0F, Align.CENTRE, false);
            c.press(n * w / QOS_TABS.size(), foot, w / QOS_TABS.size(), FOOT, goes(f, tab));
        }
    }

    /** The Droidix Store of 2019, its status bar drawn already, down to {@code top}; dark at {@code night}. */
    static void droidix(final MobileCanvas c, final MobileFrame f, final float top, final boolean night,
                        final HomeGrid.IPainter icons) {
        final Colours k = COLOURS.get();
        final StoreState at = f.session() == null ? new StoreState() : f.session().store();
        final float w = c.width();
        final int ink = night ? k.nightInk() : k.darkInk();
        final float y0 = top + 1;
        search(c, at, 6, y0, w - 12, night ? k.nightCard() : k.field(), k.soft(), ink, k.accent());
        final TextKey[] words = {FOR_YOU, TOP_CHARTS, PLAYERS};
        float x = 7;
        final Tab shown = at.search().isEmpty() ? at.tab() : Tab.SEARCH;
        for (int n = 0; n < words.length; n++) {
            final Tab tab = DROIDIX_TABS.get(n);
            final boolean on = shown == tab;
            final float wide = c.text(say(words[n]), x, y0 + 18, on ? k.accent() : k.soft(), MAKER);
            if (on) {
                c.rect(x, y0 + 25, wide, 1, k.accent());
            }
            c.press(x - 4, y0 + 14, wide + 8, 13, goes(f, tab));
            x += wide + 8;
        }
        c.rect(0, y0 + 26, w, 0.5F, k.edge());
        final List<Item> items = StoreShelf.items(f, shown, at.search());
        float y = y0 + 31;
        final int from = Math.min(f.scroll(), Math.max(0, items.size() - 1));
        for (int n = from; n < items.size() && y + PITCH <= c.height(); n++) {
            final Item item = items.get(n);
            final String word = MobileTexts.say(item.does() == Does.GET ? MobileTexts.INSTALL : wordOf(item.does()));
            final float bw = Math.max(29, c.width(word, MAKER) + 8);
            row(c, item, y, w - 6 - bw - 3 - WORDS_X, ink, k.soft(), icons);
            if (item.tap() != null) {
                final boolean filled = item.does() == Does.GET;
                c.rounded(w - 6 - bw, y + 6, bw, 10, 3, filled ? k.green() : null, k.green());
                c.text(word, w - 6 - bw / 2, y + 8.5F, filled ? k.ground() : k.green(), MAKER, Align.CENTRE, false);
                c.press(w - 8 - bw, y + 3, bw + 4, 16, item.tap());
            }
            y += PITCH;
        }
        final String said = said(f, shown, items, GOT_A_FILE);
        if (!said.isEmpty() && y + 14 < c.height()) {
            final List<String> lines = c.wrap(said, w - 24, LINE);
            c.rounded(6, y + 2, w - 12, lines.size() * 7 + 10, 5, night ? k.nightCard() : k.card(), null);
            for (int n = 0; n < lines.size(); n++) {
                c.text(lines.get(n), 11, y + 7 + n * 7, ink, LINE);
            }
        }
    }

    /* An app's icon, its name, who made it and the line of its package. */
    private static void row(final MobileCanvas c, final Item item, final float y, final float room, final int ink,
                            final int soft, final HomeGrid.IPainter icons) {
        icons.icon(c, item.glyph(), ICON_X, y, ICON);
        c.text(c.fit(item.name(), room, MobileCanvas.SMALL), WORDS_X, y + 3, ink, MobileCanvas.SMALL);
        c.text(c.fit(item.maker(), room, MAKER), WORDS_X, y + 10, soft, MAKER);
        c.text(item.line(), WORDS_X, y + 16, soft, LINE);
    }

    private static void search(final MobileCanvas c, final StoreState at, final float x, final float y, final float w,
                               final int fill, final int soft, final int ink, final int caret) {
        c.rounded(x, y, w, 12, 6, fill, null);
        c.glyph(MobileGlyphs.SEARCH, x + 5, y + 3.5F, soft, 1);
        final boolean empty = at.search().isEmpty();
        final float wide = c.text(c.fit(empty ? say(SEARCH_FOR) : at.search(), w - 20, MAKER), x + 14, y + 3.5F,
                empty ? soft : ink, MAKER);
        if (at.focused()) {
            c.rect(x + 14 + (empty ? 0 : wide) + 0.5F, y + 2.5F, 0.5F, 7, caret);
        }
        c.press(x, y, w, 12, MobileTap.run(at::focus));
    }

    /* What is said under a list: what was last done in the store, that there is nothing, or the page's own words. */
    private static String said(final MobileFrame f, final Tab tab, final List<Item> items, final TextKey own) {
        final String note = StoreShelf.note(f);
        if (!note.isEmpty()) {
            return note;
        }
        if (!f.mirror()) {
            return MobileTexts.say(MobileTexts.MIRROR_OUT_OF_REACH);
        }
        if (items.isEmpty()) {
            return say(switch (tab) {
                case GAMES -> NO_GAMES;
                case UPDATES -> UP_TO_DATE;
                case SEARCH -> NOT_FOUND;
                default -> StoreShelf.NONE;
            });
        }
        return tab == Tab.PLAYERS ? say(own) : "";
    }

    private static void under(final MobileCanvas c, final float top, final float foot, final float x, final float w,
                              final String said, final int ink) {
        float y = top;
        for (final String line : said.isEmpty() ? List.<String>of() : c.wrap(said, w, LINE)) {
            if (y + 6 > foot) {
                return;
            }
            c.text(line, x, y, ink, LINE);
            y += 6;
        }
    }

    private static MobileTap goes(final MobileFrame f, final Tab tab) {
        return MobileTap.run(() -> {
            final MobileSession session = f.session();
            if (session != null) {
                session.store().tab(tab);
                session.scrolling().top();
                StoreShelf.ask(session.device());
            }
        });
    }

    private static TextKey titleOf(final Tab tab) {
        return switch (tab) {
            case OWN_APPS -> TODAY;
            case GAMES -> GAMES;
            case PLAYERS, TOP -> APPS;
            case UPDATES -> UPDATES;
            case SEARCH -> SEARCH;
        };
    }

    private static TextKey wordOf(final Does does) {
        return switch (does) {
            case GET -> MobileTexts.GET_CAPS;
            case UPDATE -> StoreShelf.UPDATE;
            case OPEN -> MobileTexts.OPEN;
        };
    }

    private static String say(@Nullable final TextKey key) {
        return key == null ? "" : MobileTexts.say(key);
    }

    /** The stores' colours, as the palette above names them. */
    private record Colours(int ground, int ink, int dim, int blue, int tint, int line, int bar, int field, int soft,
                           int accent, int edge, int green, int card, int darkInk, int nightCard, int nightInk) {
    }
}
