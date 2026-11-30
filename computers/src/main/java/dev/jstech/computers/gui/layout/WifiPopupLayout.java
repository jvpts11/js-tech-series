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

/**
 * Where every part of a computer's Wi-Fi picker sits (computers/docs/design/wireless.md), one form for each family of
 * desktop, as each real system drew its own: the list of networks in reach, the row of the one opened, the password it
 * asks for (in its row, or in a dialog of its own), GNOME 3's system menu and the pop-up of Quince OS 9's AirPort. All
 * in desktop pixels, relative to the corner of the part they belong to; the picker draws from these numbers and its
 * test checks them.
 */
public final class WifiPopupLayout {

    /** The most networks a picker lists; the weakest beyond them are left off, as a short list keeps. */
    public static final int MOST_SHOWN = 6;
    /** How tall a title bar is on the windows the pickers open: a desktop window's. */
    public static final int TITLE_H = 14;
    /** The side of a checkbox. */
    public static final int BOX = 9;
    private static final int BUTTON_H = 15;
    /* The rows Frames XP's window holds over its Connect button, one of them opened; the real one scrolled the rest. */
    private static final int XP_ROWS = 4;

    private WifiPopupLayout() {
    }

    /** The forms a Wi-Fi picker takes, one per family of desktop. */
    public enum Look {
        /** Frames XP's Wireless Network Connection window, "Choose a wireless network", its tasks down the left. */
        XP(true, false),
        /** Frames 7's list over the tray, the network opened with Connect, its key asked in Connect to a Network. */
        SEVEN(false, false),
        /** Frames 10's dark flyout, the key typed in the network's own row, the quick tiles at its foot. */
        TEN(false, true),
        /** Frames 11's Wi-Fi list from Quick Settings, the key typed in the network's own row. */
        ELEVEN(false, true),
        /** GNOME 2's nm-applet menu under the top panel; the password in its authentication dialog. */
        GNOME2(false, false),
        /** GNOME 3's system menu, then its Wi-Fi Networks dialog in the middle of the dimmed screen. */
        GNOME3(true, false),
        /** KDE 4's Network Management popup: the interface, the connections, Connect on the one opened. */
        KDE4(false, false),
        /** Plasma's Networks applet: a search, the networks, the password typed in the network's own row. */
        PLASMA(false, true),
        /** Cinnamon's network applet over the panel; the password in nm-applet's dialog. */
        CINNAMON(false, false),
        /** Quince OS 9's AirPort: its switch, its Choose network pop-up and its signal meter, in a window. */
        AIRPORT_CLASSIC(true, false),
        /** Quince OS X's AirPort menu, later its Wi-Fi menu, down from the fan in the menu bar. */
        MENU_EXTRA(false, false),
        /** quinceOS's Wi-Fi menu: the switch in its head, Other Networks under it. */
        QUINCEOS(false, false);

        private final boolean centred;
        private final boolean inlineKey;

        Look(final boolean centred, final boolean inlineKey) {
            this.centred = centred;
            this.inlineKey = inlineKey;
        }

        /** Whether it stands in the middle of the screen rather than at the icon it came from. */
        public boolean centred() {
            return centred;
        }

        /** Whether the password is typed in the network's own row rather than in a dialog. */
        public boolean inlineKey() {
            return inlineKey;
        }

        /** Whether it is a menu: a pick in it puts it away, as a menu's does. */
        public boolean menu() {
            return this == GNOME2 || this == MENU_EXTRA || this == QUINCEOS;
        }
    }

