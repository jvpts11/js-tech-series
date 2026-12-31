/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.mainframe.AbstractMainframeModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Mainframe's modules (computers/docs/design/computers.md): each docks along either side of a Mainframe of its own
 * style, in a row from the cabinet out, four a side at most; a module of another style, or past the fourth, docks
 * nowhere.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MainframeModuleGameTests {

    private static final String ARENA = "wan";
    private static final BlockPos MAINFRAME = new BlockPos(7, 1, 4);
    private static final Direction FACING = Direction.NORTH;
    private static final int SETTLE = 4;

    private MainframeModuleGameTests() {
    }

    @GameTest(template = ARENA)
    public static void modules_dockAlongBothSidesOfTheirStyle(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockPos left = place(helper, MainframeSide.LEFT, 1, MainframeModuleKind.IO, MainframeStyle.STANDARD);
        final BlockPos right = place(helper, MainframeSide.RIGHT, 1, MainframeModuleKind.STORAGE,
                MainframeStyle.STANDARD);
        helper.runAfterDelay(SETTLE, () -> {
            helper.assertTrue(module(helper, left).isDocked() && module(helper, left).row() == MainframeSide.LEFT,
                    "the I/O Module docks on the left");
            helper.assertTrue(module(helper, right).isDocked() && module(helper, right).row() == MainframeSide.RIGHT,
                    "the Storage Module on the right");
            helper.assertTrue(MainframeModuleChain.row(helper.getLevel(), mainframe, MainframeSide.LEFT).size() == 1
                    && MainframeModuleChain.row(helper.getLevel(), mainframe, MainframeSide.RIGHT).size() == 1,
                    "a module in each row");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void modules_dockFourASideAtMost(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        BlockPos fifth = null;
        for (int n = 1; n <= MainframeModuleStructure.MOST_A_SIDE + 1; n++) {
            fifth = place(helper, MainframeSide.LEFT, n, MainframeModuleKind.STORAGE, MainframeStyle.STANDARD);
        }
        final BlockPos last = fifth;
        helper.runAfterDelay(SETTLE, () -> {
            helper.assertTrue(MainframeModuleChain.row(helper.getLevel(), mainframe, MainframeSide.LEFT).size()
                    == MainframeModuleStructure.MOST_A_SIDE, "four modules in the row");
            helper.assertFalse(module(helper, last).isDocked(), "the fifth docks nowhere");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void module_ofAnotherStyleDocksNowhere(final GameTestHelper helper) {
        NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockPos advanced = place(helper, MainframeSide.LEFT, 1, MainframeModuleKind.IO,
                MainframeStyle.ADVANCED);
        helper.runAfterDelay(SETTLE, () -> {
            helper.assertFalse(module(helper, advanced).isDocked(),
                    "an Advanced module docks on no Standard Mainframe");
            helper.succeed();
        });
    }

    /** A WAN Gateway Computer takes the same modules along both its sides, though it is wider to its left. */
    @GameTest(template = ARENA)
    public static void modules_dockOnAWanGatewayToo(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = NetworkFixtures.formRunningGateway(
                TestWorldBuilder.forGameTest(helper), MAINFRAME, FACING);
        final WanGatewayBlock block = ComputingModule.WAN_GATEWAY.get();
        final BlockPos left = raise(helper, MainframeModuleStructure.place(MAINFRAME, FACING, MainframeSide.LEFT, 1,
                block.blocksOut(MainframeSide.LEFT)), MainframeModuleKind.IO, MainframeStyle.STANDARD);
        final BlockPos right = raise(helper, MainframeModuleStructure.place(MAINFRAME, FACING, MainframeSide.RIGHT, 1,
                block.blocksOut(MainframeSide.RIGHT)), MainframeModuleKind.STORAGE, MainframeStyle.STANDARD);
        helper.runAfterDelay(SETTLE, () -> {
            helper.assertTrue(module(helper, left).isDocked() && module(helper, right).isDocked(),
                    "a module docks on each side of it");
            helper.assertTrue(MainframeModuleChain.row(helper.getLevel(), gateway, MainframeSide.LEFT).size() == 1
                    && MainframeModuleChain.row(helper.getLevel(), gateway, MainframeSide.RIGHT).size() == 1,
                    "and each is in the gateway's own row");
            helper.succeed();
        });
    }

    /* The module of {@code kind} and {@code style}, raised whole at the {@code n}th place of the {@code side} row. */
    private static BlockPos place(final GameTestHelper helper, final MainframeSide side, final int n,
                                  final MainframeModuleKind kind, final MainframeStyle style) {
        return raise(helper, MainframeModuleStructure.place(MAINFRAME, FACING, side, n), kind, style);
    }

    private static BlockPos raise(final GameTestHelper helper, final BlockPos at, final MainframeModuleKind kind,
                                  final MainframeStyle style) {
        final MainframeModuleBlock block = block(kind, style);
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, FACING);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        return at;
    }

    private static MainframeModuleBlock block(final MainframeModuleKind kind, final MainframeStyle style) {
        final MainframeModuleBlock block = MainframeModules.block(kind, style);
        if (block == null) {
            throw new IllegalStateException("no " + kind + " module of " + style);
        }
        return block;
    }

    private static AbstractMainframeModuleBlockEntity module(final GameTestHelper helper, final BlockPos at) {
        if (!(helper.getBlockEntity(at) instanceof AbstractMainframeModuleBlockEntity module)) {
            throw new IllegalStateException("no module at " + at);
        }
        return module;
    }
}
