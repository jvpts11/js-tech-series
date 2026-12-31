/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The terminals of a machine whose windows were closed. A terminal window that is closed takes with it what ran in
 * front of its prompt, as a real one hangs up on it; one only left behind, its desktop's screen closed, goes on.
 */
final class ClosedTerminals {

    private ClosedTerminals() {
    }

    /** Ends the terminals none of {@code windows}, all the machine has open now, shows any more. */
    static void end(@Nullable final ComputerConsoleState console, @Nullable final MachinePrograms programs,
                    final List<OpenWindow> windows) {
        if (console == null) {
            return;
        }
        for (final int terminal : console.terminals().shownBy(OpenWindow.terminals(windows))) {
            console.locations().end(terminal);
            if (programs != null) {
                AtTerminal.run(terminal, () -> {
                    final int front = programs.held();
                    if (front != 0) {
                        programs.release();
                        programs.stop(front);
                    }
                });
            }
        }
    }
}
