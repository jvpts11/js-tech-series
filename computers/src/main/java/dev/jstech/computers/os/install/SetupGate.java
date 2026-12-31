/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.blockentity.IMainframeService;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.framer.Framer;
import dev.jstech.computers.os.work.Workloads;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Optional;

/**
 * Whether a machine can take a program, and if not, why, in words the Setup window can show.
 *
 * <p>Every way of installing a program (the disc's setup, This PC's button, the prompt, the package
 * manager) used to keep its own copy of these checks, and each said no in its own words, or in none.
 * They are asked here, once, in the order a real setup asks them, and the first thing wrong is the
 * answer.
 *
 * <p>The words are the setup's own, read in the player's language; the names of programs, systems and eras are
 * data and go into them as they are.
 */
@TextHolder
public final class SetupGate {

    /** A machine with nowhere to keep programs, which the runner says too when it is asked to start one. */
    public static final TextKey CANNOT_HOLD = TextKey.of("jsc.install.setup_gate.cannot_hold",
            "This computer cannot hold installed programs.");

    private static final TextKey NOT_INSTALLED = TextKey.of("jsc.install.setup_gate.not_installed",
            "%s is not installed.");
    private static final TextKey COMES_WITH_EVERY_SYSTEM = TextKey.of("jsc.install.setup_gate.comes_with_every_system",
            "%s comes with every system. There is nothing to install.");
    private static final TextKey ALREADY_INSTALLED = TextKey.of("jsc.install.setup_gate.already_installed",
            "%s is already installed.");
    private static final TextKey NEEDS_ERA = TextKey.of("jsc.install.setup_gate.needs_era",
            "%s needs %s hardware or newer. This computer is %s.");
    private static final TextKey NEEDS_SYSTEM = TextKey.of("jsc.install.setup_gate.needs_system",
            "%s needs an operating system to install on.");
    private static final TextKey WRONG_PLATFORM = TextKey.of("jsc.install.setup_gate.wrong_platform",
            "%s runs on %s, not on %s.");
    private static final TextKey NEEDS_NEWER_SYSTEM = TextKey.of("jsc.install.setup_gate.needs_newer_system",
            "%s needs %s or newer. This computer runs %s.");
    private static final TextKey NEEDS_PROCESSOR = TextKey.of("jsc.install.setup_gate.needs_processor",
            "%s needs a %s MHz processor. This computer has %s MHz.");
    private static final TextKey NEEDS_CORES = TextKey.of("jsc.install.setup_gate.needs_cores",
            "%s needs %s processor cores, as a Workstation Computer's two processors give. This computer has %s.");
    private static final TextKey NEEDS_VIDEO_MEMORY = TextKey.of("jsc.install.setup_gate.needs_video_memory",
            "%s needs %s MB of video memory. This computer has %s MB.");
    private static final TextKey NEEDS_DISK = TextKey.of("jsc.install.setup_gate.needs_disk",
            "%s needs %s MB free on the disk. There are %s MB.");
    private static final TextKey PUT_DISC_IN = TextKey.of("jsc.install.setup_gate.put_disc_in",
            "Put the %s disc in a drive linked to this computer.");
    private static final TextKey CANNOT_INSTALL_HERE = TextKey.of("jsc.install.setup_gate.cannot_install_here",
            "%s cannot install on this computer's system or hardware.");
    private static final TextKey ONLY_INSTALLS_ON = TextKey.of("jsc.install.setup_gate.only_installs_on",
            "%s only installs on %s.");
    private static final TextKey AND = TextKey.of("jsc.install.setup_gate.and", "%s and %s");
    private static final TextKey NOTHING = TextKey.of("jsc.install.setup_gate.nothing", "nothing");

    private SetupGate() {
    }

    /**
     * Why the machine refuses to install (or remove) {@code spec}, or empty when it may go ahead.
     *
     * @param hasMedium whether the program's disc is in a linked drive, or it comes over the network
     */
    public static Optional<Text> refusal(final IOsHost host, final ProgramSpec spec, final boolean removing,
                                         final boolean hasMedium) {
        return refusal(host, spec, removing, hasMedium, spec.minDiskMb(), false);
    }

    /**
     * Why the machine refuses a choice of the program's parts, from its disc, or empty when it may go ahead.
     *
     * @param addedMb   what the choice has yet to put on the disk
     * @param mayChange whether a program that is there already may have its parts changed
     */
    public static Optional<Text> refusal(final IOsHost host, final ProgramSpec spec, final int addedMb,
                                         final boolean mayChange) {
        return refusal(host, spec, false, true, addedMb, mayChange);
    }

    /**
     * Why the machine cannot run a program that was put on its disk while the disk was in no computer, in the words
     * its setup would have refused it with; empty for a machine that can.
     */
    public static Optional<Text> cannotRun(final IOsHost host, final ProgramSpec spec) {
        return eraRefusal(host, spec).or(() -> hostScope(host, spec)).or(() -> partsRefusal(host, spec));
    }