    /** The parts of a picker a click can land on, beside its rows. */
    public enum Part {
        /** The switch that turns the Wi-Fi radio on and off, in whichever form the system gave it. */
        RADIO,
        /** The link, item or task that opens the network settings. */
        SETTINGS,
        /** A second such link, where the system has two (Cinnamon's Network Connections). */
        SETTINGS_ALSO,
        /** XP's Refresh network list. */
        REFRESH,
        /** XP's Set up a wireless network, which a computer here does not offer. */
        SET_UP,
        /** Joining a network that hides its name, which no access point here does. */
        HIDDEN,
        /** Making a network of the computer's own, which its card does not. */
        CREATE,
        /** GNOME 2's VPN Connections. */
        VPN,
        /** The button that joins the network picked, where it stands apart from the rows (XP, GNOME 3). */
        CONNECT,
        /** The button that puts the list away unchanged (GNOME 3's Cancel, Frames 11's Done). */
        CLOSE,
        /** Plasma's search over the networks. */
        SEARCH,
        /** Quince OS 9's Choose network pop-up. */
        CHOOSER,
        /** Frames 10's quick tiles: Wi-Fi, Airplane mode and Mobile hotspot. */
        TILE_WIFI,
        TILE_AIRPLANE,
        TILE_HOTSPOT,
        /** GNOME 3's system menu: its Wi-Fi row, which opens its items, and Select Network among them. */
        WIFI_ROW,
        SELECT
    }

    /** A rectangle relative to its part's corner; one of no size stands for something the form does not have. */
    public record Rect(int x, int y, int w, int h) {

        public static final Rect NONE = new Rect(0, 0, 0, 0);

        public boolean present() {
            return w > 0 && h > 0;
        }

        public boolean contains(final double px, final double py) {
            return present() && px >= x && px < x + w && py >= y && py < y + h;
        }

        public int right() {
            return x + w;
        }

        public int bottom() {
            return y + h;
        }
    }

    /**
     * One network's row and what it holds when it is the one opened.
     *
     * @param bounds  the row
     * @param connect its Connect button
     * @param auto    its "Connect automatically" box and words
     * @param field   the password typed in the row
     * @param next    the button that joins with that password
     * @param cancel  the button that closes the row again
     * @param eye     the button that shows the password typed (Plasma)
     */
    public record Row(Rect bounds, Rect connect, Rect auto, Rect field, Rect next, Rect cancel, Rect eye) {

        static Row plain(final Rect bounds) {
            return new Row(bounds, Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE);
        }
    }

    /**
     * Where one picker's list stands.
     *
     * @param look   its form
     * @param width  its width
     * @param height its height
     * @param rows   the networks' rows, in the order listed
     * @param parts  the other parts a click can land on
     * @param rules  the heights of the lines drawn across it
     */
    public record Geometry(Look look, int width, int height, List<Row> rows, Map<Part, Rect> parts,
                           List<Integer> rules) {

        /** The part {@code part}, or {@link Rect#NONE} when this form has none. */
        public Rect part(final Part part) {
            return parts.getOrDefault(part, Rect.NONE);
        }

        /** The same places as a layout the audit reads: every part a click lands on is a solid box. */
        public GuiLayout toGuiLayout() {
            final GuiLayout l = new GuiLayout(width, height);
            parts.forEach((part, rect) -> box(l, part.name(), rect));
            for (int i = 0; i < rows.size(); i++) {
                final Row row = rows.get(i);
                if (row.connect().present() || row.field().present()) {
                    // An opened row holds its own controls, which the audit reads instead of the whole row.
                    box(l, "connect" + i, row.connect());
                    box(l, "auto" + i, row.auto());
                    box(l, "field" + i, row.field());
                    box(l, "next" + i, row.next());
                    box(l, "cancel" + i, row.cancel());
                    box(l, "eye" + i, row.eye());
                } else {
                    box(l, "row" + i, row.bounds());
                }
            }
            return l;
        }
    }

    /**
     * Where a password dialog's parts stand.
     *
     * @param width    its width
     * @param height   its height
     * @param textY    where its words start
     * @param field    the password
     * @param confirm  the password again (XP)
     * @param security the kind of security, shown but not changed (GNOME 2, Cinnamon)
     * @param show     the box that shows the password (or, on Frames 7, hides it)
     * @param remember the box that keeps the network for next time
     * @param ok       the button that joins
     * @param cancel   the button that gives up
     */
    public record Dialog(int width, int height, int textY, Rect field, Rect confirm, Rect security, Rect show,
                         Rect remember, Rect ok, Rect cancel) {

        /** The same places as a layout the audit reads. */
        public GuiLayout toGuiLayout() {
            final GuiLayout l = new GuiLayout(width, height);
            box(l, "field", field);
            box(l, "confirm", confirm);
            box(l, "security", security);
            box(l, "show", show);
            box(l, "remember", remember);
            box(l, "ok", ok);
            box(l, "cancel", cancel);
            return l;
        }
    }

