/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** What is typed into a portable's notes and into its wallet's send, and what becomes of it when either is left. */
class MobileFormsTest {

    /* One of the wallet's notes for a send that did not go: any but nothing to say. */
    private static final int REFUSED = 3;

    @Test
    void closeNote_ofANoteLeftWithNoWords_deletesIt() {
        final MobileAppState apps = new MobileAppState();
        apps.openNote(7, "Ore", "iron");
        while (!apps.noteText().isEmpty()) {
            apps.erase();
        }

        apps.closeNote();

        final MobileAppState.NoteDraft draft = apps.takeUnsaved();
        assertNotNull(draft, "what the player did to it is sent");
        assertEquals(7, draft.number());
        assertTrue(draft.empty(), "as a note with nothing in it, which is deleted");
    }

    @Test
    void draftIfChanged_whileItHasNoWords_sendsNothing() {
        final MobileAppState apps = new MobileAppState();
        apps.openNote(7, "A", "");
        apps.erase();

        assertNull(apps.draftIfChanged(), "the note may yet be written again: it goes only as it is closed");
    }

    @Test
    void closeNote_ofANewNoteNeverWrittenTo_leavesNothing() {
        final MobileAppState apps = new MobileAppState();
        apps.newNote();
        apps.type('a');
        apps.erase();

        apps.closeNote();

        assertNull(apps.takeUnsaved());
    }

    @Test
    void closeNote_ofAChangedNote_keepsItsWords() {
        final MobileAppState apps = new MobileAppState();
        apps.openNote(7, "Ore", "iron");
        apps.type('s');

        apps.closeNote();

        final MobileAppState.NoteDraft draft = apps.takeUnsaved();
        assertNotNull(draft);
        assertFalse(draft.empty());
        assertEquals("Ore", draft.title());
        assertEquals("irons", draft.text());
    }

    @Test
    void draftIfChanged_ofANewNote_isSentOnceAndThenUnderItsNumber() {
        final MobileAppState apps = new MobileAppState();
        apps.newNote();
        apps.type('i');

        final MobileAppState.NoteDraft first = apps.draftIfChanged();
        assertNotNull(first, "a new note is kept from its first words");
        apps.noteSent();
        apps.type('r');
        assertNull(apps.draftIfChanged(), "until it has its number nothing more of it goes, or it would be two notes");
        apps.numbered(first.number(), 12);

        final MobileAppState.NoteDraft next = apps.draftIfChanged();
        assertNotNull(next);
        assertEquals(12, next.number());
        assertEquals("ir", next.title());
    }

    @Test
    void closeNote_ofANewNoteWaitingForItsNumber_isWrittenToTheSameNote() {
        final MobileAppState apps = new MobileAppState();
        apps.newNote();
        apps.type('i');
        final MobileAppState.NoteDraft first = apps.draftIfChanged();
        assertNotNull(first);
        apps.noteSent();
        apps.type('r');

        apps.closeNote();
        assertNull(apps.takeUnsaved(), "it waits for its number");
        apps.newNote();
        apps.numbered(first.number(), 12);

        final MobileAppState.NoteDraft rest = apps.takeUnsaved();
        assertNotNull(rest);
        assertEquals(12, rest.number());
        assertTrue(apps.noteNumber() < 0, "the note opened meanwhile is another one");
    }

    @Test
    void walletRefused_keepsWhatWasTypedUntilItIsPutRight() {
        final MobileAppState apps = sending();
        apps.walletRefused(REFUSED);

        assertFalse(apps.walletSending(), "it can be sent again");
        assertEquals(REFUSED, apps.walletRefusal());
        assertEquals(MobileAppState.WALLET_SEND, apps.walletPage());
        assertEquals("trc1q", apps.walletTo());
        assertEquals("15", apps.walletAmount());

        apps.typeInto(MobileAppState.Field.WALLET_AMOUNT);
        apps.erase();
        assertEquals(0, apps.walletRefusal(), "typing again, the refusal is no longer said");
    }

    @Test
    void walletSent_emptiesTheFormAndGoesBackToTheFirstPage() {
        final MobileAppState apps = sending();
        assertTrue(apps.walletSending(), "a second press waits for the first one's answer");

        apps.walletSent();

        assertFalse(apps.walletSending());
        assertEquals("", apps.walletTo());
        assertEquals("", apps.walletAmount());
        assertEquals(MobileAppState.WALLET_MAIN, apps.walletPage());
    }

    @Test
    void walletSent_withThePlayerTypingElsewhere_leavesThatAlone() {
        final MobileAppState apps = sending();
        apps.typeInto(MobileAppState.Field.SEARCH);

        apps.walletSent();

        assertEquals(MobileAppState.Field.SEARCH, apps.typing());
    }

    /* A wallet with an address and an amount typed and their send asked for. */
    private static MobileAppState sending() {
        final MobileAppState apps = new MobileAppState();
        apps.walletPage(MobileAppState.WALLET_SEND);
        apps.typeInto(MobileAppState.Field.WALLET_TO);
        type(apps, "trc1q");
        apps.typeInto(MobileAppState.Field.WALLET_AMOUNT);
        type(apps, "15");
        apps.walletSend();
        return apps;
    }

    private static void type(final MobileAppState apps, final String words) {
        for (final char letter : words.toCharArray()) {
            apps.type(letter);
        }
    }
}
