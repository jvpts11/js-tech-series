/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.util.Loaded;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a terminal does with a line while an ssh session is open: which machine the line goes to, and what the
 * prompt says about it.
 *
 * <p>There are two terminals a player can type at, the whole screen of a monitor and a shell window on a
 * desktop, and both follow this. Held in one place because it was once written in only one of them, and a
 * session opened at the other ran every line on the machine standing in front of the player instead.
 */
public final class SshTerminal {

    private SshTerminal() {
    }

    /**
     * Where a line goes, or null for the machine the player is sitting at: the machine of the session, its server in
     * a rack, or a guest inside it.
     *
     * <p>ssh itself and the words that end a session stay at home whatever is open, or there would be no way
     * back; and a session whose far end has stopped is closed rather than followed.
     */
    @Nullable
    public static Session targetOf(final IComputerTerminalHost host, final ServerLevel level, final String line) {
        final var console = host.console();
        if (console == null || console.sshTarget() == null) {
            return null;
        }
        final String verb = line.trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        if (verb.equals("ssh") || verb.equals("exit") || verb.equals("logout")) {
            return null;
        }
        if (Loaded.blockEntity(level, BlockPos.of(console.sshTarget())) instanceof IComputerTerminalHost remote) {
            final Session session = new Session(remote, console.sshSlot(), console.sshGuest());
            if (session.alive()) {
                return session;
            }
        }
        console.setSshTarget(null);
        return null;
    }

    /** Runs {@code body} as what {@code session} reaches, or as the machine the player is at when there is none. */
    public static <T> T within(@Nullable final Session session, final Supplier<T> body) {
        return session == null ? body.get() : session.run(body);
    }

    /**
     * Where a session's lines run: a machine, its server in row {@code slot} when it is a rack (-1 for a machine of
     * its own), and inside it its guest {@code guest} (null for the machine itself).
     */
    public record Session(IComputerTerminalHost terminal, int slot, @Nullable GuestKey guest) {

        /** Runs {@code body} as the computer the session reaches: the rack addressing its server, the guest focused. */
        public <T> T run(final Supplier<T> body) {
            final Supplier<T> inside = guest == null || !(terminal instanceof IOsHost machine) ? body
                    : () -> machine.asGuest(guest, body);
            return slot >= 0 && terminal instanceof IServerHost rack ? rack.asUnit(slot, inside) : inside.get();
        }

        /** The name of the computer the session reaches, as its prompt and the session's mark show it. */
        public String hostname() {
            return run(terminal::hostname);
        }

        /** Whether what the session reaches still runs: its machine, and its guest inside it when it reaches one. */
        public boolean alive() {
            final Supplier<Boolean> check = () -> terminal.computerRunning()
                    && (guest == null || terminal instanceof IOsHost machine && VirtualHosts.runs(machine, guest));
            return slot >= 0 && terminal instanceof IServerHost rack ? rack.asUnit(slot, check) : check.get();
        }
    }

    /**
     * The prompt a terminal shows: the shell's own, and ahead of it the machine the lines are going to while a
     * session is open.
     *
     * <p>Without that the DOS families give nothing away, since their prompt is only the drive and the folder:
     * connected or not it reads the same, and the player has no way to tell the line has left the computer in
     * front of them.
     *
     * @param local   the machine the player is at, which is the one that holds the session
     * @param running the shell the line was run on, which is the far machine while a session is open
     */
    public static String prompt(final ICliComputer local, final ICliComputer running) {
        return promptLine(local, running).text();
    }

    /** The same prompt a run at a time, in the colours the shell it belongs to gives it. */
    public static CliLine promptLine(final ICliComputer local, final ICliComputer running) {
        final String connected = local.sshSession();
        return connected.isEmpty() ? running.promptLine()
                : CliLine.build().add("[" + connected + "] ", CliStyle.ACCENT).add(running.promptLine()).done();
    }
}