    /**
     * The list of {@code networks} networks (no more than {@link #MOST_SHOWN} are listed), with the row
     * {@code opened} open (-1 for none) and, when {@code keying}, the password asked in it on a form that asks there.
     */
    public static Geometry list(final Look look, final int networks, final int opened, final boolean keying) {
        final int n = Math.min(networks, MOST_SHOWN);
        return switch (look) {
            case XP -> xp(n, opened);
            case SEVEN -> seven(n, opened);
            case TEN -> ten(n, opened, keying);
            case ELEVEN -> eleven(n, opened, keying);
            case GNOME2 -> gnome2(n);
            case GNOME3 -> gnome3(n);
            case KDE4 -> kde4(n, opened);
            case PLASMA -> plasma(n, opened, keying);
            case CINNAMON -> cinnamon(n);
            case AIRPORT_CLASSIC -> airport();
            case MENU_EXTRA -> menuExtra(n);
            case QUINCEOS -> quinceOs(n);
        };
    }

    /** GNOME 3's system menu, the Wi-Fi row opened: Select Network, the switch and Wi-Fi Settings under it. */
    public static Geometry systemMenu() {
        final int w = 147;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.WIFI_ROW, new Rect(0, 0, w, 16));
        parts.put(Part.SELECT, new Rect(0, 16, w, 16));
        parts.put(Part.RADIO, new Rect(0, 32, w, 16));
        parts.put(Part.SETTINGS, new Rect(0, 48, w, 16));
        return new Geometry(Look.GNOME3, w, 66, List.of(), parts, List.of(16));
    }

    /** The rows of Quince OS 9's Choose network pop-up, dropped under it, for {@code networks} networks. */
    public static List<Rect> chooserRows(final Geometry airport, final int networks) {
        final Rect chooser = airport.part(Part.CHOOSER);
        final List<Rect> rows = new ArrayList<>();
        for (int i = 0; i < Math.min(networks, MOST_SHOWN); i++) {
            rows.add(new Rect(chooser.x(), chooser.bottom() + 1 + i * 13, chooser.w(), 13));
        }
        return rows;
    }

    /** The dialog the password is asked in, for a form that asks it in one. */
    public static Dialog dialog(final Look look) {
        return switch (look) {
            case XP -> new Dialog(360, 150, TITLE_H + 8, new Rect(130, 73, 220, 12), new Rect(130, 92, 220, 12),
                    Rect.NONE, Rect.NONE, Rect.NONE, button(360 - 128, 150), button(360 - 66, 150));
            case SEVEN -> new Dialog(250, 115, TITLE_H + 8, new Rect(90, 49, 150, 12), Rect.NONE, Rect.NONE,
                    new Rect(90, 67, 110, BOX), Rect.NONE, button(250 - 128, 115), button(250 - 66, 115));
            // GTK keeps Cancel on the left and the button that acts on the right.
            case GNOME2, CINNAMON -> new Dialog(413, 156, TITLE_H + 8, new Rect(120, 78, 283, 12), Rect.NONE,
                    new Rect(120, 60, 283, 12), new Rect(120, 96, 110, BOX), Rect.NONE, button(413 - 66, 156),
                    button(413 - 128, 156));
            case GNOME3 -> new Dialog(253, 193, 11, new Rect(73, 65, 160, 15), Rect.NONE, Rect.NONE,
                    new Rect(73, 88, 110, BOX), Rect.NONE, new Rect(127, 164, 126, 29), new Rect(0, 164, 126, 29));
            case KDE4 -> new Dialog(273, 120, TITLE_H + 8, new Rect(73, 56, 189, 12), Rect.NONE, Rect.NONE,
                    new Rect(73, 75, 110, BOX), Rect.NONE, button(273 - 128, 120), button(273 - 66, 120));
            case AIRPORT_CLASSIC -> new Dialog(260, 85, 10, new Rect(95, 35, 155, 13), Rect.NONE, Rect.NONE,
                    Rect.NONE, Rect.NONE, new Rect(205, 63, 45, 14), new Rect(150, 63, 48, 14));
            case MENU_EXTRA, QUINCEOS -> new Dialog(290, 125, 11, new Rect(100, 38, 178, 13), Rect.NONE, Rect.NONE,
                    new Rect(100, 57, 120, BOX), new Rect(100, 69, 140, BOX), new Rect(232, 103, 46, 14),
                    new Rect(175, 103, 51, 14));
            // The forms that ask in the network's own row have no dialog.
            case TEN, ELEVEN, PLASMA -> new Dialog(0, 0, 0, Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE,
                    Rect.NONE, Rect.NONE);
        };
    }

    private static Geometry xp(final int n, final int opened) {
        final int w = 440;
        final int h = 260;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.REFRESH, new Rect(8, TITLE_H + 26, 112, 10));
        parts.put(Part.SET_UP, new Rect(8, TITLE_H + 37, 112, 10));
        parts.put(Part.SETTINGS, new Rect(8, TITLE_H + 107, 112, 10));
        parts.put(Part.CONNECT, button(w - 66, h));
        final List<Row> rows = new ArrayList<>();
        int y = TITLE_H + 42;
        for (int i = 0; i < Math.min(n, XP_ROWS); i++) {
            final int rh = i == opened ? 55 : 35;
            rows.add(Row.plain(new Rect(136, y, w - 146, rh)));
            y += rh + 1;
        }
        return new Geometry(Look.XP, w, h, rows, parts, List.of());
    }

    private static Geometry seven(final int n, final int opened) {
        final int w = 200;
        final List<Row> rows = new ArrayList<>();
        int y = 62;
        for (int i = 0; i < n; i++) {
            if (i == opened) {
                rows.add(new Row(new Rect(4, y, w - 8, 49), new Rect(w - 62, y + 31, 54, 13),
                        new Rect(8, y + 20, 120, BOX), Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE));
                y += 51;
            } else {
                rows.add(Row.plain(new Rect(4, y, w - 8, 17)));
                y += 19;
            }
        }
        final int h = y + 6 + 20;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.SETTINGS, new Rect(0, h - 20, w, 20));
        return new Geometry(Look.SEVEN, w, h, rows, parts, List.of(44, h - 21));
    }

    private static Geometry ten(final int n, final int opened, final boolean keying) {
        final int w = 226;
        final List<Row> rows = new ArrayList<>();
        int y = 3;
        for (int i = 0; i < n; i++) {
            if (i == opened && keying) {
                rows.add(new Row(new Rect(3, y, w - 6, 80), Rect.NONE, Rect.NONE, new Rect(28, y + 38, w - 36, 14),
                        new Rect(28, y + 59, 68, 16), new Rect(100, y + 59, w - 108, 16), Rect.NONE));
                y += 82;
            } else if (i == opened) {
                rows.add(new Row(new Rect(3, y, w - 6, 63), new Rect(w - 80, y + 43, 72, 16),
                        new Rect(28, y + 29, 140, BOX), Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE));
                y += 65;
            } else {
                rows.add(Row.plain(new Rect(3, y, w - 6, 29)));
                y += 31;
            }
        }
        y += empty(n, 26);
        final int h = y + 68;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.SETTINGS, new Rect(8, h - 64, 160, 9));
        parts.put(Part.TILE_WIFI, new Rect(4, h - 35, 72, 31));
        parts.put(Part.TILE_AIRPLANE, new Rect(78, h - 35, 72, 31));
        parts.put(Part.TILE_HOTSPOT, new Rect(152, h - 35, 70, 31));
        return new Geometry(Look.TEN, w, h, rows, parts, List.of());
    }

    private static Geometry eleven(final int n, final int opened, final boolean keying) {
        final int w = 213;
        final List<Row> rows = new ArrayList<>();
        int y = 29;
        for (int i = 0; i < n; i++) {
            if (i == opened && keying) {
                rows.add(new Row(new Rect(5, y, w - 10, 82), Rect.NONE, Rect.NONE, new Rect(32, y + 38, w - 44, 14),
                        new Rect(32, y + 60, 68, 16), new Rect(104, y + 60, w - 116, 16), Rect.NONE));
                y += 85;
            } else if (i == opened) {
                rows.add(new Row(new Rect(5, y, w - 10, 63), new Rect(w - 80, y + 42, 68, 16),
                        new Rect(32, y + 29, 140, BOX), Rect.NONE, Rect.NONE, Rect.NONE, Rect.NONE));
                y += 66;
            } else {
                rows.add(Row.plain(new Rect(5, y, w - 10, 27)));
                y += 30;
            }
        }
        y += empty(n, 20);
        final int h = y + 6 + 27;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.RADIO, new Rect(w - 36, 8, 25, 12));
        parts.put(Part.SETTINGS, new Rect(9, h - 18, 110, 9));
        parts.put(Part.CLOSE, new Rect(w - 57, h - 22, 48, BUTTON_H));
        return new Geometry(Look.ELEVEN, w, h, rows, parts, List.of(h - 27));
    }

    private static Geometry gnome2(final int n) {
        final int w = 213;
        final List<Row> rows = new ArrayList<>();
        int y = 14;
        for (int i = 0; i < n; i++) {
            rows.add(Row.plain(new Rect(1, y, w - 2, 15)));
            y += 15;
        }
        y += empty(n, 15);
        final int rule = y + 1;
        y += 3;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.HIDDEN, new Rect(1, y, w - 2, 15));
        parts.put(Part.CREATE, new Rect(1, y + 15, w - 2, 15));
        final int rule2 = y + 31;
        parts.put(Part.VPN, new Rect(1, y + 33, w - 2, 15));
        return new Geometry(Look.GNOME2, w, y + 50, rows, parts, List.of(rule, rule2));
    }

    private static Geometry gnome3(final int n) {
        final int w = 253;
        final int h = 193;
        final List<Row> rows = new ArrayList<>();
        for (int i = 0; i < Math.min(n, 4); i++) {
            rows.add(Row.plain(new Rect(12, 41 + i * 28, w - 24, 27)));
        }
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.CLOSE, new Rect(0, h - 29, w / 2, 29));
        parts.put(Part.CONNECT, new Rect(w / 2 + 1, h - 29, w - w / 2 - 1, 29));
        return new Geometry(Look.GNOME3, w, h, rows, parts, List.of(h - 30));
    }

    private static Geometry kde4(final int n, final int opened) {
        final int w = 280;
        final int h = 153;
        final List<Row> rows = new ArrayList<>();
        for (int i = 0; i < Math.min(n, 5); i++) {
            final int y = 21 + i * 23;
            final Rect bounds = new Rect(124, y, w - 131, 21);
            rows.add(i == opened ? new Row(bounds, new Rect(w - 69, y + 4, 42, 13), Rect.NONE, Rect.NONE, Rect.NONE,
                    Rect.NONE, Rect.NONE) : Row.plain(bounds));
        }
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.RADIO, new Rect(8, h - 19, 100, BOX));
        parts.put(Part.SETTINGS, new Rect(w - 110, h - 19, 102, BOX));
        return new Geometry(Look.KDE4, w, h, rows, parts, List.of());
    }

    private static Geometry plasma(final int n, final int opened, final boolean keying) {
        final int w = 220;
        final List<Row> rows = new ArrayList<>();
        int y = 28;
        for (int i = 0; i < n; i++) {
            if (i == opened && keying) {
                rows.add(new Row(new Rect(4, y, w - 8, 52), new Rect(w - 61, y + 7, 52, 16), Rect.NONE,
                        new Rect(32, y + 29, w - 59, 16), Rect.NONE, Rect.NONE, new Rect(w - 23, y + 32, 10, 10)));
                y += 55;
            } else if (i == opened) {
                rows.add(new Row(new Rect(4, y, w - 8, 29), new Rect(w - 61, y + 7, 52, 16), Rect.NONE, Rect.NONE,
                        Rect.NONE, Rect.NONE, Rect.NONE));
                y += 32;
            } else {
                rows.add(Row.plain(new Rect(4, y, w - 8, 29)));
                y += 32;
            }
        }
        y += empty(n, 20);
        final int h = y + 24;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.SEARCH, new Rect(7, 7, w - 47, 14));
        parts.put(Part.RADIO, new Rect(w - 33, 9, 24, 10));
        parts.put(Part.SETTINGS, new Rect(8, h - 16, w - 16, 9));
        return new Geometry(Look.PLASMA, w, h, rows, parts, List.of(h - 22));
    }

    private static Geometry cinnamon(final int n) {
        final int w = 200;
        final List<Row> rows = new ArrayList<>();
        int y = 38;
        for (int i = 0; i < n; i++) {
            rows.add(Row.plain(new Rect(3, y, w - 6, 19)));
            y += 19;
        }
        y += empty(n, 19);
        final int h = y + 46;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.RADIO, new Rect(w - 35, 8, 26, 11));
        parts.put(Part.SETTINGS, new Rect(8, h - 35, 120, 9));
        parts.put(Part.SETTINGS_ALSO, new Rect(8, h - 19, 120, 9));
        return new Geometry(Look.CINNAMON, w, h, rows, parts, List.of(h - 43));
    }

    private static Geometry airport() {
        final int w = 240;
        final int h = 105;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.RADIO, new Rect(w - 110, 17, 102, 12));
        parts.put(Part.CHOOSER, new Rect(40, 50, w - 48, 13));
        return new Geometry(Look.AIRPORT_CLASSIC, w, h, List.of(), parts, List.of(11));
    }

    private static Geometry menuExtra(final int n) {
        final int w = 170;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        final List<Integer> rules = new ArrayList<>();
        // "AirPort: On" stands first, read only, then the switch.
        parts.put(Part.RADIO, new Rect(1, 14, w - 2, 12));
        rules.add(28);
        final List<Row> rows = new ArrayList<>();
        int y = 31;
        for (int i = 0; i < n; i++) {
            rows.add(Row.plain(new Rect(1, y, w - 2, 12)));
            y += 12;
        }
        rules.add(y + 2);
        parts.put(Part.HIDDEN, new Rect(1, y + 5, w - 2, 12));
        parts.put(Part.CREATE, new Rect(1, y + 17, w - 2, 12));
        rules.add(y + 31);
        parts.put(Part.SETTINGS, new Rect(1, y + 34, w - 2, 12));
        return new Geometry(Look.MENU_EXTRA, w, y + 48, rows, parts, rules);
    }

    private static Geometry quinceOs(final int n) {
        final int w = 170;
        final Map<Part, Rect> parts = new EnumMap<>(Part.class);
        parts.put(Part.RADIO, new Rect(w - 27, 3, 20, 9));
        final List<Row> rows = new ArrayList<>();
        int y = 29;
        for (int i = 0; i < n; i++) {
            rows.add(Row.plain(new Rect(1, y, w - 2, 12)));
            y += 12;
        }
        final List<Integer> rules = List.of(15, y + 2);
        parts.put(Part.HIDDEN, new Rect(1, y + 5, w - 2, 12));
        parts.put(Part.SETTINGS, new Rect(1, y + 17, w - 2, 12));
        return new Geometry(Look.QUINCEOS, w, y + 31, rows, parts, rules);
    }

    /* The room a list keeps, with no network to list, for the line that says so. */
    private static int empty(final int networks, final int line) {
        return networks == 0 ? line : 0;
    }

    /* A dialog's button, standing over its foot at {@code x}. */
    private static Rect button(final int x, final int height) {
        return new Rect(x, height - 22, 56, BUTTON_H);
    }

    private static void box(final GuiLayout l, final String name, final Rect r) {
        if (r.present()) {
            l.box(name, r.x(), r.y(), r.w(), r.h());
        }
    }
}
