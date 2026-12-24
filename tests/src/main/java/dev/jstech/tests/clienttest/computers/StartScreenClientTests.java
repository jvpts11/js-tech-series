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
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.SystemBootScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.sigma.DesktopFacts;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraParts;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The start screens the systems have of their own, each photographed at the moments that make it, from a machine of its
 * time really coming up: Quince's six on Quince's machines, Droidix and Frames 12 on an Exa computer, OpenWindows, X
 * under CTWM, and a player's desktop over its own wallpaper. Each is waited for until the desktop is there.
 */
public final class StartScreenClientTests {

    private static final int SETTLE = 4;
    private static final int BOOT_WAIT = 1_600;
    private static final int PICTURE_SIDE = 16;
    private static final int MOST_MODULES = 4;
    /* Where an all-in-one's own glass is on its front, in sixteenths. */
    private static final int ON_THE_GLASS_X = 32;
    private static final int ON_THE_GLASS_Y = 22;

    private static final BlockPos MACHINE = new BlockPos(3, 2, 3);
    private static final BlockPos MONITOR = MACHINE.east();
    private static final BlockPos PLAYER = MACHINE.north(2);
    private static final BlockPos PLAYER_AT_MONITOR = MONITOR.north(2);
    private static final ResourceLocation LANTERN = PlayerDesktop.idOf("lantern-desktop");

