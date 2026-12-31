/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.blockentity.WindowKills;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.nix.NixActivation;
import dev.jstech.computers.os.nix.NixGenerations;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.text.Text;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The parts of the large programs on one machine (computers/docs/design/programs.md): which of them its copy has, what
 * a choice of them weighs there, and putting a choice in once its setup is done.
 */
public final class PartSetup {

    private static final int KB_PER_MB = 1_024;

    private PartSetup() {
    }

    /** Whether a program's setup on that machine asks what to put in: one that comes in parts, on a Frames. */
    public static boolean asks(final IOsHost host, final ProgramSpec spec) {
        final OsDef os = host.installedOs();
        return os != null && os.platform() == Platform.FRAMES && !ProgramParts.of(spec.id().toString()).isEmpty();
    }

    /** Whether the copy of that program on {@code host} has that part; a machine that keeps none has them all. */
    public static boolean has(@Nullable final IOsHost host, final String programId, final String part) {
        final ComputerConsoleState console = host == null ? null : host.console();
        return console == null || console.copyOf(programId).has(part);
    }

    /** What the program says of a part it went without. */
    public static Text leftOut(final String programId, final String part) {
        final ProgramPart known = ProgramParts.part(programId, part);
        final ProgramSpec spec = OsRegistry.getProgram(ResourceLocation.parse(programId));
        return known == null || spec == null ? Text.EMPTY : ProgramParts.LEFT_OUT.with(known.name(),
                spec.displayName());
    }

    /**
     * The parts of that program on the machine now, each that is a program of its own counted by whether that is
     * there; none for a program that is not installed.
     */
    public static Set<String> present(final ComputerConsoleState console, final String programId) {
        final Set<String> out = new LinkedHashSet<>();
        if (!console.isInstalled(programId)) {
            return out;
        }
        for (final ProgramPart part : ProgramParts.of(programId)) {
            if (part.bringsProgram() ? console.isInstalled(part.program())
                    : console.copyOf(programId).has(part.id())) {
                out.add(part.id());
            }
        }
        return out;
    }

    /** What one part takes with the program it brings counted in, in kilobytes, as its setup shows it. */
    public static int sizeKb(final ProgramPart part) {
        final ProgramSpec brought = broughtBy(part);
        return part.sizeKb() + (brought == null ? 0 : brought.minDiskMb() * KB_PER_MB);
    }

    /** What a choice of parts takes on the disk, with the programs they bring, in megabytes. */
    public static int sizeMb(final String programId, final Collection<String> parts) {
        final int kb = ProgramParts.of(programId).stream().filter(part -> parts.contains(part.id()))
                .mapToInt(PartSetup::sizeKb).sum();
        return (kb + KB_PER_MB - 1) / KB_PER_MB;
    }

    /** What a setup of {@code choice} still has to put on the machine's disk: what is there takes no more room. */
    public static int addedMb(final ComputerConsoleState console, final String programId, final SetupChoice choice) {
        final Set<String> more = new LinkedHashSet<>(choice.parts());
        more.removeAll(present(console, programId));
        return sizeMb(programId, more);
    }

    /**
     * Why that part cannot go on {@code host}: the program it brings refuses the machine. Empty when it can, or is
     * there already.
     */
    public static Optional<Text> refusal(final IOsHost host, final ProgramPart part) {
        final ProgramSpec brought = broughtBy(part);
        final ComputerConsoleState console = host.console();
        if (brought == null || console == null || console.isInstalled(part.program())) {
            return Optional.empty();
        }
        return SetupGate.refusal(host, brought, false, true);
    }

    /**
     * Writes down what a setup just done put in: the parts left out, the folder, what it weighs, the programs the
     * parts bring and take away, and the files of the parts that have some of their own.
     *
     * @param before what was there before it, by part; none for a program that was not
     * @param choice what was asked for, or null for a program that goes in whole
     */
    static void done(final IOsHost host, final ServerLevel level, final ProgramSpec spec, final Set<String> before,
                     @Nullable final SetupChoice choice) {
        final ComputerConsoleState console = host.console();
        final String id = spec.id().toString();
        if (choice == null) {
            console.keepCopy(id, new InstalledCopy(Set.of(), "", spec.minDiskMb()));
            weigh(host);
            return;
        }
        console.keepCopy(id, new InstalledCopy(ProgramParts.without(id, choice.parts()), choice.folder(),
                ProgramParts.sizeMb(id, choice.parts())));
        for (final ProgramPart part : ProgramParts.of(id)) {
            if (part.bringsProgram()) {
                bring(host, level, part, choice.parts().contains(part.id()));
            }
        }
        PartFiles.settle(host, level, spec, before, choice.parts());
        weigh(host);
    }

    /** Writes onto the machine's system disk what the programs set up on it weigh now. */
    public static void weigh(final IOsHost host) {
        final OsDef os = host.installedOs();
        final ItemStack disk = host.systemDisk();
        if (os != null && disk != null && !disk.isEmpty()) {
            // A NixOS machine's disk holds as well what only its older generations need, so that they can be started.
            final int stored = NixGenerations.keepsGenerations(os.id().toString()) ? NixActivation.storeMb(host) : 0;
            OsDisks.keepPrograms(disk, os.id(), host.console().programsMb() + stored);
        }
    }

    /* A part that is a program of its own goes in as that program does, and is taken off as it is. */
    private static void bring(final IOsHost host, final ServerLevel level, final ProgramPart part,
                              final boolean wanted) {
        final ProgramSpec brought = broughtBy(part);
        if (brought == null) {
            return;
        }
        final ComputerConsoleState console = host.console();
        final boolean there = console.isInstalled(part.program());
        if (wanted && !there && refusal(host, part).isEmpty()) {
            SetupRunner.put(host, console, brought);
            console.keepCopy(part.program(), new InstalledCopy(Set.of(), "", brought.minDiskMb()));
        } else if (!wanted && there) {
            SetupRunner.take(host, console, brought.id());
            WindowKills.endProgram(host, level, brought.id());
        }
    }

    @Nullable
    private static ProgramSpec broughtBy(final ProgramPart part) {
        return part.bringsProgram() ? OsRegistry.getProgram(ResourceLocation.parse(part.program())) : null;
    }
}
