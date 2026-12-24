/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.interac;

import dev.jstech.computers.program.cli.WrittenText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * The full-screen view as it travels: the machine answers a terminal as if it had asked for a file, so what is on
 * the screen goes as the lines of one, each opening with what it is. The words in it are still to be put in a
 * language, so the terminal draws the view in its player's.
 *
 * <p>Pure: no part of the game.
 */
public final class InteracWire {

    private static final String TAB = "\t";
    private static final String GLANCE = "G";
    private static final String COUNTS = "N";
    private static final String ROW = "R";
    private static final String LINE = "P";
    private static final String MESSAGE = "M";
    private static final String ASKING = "Q";
    private static final String SET_IN = "1";

    private InteracWire() {
    }

    /** What is on that screen, as the text the terminal is sent. */
    public static String write(final InteracScreen.Data data) {
        final List<String> out = new ArrayList<>();
        for (final Text part : data.glance()) {
            out.add(line(GLANCE, WrittenText.write(part)));
        }
        out.add(line(COUNTS, String.valueOf(data.first()), String.valueOf(data.total()),
                String.valueOf(data.picked())));
        for (final InteracScreen.Row row : data.rows()) {
            out.add(line(ROW, row.id(), row.count(), WrittenText.write(row.name()), WrittenText.write(row.detail())));
        }
        for (final InteracScreen.Line one : data.aside()) {
            out.add(line(LINE, one.setIn() ? SET_IN : "", WrittenText.write(one.words()),
                    WrittenText.write(one.value())));
        }
        out.add(line(MESSAGE, WrittenText.write(data.message())));
        out.add(line(ASKING, WrittenText.write(data.asking())));
        return String.join("\n", out);
    }

    /** What is on the screen that text was sent for; a screen with nothing on it for a text that is no screen. */
    public static InteracScreen.Data read(final String content) {
        final List<Text> glance = new ArrayList<>();
        final List<InteracScreen.Row> rows = new ArrayList<>();
        final List<InteracScreen.Line> aside = new ArrayList<>();
        int first = 0;
        int total = 0;
        int picked = 0;
        Text message = Text.EMPTY;
        Text asking = Text.EMPTY;
        for (final String written : content.split("\n", -1)) {
            final String[] parts = written.split(TAB, -1);
            switch (parts[0]) {
                case GLANCE -> glance.add(text(parts, 1));
                case COUNTS -> {
                    first = number(parts, 1);
                    total = number(parts, 2);
                    picked = number(parts, 3);
                }
                case ROW -> rows.add(new InteracScreen.Row(text(parts, 3), part(parts, 2), text(parts, 4),
                        part(parts, 1)));
                case LINE -> aside.add(new InteracScreen.Line(text(parts, 2), text(parts, 3),
                        SET_IN.equals(part(parts, 1))));
                case MESSAGE -> message = text(parts, 1);
                case ASKING -> asking = text(parts, 1);
                default -> {
                    // A kind of line this terminal does not know is passed over.
                }
            }
        }
        return new InteracScreen.Data(glance, rows, first, total, picked, aside, message, asking);
    }

    private static String line(final String... parts) {
        return String.join(TAB, parts);
    }

    private static String part(final String[] parts, final int at) {
        return at < parts.length ? parts[at] : "";
    }

    private static Text text(final String[] parts, final int at) {
        return WrittenText.read(part(parts, at));
    }

    private static int number(final String[] parts, final int at) {
        try {
            return Math.max(0, Integer.parseInt(part(parts, at)));
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }
}
