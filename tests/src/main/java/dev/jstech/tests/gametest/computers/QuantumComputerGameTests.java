/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ExaModules;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.chain.machine.ChainFormedBlock;
import dev.jstech.computers.quantum.QuantumNetwork;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.quantum.QuantumStatus;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.QuantumSite;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * GameTests for the quantum computer itself (computers/docs/design/quantum.md): its structure standing whole round its
 * console and its ports at its back, its processor set and taken by hand, what it needs to cool down and what it loses
 * without it, its data port on the network, and which problems a network's quantum computers take.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class QuantumComputerGameTests {

    private static final String ARENA = "empty";
    private static final String ENERGY = TestComputerEnergy.BATCH;
    /* A block of its case, one the structure cannot stand without. */
    private static final BlockPos GLASS = new BlockPos(1, 2, 6);
    /* What a Starling warms its water by while it cools, in millibuckets a second: 57 kW, at 1 kW each. */
    private static final int COOLING_WATER = 57;
    private static final long TOO_MUCH = 1_000L;

    private QuantumComputerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void structure_standsWholeAndOpensItsPortsAtItsBack(final GameTestHelper helper) {
        final QuantumComputerBlockEntity computer = QuantumSite.build(helper);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    helper.assertTrue(computer.formed(), "it stands whole");
                    helper.assertTrue(helper.getBlockState(GLASS.below()).getValue(ChainFormedBlock.FORMED),
                            "its console is drawn as the machine");
                })
                .thenExecute(() -> {
                    helper.assertTrue(QuantumSite.fillMixture(helper, TOO_MUCH) == QuantumComputerBlockEntity.MIXTURE,
                            "its gas inlet takes its mixture's helium and no more");
                    QuantumSite.water(helper);
                    helper.setBlock(GLASS, Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(!computer.formed()
                                && computer.shown() == QuantumStatus.NOT_BUILT,
                        "without a pane of its case it stands no more: " + computer.shown()))
                .thenExecute(() -> helper.setBlock(GLASS, Blocks.TINTED_GLASS))
                .thenWaitUntil(() -> helper.assertTrue(computer.formed(), "any glass closes it again"))
                .thenExecute(() -> helper.assertTrue(computer.heldMixture() == QuantumComputerBlockEntity.MIXTURE,
                        "its mixture stayed in it"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void processor_isSetByHandAndTakenOutOnlyWhileOff(final GameTestHelper helper) {
        final QuantumComputerBlockEntity computer = QuantumSite.build(helper);
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.formed(), "it stands whole"))
                .thenExecute(() -> {
                    computer.togglePower();
                    helper.assertTrue(computer.takeModule().isEmpty()
                                    && computer.moduleStack().is(ExaModules.QPU_STARLING.get()),
                            "switched on, its processor stays in its chandelier");
                    computer.togglePower();
                    helper.assertTrue(computer.takeModule().is(ExaModules.QPU_STARLING.get())
                            && computer.moduleStack().isEmpty(), "switched off, it comes out");
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.STONE));
                    helper.assertFalse(computer.setModule(player.getMainHandItem()), "a stone is no processor");
                    final ItemStack held = new ItemStack(ExaModules.QPU_PEREGRINE.get(), 2);
                    helper.assertTrue(computer.setModule(held) && held.getCount() == 1
                                    && computer.spec() != null && computer.spec().logicalQubits() == 4_000,
                            "a Peregrine goes in, one of the two held");
                    helper.assertFalse(computer.setModule(held), "with one in, no other goes in");
                })
                .thenSucceed();
    }

    /** Switched on, it says what it lacks, one thing after another, and cools once it has them all. */
    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void cooling_needsItsProcessorItsHeliumAndItsWater(final GameTestHelper helper) {
        final QuantumComputerBlockEntity computer = QuantumSite.build(helper);
        final ItemStack starling = computer.takeModule();
        final int[] warmed = {0};
        helper.startSequence()
                .thenWaitUntil(() -> shows(helper, computer, QuantumStatus.OFF))
                .thenExecute(computer::togglePower)
                .thenWaitUntil(() -> shows(helper, computer, QuantumStatus.NO_MODULE))
                .thenExecute(() -> computer.setModule(starling))
                .thenWaitUntil(() -> shows(helper, computer, QuantumStatus.NO_HELIUM))
                .thenExecute(() -> QuantumSite.fillMixture(helper, QuantumComputerBlockEntity.MIXTURE))
                .thenWaitUntil(() -> shows(helper, computer, QuantumStatus.NO_WATER))
                .thenExecute(() -> {
                    helper.assertTrue(computer.cryostat().cold() == 0.0, "without all of it, it stays warm");
                    QuantumSite.water(helper);
                })
                .thenWaitUntil(() -> {
                    shows(helper, computer, QuantumStatus.COOLING);
                    warmed[0] += QuantumSite.water(helper);
                    helper.assertTrue(warmed[0] > 0, "its water comes out warm");
                })
                .thenExecute(() -> {
                    helper.assertTrue(warmed[0] % COOLING_WATER == 0, "57 mB a second, for its 57 kW: " + warmed[0]);
                    helper.assertTrue(computer.cryostat().cold() > 0.0 && computer.wattsShown() == 57_000,
                            "it goes down, drawing 57 kW: " + computer.wattsShown());
                    helper.assertFalse(computer.ready(), "and takes no problem before it is cold");
                    computer.cryostat().restore(1.0, 0.0);
                })
                .thenWaitUntil(() -> {
                    QuantumSite.water(helper);
                    shows(helper, computer, QuantumStatus.CALIBRATING);
                })
                .thenExecute(() -> computer.cryostat().restore(1.0, 1.0))
                .thenWaitUntil(() -> {
                    QuantumSite.water(helper);
                    shows(helper, computer, QuantumStatus.ONLINE);
                    helper.assertTrue(computer.ready(), "cold and calibrated, it takes problems");
                })
                .thenSucceed();
    }

    /** Its water gone, it warms, loses its calibration, and has to be calibrated again once it has water. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void waterLost_warmsItAndCostsItsCalibration(final GameTestHelper helper) {
        final boolean[] watered = {true};
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, watered);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.ready(), "ready; " + computer.shown()))
                .thenExecute(() -> watered[0] = false)
                .thenWaitUntil(() -> {
                    shows(helper, computer, QuantumStatus.NO_WATER);
                    helper.assertTrue(computer.cryostat().cold() < 1.0 && computer.cryostat().calibrated() == 0.0,
                            "it warms, and its calibration is gone; cold " + computer.cryostat().cold());
                })
                .thenExecute(() -> watered[0] = true)
                .thenWaitUntil(() -> shows(helper, computer, QuantumStatus.CALIBRATING))
                .thenExecute(() -> helper.assertFalse(computer.ready(), "cold again, it is calibrated first"))
                .thenSucceed();
    }

    /** Its energy comes in by its power entry; cut, it stops, and warms. */
    @GameTest(template = ARENA, timeoutTicks = 600, batch = ENERGY)
    public static void energy_comesInByItsPowerEntryAndIsMissedAtOnce(final GameTestHelper helper) {
        final boolean[] fed = {true};
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        helper.onEachTick(() -> {
            if (fed[0] && computer.formed()) {
                TestComputerEnergy.feed(computer.energyClassPort(PortKind.ENERGY_INPUT,
                        helper.absolutePos(QuantumSite.POWER), QuantumSite.BACK));
            }
        });
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.ready(), "fed, it is ready; " + computer.shown()))
                .thenExecute(() -> {
                    helper.assertTrue(computer.wattsShown() == 36_000,
                            "keeping cold, it draws 60% of its 60 kW: " + computer.wattsShown());
                    fed[0] = false;
                })
                .thenWaitUntil(() -> {
                    shows(helper, computer, QuantumStatus.NO_POWER);
                    helper.assertTrue(!computer.ready() && computer.cryostat().cold() < 1.0, "unfed, it warms");
                })
                .thenSucceed();
    }

    /** Its data port joins it to a network by one cable, which numbers it and hands it what it can take. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void dataPort_joinsItToTheNetworkThatHandsItWhatFits(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        final QuantumNetwork quantum = QuantumNetwork.of(helper.getLevel());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.ready() && mainframe.networkUuid() != null
                                && mainframe.networkUuid().equals(computer.network()),
                        "on the Mainframe's network, and ready; " + computer.shown()))
                .thenWaitUntil(() -> helper.assertTrue("STARLING-01".equals(computer.hostname())
                        && computer.linked(), "it goes by its processor's name; " + computer.hostname()))
                .thenExecute(() -> {
                    helper.assertTrue(quantum.takerOf(computer.network(),
                                    new QuantumProblem(QuantumProblem.Kind.CRAFT_PLAN, 21)) == computer,
                            "a Starling takes a problem of 21 choices");
                    helper.assertTrue(quantum.takerOf(computer.network(),
                                    new QuantumProblem(QuantumProblem.Kind.CRAFT_PLAN, 22)) == null,
                            "and none of 22");
                    helper.setBlock(QuantumSite.CABLE, Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(computer.network() == null && quantum.takerOf(
                                mainframe.networkUuid(), new QuantumProblem(QuantumProblem.Kind.ROUTES, 6)) == null,
                        "its cable gone, the network has no quantum computer"))
                .thenSucceed();
    }

    private static void shows(final GameTestHelper helper, final QuantumComputerBlockEntity computer,
                              final QuantumStatus wanted) {
        helper.assertTrue(computer.shown() == wanted, "it shows " + wanted + "; it shows " + computer.shown());
    }
}
