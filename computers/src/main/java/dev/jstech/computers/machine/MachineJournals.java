/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.computers.os.journal.JournalTexts;
import dev.jstech.computers.os.journal.MachineJournal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/** Writes in a machine's journal what happens to it, from where each thing happens. */
public final class MachineJournals {

    private MachineJournals() {
    }

    /** The journal of the system on that machine, or null for a machine that keeps none. */
    @Nullable
    public static MachineJournal of(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.journal();
    }

    /** The machine's system finished starting. */
    public static void cameUp(final IOsHost machine) {
        final MachineJournal journal = of(machine);
        final OsDef system = machine.installedOs();
        if (journal != null && system != null) {
            journal.cameUp(now(machine), system.displayName());
        }
    }

    /** The machine's system was told to go down, to start over when {@code restarting} and to stop otherwise. */
    public static void goodbye(final IOsHost machine, final boolean restarting) {
        final MachineJournal journal = of(machine);
        if (journal != null) {
            journal.goodbye(now(machine), restarting);
        }
    }

    /** The machine's system went down on its own, for {@code cause}, or for the want of power when that is null. */
    public static void fell(final IOsHost machine, @Nullable final CrashCause cause, final CrashPages.Moment moment) {
        final MachineJournal journal = of(machine);
        if (journal != null) {
            journal.fell(now(machine), JournalTexts.fell(cause,
                    moment.part().isEmpty() ? moment.asking() : moment.part()));
        }
    }

    /** A run of the machine {@code console} is of ends: one nobody shut down and nothing else explained lost its power. */
    public static void ended(@Nullable final ComputerConsoleState console, @Nullable final Level level) {
        if (console != null && level != null && !level.isClientSide() && console.journal().open()) {
            console.journal().fell(level.getDayTime(), JournalTexts.fell(null, ""));
        }
    }

    /** What the kernel said, a line for each. */
    public static void kernel(final IOsHost machine, final List<String> lines) {
        for (final String line : lines) {
            note(machine, EventLevel.ERROR, JournalSource.KERNEL, "", Text.literal(line));
        }
    }

    /** Somebody at {@code from} opened a session on the machine over the network. */
    public static void login(final IOsHost machine, final String from) {
        note(machine, EventLevel.INFO, JournalSource.LOGIN, "", JournalTexts.LOGIN.with(from));
    }

    /** The program shown as {@code name} was put on the machine, or taken off it. */
    public static void program(final IOsHost machine, final Text name, final boolean installed) {
        note(machine, EventLevel.INFO, JournalSource.PACKAGES, "",
                (installed ? JournalTexts.PROGRAM_PUT : JournalTexts.PROGRAM_TAKEN).with(name));
    }

    /** Writes a line in the machine's journal. */
    public static void note(final IOsHost machine, final EventLevel level, final JournalSource source,
                            final String unit, final Text words) {
        final MachineJournal journal = of(machine);
        if (journal != null) {
            journal.note(now(machine), level, source, unit, words);
        }
    }

    /* The world's clock where the machine stands, or its beginning for one in no world. */
    private static long now(final IOsHost machine) {
        final BlockEntity block = machine.block();
        final Level level = block == null ? null : block.getLevel();
        return level == null ? 0L : level.getDayTime();
    }
}
