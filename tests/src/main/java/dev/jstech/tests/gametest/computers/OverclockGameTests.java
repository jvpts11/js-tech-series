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

import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.chain.machine.AirSeparationBlockEntity;
import dev.jstech.computers.hardware.LiquidNitrogen;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.item.NitrogenDewarItem;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Overclocking (computers/docs/design/temperature.md): a processor set faster does more and makes more heat; one set
 * past what it holds crashes, or never starts and goes back to its own settings, which the next self-test says; a pot
 * of liquid nitrogen keeps it cold enough for a clock air never holds, until it boils dry.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OverclockGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final int A_SECOND = 20;

    private OverclockGameTests() {
    }

    /** A clock a little over its own gives the work and the watts that go with it, and lasts through a save. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void clock_givesMoreWorkForMoreWatts(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        open(pc);
        final long work = pc.capacity();
        final int watts = pc.partsWatts();
        pc.overclock(new Overclock(10, 50));
        helper.assertTrue(pc.capacity() > work, "it does more: " + pc.capacity() + " over " + work);
        helper.assertTrue(pc.partsWatts() > watts, "for more watts: " + pc.partsWatts() + " over " + watts);
        final CompoundTag saved = pc.saveWithoutMetadata(helper.getLevel().registryAccess());
        pc.overclock(Overclock.STOCK);
        pc.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertTrue(pc.overclock().equals(new Overclock(10, 50)), "kept with the machine: " + pc.overclock());
        helper.succeed();
    }

    /** A processor its maker locked goes no further than its bus, whatever the setup asks. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void clock_ofALockedProcessorStopsAtItsBus(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        processor(pc, new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C3_4160.get()));
        pc.overclock(new Overclock(40, 100));
        helper.assertTrue(pc.overclock().clock() == Overclock.MOST_LOCKED, "locked: " + pc.overclock());
        helper.succeed();
    }

    /** Settings kept for another day run at nothing, last through a save, and are told to the setup with the cooler. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void keptSettings_waitInTheFirmware(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        open(pc);
        final Overclock another = new Overclock(12, 75);
        pc.keepOverclock(another);
        helper.assertTrue(pc.overclock().stock(), "it runs as it was sold");
        final CompoundTag saved = pc.saveWithoutMetadata(helper.getLevel().registryAccess());
        pc.keepOverclock(Overclock.STOCK);
        pc.loadWithComponents(saved, helper.getLevel().registryAccess());
        pc.getHardware().setStackInSlot(pc.hardwareLayout().coolerStart(),
                new ItemStack(CoolingItems.NITROGEN_POT.get()));
        final FirmwareStatePayload.Tuning tuning = FirmwarePayloads.buildFirmwareState(helper.getLevel(), pc,
                IHostAddress.of(pc.getBlockPos())).tuning();
        helper.assertTrue(tuning != null && tuning.kept().equals(another), "kept with the machine: " + tuning);
        helper.assertTrue(tuning.coolerWatts() == LiquidNitrogen.DRY_WATTS && !tuning.cooler().isEmpty(),
                "a dry pot is all that cools it: " + tuning);
        pc.pourNitrogen(LiquidNitrogen.POT);
        helper.assertTrue(pc.cpuCoolingWatts() == LiquidNitrogen.COLD_WATTS, "cold: " + pc.cpuCoolingWatts());
        helper.succeed();
    }

    /** Settings the processor cannot run at bring the machine down; it is back at its own, and the setup knows why. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void settings_thatNeverStartGoBackToTheProcessorsOwn(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        open(pc);
        pc.overclock(new Overclock(100, 0));
        helper.succeedWhen(() -> {
            helper.assertTrue(pc.overclock().stock(), "back at its own settings; got " + pc.overclock());
            helper.assertFalse(pc.isRunning(), "and dark");
            final FirmwareStatePayload state = FirmwarePayloads.buildFirmwareState(helper.getLevel(), pc,
                    IHostAddress.of(pc.getBlockPos()));
            helper.assertTrue(state.tuning() != null && state.tuning().failed(), "which its self-test will say");
        });
    }

    /** Nitrogen poured in the pot keeps the processor under zero at a clock no fan holds, boiling off as it works. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void nitrogen_holdsAClockAirNeverDoes(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        open(pc);
        final ComputerHardwareLayout layout = pc.hardwareLayout();
        helper.assertTrue(pc.nitrogen() == -1 && pc.pourNitrogen(500) == 0, "nothing to pour it in without a pot");
        pc.getHardware().setStackInSlot(layout.coolerStart(), new ItemStack(CoolingItems.NITROGEN_POT.get()));
        helper.assertTrue(pc.pourNitrogen(5_000) == LiquidNitrogen.POT, "the pot takes a litre");
        helper.startSequence()
                .thenExecuteAfter(2, pc::settleHeat)
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(pc.thermal().celsius() < -50, "it is cold: " + pc.thermal().celsius());
                    pc.overclock(new Overclock(45, 250));
                })
                .thenExecuteAfter(5 * A_SECOND, () -> {
                    helper.assertTrue(pc.isRunning() && pc.crashPage() == null && !pc.overclock().stock(),
                            "it holds at " + pc.thermal().celsius() + " °C");
                    helper.assertTrue(pc.nitrogen() < LiquidNitrogen.POT, "boiling off: " + pc.nitrogen());
                })
                .thenSucceed();
    }

    /** A Dewar fills at an Air Separation Unit from the nitrogen it has made, and holds no more than it can. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void dewar_fillsAtTheAirSeparationUnit(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("air_separation_unit"));
        final ItemStack dewar = new ItemStack(CoolingItems.NITROGEN_DEWAR.get());
        NitrogenDewarItem.hold(dewar, 90_000);
        helper.assertTrue(NitrogenDewarItem.held(dewar) == LiquidNitrogen.DEWAR, "no more than it takes");
        // A step of ten seconds gives 780 mB of the gas, and a millibucket of the liquid takes four of them.
        helper.succeedWhen(() -> helper.assertTrue(((AirSeparationBlockEntity) machineAt(helper, terminal))
                .liquefied(100) == 100, "it has made nitrogen to draw off"));
    }

    /* Puts in a processor whose clock is open. */
    private static void open(final PersonalComputerBlockEntity pc) {
        processor(pc, new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C5_4690K.get()));
    }

    private static void processor(final PersonalComputerBlockEntity pc, final ItemStack cpu) {
        pc.getHardware().setStackInSlot(pc.hardwareLayout().cpuSlot(0), cpu);
    }
}
