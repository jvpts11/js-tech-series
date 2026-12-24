/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NotebookCatalogueTest {

    /* The Chromobooks, three of the Standard, three of the Advanced and two of the Exa. */
    private static final List<String> CHROMOBOOKS = List.of("doodle_chromobook_pixel", "pakard_chromobook_11",
            "tokiba_chromobook_2", "doodle_pixelbook", "dwell_chromobook_3100", "legendo_flex_5_chromobook",
            "doodle_pixelbook_exa", "pakard_chromobook_exa_14");

    @Test
    void all_holdsTheNinetyFiveNotebooks() {
        assertEquals(95, NotebookCatalogue.ALL.size());
    }

    @Test
    void chromobooks_comeInTheirThreeErasWithEverythingSoldered() {
        final List<Era> eras = CHROMOBOOKS.stream().map(id -> NotebookCatalogue.byId(id).orElseThrow().era()).toList();
        assertEquals(List.of(HardwareEra.STANDARD, HardwareEra.STANDARD, HardwareEra.STANDARD, HardwareEra.ADVANCED,
                HardwareEra.ADVANCED, HardwareEra.ADVANCED, HardwareEra.EXA, HardwareEra.EXA), eras);
        for (final String id : CHROMOBOOKS) {
            final NotebookModel model = NotebookCatalogue.byId(id).orElseThrow();
            assertTrue(model.memory().soldered() && !model.storageSwaps(), id);
            assertFalse(model.graphics().discrete(), id);
        }
    }

    @Test
    void all_namesEachNotebookOnce() {
        final Set<String> ids = new HashSet<>();
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertTrue(ids.add(model.id()), "named twice: " + model.id());
        }
    }

    @Test
    void byId_findsEveryNotebookAndNoOther() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertEquals(model, NotebookCatalogue.byId(model.id()).orElseThrow());
        }
        assertTrue(NotebookCatalogue.byId("no_such_notebook").isEmpty());
    }

    @Test
    void every_notebookWithABatteryLastsSomeHours() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            if (!model.mainsOnly()) {
                assertTrue(model.batteryWh() > 0 && model.lifeHours() > 0, model.id());
            }
        }
    }

    @Test
    void every_notebookSwapsMemoryOrSoldersIt() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertTrue(model.memory().soldered() == (model.memory().seats() == 0), model.id());
        }
    }
}
