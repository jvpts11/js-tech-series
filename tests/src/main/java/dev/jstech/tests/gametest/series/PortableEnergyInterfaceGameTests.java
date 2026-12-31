/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.series;

import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.jstechseries.energy.AbstractPortableEnergyInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.BatteryBankBlockEntity;
import dev.jstech.core.jstechseries.energy.EnergyWay;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.energy.PortableEnergyInterfaces;
import dev.jstech.core.jstechseries.energy.PortableFeInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.PortableJeInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.energy.VoltageClass;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestEnergyEnds;
import dev.jstech.tests.testkit.TestCables;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The portable energy interfaces, beside Create: two facing each other across two blocks dock and pass energy from the
 * line behind one to the line behind the other, the way they are set; those of J's Energy only within one voltage
 * class, and FE's into the block at the back of the one that takes. Without Create there are none.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PortableEnergyInterfaceGameTests {

    private static final String ARENA = "wan";
    private static final BlockPos FULL = new BlockPos(1, 2, 3);
    private static final BlockPos NEAR_CABLE = new BlockPos(2, 2, 3);
    private static final BlockPos NEAR = new BlockPos(3, 2, 3);
    private static final BlockPos FAR = new BlockPos(6, 2, 3);
    private static final BlockPos FAR_CABLE = new BlockPos(7, 2, 3);
    private static final BlockPos DRY = new BlockPos(8, 2, 3);
    private static final int SETTLE = 6;
    private static final int GAP_SIXTEENTHS = 16;

    private PortableEnergyInterfaceGameTests() {
    }

    @GameTest(template = ARENA)
    public static void jeInterfaces_chargeOneBatteryFromAnother(final GameTestHelper helper) {
        if (PortableEnergyInterfaces.JE == null) {
            helper.succeed();
            return;
        }
        helper.setBlock(FULL, SharedEnergy.BATTERY.get());
        helper.setBlock(DRY, SharedEnergy.BATTERY.get());
        final BatteryBankBlockEntity full = helper.getBlockEntity(FULL);
        final BatteryBankBlockEntity dry = helper.getBlockEntity(DRY);
        full.store().setStored(SharedEnergy.BATTERY_CAPACITY);
        TestCables.lay(helper, NEAR_CABLE, SharedEnergy.INSULATED_COPPER_CABLE);
        TestCables.lay(helper, FAR_CABLE, SharedEnergy.INSULATED_COPPER_CABLE);
        final AbstractPortableEnergyInterfaceBlockEntity near = put(helper, NEAR, Direction.EAST,
                PortableEnergyInterfaces.JE.get());
        set(near, EnergyWay.GIVES);
        put(helper, FAR, Direction.WEST, PortableEnergyInterfaces.JE.get());
        helper.succeedWhen(() -> {
            helper.assertTrue(near.docked(), "the two dock across two blocks");
            helper.assertTrue(near.role() == EnergyWay.Role.GIVES, "the one set to give gives");
            helper.assertTrue(dry.store().stored() > 0L, "the battery behind the other charges");
            helper.assertTrue(full.store().stored() < SharedEnergy.BATTERY_CAPACITY, "from the first");
            final long all = full.store().stored() + dry.store().stored() + je(helper, NEAR).store().stored()
                    + je(helper, FAR).store().stored();
            helper.assertTrue(all <= SharedEnergy.BATTERY_CAPACITY, "and no energy is made on the way: " + all);
        });
    }

    @GameTest(template = ARENA)
    public static void jeInterfaces_ofTwoVoltagesDoNotDock(final GameTestHelper helper) {
        if (PortableEnergyInterfaces.JE == null) {
            helper.succeed();
            return;
        }
        final AbstractPortableEnergyInterfaceBlockEntity near = put(helper, NEAR, Direction.EAST,
                PortableEnergyInterfaces.JE.get());
        final AbstractPortableEnergyInterfaceBlockEntity far = put(helper, FAR, Direction.WEST,
                PortableEnergyInterfaces.JE.get());
        meetMedium(helper, NEAR, Direction.WEST);
        helper.assertTrue(je(helper, NEAR).voltageClass() == VoltageClass.MEDIUM,
                "a medium voltage line at its back makes it one of medium voltage, and burns nothing");
        helper.runAfterDelay(SETTLE, () -> {
            helper.assertFalse(near.docked() || far.docked(), "a medium and a low voltage one do not dock");
            meetMedium(helper, FAR, Direction.EAST);
            helper.runAfterDelay(SETTLE, () -> {
                helper.assertTrue(near.docked() && far.docked(), "two of the same class do");
                helper.succeed();
            });
        });
    }

    @GameTest(template = ARENA)
    public static void feInterfaces_pushIntoTheBlockBehindTheOther(final GameTestHelper helper) {
        if (PortableEnergyInterfaces.FE == null) {
            helper.succeed();
            return;
        }
        final AbstractPortableEnergyInterfaceBlockEntity near = put(helper, NEAR, Direction.EAST,
                PortableEnergyInterfaces.FE.get());
        put(helper, FAR, Direction.WEST, PortableEnergyInterfaces.FE.get());
        set(near, EnergyWay.GIVES);
        // A machine of the game's energy alone: the test mod's FE taking end.
        helper.setBlock(FAR_CABLE, Blocks.EXPOSED_COPPER);
        TestEnergyEnds.clear(helper.getLevel(), helper.absolutePos(FAR_CABLE));
        final IEnergyStorage back = Objects.requireNonNull(near.fe(Direction.WEST), "its back speaks FE");
        helper.assertTrue(near.fe(Direction.EAST) == null && near.fe(Direction.UP) == null, "and no other side");
        helper.onEachTick(() -> back.receiveEnergy(1_000, false));
        helper.succeedWhen(() -> {
            helper.assertTrue(TestEnergyEnds.feStoreAt(helper.getLevel(), helper.absolutePos(FAR_CABLE))
                    .getEnergyStored() > 0, "what goes in one's back comes out of the other's");
            helper.assertTrue(near.passed() <= PortableFeInterfaceBlockEntity.FE_A_TICK, "within its rate");
        });
    }

    /* Both set to give, they dock and pass nothing; one of each energy does not dock at all. */
    @GameTest(template = ARENA)
    public static void interfaces_setAlikeOrOfTwoEnergiesPassNothing(final GameTestHelper helper) {
        if (PortableEnergyInterfaces.JE == null || PortableEnergyInterfaces.FE == null) {
            helper.succeed();
            return;
        }
        final AbstractPortableEnergyInterfaceBlockEntity near = put(helper, NEAR, Direction.EAST,
                PortableEnergyInterfaces.FE.get());
        final AbstractPortableEnergyInterfaceBlockEntity far = put(helper, FAR, Direction.WEST,
                PortableEnergyInterfaces.FE.get());
        set(near, EnergyWay.GIVES);
        set(far, EnergyWay.GIVES);
        helper.runAfterDelay(SETTLE, () -> {
            helper.assertTrue(near.docked() && near.role() == EnergyWay.Role.RESTS, "docked, neither gives nor takes");
            helper.assertFalse(Objects.requireNonNull(near.fe(Direction.WEST), "its back").canReceive(),
                    "and it draws nothing from its line");
            helper.setBlock(FAR, Blocks.AIR);
            put(helper, FAR, Direction.WEST, PortableEnergyInterfaces.JE.get());
            helper.runAfterDelay(SETTLE, () -> {
                helper.assertFalse(near.docked(), "one of J's Energy does not meet one of FE");
                helper.succeed();
            });
        });
    }

    @GameTest(template = ARENA)
    public static void recipes_standBesideCreateAlone(final GameTestHelper helper) {
        for (final String id : new String[] {"portable_je_interface", "portable_fe_interface"}) {
            helper.assertTrue(recipe(helper, "jsc", "crafting/" + id) == (PortableEnergyInterfaces.JE != null),
                    "J's Computers' recipe of the " + id);
            // The Core's own, of the game's materials, is for a pack with no J's Computers.
            helper.assertFalse(recipe(helper, "jscore", id), "the Core's recipe of the " + id);
        }
        helper.succeed();
    }

    private static boolean recipe(final GameTestHelper helper, final String mod, final String path) {
        return helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(mod, path))
                .isPresent();
    }

    private static void set(final AbstractPortableEnergyInterfaceBlockEntity face, final EnergyWay way) {
        while (face.way() != way) {
            face.turn();
        }
    }

    /* A medium voltage line meets the port at the back of the interface at {@code at}. */
    private static void meetMedium(final GameTestHelper helper, final BlockPos at, final Direction back) {
        final IEnergyPort port = Objects.requireNonNull(je(helper, at).port(back), "its back is its port");
        port.meetWrongClass(WrongClass.UNDERVOLTAGE, JsEnergy.MEDIUM, helper.getLevel().getGameTime());
    }

    private static PortableJeInterfaceBlockEntity je(final GameTestHelper helper, final BlockPos at) {
        return helper.getBlockEntity(at);
    }

    private static AbstractPortableEnergyInterfaceBlockEntity put(final GameTestHelper helper, final BlockPos at,
                                                                  final Direction facing, final Block block) {
        helper.setBlock(at, block.defaultBlockState().setValue(BlockStateProperties.FACING, facing));
        return helper.getBlockEntity(at);
    }
}
