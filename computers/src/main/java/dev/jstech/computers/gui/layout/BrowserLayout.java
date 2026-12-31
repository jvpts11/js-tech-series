/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import org.jetbrains.annotations.Nullable;

/**
 * Where each browser's parts sit in its window (computers/docs/design/internet.md), as its approved pictures draw it:
 * the bars of its time, its buttons, its address, its tabs, the page and its status line. Measured from the window's
 * content corner, in the desktop's pixels: what a browser keeps on its window's title bar, its tabs or its toolbar,
 * stands above that corner, at a height less than nothing. The frame and its buttons are the desktop's.
 *
 * <p>Pure: a label's width comes in as a function, so the screen measures with the game's type and a test with a fixed
 * one.
 */
public final class BrowserLayout {

    /** The tallest a toolbar's word is. */
    public static final int LINE = 9;
    /** A tab's widest and its narrowest, and the room its cross takes at its end. */
    public static final int TAB_MOST = 150;
    public static final int TAB_LEAST = 30;
    public static final int TAB_CROSS = 14;
    /** The square of the button that opens another tab, and its gap from the last. */
    public static final int PLUS = 13;
    private static final int PLUS_GAP = 3;
    /** How far Safaro's address pill reaches past its field, round the reload button. */
    public static final int PILL_END = 16;
    /** What Mosaik's globe takes at its toolbar's right end. */
    public static final int GLOBE_W = 49;
    /** Mosaik's row of buttons, in their order, by the names their labels are known by. */
    public static final List<String> MOSAIK_BUTTONS = List.of("back", "forward", "home", "reload", "open", "save_as",
            "clone", "close");
    /** Navigator's big buttons, in their order. */
    public static final List<String> NETSCOPE_BUTTONS = List.of("back", "forward", "reload", "home", "search",
            "print", "security", "stop");
    /** The name Netscope's Location label is known by. */
    public static final String LOCATION = "location";

    private BrowserLayout() {
    }

    /** Each browser's look, by its time: a browser runs as its own time drew it on the desktop it is on. */
    public enum Look {
        /** NCSA's, on the Vintage: a row of word buttons, the Title and URL fields, the globe in its box. */
        MOSAIK(0, false),
        /** Navigator 4's: the menus, the big icon buttons, the Location bar, the status bar. */
        NETSCOPE(0, false),
        /** IE 6's on XP: the menus, the toolbar of round buttons, the Address bar with Go, the status bar. */
        EXPEDITION(0, false),
        /** Firefox 3's: the menus, the toolbar with the round back button, the tabs under it. */
        FIREFERRET_CLASSIC(0, true),
        /** Firefox's on GNOME: its tabs in the title, as GNOME draws a window from inside. */
        FIREFERRET_GNOME(21, true),
        /** Firefox's on KDE and Cinnamon: the desktop's frame, the tabs, the toolbar. */
        FIREFERRET(0, true),
        /** Chrome's: the tabs in the title, the omnibox under them. */
        CHROMO(19, true),
        /** Safari's: the address in the title beside the lights, and the tabs under it once there are two. */
        SAFARO(23, true),
        /** Safari's on quinceOS 30, its toolbar gone to glass. */
        SAFARO_GLASS(23, true),
        /** Edge's on Frames 10 and 11: the tab row in the title, the toolbar under it. */
        LEDGE(19, true),
        /** Edge's on Frames 12, Autopilot's button at the end of its toolbar. */
        LEDGE_AUTOPILOT(19, true);

        private final int titleRoom;
        private final boolean tabbed;

        Look(final int titleRoom, final boolean tabbed) {
            this.titleRoom = titleRoom;
            this.tabbed = tabbed;
        }

        /** How tall it needs its window's title bar for what it keeps there, 0 for a browser that keeps nothing. */
        public int titleRoom() {
            return titleRoom;
        }

        /** Whether it opens pages in tabs, which came after the first browsers. */
        public boolean tabbed() {
            return tabbed;
        }

        private boolean safaro() {
            return this == SAFARO || this == SAFARO_GLASS;
        }
    }

    /** What a browser's buttons do. */
    public enum Button {
        BACK,
        FORWARD,
        RELOAD,
        STOP,
        HOME,
        GO,
        SEARCH,
        MENU,
        AUTOPILOT,
        OPEN,
        SAVE,
        CLONE,
        CLOSE,
        PRINT,
        SECURITY,
        BOOKMARK
    }

    /** A rectangle of the window. */
    public record Box(int x, int y, int width, int height) {

        /** Whether the point is inside. */
        public boolean contains(final int px, final int py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }

        /** The same box moved by {@code (dx, dy)}. */
        public Box moved(final int dx, final int dy) {
            return new Box(x + dx, y + dy, width, height);
        }
    }

