/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.abandoned.AbandonedLoadouts;
import dev.jstech.computers.abandoned.AbandonedMachines;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Mainframe a working building or a Networked Village is laid with keeps cool: a cooler stands over its
 * processor, as over the processor of every computer laid beside it. With none the processor heats until the machine
 * stops, and the network the place was built round is down from the first minute.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AbandonedMainframeCoolingGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(2, 2, 2);

    private AbandonedMainframeCoolingGameTests() {
    }

    @GameTest(template = ARENA)
    public static void mainframeParts_ofEveryEraHoldACoolerForTheirProcessor(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        final List<Era> eras = new ArrayList<>(HardwareEra.WITH_PARTS);
        eras.add(HardwareEra.EXA);
        for (final Era era : eras) {
            CpuSpec processor = null;
            CoolerSpec cooler = null;
            for (final ItemStack part : AbandonedLoadouts.mainframeParts(era)) {
                processor = HardwareRegistry.cpu(part) != null ? HardwareRegistry.cpu(part) : processor;
                cooler = HardwareRegistry.cooler(part) != null ? HardwareRegistry.cooler(part) : cooler;
            }
            if (processor == null || cooler == null) {
                wrong.add(era.path() + (processor == null ? " has no processor" : " has no cooler"));
            } else if (cooler.kind() != CoolerSpec.Kind.STOCK || cooler.era() != era) {
                wrong.add(era.path() + ": not the cooler its processors come with but " + cooler);
            } else if (CaseCooling.MAINFRAME.budgetWatts(List.of(cooler), List.of()) < processor.tdpWatts()) {
                wrong.add(era.path() + ": the cabinet and " + cooler + " under a processor of "
                        + processor.tdpWatts() + " W");
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every era's Mainframe keeps its processor cool: " + wrong);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void mainframe_laidInAWorkingBuildingHasItsCoolerSeated(final GameTestHelper helper) {
        final BlockState state = ComputingModule.MAINFRAME.get().defaultBlockState();
        final CompoundTag mark = new CompoundTag();
        mark.putString("machine", "mainframe");
        final StructureTemplate.StructureBlockInfo laid = AbandonedMachines.machine(helper.getLevel(),
                new StructureTemplate.StructureBlockInfo(helper.absolutePos(AT), state, null), mark,
                HardwareEra.STANDARD, true, AbandonedLoadouts::disk, new StructurePlaceSettings());
        helper.assertTrue(laid.nbt() != null, "the Mainframe is laid with what it holds");
        helper.setBlock(AT, state);
        if (!(helper.getBlockEntity(AT) instanceof AbstractCabinetComputerBlockEntity mainframe)) {
            throw new IllegalStateException("no Mainframe at " + AT);
        }
        mainframe.loadWithComponents(laid.nbt(), helper.getLevel().registryAccess());
        final ItemStack processor = mainframe.getInventory().getStackInSlot(
                AbstractCabinetComputerBlockEntity.CPU_SLOTS_START);
        final ItemStack cooler = mainframe.getInventory().getStackInSlot(
                AbstractCabinetComputerBlockEntity.COOLER_SLOTS_START);
        helper.assertTrue(HardwareRegistry.cpu(processor) != null, "a processor stands in its first socket");
        helper.assertTrue(HardwareRegistry.cooler(cooler) != null || HardwareRegistry.cpu(processor).design()
                .heatSinkWatts() > 0, "and a cooler over it; the seat holds " + cooler);
        helper.succeed();
    }
}
