/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.util.Locale;

/**
 * Reads what a player types at AutodeckCAD's command line: a command word, as a drafting program's are (FILL, WALL,
 * ERASE), or its first letter for the common ones, with the points it wants as {@code x,y,z}, or {@code x,z} on the
 * layer worked on. A command given without its points asks for them ({@link IAdkCommand.Asks}), and the points then
 * come from the line or from clicks on the drawing ({@link AdkPrompt}).
 */
public final class AdkCommands {

    private AdkCommands() {
    }

    /** What a typed line asks for, the layer worked on standing for a point given with two numbers. */
    public static IAdkCommand parse(final String line, final int layer) {
        final String[] words = line.trim().split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) {
            return new IAdkCommand.Unknown("");
        }
        final String word = words[0].toUpperCase(Locale.ROOT);
        return switch (word) {
            case "BLOCK", "B" -> words.length >= 2 && point(words[1], layer) != null
                    ? at(point(words[1], layer)) : new IAdkCommand.Asks("BLOCK", 1);
            case "FILL", "F" -> fill(words, layer);
            case "WALL", "W" -> wall(words, layer);
            case "ERASE", "E" -> words.length >= 3 && point(words[1], layer) != null && point(words[2], layer) != null
                    ? new IAdkCommand.Erase(point(words[1], layer), point(words[2], layer))
                    : words.length >= 2 && "PICKED".equalsIgnoreCase(words[1]) ? new IAdkCommand.Erase(null, null)
                    : new IAdkCommand.Asks("ERASE", 2);
            case "SELECT", "SE" -> pick(words, layer);
            case "MOVE", "M", "COPY", "CO" -> shift(words, word.startsWith("C"));
            case "MIRROR", "MI" -> words.length >= 2 && ("X".equalsIgnoreCase(words[1])
                    || "Z".equalsIgnoreCase(words[1])) ? new IAdkCommand.Mirror("X".equalsIgnoreCase(words[1]))
                    : new IAdkCommand.Asks("MIRROR", 0);
            case "ROTATE", "RO" -> rotate(words);
            case "LAYER", "LA" -> words.length >= 2 && number(words[1]) != null
                    ? new IAdkCommand.Layer(number(words[1])) : new IAdkCommand.Asks("LAYER", 0);
            case "USE" -> words.length >= 2 ? new IAdkCommand.Use(line.trim().substring(words[0].length()).trim())
                    : new IAdkCommand.Asks("USE", 0);
            case "UNDO", "U" -> new IAdkCommand.Undo();
            case "BOM" -> new IAdkCommand.Bom();
            case "REQUEST", "Y" -> new IAdkCommand.Request();
            case "PROJECT", "PR" -> new IAdkCommand.Project();
            case "SAVE" -> new IAdkCommand.Save(line.trim().substring(words[0].length()).trim());
            case "EXPORT" -> new IAdkCommand.Export();
            case "ZOOM", "Z" -> new IAdkCommand.Fit();
            case "HELP", "?" -> new IAdkCommand.Help();
            default -> new IAdkCommand.Unknown(line.trim());
        };
    }

    /** A point as typed: {@code x,y,z}, or {@code x,z} on {@code layer}; null when it is not one. */
    public static int[] point(final String typed, final int layer) {
        final String[] parts = typed.split(",");
        if (parts.length != 2 && parts.length != 3) {
            return null;
        }
        final Integer[] numbers = new Integer[parts.length];
        for (int i = 0; i < parts.length; i++) {
            numbers[i] = number(parts[i]);
            if (numbers[i] == null) {
                return null;
            }
        }
        return parts.length == 3 ? new int[] {numbers[0], numbers[1], numbers[2]}
                : new int[] {numbers[0], layer, numbers[1]};
    }

    /** A whole number as typed, or null. */
    public static Integer number(final String typed) {
        try {
            return Integer.parseInt(typed.trim());
        } catch (final NumberFormatException e) {
            return null;
        }
    }

    /** What ALL or NONE picks, as typed after SELECT or at its first corner; null for any other word. */
    public static IAdkCommand pickedBy(final String word) {
        return switch (word.trim().toUpperCase(Locale.ROOT)) {
            case "ALL", "A" -> new IAdkCommand.Pick(null, null, false);
            case "NONE", "N" -> new IAdkCommand.Pick(null, null, true);
            default -> null;
        };
    }

    private static IAdkCommand pick(final String[] words, final int layer) {
        final IAdkCommand named = words.length >= 2 ? pickedBy(words[1]) : null;
        if (named != null) {
            return named;
        }
        final int[] a = words.length >= 3 ? point(words[1], layer) : null;
        final int[] b = words.length >= 3 ? point(words[2], layer) : null;
        return a != null && b != null ? new IAdkCommand.Pick(a, b, false) : new IAdkCommand.Asks("SELECT", 2);
    }

    private static IAdkCommand at(final int[] point) {
        return new IAdkCommand.Block(point[0], point[1], point[2]);
    }

    private static IAdkCommand fill(final String[] words, final int layer) {
        final boolean hollow = words[words.length - 1].equalsIgnoreCase("HOLLOW")
                || words[words.length - 1].equalsIgnoreCase("H");
        if (words.length >= 3) {
            final int[] a = point(words[1], layer);
            final int[] b = point(words[2], layer);
            if (a != null && b != null) {
                return new IAdkCommand.Fill(a, b, hollow);
            }
        }
        return new IAdkCommand.Asks(hollow ? "FILL HOLLOW" : "FILL", 2);
    }

    private static IAdkCommand wall(final String[] words, final int layer) {
        if (words.length >= 3) {
            final int[] a = point(words[1], layer);
            final int[] b = point(words[2], layer);
            final Integer tall = words.length >= 4 ? number(words[3]) : Integer.valueOf(1);
            if (a != null && b != null && tall != null) {
                return new IAdkCommand.Wall(a[0], a[2], b[0], b[2], Math.max(1, tall));
            }
        }
        return new IAdkCommand.Asks("WALL", 2);
    }

    private static IAdkCommand shift(final String[] words, final boolean copy) {
        if (words.length >= 2) {
            final int[] by = point(words[1], 0);
            if (by != null && words[1].split(",").length == 3) {
                return new IAdkCommand.Shift(by[0], by[1], by[2], copy);
            }
        }
        return new IAdkCommand.Asks(copy ? "COPY" : "MOVE", 2);
    }

    private static IAdkCommand rotate(final String[] words) {
        final Integer degrees = words.length >= 2 ? number(words[1]) : null;
        if (degrees == null || degrees % 90 != 0) {
            return new IAdkCommand.Asks("ROTATE", 0);
        }
        return new IAdkCommand.Rotate(degrees / 90);
    }
}
