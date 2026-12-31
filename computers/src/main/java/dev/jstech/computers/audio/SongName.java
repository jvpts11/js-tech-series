/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.audio;

/**
 * What a song is called and who plays it, as every player lists it. A recording made off a music disc has no tags of
 * its own: its file is named as the disc is, the artist and the title with a dash between, which are read apart here
 * so that no page shows the two as one.
 *
 * <p>Pure: no part of the game.
 *
 * @param title  its title
 * @param artist who plays it, empty when nobody says
 */
public record SongName(String title, String artist) {

    private static final String SPLIT = " - ";

    /** The name of a song called {@code title} by {@code artist}, read out of the title when no artist is given. */
    public static SongName of(final String title, final String artist) {
        final int split = title.indexOf(SPLIT);
        return !artist.isEmpty() || split <= 0 || split + SPLIT.length() >= title.length()
                ? new SongName(title, artist)
                : new SongName(title.substring(split + SPLIT.length()), title.substring(0, split));
    }
}
