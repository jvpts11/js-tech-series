/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.interac;

import dev.jstech.computers.program.cli.CliText;
import dev.jstech.core.text.ITextLanguage;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * The full-screen view of the network, drawn in text.
 *
 * <p>What the graphical Network Interactor is, on a machine that has no desktop and over a session opened on
 * another one: the same tabs, the same list, the same panel beside it saying where a thing is and what makes
 * it, and the row of keys along the foot that the file managers of that age all had.
 *
 * <p>Pure. It is handed what the machine holds and gives back rows of text of the width it was told, in the
 * language it was told, so what the screen looks like is held to account without a world. The machine says what is
 * on the screen and the terminal lays it out, since how wide a column's words are is a matter of their language.
 */
@TextHolder
public final class InteracScreen {

    /**
     * One row of the list: what it is, how much of it, and where it lives.
     *
     * <p>The id is the registry id of the thing the row is, or empty for a row that is not one; it is never
     * drawn, and is what an action on the picked row acts on, since two things can share a name.
     */
    public record Row(Text name, String count, Text detail, String id) {

        /** A row that is not a thing the network holds. */
        public Row(final String name, final String count, final Text detail) {
            this(Text.literal(name), count, detail, "");
        }
    }

    /**
     * One line of the panel beside the list.
     *
     * @param words what it says, or what its number is of
     * @param value the number at its end; empty for a line that is words alone
     * @param setIn whether it stands a little in from the edge, under the line it belongs to
     */
    public record Line(Text words, Text value, boolean setIn) {

        /** Words alone. */
        public Line(final Text words) {
            this(words, Text.EMPTY, false);
        }
    }

    /**
     * What the machine hands over to be drawn.
     *
     * @param glance  the network at a glance, for the bar along the top, one thing after another
     * @param rows    the rows of the tab that is up which are on the glass
     * @param first   which row of the whole tab the first of those is
     * @param total   how many rows the whole tab has
     * @param picked  which row of the whole tab is picked
     * @param aside   the panel beside the list: what the picked row is, where it is, what makes it
     * @param message what came of the last thing asked, or empty
     * @param asking  the question standing at the foot, or empty
     */
    public record Data(List<Text> glance, List<Row> rows, int first, int total, int picked, List<Line> aside,
                       Text message, Text asking) {

        public Data {
            glance = List.copyOf(glance);
            rows = List.copyOf(rows);
            aside = List.copyOf(aside);
        }
    }

    /** How few rows of the list are shown however short the glass is; below this it is not a list. */
    public static final int LEAST_BODY = 3;

    /** How wide the panel beside the list is. */
    public static final int ASIDE_W = 29;

    private static final TextKey KEY_HELP = TextKey.of("jsc.cli.interac.screen.key.help", "Help");
    private static final TextKey KEY_GET = TextKey.of("jsc.cli.interac.screen.key.get", "Get");
    private static final TextKey KEY_PUT = TextKey.of("jsc.cli.interac.screen.key.put", "Put");
    private static final TextKey KEY_CRAFT = TextKey.of("jsc.cli.interac.screen.key.craft", "Craft");
    private static final TextKey KEY_LOCK = TextKey.of("jsc.cli.interac.screen.key.lock", "Lock");
    private static final TextKey KEY_FREE = TextKey.of("jsc.cli.interac.screen.key.free", "Free");
    private static final TextKey KEY_FAV = TextKey.of("jsc.cli.interac.screen.key.fav", "Fav");
    private static final TextKey KEY_STOP = TextKey.of("jsc.cli.interac.screen.key.stop", "Stop");
    private static final TextKey KEY_FIND = TextKey.of("jsc.cli.interac.screen.key.find", "Find");
    private static final TextKey KEY_QUIT = TextKey.of("jsc.cli.interac.screen.key.quit", "Quit");
    private static final TextKey PROGRAM = TextKey.of("jsc.cli.interac.screen.program", "Network Interactor");
    private static final TextKey ITEM = TextKey.of("jsc.cli.interac.screen.item", "Item");
    private static final TextKey COUNT = TextKey.of("jsc.cli.interac.screen.count", "Count");
    private static final TextKey WHERE = TextKey.of("jsc.cli.interac.screen.where", "Where");
    private static final TextKey SEARCH = TextKey.of("jsc.cli.interac.screen.search", "Search: %s_");
    private static final TextKey ROWS_ONE = TextKey.of("jsc.cli.interac.screen.rows_one", "%s row");
    private static final TextKey ROWS_MANY = TextKey.of("jsc.cli.interac.screen.rows_many", "%s rows");

