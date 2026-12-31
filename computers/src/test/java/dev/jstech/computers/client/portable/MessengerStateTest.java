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
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.client.portable.MessengerState.Field;
import dev.jstech.computers.client.portable.MessengerState.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MessengerStateTest {

    private MessengerState at;

    @BeforeEach
    void setUp() {
        this.at = new MessengerState();
    }

    @Test
    void room_startsAFreshDraftInAnotherConversation() {
        this.at.room("alice|me");
        this.at.type('h');
        this.at.type('i');
        assertEquals("hi", this.at.words(Field.MESSAGE));
        this.at.room("bob|me");
        assertEquals("", this.at.words(Field.MESSAGE), "what was written to Alice is never sent on to Bob");
    }

    @Test
    void room_keepsTheDraftOfTheSameOne() {
        this.at.room("alice|me");
        this.at.type('h');
        this.at.room("alice|me");
        assertEquals("h", this.at.words(Field.MESSAGE));
        assertTrue(this.at.erase());
        assertEquals("", this.at.words(Field.MESSAGE));
    }

    @Test
    void back_goesFromAConversationToItsPageAndFromThatToTheFirst() {
        this.at.page(Page.ROOMS);
        this.at.room("#1");
        assertTrue(this.at.back());
        assertEquals("", this.at.room());
        assertEquals(Page.ROOMS, this.at.page());
        assertTrue(this.at.back());
        assertEquals(Page.TALKS, this.at.page());
        assertFalse(this.at.back(), "and from there the system goes home");
    }

    @Test
    void enter_isSaidOnceAndOnlyWhileSomethingIsTyped() {
        assertFalse(this.at.enter());
        this.at.typeInto(Field.PASSWORD);
        assertTrue(this.at.enter());
        assertTrue(this.at.entered());
        assertFalse(this.at.entered());
        assertFalse(this.at.type('x') && this.at.words(Field.PASSWORD).isEmpty());
    }
}
