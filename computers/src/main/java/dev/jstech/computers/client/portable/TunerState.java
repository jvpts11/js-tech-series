/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import net.minecraft.Util;

/**
 * Where a portable's Soundfoundry is on its player's game: the list shown, and what is open over it, the song playing,
 * its queue, where it is heard or the servers there are; and where a finger holds the song's slider.
 */
final class TunerState implements IMobileTyping {

    private Shown shown = Shown.LIST;
    private Tab tab = Tab.LIBRARY;
    private float held = NOT_HELD;
    private long overSaid;

    private static final float NOT_HELD = -1.0F;
    /* How long after its end the server has gone on to the next song, and how often it is asked, in milliseconds. */
    private static final long SETTLES = 250L;
    private static final long ASKED_AGAIN = 1_000L;

    Shown shown() {
        return shown;
    }

    void show(final Shown what) {
        shown = what;
        held = NOT_HELD;
    }

    Tab tab() {
        return tab;
    }

    void tab(final Tab to) {
        tab = to;
        shown = Shown.LIST;
    }

    /** How far along the song a finger holds its slider, or {@code playing}, how far it is, with none on it. */
    float along(final float playing) {
        return held < 0.0F ? playing : held;
    }

    /**
     * Whether the song of {@code millis} is over at {@code position} and the server is to be asked what came after
     * it, which is said once in a while and not on every look.
     */
    boolean over(final long position, final long millis) {
        final long now = Util.getMillis();
        if (millis <= 0L || position < millis + SETTLES || now - overSaid < ASKED_AGAIN) {
            return false;
        }
        overSaid = now;
        return true;
    }

    /** A finger holds the slider at {@code share} of the song, or let it go there when {@code done}. */
    void hold(final float share, final boolean done) {
        held = done ? NOT_HELD : share;
    }

    @Override
    public boolean type(final char letter) {
        return false;
    }

    @Override
    public boolean erase() {
        return false;
    }

    /** From the queue and the outputs back to the song playing, from it and the servers back to the lists. */
    @Override
    public boolean back() {
        if (shown == Shown.LIST) {
            return false;
        }
        show(shown == Shown.QUEUE || shown == Shown.OUTPUTS ? Shown.PLAYING : Shown.LIST);
        return true;
    }

    /** What it shows. */
    enum Shown {
        LIST, PLAYING, QUEUE, OUTPUTS, SERVERS
    }

    /** The lists of songs, in the order of their tabs, which is what the server knows them by. */
    enum Tab {
        LIBRARY, LIKED, ON_DEVICE
    }
}
