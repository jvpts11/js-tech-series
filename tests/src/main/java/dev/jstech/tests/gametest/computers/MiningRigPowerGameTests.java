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
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.tests.JsTests;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A Mining Computer's four supplies (computers/docs/design/teracoin.md): their watts add up and its cards are shared
 * among them from the left; one that comes out, fails or is asked for too much turns off the cards it feeds and no
 * others; the first feeds the board too, so the rig stops without it; and a rig with one supply, as every rig had
 * before, runs all of its cards on it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MiningRigPowerGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos RIG = new BlockPos(3, 2, 3);
    private static final int SETTLE = 5;
    private static final int PATIENT = 200;
    /** Worn past its last hour: a supply that gives nothing any more. */
    private static final float FAILED = 1f;

    private MiningRigPowerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void supplies_addTheirWattsAndShareTheCards(final GameTestHelper helper) {
        final MiningComputerBlockEntity rig = rig(helper, 1);
        helper.assertFalse(rig.buildValid(), "one supply of 850 W does not hold six cards of 180 W");
        rig.supplies().setStackInSlot(0, supply());
        rig.supplies().setStackInSlot(1, supply());
        helper.assertTrue(rig.buildValid(), "three do");
        helper.assertTrue(rig.psuWatts() == 3 * 850, "their watts add up; got " + rig.psuWatts());
        rig.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rig.isRunning(), "the rig runs");
                    final RigPower power = rig.sharing();
                    helper.assertTrue(power.feeders().equals(List.of(0, 0, 1, 1, 2, 2)),
                            "the cards are shared from the left, two to each; got " + power.feeders());
                    helper.assertTrue(power.loads().get(1) == 360 && power.loads().get(0) > 360,
                            "the first gives the board its watts too; got " + power.loads());
                    helper.assertTrue(rig.currentBuild().gpus().size() == 6, "every card works");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void supplyTakenOut_turnsOffItsCardsAlone(final GameTestHelper helper) {
        final MiningComputerBlockEntity rig = rig(helper, 3);
        final long[] whole = new long[1];
        rig.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    whole[0] = rig.hashrate();
                    rig.supplies().setStackInSlot(0, ItemStack.EMPTY);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rig.isRunning(), "the rig goes on with the second supply out");
                    helper.assertTrue(rig.currentBuild().gpus().size() == 4, "without the two cards it fed; got "
                            + rig.currentBuild().gpus().size());
                    helper.assertTrue(!rig.sharing().feeds(2) && !rig.sharing().feeds(3) && rig.sharing().feeds(4),
                            "the third and the fourth, and no others; got " + rig.sharing());
                    helper.assertTrue(rig.hashrate() < whole[0], "so it hashes less");
                    rig.supplies().setStackInSlot(0, supply());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rig.isRunning() && rig.hashrate() == whole[0],
                            "with a supply back in its place they work again");
                    rig.supplies().setStackInSlot(0, ItemStack.EMPTY);
                    rig.togglePower();
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(
                        rig.sharing().feeders().equals(List.of(0, 0, 0, 2, 2, 2)),
                        "switched off, it shares its cards among the two it has; got " + rig.sharing().feeders()))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void firstSupplyTakenOut_stopsTheRig(final GameTestHelper helper) {
        final MiningComputerBlockEntity rig = rig(helper, 3);
        rig.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rig.isRunning(), "the rig runs");
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.PSU_SLOT, ItemStack.EMPTY);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertFalse(rig.isRunning(),
                        "with nothing to feed its board it stops"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void supplyThatFailed_turnsOffItsCardsAlone(final GameTestHelper helper) {
        final MiningComputerBlockEntity rig = rig(helper, 3);
        final ItemStack worn = supply();
        PsuConditions.set(worn, new PsuCondition(1f, List.of(FAILED)));
        rig.supplies().setStackInSlot(1, worn);
        rig.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rig.isRunning(), "the rig runs with its third supply failed");
                    helper.assertTrue(rig.currentBuild().gpus().size() == 4 && !rig.sharing().works(2),
                            "without the two cards that one feeds; got " + rig.sharing());
                    helper.assertTrue(rig.psuWatts() == 2 * 850, "the other two give their watts; got "
                            + rig.psuWatts());
                })
                .thenSucceed();
    }

    /* A rig of an older world has its one supply in the first place, and every card on it. */
    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void oneSupply_feedsEveryCardItHolds(final GameTestHelper helper) {
        final MiningComputerBlockEntity rig = rig(helper, 1);
        for (int riser = 3; riser < rig.riserCount(); riser++) {
            rig.unseat(riser);
        }
        rig.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rig.isRunning() && rig.currentBuild().gpus().size() == 3,
                            "three cards run on one supply");
                    helper.assertTrue(rig.sharing().feeders().equals(List.of(0, 0, 0, 0, 0, 0)),
                            "which feeds them all; got " + rig.sharing().feeders());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void brokenRig_dropsTheSuppliesBesideTheFirst(final GameTestHelper helper) {
        rig(helper, 4);
        helper.getLevel().destroyBlock(helper.absolutePos(RIG), true);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    int fallen = 0;
                    for (final ItemEntity item : helper.getEntities(EntityType.ITEM)) {
                        fallen += item.getItem().is(HardwareItems.PSU_850G.get()) ? item.getItem().getCount() : 0;
                    }
                    helper.assertTrue(fallen == 3, "three fall beside the rig, which keeps the first; got " + fallen);
                })
                .thenSucceed();
    }

    /* A Standard rig with everything it takes, a card on every riser and so many supplies from the first on. */
    private static MiningComputerBlockEntity rig(final GameTestHelper helper, final int supplies) {
        helper.setBlock(RIG, ComputingModule.MINING_COMPUTER_STANDARD.get());
        final MiningComputerBlockEntity rig = (MiningComputerBlockEntity) helper.getBlockEntity(RIG);
        rig.getHardware().setStackInSlot(MiningComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_MNG_STANDARD.get()));
        rig.getHardware().setStackInSlot(MiningComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_G3258.get()));
        rig.getHardware().setStackInSlot(MiningComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR3_4096.get()));
        rig.getHardware().setStackInSlot(MiningComputerBlockEntity.DISK_SLOT,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        for (int place = 0; place < supplies; place++) {
            if (place == 0) {
                rig.getHardware().setStackInSlot(MiningComputerBlockEntity.PSU_SLOT, supply());
            } else {
                rig.supplies().setStackInSlot(place - 1, supply());
            }
        }
        for (int riser = 0; riser < rig.riserCount(); riser++) {
            rig.risers().setStackInSlot(riser, new ItemStack(HardwareItems.MINING_RISER_STANDARD.get()));
            helper.assertTrue(rig.seat(riser, new ItemStack(HardwareItems.GPU_VERTEX_GTX_1080.get())),
                    "a card stands on riser " + riser);
        }
        return rig;
    }

    private static ItemStack supply() {
        return new ItemStack(HardwareItems.PSU_850G.get());
    }
}
