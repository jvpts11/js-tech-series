/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.TerminalForeground;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The work a machine was left with, run on the machine's own tick: a line put in the background, a line whose hour has
 * come round, and the tools they leave running, which is what somebody typing them would have in front of a terminal. A
 * computer, a server in a rack and a guest inside either each has its own.
 *
 * <p>Run by the machine and not by whoever typed it: that is what a job is. Nobody has to be at the keyboard, or in
 * the world at all, and what a job prints goes nowhere, but for the reason one could not be run, which its terminal is
 * told. A tool does what it was run for only at its end, so an install left with the machine is moved along on the
 * machine's clock until it is over.
 *
 * <p>With nobody at a keyboard, a question is answered with Enter, which takes its own default; a tool that waits for
 * a key, or that never stops asking, is stopped.
 */
final class JobTools {

    private final List<Running> running = new ArrayList<>();

    /* The most at once: a job past them waits on the machine's list, where it still costs it its memory. */
    private static final int MOST = 8;
    /* The most questions one of them is answered in a row before it is taken to ask for ever. */
    private static final int MOST_QUESTIONS = 8;
    private static final String TOOLS = "JobTools";
    private static final String TYPED = "Typed";
    private static final String NUMBER = "Number";

    /** Whether there is nothing to run and nothing running, for the machine whose state is {@code console}. */
    boolean idle(final ComputerConsoleState console) {
        return running.isEmpty() && console.jobs().isEmpty();
    }

    /**
     * Runs what is due of the jobs of {@code host}, the machine this belongs to, addressed as itself, and moves the
     * tools of those begun before along to now; says whether anything came of it, which wants saving.
     *
     * @param says told what the terminal is to say, when a job could not be run
     */
    boolean tick(final IComputerTerminalHost host, final ServerLevel level, final Consumer<List<WireLine>> says) {
        final boolean ran = runDue(host, level, says);
        return moveAlong(host, level) || ran;
    }

    /**
     * The jobs as {@code jobs} lists them, by number: what the machine's list still holds, and what has left it to be
     * run and is not over yet. A job put in the background leaves the list as soon as it begins, and goes on holding
     * its number and its memory until it ends.
     */
    List<MachineJobs.Job> listed(@Nullable final ComputerConsoleState console) {
        final Map<Integer, MachineJobs.Job> listed = new TreeMap<>();
        running.forEach(one -> listed.put(one.job().id(), one.job()));
        if (console != null) {
            console.jobs().all().forEach(job -> listed.put(job.id(), job));
        }
        // One left running by a machine saved before its tools were numbered has no number to be stopped by.
        listed.remove(0);
        return List.copyOf(listed.values());
    }

    /** Takes that job off the list of {@code console} and stops what it is at; false when there was neither. */
    boolean stop(@Nullable final ComputerConsoleState console, final int id, final long now) {
        final boolean listed = console != null && console.jobs().remove(id);
        final Running found = numbered(id);
        if (found == null) {
            return listed;
        }
        found.front().interrupt(now, null);
        running.remove(found);
        return true;
    }

    /** Stops them all where they stand, as the machine going down does. */
    void clear() {
        for (final Running job : List.copyOf(running)) {
            job.front().clear();
        }
        running.clear();
    }

    void save(final CompoundTag tag) {
        if (running.isEmpty()) {
            return;
        }
        final ListTag list = new ListTag();
        for (final Running job : running) {
            final CompoundTag one = new CompoundTag();
            one.putString(TYPED, job.job().line());
            one.putInt(NUMBER, job.job().id());
            job.front().save(one);
            list.add(one);
        }
        tag.put(TOOLS, list);
    }

