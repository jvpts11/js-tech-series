/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.FirmwareSettings;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The firmwares no PC ever had (computers/docs/design/operating-systems.md): whose each machine's is, a machine told to
 * stop at its own standing there until it is told what to start, one that finds nothing to start standing there too,
 * and what the firmware keeps going with the machine's save.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FirmwareHouseGameTests {

    private static final String ARENA = "empty";
    private static final int LONG_TEST = 900;
    private static final int SETTLE = 4;
    private static final int PAST_ITS_END = 40;
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static final BlockPos BESIDE = new BlockPos(7, 2, 3);
    private static final ResourceLocation DEBIAN =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");

    private FirmwareHouseGameTests() {
    }

    @GameTest(template = ARENA)
    public static void mainframe_hasImbsConsoleAndAPcAPcs(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(AT);
        final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(BESIDE);
        helper.assertTrue(mainframe.firmwareHouse() == FirmwareHouse.IMB_HMC, "a Standard Mainframe is set up at "
                + "IMB's Hardware Management Console, not at " + mainframe.firmwareHouse());
        helper.assertTrue(pc.firmwareHouse() == FirmwareHouse.PC, "and a Personal Computer has a PC's firmware");
        helper.assertTrue(ComputingModule.VINTAGE_MAINFRAME.get().madeByImb()
                && ComputingModule.EXA_MAINFRAME.get().madeByImb(), "the first Mainframe and the last are IMB's too");
        helper.assertFalse(ComputingModule.STARFLARE_MAINFRAME.get().madeByImb()
                || ComputingModule.HYPERDOME_2_MAINFRAME.get().madeByImb()
                || ComputingModule.QUINCE_MAINFRAME_STANDARD.get().madeByImb(), "and the other houses' are not");
        final FirmwareHouseState said = FirmwarePayloads.buildFirmwareState(helper.getLevel(), mainframe,
                IHostAddress.of(mainframe.getBlockPos())).house();
        helper.assertTrue(said.house() == FirmwareHouse.IMB_HMC && said.parts().size() == 1
                && said.parts().getFirst().runs(), "which reads it as one partition with all there is in it");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG_TEST)
    public static void autoBootOff_standsAtTheFirmwareUntilItIsTold(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(AT,
                DEBIAN);
        mainframe.setFirmwareSettings(mainframe.firmwareSettings().withAutoBoot(false));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertFalse(mainframe.needsPost(), "its self-test runs out"))
                .thenExecuteAfter(PAST_ITS_END, () -> {
                    helper.assertTrue(mainframe.atFirmware() && mainframe.haltedAtPost() && !mainframe.booting(),
                            "it stands at its firmware, with a system on its disk and all");
                    helper.assertTrue(MonitorBlock.entryFor(mainframe, false) == MonitorBlock.Entry.FIRMWARE,
                            "and that is what its monitor shows");
                    mainframe.bootPastFirmware();
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(!mainframe.atFirmware()
                        && (mainframe.booting() || mainframe.atBootMenu()), "told to go on, it starts its system"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG_TEST)
    public static void autoBootOff_askedForOnceDoesNotStopThatTime(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(AT,
                DEBIAN);
        mainframe.setFirmwareSettings(mainframe.firmwareSettings().withAutoBoot(false));
        mainframe.setNeedsPost(true);
        mainframe.bootPastFirmware();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertFalse(mainframe.needsPost(), "its self-test runs out"))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(!mainframe.atFirmware()
                        && (mainframe.booting() || mainframe.atBootMenu()),
                        "restarted into its system, it goes on without stopping"))
                .thenExecute(() -> mainframe.setNeedsPost(true))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.atFirmware(), "and stops there again the next time"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG_TEST)
    public static void nothingToStart_leavesItAtItsFirmwareAndSaysSo(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(AT,
                DEBIAN);
        mainframe.formatDisk(OsDisks.systemDiskSlot(mainframe.diskSlots(), mainframe::diskInSlot, -1));
        mainframe.setNeedsPost(true);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertFalse(mainframe.needsPost(), "its self-test runs out"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(mainframe.haltedAtPost() && !mainframe.atFirmware(),
                            "with nothing on any disk it has nowhere to go");
                    helper.assertTrue(MonitorBlock.entryFor(mainframe, false) == MonitorBlock.Entry.FIRMWARE,
                            "and its monitor is at its firmware");
                    helper.assertTrue(FirmwarePayloads.buildFirmwareState(helper.getLevel(), mainframe,
                            IHostAddress.of(mainframe.getBlockPos())).house().failed(), "which says it failed");
                    helper.assertTrue(mainframe.installOs(DEBIAN), "a system on its disk");
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.booting() || mainframe.atBootMenu(),
                        "is started by itself, since nobody told it to stop"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void settings_areKeptAndAnOlderSaveStartsAnything(final GameTestHelper helper) {
        final CompoundTag tag = new CompoundTag();
        final FirmwareSettings set = FirmwareSettings.NEW.withAutoBoot(false).withSecurity(StartupSecurity.REDUCED);
        set.save(tag);
        helper.assertTrue(FirmwareSettings.load(tag).equals(set), "they come back as they were");
        final FirmwareSettings before = FirmwareSettings.load(new CompoundTag());
        helper.assertTrue(before.autoBoot() && before.security() == StartupSecurity.NONE,
                "and a machine saved before there were any goes on starting whatever it did");
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(AT,
                DEBIAN);
        mainframe.setFirmwareSettings(set);
        mainframe.standAtFirmware();
        final CompoundTag saved = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
        mainframe.setFirmwareSettings(FirmwareSettings.NEW);
        mainframe.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertTrue(mainframe.firmwareSettings().equals(set) && mainframe.atFirmware(),
                "a machine left at its firmware is there when the world opens again");
        helper.succeed();
    }
}
