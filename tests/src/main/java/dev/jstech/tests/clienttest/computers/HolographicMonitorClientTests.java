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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.util.ShortId;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Holographic Monitor against a running computer: its picture floats over its plinth, one block wide, and using
 * the plinth while sneaking makes it a block wider; and a Mainframe's Network Manager on it shows the Mainframe part by
 * part, as a volume.
 */
public final class HolographicMonitorClientTests {

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    /* The plinth against the computer's east face, its back to the computer, so its picture faces east. */
    private static final BlockPos PLINTH = COMPUTER.east();
    private static final BlockPos PLAYER = PLINTH.east(4);
    /* A plinth three blocks out, on a peripheral cable, and where its player stands. */
    private static final BlockPos FAR_PLINTH = COMPUTER.east(3);
    private static final BlockPos FAR_PLAYER = FAR_PLINTH.east(4);
    /* How far down the player looks at the plinth's volume, in degrees. */
    private static final float LOOK_DOWN = 22.0F;
    private static final int SETTLE = 6;
    private static final int LIT = 80;
    private static final int SCREEN_WAIT = 120;
    private static final int BOOT_WAIT = 1_200;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_xp");

    private HolographicMonitorClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void holographicMonitor_projectsItsPictureAndWidensWhenSneakUsed(final ClientTestContext ctx) {
        ctx.thenGive(0).thenBuild(0, world -> {
            world.placeRunningPersonalComputer(COMPUTER);
            world.setBlock(PLINTH, ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                    .setValue(MonitorBlock.FACING, Direction.WEST));
        })
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenScreenshot(LIT, "holographic-one-block")
                .thenSneakClick(SETTLE, PLINTH, Direction.UP)
                .thenServer(SETTLE, level -> {
                    if (!(level.getBlockEntity(ctx.abs(PLINTH)) instanceof MonitorBlockEntity plinth)
                            || plinth.hologramWidth() != 2) {
                        throw new ClientTestFailure("sneaking and using the plinth widens the projection to two");
                    }
                })
                .thenScreenshot(SETTLE * 2, "holographic-two-blocks");
    }

    /*
     * A Mainframe's Network Manager on the Map, then on the Mainframe part by part: the plinth shows it as a volume,
     * its case faint and its parts drawn out of it, named.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void holographicMonitor_showsAMainframePartByPart(final ClientTestContext ctx) {
        final String[] mainframeId = new String[1];
        ctx.thenBuild(0, world -> {
                    world.setBlock(COMPUTER, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity machine = world.blockEntity(COMPUTER, MainframeBlockEntity.class);
                    final ItemStackHandler inv = machine.getInventory();
                    inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                            new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
                    inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START,
                            new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
                    inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START,
                            new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
                    inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
                    // A graphics card with the video memory a hologram two blocks wide takes, and its ports.
                    inv.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                            new ItemStack(HardwareItems.GPU_RADIANCE_RX_480.get()));
                    inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                            new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
                    machine.installOs(FRAMES_XP);
                    machine.togglePower();
                    // Clear of the Mainframe's cabinet, which stands wider than its block, its back to the cable so
                    // its picture faces east, toward the player.
                    world.setBlock(FAR_PLINTH, ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                            .setValue(MonitorBlock.FACING, Direction.WEST));
                })
                .thenServer(0, level -> {
                    for (int east = 1; east < FAR_PLINTH.getX() - COMPUTER.getX(); east++) {
                        TestCables.lay(level, ctx.abs(COMPUTER.east(east)), ComputingModule.PERIPHERAL_CABLE.get());
                    }
                })
                .thenTeleport(SETTLE, FAR_PLAYER, Direction.WEST)
                .thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(FAR_PLINTH))
                                instanceof MonitorBlockEntity plinth && plinth.linkedOwner().isPresent(), SCREEN_WAIT,
                        "the plinth to link to the Mainframe along the cable", level -> "it is linked to nothing")
                // Clear of the plinth's power button, low in the middle of its front.
                .thenRightClickFront(SETTLE, FAR_PLINTH, 12, 20)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                // Framed as a projection, and the same picture over the plinth in the world.
                .thenScreenshot(SETTLE * 4, "holographic-open")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenTeleport(SETTLE, FAR_PLINTH.east(2), Direction.WEST)
                .thenScreenshot(LIT, "holographic-desktop")
                .thenTeleport(SETTLE, FAR_PLAYER, Direction.WEST)
                .thenRightClickFront(SETTLE, FAR_PLINTH, 12, 20)
                .thenAwaitScreen(DesktopScreen.class, SCREEN_WAIT)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .thenServer(0, level -> mainframeId[0] = ShortId.of(mainframe(ctx, level).nodeUuid().asString()))
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> ctx.clickDesktop(manager(ctx).tabPoint("map")))
                .then(SETTLE * 4, () -> manager(ctx).showParts(mainframeId[0]))
                .then(SETTLE * 4, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                // The projection two blocks wide, and the player near it and above it, looking down at its parts.
                .thenSneakClick(SETTLE, FAR_PLINTH, Direction.UP)
                .thenTeleport(SETTLE, FAR_PLINTH.east(4).above(), Direction.WEST)
                .then(SETTLE, () -> {
                    ctx.mc().player.setXRot(LOOK_DOWN);
                    ctx.mc().getToasts().clear();
                    ctx.mc().gui.getChat().clearMessages(false);
                })
                .thenScreenshot(LIT, "holographic-parts");
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(COMPUTER, MainframeBlockEntity.class);
    }

    @Nullable
    private static NetworkManagerApp manager(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(NetworkManagerApp.TITLE);
        return window != null && window.app() instanceof NetworkManagerApp app ? app : null;
    }
}
