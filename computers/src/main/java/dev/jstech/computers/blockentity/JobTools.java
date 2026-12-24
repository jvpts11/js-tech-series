/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.TerminalForeground;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The tools a machine's jobs left running: what a line put in the background, or one whose hour came round, would
 * have in front of a terminal had somebody typed it there. A tool does what it was run for only at its end, so an
 * install left with the machine is moved along on the machine's clock until it is over, printing to nobody.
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

    /** Whether it runs as many as it may. */
    boolean full() {
        return running.size() >= MOST;
    }

    /** Whether that job is still at what it was run for the last time. */
    boolean runs(final MachineJobs.Job job) {
        return numbered(job.id()) != null;
    }

    /** Takes over the tool {@code job} left running. */
    void begin(final ITtyProcess tool, final MachineJobs.Job job, final long now) {
        final TerminalForeground front = new TerminalForeground();
        front.begin(tool, job.line(), now, 0);
        running.add(new Running(job, front));
    }

    /** The jobs whose tools are running, in the order they were begun. */
    List<MachineJobs.Job> jobs() {
        return running.stream().map(Running::job).toList();
    }

    /** Stops the tool of the job of that number where it stands, as Ctrl+C does; false when it has none running. */
    boolean stop(final int id, final long now) {
        final Running found = numbered(id);
        if (found == null) {
            return false;
        }
        found.front().interrupt(now, null);
        running.remove(found);
        return true;
    }

    /** Moves each along to now, and says whether one ended or was answered, which wants saving. */
    boolean tick(final IComputerTerminalHost host, final ServerLevel level) {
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
            if (front.running() && !full()) {
                running.add(new Running(new MachineJobs.Job(one.getInt(NUMBER), one.getString(TYPED),
                        JobWhen.AT_ONCE, -1L), front));
            }
        }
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
