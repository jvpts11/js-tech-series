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

import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A formed machine whose line meets one of its faces where its model draws no port says so under its status while it
 * waits for what the line brings, and says no more of it once the line is moved.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MisplacedLineGameTests {

    private static final String ARENA = "empty";
    private static final String SAID = "jscore.machine.misplaced_line";
    /* More than the ticks a machine takes between two looks at its lines. */
    private static final int LOOKS = 60;

    private MisplacedLineGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void coilWinder_saysAChestOnAFaceWithNoPortAndStopsOnceItIsMoved(final GameTestHelper helper) {
        // Its item inlet is drawn on its east face alone, with its south face free.
        final ChainMachine winder = machine("coil_winder");
        final BlockPos terminal = formed(helper, winder);
        final BlockPos inlet = place(winder, "item_inlet");
        final BlockPos[] chest = new BlockPos[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machineAt(helper, terminal).formed(), "the coil winder forms"))
                // Longer than it takes to look: with nothing against it, it says nothing of its lines.
                .thenIdle(LOOKS)
                .thenExecute(() -> helper.assertTrue(!said(machineAt(helper, terminal).note()),
                        "alone, it says nothing of its lines: " + machineAt(helper, terminal).note()))
                .thenExecute(() -> {
                    final Direction drawn = portSide(helper, helper.absolutePos(inlet),
                            Capabilities.ItemHandler.BLOCK);
                    for (final Direction side : Direction.values()) {
                        final BlockPos beside = inlet.relative(side);
                        // A face the port is not drawn on is one it offers nothing through.
                        // The arena's walls are barriers, which a chest may take the place of.
                        final boolean free = helper.getBlockState(beside).isAir()
                                || helper.getBlockState(beside).is(Blocks.BARRIER);
                        if (beside.getY() > 0 && free && helper.getLevel()
                                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(inlet),
                                        side) == null) {
                            chest[0] = beside;
                            break;
                        }
                    }
                    final StringBuilder around = new StringBuilder();
                    for (final Direction side : Direction.values()) {
                        around.append(side).append('=').append(helper.getBlockState(inlet.relative(side)).getBlock())
                                .append(' ');
                    }
                    helper.assertTrue(chest[0] != null, "the item inlet at " + inlet + " has a free face with no port "
                            + "on it; drawn " + drawn + ", around " + around);
                    helper.setBlock(chest[0], Blocks.CHEST);
                })
                .thenWaitUntil(() -> helper.assertTrue(said(machineAt(helper, terminal).note()),
                        "waiting for items, it says the chest at " + chest[0] + " is on a face with no port: "
                                + machineAt(helper, terminal).status() + ", " + machineAt(helper, terminal).note()))
                .thenExecute(() -> helper.setBlock(chest[0], Blocks.AIR))
                .thenWaitUntil(() -> helper.assertTrue(!said(machineAt(helper, terminal).note()),
                        "with the chest gone, it says no more of it: " + machineAt(helper, terminal).note() + " at "
                                + chest[0] + " now " + helper.getBlockState(chest[0])))
                .thenSucceed();
    }

    /* Whether a note is the one a line on the wrong face makes. */
    private static boolean said(final Text note) {
        return note instanceof Text.Translated translated && translated.key().key().equals(SAID);
    }
}
