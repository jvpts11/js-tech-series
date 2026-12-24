/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import dev.jstech.core.text.Text;
import java.util.List;

/**
 * One service as the system's tools show it (computers/docs/design/internet.md): what it is, where it stands and for
 * how long, the memory its process holds, the ports it listens on and the last lines of its journal.
 *
 * @param forTicks how long it has stood where it stands, in ticks
 * @param memoryMb what its process holds, 0 while it does not run
 * @param ports    the ports its process listens on, lowest first
 * @param status   what the service says of itself, as systemd's Status line shows it (a Blazar site's sessions,
 *                 pages and requests); empty for one that says nothing
 * @param limitMb  the memory it is held to, 0 when nothing holds it
 */
public record ServiceReport(ServiceUnit unit, ServiceRun run, long forTicks, int memoryMb, List<Integer> ports,
                            List<Text> journal, Text status, int limitMb) {

    public ServiceReport {
        ports = ports == null ? List.of() : List.copyOf(ports);
        journal = journal == null ? List.of() : List.copyOf(journal);
        status = status == null ? Text.EMPTY : status;
    }

    /** What the tools ask of a service. */
    public enum Verb {
        START,
        STOP,
        RESTART,
        /** Takes it out, as {@code sc delete} does. */
        REMOVE
    }

    /** What asking for something of a service came to. */
    public enum Outcome {
        /** Done. */
        DONE,
        /** The system has no service of that name. */
        NO_SUCH,
        /** It is set to Disabled, so nothing starts it. */
        DISABLED,
        /** Its program would not start: missing, not a program, or no memory for it. */
        NOT_STARTED,
        /** The system already keeps as many services as it can. */
        FULL,
        /** The name is one of the system's own services, or of a package's. */
        TAKEN,
        /** The system has nowhere to keep services. */
        NO_SYSTEM
    }
}
