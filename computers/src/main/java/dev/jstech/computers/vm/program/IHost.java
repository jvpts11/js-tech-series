/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.Text;
import java.util.List;

/**
 * Everything a running program asks of the world outside it.
 *
 * <p>This is the only door. What a program can reach is what a host answers for, and a host that
 * answers for nothing is a perfectly good one: that is what lets the whole language be run and read
 * back with no world around it, which is how it is tested. The machine a program really runs on answers
 * for a great deal more.
 */
public interface IHost {

    /** The tick the server is on. */
    long tick();

    /** How far through the day it is, in ticks. */
    long dayTime();

    /** Which day it is. */
    long day();

    /**
     * What answers a call the system declares as the world's, or null when this host does not answer it.
     *
     * <p>Asked once for each such call a program makes, when its process is made or read back, never while it runs.
     */
    default IWorldFunction bind(final MemberId id) {
        return null;
    }

    /** Whether the machine has a desktop a program can open its windows on. */
    default boolean hasDesktop() {
        return false;
    }

    /**
     * Whether the machine shows only its terminal, a screen of letters, and draws a program's windows there in text:
     * a machine with no desktop whose system still has a screen, as the Vintage systems do.
     */
    default boolean textMode() {
        return false;
    }

    /** Whether this server lets a program use components that reach outside the game; off unless turned on. */
    default boolean outsideComponents() {
        return false;
    }

    /**
     * Whether the program the machine lists under that number is still going: on this machine when {@code host} is
     * empty, or on the computer of the network it names. Asked for nothing, between slices, by a program waiting on
     * it; a host with no programs to speak of knows of none.
     */
    default boolean programRunning(final int program, final String host) {
        return false;
    }

    /**
     * Told when the runtime itself failed while running one of this host's programs.
     *
     * <p>The program has already been stopped with a message of its own; this is where the fault is
     * written down for whoever has to fix it. A host with nowhere to write it lets it go.
     *
     * @param process the name the program is listed under
     * @param line    the instruction it was on, or 0 when it was between instructions
     */
    default void fault(final String process, final int line, final RuntimeException cause) {
    }

    /**
     * Told once when one of this host's programs has ended for good: returned, exited or halted. A host that runs
     * several programs tells the others, so whatever of them waits on that program runs again.
     *
     * @param program the machine's number for the program that ended
     */
    default void programEnded(final int program) {
    }

    /**
     * Told when a program does something worth more than what it prints, such as halting on a deep call or opening
     * a window. The host decides what that is worth; a host with no world around it lets it go.
     */
    default void reached(final ProgramMilestone milestone) {
    }

    /**
     * What a program that read or wrote outside its memory, and caught nothing, dies with: the words of the system the
     * machine runs, as a segmentation fault reads on a Unix (computers/docs/design/sigma.md). A host with no system
     * says the plain words it is handed.
     */
    default Text accessViolation(final Text plain) {
        return plain;
    }

    /**
     * Told when a program here waits on its network, for an Operation to settle or for its event log: a machine then
     * hands it what happens there. A host with no network has nothing to hand on.
     */
    default void listensToNetwork() {
    }

    /**
     * Whether another program of this machine than the one numbered {@code program} has {@code port} open, for
     * connections or, with {@code datagrams}, for single messages: two programs cannot take the same port, as on any
     * real system. A host with no other programs has none taken.
     */
    default boolean portTaken(final int port, final boolean datagrams, final int program) {
        return false;
    }

    /**
     * Sends an HTTP request for the program numbered {@code program} (computers/docs/design/internet.md), whose answer
     * the machine hands it later, or why there is none. With {@code verify} off, an HTTPS server's certificate is taken
     * whoever issued it, as {@code curl -k} takes it.
     *
     * @return the request's number, which its answer comes back under; 0 for a host on no network, which sends nothing
     */
    default long sendHttp(final int program, final String method, final String url, final String body,
                          final List<String> headers, final boolean verify) {
        return 0L;
    }

    /** A host for a program that has no world around it, whose clock never moves. */
    static IHost still() {
        return new IHost() {
            @Override
            public long tick() {
                return 0;
            }

            @Override
            public long dayTime() {
                return 0;
            }

            @Override
            public long day() {
                return 0;
            }
        };
    }
}
