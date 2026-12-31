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
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DialUpNetworkingApp;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.DialUpServer;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.network.DialUpPayload;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Dial-Up Networking on Frames 95 (computers/docs/design/internet.md): a connection made, its Connect To dialog filled
 * and the far network dialled until Connected to tells the call's speed; then the modem set to answer in the Dial-Up
 * Server, and a call from the other network shown there with its caller. Each dialog shot for the side-by-side with
 * its mock.
 */
public final class DialUpClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    /* Long enough for the modems' handshake, fifteen seconds at most, and a window to hear of it. */
    private static final int CALL_WAIT = 600;
    private static final int PAGE_WAIT = 30;
    private static final String KEY = DialUpNetworkingApp.KEY;
    private static final BlockPos NEAR = new BlockPos(5, 2, 2);
    private static final BlockPos FAR = new BlockPos(5, 2, 6);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_95 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_95");
    /* The PCI seat of the Legacy board: after its x16 and x1 slots. */
    private static final int PCI_SEAT = PersonalComputerBlockEntity.GPU_SLOTS_START + 2;
    /* The far modem's number, read on the server for the client to type. */
    private static final String[] FAR_NUMBER = {""};

    private DialUpClientTests() {
    }

    @ClientTest(timeoutTicks = 4000)
    public static void dialUp_dialsConnectsAndAnswersACall(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    network(world, 2);
                    network(world, 6);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenWaitUntilServer(level -> ready(ctx, level, NEAR) && ready(ctx, level, FAR), BOOT_WAIT,
                        "both computers to run on networks of their own", level -> "")
                .thenServer(0, level -> {
                    NetworkNames.name(level.getServer(), pc(ctx, level, NEAR).networkUuid(), "Lighthouse Base");
                    NetworkNames.name(level.getServer(), pc(ctx, level, FAR).networkUuid(), "Iron Network");
                    pc(ctx, level, FAR).console().dialUp().setServer(DialUpServer.OFF.allowing(true));
                })
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen(KEY))
                .thenWaitUntil(() -> app() != null && app().ready(), SCREEN_WAIT, "Dial-Up Networking to open")
                .then(SETTLE, () -> ctx.clickDesktop(app().iconPoint(0)))
                .then(1, () -> ctx.clickDesktop(app().iconPoint(0)))
                .thenWaitUntil(() -> app().openDialogName().equals("connect"), SCREEN_WAIT,
                        "Make New Connection to open the new connection's Connect To")
                .thenServer(0, level -> FAR_NUMBER[0] = pc(ctx, level, FAR).modem().number())
                .then(SETTLE, () -> type(ctx, "user", "steve"))
                .then(SETTLE, () -> type(ctx, "password", "secret"))
                .then(SETTLE, () -> type(ctx, "number", FAR_NUMBER[0]))
                .thenScreenshot(PAGE_WAIT, "dial-up-connect-to")
                .then(SETTLE, () -> ctx.clickDesktop(app().partCenter("connect")))
                .thenWaitUntil(() -> app().stage() == DialUpPayload.UP, CALL_WAIT, "the call to come up",
                        () -> "stage " + app().stage() + ", notice '" + app().notice() + "'")
                .thenWaitUntil(() -> app().connectionNames().contains("Iron Network"), SCREEN_WAIT,
                        "the new connection to take the far network's name", () -> "" + app().connectionNames())
                .thenScreenshot(PAGE_WAIT * 4, "dial-up-connected")
                // Frames 95's tray lights the modem's two lamps in the network's place while the call is up.
                .thenWaitUntil(() -> trayCall(ctx) != null, SCREEN_WAIT, "the modem's lamps to light in the tray")
                .thenScreenshot(SETTLE * 2, "dial-up-tray-lamps")
                .then(SETTLE, () -> ctx.clickDesktop(app().partCenter("disconnect")))
                .thenWaitUntil(() -> app().stage() == DialUpPayload.NO_CALL, SCREEN_WAIT, "the call to end")
                .thenWaitUntil(() -> trayCall(ctx) == null, SCREEN_WAIT, "the modem's lamps to go out")
                .then(SETTLE, () -> app().openServerDialog())
                .then(SETTLE, () -> ctx.clickDesktop(app().accessPoint(true)))
                .then(SETTLE, () -> ctx.clickDesktop(app().serverButtonPoint(0)))
                .thenWaitUntil(() -> app().answering(), SCREEN_WAIT, "the modem to answer")
                .thenServer(0, level -> {
                    // Names are unique on the server: this network lets the name go before the caller takes it.
                    NetworkNames.name(level.getServer(), pc(ctx, level, NEAR).networkUuid(), "Copper Works");
                    NetworkNames.name(level.getServer(), pc(ctx, level, FAR).networkUuid(), "Lighthouse Base");
                    DialUpCalls.of(level).dial(level, pc(ctx, level, FAR), pc(ctx, level, NEAR).modem().number(),
                            "");
                })
                .thenWaitUntil(() -> app().stage() == DialUpPayload.UP, CALL_WAIT, "the far network's call to come up")
                .then(SETTLE, () -> app().openServerDialog())
                .thenScreenshot(PAGE_WAIT * 4, "dial-up-server")
                .thenAssert(0, () -> app().partCenter("drop") != null, "Disconnect User stands in the dialog")
                .then(SETTLE, () -> ctx.clickDesktop(app().partCenter("drop")))
                .thenWaitUntil(() -> app().stage() == DialUpPayload.NO_CALL, SCREEN_WAIT,
                        "Disconnect User to end the call");
    }

    /* Clicks Connect To's field {@code part} and types {@code text} into it. */
    private static void type(final ClientTestContext ctx, final String part, final String text) {
        ctx.clickDesktop(app().partCenter(part));
        ctx.type(text);
    }

    @Nullable
    private static DialUpNetworkingApp app() {
        return DialUpNetworkingApp.current();
    }

    /*
     * A network on row {@code z}: a running Mainframe, its cable to a router, and a Legacy Personal Computer with
     * Frames 95 and an Accura V.92 in its PCI slot.
     */
    private static void network(final TestWorldBuilder world, final int z) {
        world.placeRunningMainframe(new BlockPos(1, 2, z));
        world.setBlock(new BlockPos(2, 2, z), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, z), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, z), ComputingModule.ETHERNET_CABLE);
        final BlockPos at = new BlockPos(5, 2, z);
        world.setBlock(at, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        world.faceRearTowardCable(at);
        final PersonalComputerBlockEntity pc = world.blockEntity(at, PersonalComputerBlockEntity.class);
        final ItemStackHandler hardware = pc.getHardware();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_4_560.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR_1024.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(HardwareItems.PSU_500B.get()));
        // A graphics card of its time gives the machine the port its monitor links to.
        hardware.setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(HardwareItems.GPU_VERTEX_6600_GT.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        hardware.setStackInSlot(PCI_SEAT, new ItemStack(ComputingModule.HAYZES_ACCURA_V92.get()));
        pc.installOs(FRAMES_95);
        pc.togglePower();
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level,
                                                  final BlockPos at) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(at, PersonalComputerBlockEntity.class);
    }

    /* The call the near computer's tray hears of, on the player's side; null while it hears of none. */
    @Nullable
    private static AbstractComputerBlockEntity.ClientDialUp trayCall(final ClientTestContext ctx) {
        return ctx.mc().level != null && ctx.mc().level.getBlockEntity(ctx.abs(NEAR))
                instanceof AbstractComputerBlockEntity computer ? computer.clientDialUp() : null;
    }

    private static boolean ready(final ClientTestContext ctx, final ServerLevel level, final BlockPos at) {
        final PersonalComputerBlockEntity pc = pc(ctx, level, at);
        return pc.isRunning() && pc.networkUuid() != null && pc.modem() != null && !pc.modem().number().isEmpty();
    }
}
