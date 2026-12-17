/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The levels of the x86-64 line a system's packages can be built for, as CachyOS builds its repositories for each
 * (computers/docs/design/operating-systems.md): plain x86-64, v3 with the vector instructions of the Standard era's
 * processors, and v4 with the wider ones of the Advanced era's. A processor runs its own level and every one under it;
 * a system installed for a level its processor lacks stops at the first instruction it cannot run, which is why a disk
 * moved to an older machine refuses to start.
 */
public enum X86Level {

    BASELINE("x86_64", "x86-64", HardwareEra.TRANSITION, 0, 100),
    V3("x86_64_v3", "x86-64-v3", HardwareEra.STANDARD, 1, 110),
    V4("x86_64_v4", "x86-64-v4", HardwareEra.ADVANCED, 2, 116);

    /* The architecture as pacman.conf names it, which is what the disk keeps. */
    private final String arch;
    /* The level as a person reads it. */
    private final String shown;
    /* The era whose x86 processors first run it. */
    private final Era from;
    private final int rank;
    /* How fast packages built for it run against plain x86-64's, in percent: the wider instructions pay off. */
    private final int speedPercent;

    /** Where a system whose packages come in levels writes the one it was installed with, as CachyOS's pacman does. */
    public static final String CONFIG_PATH = "etc/pacman.conf";
    /* The systems whose repositories are built for each level. */
    private static final Set<String> LEVELLED = Set.of("jsc:cachyos");
    private static final String ARCHITECTURE = "Architecture";

    X86Level(final String arch, final String shown, final Era from, final int rank, final int speedPercent) {
        this.arch = arch;
        this.shown = shown;
        this.from = from;
        this.rank = rank;
        this.speedPercent = speedPercent;
    }

    /** How fast packages built for this level run against plain x86-64's, in percent. */
    public int speedPercent() {
        return this.speedPercent;
    }

    /**
     * How much faster a system's programs run on a processor of level {@code cpu}: a levelled system installs the
     * processor's own level and gains its speed, every other system runs plain x86-64 packages.
     */
    public static double tuning(final String systemId, @Nullable final X86Level cpu) {
        return levelled(systemId) && cpu != null ? cpu.speedPercent / 100.0 : 1.0;
    }

    /** The level as a person reads it: "x86-64-v4". */
    public String shown() {
        return this.shown;
    }

    /** The architecture as the package manager names it: "x86_64_v4". */
    public String arch() {
        return this.arch;
    }

    /** Whether a processor of level {@code cpu} runs packages built for this one; one of no x86-64 level runs none. */
    public boolean runsOn(@Nullable final X86Level cpu) {
        return cpu != null && cpu.rank >= this.rank;
    }

    /** The configuration a levelled system writes for this level: the architecture line pacman reads. */
    public String config() {
        return "[options]\nHoldPkg = pacman glibc\n" + ARCHITECTURE + " = " + this.arch + "\n";
    }

    /**
     * The highest level a processor of that era and instruction set runs, or null for one off the x86-64 line: the
     * newer eras add the instructions each level asks for.
     */
    @Nullable
    public static X86Level of(final Era era, final IsaSpec isa) {
        if (!isa.runs(Isas.X86_64)) {
            return null;
        }
        X86Level best = BASELINE;
        for (final X86Level level : values()) {
            if (era.isAtLeast(level.from) && level.rank > best.rank) {
                best = level;
            }
        }
        return best;
    }

    /** The level of a processor, or null for one off the x86-64 line. */
    @Nullable
    public static X86Level of(final CpuSpec cpu) {
        return of(cpu.era(), cpu.isa());
    }

    /** Whether that system's packages come in levels, so its install writes the one it was installed with. */
    public static boolean levelled(final String systemId) {
        return LEVELLED.contains(systemId);
    }

    /** The level a configuration names on its architecture line, if it names one this game knows. */
    public static Optional<X86Level> readFrom(final String config) {
        for (final String line : config.split("\n")) {
            final int equals = line.indexOf('=');
            if (equals < 0 || !line.substring(0, equals).trim().equals(ARCHITECTURE)) {
                continue;
            }
            final String arch = line.substring(equals + 1).trim();
            for (final X86Level level : values()) {
                if (level.arch.equals(arch)) {
                    return Optional.of(level);
                }
            }
        }
        return Optional.empty();
    }
}