    private static Optional<Text> refusal(final IOsHost host, final ProgramSpec spec, final boolean removing,
                                          final boolean hasMedium, final int neededMb, final boolean mayChange) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return Optional.of(CANNOT_HOLD.text());
        }
        final String name = spec.displayName();
        if (removing) {
            return installed(host, console, spec) ? Optional.empty()
                    : Optional.of(NOT_INSTALLED.with(name));
        }
        if (spec.preinstalled()) {
            return Optional.of(COMES_WITH_EVERY_SYSTEM.with(name));
        }
        if (!mayChange && installed(host, console, spec)) {
            return Optional.of(ALREADY_INSTALLED.with(name));
        }
        final Optional<Text> age = eraRefusal(host, spec);
        if (age.isPresent()) {
            return age;
        }
        final OsDef os = host.installedOs();
        if (os == null) {
            return Optional.of(NEEDS_SYSTEM.with(name));
        }
        // A Frames program's setup runs on Linux through Framer, which then runs the program.
        final boolean framed = Framer.takes(host, spec);
        if (!framed && !spec.platforms().contains(os.platform())) {
            return Optional.of(WRONG_PLATFORM.with(name, platforms(spec), os.platform().label()));
        }
        if (OsRegistry.belowRank(os, spec)) {
            return Optional.of(NEEDS_NEWER_SYSTEM.with(name, OsRegistry.oldestFor(spec), os.displayName()));
        }
        final Optional<Text> scope = hostScope(host, spec);
        if (scope.isPresent()) {
            return scope;
        }
        final Optional<Text> parts = partsRefusal(host, spec);
        if (parts.isPresent()) {
            return parts;
        }
        if (host.systemDiskFreeMb() < neededMb) {
            return Optional.of(NEEDS_DISK.with(name, neededMb, host.systemDiskFreeMb()));
        }
        if (!hasMedium) {
            return Optional.of(PUT_DISC_IN.with(name));
        }
        // The registry's own word is the last one, in case a rule lives there and nowhere above; the room was looked
        // at by what is really asked for, which is not always the whole program.
        if (!framed && !OsRegistry.canInstallProgram(os.id(), spec.id(), host.maxCpuMhz(), host.totalVramMb(),
                Math.max(spec.minDiskMb(), host.systemDiskFreeMb()))) {
            return Optional.of(CANNOT_INSTALL_HERE.with(name));
        }
        return Optional.empty();
    }

    /**
     * Whether {@code spec} is on the machine already.
     *
     * <p>A Mainframe's services live on the Mainframe: one of them that is on it is installed whether
     * or not the console lists it, and removing it has to be allowed on the strength of the service.
     */
    static boolean installed(final IOsHost host, final ComputerConsoleState console, final ProgramSpec spec) {
        if (console.isInstalled(spec.id().toString())) {
            return true;
        }
        if (host instanceof MainframeBlockEntity mainframe) {
            final IMainframeService service = mainframe.service(spec.id());
            return service != null && service.installed();
        }
        return false;
    }

    /* A machine older than the hardware the program was written for. */
    private static Optional<Text> eraRefusal(final IOsHost host, final ProgramSpec spec) {
        final Era era = host.displayEra();
        return spec.minEra() != HardwareEra.VINTAGE && era != null && !OsGating.canInstall(spec.minEra(), era)
                ? Optional.of(NEEDS_ERA.with(spec.displayName(), spec.minEra().text(), era.text()))
                : Optional.empty();
    }

    /* The parts the program asks for: its processor's pace and cores, and its video memory. */
    private static Optional<Text> partsRefusal(final IOsHost host, final ProgramSpec spec) {
        final String name = spec.displayName();
        if (host.maxCpuMhz() < spec.minCpuMhz()) {
            return Optional.of(NEEDS_PROCESSOR.with(name, spec.minCpuMhz(), host.maxCpuMhz()));
        }
        // The professional programs ask more cores than one processor of their era has: a Workstation Computer's two.
        final int cores = Workloads.minCores(spec.id().toString());
        if (host.cpuCores() < cores) {
            return Optional.of(NEEDS_CORES.with(name, cores, host.cpuCores()));
        }
        return host.totalVramMb() < spec.minVramMb()
                ? Optional.of(NEEDS_VIDEO_MEMORY.with(name, spec.minVramMb(), host.totalVramMb()))
                : Optional.empty();
    }

    /** A program bound to one kind of machine refuses every other kind by name. */
    private static Optional<Text> hostScope(final IOsHost host, final ProgramSpec spec) {
        if (spec.hostScope().admits(host.machine())) {
            return Optional.empty();
        }
        return Optional.of(ONLY_INSTALLS_ON.with(spec.displayName(), spec.hostScope().name().text()));
    }

    /** The families a program runs on, joined the way a sentence lists them; the families' names are data. */
    private static Text platforms(final ProgramSpec spec) {
        Text out = null;
        for (final Platform platform : spec.platforms()) {
            out = out == null ? Text.literal(platform.label()) : AND.with(out, platform.label());
        }
        return out == null ? NOTHING.text() : out;
    }
}
