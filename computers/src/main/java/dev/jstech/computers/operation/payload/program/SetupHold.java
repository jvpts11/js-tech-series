/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.tty.IPlayedOnce;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * A setup under way, standing in front of the terminal as the package manager that began it stands in front of a real
 * one until it is done.
 *
 * <p>The setup itself is the machine's and draws its own bar. Without something in front the prompt stayed, so a line
 * typed meanwhile ran in the middle of the bar, and a second install was refused where nobody saw it. With this in
 * front the terminal keeps what is typed until the prompt is back, and Ctrl+C cancels the setup. It prints nothing and
 * is not made again by typing a line: a machine loaded with a setup under way is given one the next time something is
 * typed at it.
 */
final class SetupHold implements ITtyProcess, IPlayedOnce {

    private final IOsHost machine;
    private final ServerLevel level;
    private boolean stopped;

    SetupHold(final IOsHost machine, final ServerLevel level) {
        this.machine = machine;
        this.level = level;
    }

    @Override
    public void begin(final long now) {
        // The setup has its own clock.
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        // The setup says what it has to say itself, to every terminal of the machine.
    }

    @Nullable
    @Override
    public TtyQuestion asking() {
        return null;
    }

    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
        // Nothing was asked.
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        this.stopped = true;
        SetupRunner.cancel(this.machine, this.level, this.machine.hostAddress());
    }

    @Override
    public boolean over() {
        final ComputerConsoleState console = this.machine.console();
        return this.stopped || console == null || console.setup() == null;
    }
}
