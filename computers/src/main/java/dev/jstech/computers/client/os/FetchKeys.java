/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.term.TermPalette;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.FetchSpin;
import dev.jstech.computers.program.cli.FetchView;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;

/**
 * fetch on the terminal: the system's logo turning in three dimensions, shaded with characters, beside who is signed
 * in and the machine's readout, as the machine handed them over (computers/docs/design/programs.md). The logo turns
 * about its upright axis and rocks a little about the level one; its sides are drawn darker than its faces. Any key
 * gives the terminal back.
 */
@TextHolder
public final class FetchKeys implements TtyEditor.IKeys {

    private final long startMs = Util.getMillis();
    @Nullable
    private FetchView.Parsed view;

    private static final TextKey ANY_KEY = TextKey.of("jsc.tty.fetch.any_key", "press any key");
    private static final TextKey READING = TextKey.of("jsc.tty.fetch.reading", "reading the machine...");
    /* A full turn every five seconds, and a rock of a fifth of a radian each way. */
    private static final double TURN_PER_SECOND = Math.PI * 2.0 / 5.0;
    private static final double ROCK = 0.2;
    private static final double ROCK_PER_SECOND = 0.9;
    /* How much darker a side is than a face. */
    private static final double SIDE_SHADE = 0.55;
    private static final int GAP = 3;

    @Override
    public String status(final TtyEditor editor) {
        return "";
    }

    /** Asks the machine for its logo and readout the moment the terminal is handed over. */
    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        editor.read(FetchView.SCREEN.substring(FetchView.SCHEME.length()),
                (content, found) -> this.view = FetchView.parse(content));
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        editor.quit();
        return true;
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        editor.quit();
        return true;
    }

    @Override
    public TextScreen screen(final TtyEditor editor, final int columns, final int rows) {
        final int ink = TextScreen.cga(TextScreen.GREY);
        final TextScreen screen = new TextScreen(columns, rows, ink, TextScreen.cga(TextScreen.BLACK));
        final FetchView.Parsed shown = this.view;
        if (shown == null || shown.logo().isEmpty()) {
            screen.put(1, 1, GameText.resolve(READING), ink);
            return screen;
        }
        final double seconds = (Util.getMillis() - startMs) / 1000.0;
        final FetchSpin.Frame frame = FetchSpin.turn(shown.logo(), seconds * TURN_PER_SECOND,
                Math.sin(seconds * ROCK_PER_SECOND) * ROCK);
        final int tall = Math.max(frame.height(), shown.fields().size() + 2);
        final int top = Math.max(0, (rows - tall - 2) / 2);
        for (int y = 0; y < frame.height(); y++) {
            for (int x = 0; x < frame.width(); x++) {
                final FetchSpin.Glyph glyph = frame.at(x, y);
                if (glyph != null) {
                    final int colour = TermPalette.colorOf(glyph.style());
                    screen.put(1 + x, top + y, String.valueOf(glyph.shade()),
                            glyph.side() ? darker(colour) : colour);
                }
            }
        }
        readout(screen, shown, 1 + frame.width() + GAP, top + Math.max(0, (frame.height() - tall) / 2) + 1);
        final String hint = GameText.resolve(ANY_KEY);
        screen.put(Math.max(0, columns - hint.length() - 1), rows - 1, hint, TextScreen.cga(TextScreen.DARK_GREY));
        return screen;
    }

    /* Who is signed in, a rule under them, and each line of the readout, its label in the logo's colour. */
    private static void readout(final TextScreen screen, final FetchView.Parsed shown, final int left, final int top) {
        final int title = TermPalette.colorOf(shown.title());
        final int label = TermPalette.colorOf(shown.label());
        final int plain = TermPalette.colorOf(CliStyle.PLAIN);
        final int at = shown.user().indexOf('@');
        if (at > 0) {
            screen.put(left, top, shown.user().substring(0, at), title);
            screen.put(left + at, top, "@", plain);
            screen.put(left + at + 1, top, shown.user().substring(at + 1), title);
        } else {
            screen.put(left, top, shown.user(), title);
        }
        screen.put(left, top + 1, "-".repeat(shown.user().length()), plain);
        int row = top + 2;
        for (final FetchView.Field field : shown.fields()) {
            final String name = Component.translatable(field.labelKey()).getString() + ":";
            screen.put(left, row, name, label);
            screen.put(left + name.length() + 1, row, field.value(), plain);
            row++;
        }
    }

    private static int darker(final int argb) {
        return FastColor.ARGB32.color(FastColor.ARGB32.alpha(argb), (int) (FastColor.ARGB32.red(argb) * SIDE_SHADE),
                (int) (FastColor.ARGB32.green(argb) * SIDE_SHADE), (int) (FastColor.ARGB32.blue(argb) * SIDE_SHADE));
    }
}
