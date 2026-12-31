/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MountedFolders;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.lwjgl.glfw.GLFW;

/**
 * bsdinstall and the System V installer, on the glass: opening on their first page and stepping through the ones
 * that ask nothing more than Enter; the System V case stops at the copy, and the bsdinstall case runs on through
 * its services page to the last one. Frames XP's setup is photographed where it turns graphical, on the side panel
 * that carries the maker's lockup.
 *
 * <p>Every page a player sees belongs to the machine, the way every other installer's does; this only exercises
 * the two new shapes, {@code DIALOG_BOX} and the System V console, and the pages that are new to both of them.
 */
public final class GuidedInstallerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    /** Long enough for the extraction to run its course under the 90-second ceiling every copy is held to. */
    private static final int COPY_WAIT = 2_000;

    private static final BlockPos MACHINE = new BlockPos(5, 2, 2);
    private static final BlockPos DRIVE = new BlockPos(4, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FREEBSD =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "freebsd");
    private static final ResourceLocation NETBSD = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "netbsd");
    private static final ResourceLocation UNIX = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "unix");
    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
    private static final ResourceLocation MINT =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "linux_mint");
    private static final ResourceLocation DROIDIX =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "droidix");

    private GuidedInstallerClientTests() {
    }

    /**
     * bsdinstall opens on its own welcome dialog, in its own navy-and-grey shape, and Enter carries it on
     * through the pages that only ask to be confirmed, through the extraction and on to the services page,
     * where a switch ticked there is still ticked once the machine reaches its last page.
     */
    @ClientTest(timeoutTicks = 2_400)
    public static void bsdInstall_stopsOnServicesAndCarriesSshdThroughToTheEnd(final ClientTestContext ctx) {
        atTheInstaller(ctx, FREEBSD, ComputingModule.CD_DRIVE.get(), ComputingModule.CD_ROM.get())
                .thenScreenshot(2, "bsdinstall-welcome")
                .thenAssert(1, () -> "WELCOME".equals(installer(ctx).pageName()), "bsdinstall opens on its welcome")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "NAME".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "Enter carries the welcome on to the hostname page")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "COMPONENTS".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "and on again to the components page")
                .thenScreenshot(2, "bsdinstall-components")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_SPACE))
                .thenScreenshot(2, "bsdinstall-components-ports-unticked")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "DISK".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "and on to the disk page")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "MIRROR".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "and on to the Mirror page")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "COPY".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "the extraction begins")
                .thenScreenshot(2, "bsdinstall-extraction")
                .thenWaitUntil(() -> "SERVICES".equals(installer(ctx).pageName()), COPY_WAIT,
                        "the extraction stops on the services page rather than finishing behind it")
                .thenScreenshot(2, "bsdinstall-services")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_DOWN))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_SPACE))
                .thenAssert(1, () -> "SERVICES".equals(installer(ctx).pageName()),
                        "ticking sshd does not carry the page on by itself")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "DONE".equals(installer(ctx).pageName())
                        || "DESKTOP".equals(installer(ctx).pageName()), SCREEN_WAIT, "Enter carries Services on")
                .then(SETTLE, () -> {
                    if ("DESKTOP".equals(installer(ctx).pageName())) {
                        ctx.key(GLFW.GLFW_KEY_ENTER);
                    }
                })
                .thenWaitUntil(() -> "DONE".equals(installer(ctx).pageName()), COPY_WAIT,
                        "and on to the last page once every page that asks has been answered")
                .thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(MACHINE)) instanceof MainframeBlockEntity m
                                && m.console() != null && m.console().settings().remoteAllowed(),
                        SCREEN_WAIT, "Down then Space on the services page ticks sshd, not the row the cursor "
                                + "started on", level -> "");
    }

    /** The System V installer asks the disk and the name on one page, in its own reverse-video console. */
    @ClientTest(timeoutTicks = 1200)
    public static void systemV_opensOnItsSettingsPageInItsOwnConsole(final ClientTestContext ctx) {
        atTheInstaller(ctx, UNIX, ComputingModule.FLOPPY_DRIVE.get(), ComputingModule.FLOPPY_DISK.get())
                .thenScreenshot(2, "sysv-settings")
                .thenAssert(1, () -> "SETTINGS".equals(installer(ctx).pageName()),
                        "the disk and the name are asked together, on the one page this style has before the copy")
                .then(SETTLE, () -> ctx.type("DESK"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "COPY".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "the name typed in carries the page on to the one copy this system makes");
    }

    /**
     * Frames XP's setup turns graphical partway through its copy: the side panel carries the maker's lockup in its
     * header while it asks the name, and the lockup alone over the middle of the ground while the copy asks nothing.
     */
    @ClientTest(timeoutTicks = 2_400)
    public static void framesXp_setupCarriesItsLockupOnTheSidePanel(final ClientTestContext ctx) {
        atTheInstaller(ctx, FRAMES_XP, ComputingModule.CD_DRIVE.get(), ComputingModule.CD_ROM.get())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "FORMAT".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "ENTER on the partition chosen asks how it is formatted")
                .thenScreenshot(2, "xp-setup-format")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "NAME".equals(installer(ctx).pageName()), COPY_WAIT,
                        "the text-mode copy to hand over to the graphical setup, which asks the name")
                .thenScreenshot(2, "xp-setup-name")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "COPY".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "the name carries the setup on to its graphical copy")
                .thenScreenshot(2, "xp-setup-copy");
    }

    /** sysinst's own menu, its words folded inside its box, and the way out its page of disks has after the last. */
    @ClientTest(timeoutTicks = 2_400)
    public static void sysinst_foldsItsWordsAndIsLeftFromThePageOfDisks(final ClientTestContext ctx) {
        atTheInstaller(ctx, NETBSD, ComputingModule.CD_DRIVE.get(), ComputingModule.CD_ROM.get())
                .thenScreenshot(2, "sysinst-welcome")
                .thenAssert(1, () -> "WELCOME".equals(installer(ctx).pageName()), "sysinst opens on its menu")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "DISK".equals(installer(ctx).pageName()), SCREEN_WAIT,
                        "installing asks for the disk")
                .thenScreenshot(2, "sysinst-disks")
                // From the first row up is the last, the way out.
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_UP))
                .thenScreenshot(2, "sysinst-disks-exit")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> !(ctx.mc().screen instanceof InstallerScreen), SCREEN_WAIT,
                        "Exit leaves the installer")
                .thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(MACHINE)) instanceof MainframeBlockEntity m
                                && m.installer() == null && !m.hasOs(), SCREEN_WAIT, "with nothing on the disk",
                        level -> "");
    }

    /**
     * Mint's "Something else": two partitions made in the free space beside a Frames, the system on one and the
     * player's files on the other, the folder already taken told as taken, and the install then keeping each where
     * it was put.
     */
    @ClientTest(timeoutTicks = 4_800)
    public static void mint_somethingElse_putsEachFolderOnThePartitionItWasGiven(final ClientTestContext ctx) {
        final ClientTestContext there = atTheInstaller(ctx, MINT, ComputingModule.DVD_DRIVE.get(),
                ComputingModule.DVD_ROM.get(), GuidedInstallerClientTests::besideAFrames)
                .thenAssert(1, () -> "DISK".equals(installer(ctx).pageName()), "Mint opens on the installation type")
                .thenScreenshot(2, "mint-type");
        press(ctx, there, "Something else");
        press(ctx, there, "Continue");
        // The system's: 140,000 MB at the start of what is free.
        press(ctx, there, "row.sda.free");
        press(ctx, there, "add");
        sized(ctx, there, "140000");
        press(ctx, there, "form.ok");
        there.thenWaitUntil(() -> installer(ctx).point("row.sda3") != null, SCREEN_WAIT, "the partition is made");
        // The player's files, on the last 32,000 MB of it.
        press(ctx, there, "row.sda.free");
        press(ctx, there, "add");
        sized(ctx, there, "32000");
        press(ctx, there, "form.end");
        press(ctx, there, "form.mount");
        there.then(2, () -> point(ctx, "choice.1")).thenScreenshot(2, "mint-create");
        press(ctx, there, "choice.1");
        press(ctx, there, "form.ok");
        there.thenWaitUntil(() -> installer(ctx).point("row.sda4") != null, SCREEN_WAIT, "and the second one");
        press(ctx, there, "row.sda.free");
        press(ctx, there, "add");
        press(ctx, there, "form.mount");
        there.then(2, () -> point(ctx, "choice.3")).thenScreenshot(2, "mint-taken")
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE));
        press(ctx, there, "row.sda3");
        there.then(2, () -> ctx.pointAt(1, 1)).thenScreenshot(2, "mint-table");
        press(ctx, there, "change");
        there.thenScreenshot(2, "mint-change").then(2, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE));
        press(ctx, there, "install");
        there.thenScreenshot(4, "mint-write");
        press(ctx, there, "Continue");
        there.thenWaitUntil(() -> "NAME".equals(installer(ctx).pageName()) || "COPY".equals(installer(ctx).pageName()),
                        SCREEN_WAIT, "Install Now begins the copy")
                .thenScreenshot(2, "mint-who")
                .thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(MACHINE)) instanceof MainframeBlockEntity m
                                && MountedFolders.of(m.diskInSlot(0)).equals(Map.of("home", 4)),
                        SCREEN_WAIT, "with the player's files on the fourth partition", level -> "");
    }

    /**
     * Droidix's on a PC of its age: the name typed, the empty disk chosen before the one that holds files, the one
     * that holds them saying what goes before the button erases it, the ring filling, and the machine starting it.
     */
    @ClientTest(timeoutTicks = 7_200)
    public static void droidix_asksTheNameAndTheDiskAndStartsByItself(final ClientTestContext ctx) {
        final ClientTestContext there = ctx.thenBuild(0, world -> {
                    EraNetwork.bareComputer(world, EraKit.EXA, MACHINE, 2);
                    world.setBlock(DRIVE, ComputingModule.DOCK_STATION.get());
                    final ItemStack stick = new ItemStack(ComputingModule.USB_FLASH_DRIVE.get());
                    MediaItem.setKind(stick, MediaKind.OS_INSTALL);
                    MediaItem.setPayload(stick, DROIDIX);
                    world.blockEntity(DRIVE, MediaReaderBlockEntity.class).mediaSlot().setStackInSlot(0, stick);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(SETTLE * 3, level -> {
                    final PersonalComputerBlockEntity pc = exaComputer(ctx, level);
                    DiskFilesystem.write(pc.diskInSlot(0), "photos.txt", FileType.TXT, "kept", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    pc.setNeedsPost(false);
                    FirmwarePayloads.beginInstall(level, pc, -1L, -1);
                });
        there.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST).thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(InstallerScreen.class, SCREEN_WAIT)
                .thenAssert(1, () -> "NAME".equals(installer(ctx).pageName()), "it asks the name first")
                .then(2, () -> {
                    for (int i = 0; i < 24; i++) {
                        ctx.key(GLFW.GLFW_KEY_BACKSPACE);
                    }
                    ctx.type("Studio");
                })
                .thenScreenshot(2, "droidix-name");
        press(ctx, there, "next");
        there.thenWaitUntil(() -> "DISK".equals(installer(ctx).pageName()), SCREEN_WAIT, "and then the disk");
        press(ctx, there, "disk.0");
        press(ctx, there, "install");
        there.thenScreenshot(2, "droidix-warned")
                .thenAssert(1, () -> "DISK".equals(installer(ctx).pageName()), "one press erases nothing");
        press(ctx, there, "disk.1");
        there.thenScreenshot(2, "droidix-disk");
        press(ctx, there, "install");
        there.thenWaitUntil(() -> "COPY".equals(installer(ctx).pageName()), SCREEN_WAIT, "an empty disk is written at"
                        + " once")
                .thenScreenshot(30, "droidix-copy")
                .thenWaitUntil(() -> !(ctx.mc().screen instanceof InstallerScreen)
                        || "DONE".equals(installer(ctx).pageName()), COPY_WAIT * 2, "the copy ends")
                .thenScreenshot(2, "droidix-done")
                .thenWaitUntilServer(level -> exaComputer(ctx, level).installer() == null
                                && DROIDIX.equals(exaComputer(ctx, level).installedOsId()), SCREEN_WAIT * 2,
                        "and the machine starts it with nobody pressing anything", level -> "");
    }

    private static PersonalComputerBlockEntity exaComputer(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(MACHINE, PersonalComputerBlockEntity.class);
    }

    /* A disk with the firmware's partition and a Frames 10 on it, and as much again left free. */
    private static void besideAFrames(final MainframeBlockEntity mainframe) {
        final ItemStack disk = mainframe.diskInSlot(0);
        final DiskLayout empty = DiskLayout.empty(DiskPartitions.layout(disk).scheme(),
                DiskPartitions.layout(disk).diskMb());
        final long efi = 512L;
        DiskPartitions.relayout(disk, empty.create(0L, efi, FileSystemType.FAT32, PartitionRole.EFI).layout()
                .create(efi, 300_000L, FileSystemType.NTFS, PartitionRole.DATA).layout());
    }

    /* Waits for what goes by that name to be on the page, and presses it. */
    private static void press(final ClientTestContext ctx, final ClientTestContext there, final String named) {
        there.thenWaitUntil(() -> installer(ctx).point(named) != null, SCREEN_WAIT, named + " is there to press")
                .then(1, () -> {
                    final int[] at = installer(ctx).point(named);
                    ctx.click(at[0], at[1]);
                });
    }

    private static void point(final ClientTestContext ctx, final String named) {
        final int[] at = installer(ctx).point(named);
        ctx.pointAt(at[0], at[1]);
    }

    /* Types a size over the one the form came with. */
    private static void sized(final ClientTestContext ctx, final ClientTestContext there, final String megabytes) {
        there.then(2, () -> {
            for (int i = 0; i < 9; i++) {
                ctx.key(GLFW.GLFW_KEY_BACKSPACE);
            }
            ctx.type(megabytes);
        });
    }

    private static InstallerScreen installer(final ClientTestContext ctx) {
        return ctx.screen(InstallerScreen.class);
    }

    private static ClientTestContext atTheInstaller(final ClientTestContext ctx, final ResourceLocation system,
                                                     final Block driveBlock, final Item mediumItem) {
        return atTheInstaller(ctx, system, driveBlock, mediumItem, mainframe -> { });
    }

    /**
     * A machine with a guided installer's medium already in its drive, {@code before} done to it, the installer
     * already open on the glass and the player looking at it.
     */
    private static ClientTestContext atTheInstaller(final ClientTestContext ctx, final ResourceLocation system,
                                                     final Block driveBlock, final Item mediumItem,
                                                     final Consumer<MainframeBlockEntity> before) {
        return ctx.thenBuild(0, world -> {
                    world.setBlock(MACHINE, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity mainframe = world.blockEntity(MACHINE, MainframeBlockEntity.class);
                    TestWorldBuilder.installMainframeParts(mainframe, StorageTier.HDD, true);
                    mainframe.togglePower();
                    world.setBlock(DRIVE, driveBlock);
                    final ItemStack disc = new ItemStack(mediumItem);
                    MediaItem.setKind(disc, MediaKind.OS_INSTALL);
                    MediaItem.setPayload(disc, system);
                    world.blockEntity(DRIVE, MediaReaderBlockEntity.class).mediaSlot().setStackInSlot(0, disc);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(SETTLE * 3, level -> {
                    final MainframeBlockEntity mainframe = TestWorldBuilder.at(level, ctx.origin())
                            .blockEntity(MACHINE, MainframeBlockEntity.class);
                    mainframe.setNeedsPost(false);
                    before.accept(mainframe);
                    FirmwarePayloads.beginInstall(level, mainframe, -1L, -1);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(InstallerScreen.class, SCREEN_WAIT);
    }
}
