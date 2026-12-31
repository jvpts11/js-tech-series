/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellRunPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.files.SshFiles;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.MachineTerminal;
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
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * One line typed in a terminal window, from the keyboard to every glass showing that window. It runs at the window's
 * own terminal: its folder, what stands in front of it and its session on another machine are its own, and what comes
 * of it is written on that terminal's glass and sent to everybody who has the window in front of them.
 *
 * <p>Made and used speaking for the terminal ({@link AtTerminal}).
 */
final class WindowLine {

    private final DesktopShellRunPayload payload;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final IComputerTerminalHost host;
    private final ServerCliComputer computer;
    /* Whether the window is a guest's console, which its server's own terminals are no part of. */
    private final boolean asGuest;

    /* The word Megashell answers to, which greets once the session stands in it. */
    private static final String MEGASHELL = "megashell";

    WindowLine(final DesktopShellRunPayload payload, final ServerPlayer player, final ServerLevel level,
               final IComputerTerminalHost host, final boolean asGuest) {
        this.payload = payload;
        this.player = player;
        this.level = level;
        this.host = host;
        this.asGuest = asGuest;
        // Told who is typing, for the words that hand something to the player or take it from them.
        this.computer = new ServerCliComputer(host, level, player);
    }

    /** Runs the line; whether it asked the guest whose console the window is to start over. */
    boolean run() {
        final String typed = this.payload.line();
        final boolean opened = DesktopShellPayloads.WINDOW_OPENED.equals(typed)
                || DesktopShellPayloads.MEGASHELL_WINDOW.equals(typed);
        if (opened && this.shownAlready()) {
            this.showAgain();
            return false;
        }
        final boolean wipes = DesktopShellPayloads.CLEAR.equals(typed);
        final MachinePrograms running = this.computer.foreground();
        if (running != null) {
            this.toProgram(running, opened || wipes ? "" : typed);
            return false;
        }
        /* A tool is in front of the terminal: what is typed is the tool's, not the shell's. */
        final TerminalTools.Turn turn = TerminalTools.typed(this.host, this.level, opened || wipes ? "" : typed);
        if (turn != null) {
            this.answer(false, turn.keyboard().busy(), turn.ended() ? this.standing() : "", List.of(), turn.lines(),
                    turn.keyboard());
            return false;
        }
        if (wipes) {
            this.answer(true, false, this.standing(), List.of(), List.of(), TerminalKeyboard.PROMPT);
            return false;
        }
        return this.toShell(DesktopShellPayloads.WINDOW_OPENED.equals(typed) ? "" : typed);
    }

    /* Whether the terminal has something on it already: the window was open before, for somebody. */
    private boolean shownAlready() {
        final ComputerConsoleState console = this.host.console();
        if (console == null) {
            return false;
        }
        final MachineTerminal terminal = console.terminals().now();
        return !terminal.glass().isEmpty() || terminal.wiped() || terminal.foreground().running()
                || this.computer.foreground() != null;
    }

    /*
     * The window is opened again, by whoever left the desktop and came back or by somebody else at the same computer:
     * it finds the terminal as it is, what is on its glass, what stands in front of it and its prompt.
     */
    private void showAgain() {
        final MachineTerminal terminal = this.host.console().terminals().now();
        TerminalTools.heldBySetup(this.host, this.level);
        final MachinePrograms running = this.computer.foreground();
        final var held = ProgramKeyboard.heldBy(running);
        final TerminalKeyboard keyboard = held != null ? ProgramKeyboard.onDesktop(held)
                : TerminalTools.keyboardOf(this.host.console());
        PacketDistributor.sendToPlayer(this.player, new DesktopShellOutputPayload(terminal.wiped(),
                held != null || keyboard.busy(), this.standing(), terminal.glass(), "", "", this.payload.session(),
                false, false, keyboard));
    }

    /*
     * A program has the terminal: everything typed goes to it, not to the shell. What it prints, and the line typed
     * echoed back, come from the machine's own tick, to every window showing this terminal.
     */
    private void toProgram(final MachinePrograms running, final String typed) {
        final List<WireLine> wire = new ArrayList<>();
        final boolean still = DesktopShellPayloads.drainForeground(running, typed, wire);
        final var held = still ? ProgramKeyboard.heldBy(running) : null;
        this.answer(false, still, still ? "" : this.standing(), List.of(), wire,
                held == null ? TerminalKeyboard.PROMPT : ProgramKeyboard.onDesktop(held));
    }

