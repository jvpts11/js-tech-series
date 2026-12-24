/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.MediaDevices;
import dev.jstech.computers.block.ExtendedCdDriveBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.core.energy.EnergyProtection;
import dev.jstech.core.machine.MachineWrench;
import dev.jstech.tests.JsTests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a block of more than one block gives back as it goes: itself, once, however it goes, and what was put in it. A
 * CD tower broken at either half, a CDU broken with a fuse in it, a CDU a wrench takes whole and one a mod that
 * carries blocks takes away with all it holds.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BrokenOnceGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(2, 1, 2);

    private BrokenOnceGameTests() {
    }

    @GameTest(template = ARENA)
    public static void cdTower_brokenAtItsFoot_dropsOnce(final GameTestHelper helper) {
        tower(helper);
        helper.getLevel().destroyBlock(helper.absolutePos(AT), true);
        oneOf(helper, MediaDevices.LEGACY_EXTENDED_CD_DRIVE.get().asItem());
    }

    @GameTest(template = ARENA)
    public static void cdTower_brokenAtItsHead_dropsOnce(final GameTestHelper helper) {
        tower(helper);
        helper.getLevel().destroyBlock(helper.absolutePos(AT.above()), true);
        oneOf(helper, MediaDevices.LEGACY_EXTENDED_CD_DRIVE.get().asItem());
    }

    @GameTest(template = ARENA)
    public static void cdu_brokenWithAFuseInIt_givesTheFuseBack(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final Item fuse = fuse(cdu);
        helper.getLevel().destroyBlock(cdu.getBlockPos(), true);
        helper.assertItemEntityCountIs(fuse, AT, 6.0, 1);
        oneOf(helper, CoolingPlant.CDU.get().asItem());
    }

    @GameTest(template = ARENA)
    public static void cdu_takenWholeByAWrench_leavesNoneBehind(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        fuse(cdu);
        final FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        helper.assertTrue(MachineWrench.takeWhole(player, cdu), "the wrench takes it");
        helper.assertTrue(player.getInventory().countItem(CoolingPlant.CDU.get().asItem()) == 1, "into the inventory");
        helper.assertTrue(helper.getEntities(EntityType.ITEM).stream()
                .noneMatch(item -> near(helper, item)), "and nothing of it lies on the ground");
        helper.succeed();
    }

    /** A mod that carries blocks takes the block entity away first, with all it holds, and the block after it. */
    @GameTest(template = ARENA)
    public static void cdu_liftedWithAllItHolds_leavesNoneBehind(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        helper.getLevel().removeBlockEntity(cdu.getBlockPos());
        helper.getLevel().removeBlock(cdu.getBlockPos(), false);
        helper.assertTrue(helper.getEntities(EntityType.ITEM).stream()
                .noneMatch(item -> near(helper, item)), "it is carried, so none drops");
        helper.succeed();
    }

    private static void tower(final GameTestHelper helper) {
        final BlockState foot = MediaDevices.LEGACY_EXTENDED_CD_DRIVE.get().defaultBlockState()
                .setValue(ExtendedCdDriveBlock.HALF, DoubleBlockHalf.LOWER);
        helper.setBlock(AT, foot);
        helper.getLevel().setBlock(helper.absolutePos(AT.above()), foot.setValue(ExtendedCdDriveBlock.HALF,
                DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    private static CduBlockEntity cdu(final GameTestHelper helper) {
        final BlockPos at = helper.absolutePos(AT);
        final BlockState state = CoolingPlant.CDU.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.getLevel().setBlock(at, state, Block.UPDATE_ALL);
        CoolingPlant.CDU.get().setPlacedBy(helper.getLevel(), at, state, null, ItemStack.EMPTY);
        helper.assertTrue(helper.getLevel().getBlockEntity(at) instanceof CduBlockEntity
                && !helper.getLevel().getBlockState(ServerRackStructure.at(at, Direction.NORTH, 1, 0, 0)).isAir(),
                "the CDU stands whole");
        return (CduBlockEntity) helper.getLevel().getBlockEntity(at);
    }

    /* Puts a fuse in the CDU's protection bay and gives back which. */
    private static Item fuse(final CduBlockEntity cdu) {
        final EnergyProtection protection = cdu.power().protection();
        for (final Item item : BuiltInRegistries.ITEM) {
            final ItemStack one = new ItemStack(item);
            if (protection.slots().isItemValid(0, one)) {
                protection.slots().setStackInSlot(0, one);
                return item;
            }
        }
        throw new IllegalStateException("no fuse fits a CDU");
    }

    private static boolean near(final GameTestHelper helper, final ItemEntity item) {
        return item.blockPosition().closerThan(helper.absolutePos(AT), 8);
    }

    private static void oneOf(final GameTestHelper helper, final Item item) {
        helper.assertItemEntityCountIs(item, AT, 6.0, 1);
        helper.succeed();
    }
}
