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
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.block.WorkstationComputerBlock;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.menu.PersonalComputerMenu;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.tests.JsTests;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Workstation Computer: a Personal Computer with a workstation's capacity, one case each era. Each one places a
 * Personal Computer's machine, gives itself back when broken, keeps its window open, seats two processors, eight
 * modules, seven cards and four disks, and takes the workstation boards a Personal Computer no longer does.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WorkstationComputerGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final List<BlockEntry<WorkstationComputerBlock>> WORKSTATIONS = List.of(
            ComputingModule.VINTAGE_WORKSTATION_COMPUTER, ComputingModule.LEGACY_WORKSTATION_COMPUTER,
            ComputingModule.TRANSITION_WORKSTATION_COMPUTER, ComputingModule.WORKSTATION_COMPUTER,
            ComputingModule.ADVANCED_WORKSTATION_COMPUTER, ComputingModule.EXA_WORKSTATION_COMPUTER);

    private WorkstationComputerGameTests() {
    }

    @GameTest(template = ARENA)
    public static void everyWorkstation_placesAPersonalComputerAndGivesItselfBack(final GameTestHelper helper) {
        for (final BlockEntry<WorkstationComputerBlock> workstation : WORKSTATIONS) {
            final PersonalComputerBlockEntity pc = place(helper, workstation.get());
            final ComputerHardwareLayout layout = pc.hardwareLayout();
            final String name = workstation.getId().getPath();
            helper.assertTrue(layout.cpuCount() == 2 && layout.ramCount() == 8 && layout.pcieCount() == 7
                    && layout.diskCount() == 4, name + " seats two processors, eight modules, seven cards and four"
                    + " disks: " + layout);
            helper.getLevel().destroyBlock(helper.absolutePos(WHERE), true);
            helper.assertItemEntityPresent(workstation.get().asItem(), WHERE, 2.0);
            helper.killAllEntities();
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void window_staysOpenAndKnowsItsWorkstation(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.WORKSTATION_COMPUTER.get());
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(),
                "workstation-test"));
        player.setPos(Vec3.atCenterOf(helper.absolutePos(WHERE.north())));
        final PersonalComputerMenu menu = new PersonalComputerMenu(0, player.getInventory(), pc);
        helper.assertTrue(menu.stillValid(player), "the window stays open at a Workstation Computer");
        helper.assertTrue(menu.workstation(), "and draws the workstation's wide tower");
        final PersonalComputerMenu plain = new PersonalComputerMenu(0, player.getInventory(),
                place(helper, ComputingModule.PERSONAL_COMPUTER.get(), WHERE.east(2)));
        helper.assertFalse(plain.workstation(), "a Personal Computer's window draws its own tower");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void vintageWorkstation_runsTwoPentiumProsOnItsBoard(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.VINTAGE_WORKSTATION_COMPUTER.get());
        fill(pc, HardwareItems.MOTHERBOARD_EATX_VINTAGE_S8.get(), HardwareItems.CPU_INTEGRA_PENTIX_PRO_200.get(),
                HardwareItems.RAM_EDO_16.get());
        final ComputerBuild build = pc.currentBuild();
        helper.assertTrue(build != null && build.cpus().size() == 2 && build.rams().size() == 8,
                "the Vintage workstation board runs two Pentium Pros on eight modules: " + describe(build));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void personalComputer_takesNoWorkstationBoard(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.PERSONAL_COMPUTER.get());
        helper.assertFalse(pc.isValidForSlot(pc.hardwareLayout().motherboardSlot(),
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_DUAL_2011.get())),
                "a Personal Computer takes no EATX board");
        final PersonalComputerBlockEntity workstation = place(helper, ComputingModule.WORKSTATION_COMPUTER.get(),
                WHERE.east(2));
        helper.assertTrue(workstation.isValidForSlot(workstation.hardwareLayout().motherboardSlot(),
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_DUAL_2011.get())),
                "a Workstation Computer takes it");
        helper.succeed();
    }

    /**
     * A Personal Computer an earlier version let take a workstation's EATX board, kept in a world with that board in
     * its seat, says why it will not start, and gives the board back: it stayed dark with no word of why.
     */
    @GameTest(template = ARENA)
    public static void personalComputer_keptWithAWorkstationBoard_saysWhyItWillNotStart(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.PERSONAL_COMPUTER.get());
        final ItemStack board = new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_DUAL_2011.get());
        final int seat = pc.hardwareLayout().motherboardSlot();
        // As a world saved by an earlier version holds it: in its seat, past the slot's own rule.
        pc.getHardware().setStackInSlot(seat, board.copy());
        helper.assertTrue(pc.seatsRefusedBoard(), "the computer knows its case does not take the board seated");
        helper.assertTrue(pc.currentBuild() == null, "and builds nothing on it, so it does not start");
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(),
                "old-board-test"));
        player.setPos(Vec3.atCenterOf(helper.absolutePos(WHERE.north())));
        final PersonalComputerMenu menu = new PersonalComputerMenu(0, player.getInventory(), pc);
        helper.assertTrue(menu.seatsRefusedBoard() && menu.slots.stream().anyMatch(menu::refusedBoardIn),
                "its window says so over the board and over the power button");
        final ItemStack out = pc.getHardware().extractItem(seat, 1, false);
        helper.assertTrue(ItemStack.isSameItem(out, board), "the board comes out: " + out);
        helper.assertFalse(pc.seatsRefusedBoard(), "and nothing refused is left in the seat");
        final PersonalComputerBlockEntity workstation = place(helper, ComputingModule.WORKSTATION_COMPUTER.get(),
                WHERE.east(2));
        workstation.getHardware().setStackInSlot(workstation.hardwareLayout().motherboardSlot(), board.copy());
        helper.assertFalse(workstation.seatsRefusedBoard(), "a Workstation Computer takes the same board");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void vintageWorkstation_hasTheTwoBaysOfItsCase(final GameTestHelper helper) {
        final PersonalComputerBlockEntity workstation = place(helper,
                ComputingModule.VINTAGE_WORKSTATION_COMPUTER.get());
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get(),
                WHERE.east(2));
        helper.assertTrue(workstation.caseBays() == 2, "the Vintage workstation's case has two bays: "
                + workstation.caseBays());
        helper.assertTrue(pc.caseBays() == 1, "where the beige tower has one: " + pc.caseBays());
        helper.succeed();
    }

    private static PersonalComputerBlockEntity place(final GameTestHelper helper, final Block block) {
        return place(helper, block, WHERE);
    }

    private static PersonalComputerBlockEntity place(final GameTestHelper helper, final Block block,
                                                     final BlockPos at) {
        helper.setBlock(at, block);
        if (!(helper.getBlockEntity(at) instanceof PersonalComputerBlockEntity pc)) {
            throw new IllegalStateException("no Personal Computer machine at " + at);
        }
        return pc;
    }

    /* The board, a processor in every processor slot, a module in every memory slot, and a supply. */
    private static void fill(final PersonalComputerBlockEntity computer, final Item board, final Item cpu,
                             final Item ram) {
        final ComputerHardwareLayout layout = computer.hardwareLayout();
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(layout.motherboardSlot(), new ItemStack(board));
        for (int i = 0; i < layout.cpuCount(); i++) {
            hardware.setStackInSlot(layout.cpuSlot(i), new ItemStack(cpu));
        }
        for (int i = 0; i < layout.ramCount(); i++) {
            hardware.setStackInSlot(layout.ramSlot(i), new ItemStack(ram));
        }
        hardware.setStackInSlot(layout.psuSlot(), new ItemStack(HardwareItems.PSU_500B.get()));
    }

    private static String describe(final ComputerBuild build) {
        return build == null ? "no build" : build.cpus().size() + " processors, " + build.rams().size() + " modules";
    }
}
