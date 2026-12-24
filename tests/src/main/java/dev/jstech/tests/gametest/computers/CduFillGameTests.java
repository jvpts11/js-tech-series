/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.plant.PlantTexts;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.jstechseries.lines.SharedPipes;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import dev.jstech.tests.testkit.computers.TestComputerLoad;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Starting a cooling loop by hand (computers/docs/design/temperature.md): a bucket of water used on any block of a CDU
 * fills the racks' loop first, then the plant's, and then where there is less; the same bucket fills a rack's inlet, an
 * immersion tank's and a Cooling Module's; under its state the CDU says what it waits for, in the order a player has to
 * see to it, and then what it moves; and a loop started by nothing but buckets cools a hot rack.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CduFillGameTests {

    private static final String ARENA = "empty";
    private static final int BUCKET = FluidType.BUCKET_VOLUME;
    private static final int TOP = ServerRackStructure.HEIGHT - 1;
    /* How many buckets each of the CDU's loops takes. */
    private static final int BUCKETS_A_LOOP = 4;

    private static final BlockPos CDU = new BlockPos(2, 1, 3);
    /* Clear of the CDU, its cold inlet in the CDU's front row, so the cold water's pipe runs straight between them. */
    private static final BlockPos RACK = new BlockPos(6, 1, 2);

    private CduFillGameTests() {
    }

    // The bucket

    @GameTest(template = ARENA)
    public static void bucket_onABareCdu_fillsTheRacksLoopThenThePlants(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final ServerPlayer player = player(helper);
        helper.assertTrue(bucket(player, block(cdu, 1, 1, 0)).is(Items.BUCKET), "the bucket comes back empty");
        assertHeld(helper, cdu, BUCKET, 0, "the first bucket goes to the racks' loop");
        helper.assertTrue(held(port(helper, cdu, 1, 0), CoolingWater.COLD.get()) == BUCKET,
                "as cold water at its racks' COLD outlet");
        bucket(player, cdu.getBlockPos());
        assertHeld(helper, cdu, BUCKET, BUCKET, "the second, used on another of its blocks, to the plant's");
        bucket(player, block(cdu, 0, TOP, 1));
        assertHeld(helper, cdu, 2 * BUCKET, BUCKET, "the next to the racks' again");
        bucket(player, cdu.getBlockPos());
        assertHeld(helper, cdu, 2 * BUCKET, 2 * BUCKET, "and the next where there is less, the plant's");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void bucket_staysFullWhenBothLoopsAre(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final ServerPlayer player = player(helper);
        for (int poured = 0; poured < 2 * BUCKETS_A_LOOP; poured++) {
            bucket(player, cdu.getBlockPos());
        }
        final int full = BUCKETS_A_LOOP * BUCKET;
        assertHeld(helper, cdu, full, full, "eight buckets fill both");
        helper.assertTrue(bucket(player, cdu.getBlockPos()).is(Items.WATER_BUCKET),
                "the ninth comes back as full as it was");
        assertHeld(helper, cdu, full, full, "and nothing of it went in");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void bucket_inCreative_fillsTheLoopAndStaysFull(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final ServerPlayer player = player(helper);
        player.getAbilities().instabuild = true;
        helper.assertTrue(bucket(player, cdu.getBlockPos()).is(Items.WATER_BUCKET), "the bucket is as it was");
        assertHeld(helper, cdu, BUCKET, 0, "and its water is in the racks' loop");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void bucket_onARackCooledByWater_fillsItsInletUntilItIsFull(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rack(helper);
        final ServerPlayer player = player(helper);
        final BlockPos front = ServerRackStructure.at(rack.getBlockPos(), Direction.NORTH, 1, 0, 0);
        helper.assertTrue(bucket(player, front).is(Items.BUCKET), "the rack takes the bucket's water by any block");
        final IFluidHandler inlet = rack.waterInlet();
        helper.assertTrue(inlet != null && inlet.getFluidInTank(0).is(CoolingWater.COLD.get())
                && inlet.getFluidInTank(0).getAmount() == BUCKET, "at its COLD inlet, as cold water");
        helper.assertTrue(bucket(player, front).is(Items.WATER_BUCKET), "the next stays full: there is no room");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void bucket_onAnImmersionTank_fillsItsWaterAndNotItsFluid(final GameTestHelper helper) {
        raise(helper, CDU, ComputingModule.IMMERSION_TANK.get());
        if (!(helper.getBlockEntity(CDU) instanceof ImmersionTankBlockEntity tank)) {
            throw new IllegalStateException("no immersion tank at " + CDU);
        }
        helper.assertTrue(bucket(player(helper), tank.getBlockPos()).is(Items.BUCKET), "the tank takes the water");
        helper.assertTrue(tank.waterInlet().getFluidInTank(0).getAmount() == BUCKET
                && tank.immersionFluid().isEmpty(), "at its COLD inlet, and none of it where its servers stand");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void bucket_onACoolingModule_fillsItsInlet(final GameTestHelper helper) {
        raise(helper, CDU, MainframeModules.block(MainframeModuleKind.COOLING, MainframeStyle.ADVANCED));
        if (!(helper.getBlockEntity(CDU) instanceof CoolingModuleBlockEntity module)) {
            throw new IllegalStateException("no Cooling Module at " + CDU);
        }
        final BlockPos roof = MainframeModuleStructure.at(module.getBlockPos(), Direction.NORTH,
                MainframeModuleStructure.HEIGHT - 1, 1);
        helper.assertTrue(bucket(player(helper), roof).is(Items.BUCKET), "the module takes the water by any block");
        helper.assertTrue(module.inputTank(0).getFluid().is(CoolingWater.COLD.get())
                && module.inputTank(0).getFluidAmount() == BUCKET, "at its COLD inlet, as cold water; it holds "
                + module.inputTank(0).getFluid());
        helper.succeed();
    }

    // What the CDU says

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void note_saysWhatTheCduWaitsForAndThenWhatItMoves(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final ServerPlayer player = player(helper);
        helper.startSequence()
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.NO_RACK_WATER))
                .thenExecute(() -> bucket(player, cdu.getBlockPos()))
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.NO_PLANT_WATER))
                .thenExecute(() -> bucket(player, cdu.getBlockPos()))
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.RESTING))
                .thenExecute(() -> port(helper, cdu, 1, 1).fill(new FluidStack(CoolingWater.HOT.get(),
                        3 * CduBlockEntity.MOST_A_SECOND), IFluidHandler.FluidAction.EXECUTE))
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.FLOWING.with(CduBlockEntity.MOST_A_SECOND,
                        CduBlockEntity.MOST_A_SECOND)))
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.RESTING))
                .thenExecute(() -> {
                    // Its plant's outlet full to the brim, the racks' next hot water has nowhere to give its heat.
                    final IFluidHandler plantOut = port(helper, cdu, 0, 1);
                    helper.assertTrue(held(plantOut, CoolingWater.HOT.get()) == 3 * CduBlockEntity.MOST_A_SECOND,
                            "the heat went over to the plant's water");
                    cdu.outputTank(1).fillInside(new FluidStack(CoolingWater.HOT.get(), BUCKETS_A_LOOP * BUCKET),
                            IFluidHandler.FluidAction.EXECUTE);
                    port(helper, cdu, 1, 1).fill(new FluidStack(CoolingWater.HOT.get(), 10),
                            IFluidHandler.FluidAction.EXECUTE);
                })
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.OUTLET_FULL))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400, batch = TestComputerEnergy.BATCH)
    public static void note_asksForEnergyBeforeAnythingElse(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final BlockPos entry = block(cdu, 1, 0, 1);
        helper.startSequence()
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.NO_ENERGY))
                .thenExecute(() -> TestComputerEnergy.feed(cdu.energyClassPort(entry)))
                .thenWaitUntil(() -> assertNote(helper, cdu, PlantTexts.NO_RACK_WATER))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void ports_sayWhichTheyAreToWhoeverLooksAtThem(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        assertSays(helper, block(cdu, 1, TOP, 0), PlantTexts.TO_RACKS);
        assertSays(helper, block(cdu, 1, TOP, 1), PlantTexts.FROM_RACKS);
        assertSays(helper, block(cdu, 0, TOP, 0), PlantTexts.FROM_PLANT);
        assertSays(helper, block(cdu, 0, TOP, 1), PlantTexts.TO_PLANT);
        final ServerRackBlockEntity rack = rack(helper);
        assertSays(helper, ServerRackStructure.at(rack.getBlockPos(), Direction.NORTH, 0, TOP, 1),
                PlantTexts.COLD_INLET);
        assertSays(helper, ServerRackStructure.at(rack.getBlockPos(), Direction.NORTH, 1, TOP, 0),
                PlantTexts.HOT_OUTLET);
        helper.succeed();
    }

    // The loop

    /**
     * A CDU, a rack of three nodes at full load and two runs of pipe between them, dyed apart, since the CDU's ports
     * stand side by side: two buckets used on the CDU, and nothing else, and the rack is cooled, its heat in the
     * plant's water.
     */
    @GameTest(template = ARENA, timeoutTicks = 1_200)
    public static void loop_startedByTwoBuckets_coolsAHotRack(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final ServerRackBlockEntity rack = rack(helper);
        for (final int row : new int[] {0, 2, 4}) {
            rack.getServers().setStackInSlot(row, ServerStacks.defaultSupercomputerNode());
        }
        TestComputerLoad.full(helper, rack);
        pipe(helper, DyeColor.BLUE, new BlockPos(3, 4, 3), new BlockPos(4, 4, 3), new BlockPos(5, 4, 3),
                new BlockPos(6, 4, 3));
        pipe(helper, DyeColor.RED, new BlockPos(7, 4, 2), new BlockPos(7, 4, 3), new BlockPos(7, 4, 4),
                new BlockPos(6, 4, 4), new BlockPos(5, 4, 4), new BlockPos(4, 4, 4), new BlockPos(3, 4, 4));
        final ServerPlayer player = player(helper);
        bucket(player, cdu.getBlockPos());
        bucket(player, cdu.getBlockPos());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(rack.liquidCooledWatts() > 0,
                        "the bucket's water reaches the rack and cools it; it makes " + rack.thermalLoadWatts()
                                + " W and sheds " + rack.thermalBudgetWatts() + " W"))
                .thenWaitUntil(() -> helper.assertTrue(held(port(helper, cdu, 0, 1), CoolingWater.HOT.get()) > 0,
                        "its heat comes back to the CDU, which gives it to the plant's water; the CDU says "
                                + cdu.note().english()))
                .thenSucceed();
    }

    /**
     * A CDU of an older world, with plain water in one of its tanks and cold water in the other, stood still for good:
     * the two left its racks' hot water no tank. It has one tank of cold water now, and takes the hot.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void plainWaterKeptInTheCdu_joinsItsColdWaterAndLeavesTheHotATank(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        cdu.inputTank(0).fillInside(new FluidStack(Fluids.WATER, BUCKET), IFluidHandler.FluidAction.EXECUTE);
        cdu.inputTank(1).fillInside(new FluidStack(CoolingWater.COLD.get(), BUCKET),
                IFluidHandler.FluidAction.EXECUTE);
        helper.startSequence()
                .thenWaitUntil(() -> assertHeld(helper, cdu, 0, 2 * BUCKET, "all of it is the plant's cold water"))
                .thenExecute(() -> helper.assertTrue(port(helper, cdu, 1, 1).fill(
                        new FluidStack(CoolingWater.HOT.get(), BUCKET), IFluidHandler.FluidAction.EXECUTE) == BUCKET,
                        "and the racks' hot water has a tank"))
                .thenWaitUntil(() -> helper.assertTrue(held(port(helper, cdu, 1, 0), CoolingWater.COLD.get()) > 0,
                        "which it cools"))
                .thenSucceed();
    }

    // The machines

    private static CduBlockEntity cdu(final GameTestHelper helper) {
        raise(helper, CDU, CoolingPlant.CDU.get());
        if (!(helper.getBlockEntity(CDU) instanceof CduBlockEntity cdu)) {
            throw new IllegalStateException("no CDU at " + CDU);
        }
        return cdu;
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        raise(helper, RACK, ComputingModule.SUPERCOMPUTER_RACK.get());
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + RACK);
        }
        return rack;
    }

    /* A big block facing north, raised whole as a player's placing raises it. */
    private static void raise(final GameTestHelper helper, final BlockPos at, final Block block) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
    }

    /* A run of copper pipe through {@code places}, dyed {@code colour}, so it joins no other. */
    private static void pipe(final GameTestHelper helper, final DyeColor colour, final BlockPos... places) {
        for (final BlockPos at : places) {
            final CableBlockEntity laid = TestCables.lay(helper, at, SharedPipes.COPPER_PIPE);
            laid.dye(SharedPipes.COPPER_PIPE.get(), colour);
        }
    }

    // The hand

    private static ServerPlayer player(final GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "plumber"));
    }

    /* Uses a full bucket of water on the block at {@code pos} as a right click does, and gives what the hand holds. */
    private static ItemStack bucket(final ServerPlayer player, final BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        player.gameMode.useItemOn(player, player.serverLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
        return player.getMainHandItem();
    }

    // What there is to see

    /* The CDU's block {@code w} columns clockwise, {@code h} up and {@code d} back of its origin, in the world. */
    private static BlockPos block(final CduBlockEntity cdu, final int w, final int h, final int d) {
        return ServerRackStructure.at(cdu.getBlockPos(), Direction.NORTH, w, h, d);
    }

    /* The CDU's water port of its top block {@code w} columns clockwise and {@code d} back, from above. */
    private static IFluidHandler port(final GameTestHelper helper, final CduBlockEntity cdu, final int w,
                                      final int d) {
        final IFluidHandler port = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                block(cdu, w, TOP, d), Direction.UP);
        if (port == null) {
            throw new IllegalStateException("no water port " + w + " across and " + d + " back");
        }
        return port;
    }

    private static int held(final IFluidHandler port, final Fluid fluid) {
        return port.drain(new FluidStack(fluid, Integer.MAX_VALUE), IFluidHandler.FluidAction.SIMULATE).getAmount();
    }

    private static void assertHeld(final GameTestHelper helper, final CduBlockEntity cdu, final int racks,
                                   final int plant, final String why) {
        helper.assertTrue(cdu.racksHeld() == racks && cdu.plantHeld() == plant, why + ": " + racks + " and " + plant
                + " mB; it holds " + cdu.racksHeld() + " and " + cdu.plantHeld());
    }

    private static void assertNote(final GameTestHelper helper, final CduBlockEntity cdu, final TextKey note) {
        assertNote(helper, cdu, note.text());
    }

    private static void assertNote(final GameTestHelper helper, final CduBlockEntity cdu, final Text note) {
        helper.assertTrue(cdu.note().equals(note), "it says \"" + note.english() + "\"; it says \""
                + cdu.note().english() + "\"");
    }

    /* That the part at {@code pos} says {@code line} first to a player who looks at it. */
    private static void assertSays(final GameTestHelper helper, final BlockPos pos, final TextKey line) {
        final List<Text> lines = new ArrayList<>();
        if (helper.getLevel().getBlockEntity(pos) instanceof IDescribed described) {
            described.describe(lines, false);
        }
        helper.assertTrue(!lines.isEmpty() && lines.getFirst().equals(line.text()), "the port says \""
                + line.english() + "\"; it says " + lines.stream().map(Text::english).toList());
    }
}
