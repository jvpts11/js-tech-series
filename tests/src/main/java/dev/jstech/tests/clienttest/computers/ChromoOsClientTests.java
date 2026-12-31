/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.BootSequenceScreen;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * ChromoOS on the glass: its desktop in the face of each age, with the launcher up, searched, and the quick settings
 * up; its About page and the question Powerwash asks; ChromoOS Flex's installer from its first page to its last; and
 * the page a machine stops at when the system cannot start.
 */
public final class ChromoOsClientTests {

    private static final int SETTLE = 6;
    private static final int WAIT = 200;
    private static final int BOOT_WAIT = 1_600;
    /** Long enough for the copy to run its course under the ceiling every copy is held to. */
    private static final int COPY_WAIT = 2_000;
    private static final int MOST_MODULES = 4;
    private static final String SETTINGS = "jsc:settings";
    private static final String KERNEL = "boot/vmlinuz";

    private static final BlockPos MACHINE = new BlockPos(3, 2, 3);
    private static final BlockPos MONITOR = MACHINE.east();
    private static final BlockPos AT_MONITOR = MONITOR.north(2);
    private static final BlockPos DRIVE = MACHINE.west();
    private static final ResourceLocation CHROMO_OS =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "chromo_os");

    private ChromoOsClientTests() {
    }

    @ClientTest(timeoutTicks = 3600)
    public static void standard_opensItsLauncherAndItsQuickSettings(final ClientTestContext ctx) {
        shellOf(ctx, EraKit.STANDARD.computer(), EraKit.STANDARD.computerBoard(), EraKit.STANDARD.monitor());
    }

    @ClientTest(timeoutTicks = 3600)
    public static void advanced_opensItsLauncherAndItsQuickSettings(final ClientTestContext ctx) {
        shellOf(ctx, EraKit.ADVANCED.computer(), EraKit.ADVANCED.computerBoard(), EraKit.ADVANCED.monitor());
    }

    @ClientTest(timeoutTicks = 3600)
    public static void exa_opensItsLauncherAndItsQuickSettings(final ClientTestContext ctx) {
        shellOf(ctx, ComputingModule.EXA_PERSONAL_COMPUTER.get(), ExaBoards.MOTHERBOARD_ATX_EXA_1954.get(),
                ComputingModule.EXA_MONITOR.get());
    }

    /** Settings has its page about the system, whose Reset asks before anything goes. */
    @ClientTest(timeoutTicks = 3600)
    public static void settings_showsAboutChromoOsAndAsksBeforeAPowerwash(final ClientTestContext ctx) {
        atTheDesktop(ctx, EraKit.STANDARD.computer(), EraKit.STANDARD.computerBoard(), EraKit.STANDARD.monitor());
        ctx.then(SETTLE, () -> DesktopScreen.requestOpen(SETTINGS))
                .thenWaitUntil(() -> settings(ctx) != null, WAIT, "Settings to open")
                .then(SETTLE, () -> settings(ctx).showPage(SettingsSubject.ABOUT_CHROMO))
                .thenWaitUntil(() -> settings(ctx).at("powerwash")[0] > 0, WAIT, "the page about ChromoOS")
                .thenScreenshot(SETTLE, "about")
                .then(0, () -> ctx.clickDesktop(settings(ctx).at("powerwash")))
                .thenWaitUntil(() -> settings(ctx).at("powerwash.agree")[0] > 0, WAIT, "it to ask first")
                .thenScreenshot(SETTLE, "powerwash-asks");
    }

    /** ChromoOS Flex asks everything on one page, offers to be tried, and copies itself to the disk. */
    @ClientTest(timeoutTicks = 3600)
    public static void flex_installsFromItsOnePage(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.setBlock(MACHINE, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity mainframe = world.blockEntity(MACHINE, MainframeBlockEntity.class);
                    TestWorldBuilder.installMainframeParts(mainframe, StorageTier.HDD, true);
                    mainframe.togglePower();
                    world.setBlock(DRIVE, ComputingModule.CD_DRIVE.get());
                    final ItemStack disc = new ItemStack(ComputingModule.CD_ROM.get());
                    MediaItem.setKind(disc, MediaKind.OS_INSTALL);
                    MediaItem.setPayload(disc, CHROMO_OS);
                    world.blockEntity(DRIVE, MediaReaderBlockEntity.class).mediaSlot().setStackInSlot(0, disc);
                    world.placeMonitor(MONITOR, Direction.NORTH);
                })
                .thenServer(SETTLE * 2, level -> {
                    final MainframeBlockEntity mainframe = TestWorldBuilder.at(level, ctx.origin())
                            .blockEntity(MACHINE, MainframeBlockEntity.class);
                    mainframe.setNeedsPost(false);
                    FirmwarePayloads.beginInstall(level, mainframe, -1L, -1);
                })
                .thenTeleport(SETTLE, AT_MONITOR, Direction.SOUTH)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(InstallerScreen.class, WAIT)
                .thenAssert(1, () -> "SETTINGS".equals(ctx.screen(InstallerScreen.class).pageName()),
                        "it opens on the one page it asks")
                .thenScreenshot(SETTLE, "flex-start")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_DOWN))
                .thenScreenshot(SETTLE, "flex-try")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_UP))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "COPY".equals(ctx.screen(InstallerScreen.class).pageName()), WAIT,
                        "an empty disk to be written without a question")
                .thenScreenshot(SETTLE, "flex-copy")
                .thenWaitUntil(() -> "DONE".equals(ctx.screen(InstallerScreen.class).pageName()), COPY_WAIT,
                        "the copy to end")
                .thenScreenshot(SETTLE, "flex-done");
    }

    /** With its kernel gone the machine stops at the system's own page. */
    @ClientTest(timeoutTicks = 3600)
    public static void damaged_stopsAtItsRecoveryPage(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity machine = placed(world, EraKit.STANDARD.computer(),
                            EraKit.STANDARD.computerBoard());
                    ctx.assertTrue(RemovedFiles.remove(machine.diskInSlot(0), KERNEL), "the kernel is deleted");
                    machine.setChanged();
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.NORTH, EraKit.STANDARD.monitor());
                })
                .thenWaitUntilServer(level -> TestWorldBuilder.at(level, ctx.origin())
                        .blockEntity(MACHINE, PersonalComputerBlockEntity.class).haltedAtPost(), BOOT_WAIT,
                        "the machine to stop", level -> "")
                .thenTeleport(SETTLE, AT_MONITOR, Direction.SOUTH)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(BootSequenceScreen.class, WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "recovery");
    }

    /* That machine's desktop: as it comes up, with the launcher up, searched, and with the quick settings up. */
    private static void shellOf(final ClientTestContext ctx, final Block block, final Item board,
                                final Block monitor) {
        atTheDesktop(ctx, block, board, monitor);
        ctx.thenScreenshot(SETTLE, "desktop")
                .then(0, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenAssert(1, () -> desktop(ctx).chromoLauncherOpen(), "the launcher opens from the shelf")
                .thenScreenshot(SETTLE, "launcher")
                .then(0, () -> ctx.type("calc"))
                .thenScreenshot(SETTLE, "search")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> desktop(ctx).windowFor("jsc:calculator") != null, WAIT,
                        "Enter to open the app the search found")
                .thenAssert(1, () -> !desktop(ctx).chromoOpen(), "and the launcher to be put away")
                .then(SETTLE, () -> ctx.click(desktop(ctx).chromoStatusPoint()[0],
                        desktop(ctx).chromoStatusPoint()[1]))
                .thenAssert(1, () -> desktop(ctx).chromoOpen() && !desktop(ctx).chromoLauncherOpen(),
                        "the quick settings open from the status")
                .thenScreenshot(SETTLE, "quick-settings")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAssert(1, () -> !desktop(ctx).chromoOpen(), "Escape puts them away and leaves the desktop up");
    }

    /* The player at the desktop of a machine of that age that has just come up. */
    private static void atTheDesktop(final ClientTestContext ctx, final Block block, final Item board,
                                     final Block monitor) {
        ctx.thenBuild(0, world -> {
                    placed(world, block, board).togglePower();
                    world.placeMonitor(MONITOR, Direction.NORTH, monitor);
                })
                .thenTeleport(SETTLE, AT_MONITOR, Direction.SOUTH)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear());
    }

    /* A computer round that board with ChromoOS on its disk, still off. */
    private static PersonalComputerBlockEntity placed(final TestWorldBuilder world, final Block block,
                                                      final Item board) {
        world.setBlock(MACHINE, block.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        final PersonalComputerBlockEntity machine = world.blockEntity(MACHINE, PersonalComputerBlockEntity.class);
        final MotherboardSpec spec = EraParts.board(board);
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        for (int n = 0; n < Math.min(MOST_MODULES, spec.ramSlots()); n++) {
            hardware.setStackInSlot(map.ramSlot(n), new ItemStack(EraParts.ramFor(board)));
        }
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(spec.era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(spec.era())));
        hardware.setStackInSlot(map.pcieStart(), new ItemStack(EraParts.cardFor(board, GpuSpec.class)));
        // The Exa has no stock cooler of its own: its desks carry the Advanced's on.
        hardware.setStackInSlot(map.coolerStart(), new ItemStack(EraParts.coolerFor(
                spec.era() == HardwareEra.EXA ? HardwareEra.ADVANCED : spec.era())));
        if (!machine.installOs(CHROMO_OS)) {
            throw new IllegalStateException("ChromoOS does not go on the machine");
        }
        machine.setSystemWelcome(machine.systemWelcome().met());
        machine.setChanged();
        return machine;
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }

    private static @Nullable SettingsApp settings(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, SETTINGS, SettingsApp.class);
    }
}