    private StartScreenClientTests() {
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceSystem_welcomesToRusset(final ClientTestContext ctx) {
        pictured(ctx, russet(), "quince_system", "", 10, 55);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceOs9_bringsItsExtensionsIn(final ClientTestContext ctx) {
        pictured(ctx, new Rig(ComputingModule.QRUSSET_G3.getFirst().get(), QuinceItems.BOARD_QRUSSET_G3.get(), null),
                "quince_os_9", "", 40, 75);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceOsX_startsInPulpUntilTheTransition(final ClientTestContext ctx) {
        pictured(ctx, new Rig(ComputingModule.QRUSSET_WHITE.get(), QuinceItems.BOARD_QRUSSET_WHITE.get(), null),
                "quince_os_x", "", 8, 60);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceOsXServer_startsItsServices(final ClientTestContext ctx) {
        pictured(ctx, new Rig(ComputingModule.QRUSSET_WHITE.get(), QuinceItems.BOARD_QRUSSET_WHITE.get(), null),
                "quince_os_x_server", "", 85);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceOsX_logsInFromTheStandardOn(final ClientTestContext ctx) {
        pictured(ctx, new Rig(ComputingModule.QRUSSET_SLIM.get(), QuinceItems.BOARD_QRUSSET_THIN.get(), null),
                "quince_os_x", "", 25, 70);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceOs_logsInOverItsHills(final ClientTestContext ctx) {
        pictured(ctx, colour(), "quinceos", "", 70);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void quinceOs30_logsInThroughItsGlass(final ClientTestContext ctx) {
        pictured(ctx, colour(), "quinceos_30", "", 70);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void droidix_runsItsLightThroughItsName(final ClientTestContext ctx) {
        pictured(ctx, exa(), "droidix", "", 45);
    }

    /** ChromoOS's mark on a white glass, its name, and the sign-in over the Standard's wallpaper. */
    @ClientTest(timeoutTicks = 3600)
    public static void chromoOs_showsItsMarkAndSignsIn(final ClientTestContext ctx) {
        pictured(ctx, of(EraKit.STANDARD), "chromo_os", "", 10, 40, 80);
    }

    /** The same on an Exa machine, where the glass and the card are dark. */
    @ClientTest(timeoutTicks = 3600)
    public static void chromoOs_isDarkOnTheExa(final ClientTestContext ctx) {
        pictured(ctx, exa(), "chromo_os", "", 40, 80);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void frames12_lightsItsPanesAndSignsIn(final ClientTestContext ctx) {
        pictured(ctx, exa(), "frames_12", "", 40, 85);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void openWindows_showsSunsBannerAfterTheSystemsLines(final ClientTestContext ctx) {
        // Built for SPARC and for 32-bit x86, which the Vintage's own processors are not yet.
        pictured(ctx, of(EraKit.LEGACY), "solarix_2", "openwindows", 84);
    }

    @ClientTest(timeoutTicks = 3600)
    public static void ctwm_comesUpAfterXsWovenRoot(final ClientTestContext ctx) {
        pictured(ctx, of(EraKit.LEGACY), "netbsd", "ctwm", 76, 95);
    }

    /** A player's desktop comes up on one of the mod's systems from what its package declares: nothing to add. */
    @ClientTest(timeoutTicks = 3600)
    public static void playersDesktop_comesUpFromWhatItDeclares(final ClientTestContext ctx) {
        ctx.thenServer(0, level -> PlayerSystems.get(level.getServer()).put(lantern()));
        pictured(ctx, of(EraKit.STANDARD), "debian", LANTERN.getPath(), 90);
    }

    /** Closed, the Quince System says it is safe to switch the machine off. */
    @ClientTest(timeoutTicks = 3600)
    public static void quinceSystem_saysItMayBeSwitchedOff(final ClientTestContext ctx) {
        closed(ctx, russet(), "quince_system");
    }

    /** Closed, a later system of Quince's waits on its wallpaper with its spinner. */
    @ClientTest(timeoutTicks = 3600)
    public static void quinceOs_closesOverItsWallpaper(final ClientTestContext ctx) {
        closed(ctx, colour(), "quinceos");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void droidix_saysItIsShuttingDown(final ClientTestContext ctx) {
        closed(ctx, exa(), "droidix");
    }

    /** Closed, ChromoOS says it is shutting down under its mark. */
    @ClientTest(timeoutTicks = 3600)
    public static void chromoOs_saysItIsShuttingDown(final ClientTestContext ctx) {
        closed(ctx, of(EraKit.STANDARD), "chromo_os");
    }

    /* Photographs that system most of the way through closing, once it has come up and been told to shut down. */
    private static void closed(final ClientTestContext ctx, final Rig rig, final String system) {
        switchedOn(ctx, rig, system, "");
        ctx.thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> PacketDistributor.sendToServer(new MachinePowerPayload(
                        IHostAddress.of(ctx.abs(MACHINE)),
                        IHostAddress.of(ctx.abs(rig.monitor() == null ? MACHINE : MONITOR)),
                        MachinePowerPayload.ACTION_SHUTDOWN)))
                .thenAwaitScreen(SystemBootScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> through(ctx) >= 70, BOOT_WAIT, "the system to be nearly closed")
                .then(0, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(1, "closed");
    }

    /* Photographs the start at each of those hundredths of its wait, and waits for the desktop after it. */
    private static void pictured(final ClientTestContext ctx, final Rig rig, final String system, final String desktop,
                                 final int... moments) {
        switchedOn(ctx, rig, system, desktop);
        ctx.thenAwaitScreen(SystemBootScreen.class, BOOT_WAIT);
        for (final int moment : moments) {
            ctx.thenWaitUntil(() -> through(ctx) >= moment, BOOT_WAIT, "the start to be " + moment + "% through")
                    .then(0, () -> ctx.mc().getToasts().clear())
                    .thenScreenshot(1, "start_" + moment);
        }
        ctx.thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE * 5, "desktop");
    }

    private static int through(final ClientTestContext ctx) {
        final SystemBootScreen screen = ctx.openScreen(SystemBootScreen.class);
        return screen == null ? 0 : screen.percentThrough();
    }

    /* The machine with the system, and that desktop when one is named, just switched on, and the player at it. */
    private static void switchedOn(final ClientTestContext ctx, final Rig rig, final String system,
                                   final String desktop) {
        ctx.thenBuild(0, world -> {
            world.setBlock(MACHINE, rig.block().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
            final PersonalComputerBlockEntity machine = world.blockEntity(MACHINE, PersonalComputerBlockEntity.class);
            build(machine, rig);
            ctx.assertTrue(machine.installOs(jsc(system)), system + " goes on the machine");
            machine.setSystemWelcome(machine.systemWelcome().met());
            if (desktop.equals(LANTERN.getPath())) {
                layLantern(machine);
            } else if (!desktop.isEmpty()) {
                machine.console().install(jsc(desktop).toString());
            }
            // What is installed is on the disk from here, as after any install.
            machine.setChanged();
            machine.togglePower();
            if (rig.monitor() != null) {
                world.placeMonitor(MONITOR, Direction.NORTH, rig.monitor());
            }
        });
        if (rig.monitor() == null) {
            ctx.thenTeleport(SETTLE, PLAYER, Direction.SOUTH)
                    .thenRightClickFront(SETTLE, MACHINE, ON_THE_GLASS_X, ON_THE_GLASS_Y);
        } else {
            ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.SOUTH).thenRightClick(SETTLE, MONITOR);
        }
    }

    private static void build(final PersonalComputerBlockEntity machine, final Rig rig) {
        final MotherboardSpec spec = EraParts.board(rig.board());
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(rig.board()));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(rig.board())));
        for (int n = 0; n < Math.min(MOST_MODULES, spec.ramSlots()); n++) {
            hardware.setStackInSlot(map.ramSlot(n), new ItemStack(EraParts.ramFor(rig.board())));
        }
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(spec.era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(spec.era())));
        // An all-in-one draws on its own board; any other needs a card for its monitor.
        if (rig.monitor() != null) {
            hardware.setStackInSlot(map.pcieStart(), new ItemStack(EraParts.cardFor(rig.board(), GpuSpec.class)));
            // The Exa has no stock cooler of its own: its desks carry the Advanced's on.
            hardware.setStackInSlot(map.coolerStart(), new ItemStack(EraParts.coolerFor(
                    spec.era() == HardwareEra.EXA ? HardwareEra.ADVANCED : spec.era())));
        }
    }

    private static Rig russet() {
        return new Rig(ComputingModule.RUSSET_128K.get(), QuinceItems.BOARD_RUSSET_128K.get(), null);
    }

    private static Rig colour() {
        return new Rig(ComputingModule.QRUSSET_COLOURS.getFirst().get(), QuinceItems.BOARD_QRUSSET_COLOUR.get(), null);
    }

    private static Rig exa() {
        return new Rig(ComputingModule.EXA_PERSONAL_COMPUTER.get(), ExaBoards.MOTHERBOARD_ATX_EXA_1954.get(),
                ComputingModule.EXA_MONITOR.get());
    }

    private static Rig of(final EraKit kit) {
        return new Rig(kit.computer(), kit.computerBoard(), kit.monitor());
    }

    /* The desktop as its package leaves it on a disk: its two pictures in its folder, and the machine told of it. */
    private static void layLantern(final PersonalComputerBlockEntity machine) {
        final PlayerDesktop desktop = lantern();
        lay(machine, desktop.wallpaperPath(), dusk());
        lay(machine, desktop.menuIconPath(), lamp());
        machine.console().addCommunity(new ComputerConsoleState.Community(desktop.facts().name(),
                desktop.facts().version(), desktop.facts().author(), "", desktop.installedFolder()));
    }

    private static void lay(final PersonalComputerBlockEntity machine, final String path, final PixImage picture) {
        DiskFilesystem.write(machine.systemDisk(), path, FileType.PIX, picture.encode(), Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
    }

    private static PlayerDesktop lantern() {
        final DesktopFacts facts = new DesktopFacts("lantern-desktop", "1.2", "Alex", "Lantern", "top", "flat",
                Map.of("DesktopColour", "#241733", "PanelColour", "#2E1F44", "TextColour", "#F4E9D8", "AccentColour",
                        "#FFD27A", "WindowColour", "#F6EEE3", "TitleColour", "#FFD27A"), "lantern", "lantern/sky.pix",
                List.of());
        return new PlayerDesktop(LANTERN, facts, "lantern", Map.of());
    }

    /* A sky going from dusk to the last light over a dark hill. */
    private static PixImage dusk() {
        final PixImage picture = new PixImage(48, 32);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 48; x++) {
                final boolean hill = y > 24 - Math.round(3 * Math.sin(x / 7.0));
                picture.set(x, y, PixImage.nearest(hill ? 0x241A2C : y < 8 ? 0x2A2140 : y < 16 ? 0x5A3450
                        : y < 21 ? 0x9A5040 : 0xD08040));
            }
        }
        return picture;
    }

    /* A lamp: a frame round a light. */
    private static PixImage lamp() {
        final PixImage picture = new PixImage(PICTURE_SIDE, PICTURE_SIDE);
        for (int y = 0; y < PICTURE_SIDE; y++) {
            for (int x = 0; x < PICTURE_SIDE; x++) {
                final boolean in = x >= 4 && x < 12 && y >= 3 && y < 14;
                final boolean light = x >= 6 && x < 10 && y >= 5 && y < 12;
                picture.set(x, y, light ? PixImage.nearest(0xFFF0B0) : in ? PixImage.nearest(0xFFB040) : 0);
            }
        }
        return picture;
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /* A machine to start: its block, its board, and the monitor beside it, or null when it has its own glass. */
    private record Rig(Block block, Item board, @Nullable Block monitor) {
    }
}
