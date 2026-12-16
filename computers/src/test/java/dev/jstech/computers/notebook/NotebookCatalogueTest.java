/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NotebookCatalogueTest {

    @Test
    void all_holdsTheEightySevenNotebooks() {
        assertEquals(87, NotebookCatalogue.ALL.size());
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
