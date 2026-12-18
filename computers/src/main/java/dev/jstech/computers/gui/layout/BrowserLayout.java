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
 * the bars of its time, its buttons, its address, the page, its status line, and, for the browsers that draw their own
 * frame, the tab row in the title with the window's buttons. Measured from the window's content corner (its own corner
 * when the browser draws its frame), in the desktop's pixels.
 *
 * <p>Pure: a label's width comes in as a function, so the screen measures with the game's type and a test with a fixed
 * one.
 */
public final class BrowserLayout {

    /** The tallest a toolbar's word is. */
    public static final int LINE = 9;
    /** How wide a Frames 10 and 11 window's button is, three at the title's right end. */
    public static final int CONTROL = 30;
    /** A tab's widest. */
    public static final int TAB_MOST = 150;
    /** How far Safaro's address pill reaches past its field, round the reload button. */
    public static final int PILL_END = 16;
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
        MOSAIK(false),
        /** Navigator 4's: the menus, the big icon buttons, the Location bar, the status bar. */
        NETSCOPE(false),
        /** IE 6's on XP: the menus, the toolbar of round buttons, the Address bar with Go, the status bar. */
        EXPEDITION(false),
        /** Firefox 3's: the menus, the toolbar with the round back button, the tabs under it. */
        FIREFERRET_CLASSIC(false),
        /** Firefox's on GNOME: its tabs in the title, as GNOME draws a window from inside. */
        FIREFERRET_GNOME(true),
        /** Firefox's on KDE and Cinnamon: the desktop's frame, the tabs, the toolbar. */
        FIREFERRET(false),
        /** Chrome's: the tabs in the title with the window's buttons, the omnibox under them. */
        CHROMO(true),
        /** Safari's: the lights and the address in one toolbar. */
        SAFARO(true),
        /** Safari's on quinceOS 30, its toolbar gone to glass. */
        SAFARO_GLASS(true),
        /** Edge's on Frames 10 and 11: the tab row in the title, the toolbar under it. */
        LEDGE(true),
        /** Edge's on Frames 12, Autopilot's button at the end of its toolbar. */
        LEDGE_AUTOPILOT(true);

        private final boolean ownFrame;

        Look(final boolean ownFrame) {
            this.ownFrame = ownFrame;
        }

        /** Whether the browser draws its own frame, its tabs in the title. */
        public boolean ownFrame() {
            return ownFrame;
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
        MINIMIZE,
        MAXIMIZE,
        CLOSE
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
     * A browser's parts.
     *
     * @param title   the title row, or the tab row in it for a browser that draws its frame; null when the desktop
     *                draws the title
     * @param menu    the menu bar, null when the browser has none
     * @param toolbar the toolbar's band
     * @param address the field the address is typed in
     * @param buttons each button and where it is
     * @param tabs    the band the tabs sit in, null when the browser shows none
     * @param page    where the page is drawn
     * @param status  the status line, null when the browser has none
     */
    public record Parts(@Nullable Box title, @Nullable Box menu, Box toolbar, Box address, Map<Button, Box> buttons,
                        @Nullable Box tabs, Box page, @Nullable Box status) {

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
    }

    /** The parts of that look in a window {@code width} by {@code height}; {@code words} measures a label. */
    public static Parts of(final Look look, final int width, final int height, final ToIntFunction<String> words) {
        return switch (look) {
            case MOSAIK -> mosaik(width, height, words);
            case NETSCOPE -> netscope(width, height, words);
            case EXPEDITION -> expedition(width, height);
            case FIREFERRET_CLASSIC -> fireferretClassic(width, height);
            case FIREFERRET_GNOME -> fireferret(width, height, true);
            case FIREFERRET -> fireferret(width, height, false);
            case CHROMO -> chromo(width, height);
            case SAFARO, SAFARO_GLASS -> safaro(width, height);
            case LEDGE -> ledge(width, height, false);
            case LEDGE_AUTOPILOT -> ledge(width, height, true);
        };
    }

    /** The parts laid out as a {@link GuiLayout}, which says whether any two overlap or leave the window. */
    public static GuiLayout check(final Parts parts, final int width, final int height) {
        final GuiLayout layout = new GuiLayout(width, height);
        final List<Box> solid = new ArrayList<>();
        if (parts.menu() != null) {
            solid.add(parts.menu());
        }
        solid.add(parts.address());
        solid.addAll(parts.buttons().values());
        solid.add(parts.page());
        if (parts.status() != null) {
            solid.add(parts.status());
        }
        int i = 0;
        for (final Box box : solid) {
            layout.box("part" + i++, box.x(), box.y(), box.width(), box.height());
        }
        return layout;
    }

    // the looks

    private static Parts mosaik(final int width, final int height, final ToIntFunction<String> words) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        int x = 5;
        final Button[] does = {Button.BACK, Button.FORWARD, Button.HOME, Button.RELOAD, null, null, null, null};
        for (int i = 0; i < MOSAIK_BUTTONS.size(); i++) {
            final int w = words.applyAsInt(MOSAIK_BUTTONS.get(i)) + 9;
            if (does[i] != null) {
                buttons.put(does[i], new Box(x, 4, w, 13));
            }
            x += w + 4;
        }
        final Box address = new Box(38, 37, width - 38 - 50, 13);
        return new Parts(null, null, new Box(0, 0, width, 55), address, buttons, null,
                new Box(1, 56, width - 2, height - 57), null);
    }

