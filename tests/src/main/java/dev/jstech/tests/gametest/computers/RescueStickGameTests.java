/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.rescue.RescueStick;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Rescue Stick (computers/docs/design/storage-devices.md): a machine started from it runs its tools in place of
 * its system, and the tools mend the disks: the start-up's deleted files put back, a file system left unclean marked
 * clean, a disk read for its health; turning the machine off ends the rescue.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RescueStickGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 2;

    private RescueStickGameTests() {
    }

    @GameTest(template = ARENA)
    public static void rescue_mendsTheStartUpAndRunsInPlaceOfTheSystem(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeCraftingComputer(
                new BlockPos(2, 2, 2), ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "linux_mint"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    shell.run("rm /boot/vmlinuz", cli);
                    helper.assertFalse(SystemIntegrity.check(computer).whole(), "the system will not start");
                    helper.assertTrue(RescueStick.startsOn(computer), "a Standard machine starts from the stick");
                    computer.console().startRescue();
                    helper.assertTrue(BootController.targetForComputer(computer)
                            == BootController.BootTarget.RESCUE, "started from the stick, it runs its tools");
                    final int slot = computer.systemDiskSlot();
                    final List<RescueStick.Found> found = RescueStick.found(computer);
                    helper.assertTrue(!found.isEmpty() && found.getFirst().startupMissing(),
                            "the tools find the start-up missing: " + found);
                    final Text said = RescueStick.run(computer, helper.getLevel(), RescueStick.Tool.MEND_STARTUP,
                            slot);
                    helper.assertTrue(SystemIntegrity.check(computer).whole(), "Mend the start-up mends it: " + said);
                    helper.assertTrue(!RescueStick.found(computer).getFirst().startupMissing(),
                            "and the tools see it whole");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rescue_repairsAnUncleanFileSystemAndEndsWhenTurnedOff(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeCraftingComputer(
                new BlockPos(2, 2, 2), ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "linux_mint"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final int slot = computer.systemDiskSlot();
                    final ItemStack disk = computer.diskInSlot(slot);
                    for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
                        volume.stack().set(ComputingComponents.DISK_UNCLEAN.get(), true);
                        volume.commit();
                    }
                    computer.console().startRescue();
                    helper.assertTrue(RescueStick.found(computer).getFirst().parts().stream()
                            .anyMatch(part -> !part.clean()), "the tools see a file system left unclean");
                    RescueStick.run(computer, helper.getLevel(), RescueStick.Tool.REPAIR_FS, slot);
                    helper.assertTrue(RescueStick.found(computer).getFirst().parts().stream()
                            .allMatch(RescueStick.Part::clean), "Repair a file system marks it clean");
                    final Text health = RescueStick.run(computer, helper.getLevel(), RescueStick.Tool.HEALTH, slot);
                    helper.assertTrue(!health.isEmpty(), "Check a disk's health says how it is");
                    computer.setPowered(false);
                    helper.assertFalse(computer.console().rescue(), "turning the machine off ends the rescue");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rescueStick_isFoundAsAStickThatNamesItself(final GameTestHelper helper) {
        final ItemStack stick = RescueStick.stick();
        helper.assertTrue(RescueStick.isStick(stick), "the stick is known for what it is");
        helper.assertFalse(RescueStick.isStick(new ItemStack(stick.getItem())), "a blank stick is not one");
        helper.succeed();
    }
}
