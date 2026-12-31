/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.journal;

import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

/** What a machine's journal says of the machine itself. */
@TextHolder
public final class JournalTexts {

    public static final TextKey CAME_UP = TextKey.of("jsc.journal.came_up", "%s is up.");
    public static final TextKey POWERING_DOWN = TextKey.of("jsc.journal.powering_down",
            "The system is powering down.");
    public static final TextKey RESTARTING = TextKey.of("jsc.journal.restarting",
            "The system is going down to start over.");
    public static final TextKey UNCLEAN = TextKey.of("jsc.journal.unclean",
            "The run before this one ended with no shutdown.");
    public static final TextKey PROGRAM_PUT = TextKey.of("jsc.journal.program_put", "%s was installed.");
    public static final TextKey PROGRAM_TAKEN = TextKey.of("jsc.journal.program_taken", "%s was removed.");
    public static final TextKey LOGIN = TextKey.of("jsc.journal.login", "Accepted a session for player from %s.");
    private static final TextKey POWER_CUT = TextKey.of("jsc.journal.power_cut",
            "The power was cut: the machine stopped with no shutdown.");
    private static final TextKey MEMORY = TextKey.of("jsc.journal.fell.memory",
            "The system went down: it ran out of memory.");
    private static final TextKey MEMORY_FOR = TextKey.of("jsc.journal.fell.memory_for",
            "The system went down: %s asked for memory there was no more of.");
    private static final TextKey HARDWARE = TextKey.of("jsc.journal.fell.hardware",
            "The system went down: a part it was running on is gone.");
    private static final TextKey HARDWARE_PART = TextKey.of("jsc.journal.fell.hardware_part",
            "The system went down: %s was taken out while it ran.");
    private static final TextKey INIT_KILLED = TextKey.of("jsc.journal.fell.init_killed",
            "The system went down: its first process was killed.");
    private static final TextKey THERMAL = TextKey.of("jsc.journal.fell.thermal",
            "The processor passed its safe temperature: the hardware cut the machine off.");
    private static final TextKey SUPPLY = TextKey.of("jsc.journal.fell.supply",
            "The power supply failed: the machine stopped with no shutdown.");
    private static final TextKey UNSTABLE = TextKey.of("jsc.journal.fell.unstable",
            "The line fed the machine less than it draws: it stopped with no shutdown.");

    private JournalTexts() {
    }

    /**
     * Why a run ended with no shutdown.
     *
     * @param cause what brought it down, null for power that went with nothing more to say
     * @param about the program that asked for the memory or the part that is gone, empty for neither
     */
    public static Text fell(@Nullable final CrashCause cause, final String about) {
        if (cause == null) {
            return POWER_CUT.text();
        }
        return switch (cause) {
            case MEMORY -> about.isEmpty() ? MEMORY.text() : MEMORY_FOR.with(about);
            case HARDWARE -> about.isEmpty() ? HARDWARE.text() : HARDWARE_PART.with(about);
            case INIT_KILLED -> INIT_KILLED.text();
            case THERMAL_TRIP -> THERMAL.text();
            case POWER_SUPPLY -> SUPPLY.text();
            case UNSTABLE_POWER -> UNSTABLE.text();
        };
    }
}
