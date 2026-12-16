/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.HouseBoards;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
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
 * The makers' own machines (computers/docs/design/computers.md, computers/docs/design/network.md): Sun's Netra and
 * Pakard's Integrum cx gateways take their house's server board of their era and no other maker's, and the makers'
 * Mainframes take the later boards of their line, as the real cabinets took their later cells.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HouseMachinesGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos GATEWAY = new BlockPos(2, 1, 2);

    private HouseMachinesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void sunNetra_takesSunsBoardAndNoOther(final GameTestHelper helper) {
        final ComputerDef netra = gateway(helper, ComputingModule.SUN_NETRA_T1.get()).computer();
        helper.assertTrue(netra.era().equals(HardwareEra.VINTAGE), "the Netra T1 is of the Vintage");
        helper.assertTrue(netra.takesBoard(board(HouseParts.SUN_BOARD_PCI.get())), "it takes Sun's PCI board");
        helper.assertFalse(netra.takesBoard(board(HouseParts.PAKARD_BOARD_ZX1.get())), "and no board of Pakard's");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void pakardIntegrum_takesPakardsBoardOfItsEra(final GameTestHelper helper) {
        final ComputerDef integrum = gateway(helper, ComputingModule.PAKARD_INTEGRUM_CX2600.get()).computer();
        helper.assertTrue(integrum.era().equals(HardwareEra.LEGACY), "the cx2600 is of the Legacy");
        helper.assertTrue(integrum.takesBoard(board(HouseParts.PAKARD_BOARD_ZX1.get())), "it takes Pakard's zx1");
        helper.assertFalse(integrum.takesBoard(board(HouseParts.PAKARD_BOARD_ZX2.get())),
                "and not the next era's zx2, which is the cx2620's");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void hyperdome_takesTheLaterCellsOfItsLine(final GameTestHelper helper) {
        final ComputerDef hyperdome = MainframeBlockEntity.house(HardwareEra.LEGACY, HouseBoards.PAKARD_HYPERDOME);
        helper.assertTrue(hyperdome.takesBoard(board(HouseParts.PAKARD_BOARD_SX1000_CELL.get())),
                "the Hyperdome takes its own sx1000 cell");
        helper.assertTrue(hyperdome.takesBoard(board(HouseParts.PAKARD_BOARD_SX2000_CELL.get())),
                "and the later sx2000");
        final ComputerDef hyperdome2 = MainframeBlockEntity.house(HardwareEra.TRANSITION,
                HouseBoards.PAKARD_HYPERDOME_2);
        helper.assertFalse(hyperdome2.takesBoard(board(HouseParts.PAKARD_BOARD_SX2000_CELL.get())),
                "the Hyperdome 2 takes no cell of the Hyperdome's line");
        helper.assertFalse(MainframeBlockEntity.computer(HardwareEra.LEGACY)
                        .takesBoard(board(HardwareItems.MOTHERBOARD_MTX_T.get())),
                "a Mainframe of no maker's line takes its own era's board alone");
        helper.succeed();
    }

    /* The gateway {@code block}, facing north, raised whole as a player's placing raises it. */
    private static WanGatewayBlockEntity gateway(final GameTestHelper helper, final Block block) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(GATEWAY, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(GATEWAY), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(GATEWAY) instanceof WanGatewayBlockEntity gateway)) {
            throw new IllegalStateException("no WAN gateway at " + GATEWAY);
        }
        return gateway;
    }

    private static MotherboardSpec board(final ItemLike item) {
        final MotherboardSpec spec = HardwareRegistry.board(new ItemStack(item));
        if (spec == null) {
            throw new IllegalStateException("no board spec for " + item);
        }
        return spec;
    }
}