    private static Parts netscope(final int width, final int height, final ToIntFunction<String> words) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        final Button[] does = {Button.BACK, Button.FORWARD, Button.RELOAD, Button.HOME, Button.SEARCH, null, null,
                Button.STOP};
        int x = 5;
        for (int i = 0; i < NETSCOPE_BUTTONS.size(); i++) {
            final int w = Math.max(words.applyAsInt(NETSCOPE_BUTTONS.get(i)), 20) + 9;
            if (does[i] != null) {
                buttons.put(does[i], new Box(x, 14, w, 30));
            }
            x += w;
        }
        final Box address = new Box(12 + words.applyAsInt(LOCATION), 49, width - 19 - words.applyAsInt(LOCATION),
                12);
        return new Parts(null, new Box(0, 0, width, 12), new Box(1, 13, width - 2, 33), address, buttons, null,
                new Box(1, 65, width - 2, height - 79), new Box(0, height - 13, width, 13));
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
        final Box address = new Box(40, 37, width - 74, 14);
        return new Parts(null, new Box(0, 0, width, 12), new Box(0, 12, width, 22), address, buttons, null,
                new Box(0, 54, width, height - 67), new Box(0, height - 13, width, 13));
    }

    private static Parts fireferretClassic(final int width, final int height) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.BACK, new Box(5, 16, 16, 16));
        buttons.put(Button.FORWARD, new Box(24, 18, 12, 12));
        buttons.put(Button.RELOAD, new Box(40, 18, 12, 12));
        buttons.put(Button.STOP, new Box(55, 18, 12, 12));
        buttons.put(Button.HOME, new Box(70, 18, 12, 12));
        final Box address = new Box(86, 17, width - 86 - 126, 14);
        buttons.put(Button.SEARCH, new Box(width - 121, 17, 115, 14));
        return new Parts(null, new Box(0, 0, width, 12), new Box(0, 12, width, 24), address, buttons,
                new Box(0, 36, width, 17), new Box(0, 53, width, height - 53), null);
    }

    private static Parts fireferret(final int width, final int height, final boolean gnome) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        final int bar = 21;
        if (gnome) {
            buttons.put(Button.CLOSE, new Box(width - 20, 4, 14, 13));
        }
        buttons.put(Button.BACK, new Box(5, bar + 5, 12, 12));
        buttons.put(Button.FORWARD, new Box(21, bar + 5, 12, 12));
        buttons.put(Button.RELOAD, new Box(37, bar + 5, 12, 12));
        buttons.put(Button.MENU, new Box(width - 19, bar + 5, 12, 12));
        final Box address = new Box(57, bar + 3, width - 57 - 29, 16);
        return new Parts(gnome ? new Box(0, 0, width, bar) : null, null, new Box(0, bar, width, 23), address,
                buttons, new Box(0, 0, width, bar), new Box(0, bar + 24, width, height - bar - 24), null);
    }

    private static Parts chromo(final int width, final int height) {
        final Map<Button, Box> buttons = controls(width, 19);
        buttons.put(Button.BACK, new Box(6, 24, 12, 12));
        buttons.put(Button.FORWARD, new Box(22, 24, 12, 12));
        buttons.put(Button.RELOAD, new Box(38, 24, 12, 12));
        buttons.put(Button.MENU, new Box(width - 16, 24, 10, 12));
        final Box address = new Box(57, 22, width - 57 - 25, 15);
        return new Parts(new Box(0, 0, width, 19), null, new Box(0, 19, width, 23), address, buttons,
                new Box(0, 0, width - 3 * CONTROL, 19), new Box(0, 43, width, height - 43), null);
    }

    private static Parts safaro(final int width, final int height) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.CLOSE, new Box(7, 8, 7, 7));
        buttons.put(Button.MINIMIZE, new Box(18, 8, 7, 7));
        buttons.put(Button.MAXIMIZE, new Box(29, 8, 7, 7));
        buttons.put(Button.BACK, new Box(46, 6, 12, 12));
        buttons.put(Button.FORWARD, new Box(61, 6, 12, 12));
        // the pill holds the address and, at its right end, the reload button
        final int pill = Math.min(230, width - 180);
        final Box address = new Box((width - pill) / 2, 4, pill - PILL_END, 16);
        buttons.put(Button.RELOAD, new Box(address.x() + address.width() + 2, 6, 12, 12));
        return new Parts(new Box(0, 0, width, 23), null, new Box(0, 0, width, 23), address, buttons, null,
                new Box(1, 24, width - 2, height - 25), null);
    }

    private static Parts ledge(final int width, final int height, final boolean autopilot) {
        final Map<Button, Box> buttons = controls(width, 19);
        buttons.put(Button.BACK, new Box(6, 24, 12, 12));
        buttons.put(Button.RELOAD, new Box(22, 24, 12, 12));
        final int end = autopilot ? 64 : 40;
        buttons.put(Button.MENU, new Box(width - end + 10, 24, 8, 12));
        if (autopilot) {
            buttons.put(Button.AUTOPILOT, new Box(width - 34, 22, 26, 16));
        }
        final Box address = new Box(42, 22, width - 42 - end, 15);
        return new Parts(new Box(0, 0, width, 19), null, new Box(0, 19, width, 21), address, buttons,
                new Box(0, 0, width - 3 * CONTROL, 19), new Box(0, 41, width, height - 41), null);
    }

    /* A Frames 10, 11 or 12 window's three buttons at the title's right end, the height of its tab row. */
    private static Map<Button, Box> controls(final int width, final int height) {
        final Map<Button, Box> buttons = new EnumMap<>(Button.class);
        buttons.put(Button.MINIMIZE, new Box(width - 3 * CONTROL, 0, CONTROL, height));
        buttons.put(Button.MAXIMIZE, new Box(width - 2 * CONTROL, 0, CONTROL, height));
        buttons.put(Button.CLOSE, new Box(width - CONTROL, 0, CONTROL, height));
        return buttons;
    }
}
