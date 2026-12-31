/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The installation media as stacks: a blank medium of the right format with a system or a program written on it.
 * The creative tabs make theirs here, and so does anything else that hands a player an installer, such as a modpack's
 * recipe, so an installer made anywhere is the same stack.
 */
public final class InstallerStacks {

    private InstallerStacks() {
    }

    /** The installer of the system registered as {@code osId}, or an empty stack when no system is. */
    public static ItemStack forSystem(final ResourceLocation osId) {
        final OsDef os = OsRegistry.getOs(osId);
        return os == null ? ItemStack.EMPTY : forSystem(os);
    }

    /** The installer of {@code os}, on the medium of the era it first runs in; its first disk, if it comes on several. */
    public static ItemStack forSystem(final OsDef os) {
        return stamped(InstallMedia.forSystem(os.minEra()), MediaKind.OS_INSTALL, os.id());
    }

    /**
     * Every disk of the installer of {@code os}, in the order it reads them: the one medium of most systems, or each
     * of the floppies of one that comes on several, the Quince System's three among them; then, for a system that also
     * comes on a disc to be installed by hand from, that one.
     */
    public static List<ItemStack> disksOf(final OsDef os) {
        final int count = Math.max(1, os.installerStyle().disks().size());
        final List<ItemStack> disks = new ArrayList<>(count);
        for (int part = 1; part <= count; part++) {
            final ItemStack disk = forSystem(os);
            MediaItem.setPart(disk, part);
            disks.add(disk);
        }
        final ItemStack byHand = byHand(os);
        if (!byHand.isEmpty()) {
            disks.add(byHand);
        }
        return disks;
    }

    /**
     * The second disc of a system that comes on two, as NixOS does: the one that starts at a prompt, from which it is
     * installed by hand. An empty stack for a system that has none.
     */
    public static ItemStack byHand(final OsDef os) {
        if (os.installMode() != InstallMode.GUIDED || LiveMedium.distroOf(os.id()) == null) {
            return ItemStack.EMPTY;
        }
        final ItemStack disc = forSystem(os);
        disc.set(ComputingComponents.MEDIA_BY_HAND.get(), Unit.INSTANCE);
        return disc;
    }

    /**
     * The installer of the program registered as {@code programId}, or an empty stack when no program is or when it
     * is not one a player installs, such as a program every computer ships with.
     */
    public static ItemStack forProgram(final ResourceLocation programId) {
        final ProgramSpec program = OsRegistry.getProgram(programId);
        return program == null || !program.installable() ? ItemStack.EMPTY : forProgram(program);
    }

    /** The installer of {@code program}, on the medium of its era and kind. */
    public static ItemStack forProgram(final ProgramSpec program) {
        return stamped(InstallMedia.forProgram(program.era(), program.kind()), MediaKind.PROGRAM_INSTALL,
                program.id());
    }

    /** The blank medium item of a physical format, to write an installer onto. */
    public static Item blank(final MediaFormat format) {
        return switch (format) {
            case FLOPPY -> ComputingModule.FLOPPY_DISK.get();
            case CD -> ComputingModule.CD_ROM.get();
            case DVD -> ComputingModule.DVD_ROM.get();
            case USB -> ComputingModule.USB_FLASH_DRIVE.get();
            case BLU_RAY -> ComputingModule.BD_ROM.get();
        };
    }

    /** The same installer, marked as found in an abandoned building. */
    public static ItemStack found(final ItemStack installer) {
        if (!installer.isEmpty()) {
            installer.set(ComputingComponents.MEDIA_FOUND.get(), Unit.INSTANCE);
        }
        return installer;
    }

    /** Whether an installer was found in an abandoned building. */
    public static boolean isFound(final ItemStack installer) {
        return installer.has(ComputingComponents.MEDIA_FOUND.get());
    }

    private static ItemStack stamped(final MediaFormat format, final MediaKind kind, final ResourceLocation payload) {
        final ItemStack medium = new ItemStack(blank(format));
        MediaItem.setKind(medium, kind);
        MediaItem.setPayload(medium, payload);
        return medium;
    }
}
