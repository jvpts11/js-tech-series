/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.guide.TextTable;
import java.util.List;

/** The small things every look of the Messenger draws: a face with its owner's mood, a room's tile, a smile in words. */
final class MessengerPaint {

    /** What is typed for a smile, and drawn as one. */
    static final String SMILE = ":)";
    /** How high a line of words stands under the last. */
    static final int LINE_H = 9;

    private static final int SMILE_W = 9;
    private static final int DOT = 6;

    private MessengerPaint() {
    }

    /** Somebody's picture, {@code side} pixels a side. */
    static void face(final PagePen pen, final MessengerLink link, final String picture, final int x, final int y,
                     final int side) {
        MessengerPictures.face(pen.graphics(), link, picture, x, y, side);
    }

    /** The same with the mark of how they are at its foot, on the ground {@code ground}. */
    static void face(final PagePen pen, final MessengerLink link, final MessengerStatePayload.Person person,
                     final int x, final int y, final int side, final int ground) {
        face(pen, link, person.picture(), x, y, side);
        mood(pen, x + side - 3, y + side - 4, person.mood(), ground);
    }

    /** The mark of how somebody is: a full dot, one with a bar, one with a clock's hands, or a ring. */
    static void mood(final PagePen pen, final int x, final int y, final Mood mood, final int ground) {
        final int colour = MessengerLook.mood(mood);
        pen.fill(x - 1, y, DOT + 2, DOT, ground);
        pen.fill(x, y - 1, DOT, DOT + 2, ground);
        pen.fill(x + 1, y, DOT - 2, DOT, colour);
        pen.fill(x, y + 1, DOT, DOT - 2, colour);
        final int light = MessengerLook.colours().light();
        switch (mood) {
            case BUSY -> pen.fill(x + 1, y + 2, DOT - 2, 2, light);
            case AWAY -> {
                pen.fill(x + 2, y + 1, 1, 3, light);
                pen.fill(x + 2, y + 3, 3, 1, light);
            }
            case OFF -> pen.fill(x + 1, y + 1, DOT - 2, DOT - 2, ground);
            default -> {
                // A full dot says enough.
            }
        }
    }

    /** A room's tile: the mark of a room on the room's own colour. */
    static void tile(final PagePen pen, final String key, final int x, final int y, final int side) {
        pen.fill(x, y, side, side, MessengerLook.room(key));
        final int light = MessengerLook.colours().light();
        if (side >= 12) {
            Draw.text(pen.graphics(), pen.font(), MessengerRoom.MARK, x + (side - 5) / 2, y + (side - 7) / 2, light);
        } else {
            pen.smallMid(MessengerRoom.MARK, x + side / 2 + 1, y + (side - 6) / 2, light);
        }
    }

    static void smile(final PagePen pen, final int x, final int y) {
        pen.glyph(MessengerLook.SMILE, x, y, MessengerLook.colours().smile());
        pen.glyph(MessengerLook.SMILE_MARKS, x, y, MessengerLook.colours().smileMarks());
    }

    /** Small words with every {@code :)} in them a smile; gives where they end. */
    static int words(final PagePen pen, final String words, final int x, final int y, final int colour) {
        int at = x;
        int from = 0;
        for (int next = words.indexOf(SMILE); next >= 0; next = words.indexOf(SMILE, from)) {
            final String before = words.substring(from, next);
            pen.small(before, at, y, colour);
            at += pen.smallW(before);
            smile(pen, at, y);
            at += SMILE_W;
            from = next + SMILE.length();
        }
        final String rest = words.substring(from);
        pen.small(rest, at, y, colour);
        return at + pen.smallW(rest);
    }

    /** How wide {@link #words} comes out. */
    static int wordsW(final PagePen pen, final String words) {
        int wide = pen.smallW(words);
        for (int at = words.indexOf(SMILE); at >= 0; at = words.indexOf(SMILE, at + 1)) {
            wide += SMILE_W - pen.smallW(SMILE);
        }
        return wide;
    }

    /** Words broken to {@code room} pixels as {@link #words} draws them. */
    static List<String> wrap(final PagePen pen, final String words, final int room) {
        return TextTable.wrap(words, room, part -> wordsW(pen, part));
    }

    /** A picture drawn whole in a box no larger than {@code w} by {@code h}; how large it came out. */
    static int[] fitted(final MessengerPictures.Drawn drawn, final int w, final int h) {
        if (drawn.width() == 0 || drawn.height() == 0) {
            return new int[] {w, h};
        }
        final double times = Math.min((double) w / drawn.width(), (double) h / drawn.height());
        return new int[] {Math.max(1, (int) (drawn.width() * times)), Math.max(1, (int) (drawn.height() * times))};
    }
}
