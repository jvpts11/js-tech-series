/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** What NixOS lays down as its graphical installer puts it on a disk: its two files, and the first generation. */
public final class NixInstall {

    private static final int TICKS_PER_DAY = 24_000;
    private static final int MINUTES_PER_DAY = 1_440;
    /* The clock's day begins at six in the morning, where the world's does. */
    private static final int MORNING = 360;

    private NixInstall() {
    }

    /** The files of a machine just installed with that system and what comes with it, by the path each goes to. */
    public static Map<String, String> files(final IOsHost host, final OsDef system, @Nullable final Level level) {
        final String named = Hostnames.normalize(host.customName());
        final List<String> desktops = new ArrayList<>();
        final List<String> programs = new ArrayList<>();
        final List<NixGeneration.Held> held = new ArrayList<>();
        for (final ResourceLocation id : system.packages()) {
            final ProgramSpec spec = NixMachineShelf.specOf(id.toString());
            if (spec == null) {
                continue;
            }
            if (spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT) {
                desktops.add(NixMachineShelf.desktopName(spec));
                held.addFirst(new NixGeneration.Held(id.toString(), ProgramVersions.of(id)));
            } else {
                programs.add(spec.commandName());
                held.add(new NixGeneration.Held(id.toString(), ProgramVersions.of(id)));
            }
        }
        final String hostName = named.isEmpty() ? NixMachine.NAMELESS : named;
        final Map<String, String> out = new LinkedHashMap<>();
        out.put(NixGenerations.CONFIG, NixWriter.configuration(new NixWriter.Start(hostName,
                desktops.isEmpty() ? "" : desktops.getFirst(), true, true, List.of(), NixMachine.ACCOUNT, programs),
                NixMachineShelf.USUAL, NixGenerations.RELEASE));
        out.put(NixGenerations.FOLDER + "/" + NixWriter.HARDWARE, NixWriter.hardware(NixHardware.of(host)));
        out.put(NixGenerations.pathOf(1), new NixGeneration(1, dayOf(level), minuteOf(level), hostName, held,
                List.of(), desktops, true, true, null, List.of(), List.of(), List.of(NixActivation.WHEEL), List.of(),
                true).text());
        return out;
    }

    /**
     * Makes a machine just installed by hand what its configuration made of it: the player's own files in place of the
     * ones the graphical installer writes, and their generation in place of its first, with nothing it did not ask for.
     *
     * @param written    the files of {@code /etc/nixos}, by name
     * @param generation the generation the installation made, as its file
     */
    public static void byHand(final IOsHost host, final ServerLevel level, final Map<String, String> written,
                              final String generation) {
        final ItemStack disk = host.systemDisk();
        if (disk.isEmpty() || host.console() == null || generation.isEmpty()) {
            return;
        }
        final NixGeneration shipped = NixGenerations.find(NixGenerations.on(disk), 1);
        written.forEach((name, text) -> NixGenerations.lay(disk, NixGenerations.FOLDER + "/" + name, text));
        final NixGeneration made = NixGeneration.read(1, generation);
        NixGenerations.keep(disk, made);
        NixGenerations.startBy(disk, 1);
        NixActivation.become(host, level, shipped, made);
    }

    /** The world's day, which is how a generation says when it was built. */
    static long dayOf(@Nullable final Level level) {
        return level == null ? 0L : level.getDayTime() / TICKS_PER_DAY;
    }

    /** And the minute of it, as the clocks of the world's machines have it. */
    static int minuteOf(@Nullable final Level level) {
        return level == null ? MORNING
                : (int) ((level.getDayTime() % TICKS_PER_DAY * MINUTES_PER_DAY / TICKS_PER_DAY + MORNING)
                % MINUTES_PER_DAY);
    }
}
