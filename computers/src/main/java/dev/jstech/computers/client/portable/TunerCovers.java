/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.audio.MadeCover;
import dev.jstech.computers.client.audio.SoundfoundryCoverArt;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Song;
import java.util.UUID;

/** The covers of the songs on a portable's Soundfoundry: the album's own, or the one made of its name's colours. */
final class TunerCovers {

    /* The smallest a cover is for its initials to be written on it, and how large they are to it. */
    private static final float LETTERED = 24;
    private static final float LETTERS = 0.045F;

    private TunerCovers() {
    }

    /** Draws the cover of {@code song}, asked for by {@code device}, {@code size} pixels a side. */
    static void draw(final MobileCanvas c, final UUID device, final Song song, final float x, final float y,
                     final float size) {
        final SoundfoundryCoverArt.Cover art = SoundfoundryCoverArt.of(device, song.cover());
        if (art != null) {
            c.picture(art.texture(), art.width(), art.height(), 0, 0, art.width(), art.height(), x, y, size, size);
            return;
        }
        final MadeCover made = MadeCover.of(song.title());
        c.rect(x, y, size, size, made.dark());
        for (float k = 0; k < size; k++) {
            c.rect(x + k, y + size - k - 1, size - k, 1, made.light());
        }
        c.rect(x, y, size, size, made.shade());
        if (size >= LETTERED && !made.initials().isEmpty()) {
            final float letters = size * LETTERS;
            c.text(made.initials(), x + size * 0.06F, y + size - letters * 5, made.ink(), letters);
        }
    }
}
