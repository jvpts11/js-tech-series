/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.press;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.fs.BookFile;
import org.junit.jupiter.api.Test;

class PressDocumentTest {

    @Test
    void write_readsBackTheSamePublication() {
        final PressDocument doc = PressDocument.blank().withMasthead("OVERWORLD")
                .withPage(0, PressDocument.blank().pages().getFirst().withHeadline("The network grows")
                        .withBody("Two lines\nof text"))
                .withPageAfter(0, PressDocument.Master.B)
                .toggled(PressDocument.BODY, 'i');
        assertEquals(doc, PressDocument.read(doc.write()));
    }

    @Test
    void read_takesPlainTextAsOnePage() {
        final PressDocument doc = PressDocument.read("just some words");
        assertEquals(1, doc.pages().size());
        assertEquals("just some words", doc.pages().getFirst().body());
    }

    @Test
    void withoutPage_keepsTheLastPage() {
        final PressDocument doc = PressDocument.blank();
        assertEquals(1, doc.withoutPage(0).pages().size());
    }

    @Test
    void toggled_turnsAWeightOverAndBack() {
        final PressDocument doc = PressDocument.blank();
        assertTrue(doc.toggled(PressDocument.BODY, 'u').styled(PressDocument.BODY, 'u'));
        assertFalse(doc.toggled(PressDocument.BODY, 'u').toggled(PressDocument.BODY, 'u')
                .styled(PressDocument.BODY, 'u'));
    }

    @Test
    void toBook_makesASignedBookAPageAPage() {
        final PressDocument doc = PressDocument.blank().withMasthead("QUARTERLY")
                .withPageAfter(0, PressDocument.Master.A);
        final BookFile book = doc.toBook("Steve");
        assertEquals("QUARTERLY", book.title());
        assertEquals("Steve", book.author());
        assertEquals(2, book.pages().size());
        assertTrue(book.pages().getFirst().startsWith("QUARTERLY"));
    }

    @Test
    void page_picturesTurnRound() {
        PressDocument.Page page = PressDocument.blank().pages().getFirst();
        for (int i = 0; i < PressDocument.PICTURES; i++) {
            page = page.withNextPicture();
        }
        assertEquals(PressDocument.blank().pages().getFirst().picture(), page.picture());
    }
}