    void load(final CompoundTag tag) {
        running.clear();
        for (final Tag each : tag.getList(TOOLS, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            final TerminalForeground front = new TerminalForeground();
            front.load(one);
            // One that may not be played twice wrote nothing of itself down, and stays stopped.
            if (front.running() && running.size() < MOST) {
                running.add(new Running(new MachineJobs.Job(one.getInt(NUMBER), one.getString(TYPED),
                        JobWhen.AT_ONCE, -1L), front));
            }
        }
    }

    /* Runs each job whose time has come as a line typed at the machine's prompt, in the folder it was left from. */
    private boolean runDue(final IComputerTerminalHost host, final ServerLevel level,
                           final Consumer<List<WireLine>> says) {
        final ComputerConsoleState console = host.console();
        if (console == null || console.jobs().isEmpty() || running.size() >= MOST) {
            return false;
        }
        final List<MachineJobs.Job> due = console.jobs().due(level.getDayTime(), console.settings().cronEnabled());
        if (due.isEmpty()) {
            return false;
        }
        // A schedule kept by UNIX on the oldest machines there are: whoever set it up earns it when it runs.
        final boolean clockwork = host instanceof AbstractComputerBlockEntity machine
                && machine.displayEra() == HardwareEra.VINTAGE && machine.installedOs() != null
                && machine.installedOs().platform() == Platform.UNIX;
        for (final MachineJobs.Job job : due) {
            if (numbered(job.id()) != null) {
                // Its last run is not over yet, and a second one beside it would do the same work twice.
                continue;
            }
            final ServerCliComputer computer = new ServerCliComputer(host, level);
            computer.inBackground(job.folder());
            final CliShell.Response said = CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS)
                    .run(job.line(), computer);
            if (said.started() != null) {
                begin(said.started(), job, level.getGameTime());
            }
            final List<WireLine> wrong = new ArrayList<>();
            for (final CliLine line : said.lines()) {
                if (line.style() == CliStyle.ERROR) {
                    wrong.add(WireLine.of(line));
                }
            }
            if (!wrong.isEmpty()) {
                says.accept(wrong);
            }
            if (clockwork && !job.when().once()) {
                JscEvents.awardOperator((AbstractComputerBlockEntity) host, JscEvents.CLOCKWORK);
            }
        }
        return true;
    }

    /* Moves each tool along to now, and says whether one ended or was answered. */
    private boolean moveAlong(final IComputerTerminalHost host, final ServerLevel level) {
        if (running.isEmpty()) {
            return false;
        }
        final long now = level.getGameTime();
        boolean changed = false;
        // Over a copy: what a tool does at its end may stop the machine, and every tool on it.
        for (final Running job : List.copyOf(running)) {
            final TerminalForeground front = job.front();
            front.findAgain(typed -> TerminalTools.remake(host, level, typed, 0), now);
            if (front.tool() == null || front.advance(now, null)) {
                running.remove(job);
                changed = true;
            } else if (front.tool().asking() != null) {
                changed = true;
                if (!answered(front, now)) {
                    running.remove(job);
                }
            }
        }
        return changed;
    }

    /* Takes over the tool {@code job} left running. */
    private void begin(final ITtyProcess tool, final MachineJobs.Job job, final long now) {
        final TerminalForeground front = new TerminalForeground();
        front.begin(tool, job.line(), now, 0);
        running.add(new Running(job, front));
    }

    /* The one of them run for the job of that number, or null when that job has none running. */
    @Nullable
    private Running numbered(final int id) {
        for (final Running one : running) {
            if (one.job().id() == id) {
                return one;
            }
        }
        return null;
    }

    /* Answers what the tool asks as a keyboard with nobody at it: Enter to a question; whether it still runs after. */
    private static boolean answered(final TerminalForeground front, final long now) {
        for (int asked = 0; front.tool() != null; asked++) {
            final TtyQuestion question = front.tool().asking();
            if (question == null) {
                return true;
            }
            if (question.key() || asked >= MOST_QUESTIONS) {
                front.interrupt(now, null);
                return false;
            }
            front.answer("", question.masked(), now, null);
        }
        return false;
    }

    /**
     * A job's tool at work.
     *
     * @param job   the job, by whose number it is listed and stopped
     * @param front the tool, written down as one in front of a terminal is, so a load finds it again
     */
    private record Running(MachineJobs.Job job, TerminalForeground front) {
    }
}
