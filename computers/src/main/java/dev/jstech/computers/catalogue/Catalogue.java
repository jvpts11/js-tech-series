/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * What the software catalogue sells (computers/docs/design/survival.md): one number for each era, holding every system
 * and program that is installed from a disk and is of that era, whichever mod brought it. No era has to be reached for
 * its number to sell.
 */
public final class Catalogue {

    /*
     * What a program of each era costs, in emeralds, from the Vintage on: half as much again as the Programmer asks,
     * and going on past the last era the Programmer sells of.
     */
    private static final List<Integer> PROGRAM = List.of(6, 12, 18, 30, 48, 72, 96);
    /* A system is worth so many programs. */
    private static final int SYSTEM = 2;
    private static final Comparator<ResourceLocation> BY_ID = Comparator.comparing(ResourceLocation::toString);

    private Catalogue() {
    }

    /** The eras it has a number for: those something is sold of, oldest first. */
    public static List<Era> numbers() {
        return HardwareEra.SERIES.stream().filter(era -> !of(era).isEmpty()).toList();
    }

    /** What the number of {@code era} sells, its systems first, each by its id. */
    public static List<Listing> of(final Era era) {
        final List<Listing> sold = new ArrayList<>();
        OsRegistry.oses().stream().filter(os -> number(os.minEra()) == era && !InstallerStacks.forSystem(os).isEmpty())
                .map(OsDef::id).sorted(BY_ID).forEach(id -> sold.add(new Listing(id, true, era)));
        OsRegistry.programs().stream().filter(program -> number(program.era()) == era && sells(program))
                .map(ProgramSpec::id).sorted(BY_ID).forEach(id -> sold.add(new Listing(id, false, era)));
        return List.copyOf(sold);
    }

    /** What is sold as {@code id}, a system or a program, if it is. */
    public static Optional<Listing> find(final ResourceLocation id, final boolean system) {
        if (system) {
            final OsDef os = OsRegistry.getOs(id);
            return os == null || InstallerStacks.forSystem(os).isEmpty() ? Optional.empty()
                    : Optional.of(new Listing(id, true, number(os.minEra())));
        }
        final ProgramSpec program = OsRegistry.getProgram(id);
        return program == null || !sells(program) ? Optional.empty()
                : Optional.of(new Listing(id, false, number(program.era())));
    }

    /* The era whose number what is of {@code era} is in: an era an add-on brings goes with the one before it. */
    private static Era number(final Era era) {
        return HardwareEra.SERIES.get(HardwareEra.seriesLevel(era));
    }

    private static boolean sells(final ProgramSpec program) {
        return program.installable() && program.kind() != ProgramKind.DESKTOP_ENVIRONMENT
                && !InstallerStacks.forProgram(program).isEmpty();
    }

    /**
     * A system or a program the catalogue sells.
     *
     * @param id     the system or the program
     * @param system whether it is a system
     * @param era    the era whose number it is in
     */
    public record Listing(ResourceLocation id, boolean system, Era era) {

        /** What one costs, in emeralds, the world's settings counted. */
        public int emeralds() {
            final int at = Math.clamp(HardwareEra.seriesLevel(era), 0, PROGRAM.size() - 1);
            return Math.max(1, (int) Math.round(PROGRAM.get(at) * (system ? SYSTEM : 1) * CatalogueSettings.prices()));
        }

        /** The disks one of it is, all a system comes on; none when nothing goes by its id any more. */
        public List<ItemStack> disks() {
            if (system) {
                final OsDef os = OsRegistry.getOs(id);
                return os == null ? List.of() : InstallerStacks.disksOf(os);
            }
            final ItemStack disk = InstallerStacks.forProgram(id);
            return disk.isEmpty() ? List.of() : List.of(disk);
        }
    }
}
