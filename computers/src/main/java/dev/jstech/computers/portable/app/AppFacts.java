/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * What an app made by a player says it is (computers/docs/design/wireless.md), in the {@code app.manifest} of its
 * project and of its package, one thing to a line: its title, its version, who made it, whether it is a game, what it
 * does, the colour of its icon and the drawing on it, twelve rows of twelve squares, and why it wants the camera, the
 * location or the notifications, which its device says when it asks.
 *
 * <p>Pure: no part of the game.
 *
 * @param title   its name, under its icon and in the store
 * @param version its version, as {@code 1.0.0}
 * @param maker   who made it
 * @param game    whether it is a game, which the stores list by themselves
 * @param about   what it does, in a line
 * @param colour  the colour of its icon, without its alpha
 * @param icon    its drawing: rows of {@code X} for a square drawn and anything else for one left out
 * @param reasons why it wants what it asks for, by permission
 */
public record AppFacts(String title, String version, String maker, boolean game, String about, int colour,
                       List<String> icon, Map<AppPermission, String> reasons) {

    /** The file it is written in, in a project and in a package. */
    public static final String FILE = "app.manifest";
    /** How many squares its icon's drawing is across and down. */
    public static final int ICON = 12;
    /** The longest its title, its maker and what it says of itself run. */
    public static final int MOST_TITLE = 24;
    public static final int MOST_MAKER = 32;
    public static final int MOST_ABOUT = 120;
    /** The drawing a new project starts with: a window with its bar. */
    public static final List<String> FIRST_ICON = List.of("............", ".XXXXXXXXXX.", ".X........X.",
            ".XXXXXXXXXX.", ".X........X.", ".X..XXXX..X.", ".X........X.", ".X..XXXX..X.", ".X........X.",
            ".X........X.", ".XXXXXXXXXX.", "............");
    public static final int FIRST_COLOUR = 0x3478C6;
    private static final String FIRST_VERSION = "1.0.0";
    private static final String GAME = "game";
    private static final String APP = "app";
    private static final Pattern VERSION = Pattern.compile("[0-9]{1,4}(\\.[0-9]{1,4}){1,2}");
    private static final Pattern COLOUR = Pattern.compile("#[0-9A-Fa-f]{6}");
    private static final int HEX = 16;

    public AppFacts {
        title = clip(title, MOST_TITLE);
        version = VERSION.matcher(version).matches() ? version : FIRST_VERSION;
        maker = clip(maker, MOST_MAKER);
        about = clip(about, MOST_ABOUT);
        colour &= 0xFFFFFF;
        icon = drawing(icon);
        final Map<AppPermission, String> kept = new EnumMap<>(AppPermission.class);
        reasons.forEach((permission, why) -> kept.put(permission, clip(why, MOST_ABOUT)));
        reasons = Map.copyOf(kept);
    }

    /** What a new project called {@code title} says. */
    public static AppFacts fresh(final String title, final String maker) {
        return new AppFacts(title, FIRST_VERSION, maker, false, "", FIRST_COLOUR, FIRST_ICON, Map.of());
    }

    /** What {@code written} says; a line it does not know is passed over, and one that is missing is as a new one's. */
    public static AppFacts read(final String written) {
        String title = "";
        String version = FIRST_VERSION;
        String maker = "";
        boolean game = false;
        String about = "";
        int colour = FIRST_COLOUR;
        final List<String> icon = new ArrayList<>();
        final Map<AppPermission, String> reasons = new EnumMap<>(AppPermission.class);
        for (final String raw : (written == null ? "" : written).split("\n")) {
            final int colon = raw.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            final String key = raw.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            final String value = raw.substring(colon + 1).trim();
            switch (key) {
                case "title" -> title = value;
                case "version" -> version = value;
                case "maker" -> maker = value;
                case "kind" -> game = GAME.equalsIgnoreCase(value);
                case "about" -> about = value;
                case "colour", "color" -> colour = COLOUR.matcher(value).matches()
                        ? Integer.parseInt(value.substring(1), HEX) : FIRST_COLOUR;
                case "icon" -> icon.add(value);
                default -> {
                    final AppPermission permission = AppPermission.byName(key);
                    if (permission != null) {
                        reasons.put(permission, value);
                    }
                }
            }
        }
        return new AppFacts(title, version, maker, game, about, colour, icon.isEmpty() ? FIRST_ICON : icon, reasons);
    }

    /** It as a file, which {@link #read} reads back. */
    public String write() {
        final StringBuilder out = new StringBuilder();
        out.append("title: ").append(title).append('\n');
        out.append("version: ").append(version).append('\n');
        out.append("maker: ").append(maker).append('\n');
        out.append("kind: ").append(game ? GAME : APP).append('\n');
        out.append("about: ").append(about).append('\n');
        out.append(String.format(Locale.ROOT, "colour: #%06X", colour)).append('\n');
        for (final AppPermission permission : AppPermission.values()) {
            final String why = reasons.get(permission);
            if (why != null) {
                out.append(permission.serializedName()).append(": ").append(why).append('\n');
            }
        }
        icon.forEach(row -> out.append("icon: ").append(row).append('\n'));
        return out.toString();
    }

    /** The same, made by {@code by} when it says no maker of its own. */
    public AppFacts madeBy(final String by) {
        return maker.isBlank() ? new AppFacts(title, version, by, game, about, colour, icon, reasons) : this;
    }

    /** The same, called {@code name}. */
    public AppFacts titled(final String name) {
        return new AppFacts(name, version, maker, game, about, colour, icon, reasons);
    }

    /** The name its packages go by: its title in small letters, digits and dashes. */
    public String plainName() {
        final String plain = title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return plain.isEmpty() ? APP : plain;
    }

    /* Twelve rows of twelve, whatever was drawn. */
    private static List<String> drawing(final List<String> drawn) {
        final List<String> out = new ArrayList<>(ICON);
        for (int y = 0; y < ICON; y++) {
            final String row = y < drawn.size() ? drawn.get(y) : "";
            final StringBuilder squares = new StringBuilder(ICON);
            for (int x = 0; x < ICON; x++) {
                squares.append(x < row.length() && (row.charAt(x) == 'X' || row.charAt(x) == 'x') ? 'X' : '.');
            }
            out.add(squares.toString());
        }
        return List.copyOf(out);
    }

    private static String clip(final String text, final int most) {
        final String line = (text == null ? "" : text).replace('\n', ' ').strip();
        return line.length() <= most ? line : line.substring(0, most).strip();
    }
}