    /**
     * The room of the window's title bar a browser may use, from the content's corner: from where the desktop's buttons
     * at the left end, to where those at the right begin.
     *
     * @param from   the first pixel across it may use
     * @param end    the one past the last
     * @param height how tall the bar is, all of it above the corner
     */
    public record Title(int from, int end, int height) {

        /** The bar of a window {@code width} wide whose buttons are three at the right. */
        public static Title across(final Look look, final int width) {
            return new Title(4, width - 44, look.titleRoom());
        }
    }

    /** One tab, and the cross in it that closes it. */
    public record Tab(Box box, Box cross) {
    }

    /**
     * A browser's parts.
     *
     * @param menu    the menu bar, null when the browser has none
     * @param toolbar the toolbar's band
     * @param address the field the address is typed in
     * @param buttons each button and where it is
     * @param tabRow  the band the tabs sit in, null when the browser shows none
     * @param tabs    its tabs, in their order
     * @param another the button that opens another tab, null when the browser shows none
     * @param page    where the page is drawn
     * @param status  the status line, null when the browser has none
     */
    public record Parts(@Nullable Box menu, Box toolbar, Box address, Map<Button, Box> buttons, @Nullable Box tabRow,
                        List<Tab> tabs, @Nullable Box another, Box page, @Nullable Box status) {

        /** The button at the point, or null. */
        @Nullable
        public Button buttonAt(final int px, final int py) {
            for (final Map.Entry<Button, Box> entry : buttons.entrySet()) {
                if (entry.getValue().contains(px, py)) {
                    return entry.getKey();
                }
            }
            return null;
        }

        /** The tab at the point, by its place among them, or -1. */
        public int tabAt(final int px, final int py) {
            for (int i = 0; i < tabs.size(); i++) {
                if (tabs.get(i).box().contains(px, py)) {
                    return i;
                }
            }
            return -1;
        }

        /** Whether the point is on something of the browser's that stands on the title bar. */
        public boolean onTitle(final int px, final int py) {
            return py < 0 && (tabAt(px, py) >= 0 || another != null && another.contains(px, py)
                    || address.contains(px, py) || buttonAt(px, py) != null);
        }
    }

    /** The parts of that look in a window whose content is {@code width} by {@code height}, with one tab open. */
    public static Parts of(final Look look, final int width, final int height, final ToIntFunction<String> words) {
        return of(look, width, height, words, Title.across(look, width), 1);
    }

    /**
     * The parts of that look in a window whose content is {@code width} by {@code height}, with that room on its title
     * bar and {@code open} tabs; {@code words} measures a label.
     */
    public static Parts of(final Look look, final int width, final int height, final ToIntFunction<String> words,
                           final Title title, final int open) {
        return switch (look) {
            case MOSAIK -> mosaik(width, height, words);
            case NETSCOPE -> netscope(width, height, words);
            case EXPEDITION -> expedition(width, height);
            case FIREFERRET_CLASSIC -> fireferretClassic(width, height, open);
            case FIREFERRET_GNOME, FIREFERRET -> fireferret(look, width, height, title, open);
            case CHROMO -> chromo(width, height, title, open);
            case SAFARO, SAFARO_GLASS -> safaro(width, height, title, open);
            case LEDGE -> ledge(width, height, title, open, false);
            case LEDGE_AUTOPILOT -> ledge(width, height, title, open, true);
        };
    }

    /** The parts laid out as a {@link GuiLayout}, which says whether any two overlap or leave the window. */
    public static GuiLayout check(final Parts parts, final Look look, final int width, final int height) {
        final int above = look.titleRoom();
        final GuiLayout layout = new GuiLayout(width, height + above);
        final List<Box> solid = new ArrayList<>();
        if (parts.menu() != null) {
            solid.add(parts.menu());
        }
        solid.add(parts.address());
        solid.addAll(parts.buttons().values());
        parts.tabs().forEach(tab -> solid.add(tab.box()));
        if (parts.another() != null) {
            solid.add(parts.another());
        }
        solid.add(parts.page());
        if (parts.status() != null) {
            solid.add(parts.status());
        }
        int i = 0;
        for (final Box box : solid) {
            layout.box("part" + i++, box.x(), box.y() + above, box.width(), box.height());
        }
        return layout;
    }

    // the looks

