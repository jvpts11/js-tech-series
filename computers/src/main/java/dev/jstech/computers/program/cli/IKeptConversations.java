/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.messenger.MessengerBook;

/**
 * What a server's Messenger Service keeps, as whoever is at that server manages it with {@code msgsvc}. What is deleted
 * here leaves every Messenger on the network at once, with no word to anybody (computers/docs/design/programs.md).
 */
public interface IKeptConversations {

    /** The service's accounts, rooms and conversations. */
    MessengerBook book();

    /** The name of the server it runs on. */
    String host();

    /** Whether it is up, rather than installed and stopped. */
    boolean running();

    /** What stands after the at sign of everybody's address here. */
    String domain();

    /** The game's time now, which everything the service keeps is dated by. */
    long now();

    /** The world's clock at the game time {@code at}, for saying when something was. */
    long clockAt(long at);

    /** Writes down what was changed in {@link #book()} and shows it to everybody with a Messenger open. */
    void changed();
}
