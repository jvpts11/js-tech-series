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

class MessengerBookTest {

    private MessengerBook book;

    @BeforeEach
    void setUp() {
        this.book = new MessengerBook();
        made("kai", "Kai");
        made("mira", "Mira");
        made("otto", "Otto");
    }

    @Test
    void make_refusesAnAddressTakenOrNoneAtAll() {
        assertTrue(this.book.make("KAI", "Another", "", "", "x").isPresent(), "the case does not make it another");
        assertTrue(this.book.make("no spaces", "Somebody", "", "", "x").isPresent());
        assertTrue(this.book.make("nameless", " ", "", "", "x").isPresent());
        assertEquals(3, this.book.accounts().size());
    }

    @Test
    void make_putsEverybodyInTheRoomEverybodyIsIn() {
        assertEquals(List.of("kai", "mira", "otto"),
                List.copyOf(this.book.room(MessengerLog.LOBBY).people().keySet()));
        assertTrue(this.book.mayTalk(MessengerLog.LOBBY, "kai"));
    }

    @Test
    void admits_asksThePasswordAndOpensAnUnlockedOneForItsOwnPlayerAlone() {
        final String lock = MessengerAddress.lock("Kai@iron.net", "torches");
        this.book.find("kai").lock(lock);
        assertTrue(this.book.admits("kai", MessengerAddress.lock("kai", "torches"), "Whoever").isEmpty(),
                "the same password by the whole address and by the short one");
        assertTrue(this.book.admits("kai", MessengerAddress.lock("kai", "wrong"), "Kai").isPresent());
        assertTrue(this.book.admits("mira", "", "Mira").isEmpty());
        assertTrue(this.book.admits("mira", "", "Kai").isPresent(), "not to somebody else");
        assertTrue(this.book.admits("nobody", "", "Kai").isPresent());
    }

    @Test
    void entry_makesAnAccountOnlyWhereNoneIsAskedFor() {
        assertEquals("kai", this.book.entry("Kai").address(), "one with no password opens for its player");
        assertNull(this.book.entry("Newcomer"), "a service with accounts sends a stranger to the door");
        this.book.rules(this.book.rules().withOpen(true));
        assertEquals("newcomer", this.book.entry("Newcomer").address());
        assertEquals("Newcomer", this.book.entry("Newcomer").name());
        assertEquals(4, this.book.accounts().size(), "made once");
    }

    @Test
    void entry_givesAnotherAddressWhenTheNameIsTaken() {
        this.book.find("kai").player("Somebody");
        this.book.rules(this.book.rules().withOpen(true));
        assertEquals("kai2", this.book.entry("Kai").address());
    }

    @Test
    void invite_isTheOwnersAndOfWhoeverTheyLetInvite() {
        final MessengerRoom room = this.book.makeRoom("kai", "Mine crew", "Digging", MessengerRoom.Reach.PRIVATE);
        assertTrue(this.book.invite(room.key(), "kai", "mira", 1L).isEmpty());
        assertTrue(this.book.invite(room.key(), "mira", "otto", 2L).isPresent(), "who can only talk brings nobody");
        room.people().put("mira", MessengerRoom.Role.INVITES);
        assertTrue(this.book.invite(room.key(), "mira", "otto", 3L).isEmpty());
        assertEquals(3, room.people().size());
        assertTrue(this.book.enter(this.book.makeRoom("kai", "Another", "", MessengerRoom.Reach.PRIVATE).key(),
                "otto", 4L).isPresent(), "and nobody walks into a private one");
    }

    @Test
    void invite_quietlyLeavesOutWhoKeepsTheOtherOut() {
        this.book.find("otto").block("kai");
        final MessengerRoom room = this.book.makeRoom("kai", "Mine crew", "", MessengerRoom.Reach.PRIVATE);
        assertTrue(this.book.invite(room.key(), "kai", "otto", 1L).isEmpty(), "whoever asked is told nothing");
        assertNull(room.roleOf("otto"));
    }

    @Test
    void takeOut_passesTheRoomOnWhenItsOwnerLeaves() {
        final MessengerRoom room = this.book.makeRoom("kai", "Mine crew", "", MessengerRoom.Reach.OPEN);
        this.book.enter(room.key(), "mira", 1L);
        this.book.enter(room.key(), "otto", 2L);
        assertTrue(this.book.takeOut(room.key(), "mira", "otto", 3L).isPresent(), "only the owner takes others out");
        this.book.takeOut(room.key(), "kai", "kai", 4L);
        assertEquals(MessengerRoom.Role.OWNER, room.roleOf("mira"), "who was in it the longest");
        this.book.takeOut(room.key(), "mira", "mira", 5L);
        this.book.takeOut(room.key(), "otto", "otto", 6L);
        assertNull(this.book.room(room.key()), "an empty room is gone");
    }

