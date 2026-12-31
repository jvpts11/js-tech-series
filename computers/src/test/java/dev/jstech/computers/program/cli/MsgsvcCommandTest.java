/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MsgsvcCommandTest {

    private CliShell shell;
    private Fake computer;

    /* Three conversations, said at noon on the fourth day and thereabouts, the clock running with the game. */
    private static final long DAY = 24_000L;
    private static final long NOW = 3 * DAY + 6_100L;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 80);
        this.computer = new Fake();
        final MessengerBook book = this.computer.book;
        for (final String name : List.of("Dev", "Alex", "Sam")) {
            book.make(MessengerAddress.of(name), name, "", "", name);
        }
        say(MessengerLog.LOBBY, "dev", "morning everybody", 3 * DAY + 6_000L);
        say("alex|dev", "alex", "lunch?", 3 * DAY + 3_000L);
        say("alex|dev", "dev", "yes", 3 * DAY + 3_200L);
        say("dev|sam", "sam", "hi", DAY + 12_000L);
    }

    @Test
    void accounts_listsWhoIsHereWhereAndWhoWantsAPassword() {
        final MessengerBook book = this.computer.book;
        book.find("dev").befriend("sam");
        book.find("dev").mood(Mood.BUSY);
        book.sessions().sign(new MessengerSessions.Seat(new UUID(0L, 1L), "1"), "dev", "desk-main", NOW);
        book.find("alex").askPassword(true);
        book.find("sam").seen(DAY + 12_000L, "library");
        final String[] lines = this.said("msgsvc accounts").split("\n");
        assertEquals(4, lines.length);
        assertTrue(lines[1].startsWith("dev@iron.net") && lines[1].contains("Busy")
                && lines[1].endsWith("now, desk-main"), lines[1]);
        assertTrue(lines[2].startsWith("alex@iron.net") && lines[2].endsWith("password asked"), lines[2]);
        assertTrue(lines[3].contains("Not here") && lines[3].endsWith("Day 1, 18:00"), lines[3]);
    }

    @Test
    void rooms_saysWhoFindsEachAndWhoseItIs() {
        this.computer.book.makeRoom("sam", "Mine crew", "", MessengerRoom.Reach.WIDE);
        final String[] lines = this.said("msgsvc rooms").split("\n");
        assertEquals(3, lines.length);
        assertTrue(lines[1].startsWith("Everybody") && lines[1].contains("Open") && lines[1].contains("3"), lines[1]);
        assertTrue(lines[2].startsWith("Mine crew") && lines[2].contains("Wide open") && lines[2].endsWith("Sam"),
                lines[2]);
    }

    @Test
    void passwd_givesTheAccountANewPasswordAndForgetsWhereItWasSignedIn() {
        final MessengerAccount alex = this.computer.book.find("alex");
        alex.askPassword(true);
        alex.remembered().put("1/Alex", true);
        final String said = this.said("msgsvc passwd alex@iron.net torches");
        assertTrue(said.startsWith("Alex signs in with the new password"), said);
        assertEquals(MessengerAddress.lock("alex", "torches"), alex.lock());
        assertTrue(alex.remembered().isEmpty() && !alex.asksPassword());
        assertTrue(this.said("msgsvc passwd nobody torches").contains("Nobody here has the address nobody"));
        assertTrue(this.said("msgsvc passwd alex").contains("passwd ADDRESS PASSWORD"));
        assertEquals(1, this.computer.changes, "written down once");
    }

    @Test
    void list_numbersEveryConversationWithItsLinesSizeAndLastSaid() {
        final String said = this.said("msgsvc list");
        final String[] lines = said.split("\n");
        assertEquals(4, lines.length, said);
        assertTrue(lines[0].startsWith("#  CONVERSATION"), said);
        assertTrue(lines[1].startsWith("1  Everybody"), said);
        // Days count from Day 0, as the game's calendar does: noon of the fourth day is Day 3.
        assertTrue(lines[1].endsWith("Day 3, 12:00"), said);
        assertTrue(lines[2].startsWith("2  Alex, Dev"), said);
        assertTrue(lines[2].contains("      2"), said);
        assertTrue(lines[3].startsWith("3  Dev, Sam"), said);
        assertTrue(lines[3].endsWith("Day 1, 18:00"), said);
    }

    @Test
    void delete_takesTheNumberedConversationAndSaysWhatWasFreed() {
        final String said = this.said("msgsvc delete 2");
        assertTrue(said.startsWith("Deleted \"Alex, Dev\": 2 lines,"), said);
        assertTrue(said.contains("It leaves every Messenger."), said);
        assertEquals(2, this.computer.book.log().conversations().size());
        assertTrue(this.said("msgsvc delete 7").contains("No conversation 7"));
    }

    @Test
    void deleteAll_emptiesTheServiceAndCountsWhatWent() {
        final String said = this.said("msgsvc delete --all");
        assertTrue(said.startsWith("Deleted 3 conversations: 4 lines,"), said);
        assertTrue(this.computer.book.log().conversations().isEmpty());
        assertEquals("This server keeps no conversations.\n", this.said("msgsvc list"));
    }

    @Test
    void status_saysWhereTheServiceRunsAndWhatItWeighs() {
        final String said = this.said("msgsvc status");
        assertTrue(said.startsWith("Messenger Service on srv01: running"), said);
        assertTrue(said.contains("3, 4 lines"), said);
        assertTrue(said.contains("3, 0 here now"), said);
    }

    @Test
    void msgsvc_isNoCommandOffTheServiceOrOffAServer() {
        this.computer.installed.clear();
        assertTrue(this.said("msgsvc list").contains("Bad command or file name"));
        this.computer.installed.add(new ICliComputer.ProgramInfo("msgsvc", MsgsvcCommand.SERVICE));
        this.computer.server = false;
        assertTrue(this.said("msgsvc list").contains("Bad command or file name"));
    }

    @Test
    void msgsvc_alone_listsItsVerbs() {
        final String said = this.said("msgsvc");
        assertTrue(said.contains("msgsvc delete --all"), said);
        assertTrue(said.contains("msgsvc passwd ADDRESS PASSWORD"), said);
        assertTrue(said.contains("the service, its disk and its memory"), said);
    }

    private void say(final String room, final String from, final String text, final long at) {
        this.computer.book.log().add(room, from, text, at, MessengerLine.Kind.SAID, 0, false, null);
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine each : this.shell.run(line, this.computer).lines()) {
            text.append(each.text()).append('\n');
        }
        return text.toString();
    }

    /* A rack server running the Messenger Service, what it keeps in a book of its own. */
    private static final class Fake implements ICliComputer {

        private final MessengerBook book = new MessengerBook();
        private final List<ProgramInfo> installed = new ArrayList<>(
                List.of(new ProgramInfo("msgsvc", MsgsvcCommand.SERVICE)));
        private boolean server = true;
        private int changes;

        @Override
        public String name() {
            return "srv01";
        }

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public boolean hostIs(final HostScope scope) {
            return scope == HostScope.ANY || this.server && scope == HostScope.SERVER;
        }

        @Override
        public List<ProgramInfo> programs() {
            return List.copyOf(this.installed);
        }

        @Override
        public IKeptConversations keptConversations() {
            return new IKeptConversations() {
                @Override
                public MessengerBook book() {
                    return Fake.this.book;
                }

                @Override
                public String host() {
                    return "srv01";
                }

                @Override
                public boolean running() {
                    return true;
                }

                @Override
                public String domain() {
                    return "iron.net";
                }

                @Override
                public long now() {
                    return NOW;
                }

                @Override
                public long clockAt(final long at) {
                    return at;
                }

                @Override
                public void changed() {
                    Fake.this.changes++;
                }
            };
        }
    }
}
