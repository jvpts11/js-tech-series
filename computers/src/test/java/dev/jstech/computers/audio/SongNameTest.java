/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SongNameTest {

    @Test
    void of_aRecordingNamedAsItsDisc_readsTheArtistOutOfTheTitle() {
        assertEquals(new SongName("11", "C418"), SongName.of("C418 - 11", ""));
    }

    @Test
    void of_aSongWithItsArtist_keepsTheTitleWhole() {
        assertEquals(new SongName("Night - Day", "Overworld Ensemble"),
                SongName.of("Night - Day", "Overworld Ensemble"));
    }

    @Test
    void of_aTitleWithNothingOnOneSide_isLeftAsItIs() {
        assertEquals(new SongName("Pigstep", ""), SongName.of("Pigstep", ""));
        assertEquals(new SongName(" - 11", ""), SongName.of(" - 11", ""));
        assertEquals(new SongName("C418 - ", ""), SongName.of("C418 - ", ""));
    }
}
