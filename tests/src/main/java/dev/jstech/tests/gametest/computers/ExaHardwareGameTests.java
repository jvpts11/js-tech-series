/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.block.OpticalPort;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.tests.JsTests;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Exa's hardware (computers/docs/design/servers-and-racks.md, computers/docs/design/network.md): its racks seat its
 * servers and equipment, which no older rack does, and its boards carry the optical port themselves, where an older
 * board needs a card.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ExaHardwareGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos RACK = new BlockPos(2, 1, 2);

    private ExaHardwareGameTests() {
    }

    @GameTest(template = ARENA)
    public static void exaRack_seatsTheExasServersAndEquipment(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = place(helper, ComputingModule.EXA_SERVER_RACK.get());
        helper.assertTrue(rack.acceptsChassis(new ItemStack(ComputingModule.EXA_SERVER.get())), "an Exa server");
        helper.assertTrue(rack.acceptsChassis(new ItemStack(ComputingModule.EXA_STORAGE_SERVER.get())),
                "an Exa storage server");
        helper.assertTrue(rack.acceptsChassis(new ItemStack(ComputingModule.EXA_TAPE_LIBRARY.get())),
                "its tape library");
        helper.assertTrue(rack.acceptsChassis(new ItemStack(ComputingModule.CXL_SWITCH.get())), "its CXL Switch");
        helper.assertTrue(rack.acceptsChassis(new ItemStack(ComputingModule.ADVANCED_SERVER.get())),
                "and an older server");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void olderRack_seatsNoneOfTheExas(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = place(helper, ComputingModule.ADVANCED_SERVER_RACK.get());
        helper.assertFalse(rack.acceptsChassis(new ItemStack(ComputingModule.EXA_SERVER.get())), "no Exa server");
        helper.assertFalse(rack.acceptsChassis(new ItemStack(ComputingModule.CXL_MEMORY_POOL.get())),
                "no CXL Memory Pool");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void exaBoard_opensTheOpticalPortWithoutACard(final GameTestHelper helper) {
        helper.assertTrue(OpticalPort.opens(bare(ExaBoards.MOTHERBOARD_ATX_EXA_1954.get())),
                "an Exa board carries the optical port itself");
        helper.assertFalse(OpticalPort.opens(bare(ComputingModule.MOTHERBOARD_EEB_S_2011.get())),
                "a Standard board needs its network card");
        helper.succeed();
    }

    /* A build of {@code board} alone, with a supply and nothing in its slots. */
    private static ComputerBuild bare(final ItemLike board) {
        final MotherboardSpec spec = HardwareRegistry.board(new ItemStack(board));
        final PsuSpec psu = HardwareRegistry.psu(new ItemStack(ComputingModule.PSU_650G.get()));
        if (spec == null || psu == null) {
            throw new IllegalStateException("no spec for " + board);
        }
        return new ComputerBuild(spec, List.of(), List.of(), List.of(), psu);
    }

    /* The rack {@code block}, facing north, raised whole as a player's placing raises it. */
    private static ServerRackBlockEntity place(final GameTestHelper helper, final Block block) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(RACK, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(RACK), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + RACK);
        }
        return rack;
    }
}
