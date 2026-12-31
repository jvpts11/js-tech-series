/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.WireSink;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.TerminalForeground;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * What a terminal does about a tool running in front of it, whichever terminal it is.
 *
 * <p>There are two kinds of terminal, the prompt that is the whole glass of a machine and the
 * window on a desktop, and each has a handler of its own for what is typed. What happens to a line typed while
 * a tool is in front is not theirs to decide separately: it goes to the tool if the tool asked, it stops the
 * tool if it is Ctrl+C, and otherwise it goes nowhere, exactly as at a real terminal. So that is decided here,
 * once, and both handlers send what comes of it in their own packet.
 */
@TextHolder
public final class TerminalTools {

    /**
     * Enter on an empty line, sent as a character of its own.
     *
     * <p>An empty line already means something else: it is what a terminal sends when it opens, to be told
     * where things stand without having typed anything. At a question, Enter by itself is an answer, the one
     * that takes the default, and it has to be told apart from a window that has just been opened or that
     * window would answer the question for the player.
     */
    public static final String ENTER = String.valueOf((char) 0x0D);
    private static final TextKey TAKEN = TextKey.of("jsc.cli.terminal_tools.taken",
            "the prompt is taken by what is running, so the line went nowhere");

    private TerminalTools() {
    }

    /**
     * What came of one turn at a tool: what it printed, and who has the keyboard now.
     *
     * @param ended whether the tool ended on this turn, which is when the prompt is worth sending again
     */
    public record Turn(List<WireLine> lines, TerminalKeyboard keyboard, boolean ended) {
    }

    /**
     * Hands a typed line to the tool in front of the terminal being spoken for on that machine.
     *
     * @return what came of it, for whoever took the line to write on the terminal's glass; null when no tool is in
     *         front and the line is the shell's
     */
    @Nullable
    public static Turn typed(final IComputerTerminalHost host, final ServerLevel level, final String line) {
        final ComputerConsoleState console = host.console();
        // A setup under way as the world loaded has the terminal it was asked for at as much as one typed now.
        heldBySetup(host, level);
        if (console == null || !console.foreground().running()) {
            return null;
        }
        final TerminalForeground front = console.foreground();
        final long now = level.getGameTime();
        final int session = front.session();
        front.findAgain(typed -> remake(host, level, typed, session), now);
        if (front.tool() == null) {
            return null;
        }
        final WireSink out = new WireSink();
        boolean ended = false;
        final int key = DesktopShellPayloads.keyIn(line);
        if (key >= 0) {
            front.tool().pressed(key);
        } else if (DesktopShellPayloads.INTERRUPT.equals(line)) {
            front.interrupt(now, out);
            ended = true;
        } else if (front.tool().asking() != null && !line.isEmpty()) {
            ended = front.answer(ENTER.equals(line) ? "" : line, front.tool().asking().masked(), now, out);
        } else if (!line.isEmpty() && !ENTER.equals(line)) {
            // Typed at a window that did not know yet: it is said to have gone nowhere rather than let vanish.
            out.line(new CliLine(TAKEN.text(), CliStyle.DIM));
        }
        changed(host);
        return new Turn(out.lines(), keyboardOf(console), ended);
    }

    /**
     * Puts the tool a command left running in front of the terminal being spoken for, and plays its opening.
     *
     * @param line what was typed to start it, which is how it is found again after a load
     */
    public static Turn started(final IComputerTerminalHost host, final ServerLevel level, final String line,
                               final ITtyProcess tool) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return new Turn(List.of(), TerminalKeyboard.PROMPT, true);
        }
        final long now = level.getGameTime();
        final WireSink out = new WireSink();
        console.foreground().begin(tool, line, now, AtTerminal.now());
        final boolean ended = console.foreground().advance(now, out);
        changed(host);
        return new Turn(out.lines(), keyboardOf(console), ended);
    }

    /**
     * Has the setup that machine is doing stand in front of the terminal being spoken for, when it was asked for there
     * and nothing else is in front: a package manager keeps the terminal until it is done, so what is typed meanwhile
     * waits for the prompt instead of running in the middle of its bar. The machine's other terminals are free.
     *
     * @return what came of putting it there, or null when no setup of this terminal is under way or something is in
     *         front already
     */
    @Nullable
    public static Turn heldBySetup(final IComputerTerminalHost host, final ServerLevel level) {
        final ComputerConsoleState console = host.console();
        if (console == null || console.setup() == null || console.setupTerminal() != AtTerminal.now()
                || console.foreground().running() || !(host instanceof IOsHost machine)) {
            return null;
        }
        return started(host, level, "", new SetupHold(machine, level));
    }

    /**
     * Who has the keyboard once a reply is on the glass: the tool that is still in front, or the prompt of the
     * shell the next line goes to, named a run at a time so the terminal shows it in that shell's own colours.
     *
     * @param prompt that prompt, as it stands ({@link SshTerminal#standing})
     */
    public static TerminalKeyboard settled(final TerminalKeyboard keyboard, final CliLine prompt) {
        return keyboard.busy() ? keyboard : TerminalKeyboard.atPrompt(prompt);
    }

    /** Who has the keyboard at that console right now. */
    public static TerminalKeyboard keyboardOf(@Nullable final ComputerConsoleState console) {
        final ITtyProcess tool = console == null ? null : console.foreground().tool();
        return tool == null ? TerminalKeyboard.PROMPT
                : ProgramKeyboard.keyByKey(tool.glass(), tool.asking() != null) ? TerminalKeyboard.keyByKey()
                : TerminalKeyboard.heldBy(tool.asking());
    }

    /**
     * Makes again the tool a line started, by typing the line again where nobody can see.
     *
     * <p>Safe because a tool does what it was run for only at its end: the machine is as it was when the line
     * was first typed, so the same line makes the same tool. It is typed in the shell window it was first typed
     * in, which stands in the same folder.
     */
    @Nullable
    public static ITtyProcess remake(final IComputerTerminalHost host, final ServerLevel level, final String line,
                                     final int session) {
        final ServerCliComputer computer = new ServerCliComputer(host, level);
        computer.useSession(session);
        return CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS).run(line, computer).started();
    }

    private static void changed(final IComputerTerminalHost host) {
        if (host instanceof BlockEntity block) {
            block.setChanged();
        }
    }
}
