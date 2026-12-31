/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The Storage Module's: how much its disks hold and how full each is. Its figures are each bay's fullness, -1 empty. */
final class StorageReadings {

    /** A bay past this many hundredths is one to look at. */
    static final int FULL = 85;

    private StorageReadings() {
    }

    static ModuleReadings of(final PartsModuleBlockEntity module,
                             @Nullable final AbstractModularCabinetBlockEntity mainframe, final long now) {
        long holds = 0L;
        long used = 0L;
        int there = 0;
        int fullest = -1;
        final List<Integer> figures = new ArrayList<>();
        final List<Text> words = new ArrayList<>();
        for (int bay = 0; bay < module.places(); bay++) {
            final ItemStack disk = module.part(bay);
            if (disk.isEmpty()) {
                figures.add(-1);
                words.add(ModuleWindowTexts.EMPTY.text());
                continue;
            }
            final long size = DiskPartitions.layout(disk).diskMb();
            final long full = usedMb(disk);
            there++;
            holds += size;
            used += full;
            figures.add((int) Math.min(100L, Math.round(full * 100.0 / Math.max(1L, size))));
            words.add(Text.literal(DiskSizes.said(size)));
            fullest = fullest < 0 || figures.get(bay) > figures.get(fullest) ? bay : fullest;
        }
        final int share = fullest < 0 ? 0 : figures.get(fullest);
        final String array = mainframe == null ? "" : arrayOf(module, mainframe, now);
        final List<Fact> facts = List.of(
                Fact.of(ModuleWindowTexts.IN_IT, ModuleWindowTexts.OF.with(there, module.places())),
                Fact.of(ModuleWindowTexts.HOLDS, Text.literal(DiskSizes.said(holds))),
                Fact.of(ModuleWindowTexts.USED, Text.literal(DiskSizes.said(used))),
                Fact.of(ModuleWindowTexts.ARRAY, array.isEmpty() ? ModuleWindowTexts.NONE.text() : Text.literal(array),
                        array.isEmpty() ? Tone.DIM : Tone.ACCENT),
                Fact.of(ModuleWindowTexts.FULLEST, fullest < 0 ? ModuleWindowTexts.NONE.text()
                        : ModuleWindowTexts.BAY_AT.with(fullest + 1, share), fullest < 0 ? Tone.DIM
                        : share >= FULL ? Tone.AMBER : Tone.PLAIN));
        final int free = module.places() - there;
        final Text title = there == 0 ? ModuleWindowTexts.NO_DISK.text()
                : share >= FULL ? ModuleWindowTexts.BAY_FULL.with(fullest + 1, share)
                : free == 0 ? ModuleWindowTexts.BAYS_TAKEN.text()
                : ModuleWindowTexts.BAYS_FREE.with(free, module.places());
        final Text note = (there == 0 ? ModuleWindowTexts.NO_DISK_NOTE : share >= FULL
                ? ModuleWindowTexts.BAY_FULL_NOTE : ModuleWindowTexts.BAYS_NOTE).text();
        return new ModuleReadings(ModuleReader.state(mainframe), ModuleReader.tone(mainframe), facts, title, note,
                there > 0 && share >= FULL ? Tone.AMBER : Tone.DIM, figures, words);
    }

    /* What is taken of a disk, partition by partition, in megabytes. */
    private static long usedMb(final ItemStack disk) {
        long used = 0L;
        for (final PartitionEntry partition : DiskPartitions.layout(disk).partitions()) {
            if (partition.holdsData()) {
                used += partition.sizeMb() - DiskPartitions.freeMbOf(DiskPartitions.view(disk, partition.number()));
            }
        }
        return used;
    }

    /* The first of the system's arrays that has one of these disks in it, by its name; empty for none. */
    private static String arrayOf(final PartsModuleBlockEntity module,
                                  final AbstractModularCabinetBlockEntity mainframe, final long now) {
        final List<MdArrays.View> arrays = MdArrays.views(mainframe, now);
        if (arrays.isEmpty()) {
            return "";
        }
        final LinuxDisks names = DiskTools.linuxDisks(mainframe);
        int index = 0;
        for (int slot = 0; slot < mainframe.diskSlots(); slot++) {
            final ItemStack disk = mainframe.diskInSlot(slot);
            if (!DriveVolumes.isDisk(disk)) {
                continue;
            }
            final String device = names.name(index++);
            for (int bay = 0; bay < module.places(); bay++) {
                if (module.part(bay) != disk) {
                    continue;
                }
                for (final MdArrays.View array : arrays) {
                    if (array.members().stream().anyMatch(one -> LinuxDisks.diskOf(one.device()).equals(device))) {
                        return array.name();
                    }
                }
            }
        }
        return "";
    }
}
