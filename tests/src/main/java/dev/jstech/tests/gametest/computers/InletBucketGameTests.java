/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.ChainMachineSite.formed;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machine;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machineAt;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.place;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.portSide;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.tests.JsTests;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.neoforged.neoforge.items.IItemHandler;

/**
 * An empty bucket on a chain machine's liquid inlet (computers/docs/design/survival.md): it takes back what waits in
 * the machine's input tank, the last of it under a whole bucket poured away, so a wrong liquid never leaves the machine
 * stuck; a pipe is given nothing there, and what the work in progress has claimed stays.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class InletBucketGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 20;
    private static final int BUCKET = FluidType.BUCKET_VOLUME;

    private InletBucketGameTests() {
    }

    /** Two buckets and a half of water in an idle reactor come back out by hand alone, and leave its tank free. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void idleReactor_givesItsLiquidBackToABucketAndNotToAPipe(final GameTestHelper helper) {
        final ChainMachine reactor = machine("chemical_reactor");
        final BlockPos terminal = formed(helper, reactor);
        helper.startSequence()
                .thenIdle(SETTLE)
                .thenExecute(() -> {
                    final FieldFluidTank tank = machineAt(helper, terminal).inputTank(0);
                    tank.fillInside(new FluidStack(Fluids.WATER, BUCKET * 5 / 2), IFluidHandler.FluidAction.EXECUTE);
                    final BlockPos inlet = helper.absolutePos(place(reactor, "liquid_inlet"));
                    final IFluidHandler pipe = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, inlet,
                            portSide(helper, inlet, Capabilities.FluidHandler.BLOCK));
                    helper.assertTrue(pipe != null && pipe.drain(BUCKET, IFluidHandler.FluidAction.SIMULATE).isEmpty(),
                            "an inlet gives a pipe nothing back");
                    final ServerPlayer player = player(helper);
                    for (int left = tank.getFluidAmount() - BUCKET; left > 0; left -= BUCKET) {
                        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                        use(player, inlet);
                        helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET),
                                "the empty bucket fills; holds " + player.getMainHandItem());
                        helper.assertTrue(tank.getFluidAmount() == left, "from the tank; it holds "
                                + tank.getFluidAmount());
                    }
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                    use(player, inlet);
                    helper.assertTrue(player.getMainHandItem().is(Items.BUCKET) && tank.getFluid().isEmpty(),
                            "the last half bucket is poured away, the bucket still empty; the tank holds "
                                    + tank.getFluidAmount());
                })
                .thenSucceed();
    }

    /** The ferric chloride a Board Etcher works with stays in it, whatever is held to its inlet. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void workingEtcher_keepsTheLiquidItsWorkClaimed(final GameTestHelper helper) {
        final ChainMachine etcher = machine("board_etcher");
        final BlockPos terminal = formed(helper, etcher);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machineAt(helper, terminal).formed(), "the etcher formed"))
                .thenExecute(() -> {
                    machineAt(helper, terminal).inputTank(0).fillInside(new FluidStack(MaterialLiquids.fluid(
                            SeriesChemicals.FERRIC_CHLORIDE).get(), 2 * BUCKET), IFluidHandler.FluidAction.EXECUTE);
                    final IItemHandler slots = machineAt(helper, terminal).getInventory();
                    slots.insertItem(0, new ItemStack(ChainParts.FR2_LAMINATE.get()), false);
                    slots.insertItem(1, new ItemStack(ChainParts.PHOTOTOOLS.getFirst().get()), false);
                })
                .thenWaitUntil(() -> helper.assertTrue(machineAt(helper, terminal).running(), "it etches"))
                .thenExecute(() -> {
                    final int held = machineAt(helper, terminal).inputTank(0).getFluidAmount();
                    final ServerPlayer player = player(helper);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                    use(player, helper.absolutePos(place(etcher, "liquid_inlet")));
                    helper.assertTrue(player.getMainHandItem().is(Items.BUCKET)
                                    && machineAt(helper, terminal).inputTank(0).getFluidAmount() == held,
                            "the bucket takes none of it; holds " + player.getMainHandItem());
                })
                .thenSucceed();
    }

    private static ServerPlayer player(final GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "inlet_bucket"));
    }

    /* Uses what {@code player} holds on the top of the block at {@code pos}, as a right click does. */
    private static void use(final ServerPlayer player, final BlockPos pos) {
        player.gameMode.useItemOn(player, player.serverLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
    }
}
