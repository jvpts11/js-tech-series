/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.machine.IMachineRuntime;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.IPlayedOnce;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.computers.vm.program.ProgramGlass;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A program started over ssh, as the terminal it was started from has it in front: it runs on the far machine, and
 * what it prints comes out here, what is typed here is its to read, and Ctrl+C here stops it there. It ran there all
 * along, but the terminal in front of the player heard nothing of it and took every line typed for the shell's.
 *
 * <p>A world loaded again finds the program where it was, on the far machine, and this terminal at its prompt, as a
 * session cut off leaves both.
 */
@TextHolder
public final class SshProgram implements ITtyProcess, IPlayedOnce {

    private final SshTerminal.Session session;
    private final String host;
    private final MachinePrograms programs;
    private final int id;
    private final IMachineRuntime process;
    /* How many of the lines it wrote this terminal has been through. */
    private long shown;
    private boolean over;

    static final TextKey CLOSED = TextKey.of("jsc.cli.ssh_program.closed", "Connection to %s closed.");
    /* What a shell says of a program killed under it, as it is said at the far machine's own terminal. */
    private static final String KILLED = "Killed";
    private static final String STOPPED = "^C";
    /* How often the far machine is looked for, in ticks. */
    private static final int LOOK_EVERY = 20;

    private SshProgram(final SshTerminal.Session session, final MachinePrograms programs, final int id,
                       final IMachineRuntime process) {
        this.session = session;
        this.host = session.hostname();
        this.programs = programs;
        this.id = id;
        this.process = process;
    }

    /** The number of the program in front of the terminal {@code session} reaches, 0 for none or for no session. */
    public static int inFront(@Nullable final SshTerminal.Session session, final ServerCliComputer far) {
        final MachinePrograms front = session == null ? null : session.run(far::foreground);
        return front == null ? 0 : front.held();
    }

    /**
     * What a line run through {@code session} on {@code far} left in front of the far terminal, for the one it was
     * typed at to have in front too; null when it left nothing there but what stood in front before it,
     * {@code before}.
     */
    @Nullable
    public static ITtyProcess startedBy(@Nullable final SshTerminal.Session session, final ServerCliComputer far,
                                        final int before) {
        final MachinePrograms front = session == null ? null : session.run(far::foreground);
        final IMachineRuntime process = ProgramKeyboard.heldBy(front);
        return process == null || front.held() == before ? null
                : new SshProgram(session, front, front.held(), process);
    }

    @Override
    public void begin(final long now) {
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        if (over) {
            return;
        }
        final boolean ended = !MachinePrograms.running(process);
        // Taken off the machine before it was done: killed there, or gone with the machine as it went off.
        final boolean killed = !ended && programs.byId(id) == null;
        final boolean lost = (killed || now % LOOK_EVERY == 0) && !reached();
        print(ended && process.state() == ILanguageProcess.State.HALTED ? process.message() : null, out);
        if (out != null && !ended && (killed || lost)) {
            out.line(lost ? new CliLine(CLOSED.with(host), CliStyle.DIM) : CliLine.plain(KILLED));
        }
        over = ended || killed || lost;
    }

    @Override
    @Nullable
    public TtyQuestion asking() {
        return over || !process.waitingForInput() ? null
                : new TtyQuestion(CliLine.plain(process.openLine()), false);
    }

    @Override
    @Nullable
    public ProgramGlass glass() {
        return over ? null : process.glass();
    }

    @Override
    public void pressed(final int key) {
        process.offerKey(key);
    }

    /* The program writes the question and its answer down on one line itself, so nothing is printed here. */
    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
        process.offerInput(line);
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        over = true;
        final boolean front = programs.held() == id;
        if (front) {
            programs.release();
        }
        programs.stop(id);
        final ComputerConsoleState console = session.run(() -> session.terminal().console());
        // Whoever is at the far machine's own terminal has its prompt again too.
        if (front && console != null) {
            console.promptBack();
        }
        if (session.terminal() instanceof BlockEntity block) {
            block.setChanged();
        }
        if (out != null) {
            out.line(new CliLine(STOPPED, CliStyle.DIM));
        }
    }

    @Override
    public boolean over() {
        return over;
    }

    /* Whether the far machine still stands in the loaded world and runs. */
    private boolean reached() {
        return session.terminal() instanceof BlockEntity block && !block.isRemoved() && session.alive();
    }

    /*
     * Prints what it wrote since this was last done, the line it halted on in an error's colour. With nobody to see it
     * the lines go by, as they do at any terminal nobody is at.
     */
    private void print(@Nullable final Text halt, @Nullable final ITtySink out) {
        final long written = process.written();
        if (out != null) {
            final List<Text> kept = process.consoleText();
            final int fresh = (int) Math.max(0L, Math.min(written - shown, kept.size()));
            boolean said = halt == null;
            for (final Text line : List.copyOf(kept.subList(kept.size() - fresh, kept.size()))) {
                final boolean why = !said && line.english().equals(halt.english());
                said |= why;
                out.line(new CliLine(line, why ? CliStyle.ERROR : CliStyle.PLAIN));
            }
            if (!said) {
                out.line(new CliLine(halt, CliStyle.ERROR));
            }
        }
        shown = written;
    }
}