    @Test
    void enter_startsWhoComesInAtWhatIsSaidFromThen() {
        final MessengerRoom room = this.book.makeRoom("kai", "Mine crew", "", MessengerRoom.Reach.OPEN);
        this.book.log().add(room.key(), "kai", "before", 1L, MessengerLine.Kind.SAID, 0, false, null);
        this.book.enter(room.key(), "mira", 2L);
        final MessengerAccount mira = this.book.find("mira");
        assertEquals(0, this.book.log().unread(room.key(), "mira", mira.readTo(room.key())));
        this.book.log().add(room.key(), "kai", "after", 3L, MessengerLine.Kind.SAID, 0, false, null);
        assertEquals(1, this.book.log().unread(room.key(), "mira", mira.readTo(room.key())));
    }

    @Test
    void talksOf_putsTheOneSpokenInLastFirstAndOtherPeoplesNowhere() {
        this.book.log().add("kai|mira", "kai", "hi", 1L, MessengerLine.Kind.SAID, 0, false, null);
        this.book.log().add("mira|otto", "mira", "not kai's", 2L, MessengerLine.Kind.SAID, 0, false, null);
        this.book.log().add(MessengerLog.LOBBY, "otto", "all", 3L, MessengerLine.Kind.SAID, 0, false, null);
        assertEquals(List.of(MessengerLog.LOBBY, "kai|mira"), this.book.talksOf(this.book.find("kai")));
    }

    @Test
    void deleteAccount_takesItOffEverybodysListAndOutOfEveryRoom() {
        final MessengerRoom room = this.book.makeRoom("kai", "Mine crew", "", MessengerRoom.Reach.OPEN);
        this.book.enter(room.key(), "mira", 1L);
        this.book.find("mira").befriend("kai");
        this.book.deleteAccount("kai");
        assertNull(this.book.find("kai"));
        assertFalse(this.book.find("mira").friends().contains("kai"));
        assertEquals(MessengerRoom.Role.OWNER, room.roleOf("mira"));
    }

    @Test
    void show_keepsADrawingOnceAndOnlyWhileSomebodyShowsIt() {
        this.book.show(this.book.find("kai"), "", "JSPIX1\na picture");
        this.book.show(this.book.find("mira"), "", "JSPIX1\na picture");
        assertEquals(1, this.book.drawings().size());
        assertTrue(this.book.find("kai").picture().startsWith(MessengerBook.DRAWING));
        this.book.show(this.book.find("kai"), "", MessengerBook.ITEM + "minecraft:diamond");
        assertEquals(1, this.book.drawings().size());
        this.book.show(this.book.find("mira"), "Mi", MessengerBook.SKIN + "Mira");
        assertTrue(this.book.drawings().isEmpty());
        assertEquals("Mi", this.book.find("mira").name());
    }

    @Test
    void carryOver_makesAnAccountForWhoeverSpokeAndFriendsOfWhoeverTalkedAlone() {
        final MessengerBook old = new MessengerBook();
        old.log().restore(new MessengerLine(1L, MessengerLog.LOBBY, "ada", "hello all", 1L, MessengerLine.Kind.SAID, 0,
                false, null));
        old.log().restore(new MessengerLine(2L, "ada|grace", "grace", "hello you", 2L, MessengerLine.Kind.SAID, 0,
                false, null));
        old.carryOver(List.of("Ada", "Grace"));
        final MessengerAccount ada = old.find("ada");
        assertNotNull(ada);
        assertEquals("Ada", ada.name());
        assertEquals(Tie.FRIENDS, ada.tieWith("grace"));
        assertEquals(0, old.log().unread("ada|grace", "ada", ada.readTo("ada|grace")), "all of it was read before");
        assertEquals("linus", old.entry("Linus").address(), "and whoever opens it later finds theirs made");
        assertEquals("Ada, Grace", old.nameOf("ada|grace"));
    }

    @Test
    void clear_leavesAServiceAsNew() {
        this.book.makeRoom("kai", "Mine crew", "", MessengerRoom.Reach.OPEN);
        this.book.clear();
        assertTrue(this.book.accounts().isEmpty());
        assertEquals(1, this.book.rooms().size());
        assertEquals(0L, this.book.bytes());
        assertFalse(this.book.carriedOver());
    }

    private void made(final String address, final String name) {
        assertTrue(this.book.make(address, name, "", "", name).isEmpty());
    }
}
