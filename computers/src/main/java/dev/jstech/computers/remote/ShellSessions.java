/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * The computers with an ssh session open on another, so that the one they reach can list each session's own sshd among
 * its processes, as a real one does. A session belongs to the terminal it was opened at, which keeps it; this only
 * remembers where to look, and forgets a computer once none of its terminals has one.
 */
public final class ShellSessions {

    /* The row of a computer that is no rack's server. */
    private static final int NO_ROW = -1;
    private static final Set<IComputerTerminalHost> NEAR = Collections.newSetFromMap(new WeakHashMap<>());

    private ShellSessions() {
    }

    /**
     * Where a session was opened.
     *
     * @param host     the computer
     * @param terminal the number of its terminal
     */
    public record Near(IComputerTerminalHost host, int terminal) {

        /** Cuts the session off, as the far end of it does when its sshd is ended. */
        public void cut() {
            final ComputerConsoleState console = this.host.console();
            if (console != null) {
                AtTerminal.run(this.terminal, console::loseSession);
            }
        }
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> NEAR.clear());
    }

    /** Remembers that the computer {@code near} has a session open. */
    public static void seen(final IComputerTerminalHost near) {
        NEAR.add(near);
    }

    /** The terminals with a session open on {@code machine} itself: not on another server of its rack, nor a guest. */
    public static List<Near> on(final IOsHost machine) {
        if (NEAR.isEmpty() || machine.block() == null || machine.guestRoot() != null) {
            return List.of();
        }
        final int row = machine.asItself(() -> machine.block() instanceof IServerHost rack ? rack.soleComputerSlot()
                : NO_ROW);
        final List<Near> out = new ArrayList<>();
        for (final IComputerTerminalHost near : List.copyOf(NEAR)) {
            final ComputerConsoleState console = near.console();
            if (console == null || !console.terminals().anyFar()) {
                NEAR.remove(near);
                continue;
            }
            // Looked up where the session was opened, since the computers of one network may stand in two dimensions.
            if (!(near instanceof BlockEntity self) || !(self.getLevel() instanceof ServerLevel level)) {
                continue;
            }
            for (final int terminal : console.terminals().numbers()) {
                final SshTerminal.Session session =
                        AtTerminal.of(terminal, () -> SshTerminal.reached(near, level));
                if (session != null && session.guest() == null && session.slot() == row
                        && (Object) session.terminal() == machine.block()) {
                    out.add(new Near(near, terminal));
                }
            }
        }
        return out;
    }
}
