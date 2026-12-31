/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.PanelStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SettingsOutlineTest {

    @Test
    void all_haveWhatEverySystemLetsItsOwnerSet() {
        final List<String> missing = new ArrayList<>();
        for (final SettingsOutline outline : SettingsOutline.ALL) {
            for (final SettingsSubject subject : SettingsOutline.everywhere()) {
                if (outline.holding(subject) == null) {
                    missing.add(SettingsOutline.ALL.indexOf(outline) + " " + subject.serializedName());
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void all_nameEachEntryAndEachSubjectOnce() {
        for (final SettingsOutline outline : SettingsOutline.ALL) {
            final Set<String> ids = new HashSet<>();
            final Set<SettingsSubject> subjects = new HashSet<>();
            for (final SettingsOutline.Entry entry : outline.entries()) {
                assertTrue(ids.add(entry.id()), entry.id());
                assertTrue(!entry.parts().isEmpty(), entry.id());
                for (final SettingsOutline.Part part : entry.parts()) {
                    assertTrue(subjects.add(part.subject()), part.subject().serializedName());
                }
            }
        }
    }

    @Test
    void of_givesEveryKindOfDesktopOne() {
        for (final PanelStyle style : PanelStyle.values()) {
            assertNotNull(SettingsOutline.of("somebodys", style));
        }
    }

    @Test
    void of_tellsTwoSystemsOfOnePanelApart() {
        assertSame(SettingsOutline.FRAMES_11, SettingsOutline.of("frames_11", PanelStyle.FRAMES_11));
        assertSame(SettingsOutline.FRAMES_12, SettingsOutline.of("frames_12", PanelStyle.FRAMES_11));
        assertSame(SettingsOutline.QUINCE_X, SettingsOutline.of("quince_os_x", PanelStyle.QUINCE_X));
        assertSame(SettingsOutline.QUINCE_OS, SettingsOutline.of("quinceos_30", PanelStyle.QUINCE_X));
    }

    @Test
    void indexOf_saysWhichPartOfAnEntryASubjectIs() {
        final SettingsOutline.Entry display = SettingsOutline.FRAMES_95.holding(SettingsSubject.DISPLAY);
        assertNotNull(display);
        assertEquals("display", display.id());
        assertEquals(3, display.indexOf(SettingsSubject.DISPLAY));
        assertEquals(-1, display.indexOf(SettingsSubject.SOUND));
    }
}