    /* Nothing stands in front of the prompt, so the line is the shell's. */
    private boolean toShell(final String typed) {
        final List<WireLine> wire = new ArrayList<>();
        /*
         * An open ssh session runs the line on the far machine, in its own shell family; this window is
         * only the glass it is read through. Everything else, ssh itself and exit, stays here.
         */
        final SshTerminal.Session target = SshTerminal.targetOf(this.host, this.level, typed);
        final ServerCliComputer shellOn = target == null ? this.computer : target.shell(this.level);
        /*
         * Laid out to the width of the window that asked, not to a monitor's. A machine writes in
         * columns, and columns wider than the glass they are read on fold in half. A session's line runs as
         * what it reaches: a server in a rack, or a guest inside its machine.
         */
        final CliShell shell = SshTerminal.within(target,
                () -> CliCommands.shellFor(shellOn, this.payload.columns()));
        // A Megashell window asks for its shell as it opens: the session stands in Megashell, which greets.
        final boolean opensMegashell = DesktopShellPayloads.MEGASHELL_WINDOW.equals(typed);
        if (opensMegashell) {
            this.computer.enterMegashell(true);
        }
        final int before = SshProgram.inFront(target, shellOn);
        final String typedAt = SshTerminal.within(target, () -> SshTerminal.prompt(this.computer, shellOn));
        final CliShell.Response response = SshTerminal.within(target,
                () -> shell.run(opensMegashell ? MEGASHELL : typed, shellOn));
        response.lines().forEach(line -> wire.add(WireLine.of(line)));
        // A file named on the far machine is read and written there, whichever machine's glass the editor is on.
        final CliShell.HandOver handOver = this.asGuest && target == null
                ? SshFiles.inGuest(this.payload.guest(), response.handOver(), wire)
                : SshFiles.across(target, response.handOver(), wire);
        // A reboot typed into a session starts the far machine over and ends it: the prompt is this one's again.
        if (target != null) {
            DesktopShellPayloads.restartFarEnd(this.computer, target, shellOn, this.level, wire);
        }
        final String prompt = this.standing();
        final TerminalKeyboard keyboard = this.leftInFront(typed, response, target, shellOn, before, wire);
        /*
         * The command just run may have been one that starts a program at this terminal, in
         * which case the prompt does not come back with this reply.
         */
        final boolean busy = this.computer.foreground() != null || keyboard.busy();
        final List<WireLine> echo = typed.isEmpty() || opensMegashell ? List.of()
                : List.of(new WireLine(typedAt + " " + typed, CliStyle.PROMPT.id()));
        // A guest starts over without the screen it is looked at from, which is its server's.
        if (this.asGuest && (this.computer.rebootRequested() || this.computer.firmwareRebootRequested())) {
            return true;
        }
        /*
         * The reboot verbs work from a shell window on any screen this machine shows, the desktop's terminal
         * and the computer terminal's Console tab alike: the desktop (or terminal) closes and the monitor
         * either replays the POST (plain reboot) or enters the firmware setup. The machine() gate that admits
         * this payload only shows it to a desktop, a prompt or a terminal, and all three are IMonitorMenu.
         */
        if (this.player.containerMenu instanceof IMonitorMenu menu && DesktopShellPayloads.handleReboot(this.player,
                this.level, menu.screenAddress(), this.payload.hostPos(), this.computer)) {
            return false;
        }
        this.answer(response.clearScreen(), busy, prompt, echo, wire, keyboard, handOver);
        return false;
    }

    /*
     * What the line left running in front of the terminal, which says first whatever it has to say at once; the rest
     * arrives from the machine's own tick. A program a session started on the far machine is in front of this terminal
     * too, which is where it is read and answered.
     */
    private TerminalKeyboard leftInFront(final String typed, final CliShell.Response response,
                                         @Nullable final SshTerminal.Session target, final ServerCliComputer shellOn,
                                         final int before, final List<WireLine> wire) {
        final ITtyProcess tool = response.started() != null ? response.started()
                : SshProgram.startedBy(target, shellOn, before);
        if (tool != null) {
            final TerminalTools.Turn opening = TerminalTools.started(this.host, this.level, typed, tool);
            wire.addAll(opening.lines());
            return opening.keyboard();
        }
        // A setup the line began keeps the terminal as its package manager would, until it is done.
        final TerminalTools.Turn held = TerminalTools.heldBySetup(this.host, this.level);
        return held == null ? TerminalKeyboard.PROMPT : held.keyboard();
    }

    private String standing() {
        return SshTerminal.standing(this.host, this.level, this.computer).text();
    }

    private void answer(final boolean clear, final boolean busy, final String prompt, final List<WireLine> echo,
                        final List<WireLine> lines, final TerminalKeyboard keyboard) {
        this.answer(clear, busy, prompt, echo, lines, keyboard, null);
    }

    /*
     * Writes what came of the line on the terminal's glass and sends it: to whoever typed it, whose window has the
     * line on it already, and to everybody else at this computer with the line itself above it. An editor the line
     * opens is handed to whoever typed it, and the others see it as part of the window.
     */
    private void answer(final boolean clear, final boolean busy, final String prompt, final List<WireLine> echo,
                        final List<WireLine> lines, final TerminalKeyboard keyboard,
                        @Nullable final CliShell.HandOver handOver) {
        final ComputerConsoleState console = this.host.console();
        if (console != null && (clear || !echo.isEmpty() || !lines.isEmpty())) {
            console.printed(false, echo);
            console.printed(clear, lines);
        }
        PacketDistributor.sendToPlayer(this.player, new DesktopShellOutputPayload(clear, busy, prompt, lines,
                handOver == null ? "" : handOver.editor(), handOver == null ? "" : handOver.path(),
                this.payload.session(), false, false, keyboard));
        final List<WireLine> all = new ArrayList<>(echo);
        all.addAll(lines);
        final DesktopShellOutputPayload told = new DesktopShellOutputPayload(clear, busy, prompt,
                clear ? lines : all, "", "", this.payload.session(), false, false, keyboard);
        ScreenSessions.eachAtMachine(this.level, this.payload.hostPos(), (viewer, monitor) -> {
            if (viewer != this.player) {
                PacketDistributor.sendToPlayer(viewer, told);
            }
        });
    }
}
