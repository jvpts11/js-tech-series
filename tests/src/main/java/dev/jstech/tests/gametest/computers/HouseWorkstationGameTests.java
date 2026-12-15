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
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.block.HouseWorkstationBlock;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.HouseWorkstations;
import dev.jstech.computers.hardware.Isas;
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
 * Sun's workstations and Pakard's zx6000: Workstation Computers of closed hardware. Each one places a Personal
 * Computer's machine with its own board's seats and its front's bays, gives itself back when broken and keeps its
 * window open; each takes only its own house's board, the SPARKstations' boards run the processor soldered on them and
 * take none in its seat, the SBus slots take the SBus cards, and the zx6000 runs its two Itanic 2.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HouseWorkstationGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final List<BlockEntry<HouseWorkstationBlock>> MACHINES = List.of(
            ComputingModule.SUN_SPARKSTATION_1, ComputingModule.SUN_SPARKSTATION_5,
            ComputingModule.SUN_SPARKSTATION_20, ComputingModule.SUN_ULTRA_1, ComputingModule.SUN_ULTRA_60,
            ComputingModule.SUN_BLADE_1000, ComputingModule.PAKARD_ZX6000);

    private HouseWorkstationGameTests() {
    }

    @GameTest(template = ARENA)
    public static void everyMachine_seatsItsBoardAndBaysAndGivesItselfBack(final GameTestHelper helper) {
        for (final BlockEntry<HouseWorkstationBlock> entry : MACHINES) {
            final HouseWorkstation machine = entry.get().machine();
            final PersonalComputerBlockEntity pc = place(helper, entry.get());
            final ComputerHardwareLayout layout = pc.hardwareLayout();
            final String name = entry.getId().getPath();
            helper.assertTrue(layout.cpuCount() == machine.processors() && layout.ramCount() == machine.memory()
                    && layout.pcieCount() == machine.cards() && layout.diskCount() == machine.disks(),
                    name + " seats what its board holds: " + layout);
            helper.assertTrue(pc.caseBays() == machine.bays().size(), name + " has its front's "
                    + machine.bays().size() + " bays: " + pc.caseBays());
            helper.getLevel().destroyBlock(helper.absolutePos(WHERE), true);
            helper.assertItemEntityPresent(entry.get().asItem(), WHERE, 2.0);
            helper.killAllEntities();
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void window_staysOpenAndKnowsItsMachine(final GameTestHelper helper) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(),
                "house-workstation-test"));
        player.setPos(Vec3.atCenterOf(helper.absolutePos(WHERE.north())));
        for (final BlockEntry<HouseWorkstationBlock> entry : MACHINES) {
            final PersonalComputerMenu menu = new PersonalComputerMenu(0, player.getInventory(),
                    place(helper, entry.get()));
            helper.assertTrue(menu.stillValid(player), "the window stays open at " + entry.getId().getPath());
            helper.assertTrue(menu.house() == entry.get().machine() && menu.workstation(),
                    entry.getId().getPath() + "'s window draws its own machine in the wide tower");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void sparkstation5_runsTheProcessorSolderedOnItsBoard(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.SUN_SPARKSTATION_5.get());
        fill(pc, HouseParts.SUN_BOARD_SPARKSTATION_5.get(), null, HardwareItems.RAM_SIMM_16.get());
        final ComputerBuild build = pc.currentBuild();
        helper.assertTrue(build != null && build.cpus().size() == 1
                        && build.cpus().getFirst().isa() == Isas.SPARC_V8,
                "the SPARKstation 5 runs the microSPARK II soldered on its board: " + describe(build));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void solderedBoard_takesNoProcessorInItsSeat(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.SUN_SPARKSTATION_1.get());
        final ComputerHardwareLayout layout = pc.hardwareLayout();
        pc.getHardware().setStackInSlot(layout.motherboardSlot(), new ItemStack(HouseParts.SUN_BOARD_SUN4C.get()));
        helper.assertFalse(pc.isValidForSlot(layout.cpuSlot(0), new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_PRO_200
                .get())), "the Sun-4c board's processor seat takes no processor: its own is soldered on");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void closedBoards_fitOnlyTheirOwnMachine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity sparkstation20 = place(helper, ComputingModule.SUN_SPARKSTATION_20.get());
        final int board = sparkstation20.hardwareLayout().motherboardSlot();
        helper.assertTrue(sparkstation20.isValidForSlot(board, new ItemStack(HouseParts.SUN_BOARD_MBUS.get())),
                "the SPARKstation 20 takes its MBus board");
        helper.assertFalse(sparkstation20.isValidForSlot(board,
                new ItemStack(HouseParts.SUN_BOARD_SPARKSTATION_5.get())), "but not the SPARKstation 5's");
        helper.assertFalse(sparkstation20.isValidForSlot(board,
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_VINTAGE_S8.get())), "nor a Workstation Computer's");
        final PersonalComputerBlockEntity workstation = place(helper,
                ComputingModule.VINTAGE_WORKSTATION_COMPUTER.get(), WHERE.east(2));
        helper.assertFalse(workstation.isValidForSlot(workstation.hardwareLayout().motherboardSlot(),
                new ItemStack(HouseParts.SUN_BOARD_MBUS.get())), "and a Workstation Computer takes no Sun board");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void sbusSlots_takeTheSbusCards(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.SUN_SPARKSTATION_5.get());
        final ComputerHardwareLayout layout = pc.hardwareLayout();
        pc.getHardware().setStackInSlot(layout.motherboardSlot(),
                new ItemStack(HouseParts.SUN_BOARD_SPARKSTATION_5.get()));
        helper.assertTrue(pc.isValidForSlot(layout.pcieStart(), new ItemStack(HouseParts.GPU_SUN_CG3.get())),
                "an SBus slot takes the CG3");
        helper.assertFalse(pc.isValidForSlot(layout.pcieStart(), new ItemStack(HardwareItems.GPU_RAVE_PRO.get())),
                "but no PCI card");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void zx6000_runsTwoItanicsOnItsBoard(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = place(helper, ComputingModule.PAKARD_ZX6000.get());
        fill(pc, HouseParts.PAKARD_BOARD_ZX1.get(), HouseParts.CPU_INTEGRA_ITANIC_2_1000.get(),
                HardwareItems.RAM_DDR_1024.get());
        final ComputerBuild build = pc.currentBuild();
        helper.assertTrue(build != null && build.cpus().size() == 2 && build.rams().size() == 12,
                "the zx6000 runs two Itanic 2 on twelve modules: " + describe(build));
        helper.assertTrue(HouseWorkstations.ZX6000.era() == build.motherboard().era(), "on its Legacy board");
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

    /* The board, a processor in every processor slot (none for a soldered board), a module in every memory slot. */
    private static void fill(final PersonalComputerBlockEntity computer, final Item board, final Item cpu,
                             final Item ram) {
        final ComputerHardwareLayout layout = computer.hardwareLayout();
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(layout.motherboardSlot(), new ItemStack(board));
        for (int i = 0; cpu != null && i < layout.cpuCount(); i++) {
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
