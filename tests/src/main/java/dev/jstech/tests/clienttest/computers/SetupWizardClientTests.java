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
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.SetupWizardApp;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallFromMediaPayload;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The setups that ask before they copy (computers/docs/design/programs.md): Frames 95's over its blue screen, the
 * Installation Wizard of XP, and Virtual Studio's own installer on Frames 11, each gone through from its first page to
 * its last with a part left out, and what they put on the machine.
 */
public final class SetupWizardClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    /* The longest a setup takes, and some more. */
    private static final int COPY_WAIT = 2_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos DRIVE = new BlockPos(5, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private SetupWizardClientTests() {
    }

    /** Lithography's floppy on Frames 95: the blue screen, its parts, and the moulds left out. */
    @ClientTest(timeoutTicks = 5000)
    public static void frames95_setupAsksForTheComponentsOverItsBlueScreen(final ClientTestContext ctx) {
        asked(ctx, "frames_95", ComputingModule.FLOPPY_DRIVE.get(), ComputingModule.FLOPPY_DISK.get(), "lithography")
                .thenScreenshot(SETTLE, "setup-95-welcome");
        press(ctx, "next").thenScreenshot(SETTLE, "setup-95-parts");
        press(ctx, "part:" + ProgramParts.MOULDS)
                .thenAssert(SETTLE, () -> !wizard(ctx).ticked(ProgramParts.MOULDS), "the moulds are cleared")
                .thenScreenshot(SETTLE, "setup-95-cleared");
        press(ctx, "next").thenWaitUntil(() -> "COPYING".equals(wizard(ctx).page()), SCREEN_WAIT, "the copy to begin")
                .thenScreenshot(SETTLE * 6, "setup-95-copying");
        ended(ctx, "setup-95-done");
        without(ctx, ProgramParts.LITHOGRAPHY, ProgramParts.MOULDS, ProgramParts.FILMS);
    }

    /** Virtual Studio's DVD on Frames XP: what it needs, the tree of features and the copy. */
    @ClientTest(timeoutTicks = 5000)
    public static void framesXp_theWizardChecksTheMachineAndAsksForTheFeatures(final ClientTestContext ctx) {
        asked(ctx, "frames_xp", ComputingModule.DVD_DRIVE.get(), ComputingModule.DVD_ROM.get(), "virtual_studio")
                .thenScreenshot(SETTLE, "setup-xp-welcome");
        press(ctx, "next").thenScreenshot(SETTLE, "setup-xp-features");
        press(ctx, "part:" + ProgramParts.JOBS).thenScreenshot(SETTLE, "setup-xp-cleared");
        press(ctx, "next").thenWaitUntil(() -> "COPYING".equals(wizard(ctx).page()), SCREEN_WAIT, "the copy to begin")
                .thenScreenshot(SETTLE * 20, "setup-xp-copying");
        ended(ctx, "setup-xp-done");
        without(ctx, ProgramParts.VIRTUAL_STUDIO, ProgramParts.JOBS, ProgramParts.SIGMA);
    }

    /** The same DVD on Frames 11, where the studio comes with an installer of its own. */
    @ClientTest(timeoutTicks = 5000)
    public static void frames11_virtualStudioAsksForTheKindsOfWork(final ClientTestContext ctx) {
        asked(ctx, "frames_11", ComputingModule.DVD_DRIVE.get(), ComputingModule.DVD_ROM.get(), "virtual_studio")
                .thenScreenshot(SETTLE, "setup-11-workloads");
        press(ctx, "part:" + ProgramParts.BLAZAR).thenScreenshot(SETTLE, "setup-11-blazar");
        press(ctx, "tab:1").thenScreenshot(SETTLE, "setup-11-parts");
        press(ctx, "tab:2").thenScreenshot(SETTLE, "setup-11-languages");
        press(ctx, "tab:3").thenScreenshot(SETTLE, "setup-11-location");
        press(ctx, "install").thenWaitUntil(() -> "COPYING".equals(wizard(ctx).page()), SCREEN_WAIT,
                "the copy to begin").thenScreenshot(SETTLE * 10, "setup-11-copying");
        ended(ctx, "setup-11-done");
        without(ctx, ProgramParts.VIRTUAL_STUDIO, ProgramParts.PHONES, ProgramParts.BLAZAR);
    }

    /* The copy left to end, and its last page. */
    private static void ended(final ClientTestContext ctx, final String label) {
        ctx.thenWaitUntil(() -> "DONE".equals(wizard(ctx).page()), COPY_WAIT, "the setup to end")
                .thenScreenshot(SETTLE, label);
        press(ctx, "finish").thenWaitUntil(() -> wizard(ctx) == null, SCREEN_WAIT, "Finish to put the window away");
    }

    /* On the machine the program is there without the one part and with the other, and weighs on its disk. */
    private static void without(final ClientTestContext ctx, final String program, final String out,
                                final String in) {
        ctx.thenServer(SETTLE, level -> {
            final CraftingComputerBlockEntity computer = computer(ctx, level);
            ctx.assertTrue(computer.console().isInstalled(program), program + " is installed");
            final InstalledCopy copy = computer.console().copyOf(program);
            ctx.assertTrue(!copy.has(out), out + " was left out: " + copy);
            ctx.assertTrue(copy.has(in), in + " went in: " + copy);
            ctx.assertTrue(copy.sizeMb() > 0, "it weighs on the disk: " + copy);
        });
    }

    private static ClientTestContext press(final ClientTestContext ctx, final String id) {
        return ctx.thenWaitUntil(() -> wizard(ctx) != null && wizard(ctx).pointOf(id) != null, SCREEN_WAIT,
                        "the setup to draw " + id)
                .then(SETTLE, () -> ctx.clickDesktop(wizard(ctx).pointOf(id)));
    }

    /* A computer with that system and that program's disc in its drive, and the disc's setup run. */
    private static ClientTestContext asked(final ClientTestContext ctx, final String system, final Block drive,
                                           final Item disc, final String program) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(jsc(system));
                    world.setBlock(DRIVE, drive);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(SETTLE * 3, level -> {
                    final ItemStack medium = new ItemStack(disc);
                    MediaItem.setKind(medium, MediaKind.PROGRAM_INSTALL);
                    MediaItem.setPayload(medium, jsc(program));
                    ctx.assertTrue(level.getBlockEntity(ctx.abs(DRIVE)) instanceof MediaReaderBlockEntity reader
                            && reader.insertMedia(medium).isEmpty(), "the drive takes the disc");
                });
        return ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> PacketDistributor.sendToServer(new InstallFromMediaPayload(
                        IHostAddress.of(ctx.abs(COMPUTER)), ctx.abs(DRIVE).asLong(), MediaVolume.MEDIUM)))
                .thenWaitUntil(() -> wizard(ctx) != null, SCREEN_WAIT, "the setup's window to open");
    }

    private static CraftingComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        return (CraftingComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    @Nullable
    private static SetupWizardApp wizard(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, WindowKeys.SETUP_WIZARD, SetupWizardApp.class);
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
