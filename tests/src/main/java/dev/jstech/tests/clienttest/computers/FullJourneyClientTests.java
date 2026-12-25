/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.AbstractMachineAssemblyScreen;
import dev.jstech.computers.client.BootSequenceScreen;
import dev.jstech.computers.client.CraftingComputerScreen;
import dev.jstech.computers.client.FirmwareScreen;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.client.MainframeScreen;
import dev.jstech.computers.client.ServerRackScreen;
import dev.jstech.computers.client.os.CraftingManagerApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.FilesApp;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.client.os.PatternStudioApp;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.ServerRackLayout;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.integration.jei.payload.SetProcessingPatternPayload;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.InstallerLayout;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * The whole player journey, with nothing built by API: every block placed from the hand, every component
 * slotted through the assembly GUIs, both operating systems installed from their media through the firmware,
 * the Crafting Manager installed from its disc, the patterns authored at the encoder, loaded through the
 * Crafting Manager, and the crafts requested through the Network Interactor, with real smelting, a real
 * save/reload in the middle of a craft, and a multi-stage pipeline at the end. The only thing the test hands
 * the player is items (the mod is creative-only).
 */
public final class FullJourneyClientTests {

    private FullJourneyClientTests() {
    }

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 60;

    /** How long a CD takes to set up {@code program}, since installing is a job now, plus the usual slack. */
    private static int setupWait(final net.minecraft.resources.ResourceLocation program) {
        return dev.jstech.computers.os.install.SetupTiming.ticks(Programs.get(program).minDiskMb(),
                dev.jstech.computers.os.media.MediaFormat.CD, false) + SCREEN_WAIT;
    }
    /**
     * How long a system takes to be written from its medium, worked out the way the machine works it out,
     * plus the usual slack.
     *
     * <p>This is not a round number on purpose. The firmware hands over to the system's OWN installer now,
     * and that installer copies at the speed the medium really gives, which is minutes rather than the
     * couple of seconds the old shared progress box took. A fixed wait here would be a guess that goes
     * stale the moment a medium or a system's footprint changes.
     */
    private static int osInstallWait(final net.minecraft.resources.ResourceLocation osId,
                                     final dev.jstech.computers.os.media.MediaFormat format) {
        return dev.jstech.computers.os.install.SetupTiming.ticks(
                dev.jstech.computers.os.OsRegistry.getOs(osId).footprintMb(), format, false) + BOOT_WAIT;
    }

    /** Long enough for a cold start's POST to play out on the monitor before the desktop shows. */
    private static final int BOOT_WAIT = 400;

    /*
     * World layout (relative; y = 2 stands on the ground). The Mainframe faces EAST (placed looking west), so
     * its 3x2x2 footprint covers x 1..2, z 1..3; the rack faces SOUTH (placed looking north) and covers
     * x 3..4, z 3..4, its rear touching the HBW cables at z = 2.
     */
    private static final BlockPos MAINFRAME = new BlockPos(2, 2, 2);
    private static final BlockPos MAINFRAME_PART_SOUTH = new BlockPos(1, 2, 3);
    private static final BlockPos HBW_1 = new BlockPos(3, 2, 2);
    private static final BlockPos HBW_2 = new BlockPos(4, 2, 2);
    private static final BlockPos ROUTER = new BlockPos(5, 2, 2);
    private static final BlockPos ETHERNET = new BlockPos(6, 2, 2);
    private static final BlockPos CRAFTING_COMPUTER = new BlockPos(7, 2, 2);
    private static final BlockPos RACK = new BlockPos(4, 2, 4);
    private static final BlockPos MF_MONITOR = new BlockPos(0, 2, 2);
    private static final BlockPos MF_FLOPPY_DRIVE = new BlockPos(0, 2, 1);
    private static final BlockPos CC_CD_DRIVE = new BlockPos(7, 3, 2);
    private static final BlockPos CC_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos CC_FLOPPY_DRIVE = new BlockPos(7, 2, 1);
    private static final BlockPos CRAFTING_CABLE = new BlockPos(7, 2, 3);
    private static final BlockPos INTERFACE_CABLE = new BlockPos(7, 2, 4);
    private static final BlockPos CABLE_BELOW_FURNACE = new BlockPos(7, 2, 5);
    // The interface's own cable, climbing east of the line to the furnace's top.
    private static final BlockPos OWN_CABLE_1 = new BlockPos(8, 2, 4);
    private static final BlockPos OWN_CABLE_2 = new BlockPos(8, 3, 4);
    private static final BlockPos OWN_CABLE_3 = new BlockPos(8, 4, 4);
    private static final BlockPos OWN_CABLE_4 = new BlockPos(8, 4, 5);
    private static final BlockPos CABLE_ABOVE_FURNACE = new BlockPos(7, 4, 5);
    private static final BlockPos FURNACE = new BlockPos(7, 3, 5);
    private static final BlockPos ENCODER = CC_CD_DRIVE;

    private static final ResourceLocation NETWORK_OS = ResourceLocation.fromNamespaceAndPath("jsc", "mc_net");
    /** The Crafting Computer runs Frames XP: the Pattern Studio needs XP or newer. */
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");

    // The rack's first server slot and its hotbar row, at their centres (window-relative).
    private static final int RACK_SLOT_X = ServerRackLayout.serverItemX() + 8;
    private static final int RACK_SLOT_Y = ServerRackLayout.itemY(0) + 8;
    private static final int RACK_HOTBAR_Y = ServerRackLayout.HOTBAR_Y + 8;
    private static final int FURNACE_FUEL_X = 64;
    private static final int FURNACE_FUEL_Y = 61;
    private static final int FURNACE_HOTBAR_Y = 150;

    /*
     * The Pattern Studio's launcher label and the encoder's spot: the CD drive's slot above the computer, once
     * the installs are done and the drive comes down.
     */
    private static final String STUDIO = "Pattern Studio";
    /** What the Crafting Computer's Frames 95 calls This PC on its Start menu, as Frames did before 10. */
    private static final String MY_COMPUTER = "My Computer";

    private static int hotbarX(final int slot) {
        return 16 + slot * 18;
    }

    private static ItemStack installer(final ItemStack medium, final MediaKind kind, final ResourceLocation payload) {
        MediaItem.setKind(medium, kind);
        MediaItem.setPayload(medium, payload);
        return medium;
    }

