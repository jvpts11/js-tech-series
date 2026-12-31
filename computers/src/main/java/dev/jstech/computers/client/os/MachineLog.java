/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.JournalPayload;
import dev.jstech.computers.os.journal.JournalEntry;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.neoforged.neoforge.network.PacketDistributor;

/** A computer's journal as a window reading it has it: asked for as the window opens and every so often after. */
public final class MachineLog {

    private final IHostAddress host;
    private final Runnable onNew;
    private final Every refresh = Every.startingNow(REFRESH_MS);
    /* The latest first, as both windows list them. */
    private List<JournalEntry> entries = List.of();
    private String computer = "";
    private boolean ready;

    /* How often it is asked for again while its window is drawn. */
    private static final long REFRESH_MS = 2_000L;

    /* Every one a window holds, each answered for its own computer. */
    private static final Set<MachineLog> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** The journal of the computer at {@code host}; {@code onNew} is run each time it is read anew. */
    MachineLog(final IHostAddress host, final Runnable onNew) {
        this.host = host;
        this.onNew = onNew;
        OPEN.add(this);
    }

    /** Takes the journal the server sent, into every window reading that computer's. */
    public static void accept(final JournalPayload payload) {
        for (final MachineLog log : List.copyOf(OPEN)) {
            if (log.host.equals(payload.host())) {
                log.entries = payload.entries().reversed();
                log.computer = payload.name();
                log.ready = true;
                log.onNew.run();
            }
        }
    }

    /** Its window is being drawn: it is asked for again when it is due. */
    void drawn() {
        if (!OffscreenDesktop.drawingFace() && this.refresh.due()) {
            this.ask();
        }
    }

    /** Asks for it now. */
    void ask() {
        PacketDistributor.sendToServer(new JournalPayload.Ask(this.host));
    }

    /** Its window closed. */
    void closed() {
        OPEN.remove(this);
    }

    /** Every line, the latest first. */
    List<JournalEntry> entries() {
        return this.entries;
    }

    /** What the computer is called. */
    String computer() {
        return this.computer;
    }

    /** Whether the server has answered yet. */
    boolean ready() {
        return this.ready;
    }
}
