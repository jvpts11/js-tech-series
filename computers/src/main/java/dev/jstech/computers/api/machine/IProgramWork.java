/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

/**
 * The work a program does on the computer it is installed on whether or not its window is open, registered through
 * {@code ComputersRegisterEvent.work}: a service that answers its network, an index kept up to date, a long job.
 *
 * <p>It runs on the server's thread once a tick on every computer that has the program, while that computer's system is
 * up, so a tick with nothing to do must cost next to nothing. What it keeps between ticks belongs to the computer: in
 * a file on its disk when it has to outlast the computer being switched off.
 *
 * <p>What it takes of the computer is what it says it takes. The memory counts against the computer's own, and both
 * show in its task manager under the program's name.
 */
@FunctionalInterface
public interface IProgramWork {

    /** One tick of its work on {@code computer}. */
    void tick(IComputer computer);

    /**
     * How much memory the work holds on {@code computer} now, in megabytes, beyond what the program's own entry says
     * a service of it holds.
     */
    default int memoryMb(final IComputer computer) {
        return 0;
    }
}
