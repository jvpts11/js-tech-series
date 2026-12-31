/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.DeviceFront;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.hardware.IFrontLayout;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.IoModuleLayout;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.os.media.EjectButton;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The front of a Mainframe's I/O Module as the player looks at it and works it: each part outlined on its own while the
 * crosshair rests on it, as on a small computer's case, a stick seen in the port it is in, and an open tray aimed at
 * where it stands and pushed back in.
 */
public final class IoModuleClientTests {

    private static final BlockPos MODULE = new BlockPos(2, 2, 20);
    private static final BlockPos TOP = MODULE.above();
    private static final int SETTLE = 6;
    /* Longer than a tray takes to ride out. */
    private static final int TRAY_OUT = 24;

    private IoModuleClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void frontParts_areOutlinedWhenLookedAt(final ClientTestContext ctx) {
        final IoModuleLayout layout = IoModuleLayout.of(MainframeStyle.STANDARD);
        final EjectButton eject = layout.ejectButton(0, BayDriveSpec.Kind.BLU_RAY);
        ctx.thenGive(0)
                .thenServer(0, level -> {
                    final IoModuleBlockEntity module = raise(ctx, level, MainframeStyle.STANDARD);
                    module.insert(1, new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
                    module.insert(IDriveFront.portSlot(1), new ItemStack(ComputingModule.USB_FLASH_DRIVE.get()));
                    module.insert(IDriveFront.portSlot(3), new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                })
                .thenTeleport(SETTLE, MODULE.south(2), Direction.NORTH)
                .then(SETTLE, () -> ctx.lookAtFront(TOP, (eject.left() + eject.right()) / 2.0,
                        (eject.top() + eject.bottom()) / 2.0))
                .thenScreenshot(SETTLE, "eject-button")
                .then(0, () -> ctx.lookAtFront(TOP, layout.bays().get(1).middleX(), layout.bays().get(1).middleY()))
                .thenScreenshot(SETTLE, "hot-swap-bay-with-its-disk")
                // The first port, free, on the part of its socket in the upper block.
                .then(0, () -> ctx.lookAtFront(TOP, layout.ports().get(0).middleX(), layout.ports().get(0).top() + 1))
                .thenScreenshot(SETTLE, "usb-port-beside-a-stick-and-a-coldkey")
                .then(0, () -> ctx.lookAtFront(MODULE, layout.peripheral().middleX(),
                        layout.peripheral().middleY() - EjectButton.FRONT))
                .thenScreenshot(SETTLE, "peripheral-port");
    }

    @ClientTest(timeoutTicks = 900)
    public static void openTray_isAimedOutlinedAndPushedIn(final ClientTestContext ctx) {
        final IoModuleLayout layout = IoModuleLayout.of(MainframeStyle.STARFLARE);
        final EjectButton eject = layout.ejectButton(0, BayDriveSpec.Kind.CD);
        final FrontArea tray = layout.tray(0);
        ctx.thenGive(0)
                .then(1, () -> ctx.selectHotbar(0))
                .thenServer(0, level -> raise(ctx, level, MainframeStyle.STARFLARE))
                .thenTeleport(SETTLE, MODULE.south(2), Direction.NORTH)
                .then(SETTLE, () -> ctx.lookAtFront(TOP, (eject.left() + eject.right()) / 2.0,
                        (eject.top() + eject.bottom()) / 2.0))
                .thenScreenshot(SETTLE, "starflare-eject-button")
                .then(1, () -> clickCrosshair(ctx))
                .thenWaitUntilServer(level -> module(ctx, level).tray(0).isOpen(), SETTLE * 4,
                        "a click on the eject button to open the tray", level -> "still in")
                .then(TRAY_OUT, () -> ctx.lookAtFront(TOP, tray.middleX(), tray.middleY(),
                        IFrontLayout.TRAY_OUT / 2.0))
                .thenWaitUntil(() -> aimedOut(ctx), SETTLE * 4, "the crosshair to land on the open tray")
                .thenScreenshot(SETTLE, "tray-aimed")
                .then(1, () -> clickCrosshair(ctx))
                .thenWaitUntilServer(level -> !module(ctx, level).tray(0).isOpen(), SETTLE * 4,
                        "the tray pushed with an empty hand to slide back in", level -> "still out");
    }

    /* An I/O Module of that style raised whole, facing the player. */
    private static IoModuleBlockEntity raise(final ClientTestContext ctx, final ServerLevel level,
                                             final MainframeStyle style) {
        final MainframeModuleBlock block = Objects.requireNonNull(
                MainframeModules.block(MainframeModuleKind.IO, style), "no I/O Module");
        final BlockState state = block.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
        level.setBlockAndUpdate(ctx.abs(MODULE), state);
        block.setPlacedBy(level, ctx.abs(MODULE), state, null, ItemStack.EMPTY);
        return module(ctx, level);
    }

    private static IoModuleBlockEntity module(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(MODULE)) instanceof IoModuleBlockEntity module) {
            return module;
        }
        throw new ClientTestFailure("no I/O Module at " + ctx.abs(MODULE));
    }

    /* Whether the crosshair is on a part standing out of the module's upper block. */
    private static boolean aimedOut(final ClientTestContext ctx) {
        return ctx.mc().hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(ctx.abs(TOP))
                && DeviceFront.outside(hit.getBlockPos(), hit.getLocation());
    }

    private static void clickCrosshair(final ClientTestContext ctx) {
        if (ctx.mc().hitResult instanceof BlockHitResult hit) {
            Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                    .useItemOn(ctx.player(), InteractionHand.MAIN_HAND, hit);
        }
    }
}