    /** The keys along the foot, in the order those managers had them. */
    public static final List<TextKey> KEYS = List.of(KEY_HELP, KEY_GET, KEY_PUT, KEY_CRAFT, KEY_LOCK, KEY_FREE,
            KEY_FAV, KEY_STOP, KEY_FIND, KEY_QUIT);

    /** What the bar along the top opens with: the word the program is typed as. */
    private static final String TYPED_AS = " interac  ";

    /** How wide the number column of the list is. */
    private static final int COUNT_W = 10;

    /** How wide the name column of the panel beside the list is at most. */
    private static final int ASIDE_NAME_W = 15;

    /** How wide the number column of that panel is at least; the rest of a wide panel goes to it too. */
    private static final int ASIDE_COUNT_W = 10;

    /** How far in a line of the panel that belongs to the one above it stands. */
    private static final String SET_IN = "  ";

    /** How wide the column saying where a thing is, when the list is wide enough to keep it. */
    private static final int WHERE_W = 9;

    /** The width of list from which that third column is worth its room. */
    private static final int WHERE_AT = 34;

    /** The width of glass from which the panel beside the list is worth its room. */
    private static final int PANEL_AT = 56;

    /** Which row the tabs are on, counted from the top of the screen. */
    public static final int TAB_ROW = 1;

    /** How many rows stand above the list: the bar, the tabs, the search, the rule and the headings. */
    public static final int HEAD_ROWS = 5;

    /** How many stand under it: a rule, what was said or asked, and the keys. */
    public static final int FOOT_ROWS = 3;

    private InteracScreen() {
    }

    /**
     * The tab whose name that column falls on, or {@code -1} for a column between two of them.
     *
     * <p>Where each tab is written is this class's own business, so where a click on one lands is answered
     * here rather than worked out a second time by whatever is handling the mouse. It is answered for the
     * language the screen was drawn in, whose words are as wide as they are.
     */
    public static int tabAt(final int column, final ITextLanguage language) {
        int at = 1;
        for (int i = 0; i < InteracState.TABS.size(); i++) {
            final int wide = said(InteracState.TABS.get(i), language).length() + 2;
            if (column >= at && column < at + wide) {
                return i;
            }
            at += wide;
        }
        return -1;
    }

    /** The key along the foot that column falls on, or {@code -1} for a column between two of them. */
    public static int keyAt(final int column, final ITextLanguage language) {
        int at = 0;
        for (int i = 0; i < KEYS.size(); i++) {
            final int wide = String.valueOf(i + 1).length() + said(KEYS.get(i), language).length() + 1;
            if (column >= at && column < at + wide - 1) {
                return i;
            }
            at += wide;
        }
        return -1;
    }

    /**
     * How many rows of the list a glass that state describes shows at once.
     *
     * <p>Whatever the glass has left once the bar, the tabs, the search, the headings, the rules, the line
     * that talks and the keys have theirs. Those never go: a list with no keys under it is a list nobody can
     * work, and a list with no headings is a column of numbers.
     */
    public static int bodyRows(final InteracState state) {
        return Math.max(LEAST_BODY, state.rows() - HEAD_ROWS - FOOT_ROWS);
    }

