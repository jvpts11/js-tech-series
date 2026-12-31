/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.tty.IPlayedOnce;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.BiConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * Several packages asked of a package manager on one line, installed or removed one after the other. A computer sets
 * one thing up at a time, so each waits for the one before it, and the terminal is held until the last has begun, as
 * a package manager holds it. Ctrl+C lets go of the ones that have not begun.
 */
final class PackageRun implements ITtyProcess, IPlayedOnce {

    private final ICliComputer computer;
    private final Deque<String> left;
    /* What the manager does of one package, printing to the output it is handed. */
    private final BiConsumer<String, CliOutput> each;
    /* What the package at hand left running, a build for one, or null when it left nothing. */
    @Nullable
    private ITtyProcess tool;

    PackageRun(final ICliComputer computer, final List<String> packages, final BiConsumer<String, CliOutput> each) {
        this.computer = computer;
        this.left = new ArrayDeque<>(packages);
        this.each = each;
    }

    @Override
    public void begin(final long now) {
        // The first package begins on the next turn of the machine, where there is somewhere to print it.
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        if (this.tool != null) {
            this.tool.advance(now, out);
            this.letGo();
        }
        while (this.tool == null && !this.left.isEmpty() && !this.computer.settingUp()) {
            final CliOutput said = new CliOutput();
            this.each.accept(this.left.removeFirst(), said);
            if (out != null) {
                said.lines().forEach(out::line);
            }
            this.tool = said.started();
            if (this.tool != null) {
                this.tool.begin(now);
                this.tool.advance(now, out);
                this.letGo();
            }
        }
    }

    @Nullable
    @Override
    public TtyQuestion asking() {
        return this.tool == null ? null : this.tool.asking();
    }

    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
        if (this.tool != null) {
            this.tool.answer(line, now, out);
            this.letGo();
        }
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        this.left.clear();
        if (this.tool != null) {
            this.tool.interrupt(now, out);
            this.tool = null;
        }
    }

    @Override
    public boolean over() {
        // The last package is still being set up after it has begun: the manager is not done until it is.
        return this.tool == null && this.left.isEmpty() && !this.computer.settingUp();
    }

    /* Lets go of what the package at hand left running once it is over, so the next can begin. */
    private void letGo() {
        if (this.tool != null && this.tool.over()) {
            this.tool = null;
        }
    }
}