    private static Parts mosaik(final int width, final int height, final ToIntFunction<String> words) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        int x = 5;
        final Button[] does = {Button.BACK, Button.FORWARD, Button.HOME, Button.RELOAD, Button.OPEN, Button.SAVE,
                Button.CLONE, Button.CLOSE};
        for (int i = 0; i < MOSAIK_BUTTONS.size(); i++) {
            final int w = words.applyAsInt(MOSAIK_BUTTONS.get(i)) + 9;
            // On a small screen the row ends at the last button that fits before the globe, none cut by it.
            if (x + w > width - GLOBE_W) {
                break;
            }
            buttons.put(does[i], new Box(x, 4, w, 13));
            x += w + 4;
        }
        final Box address = new Box(38, 37, width - 38 - 50, 13);
        return new Parts(null, new Box(0, 0, width, 55), address, buttons, null, List.of(), null,
                new Box(1, 56, width - 2, height - 57), null);
    }

    private static Parts netscope(final int width, final int height, final ToIntFunction<String> words) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        final Button[] does = {Button.BACK, Button.FORWARD, Button.RELOAD, Button.HOME, Button.SEARCH, Button.PRINT,
                Button.SECURITY, Button.STOP};
        int x = 5;
        for (int i = 0; i < NETSCOPE_BUTTONS.size(); i++) {
            final int w = Math.max(words.applyAsInt(NETSCOPE_BUTTONS.get(i)), 20) + 9;
            buttons.put(does[i], new Box(x, 14, w, 30));
            x += w;
        }
        final Box address = new Box(12 + words.applyAsInt(LOCATION), 49, width - 19 - words.applyAsInt(LOCATION),
                12);
        return new Parts(new Box(0, 0, width, 12), new Box(1, 13, width - 2, 33), address, buttons, null, List.of(),
                null, new Box(1, 65, width - 2, height - 79), new Box(0, height - 13, width, 13));
    }

    private static Parts expedition(final int width, final int height) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.BACK, new Box(4, 14, 40, 18));
        buttons.put(Button.FORWARD, new Box(46, 14, 18, 18));
        buttons.put(Button.STOP, new Box(68, 14, 16, 18));
        buttons.put(Button.RELOAD, new Box(86, 14, 16, 18));
        buttons.put(Button.HOME, new Box(104, 14, 16, 18));
        buttons.put(Button.SEARCH, new Box(126, 14, 46, 18));
        buttons.put(Button.GO, new Box(width - 30, 37, 26, 14));
        // Past the word Address, whose last letter the field used to cover.
        final Box address = new Box(48, 37, width - 82, 14);
        return new Parts(new Box(0, 0, width, 12), new Box(0, 12, width, 22), address, buttons, null, List.of(), null,
                new Box(0, 54, width, height - 67), new Box(0, height - 13, width, 13));
    }

    private static Parts fireferretClassic(final int width, final int height, final int open) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.BACK, new Box(5, 16, 16, 16));
        buttons.put(Button.FORWARD, new Box(24, 18, 12, 12));
        buttons.put(Button.RELOAD, new Box(40, 18, 12, 12));
        buttons.put(Button.STOP, new Box(55, 18, 12, 12));
        buttons.put(Button.HOME, new Box(70, 18, 12, 12));
        final Box address = new Box(86, 17, width - 86 - 126 - 13, 14);
        // The star at the address's end, inside the same field.
        buttons.put(Button.BOOKMARK, new Box(address.x() + address.width(), 17, 13, 14));
        buttons.put(Button.SEARCH, new Box(width - 121, 17, 115, 14));
        final Box row = new Box(0, 36, width, 17);
        final List<Tab> tabs = tabs(6, width - 4, 38, 15, open);
        return new Parts(new Box(0, 0, width, 12), new Box(0, 12, width, 24), address, buttons, row, tabs,
                another(tabs, 38, 15), new Box(0, 53, width, height - 53), null);
    }

    private static Parts fireferret(final Look look, final int width, final int height, final Title title,
                                    final int open) {
        final boolean inTitle = look.titleRoom() > 0;
        final int bar = inTitle ? 0 : 21;
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.BACK, new Box(5, bar + 5, 12, 12));
        buttons.put(Button.FORWARD, new Box(21, bar + 5, 12, 12));
        buttons.put(Button.RELOAD, new Box(37, bar + 5, 12, 12));
        final Box address = new Box(57, bar + 3, width - 57 - 29 - 14, 16);
        buttons.put(Button.BOOKMARK, new Box(address.x() + address.width(), bar + 3, 14, 16));
        buttons.put(Button.MENU, new Box(width - 19, bar + 5, 12, 12));
        final int tall = inTitle ? title.height() - 4 : 17;
        final int y = inTitle ? -tall - 1 : 3;
        final List<Tab> tabs = inTitle ? tabs(title.from() + 2, title.end() - 4, y, tall, open)
                : tabs(6, width - 4, y, tall, open);
        return new Parts(null, new Box(0, bar, width, 23), address, buttons,
                inTitle ? new Box(title.from(), -title.height(), title.end() - title.from(), title.height())
                        : new Box(0, 0, width, bar),
                tabs, another(tabs, y, tall), new Box(0, bar + 24, width, height - bar - 24), null);
    }

    private static Parts chromo(final int width, final int height, final Title title, final int open) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.BACK, new Box(6, 5, 12, 12));
        buttons.put(Button.FORWARD, new Box(22, 5, 12, 12));
        buttons.put(Button.RELOAD, new Box(38, 5, 12, 12));
        final Box address = new Box(57, 3, width - 57 - 25 - 14, 15);
        buttons.put(Button.BOOKMARK, new Box(address.x() + address.width(), 3, 14, 15));
        buttons.put(Button.MENU, new Box(width - 16, 5, 10, 12));
        final List<Tab> tabs = titleTabs(title, open);
        return new Parts(null, new Box(0, 0, width, 23), address, buttons,
                new Box(title.from(), -title.height(), title.end() - title.from(), title.height()), tabs,
                another(tabs, 3 - title.height(), title.height() - 3), new Box(0, 24, width, height - 24), null);
    }

    private static Parts safaro(final int width, final int height, final Title title, final int open) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        final int y = -title.height();
        buttons.put(Button.BACK, new Box(title.from() + 4, y + 6, 12, 12));
        buttons.put(Button.FORWARD, new Box(title.from() + 19, y + 6, 12, 12));
        // The pill holds the address and, at its right end, the reload button; another tab's button is past it.
        final int first = title.from() + 38;
        final int last = title.end() - PLUS - 8;
        final int pill = Math.max(60, Math.min(230, last - first));
        final int middle = Math.max(first, Math.min((width - pill) / 2, last - pill));
        final Box address = new Box(middle, y + 4, pill - PILL_END, 16);
        buttons.put(Button.RELOAD, new Box(address.x() + address.width() + 2, y + 6, 12, 12));
        final Box another = new Box(title.end() - PLUS - 3, y + 6, PLUS, 12);
        final int row = open > 1 ? 16 : 0;
        final List<Tab> tabs = open > 1 ? evenly(0, width, 0, row, open) : List.of();
        return new Parts(null, new Box(title.from(), y, title.end() - title.from(), title.height()), address, buttons,
                open > 1 ? new Box(0, 0, width, row) : null, tabs, another, new Box(0, row + 1, width,
                        height - row - 1), null);
    }

    private static Parts ledge(final int width, final int height, final Title title, final int open,
                               final boolean autopilot) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.BACK, new Box(6, 5, 12, 12));
        buttons.put(Button.FORWARD, new Box(20, 5, 12, 12));
        buttons.put(Button.RELOAD, new Box(35, 5, 12, 12));
        final int end = autopilot ? 64 : 40;
        final Box address = new Box(52, 3, width - 52 - end - 14, 15);
        buttons.put(Button.BOOKMARK, new Box(address.x() + address.width(), 3, 14, 15));
        buttons.put(Button.MENU, new Box(width - end + 6, 4, 16, 14));
        if (autopilot) {
            buttons.put(Button.AUTOPILOT, new Box(width - 34, 3, 26, 16));
        }
        final List<Tab> tabs = titleTabs(title, open);
        return new Parts(null, new Box(0, 0, width, 21), address, buttons,
                new Box(title.from(), -title.height(), title.end() - title.from(), title.height()), tabs,
                another(tabs, 3 - title.height(), title.height() - 3), new Box(0, 22, width, height - 22), null);
    }

    /* The tabs of a browser that keeps them on the title bar, standing on the toolbar under it. */
    private static List<Tab> titleTabs(final Title title, final int open) {
        return tabs(title.from() + 2, title.end() - 4, 3 - title.height(), title.height() - 3, open);
    }

    /* Tabs from {@code from}, each as wide as they all may be with the button for another after the last. */
    private static List<Tab> tabs(final int from, final int end, final int y, final int tall, final int open) {
        final int room = end - from - PLUS - PLUS_GAP;
        final int wide = Math.max(1, Math.min(TAB_MOST, room / Math.max(1, open)));
        return laid(from, wide, y, tall, open);
    }

    /* Tabs that share the whole of their row between them, as Safari's do. */
    private static List<Tab> evenly(final int from, final int end, final int y, final int tall, final int open) {
        return laid(from, Math.max(1, (end - from) / open), y, tall, open);
    }

    private static List<Tab> laid(final int from, final int wide, final int y, final int tall, final int open) {
        final List<Tab> out = new ArrayList<>();
        for (int i = 0; i < open; i++) {
            final int x = from + i * wide;
            // One too narrow for its cross has none: it is brought to the front, or closed from the keyboard.
            final int cross = wide < TAB_LEAST + TAB_CROSS ? 0 : TAB_CROSS;
            out.add(new Tab(new Box(x, y, wide, tall), new Box(x + wide - cross, y, cross, tall)));
        }
        return out;
    }

    private static Box another(final List<Tab> tabs, final int y, final int tall) {
        final Box last = tabs.getLast().box();
        return new Box(last.x() + last.width() + PLUS_GAP, y + (tall - PLUS) / 2, PLUS, PLUS);
    }
}
