/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.api.machine.CommandAnswer;
import dev.jstech.computers.api.machine.IPrompt;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * The window of a machine's prompt a mod's program types at (computers/docs/design/api.md): the same shell a terminal
 * window on its desktop has, in a session of its own, handing a line to whatever stands in front of the prompt as
 * every terminal of the machine does.
 */
@TextHolder
public final class ProgramPrompt implements IPrompt {

    private final IOsHost host;
    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    private final int window;
    @Nullable
    private final ServerPlayer player;

    private static final TextKey NEEDS_GLASS = TextKey.of("jsc.cli.program_prompt.needs_glass",
            "this takes a terminal of its own: run it from a terminal window");

    public ProgramPrompt(final IOsHost host, final IComputerTerminalHost terminal, final ServerLevel level,
                         final ResourceLocation owner, @Nullable final ServerPlayer player) {
        this.host = host;
        this.terminal = terminal;
        this.level = level;
        /*
         * A desktop's terminal windows count their sessions up from one and zero is the machine's own prompt, so a
         * program's is below zero, the same one each time its program asks.
         */
        this.window = -1 - (owner.hashCode() & Integer.MAX_VALUE >> 1);
        this.player = player;
    }

    @Override
    public CliLine prompt() {
        return host.asItself(() -> shell().promptLine());
    }

    @Override
    public CommandAnswer type(final String line) {
        final ComputerConsoleState console = host.console();
        if (console == null || !host.isRunning() || !host.hasOs()) {
            return new CommandAnswer(List.of(new CliLine(CliTexts.NO_SYSTEM.text(), CliStyle.ERROR)), true, false);
        }
        return asPlayer(() -> host.asItself(() -> typed(console, line)));
    }

    @Override
    public boolean busy() {
        final ComputerConsoleState console = host.console();
        return console != null && host.asItself(() -> console.foreground().running() || console.setup() != null
                || shell().foreground() != null);
    }

    @Override
    public boolean asking() {
        final ComputerConsoleState console = host.console();
        return console != null && host.asItself(() -> TerminalTools.keyboardOf(console).asking());
    }

    @Override
    public void interrupt() {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return;
        }
        asPlayer(() -> host.asItself(() -> {
            if (console.setup() != null) {
                SetupRunner.cancel(host, level, host.hostAddress());
                return null;
            }
            return handed(console, DesktopShellPayloads.INTERRUPT);
        }));
    }

    @Override
    public List<CliLine> terminal() {
        final ComputerConsoleState console = host.console();
        return console == null ? List.of() : linesOf(console.glass());
    }

    /* One line at the prompt: what stands in front of it takes the line, and the shell does when nothing does. */
    private CommandAnswer typed(final ComputerConsoleState console, final String line) {
        final CommandAnswer taken = handed(console, line);
        if (taken != null) {
            return taken;
        }
        final ServerCliComputer computer = shell();
        final Long reached = console.sshTarget();
        final int row = console.sshSlot();
        final GuestKey guest = console.sshGuest();
        final CliShell.Response response = CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS)
                .run(line, computer);
        final List<CliLine> said = new ArrayList<>(response.lines());
        boolean failed = said.stream().anyMatch(each -> each.style() == CliStyle.ERROR);
        /*
         * A session on another machine is the whole terminal's, not this window's, and a full-screen program has no
         * glass here to take: neither is started, and both are said rather than left looking like they worked.
         */
        final boolean wentAway = !Objects.equals(reached, console.sshTarget());
        if (wentAway) {
            console.setSshTarget(reached, row, guest);
        }
        if (wentAway || response.handOver() != null) {
            said.add(new CliLine(NEEDS_GLASS.text(), CliStyle.ERROR));
            failed = true;
        }
        if (response.started() != null) {
            said.addAll(linesOf(TerminalTools.started(terminal, level, line, response.started(), window).lines()));
        }
        host.setChanged();
        restartIfAsked(computer);
        return new CommandAnswer(said, failed, busy());
    }

    /* What came of handing the line to whatever stands in front of the prompt, or null when nothing does. */
    @Nullable
    private CommandAnswer handed(final ComputerConsoleState console, final String line) {
        final MachinePrograms running = shell().foreground();
        if (running != null) {
            final List<WireLine> wire = new ArrayList<>();
            DesktopShellPayloads.drainForeground(running, line.isEmpty() ? TerminalTools.ENTER : line, wire);
            return new CommandAnswer(linesOf(wire), false, busy());
        }
        final TerminalTools.Turn turn = TerminalTools.typed(terminal, level,
                line.isEmpty() ? TerminalTools.ENTER : line);
        if (turn != null) {
            return new CommandAnswer(linesOf(turn.lines()), false, !turn.ended());
        }
        return console.setup() == null ? null : new CommandAnswer(List.of(), false, true);
    }

    /* A reboot the line asked for: its player's screen goes with the machine when they are at it. */
    private void restartIfAsked(final ServerCliComputer computer) {
        if (!computer.rebootRequested() && !computer.firmwareRebootRequested()) {
            return;
        }
        final IHostAddress at = host.hostAddress();
        if (player != null && player.containerMenu instanceof IMonitorMenu menu
                && DesktopShellPayloads.handleReboot(player, level, menu.screenAddress(), at, computer)) {
            return;
        }
        host.restart();
    }

    private ServerCliComputer shell() {
        final ServerCliComputer computer = new ServerCliComputer(terminal, level, player);
        computer.useSession(window);
        return computer;
    }

    private <T> T asPlayer(final Supplier<T> work) {
        final List<T> done = new ArrayList<>(1);
        Acting.as(player, () -> done.add(work.get()));
        return done.getFirst();
    }

    private static List<CliLine> linesOf(final List<WireLine> wire) {
        return wire.stream().map(WireLine::toLine).toList();
    }
}
