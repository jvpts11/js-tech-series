/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import java.util.Map;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * The editors somebody looked away from, kept for when they look back.
 *
 * <p>A terminal editor lives on the screen that shows it, and a screen goes when the player stops looking at
 * the monitor. Walking away from a machine closes nothing on it, so an editor that was open is kept, with what
 * was typed into it and not yet written, and the next look at the same machine finds it as it was left.
 *
 * <p>It belongs to one run of the machine. A machine that has been restarted since has no editor open, and a
 * buffer of files that went with the old run would only be written somewhere that no longer exists, so an
 * editor kept from another run is dropped instead of being brought back.
 */
public final class ParkedEditors {

    private static final Map<IHostAddress, Kept> KEPT = HostMemory.ofAll();

    private ParkedEditors() {
    }

    /** Hands the game's bus what this answers, once, from the mod's client constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, ParkedEditors::leftTheWorld);
    }

    /** An editor, and the run of the machine it was open in. */
    private record Kept(long session, TtyEditor editor) {
    }

    /** Keeps the editor that was open at that machine's terminal. */
    public static void park(final IHostAddress machine, final long session, final TtyEditor editor) {
        final Kept before = KEPT.put(machine, new Kept(session, editor));
        if (before != null && before.editor() != editor) {
            before.editor().discard();
        }
    }

    /**
     * The editor that was left open at that machine, handed back once and forgotten.
     *
     * @return null when none was left, or when the machine has been restarted since it was
     */
    @Nullable
    public static TtyEditor take(final IHostAddress machine, final long session) {
        final Kept kept = KEPT.remove(machine);
        if (kept == null) {
            return null;
        }
        if (kept.session() != session) {
            kept.editor().discard();
            return null;
        }
        return kept.editor();
    }

    /** Leaving a world leaves its machines behind, and the same place in another world is another machine. */
    public static void leftTheWorld(final ClientPlayerNetworkEvent.LoggingOut event) {
        KEPT.values().forEach(kept -> kept.editor().discard());
        KEPT.clear();
    }
}
