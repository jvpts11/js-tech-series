/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.ShellViews;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellRunPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.files.SshFiles;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The payloads of a shell window on the desktop: a command line run on the machine and the output that comes back.
 */
public final class DesktopShellPayloads {

    /**
     * What the shell sends when the player asks the program in front to stop.
     *
     * <p>The value is the single character U+0003, the one a terminal has always sent for this and one no
     * keyboard puts into a line of text, so nothing a player writes can be mistaken for it. An empty
     * line means something else entirely: the shell asking whether there is more output to show.
     */
    public static final String INTERRUPT = String.valueOf((char) 0x03);

    /**
     * What a Megashell window sends as it opens, so its session stands in Megashell rather than the Command Prompt:
     * U+000E, another character no keyboard puts in a line.
     */
    public static final String MEGASHELL_WINDOW = String.valueOf((char) 0x0E);

    /* The word Megashell answers to, which greets once the session stands in it. */
    private static final String MEGASHELL = "megashell";

    private DesktopShellPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, DesktopShellRunPayload.TYPE, DesktopShellRunPayload.STREAM_CODEC,
                ComputerAccess.machine(DesktopShellRunPayload::hostPos), DesktopShellPayloads::handleDesktopShellRun);
        registrar.playToClient(DesktopShellOutputPayload.TYPE, DesktopShellOutputPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopShellPayloads::handleDesktopShellOutput));
    }

    private static void handleDesktopShellRun(final DesktopShellRunPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        final List<WireLine> wire = new ArrayList<>();
        boolean clear = false;
        boolean busy = false;
        TerminalKeyboard keyboard = TerminalKeyboard.PROMPT;
        String prompt = "C:\\>";
        /* Set when the command was one that gives the terminal to an editor. */
        CliShell.HandOver handOver = null;
        if (Hosts.at(level, payload.hostPos())
                instanceof IComputerTerminalHost host) {
            // Told who is typing, for the words that hand something to the player or take it from them.
            final var computer =
                    new ServerCliComputer(host, level, player);
            // The window's own shell: its directory is its own, and so is the reply.
            computer.useSession(payload.session());
            /*
             * A program has the terminal: everything typed goes to it, not to the shell, and what it
             * printed since the last time keeps coming until it returns.
             */
            final var running = computer.foreground();
            if (running != null) {
                busy = drainForeground(running, payload.line(), wire);
                final var held = ProgramKeyboard.heldBy(running);
                PacketDistributor.sendToPlayer(player, new DesktopShellOutputPayload(false, busy,
                        SshTerminal.prompt(computer, computer), wire, "", "", payload.session(), false, false,
                        busy && held != null ? ProgramKeyboard.onDesktop(held) : TerminalKeyboard.PROMPT));
                return;
            }
            /*
             * A tool is in front of the terminal: what is typed is the tool's, not the shell's. Sent to every
             * window rather than the one that typed, since a tool at a machine's console is in all of them.
             */
            final TerminalTools.Turn turn = TerminalTools.typed(host, level, payload.line());
            if (turn != null) {
                PacketDistributor.sendToPlayer(player, new DesktopShellOutputPayload(
                        turn.ended() ? SshTerminal.prompt(computer, computer) : "", turn.lines(), turn.keyboard()));
                return;
            }
            /*
             * A setup holds the prompt the way a running program does: the bar redraws until it is
             * done, and the one thing typed that means anything is the interrupt, which cancels it.
             */
            final var console = host.console();
            final var setup = console == null ? null : console.setup();
            if (setup != null && host instanceof IOsHost machine) {
                if (INTERRUPT.equals(payload.line())) {
                    SetupRunner.cancel(machine, level, payload.hostPos());
                    PacketDistributor.sendToPlayer(player, new DesktopShellOutputPayload(false, false,
                            SshTerminal.prompt(computer, computer),
                            wire, payload.session()));
                    return;
                }
                wire.add(new WireLine((setup.removing() ? ConsoleTexts.REMOVING : ConsoleTexts.SETTING_UP)
                        .with(setup.name(), setup.permille() / 10), CliStyle.DIM.id()));
                PacketDistributor.sendToPlayer(player, new DesktopShellOutputPayload(false, true,
                        SshTerminal.prompt(computer, computer),
                        wire, payload.session()));
                return;
            }
            /*
             * An open ssh session runs the line on the far machine, in its own shell family; this window is
             * only the glass it is read through. Everything else, ssh itself and exit, stays here.
             */
            final var target = SshTerminal.targetOf(
                    host, level, payload.line());
            final var shellOn = target == null ? computer : new ServerCliComputer(target.terminal(), level);
            /*
             * Laid out to the width of the window that asked, not to a monitor's. A machine writes in
             * columns, and columns wider than the glass they are read on fold in half. A session's line runs as
             * what it reaches: a server in a rack, or a guest inside its machine.
             */
            final var shell = SshTerminal.within(target, () -> CliCommands.shellFor(shellOn, payload.columns()));
            // A Megashell window asks for its shell as it opens: the session stands in Megashell, which greets.
            final boolean opensMegashell = MEGASHELL_WINDOW.equals(payload.line());
            if (opensMegashell) {
                computer.enterMegashell(true);
            }
            final int before = SshProgram.inFront(target, shellOn);
            final var response = SshTerminal.within(target,
                    () -> shell.run(opensMegashell ? MEGASHELL : payload.line(), shellOn));
            clear = response.clearScreen();
            for (final var cliLine : response.lines()) {
                wire.add(WireLine.of(cliLine));
            }
            // A file named on the far machine is read and written there, whichever machine's glass the editor is on.
            handOver = SshFiles.across(target, response.handOver(), wire);
            // A reboot typed into a session starts the far machine over and ends it: the prompt is this one's again.
            prompt = target != null && restartFarEnd(computer, target, shellOn, level, wire)
                    ? SshTerminal.prompt(computer, computer)
                    : SshTerminal.within(target, () -> SshTerminal.prompt(computer, shellOn));
            /*
             * The command just run may have been one that starts a program at this terminal, in
             * which case the prompt does not come back with this reply.
             */
            busy = computer.foreground() != null;
            /*
             * Or one that leaves a tool running in front of it, which says first whatever it has to say at
             * once; the rest arrives from the machine's own tick. A program a session started on the far machine is
             * in front of this terminal too, which is where it is read and answered.
             */
            final ITtyProcess tool = response.started() != null ? response.started()
                    : SshProgram.startedBy(target, shellOn, before);
            if (tool != null) {
                final TerminalTools.Turn opening = TerminalTools.started(host, level, payload.line(), tool,
                        payload.session());
                wire.addAll(opening.lines());
                keyboard = opening.keyboard();
                busy = busy || keyboard.busy();
            }
            /*
             * The reboot verbs work from a shell window on any screen this machine shows, the desktop's terminal
             * and the computer terminal's Console tab alike: the desktop (or terminal) closes and the monitor
             * either replays the POST (plain reboot) or enters the firmware setup. The machine() gate that admits
             * this payload only shows it to a desktop, a prompt or a terminal, and all three are IMonitorMenu.
             */
            final IHostAddress monitorPos = ((IMonitorMenu) player.containerMenu).screenAddress();
            if (handleReboot(player, level, monitorPos, payload.hostPos(), computer)) {
                return;
            }
        }
        PacketDistributor.sendToPlayer(player, new DesktopShellOutputPayload(clear, busy, prompt, wire,
                handOver == null ? "" : handOver.editor(),
                handOver == null ? "" : handOver.path(), payload.session(), false, false, keyboard));
    }

    /**
     * Carries out a reboot the typed command asked for, from a desktop or a terminal alike: the screen closes
     * and the monitor either enters the firmware setup ({@code reboot --firmware}) or replays the POST after the
     * system has closed down. Returns whether a reboot was carried out, in which case the container is already
     * closed and the caller sends no reply. A reboot with last words is not carried out yet: it returns false, so
     * the reply holding those words goes out, and the machine reboots once they have been read.
     */
    static boolean handleReboot(final ServerPlayer player, final ServerLevel level, final IHostAddress monitorPos,
            final IHostAddress hostPos, final ServerCliComputer computer) {
        if (computer.firmwareRebootRequested()) {
            player.closeContainer();
            MonitorBlock.openFirmware(player, level, monitorPos, hostPos);
            return true;
        }
        if (!computer.rebootRequested()) {
            return false;
        }
        // A reboot with last words, such as an installer's, waits until they have been read on the glass.
        if (computer.rebootAfterWords() && Hosts.at(level, hostPos) instanceof AbstractComputerBlockEntity m) {
            m.rebootAfterWords(player, monitorPos);
            return false;
        }
        rebootNow(player, level, monitorPos, hostPos);
        return true;
    }

    /**
     * Carries out a reboot typed into the ssh session {@code session} open at {@code here}, whose line ran on
     * {@code far}: what the session reaches starts over, and the session closes with a last word in {@code wire}, its
     * other end having gone, as a real one's does. The computer the player is at is left alone. A restart into the
     * firmware setup starts the far machine over all the same; its setup is for whoever sits at its own monitor.
     *
     * @return whether the line asked for a reboot
     */
    public static boolean restartFarEnd(final ServerCliComputer here, final SshTerminal.Session session,
                                        final ServerCliComputer far, final ServerLevel level,
                                        final List<WireLine> wire) {
        if (!far.rebootRequested() && !far.firmwareRebootRequested()) {
            return false;
        }
        startOver(session, level.getGameTime());
        wire.add(new WireLine(here.sshDisconnect().message(), CliStyle.DIM.id()));
        return true;
    }

    /**
     * Restarts the machine at {@code hostPos} and takes {@code player}, who asked for it, to its closing-down, or to
     * the self-test when it has nothing to show on its way down.
     */
    public static void rebootNow(final ServerPlayer player, final ServerLevel level, final IHostAddress monitorPos,
                                 final IHostAddress hostPos) {
        /*
         * The system closes down in front of whoever is watching and the self-test follows when it has
         * finished; one with nothing to show on its way down starts over at once, and then the POST is opened
         * here instead.
         */
        if (Hosts.at(level, hostPos) instanceof IOsHost be) {
            be.restart();
            /*
             * Whoever asked for it is at a desktop or a terminal, not at a monitor session, so the machine's
             * own goodbye never reached them: the closing-down would go on behind the window they were still
             * sitting in, and nothing would move until they left and came back.
             */
            if (be.goingDown()) {
                player.closeContainer();
                MonitorBlock.openSystemDown(player, level, monitorPos, hostPos, be);
                return;
            }
        }
        player.closeContainer();
        MonitorBlock.openPost(player, level, monitorPos, hostPos);
    }

    /**
     * Answers a line typed while a program has the terminal, and says whether it still has it.
     *
     * <p>What a program prints reaches the terminal from the machine's own tick, so nothing is
     * collected here: this is only the keyboard. While a program is in front, a line typed is the
     * program's to read, and the interrupt is the one thing that means something to the terminal itself.
     * Nothing at all is a window asking where things stand, which is answered and hands the program nothing;
     * a line typed empty comes as the Enter key alone.
     */
    static boolean drainForeground(
            final MachinePrograms processes, final String typed,
            final List<WireLine> wire) {
        if (typed.isEmpty()) {
            return true;
        }
        if (!INTERRUPT.equals(typed)) {
            processes.offerInput(TerminalTools.ENTER.equals(typed) ? "" : typed);
            return true;
        }
        final int id = processes.held();
        processes.release();
        processes.stop(id);
        wire.add(new WireLine("^C",
                CliStyle.DIM.id()));
        return false;
    }

    /* Starts over what a session reaches: its machine, its server when that is a rack, or only the guest inside it. */
    private static void startOver(final SshTerminal.Session session, final long now) {
        if (!(session.terminal() instanceof IOsHost machine)) {
            return;
        }
        final GuestKey guest = session.guest();
        // Run as the machine that holds the guest, not as the guest, which cannot start itself again once it is off.
        new SshTerminal.Session(session.terminal(), session.slot(), null).run(() -> {
            if (guest == null) {
                machine.restart();
            } else if (guest.zone()) {
                restartZone(machine, guest.number());
            } else {
                restartVirtualMachine(machine, guest.number(), now);
            }
            return guest;
        });
    }

    private static void restartZone(final IOsHost machine, final int number) {
        for (final ZoneDef zone : List.copyOf(Zones.of(machine))) {
            if (zone.number() == number && Zones.act(machine, Zones.Verb.HALT, zone.name(), 0, -1).ok()) {
                Zones.act(machine, Zones.Verb.BOOT, zone.name(), 0, -1);
                return;
            }
        }
    }

    private static void restartVirtualMachine(final IOsHost machine, final int number, final long now) {
        for (final GuestVm guest : List.copyOf(VirtualHosts.guests(machine))) {
            if (guest.number() == number && VirtualHosts.stop(machine, guest.name()).ok()) {
                VirtualHosts.start(machine, guest.name(), now);
                return;
            }
        }
    }

    private static void handleDesktopShellOutput(final DesktopShellOutputPayload payload, final Player player) {
        /*
         * A computer has one console and this is what it said, so it goes to every window looking at
         * it: the terminal window and an editor's terminal panel. Each ignores it when it is not open.
         */
        ShellViews.accept(payload);
    }
}
