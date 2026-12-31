/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.ServerTasksApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.lwjgl.glfw.GLFW;

/**
 * The two Frames servers on a zx6000, the workstation whose processors they were made for
 * (computers/docs/design/operating-systems.md): the window each one opens on, with what the machine really does and how
 * it is really set, and Server 2003's Setup from its blue pages, where a partition is made and another is left where it
 * is, to the server's own graphical ones.
 */
public final class FramesServerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int BOOT_WAIT = 1_200;
    private static final int COPY_WAIT = 3_000;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation SERVER_2003 = id("frames_server_2003");
    private static final ResourceLocation SERVER_2008 = id("frames_server_2008");
    private static final long OLD_MB = 200_000L;

    private FramesServerClientTests() {
    }

    /** Server 2003 opens on the roles it has, and each one's link opens what looks after it. */
    @ClientTest(timeoutTicks = 4_000)
    public static void server2003_opensOnWhatItDoes(final ClientTestContext ctx) {
        started(ctx, SERVER_2003)
                .thenWaitUntil(() -> tasks(ctx, "Manage Your Server") != null
                        && tasks(ctx, "Manage Your Server").ready(), SCREEN_WAIT, "the window it opens on")
                .thenAssert(1, () -> tasks(ctx, "Manage Your Server").roles().contains("messenger_service")
                        && tasks(ctx, "Manage Your Server").roles().contains("files"),
                        "it tells of the service put on it and of the folder it shares")
                .thenScreenshot(SETTLE * 3, "server-2003")
                .then(SETTLE, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenScreenshot(SETTLE, "server-2003-start")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> ctx.clickDesktop(tasks(ctx, "Manage Your Server").point("name")))
                .thenWaitUntil(() -> desktop(ctx).windowFor("jsc:system_properties") != null, SCREEN_WAIT,
                        "Name and Domain opens the machine's properties")
                .thenScreenshot(SETTLE * 3, "server-2003-properties");
    }

    /** Server 2008 opens on what is to be set, and what is asked not to come up does not. */
    @ClientTest(timeoutTicks = 4_000)
    public static void server2008_opensOnWhatIsLeftToSet(final ClientTestContext ctx) {
        started(ctx, SERVER_2008)
                .thenWaitUntil(() -> tasks(ctx, "Initial Configuration Tasks") != null
                        && tasks(ctx, "Initial Configuration Tasks").ready(), SCREEN_WAIT, "the window it opens on")
                .thenScreenshot(SETTLE * 3, "server-2008")
                .then(SETTLE, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenScreenshot(SETTLE, "server-2008-start")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> ctx.clickDesktop(tasks(ctx, "Initial Configuration Tasks").point("startup")))
                .thenWaitUntilServer(level -> !computer(ctx, level).systemWelcome().showAtStartup(), SCREEN_WAIT,
                        "the machine keeps that it is not wanted again", level -> "")
                .then(SETTLE, () -> ctx.clickDesktop(tasks(ctx, "Initial Configuration Tasks").point("close")))
                .thenWaitUntil(() -> desktop(ctx).windowFor("Initial Configuration Tasks") == null, SCREEN_WAIT,
                        "Close closes it");
    }

    /** Its Setup makes a partition and asks before one goes, each on a page of its own, and then copies. */
    @ClientTest(timeoutTicks = 9_000)
    public static void server2003_setsItselfUpOnPagesOfItsOwn(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity computer = workstation(world);
            final ItemStack disk = computer.diskInSlot(0);
            final DiskLayout empty = DiskLayout.empty(DiskPartitions.layout(disk).scheme(),
                    DiskPartitions.layout(disk).diskMb());
            DiskPartitions.relayout(disk, empty.create(0L, OLD_MB, FileSystemType.NTFS, PartitionRole.DATA).layout());
            computer.getHardware().setStackInSlot(computer.hardwareLayout().bayStart(),
                    new ItemStack(HardwareItems.INTERNAL_CD_DRIVE.get()));
            final ItemStack disc = new ItemStack(ComputingModule.CD_ROM.get());
            MediaItem.setKind(disc, MediaKind.OS_INSTALL);
            MediaItem.setPayload(disc, SERVER_2003);
            computer.front().insert(0, disc);
            computer.togglePower();
            world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.LEGACY_MONITOR.get());
        })
                .thenServer(SETTLE * 3, level -> {
                    final PersonalComputerBlockEntity computer = computer(ctx, level);
                    computer.setNeedsPost(false);
                    FirmwarePayloads.beginInstall(level, computer, -1L, -1);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(InstallerScreen.class, SCREEN_WAIT)
                .thenWaitUntil(() -> "DISK".equals(page(ctx)), SCREEN_WAIT, "it opens on the disks")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_UP))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_UP))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_D))
                .thenScreenshot(SETTLE, "server-setup-delete")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenScreenshot(1, "server-setup-still-asking")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntilServer(level -> partitions(ctx, level) == 1, SCREEN_WAIT,
                        "neither ENTER nor ESC deletes it", level -> "")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_DOWN))
                .thenScreenshot(SETTLE, "server-setup-list")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_C))
                .then(SETTLE, () -> {
                    for (int i = 0; i < 9; i++) {
                        ctx.key(GLFW.GLFW_KEY_BACKSPACE);
                    }
                    ctx.type("100000");
                })
                .thenScreenshot(SETTLE, "server-setup-create")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntilServer(level -> partitions(ctx, level) >= 2, SCREEN_WAIT, "the partition is made",
                        level -> "")
                .thenScreenshot(SETTLE * 2, "server-setup-made")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "FORMAT".equals(page(ctx)), SCREEN_WAIT, "ENTER asks how it is formatted")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "NAME".equals(page(ctx)), COPY_WAIT, "the files copied, it asks its name")
                .thenScreenshot(SETTLE, "server-setup-name")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "COPY".equals(page(ctx)), SCREEN_WAIT, "and goes on copying")
                .thenScreenshot(SETTLE * 8, "server-setup-copy")
                .thenWaitUntil(() -> "DONE".equals(page(ctx)), COPY_WAIT, "to the end")
                .thenScreenshot(SETTLE, "server-setup-done");
    }

    /* The workstation running that system, with a service, a mirror and a shared folder on it, at its desktop. */
    private static ClientTestContext started(final ClientTestContext ctx, final ResourceLocation system) {
        return ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity computer = workstation(world);
            if (!computer.installOs(system)) {
                throw new IllegalStateException("could not install " + system + " on the zx6000");
            }
            computer.console().install("jsc:messenger_service");
            computer.console().install("jsc:mirror_server");
            computer.console().settings().share("Users/Public/Documents", false);
            computer.togglePower();
            world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.LEGACY_MONITOR.get());
        })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE * 3, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !desktop(ctx).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE * 5, () -> { });
    }

    /* A zx6000 with both its processors, its memory and a disk, switched off. */
    private static PersonalComputerBlockEntity workstation(final TestWorldBuilder world) {
        world.setBlock(COMPUTER, ComputingModule.PAKARD_ZX6000.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        final PersonalComputerBlockEntity computer = world.blockEntity(COMPUTER, PersonalComputerBlockEntity.class);
        final ComputerHardwareLayout layout = computer.hardwareLayout();
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(layout.motherboardSlot(), new ItemStack(HouseParts.PAKARD_BOARD_ZX1.get()));
        for (int i = 0; i < layout.cpuCount(); i++) {
            hardware.setStackInSlot(layout.cpuSlot(i),
                    new ItemStack(HouseParts.CPU_INTEGRA_ITANIC_2_1000.get()));
        }
        for (int i = 0; i < layout.ramCount(); i++) {
            hardware.setStackInSlot(layout.ramSlot(i), new ItemStack(HardwareItems.RAM_DDR_1024.get()));
        }
        // Its board has no picture of its own, and its slots are PCI.
        hardware.setStackInSlot(layout.pcieStart(), new ItemStack(HardwareItems.GPU_VOODOO_GFX.get()));
        hardware.setStackInSlot(layout.psuSlot(), new ItemStack(HardwareItems.PSU_500B.get()));
        hardware.setStackInSlot(layout.diskStart(), new ItemStack(ComputingModule.disk(StorageTier.HDD,
                DiskSize.GB_500)));
        return computer;
    }

    private static int partitions(final ClientTestContext ctx, final ServerLevel level) {
        return DiskPartitions.layout(computer(ctx, level).diskInSlot(0)).partitions().size();
    }

    private static PersonalComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(COMPUTER, PersonalComputerBlockEntity.class);
    }

    private static ServerTasksApp tasks(final ClientTestContext ctx, final String title) {
        return DesktopSteps.app(ctx, title, ServerTasksApp.class);
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }

    private static String page(final ClientTestContext ctx) {
        final InstallerScreen screen = ctx.openScreen(InstallerScreen.class);
        return screen == null ? "" : screen.pageName();
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
