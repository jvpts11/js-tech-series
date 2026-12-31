/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * What stands between a machine and a program it is asked to install from the Mirror: its generation, the kind of
 * machine it is, and whether its hardware and its disk have room for the program. The same gates for a package and
 * for a port; only what they say differs, and that is the caller's to word.
 */
@TextHolder
final class InstallGates {

    private final IComputerTerminalHost terminal;

    private static final TextKey NEEDS_ERA = TextKey.of("jsc.service.gates.needs_era", "%s needs %s hardware or later");
    /* What the machine has, then what the program asks for. */
    private static final TextKey SLOW_PROCESSOR = TextKey.of("jsc.service.gates.slow_processor",
            "the processor is too slow: %s MHz of %s MHz");
    private static final TextKey LITTLE_VIDEO_MEMORY = TextKey.of("jsc.service.gates.little_video_memory",
            "not enough video memory: %s MB of %s MB");
    private static final TextKey NO_DISK_SPACE = TextKey.of("jsc.service.gates.no_disk_space",
            "no free disk space: %s MB of %s MB");

    InstallGates(final IComputerTerminalHost terminal) {
        this.terminal = terminal;
    }

    /**
     * Refuses a program the machine is too old to run, or {@code null} when the era is fine. Software cannot predate
     * its hardware generation: a desktop of the 2010s does not install on a machine of the 1990s, however much disk
     * it has free.
     *
     * <p>This is the package manager's gate. The install medium does not come through here: it is refused by
     * {@code SetupGate}, which tests the same rule among the others it checks and names the machine's era in its
     * message. Two doors, one rule.
     */
    @Nullable
    ICliComputer.OpResult era(final ProgramSpec spec) {
        if (spec.minEra() == HardwareEra.VINTAGE) {
            return null; // no requirement
        }
        /*
         * displayEra, not installedEra: a Vintage or Legacy chassis IS that generation whatever board
         * sits in it, and that chassis is the only way a machine of an older era exists right now.
         */
        final BlockEntity machine = (BlockEntity) this.terminal;
        final Era era = machine instanceof IOsHost computer ? computer.displayEra() : null;
        if (era != null && OsGating.canInstall(spec.minEra(), era)) {
            return null;
        }
        return ICliComputer.OpResult.fail(NEEDS_ERA.with(spec.commandName(), spec.minEra().text()));
    }

    /** Why a program made for another kind of machine does not install on this one, or null when it does. */
    @Nullable
    ICliComputer.OpResult machine(final ProgramSpec spec) {
        final HostScope scope = spec.hostScope();
        final HostScope machine = this.terminal instanceof IOsHost host ? host.machine() : HostScope.ANY;
        if (scope.admits(machine) || scope.refusal() == null) {
            return null;
        }
        return ICliComputer.OpResult.fail(scope.refusal().with(spec.commandName()));
    }

    /**
     * Whether that machine meets what the program asks of its hardware and has the room for it.
     *
     * @param fromSource whether it is about to be built there from source, which asks a little less of both
     */
    static boolean fits(final IOsHost host, final ProgramSpec spec, final boolean fromSource) {
        return OsRegistry.canInstallProgram(host.installedOsId(), spec.id(), host.maxCpuMhz(), host.totalVramMb(),
                host.systemDiskFreeMb(), fromSource);
    }

    /**
     * What a machine a built package does not fit falls short of, with what it has and what the program asks for, the
     * first of its processor, its video memory and its disk; null when it is something else, such as the system's own
     * version.
     */
    @Nullable
    static Text missing(final IOsHost host, final ProgramSpec spec) {
        if (host.maxCpuMhz() < spec.minCpuMhz()) {
            return SLOW_PROCESSOR.with(host.maxCpuMhz(), spec.minCpuMhz());
        }
        if (host.totalVramMb() < spec.minVramMb()) {
            return LITTLE_VIDEO_MEMORY.with(host.totalVramMb(), spec.minVramMb());
        }
        if (host.systemDiskFreeMb() < spec.minDiskMb()) {
            return NO_DISK_SPACE.with(host.systemDiskFreeMb(), spec.minDiskMb());
        }
        return null;
    }
}
