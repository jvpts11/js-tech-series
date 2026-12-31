/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.remote.ShellSessions;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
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
     * back; and a session whose far end has stopped, went out of the loaded world or lets nobody in any more is
     * closed rather than followed. The line that finds it closed was typed for the other machine: the shell of the
     * one the player is at drops it and says so, rather than run a deletion meant for elsewhere.
     */
    @Nullable
    public static Session targetOf(final IComputerTerminalHost host, final ServerLevel level, final String line) {
        final ComputerConsoleState console = host.console();
        if (console == null || console.sshTarget() == null) {
            return null;
        }
        if (staysHere(line)) {
            return null;
        }
        final Session session = open(host, level);
        if (session != null) {
            return session;
        }
        console.loseSession();
        return null;
    }

    /** Whether a line runs on the machine the player is at whatever session is open: ssh and the words that end one. */
    public static boolean staysHere(final String line) {
        final String verb = line.trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        return verb.equals("ssh") || verb.equals("exit") || verb.equals("logout");
    }

    /** The session open at {@code host} while what it reaches runs and lets it in; null otherwise, nothing changed. */
    @Nullable
    public static Session open(final IComputerTerminalHost host, final ServerLevel level) {
        final Session session = reached(host, level);
        if (session == null || !session.alive()
                || !session.zoneOf(host) && (!session.letIn() || !wayStands(host, level))) {
            return null;
        }
        // The computer at the other end lists the session among its processes, so it is told who has one open.
        ShellSessions.seen(host);
        return session;
    }

    /**
     * What the session open at {@code host} reaches, whether it still runs or not; null when none is open, and when
     * nothing stands there now, as in a part of the world that is not loaded.
     */
    @Nullable
    public static Session reached(final IComputerTerminalHost host, final ServerLevel level) {
        final ComputerConsoleState console = host.console();
        if (console == null || console.sshTarget() == null) {
            return null;
        }
        final BlockPos at = BlockPos.of(console.sshTarget());
        final GuestKey guest = console.sshGuest();
        // A login into one of the machine's own zones never leaves it, wherever the machine is.
        if (guest != null && guest.zone() && host instanceof BlockEntity self && self.getBlockPos().equals(at)) {
            return new Session(host, console.sshSlot(), guest, ptyOf(host));
        }
        // The computers of a network linked from another dimension, or federated with one there, stand in that one.
        final NetworkUuid network = console.sshNetwork() != null ? console.sshNetwork() : host.networkUuid();
        final ServerLevel there = network == null ? level : DataWires.homeOf(level, network);
        return Loaded.blockEntity(there, at) instanceof IComputerTerminalHost remote
                ? new Session(remote, console.sshSlot(), guest, ptyOf(host)) : null;
    }

    /*
     * Whether the way to the computer the session at {@code host} reaches still stands: one on a federated network is
     * reached for as long as the federation is and that network lets this one call its computers.
     */
    private static boolean wayStands(final IComputerTerminalHost host, final ServerLevel level) {
        final NetworkUuid far = host.console().sshNetwork();
        final NetworkUuid own = host.networkUuid();
        return far == null || own != null && WanFederation.of(level).path(own, far, level.getGameTime())
                .filter(path -> path.allows(WanRight.CALL)).isPresent();
    }

    /** Runs {@code body} as what {@code session} reaches, or as the machine the player is at when there is none. */
    public static <T> T within(@Nullable final Session session, final Supplier<T> body) {
        return session == null ? body.get() : session.run(body);
    }

    /** The machine reached by {@code session} has a clean terminal for it: nothing of one of that number before it. */
    public static void freshAt(final Session session) {
        session.run(() -> {
            final ComputerConsoleState console = session.terminal().console();
            if (console != null && session.pty() != AtTerminal.PROMPT) {
                console.terminals().end(session.pty());
                console.locations().end(session.pty());
            }
            return null;
        });
    }

    /*
     * The number of the terminal the far machine gives a session opened at the terminal of {@code host} being spoken
     * for, as a real one gives each login a terminal of its own: the same for as long as the session is open, and
     * never the far machine's own prompt, which whoever stands at it goes on having to themselves.
     */
    private static int ptyOf(final IComputerTerminalHost host) {
        final BlockEntity block = host instanceof BlockEntity self ? self : null;
        final int made = Objects.hash(block == null ? 0L : block.getBlockPos().asLong(),
                block == null || block.getLevel() == null ? "" : block.getLevel().dimension().location(),
                host instanceof IServerHost rack ? rack.soleComputerSlot() : -1, AtTerminal.now());
        return made == AtTerminal.PROMPT || made == DesktopShellOutputPayload.EVERYWHERE ? 1 : made;
    }

    /**
     * Where a session's lines run: a machine, its server in row {@code slot} when it is a rack (-1 for a machine of
     * its own), and inside it its guest {@code guest} (null for the machine itself).
     *
     * @param pty the terminal of that machine the session is
     */
    public record Session(IComputerTerminalHost terminal, int slot, @Nullable GuestKey guest, int pty) {

        /** One that speaks for whatever terminal is being spoken for. */
        public Session(final IComputerTerminalHost terminal, final int slot, @Nullable final GuestKey guest) {
            this(terminal, slot, guest, AtTerminal.now());
        }

        /**
         * Runs {@code body} as the computer the session reaches, at its own terminal there: the rack addressing its
         * server, the guest focused.
         */
        public <T> T run(final Supplier<T> body) {
            final Supplier<T> here = () -> AtTerminal.of(pty, body);
            final Supplier<T> inside = guest == null || !(terminal instanceof IOsHost machine) ? here
                    : () -> machine.asGuest(guest, here);
            return slot >= 0 && terminal instanceof IServerHost rack ? rack.asUnit(slot, inside) : inside.get();
        }

        /**
         * The shell of the computer the session reaches, in the dimension it stands in, which may not be {@code near},
         * the one of the terminal. What it does is to be run within {@link #run}.
         */
        public ServerCliComputer shell(final ServerLevel near) {
            return AtTerminal.of(pty, () -> new ServerCliComputer(terminal, terminal instanceof BlockEntity block
                    && block.getLevel() instanceof ServerLevel own ? own : near));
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

        /** Whether what the session reaches lets the other computers of its network work on it. */
        public boolean letIn() {
            return run(() -> RemoteComputerService.letsOthersIn(terminal));
        }

        /** Whether it is a login into a zone of {@code host} itself, which no other computer has a say in. */
        boolean zoneOf(final IComputerTerminalHost host) {
            return terminal == host && guest != null && guest.zone();
        }
    }

    /**
     * The prompt at {@code host}'s terminal as it stands now: the far machine's own while a session is open, so the
     * line that opened one is answered at the prompt it landed at, and this one's as soon as it has ended.
     *
     * @param local the machine the player is at, as the terminal's own shell knows it
     */
    public static CliLine standing(final IComputerTerminalHost host, final ServerLevel level,
                                   final ICliComputer local) {
        final Session session = open(host, level);
        return session == null ? promptLine(local, local)
                : session.run(() -> promptLine(local, session.shell(level)));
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