    /** How many rows the whole screen has, which is the glass's own unless the glass is very short. */
    public static int screenRows(final InteracState state) {
        return HEAD_ROWS + bodyRows(state) + FOOT_ROWS;
    }

    /**
     * The whole screen, row by row, as wide and as tall as the state says the glass is, in that language.
     *
     * <p>Which row is picked is the machine's answer and not the state's: a state may name a row past the end of a
     * list that has grown shorter since.
     */
    public static List<String> render(final InteracState state, final Data data, final ITextLanguage language) {
        final int wide = Math.max(40, state.columns());
        final int asideW = asideWidth(state.columns());
        final int listW = wide - asideW;
        final int body = bodyRows(state);
        final List<String> out = new ArrayList<>(screenRows(state));
        out.add(bar(data, wide, language));
        out.add(tabs(state, wide, language));
        out.add(searchRow(state, data, wide, language));
        out.add(rule(listW, wide));
        out.add(beside(columnsOf(listW, said(ITEM, language), said(COUNT, language), said(WHERE, language)),
                aside(data, 0, asideW, language), listW, asideW));
        for (int i = 0; i < body; i++) {
            out.add(beside(listRow(data, i, listW, language), aside(data, i + 1, asideW, language), listW, asideW));
        }
        out.add(rule(listW, wide));
        out.add(CliText.pad(" " + (data.asking().isEmpty() ? data.message() : data.asking()).resolve(language),
                wide));
        out.add(keys(wide, language));
        return out;
    }

    /**
     * The bar along the top: what the program is, and the network at a glance at its end.
     *
     * <p>On a glass too narrow for both, the name goes and the glance stays: a player who has just opened
     * the program knows what they opened, and what they cannot know is how the network is.
     */
    private static String bar(final Data data, final int wide, final ITextLanguage language) {
        final List<String> parts = new ArrayList<>(data.glance().size());
        for (final Text part : data.glance()) {
            parts.add(part.resolve(language));
        }
        final String glance = String.join("  ", parts);
        final String title = TYPED_AS + said(PROGRAM, language);
        final int room = wide - title.length() - 2;
        if (room < glance.length()) {
            return CliText.pad(" " + glance, wide);
        }
        return CliText.pad(title + " " + CliText.padLeft(glance, room), wide);
    }

    /**
     * The row that says what is being looked for, and how many rows there are once it has been, for the player to
     * know whether the list goes on past the glass.
     */
    private static String searchRow(final InteracState state, final Data data, final int wide,
                                    final ITextLanguage language) {
        final int rows = data.total();
        final String count = (rows == 1 ? ROWS_ONE : ROWS_MANY).with(rows).resolve(language) + " ";
        return CliText.pad(" " + SEARCH.with(state.search()).resolve(language), wide - count.length()) + count;
    }

    /** The row of tabs, the one that is up marked the way a text screen marks a thing. */
    private static String tabs(final InteracState state, final int wide, final ITextLanguage language) {
        final StringBuilder out = new StringBuilder(" ");
        for (int i = 0; i < InteracState.TABS.size(); i++) {
            out.append(i == state.tab() ? "[" : " ").append(said(InteracState.TABS.get(i), language))
                    .append(i == state.tab() ? "]" : " ");
        }
        return CliText.pad(out.toString(), wide);
    }

    /** Where the first row shown sits, so the picked row is always on the glass. */
    public static int firstShown(final InteracState state) {
        return Math.max(0, state.selected() - bodyRows(state) + 1);
    }

    /* The row that far down the glass, marked when it is the one that is picked. */
    private static String listRow(final Data data, final int down, final int listW, final ITextLanguage language) {
        if (down >= data.rows().size()) {
            return "";
        }
        final Row one = data.rows().get(down);
        final String line = columnsOf(listW, one.name().resolve(language), one.count(),
                one.detail().resolve(language));
        return data.first() + down == data.picked() ? ">" + line.substring(1) : line;
    }

