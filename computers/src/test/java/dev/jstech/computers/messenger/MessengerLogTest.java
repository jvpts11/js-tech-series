/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MessengerLogTest {

    private MessengerLog log;

    @BeforeEach
    void setUp() {
        this.log = new MessengerLog();
    }

    @Test
    void add_keepsTheLineAndItsWeight() {
        final MessengerLine line = say(MessengerLog.LOBBY, "ada", "the smelter stalled", 10L);
        assertEquals(1, this.log.size());
        assertEquals(line.bytes(), this.log.bytes());
        assertEquals("the smelter stalled", this.log.last(MessengerLog.LOBBY, "grace").text());
    }

    @Test
    void add_cutsWordsToWhatALineHolds() {
        final MessengerLine line = say("#1", "ada", "x".repeat(MessengerLog.MOST_TEXT + 50), 1L);
        assertEquals(MessengerLog.MOST_TEXT, line.text().length());
    }

    @Test
    void add_dropsTheOldestOfItsOwnConversationAlone() {
        say("#2", "grace", "kept", 0L);
        for (int i = 0; i <= MessengerLog.MOST_IN_A_ROOM; i++) {
            say("#1", "ada", "line " + i, i);
        }
        assertEquals("line 1", this.log.room("#1", "ada", 1_000).getFirst().text(), "the oldest of a full one goes");
        assertEquals(MessengerLog.MOST_IN_A_ROOM + 1, this.log.size(), "and the other conversation keeps all of it");
    }

    @Test
    void privateRoom_isTheSameWhicheverOfThemOpensIt() {
        assertEquals(MessengerLog.privateRoom("ada", "Grace"), MessengerLog.privateRoom("grace", "ada"));
        assertTrue(MessengerLog.isPrivate(MessengerLog.privateRoom("ada", "grace")));
        assertFalse(MessengerLog.isPrivate(MessengerLog.LOBBY));
        assertEquals("grace", MessengerLog.otherIn(MessengerLog.privateRoom("ada", "grace"), "ada"));
        assertFalse(MessengerLog.between(MessengerLog.privateRoom("ada", "grace"), "eve"));
    }

    @Test
    void room_keepsAnUnheardLineFromEverybodyButItsWriter() {
        final String room = MessengerLog.privateRoom("ada", "eve");
        this.log.add(room, "eve", "are you there", 1L, MessengerLine.Kind.SAID, 0, true, null);
        assertTrue(this.log.room(room, "ada", 10).isEmpty(), "whoever keeps them out hears nothing");
        assertEquals(1, this.log.room(room, "eve", 10).size(), "and they see what they wrote");
        assertEquals(0, this.log.unread(room, "ada", 0L));
    }

    @Test
    void unread_countsWhatOthersSaidAfterTheLineReadLast() {
        final MessengerLine first = say("#1", "ada", "one", 1L);
        say("#1", "grace", "mine", 2L);
        say("#1", "ada", "two", 3L);
        this.log.add("#1", "linus", "", 4L, MessengerLine.Kind.CAME, 0, false, null);
        assertEquals(2, this.log.unread("#1", "grace", 0L), "neither one's own words nor who comes in");
        assertEquals(1, this.log.unread("#1", "grace", first.id()));
    }

    @Test
    void change_weighsAFileOnlyWhileItWaits() {
        final Parcel parcel = new Parcel("map.png", 5_000L, false, Parcel.State.HERE, 0L, 0L, "C:/kept/map.png");
        final MessengerLine line = this.log.add("ada|grace", "ada", "", 1L, MessengerLine.Kind.SENT, 0, false, parcel);
        final long with = this.log.bytes();
        this.log.change("ada|grace", line.id(), was -> was.with(was.parcel().now(Parcel.State.TAKEN)));
        assertEquals(with - 5_000L, this.log.bytes());
        assertEquals(List.of(parcel), this.log.dropped(), "its file is to be taken off the disk");
        assertTrue(this.log.dropped().isEmpty(), "and only once");
    }

    @Test
    void delete_takesTheConversationItsWeightAndItsFiles() {
        final Parcel parcel = new Parcel("map.png", 10L, true, Parcel.State.HERE, 0L, 0L, "C:/kept/map.png");
        this.log.add("#1", "ada", "", 1L, MessengerLine.Kind.SENT, 0, false, parcel);
        say("#2", "ada", "stays", 2L);
        final MessengerLog.Conversation gone = this.log.delete("#1");
        assertNotNull(gone);
        assertEquals(1, gone.lines());
        assertEquals(1, this.log.dropped().size());
        assertEquals(1, this.log.conversations().size());
        assertNull(this.log.delete("#9"));
        this.log.deleteAll();
        assertEquals(0L, this.log.bytes());
    }

    @Test
    void restore_carriesTheNumberingOn() {
        this.log.restore(
                new MessengerLine(41L, "#1", "ada", "from before", 5L, MessengerLine.Kind.SAID, 0, false, null));
        assertEquals(42L, say("#1", "ada", "and now", 6L).id());
    }

    @Test
    void sizeText_keepsTheNumberShort() {
        assertEquals("640 B", MessengerLog.sizeText(640L));
        assertEquals("12 KB", MessengerLog.sizeText(12L * 1024L));
        assertEquals("38 MB", MessengerLog.sizeText(38L * 1024L * 1024L));
        assertEquals("1.5 MB", MessengerLog.sizeText(3L * 1024L * 512L));
    }

    private MessengerLine say(final String room, final String from, final String text, final long at) {
        return this.log.add(room, from, text, at, MessengerLine.Kind.SAID, 0, false, null);
    }
}
