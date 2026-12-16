/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookModel;
import org.junit.jupiter.api.Test;

class NotebookColoursTest {

    private static final int OPAQUE = 0xFF << 24;

    @Test
    void of_hasColoursForEveryNotebookOfTheCatalogueAndNoOther() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertTrue(NotebookColours.has(model.id()), model.id());
        }
        assertEquals(NotebookCatalogue.ALL.size(), NotebookColours.count());
    }

    @Test
    void of_paintsEveryNotebookOpaque() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final NotebookColours.Colours colours = NotebookColours.of(model);
            for (final int colour : new int[] {colours.lid(), colours.deck(), colours.key(), colours.legend(),
                    colours.bezel()}) {
                assertEquals(OPAQUE, colour & OPAQUE, model.id());
            }
        }
    }

    @Test
    void of_refusesANotebookOutsideTheCatalogue() {
        assertThrows(IllegalArgumentException.class, () -> NotebookColours.of("no_such_notebook"));
    }
}
