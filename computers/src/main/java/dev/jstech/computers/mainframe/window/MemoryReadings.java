/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.database.IndexMemory;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The Memory Expansion Module's: how much it adds, and how much of the network's index lies in memory. */
final class MemoryReadings {

    private static final int MB_PER_ITEM = 4;
    private static final int WHOLE = 100;

    private MemoryReadings() {
    }

    static ModuleReadings of(final PartsModuleBlockEntity module,
                             @Nullable final AbstractModularCabinetBlockEntity mainframe) {
        int sticks = 0;
        int watts = 0;
        Text kind = ModuleWindowTexts.NONE.text();
        for (final ItemStack stack : module.held()) {
            final RamSpec stick = HardwareRegistry.ram(stack);
            if (stick != null) {
                sticks++;
                watts += stick.tdpWatts();
                kind = stick.generation().label();
            }
        }
        final IndexMemory.State index = mainframe == null ? IndexMemory.State.EMPTY : mainframe.indexMemory();
        final int share = index.neededBytes() <= 0L ? WHOLE
                : (int) Math.min(WHOLE, index.inMemoryBytes() * WHOLE / index.neededBytes());
        final boolean whole = share >= WHOLE;
        final List<Fact> facts = List.of(
                Fact.of(ModuleWindowTexts.IN_IT, ModuleWindowTexts.OF.with(sticks, module.places())),
                Fact.of(ModuleWindowTexts.ADDS, Text.literal(DiskSizes.said(module.memoryItems() * MB_PER_ITEM)),
                        sticks > 0 ? Tone.ACCENT : Tone.DIM),
                Fact.of(ModuleWindowTexts.KIND, kind, sticks > 0 ? Tone.PLAIN : Tone.DIM),
                Fact.of(ModuleWindowTexts.DRAWS, ModuleReader.watts(watts)),
                Fact.of(ModuleWindowTexts.INDEX, whole ? ModuleWindowTexts.INDEX_WHOLE.text()
                        : ModuleWindowTexts.INDEX_PART.with(share), whole ? Tone.GREEN : Tone.AMBER));
        final Text title = (!whole ? ModuleWindowTexts.INDEX_SPILLS : sticks == 0 ? ModuleWindowTexts.NO_MEMORY
                : ModuleWindowTexts.INDEX_FITS).text();
        return new ModuleReadings(ModuleReader.state(mainframe), ModuleReader.tone(mainframe), facts, title,
                ModuleWindowTexts.MEMORY_NOTE.text(), whole ? Tone.DIM : Tone.AMBER, List.of(), List.of());
    }
}
