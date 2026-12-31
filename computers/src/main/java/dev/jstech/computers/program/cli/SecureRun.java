/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.core.text.Text;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What came of one line run on another computer over ssh, with no session left open there.
 *
 * @param lines   what it printed, for the terminal it was typed at
 * @param started what it left running there, for that terminal to have in front of it; null for the nearly-all that
 *                simply answer
 * @param status  what it ended with, which is what ssh ends with
 */
public record SecureRun(List<CliLine> lines, @Nullable ITtyProcess started, int status) {

    /** What ssh itself ends with when it never reached the other computer. */
    private static final int NEVER_THERE = 255;

    public SecureRun {
        lines = List.copyOf(lines);
    }

    /** One that ran nowhere, and why. */
    public static SecureRun refused(final Text why) {
        return new SecureRun(List.of(new CliLine(why, CliStyle.ERROR)), null, NEVER_THERE);
    }
}
