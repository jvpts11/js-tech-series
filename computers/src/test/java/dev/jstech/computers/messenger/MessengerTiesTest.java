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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MessengerTiesTest {

    private static final String HOME = "8b0c";
    private static final String FAR = "51aa";

    @Test
    void ask_waitsForTheOtherAndTwoWhoAskEachOtherAreFriends() {
        final MessengerTies.Side kai = here("kai");
        final MessengerTies.Side mira = here("mira");
        MessengerTies.ask(kai, mira, " hello ", 5L);
        assertEquals(Tie.ASKED, kai.account().tieWith("mira"));
        assertEquals(Tie.ASKS, mira.account().tieWith("kai"));
        assertEquals("hello", mira.account().asks().get("kai"));
        MessengerTies.ask(mira, kai, "", 6L);
        assertEquals(Tie.FRIENDS, kai.account().tieWith("mira"));
        assertEquals(Tie.FRIENDS, mira.account().tieWith("kai"));
    }

    @Test
    void accept_isOfAnAskAndRefuseLetsTheOtherAskAgain() {
        final MessengerTies.Side kai = here("kai");
        final MessengerTies.Side mira = here("mira");
        MessengerTies.accept(kai, mira);
        assertEquals(Tie.NONE, kai.account().tieWith("mira"), "nobody asked");
        MessengerTies.ask(mira, kai, "", 1L);
        MessengerTies.refuse(kai, mira);
        assertEquals(Tie.NONE, mira.account().tieWith("kai"));
        MessengerTies.ask(mira, kai, "", 2L);
        assertEquals(Tie.ASKS, kai.account().tieWith("mira"));
    }

    @Test
    void block_isQuiet() {
        final MessengerTies.Side kai = here("kai");
        final MessengerTies.Side eve = here("eve");
        MessengerTies.ask(kai, eve, "", 1L);
        MessengerTies.accept(eve, kai);
        MessengerTies.block(kai, eve);
        assertEquals(Tie.BLOCKED, kai.account().tieWith("eve"));
        assertEquals(Tie.FRIENDS, eve.account().tieWith("kai"), "to them nothing changed");
        MessengerTies.ask(eve, kai, "please", 2L);
        assertFalse(kai.account().asks().containsKey("eve"), "and an ask of theirs is not heard");
        MessengerTies.unblock(kai, eve);
        assertEquals(Tie.NONE, kai.account().tieWith("eve"));
        assertEquals(Tie.NONE, eve.account().tieWith("kai"));
    }

    @Test
    void ask_betweenTwoNetworksNamesEachWithWhereItLives() {
        final MessengerAccount kai = new MessengerAccount("kai", "Kai", "");
        final MessengerAccount rosa = new MessengerAccount("rosa", "Rosa", "");
        final MessengerTies.Side one = new MessengerTies.Side(kai, MessengerAddress.at("kai", HOME));
        final MessengerTies.Side other = new MessengerTies.Side(rosa, MessengerAddress.at("rosa", FAR));
        MessengerTies.ask(one, other, "", 1L);
        MessengerTies.accept(other, one);
        assertEquals(Set.of("rosa@51aa"), kai.friends());
        assertEquals(Set.of("kai@8b0c"), rosa.friends());
        assertTrue(MessengerAddress.far("rosa@51aa"));
        assertEquals("rosa", MessengerAddress.bare("rosa@51aa"));
        assertEquals(FAR, MessengerAddress.homeOf("rosa@51aa"));
    }

    @Test
    void of_makesAnAddressOfAnyName() {
        assertEquals("some_player", MessengerAddress.of("Some_Player"));
        assertEquals("jo_o", MessengerAddress.of("Jo o"));
        assertTrue(MessengerAddress.valid(MessengerAddress.of("..Dev")));
        assertFalse(MessengerAddress.valid("a@b"));
        assertEquals("", MessengerAddress.lock("kai", ""), "no password is no lock");
    }

    @Test
    void sessions_countWhoWasHeardOfLatelyAndRememberWhoSignedIn() {
        final MessengerSessions sessions = new MessengerSessions();
        final MessengerSessions.Seat desk = new MessengerSessions.Seat(new UUID(0L, 1L), "desk");
        final MessengerSessions.Seat phone = new MessengerSessions.Seat(new UUID(0L, 1L), "phone");
        sessions.sign(desk, "kai", "desk-main", 100L);
        sessions.sign(phone, "kai", "Nebula S10", 150L);
        assertEquals(Set.of("kai"), sessions.people(150L));
        assertEquals("Nebula S10", sessions.placeOf("kai", 150L), "where they were heard of last");
        assertEquals(MessengerSessions.BASE_RAM_MB + 2 * MessengerSessions.RAM_PER_PERSON_MB, sessions.ramMb(150L));
        final long later = 150L + MessengerSessions.IDLE_TICKS + 1L;
        assertTrue(sessions.people(later).isEmpty(), "a window gone quiet is nobody's presence");
        sessions.look(desk, List.of("#1"), later);
        assertEquals(Set.of("kai"), sessions.people(later), "and is again as soon as it speaks");
        assertTrue(sessions.watches("kai", "#1", later));
        sessions.writes(desk, "#1", later);
        assertEquals(Set.of("kai"), sessions.writers("#1", later + 20L));
        assertTrue(sessions.writers("#1", later + 100L).isEmpty());
        assertEquals(2, sessions.sendOut("kai").size());
        assertTrue(sessions.people(later).isEmpty());
        sessions.close(desk);
        assertNull(sessions.at(desk));
    }

    private static MessengerTies.Side here(final String address) {
        return new MessengerTies.Side(new MessengerAccount(address, address, ""), address);
    }
}
