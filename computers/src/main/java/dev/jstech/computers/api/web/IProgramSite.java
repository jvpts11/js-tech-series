/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.web;

import dev.jstech.computers.api.machine.IComputer;
import java.util.Optional;

/**
 * The website a program keeps on the computer it is installed on, registered through
 * {@code ComputersRegisterEvent.site}. It is found at the computer's host name, or its address, by every browser of the
 * network, and is there while the computer is on with its system up. A program a player wrote that holds the port
 * answers before it does.
 */
@FunctionalInterface
public interface IProgramSite {

    /**
     * What it answers to {@code question} reaching {@code computer}, at once, on the server's thread; empty for a port
     * it does not keep, which leaves the question to whatever else is on that computer.
     */
    Optional<WebAnswer> answer(IComputer computer, WebQuestion question);
}