    @ClientTest(timeoutTicks = 9000)
    public static void journey_buildsAssemblesInstallsAndCraftsEverythingAsThePlayer(final ClientTestContext ctx) {
        // 1. Build the network backbone from the hand.
        ctx.thenGive(0, new ItemStack(ComputingModule.MAINFRAME.get()))
                .thenTeleport(SETTLE, new BlockPos(5, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, MAINFRAME)
                .thenWaitUntilServer(level -> level.getBlockEntity(abs(ctx, MAINFRAME)) instanceof MainframeBlockEntity,
                        SCREEN_WAIT, "the Mainframe to be placed", level -> "block=" + level.getBlockState(abs(ctx, MAINFRAME)))
                .thenGive(0, ComputingModule.HBW_CABLE.stack(4), new ItemStack(ComputingModule.PERSONAL_ROUTER.get()),
                        ComputingModule.ETHERNET_CABLE.stack(4))
                .thenTeleport(SETTLE, new BlockPos(4, 2, 0), Direction.SOUTH)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, HBW_1)
                .thenPlace(2, HBW_2)
                .then(2, () -> ctx.selectHotbar(1))
                .thenPlace(1, ROUTER)
                .then(2, () -> ctx.selectHotbar(2))
                .thenPlace(1, ETHERNET)
                // The Crafting Computer faces the player, so placing it while looking west puts its rear on the cable.
                .thenGive(2, new ItemStack(ComputingModule.CRAFTING_COMPUTER.get()))
                .thenTeleport(SETTLE, new BlockPos(9, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, CRAFTING_COMPUTER)
                .thenGive(2, new ItemStack(ComputingModule.SERVER_RACK.item()))
                .thenTeleport(SETTLE, new BlockPos(4, 2, 7), Direction.NORTH)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, RACK)
                .thenWaitUntilServer(level -> level.getBlockEntity(abs(ctx, RACK)) instanceof ServerRackBlockEntity
                                && level.getBlockEntity(abs(ctx, CRAFTING_COMPUTER)) instanceof CraftingComputerBlockEntity,
                        SCREEN_WAIT, "the rack and the Crafting Computer to be placed",
                        level -> "rack=" + level.getBlockState(abs(ctx, RACK)) + " cc=" + level.getBlockState(abs(ctx, CRAFTING_COMPUTER)))
                .thenScreenshot(2, "01-backbone");

        // 2. Assemble the Mainframe through its GUI and power it on.
        ctx.thenGive(0, new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                        new ItemStack(ComputingModule.CPU_SERVO_2620.get()),
                        new ItemStack(ComputingModule.RAM_DDR3_8192.get()), new ItemStack(ComputingModule.PSU_650G.get()),
                        new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)), new ItemStack(ComputingModule.GPU_HD_7970.get()),
                        new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get()))
                .thenTeleport(SETTLE, new BlockPos(1, 2, 5), Direction.NORTH)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, MAINFRAME_PART_SOUTH)
                .thenAwaitScreen(MainframeScreen.class, SCREEN_WAIT)
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 0, SeatKind.BOARD))
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 1, SeatKind.CPU))
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 2, SeatKind.RAM))
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 3, SeatKind.PSU))
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 4, SeatKind.DISK))
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 5, SeatKind.CARD))
                // Under no cooler its processor overheats, and it stops in the middle of the journey.
                .then(2, () -> showCooling(ctx, MainframeScreen.class))
                .then(2, () -> seatFromHotbar(ctx, MainframeScreen.class, 6, SeatKind.COOLER))
                .thenScreenshot(SETTLE, "02-mainframe-assembled")
                .then(0, () -> ctx.clickGui(MainframeScreen.powerButtonX(), MainframeScreen.powerButtonY()))
                .thenWaitUntilServer(level -> mainframe(ctx, level).isRunning(), SCREEN_WAIT,
                        "the Mainframe to power on from its GUI", level -> "running=" + mainframe(ctx, level).isRunning())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        // 3. Install the Network OS from a floppy through the firmware on a linked monitor, then reboot.
        ctx.thenGive(0, new ItemStack(ComputingModule.FLOPPY_DRIVE.get()), new ItemStack(ComputingModule.MONITOR.get()),
                        installer(new ItemStack(ComputingModule.FLOPPY_DISK.get()), MediaKind.OS_INSTALL, NETWORK_OS))
                .thenTeleport(SETTLE, new BlockPos(-2, 2, 2), Direction.EAST)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, MF_FLOPPY_DRIVE)
                .then(2, () -> ctx.selectHotbar(1))
                .thenPlace(1, MF_MONITOR)
                .then(2, () -> ctx.selectHotbar(2))
                .thenRightClick(SETTLE, MF_FLOPPY_DRIVE)
                .thenWaitUntilServer(level -> reader(ctx, level, MF_FLOPPY_DRIVE).ownerPos() != null
                                && !reader(ctx, level, MF_FLOPPY_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the Mainframe's floppy drive to link and hold the Network OS floppy",
                        level -> "owner=" + reader(ctx, level, MF_FLOPPY_DRIVE).ownerPos()
                                + " media=" + reader(ctx, level, MF_FLOPPY_DRIVE).mediaSlot().getStackInSlot(0))
                .then(2, () -> ctx.selectHotbar(8))
                .thenRightClick(SETTLE, MF_MONITOR)
                .thenAwaitScreen(FirmwareScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE, "03-mainframe-firmware")
                .then(0, () -> {
                    final int[] install = ctx.screen(FirmwareScreen.class).installButtonCenter();
                    ctx.click(install[0], install[1]);
                })
                /*
                 * The setup restarts the machine into the installation rather than opening it over itself: a
                 * computer puts a system on a disk by starting from the medium that carries it. So the
                 * self-test runs again first, and the installer is what comes up after it. This one has no
                 * look of its own yet, so it welcomes and copies: one key takes its suggestion and the write
                 * takes its time.
                 */
                .thenAwaitScreen(BootSequenceScreen.class, BOOT_WAIT)
                .thenAwaitScreen(InstallerScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntilServer(level -> mainframe(ctx, level).hasOs(),
                        osInstallWait(NETWORK_OS, dev.jstech.computers.os.media.MediaFormat.FLOPPY),
                        "the install sequence to write the Network OS from the linked floppy",
                        level -> "hasOs=" + mainframe(ctx, level).hasOs())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                // Reboot so the freshly installed OS boots (power off, power on, as the player would).
                .thenTeleport(SETTLE, new BlockPos(1, 2, 5), Direction.NORTH)
                .thenRightClick(SETTLE, MAINFRAME_PART_SOUTH)
                .thenAwaitScreen(MainframeScreen.class, SCREEN_WAIT)
                .then(2, () -> ctx.clickGui(MainframeScreen.powerButtonX(), MainframeScreen.powerButtonY()))
                .thenWaitUntilServer(level -> !mainframe(ctx, level).isRunning(), SCREEN_WAIT, "the Mainframe to power off",
                        level -> "running=" + mainframe(ctx, level).isRunning())
                .then(SETTLE, () -> ctx.clickGui(MainframeScreen.powerButtonX(), MainframeScreen.powerButtonY()))
                .thenWaitUntilServer(level -> mainframe(ctx, level).isRunning() && mainframe(ctx, level).networkUuid() != null,
                        SCREEN_WAIT, "the Mainframe to boot the Network OS and own a network",
                        level -> "running=" + mainframe(ctx, level).isRunning() + " net=" + mainframe(ctx, level).networkUuid())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        // 4. A server in the rack, through the rack GUI.
        ctx.thenGive(0, ServerStacks.defaultServer())
                .thenTeleport(SETTLE, new BlockPos(4, 2, 7), Direction.NORTH)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, RACK)
                .thenAwaitScreen(ServerRackScreen.class, SCREEN_WAIT)
                .then(2, () -> slotFromHotbar(ctx, 0, RACK_HOTBAR_Y, RACK_SLOT_X, RACK_SLOT_Y))
                .thenScreenshot(SETTLE, "04-rack")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenWaitUntilServer(level -> rack(ctx, level) != null && !rack(ctx, level).getServers().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the server to sit in the rack", level -> "rack=" + rack(ctx, level))
                /*
                 * Storage lives on the rack's front-panel bay drives now, and the interim rack GUI has
                 * no hotswap slots yet, so the drives go in server-side; the rack GUI rework will make
                 * this a player action.
                 */
                .thenServer(SETTLE, level -> {
                    final var rackBe = rack(ctx, level);
                    rackBe.insertDrive(0, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
                    rackBe.insertDrive(0, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
                });

        // 5. Assemble the Crafting Computer (card + GPU) and power it on.
        ctx.thenGive(0, new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()),
                        new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C7_4790K.get()),
                        new ItemStack(ComputingModule.RAM_DDR3_8192.get()), new ItemStack(ComputingModule.PSU_650G.get()),
                        new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)), new ItemStack(ComputingModule.CRAFTING_CARD_T2.get()),
                        new ItemStack(ComputingModule.GPU_HD_7970.get()),
                        new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get()))
                .thenTeleport(SETTLE, new BlockPos(7, 2, 0), Direction.SOUTH)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, CRAFTING_COMPUTER)
                .thenAwaitScreen(CraftingComputerScreen.class, SCREEN_WAIT)
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 0, SeatKind.BOARD))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 1, SeatKind.CPU))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 2, SeatKind.RAM))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 3, SeatKind.PSU))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 4, SeatKind.DISK))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 5, SeatKind.CARD))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 6, SeatKind.CARD, 1))
                .then(2, () -> showCooling(ctx, CraftingComputerScreen.class))
                .then(2, () -> seatFromHotbar(ctx, CraftingComputerScreen.class, 7, SeatKind.COOLER))
                .thenScreenshot(SETTLE, "05-crafting-computer-assembled")
                .then(0, () -> pressPower(ctx, CraftingComputerScreen.class))
                .thenWaitUntilServer(level -> cc(ctx, level).isRunning(), SCREEN_WAIT,
                        "the Crafting Computer to power on from its GUI", level -> "running=" + cc(ctx, level).isRunning())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        // 6. Frames XP from a CD through the firmware on the Crafting Computer's monitor, then reboot.
        ctx.thenGive(0, new ItemStack(ComputingModule.CD_DRIVE.get()), new ItemStack(ComputingModule.MONITOR.get()),
                        installer(new ItemStack(ComputingModule.CD_ROM.get()), MediaKind.OS_INSTALL, FRAMES_XP))
                .thenTeleport(SETTLE, new BlockPos(9, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, CC_CD_DRIVE)
                .then(2, () -> ctx.selectHotbar(2));
        // A disc lies on the drive's tray: the tray comes out, takes the disc and goes back in with it.
        DiscSteps.openTray(ctx,CC_CD_DRIVE)
                .thenRightClick(SETTLE, CC_CD_DRIVE)
                .thenWaitUntilServer(level -> !reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the Frames disc to lie on the CD drive's tray", level -> "");
        DiscSteps.closeTray(ctx,CC_CD_DRIVE)
                .thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(1))
                .thenPlace(1, CC_MONITOR)
                .thenWaitUntilServer(level -> reader(ctx, level, CC_CD_DRIVE).ownerPos() != null
                                && !reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the CD drive to link to the Crafting Computer and hold the Frames 95 disc",
                        level -> "owner=" + reader(ctx, level, CC_CD_DRIVE).ownerPos())
                .then(2, () -> ctx.selectHotbar(8))
                .thenRightClick(SETTLE, CC_MONITOR)
                .thenAwaitScreen(FirmwareScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE, "06-crafting-computer-firmware")
                .then(0, () -> {
                    final int[] install = ctx.screen(FirmwareScreen.class).installButtonCenter();
                    ctx.click(install[0], install[1]);
                })
                /*
                 * This system installs through a wizard, and the wizard does not ask everything up front:
                 * it asks where the system goes before it starts, and what the computer is called while the
                 * copy is already running, at the point the system reaches that question. So each page is
                 * waited for and then answered with its own suggestion, rather than answering three times
                 * at the start and hoping the pages are there to hear it.
                 *
                 * As above, the setup restarts the machine into it: the self-test comes first.
                 */
                .thenAwaitScreen(BootSequenceScreen.class, BOOT_WAIT)
                .thenAwaitScreen(InstallerScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "FORMAT".equals(ctx.screen(InstallerScreen.class).pageName()), SCREEN_WAIT,
                        "Setup to ask how the partition chosen is formatted")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> "NAME".equals(ctx.screen(InstallerScreen.class).pageName()),
                        osInstallWait(FRAMES_XP, dev.jstech.computers.os.media.MediaFormat.CD),
                        "Setup to ask what the computer is called")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntilServer(level -> cc(ctx, level).hasOs(),
                        osInstallWait(FRAMES_XP, dev.jstech.computers.os.media.MediaFormat.CD),
                        "the install sequence to write the desktop system from the linked CD drive",
                        level -> "hasOs=" + cc(ctx, level).hasOs())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenTeleport(SETTLE, new BlockPos(7, 2, 0), Direction.SOUTH)
                .thenRightClick(SETTLE, CRAFTING_COMPUTER)
                .thenAwaitScreen(CraftingComputerScreen.class, SCREEN_WAIT)
                .then(2, () -> pressPower(ctx, CraftingComputerScreen.class))
                .thenWaitUntilServer(level -> !cc(ctx, level).isRunning(), SCREEN_WAIT, "the Crafting Computer to power off",
                        level -> "running=" + cc(ctx, level).isRunning())
                .then(SETTLE, () -> pressPower(ctx, CraftingComputerScreen.class))
                .thenWaitUntilServer(level -> cc(ctx, level).isRunning(), SCREEN_WAIT, "the Crafting Computer to boot Frames 95",
                        level -> "running=" + cc(ctx, level).isRunning())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        // 7. Swap the disc for the Crafting Manager installer and install it from This PC.
        ctx.thenGive(0, ItemStack.EMPTY)
                .thenTeleport(SETTLE, new BlockPos(9, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(0));
        DiscSteps.openTray(ctx,CC_CD_DRIVE)
                .thenSneakClick(1, CC_CD_DRIVE, Direction.UP)
                .thenWaitUntilServer(level -> reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "sneak-clicking the CD drive to lift the disc off its tray",
                        level -> "media=" + reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0))
                .thenGive(0, installer(new ItemStack(ComputingModule.CD_ROM.get()), MediaKind.PROGRAM_INSTALL, Programs.CRAFTING_MANAGER))
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenRightClick(1, CC_CD_DRIVE)
                .thenWaitUntilServer(level -> !reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the installer disc to sit in the CD drive", level -> "");
        DiscSteps.closeTray(ctx,CC_CD_DRIVE)
                .thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, CC_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE, "07-frames-desktop");
        setupFromTheDisc(ctx, Programs.CRAFTING_MANAGER, "07-this-pc")
                .thenWaitUntilServer(level -> cc(ctx, level).console().isInstalled(Programs.CRAFTING_MANAGER.toString()),
                        setupWait(Programs.CRAFTING_MANAGER), "This PC to install the Crafting Manager from the disc",
                        level -> "installed=" + cc(ctx, level).console().installed());
        closeMyComputer(ctx)
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        // 7b. The same again for the Pattern Studio: swap the disc, install it from This PC.
        ctx.thenGive(0, ItemStack.EMPTY)
                .thenTeleport(SETTLE, new BlockPos(9, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(0));
        DiscSteps.openTray(ctx,CC_CD_DRIVE)
                .thenSneakClick(1, CC_CD_DRIVE, Direction.UP)
                .thenWaitUntilServer(level -> reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "sneak-clicking the CD drive to lift the Crafting Manager disc off its tray",
                        level -> "media=" + reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0))
                .thenGive(0, installer(new ItemStack(ComputingModule.CD_ROM.get()), MediaKind.PROGRAM_INSTALL, Programs.PATTERN_STUDIO))
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenRightClick(1, CC_CD_DRIVE)
                .thenWaitUntilServer(level -> !reader(ctx, level, CC_CD_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the Studio installer disc to sit in the CD drive", level -> "");
        DiscSteps.closeTray(ctx,CC_CD_DRIVE)
                .thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, CC_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
        setupFromTheDisc(ctx, Programs.PATTERN_STUDIO, "07-this-pc-studio")
                .thenWaitUntilServer(level -> cc(ctx, level).console().isInstalled(Programs.PATTERN_STUDIO.toString()),
                        setupWait(Programs.PATTERN_STUDIO), "This PC to install the Pattern Studio from the disc",
                        level -> "installed=" + cc(ctx, level).console().installed());
        closeMyComputer(ctx)
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        /*
         * 8. The machine: a crafting cable from the computer, a Crafting Interface on it facing east into a cable of
         *    its own that climbs to the furnace's top, where a router feeds it, a Receiving Bus under the furnace,
         *    and coal.
         */
        ctx.thenGive(0, ComputingModule.CRAFTING_CABLE.stack(8),
                        new ItemStack(ComputingModule.CRAFTING_INTERFACE_ITEM.get()), new ItemStack(Items.FURNACE),
                        new ItemStack(ComputingModule.CRAFTING_ROUTER_ITEM.get()),
                        new ItemStack(ComputingModule.RECEIVING_BUS_ITEM.get()), new ItemStack(Items.COAL, 8))
                .thenTeleport(SETTLE, new BlockPos(9, 2, 4), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, CRAFTING_CABLE)
                .thenPlace(2, INTERFACE_CABLE)
                .thenPlace(2, CABLE_BELOW_FURNACE)
                .then(2, () -> ctx.selectHotbar(1))
                .thenSneakClick(1, INTERFACE_CABLE, Direction.EAST)
                .then(2, () -> ctx.selectHotbar(0))
                .thenPlace(1, OWN_CABLE_1)
                .thenPlace(2, OWN_CABLE_2)
                .thenPlace(2, OWN_CABLE_3)
                .thenPlaceAgainst(2, OWN_CABLE_4, Direction.SOUTH)
                .thenPlaceAgainst(2, CABLE_ABOVE_FURNACE, Direction.WEST)
                .then(2, () -> ctx.selectHotbar(2))
                .thenPlace(1, FURNACE)
                .then(2, () -> ctx.selectHotbar(3))
                .thenSneakClick(1, CABLE_ABOVE_FURNACE, Direction.DOWN)
                .then(2, () -> ctx.selectHotbar(4))
                .thenSneakClick(1, CABLE_BELOW_FURNACE, Direction.UP)
                .thenScreenshot(SETTLE, "08-machine-run")
                .thenWaitUntilServer(level -> interfaceFeedsFurnace(ctx, level), SCREEN_WAIT,
                        "the interface to feed the furnace through the router on its own cable",
                        level -> "reach=" + reach(ctx, level) + " furnace=" + level.getBlockState(abs(ctx, FURNACE)))
                .then(2, () -> ctx.selectHotbar(8))
                .thenRightClick(1, FURNACE)
                .thenAwaitScreen(AbstractFurnaceScreen.class, SCREEN_WAIT)
                .then(2, () -> slotFromHotbar(ctx, 5, FURNACE_HOTBAR_Y, FURNACE_FUEL_X, FURNACE_FUEL_Y))
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenWaitUntilServer(level -> level.getBlockEntity(abs(ctx, FURNACE)) instanceof FurnaceBlockEntity f && f.getItem(1).is(Items.COAL),
                        SCREEN_WAIT, "the coal to sit in the furnace's fuel slot", level -> "");

        /*
         * 9. Author a processing pattern (raw iron -> ingot, furnace, 600 ticks), a bench pattern (ingot ->
         *         nuggets) and a multi-stage pattern (processing then bench) on the Pattern Studio, each burned
         *         onto one DVD-RW at the encoder linked to the computer. The CD drive above the computer comes
         *         down (its installs are done) and the encoder takes its place, adjacent to the computer.
         */
        ctx.thenGive(0, new ItemStack(ComputingModule.PATTERN_ENCODER.get()), new ItemStack(ComputingModule.DVD_RW.get()))
                .thenTeleport(SETTLE, new BlockPos(9, 2, 2), Direction.WEST)
                /*
                 * Without its drop: a CD drive left lying on the ground is picked up whenever the player walks
                 * over it, into the first free hotbar slot, which then sends the disc ejected later somewhere
                 * other than the slot the next steps hold.
                 */
                .thenServer(SETTLE, level -> ctx.assertTrue(level.destroyBlock(abs(ctx, CC_CD_DRIVE), false),
                        "the CD drive must come down; found " + level.getBlockState(abs(ctx, CC_CD_DRIVE))))
                .thenWaitUntilServer(level -> !(level.getBlockEntity(abs(ctx, CC_CD_DRIVE)) instanceof MediaReaderBlockEntity),
                        SCREEN_WAIT, "the CD drive to come down",
                        level -> "state=" + level.getBlockState(abs(ctx, CC_CD_DRIVE))
                                + " be=" + level.getBlockEntity(abs(ctx, CC_CD_DRIVE)))
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, ENCODER)
                .thenWaitUntilServer(level -> encoder(ctx, level) != null && encoder(ctx, level).ownerPos() != null,
                        SCREEN_WAIT, "the encoder to link to the Crafting Computer",
                        level -> "encoder=" + level.getBlockState(abs(ctx, ENCODER)))
                .then(2, () -> ctx.selectHotbar(1));
        // The burner's tray takes the disc the way a drive's does, and the encoder writes only once it is back in.
        DiscSteps.openTray(ctx,ENCODER)
                .thenRightClick(1, ENCODER)
                .thenWaitUntilServer(level -> encoder(ctx, level).hasMedia(), SCREEN_WAIT,
                        "the DVD-RW to lie on the encoder's tray", level -> "");
        DiscSteps.closeTray(ctx,ENCODER)
                .thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, CC_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(STUDIO), SCREEN_WAIT,
                        "the Pattern Studio to be listed on the Start menu")
                .then(0, () -> launch(ctx, STUDIO))
                .thenWaitUntil(() -> app(ctx, STUDIO, PatternStudioApp.class) != null
                                && app(ctx, STUDIO, PatternStudioApp.class).isLoaded()
                                && app(ctx, STUDIO, PatternStudioApp.class).state().encoder().linked(),
                        SCREEN_WAIT, "the Studio window, seeing the linked encoder")
                .thenScreenshot(2, "09-studio")
                /*
                 * Processing, transferred from the recipe viewer (the payload its transfer button sends): the raw
                 * iron smelt.
                 */
                .then(0, () -> transferMachineRecipe(ctx, new ItemStack(Items.RAW_IRON),
                        new ItemStack(Items.IRON_INGOT)))
                .thenWaitUntilServer(level -> cc(ctx, level).studio().procInput(0) != null
                                && cc(ctx, level).studio().procInput(0).key().equals(StorageKey.of(Items.RAW_IRON)),
                        SCREEN_WAIT, "the smelt to land in the machine draft",
                        level -> "input=" + cc(ctx, level).studio().procInput(0))
                .then(2, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).timeoutFieldCenter())))
                // The click puts the caret where it lands, so the whole text is selected before it is replaced.
                .then(1, () -> {
                    ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL);
                    ctx.key(GLFW.GLFW_KEY_BACKSPACE);
                    ctx.type("600");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenWaitUntilServer(level -> cc(ctx, level).studio().procTimeout() == 600, SCREEN_WAIT,
                        "the typed timeout to reach the workbench", level -> "timeout=" + cc(ctx, level).studio().procTimeout())
                .thenScreenshot(SETTLE, "09-processing-pattern")
                .then(0, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).barButtonCenter(0))))
                .thenWaitUntilServer(level -> craftFiles(ctx, level) == 1, 300, "the processing .craft on the disc",
                        level -> "files=" + craftFiles(ctx, level) + " encoder=" + encoder(ctx, level).statusLine())
                // Bench, transferred from the viewer: one ingot to nine nuggets.
                .then(2, () -> transferBenchRecipe(ctx, "minecraft:iron_nugget", new ItemStack(Items.IRON_INGOT)))
                .thenWaitUntilServer(level -> cc(ctx, level).studio().preview().is(Items.IRON_NUGGET), SCREEN_WAIT,
                        "the nugget recipe to land on the bench", level -> "preview=" + cc(ctx, level).studio().preview())
                .thenScreenshot(SETTLE, "09-bench-pattern")
                .then(0, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).barButtonCenter(0))))
                .thenWaitUntilServer(level -> craftFiles(ctx, level) == 2, 300, "the bench .craft on the disc",
                        level -> "files=" + craftFiles(ctx, level) + " encoder=" + encoder(ctx, level).statusLine())
                // Multi-stage: the machine draft, then the bench draft, as stages; burn the pipeline.
                .then(2, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).tabCenter(PatternStudioApp.TAB_PIPELINE))))
                .then(2, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).pipelineButtonCenter(1))))
                .thenWaitUntilServer(level -> cc(ctx, level).studio().stages().size() == 1, SCREEN_WAIT,
                        "the machine draft to become the first stage", level -> "stages=" + cc(ctx, level).studio().stages().size())
                .then(2, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).pipelineButtonCenter(0))))
                .thenWaitUntilServer(level -> cc(ctx, level).studio().stages().size() == 2, SCREEN_WAIT,
                        "the bench draft to become the second stage", level -> "stages=" + cc(ctx, level).studio().stages().size())
                .thenScreenshot(SETTLE, "09-multi-stage-pattern")
                .then(0, () -> ctx.clickDesktop(studioPoint(ctx, studio(ctx).barButtonCenter(0))))
                .thenWaitUntilServer(level -> craftFiles(ctx, level) == 3, 300, "the multi-stage .craft on the disc",
                        level -> "files=" + craftFiles(ctx, level) + " encoder=" + encoder(ctx, level).statusLine())
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        /*
         * 10. A DVD drive on the Crafting Computer, the disc out of the encoder and into it, and both machine
         *          patterns loaded.
         */
        ctx.thenServer(0, level -> ctx.give(2, new ItemStack(ComputingModule.DVD_DRIVE.get())))
                .thenTeleport(SETTLE, new BlockPos(7, 2, -1), Direction.SOUTH)
                .then(SETTLE, () -> ctx.selectHotbar(2))
                .thenPlace(1, CC_FLOPPY_DRIVE)
                // Creative placement leaves the encoder item in slot 0; free it so the ejected disc lands there.
                .thenGive(0, ItemStack.EMPTY)
                .thenTeleport(SETTLE, new BlockPos(9, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(8));
        DiscSteps.openTray(ctx,ENCODER)
                .thenSneakClick(1, ENCODER, Direction.EAST)
                .thenWaitUntilServer(level -> !encoder(ctx, level).hasMedia(), SCREEN_WAIT,
                        "sneak-clicking the encoder to lift the disc off its tray", level -> "")
                .thenTeleport(SETTLE, new BlockPos(7, 2, -1), Direction.SOUTH)
                .then(SETTLE, () -> ctx.selectHotbar(0));
        DiscSteps.openTray(ctx,CC_FLOPPY_DRIVE)
                .thenRightClick(SETTLE, CC_FLOPPY_DRIVE)
                .thenWaitUntilServer(level -> !reader(ctx, level, CC_FLOPPY_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the patterns disc to lie on the DVD drive's tray", level -> "");
        DiscSteps.closeTray(ctx,CC_FLOPPY_DRIVE)
                .thenWaitUntilServer(level -> reader(ctx, level, CC_FLOPPY_DRIVE).ownerPos() != null
                                && !reader(ctx, level, CC_FLOPPY_DRIVE).mediaSlot().getStackInSlot(0).isEmpty(),
                        SCREEN_WAIT, "the floppy with the patterns to sit in a drive linked to the Crafting Computer",
                        level -> "owner=" + reader(ctx, level, CC_FLOPPY_DRIVE).ownerPos())
                // The Crafting Manager lists the media of the drives the computer reads, once, when it opens.
                .thenWaitUntilServer(level -> cc(ctx, level).enabledEndpoints()
                                .contains(abs(ctx, CC_FLOPPY_DRIVE).asLong()),
                        SCREEN_WAIT, "the Crafting Computer to read the drive with the patterns",
                        level -> "enabled=" + cc(ctx, level).enabledEndpoints() + " linked="
                                + cc(ctx, level).linkedEndpoints() + " drive=" + abs(ctx, CC_FLOPPY_DRIVE).asLong())
                .thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, CC_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains("Crafting Manager"), SCREEN_WAIT,
                        "the Crafting Manager to be listed on the Start menu")
                .then(0, () -> launch(ctx, "Crafting Manager"))
                .thenWaitUntil(() -> app(ctx, "Crafting Manager", CraftingManagerApp.class) != null
                                && app(ctx, "Crafting Manager", CraftingManagerApp.class).mediaFiles().size() == 3,
                        SCREEN_WAIT, "the Crafting Manager to list the three files",
                        () -> "files=" + (app(ctx, "Crafting Manager", CraftingManagerApp.class) == null ? "no app"
                                : app(ctx, "Crafting Manager", CraftingManagerApp.class).mediaFiles())
                                + " server=" + ctx.server().submit(() -> drivesOf(ctx, ctx.serverLevel())).join())
                /*
                 * The bench craft rides inside the multi-stage one, so only the plain bench file stays out; the two
                 * others are not side by side, so each is clicked and loaded on its own.
                 */
                .then(0, () -> clickLoadableFile(ctx, 0))
                .then(2, () -> ctx.clickDesktop(manager(ctx).actionButtonCenter(0)))
                .thenWaitUntil(() -> manager(ctx).romNames().size() == 1, SCREEN_WAIT,
                        "the first recipe to go into the interface")
                .then(2, () -> clickLoadableFile(ctx, 1))
                .then(2, () -> ctx.clickDesktop(manager(ctx).actionButtonCenter(0)))
                .thenWaitUntil(() -> manager(ctx).romNames().size() == 2, SCREEN_WAIT,
                        "the processing and multi-stage recipes to go into the interface")
                .thenScreenshot(2, "10-crafting-manager-loaded")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);

        /*
         * 11. Raw iron into the network through the Network Interactor, then request two ingots: real
         *          smelting, with a save and reload while the furnace works.
         */
        ctx.thenGive(0, new ItemStack(Items.RAW_IRON, 4))
                .then(SETTLE, () -> ctx.selectHotbar(8))
                .thenRightClick(1, CC_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx, "Network"))
                .thenWaitUntil(() -> app(ctx, "Network", NetworkInteractorApp.class) != null, SCREEN_WAIT, "the Network Interactor window")
                // The interactor reopens on the tab last used anywhere on this client, so pick the network grid.
                .then(2, () -> ctx.clickDesktop(appPoint(ctx, "Network", app(ctx, "Network", NetworkInteractorApp.class).networkTabCenter())))
                .then(2, () -> ctx.clickDesktop(appPoint(ctx, "Network", app(ctx, "Network", NetworkInteractorApp.class).inventoryBandSlotCenter(27))))
                .then(2, () -> ctx.clickDesktop(appPoint(ctx, "Network", app(ctx, "Network", NetworkInteractorApp.class).gridFirstCellCenter())))
                .thenWaitUntilServer(level -> stored(ctx, level, Items.RAW_IRON) >= 4, SCREEN_WAIT,
                        "the raw iron to be deposited into network storage", level -> "rawIron=" + stored(ctx, level, Items.RAW_IRON))
                .then(2, () -> ctx.clickDesktop(appPoint(ctx, "Network", app(ctx, "Network", NetworkInteractorApp.class).craftingTabCenter())))
                .thenWaitUntil(() -> app(ctx, "Network", NetworkInteractorApp.class).craftableNames().contains("Iron Ingot"), SCREEN_WAIT,
                        "the furnace recipe in the Crafting tab")
                .then(0, () -> requestCraft(ctx, "Iron Ingot", 1))
                .thenWaitUntilServer(level -> level.getBlockEntity(abs(ctx, FURNACE)) instanceof FurnaceBlockEntity f
                                && f.getItem(0).is(Items.RAW_IRON),
                        200, "the router to feed raw iron into the furnace",
                        level -> "ops=" + mainframe(ctx, level).activeOperationRecords())
                .thenScreenshot(2, "11-smelting")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenSaveAndReload(SETTLE)
                .thenWaitUntilServer(level -> stored(ctx, level, Items.IRON_INGOT) >= 2, 1200,
                        "two smelted ingots to reach network storage after the reload",
                        level -> "ingots=" + stored(ctx, level, Items.IRON_INGOT) + " ops=" + mainframe(ctx, level).activeOperationRecords()
                                + " recent=" + mainframe(ctx, level).recentOperations());

        // 12. The multi-stage pipeline: nine nuggets = smelt one ingot, then the bench stage.
        ctx.thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .thenRightClick(SETTLE, CC_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> app(ctx, "Network", NetworkInteractorApp.class) != null
                                || ctx.screen(DesktopScreen.class).launcherLabels().contains("Network"), SCREEN_WAIT, "the desktop")
                .then(2, () -> {
                    if (app(ctx, "Network", NetworkInteractorApp.class) == null) {
                        launch(ctx, "Network");
                    }
                })
                .thenWaitUntil(() -> app(ctx, "Network", NetworkInteractorApp.class) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(appPoint(ctx, "Network", app(ctx, "Network", NetworkInteractorApp.class).craftingTabCenter())))
                .thenWaitUntil(() -> app(ctx, "Network", NetworkInteractorApp.class).craftableNames().contains("Iron Nugget"), SCREEN_WAIT,
                        "the multi-stage recipe's nugget in the Crafting tab")
                .then(0, () -> requestCraft(ctx, "Iron Nugget", 8))
                .thenWaitUntilServer(level -> stored(ctx, level, Items.IRON_NUGGET) >= 9, 1200,
                        "nine nuggets from the multi-stage pipeline to reach network storage",
                        level -> "nuggets=" + stored(ctx, level, Items.IRON_NUGGET) + " ops=" + mainframe(ctx, level).activeOperationRecords()
                                + " recent=" + mainframe(ctx, level).recentOperations())
                .thenScreenshot(2, "12-multi-stage-done")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    // helpers

    /** Picks up the stack from hotbar slot {@code slot} and drops it into the slot at ({@code x}, {@code y}). */
    private static void slotFromHotbar(final ClientTestContext ctx, final int slot, final int hotbarY, final int x, final int y) {
        ctx.clickGui(hotbarX(slot), hotbarY);
        ctx.clickGui(x, y);
    }

    /** The same into the first seat of that kind on the open assembly screen, wherever its machine's case puts it. */
    private static void seatFromHotbar(final ClientTestContext ctx,
                                       final Class<? extends AbstractMachineAssemblyScreen<?>> screen, final int slot,
                                       final SeatKind kind) {
        seatFromHotbar(ctx, screen, slot, kind, 0);
    }

    /** The same into seat {@code index} of that kind. */
    private static void seatFromHotbar(final ClientTestContext ctx,
                                       final Class<? extends AbstractMachineAssemblyScreen<?>> screen, final int slot,
                                       final SeatKind kind, final int index) {
        final AssemblyGeometry geo = ctx.screen(screen).geometry();
        final AssemblyGeometry.Seat seat = geo.seats(kind).get(index);
        slotFromHotbar(ctx, slot, geo.inventoryY() + 58 + 8, seat.x() + 8, seat.y() + 8);
    }

    /** Turns the open assembly screen to the machine's cooling, where its processors' coolers go. */
    private static void showCooling(final ClientTestContext ctx,
                                    final Class<? extends AbstractMachineAssemblyScreen<?>> screen) {
        final AssemblyGeometry.Box tab = ctx.screen(screen).geometry().tab(AssemblyGeometry.Face.COOLING);
        ctx.clickGui(tab.x() + tab.w() / 2, tab.y() + tab.h() / 2);
    }

    /** Presses the power button of the open assembly screen, as the player does. */
    private static void pressPower(final ClientTestContext ctx,
                                   final Class<? extends AbstractMachineAssemblyScreen<?>> screen) {
        final AssemblyGeometry.Box power = ctx.screen(screen).geometry().power();
        ctx.clickGui(power.x() + power.w() / 2, power.y() + power.h() / 2);
    }

    private static void launch(final ClientTestContext ctx, final String label) {
        DesktopSteps.launch(ctx, label);
    }

    private static <T> T app(final ClientTestContext ctx, final String label, final Class<T> type) {
        return DesktopSteps.app(ctx, label, type);
    }

    private static CraftingManagerApp manager(final ClientTestContext ctx) {
        return app(ctx, "Crafting Manager", CraftingManagerApp.class);
    }

    /* Clicks the {@code n}-th file on the disc the Manager loads, the plain bench file left out. */
    private static void clickLoadableFile(final ClientTestContext ctx, final int n) {
        final CraftingManagerApp app = manager(ctx);
        final List<String> files = app.mediaFiles();
        int seen = 0;
        for (int i = 0; i < files.size(); i++) {
            if (!files.get(i).equals("iron_nugget.craft") && seen++ == n) {
                ctx.clickDesktop(app.mediaRowCenter(i));
                return;
            }
        }
        throw new ClientTestFailure("no loadable file " + n + " among " + files);
    }

    /** Converts an app content-local point into desktop coordinates. */
    private static int[] appPoint(final ClientTestContext ctx, final String label, final int[] local) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(label);
        if (window == null) {
            throw new ClientTestFailure("the " + label + " window is gone");
        }
        return DesktopSteps.contentPoint(window, local);
    }

    /*
     * My Computer opened, the drive with the program's disc opened from it, and the setup on it run, each as a double
     * click does.
     */
    private static ClientTestContext setupFromTheDisc(final ClientTestContext ctx, final ResourceLocation program,
                                                      final String picture) {
        final String disc = OsRegistry.getProgram(program).displayName();
        return ctx.then(SETTLE, () -> launch(ctx, MY_COMPUTER))
                .thenWaitUntil(() -> myComputer(ctx) != null
                                && myComputer(ctx).volumeNames().stream().anyMatch(name -> name.contains(disc)),
                        SCREEN_WAIT, "My Computer to show the drive with the " + disc + "'s disc",
                        () -> myComputer(ctx) == null ? "no window" : "drives " + myComputer(ctx).volumeNames())
                .thenScreenshot(2, picture)
                .then(SETTLE, () -> ctx.assertTrue(myComputer(ctx).openDrive(disc), "the disc's drive opens"))
                .thenWaitUntil(() -> myComputer(ctx).names().stream().anyMatch(InstallerLayout::isSetup), SCREEN_WAIT,
                        "the drive to list the " + disc + "'s setup", () -> "listed " + myComputer(ctx).names())
                .then(SETTLE, () -> ctx.assertTrue(myComputer(ctx).open(myComputer(ctx).names().stream()
                        .filter(InstallerLayout::isSetup).findFirst().orElseThrow()), "the disc's setup runs"));
    }

    /* My Computer closed from its close box, so the next disc is offered by a window opened fresh. */
    private static ClientTestContext closeMyComputer(final ClientTestContext ctx) {
        return ctx.then(SETTLE, () -> ctx.clickDesktop(ctx.screen(DesktopScreen.class).windowFor(MY_COMPUTER)
                        .buttonCentre(DesktopWindow.BUTTON_CLOSE)))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(MY_COMPUTER) == null, SCREEN_WAIT,
                        "My Computer to close from its close box");
    }

    private static FilesApp myComputer(final ClientTestContext ctx) {
        return app(ctx, MY_COMPUTER, FilesApp.class);
    }

    private static PatternStudioApp studio(final ClientTestContext ctx) {
        return app(ctx, STUDIO, PatternStudioApp.class);
    }

    private static int[] studioPoint(final ClientTestContext ctx, final int[] local) {
        return appPoint(ctx, STUDIO, local);
    }

    /** Sends a machine recipe to the Studio's machine draft: the payload the viewer's transfer button sends. */
    private static void transferMachineRecipe(final ClientTestContext ctx, final ItemStack input,
                                              final ItemStack output) {
        final PatternStudioApp app = studio(ctx);
        PacketDistributor.sendToServer(new SetProcessingPatternPayload(app.host(), app.monitorPos(),
                List.of(PatternWorkbench.DataCell.fromStack(input)),
                List.of(PatternWorkbench.DataCell.fromStack(output))));
    }

    /** Sends a bench recipe to the Studio's bench: the payload the viewer's transfer button sends. */
    private static void transferBenchRecipe(final ClientTestContext ctx, final String recipeId, final ItemStack... cells) {
        final PatternStudioApp app = studio(ctx);
        final List<ItemStack> grid = new java.util.ArrayList<>();
        for (int i = 0; i < 9; i++) {
            grid.add(i < cells.length ? cells[i] : ItemStack.EMPTY);
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new dev.jstech.computers.integration.jei.payload.SetPatternPayload(app.host(), app.monitorPos(), grid, recipeId));
    }

    private static dev.jstech.computers.blockentity.PatternEncoderBlockEntity encoder(
            final ClientTestContext ctx, final ServerLevel level) {
        return level.getBlockEntity(abs(ctx, ENCODER))
                instanceof dev.jstech.computers.blockentity.PatternEncoderBlockEntity be ? be : null;
    }

    /** Opens the craft popup for {@code name} on the Crafting tab, adds {@code plusOnes} and submits. */
    private static void requestCraft(final ClientTestContext ctx, final String name, final int plusOnes) {
        final NetworkInteractorApp app = app(ctx, "Network", NetworkInteractorApp.class);
        final int index = app.craftableNames().indexOf(name);
        ctx.assertTrue(index >= 0, "the Crafting tab must list " + name + "; got " + app.craftableNames());
        // A click selects the craftable; a second one right after opens it.
        ctx.clickDesktop(appPoint(ctx, "Network", app.craftableCellCenter(index)));
        ctx.clickDesktop(appPoint(ctx, "Network", app.craftableCellCenter(index)));
        ctx.assertTrue(app.isCraftPopupOpen(), "double-clicking " + name + " opens the request popup");
        for (int i = 0; i < plusOnes; i++) {
            ctx.clickDesktop(appPoint(ctx, "Network", app.craftPopupStepCenter(2)));
        }
        ctx.clickDesktop(appPoint(ctx, "Network", app.craftPopupSubmitCenter()));
    }

    private static BlockPos abs(final ClientTestContext ctx, final BlockPos relative) {
        return ctx.abs(relative);
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(MAINFRAME, MainframeBlockEntity.class);
    }

    private static CraftingComputerBlockEntity cc(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class);
    }

    /* What the Crafting Computer reads, each place it links with the block there and the medium in it, if any. */
    private static String drivesOf(final ClientTestContext ctx, final ServerLevel level) {
        final StringBuilder out = new StringBuilder("enabled=" + cc(ctx, level).enabledEndpoints() + " linked=");
        for (final long endpoint : cc(ctx, level).linkedEndpoints()) {
            final BlockPos at = BlockPos.of(endpoint);
            out.append(' ').append(at.toShortString()).append('=').append(level.getBlockState(at).getBlock());
            if (level.getBlockEntity(at) instanceof MediaReaderBlockEntity drive) {
                out.append('[').append(drive.mediaSlot().getStackInSlot(0)).append(']');
            }
        }
        return out.toString();
    }

    private static ServerRackBlockEntity rack(final ClientTestContext ctx, final ServerLevel level) {
        return level.getBlockEntity(abs(ctx, RACK)) instanceof ServerRackBlockEntity r ? r : null;
    }

    private static MediaReaderBlockEntity reader(final ClientTestContext ctx, final ServerLevel level, final BlockPos at) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(at, MediaReaderBlockEntity.class);
    }

    /* What the interface the player put on the crafting cable feeds. */
    private static CraftingFloor.Reach reach(final ClientTestContext ctx, final ServerLevel level) {
        final CraftingFloor.Site site = new CraftingFloor.Site(abs(ctx, INTERFACE_CABLE), Direction.EAST);
        return CraftingFloor.through(level, site.cable()).reach(site);
    }

    private static boolean interfaceFeedsFurnace(final ClientTestContext ctx, final ServerLevel level) {
        final CraftingFloor.Reach reach = reach(ctx, level);
        return reach.mode() == CraftingFloor.Mode.CABLE && abs(ctx, FURNACE).equals(reach.machine());
    }

    private static int craftFiles(final ClientTestContext ctx, final ServerLevel level) {
        final ItemStack media = TestWorldBuilder.at(level, ctx.origin())
                .blockEntity(ENCODER, dev.jstech.computers.blockentity.PatternEncoderBlockEntity.class)
                .media().getStackInSlot(0);
        int n = 0;
        for (final DiskFilesystem.FileEntry e : DiskFilesystem.list(media, "", FilesystemKind.HIERARCHICAL)) {
            if (e.type() == FileType.CRAFT) {
                n++;
            }
        }
        return n;
    }

    private static long stored(final ClientTestContext ctx, final ServerLevel level, final net.minecraft.world.item.Item item) {
        final MainframeBlockEntity mf = mainframe(ctx, level);
        return mf.networkUuid() == null ? -1 : NetworkStorage.of(level, mf.networkUuid()).count(StorageKey.of(item));
    }
}