    /**
     * One row of the list laid out in its columns.
     *
     * <p>The name takes what the other two leave, and on a list too narrow for three columns the third goes
     * rather than the first: a row whose name is cut to four letters says nothing at all, and where a thing
     * is stands in the panel beside the list anyway.
     */
    private static String columnsOf(final int listW, final String name, final String count,
                                    final String where) {
        final boolean roomForWhere = listW >= WHERE_AT;
        /* One column of the list belongs to the line between it and the panel, so the row stops short of it. */
        final int nameW = Math.max(4, listW - 2 - COUNT_W - (roomForWhere ? WHERE_W + 2 : 0));
        return " " + CliText.pad(name, nameW) + CliText.padLeft(count, COUNT_W)
                + (roomForWhere ? "  " + CliText.pad(where, WHERE_W) : "");
    }

    /**
     * That line of the panel, a label and its number fitted to the panel the glass has room for.
     *
     * <p>A narrow panel cuts the label rather than the number, because the number is what the line is there
     * to say. The panel's first column is the space after the rule beside the list.
     */
    private static String aside(final Data data, final int i, final int asideW, final ITextLanguage language) {
        if (i >= data.aside().size()) {
            return "";
        }
        final Line line = data.aside().get(i);
        final String words = (line.setIn() ? SET_IN : "") + line.words().resolve(language);
        if (line.value().isEmpty()) {
            return words;
        }
        final int room = asideW - 1;
        final int labelW = Math.max(1, Math.min(ASIDE_NAME_W, room - ASIDE_COUNT_W));
        return CliText.pad(words, labelW)
                + CliText.padLeft(line.value().resolve(language), Math.max(1, room - labelW));
    }

    private static String rule(final int listW, final int wide) {
        if (listW >= wide) {
            return "-".repeat(wide);
        }
        return "-".repeat(listW - 1) + "+" + "-".repeat(Math.max(0, wide - listW));
    }

    /** One row of the list with its line and the panel beside it, or the row alone when there is no panel. */
    private static String beside(final String row, final String panel, final int listW, final int asideW) {
        if (asideW <= 0) {
            return CliText.pad(row, listW);
        }
        return CliText.pad(row, listW - 1) + "|" + CliText.pad(" " + panel, asideW);
    }

    /**
     * Whether a glass that wide keeps the panel beside the list.
     *
     * <p>Below this the panel is more harm than help: a dozen columns cut every line of it short, and the
     * room it takes is room the list needed. The list then has the glass to itself and keeps the column
     * saying where a thing is, which is the half of the panel a player misses most.
     */
    public static boolean showsPanel(final int columns) {
        return columns >= PANEL_AT;
    }

    /**
     * How wide the panel beside the list is on a glass that wide, its rule included, or 0 when none is drawn.
     *
     * <p>The panel gives way on a narrow glass rather than pushing the list off it: the list is what the
     * player is reading, and a panel with nothing beside it is no panel at all.
     */
    public static int asideWidth(final int columns) {
        final int wide = Math.max(40, columns);
        return showsPanel(wide) ? Math.max(12, Math.min(ASIDE_W, wide - 34)) : 0;
    }

    /**
     * The keys along the foot: the number and what it does, as those managers wrote them.
     *
     * <p>A glass too narrow for all ten loses whole keys off the end rather than half of one: half a word
     * with a mark after it is not a key anybody can read.
     */
    private static String keys(final int wide, final ITextLanguage language) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < KEYS.size(); i++) {
            final String one = (i + 1) + said(KEYS.get(i), language) + " ";
            if (out.length() + one.length() > wide) {
                break;
            }
            out.append(one);
        }
        return CliText.pad(out.toString(), wide);
    }

    private static String said(final TextKey key, final ITextLanguage language) {
        return key.text().resolve(language);
    }
}
