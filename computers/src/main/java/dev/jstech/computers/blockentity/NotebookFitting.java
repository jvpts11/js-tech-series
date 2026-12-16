/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.notebook.FormworkPort;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.notebook.NotebookStorage;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The parts a notebook comes with from the factory, put in its seats the first time it is used: the SO-DIMMs nearest
 * the memory it was sold with, one to each seat, a disk of each seat's kind the size it was sold with or the least
 * the game makes, its soldered drives as disks in the seats after them, which no hand reaches, and a full battery of
 * its era, unless it runs on the mains alone.
 */
final class NotebookFitting {

    /* The megabytes one item of a disk is, and of memory, as the desk parts count. */
    private static final long MB_PER_DISK_ITEM = 256L;
    private static final long MB_PER_MEMORY_ITEM = 4L;
    /* The cards a Formwork comes with in its four bays: two USB-C, a USB-A and an HDMI. */
    private static final List<FormworkPort> FACTORY_BAYS = List.of(FormworkPort.USB_C, FormworkPort.USB_C,
            FormworkPort.USB_A, FormworkPort.HDMI);

    /* Every SO-DIMM the game has, smallest first: read once, when a notebook first asks. */
    @Nullable
    private static List<Item> soDimms;

    private NotebookFitting() {
    }

    /** Puts the factory's parts into {@code machine}'s seats. */
    static void fit(final NotebookBlockEntity machine) {
        final NotebookModel model = machine.model();
        final ComputerHardwareLayout layout = machine.layout();
        final ItemStackHandler hardware = machine.getHardware();
        final int seats = model.memory().seats();
        final Item module = seats == 0 ? null
                : nearestSoDimm(NotebookParts.memoryGeneration(model.year()), model.memory().shippedMb() / seats);
        for (int i = 0; module != null && i < seats; i++) {
            hardware.setStackInSlot(layout.ramSlot(i), new ItemStack(module));
        }
        // The disks that swap in their seats, then those soldered to the board in the seats after them.
        final int soldered = fitDisks(model, layout, hardware, 0, true);
        fitDisks(model, layout, hardware, soldered, false);
        if (NotebookParts.wifiCard(model)) {
            hardware.setStackInSlot(layout.pcieStart(), new ItemStack(Notebooks.wifiCard(model.era())));
        }
        for (int i = 0; i < NotebookParts.expansionBays(model); i++) {
            machine.bays().setStackInSlot(i, new ItemStack(Notebooks.formworkCard(FACTORY_BAYS.get(i))));
        }
        if (!model.mainsOnly()) {
            machine.batterySeat().setStackInSlot(0, new ItemStack(Notebooks.battery(model.era())));
        }
    }

    /*
     * Puts a disk of each of {@code model}'s drives that swap, or of those soldered, the size it was sold with, into
     * the seats from {@code seat} on; a floppy drive takes no disk. Answers the seat after the last one filled.
     */
    private static int fitDisks(final NotebookModel model, final ComputerHardwareLayout layout,
                                final ItemStackHandler hardware, final int seat, final boolean swapping) {
        int next = seat;
        for (final NotebookStorage storage : model.storage()) {
            final StorageTier tier = storage.kind().tier();
            if (tier == null || storage.kind().swaps() != swapping) {
                continue;
            }
            final ItemStack disk = new ItemStack(ComputingModule.disk(tier, sizeFor(tier, storage.shippedMb())));
            for (int i = 0; i < storage.count(); i++) {
                hardware.setStackInSlot(layout.diskStart() + next++, disk.copy());
            }
        }
        return next;
    }

    /* The least size of {@code tier} holding {@code mb}, or its largest when none does. */
    private static DiskSize sizeFor(final StorageTier tier, final long mb) {
        final List<DiskSize> made = Arrays.stream(DiskSize.values()).filter(s -> s.comesAs(tier)).toList();
        return made.stream().filter(s -> s.capacityItems() * MB_PER_DISK_ITEM >= mb).findFirst()
                .orElse(made.getLast());
    }

    /* The SO-DIMM of {@code generation} whose size is nearest {@code mb}; null when the game has none of it. */
    @Nullable
    private static Item nearestSoDimm(final RamGeneration generation, final long mb) {
        return soDimms().stream().filter(item -> spec(item).generation().equals(generation))
                .min(Comparator.comparingLong(item -> Math.abs(spec(item).bufferItems() * MB_PER_MEMORY_ITEM - mb)))
                .orElse(null);
    }

    private static List<Item> soDimms() {
        if (soDimms == null) {
            soDimms = BuiltInRegistries.ITEM.stream().filter(item -> {
                final RamSpec ram = HardwareRegistry.ram(new ItemStack(item));
                return ram != null && ram.form() == RamForm.SO_DIMM;
            }).sorted(Comparator.comparingLong(item -> spec(item).bufferItems())).toList();
        }
        return soDimms;
    }

    private static RamSpec spec(final Item item) {
        return HardwareRegistry.ram(new ItemStack(item));
    }
}
