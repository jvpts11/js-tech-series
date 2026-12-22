/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.WearableItems;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.glasses.GlassesClient;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.glasses.GlassesActionPayload;
import dev.jstech.computers.glasses.GlassesMark;
import dev.jstech.computers.glasses.GlassesViewPayload;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.core.text.Text;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestPhones;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The AR glasses on their wearer's own game (computers/docs/design/peripherals.md): what they draw over the world of
 * the machines, the cables and the way to one picked, a computer's desktop in the air, and how they look worn and on
 * the dock.
 */
public final class GlassesClientTests {

    private static final int SETTLE = 6;
    private static final int DATA = 30;
    private static final int WAIT = 400;
    private static final int GLASSES_SLOT = 5;
    /* The end of a line of cable led out to the wearer. */
    private static final BlockPos CABLE = new BlockPos(8, 2, 5);
    private static final BlockPos WEARER = new BlockPos(4, 2, 7);
    private static final BlockPos DOCK = new BlockPos(6, 2, 5);
    private static final BlockPos FAR = new BlockPos(1, 2, 14);

    private GlassesClientTests() {
    }

    /** The machines before the wearer, the one looked at whole; the log's warning; the way to one; the cables lit. */
    @ClientTest(timeoutTicks = 3600)
    public static void hud_showsMachinesCablesAndTheWay(final ClientTestContext ctx) {
        worn(ctx);
        look(ctx, TestPhones.COMPUTER);
        aimed(ctx, TestPhones.COMPUTER).thenScreenshot(DATA, "machines")
                .thenServer(0, level -> NetworkEvents.alert(level, mainframe(ctx, level).networkUuid(),
                        EventLevel.WARN, AlertKind.POWER, null, "", Text.literal("RACK-01: the supply is worn")));
        told(ctx, view -> view.notice().isPresent(), "the log's warning").thenScreenshot(SETTLE, "event_log")
                .thenServer(0, level -> ctx.serverPlayer().getItemBySlot(EquipmentSlot.HEAD).set(
                        ComputingComponents.GLASSES_MARK.get(), new GlassesMark(GlobalPos.of(level.dimension(),
                                ctx.abs(TestPhones.MAINFRAME)), mainframe(ctx, level).nodeUuid().asString(),
                                mainframe(ctx, level).hostname())))
                .thenScreenshot(DATA, "way")
                .then(0, () -> ctx.assertTrue(GlassesClient.toggleCables(), "the cables are lit"));
        ctx.thenBuild(0, world -> {
            // The access line led out to the wearer, and a line of the other kind beside it, on no network.
            for (int x = TestPhones.COMPUTER.getX(); x <= CABLE.getX(); x++) {
                world.setBlock(new BlockPos(x, 3, 2), ComputingModule.ETHERNET_CABLE);
            }
            for (int z = 2; z <= CABLE.getZ(); z++) {
                world.setBlock(new BlockPos(CABLE.getX(), 2, z), ComputingModule.ETHERNET_CABLE);
                world.setBlock(new BlockPos(CABLE.getX() + 1, 2, z), ComputingModule.HBW_CABLE);
            }
        }).thenTeleport(SETTLE, CABLE.south(3), Direction.NORTH);
        look(ctx, CABLE);
        told(ctx, view -> !view.cables().isEmpty(), "the cable looked at to be told").thenScreenshot(DATA, "cables")
                .then(0, () -> ctx.assertTrue(!GlassesClient.toggleCables(), "and put out"))
                .thenTeleport(SETTLE, FAR, Direction.SOUTH)
                .thenScreenshot(DATA, "way_behind");
    }

    /** The desktop of the computer looked at opens in the air, the world still behind it, and closes with Escape. */
    @ClientTest(timeoutTicks = 3600)
    public static void desktop_opensInTheAir(final ClientTestContext ctx) {
        worn(ctx);
        ctx.thenServer(0, level -> ctx.assertTrue(RemoteConnect.setAccess(level, computer(ctx, level),
                new RemoteAccess(true, List.of(), true)), "its owner allows sessions"));
        look(ctx, TestPhones.COMPUTER);
        aimed(ctx, TestPhones.COMPUTER)
                .then(SETTLE, () -> PacketDistributor.sendToServer(
                        new GlassesActionPayload(GlassesActionPayload.Action.DESKTOP, "")))
                .thenAwaitScreen(DesktopScreen.class, WAIT)
                .thenScreenshot(DATA, "desktop")
                .then(0, () -> DesktopSteps.launch(ctx, "File Explorer"))
                .thenScreenshot(DATA, "desktop_window")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(WAIT)
                .thenScreenshot(SETTLE, "closed");
    }

    /** Worn they sit on the face, and on the Advanced dock they stand and charge. */
    @ClientTest(timeoutTicks = 2400)
    public static void glasses_lookRightWornAndDocked(final ClientTestContext ctx) {
        worn(ctx);
        ctx.thenBuild(0, world -> world.setBlock(DOCK, PortableItems.ADVANCED_CHARGING_DOCK.get().defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)))
                .thenTeleport(SETTLE, DOCK.south(2), Direction.NORTH)
                .then(0, () -> {
                    ctx.give(GLASSES_SLOT, new ItemStack(WearableItems.AR_GLASSES.get()));
                    ctx.selectHotbar(GLASSES_SLOT);
                })
                .thenRightClick(SETTLE, DOCK)
                .thenAssert(SETTLE * 2, () -> ctx.player().getMainHandItem().isEmpty(), "the dock takes a pair");
        look(ctx, DOCK).thenScreenshot(DATA, "docked")
                .then(0, () -> ctx.mc().options.setCameraType(CameraType.THIRD_PERSON_FRONT))
                .thenScreenshot(DATA, "worn")
                .then(0, () -> ctx.mc().options.setCameraType(CameraType.FIRST_PERSON));
    }

    /* The network and its computer, and the player before them with the glasses on and a telephone that knows it. */
    private static void worn(final ClientTestContext ctx) {
        ctx.afterTest(() -> {
            ctx.mc().options.setCameraType(CameraType.FIRST_PERSON);
            // The next test's player has nothing on their face.
            ctx.server().execute(() -> ctx.serverPlayer().setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY));
        });
        ctx.thenBuild(0, world -> {
                    TestPhones.network(world);
                    world.placeRunningPersonalComputer(TestPhones.COMPUTER);
                })
                .thenTeleport(SETTLE, WEARER, Direction.NORTH);
        PhoneSteps.give(ctx, List.of(PortableItems.QPHONE_X.get()))
                .thenServer(0, level -> ctx.serverPlayer().setItemSlot(EquipmentSlot.HEAD,
                        new ItemStack(WearableItems.AR_GLASSES.get())))
                .then(0, () -> ctx.selectHotbar(GLASSES_SLOT));
        told(ctx, view -> !view.via().isEmpty(), "the glasses to be on the network");
    }

    private static ClientTestContext look(final ClientTestContext ctx, final BlockPos at) {
        return ctx.then(SETTLE, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(at))));
    }

    private static ClientTestContext aimed(final ClientTestContext ctx, final BlockPos at) {
        return told(ctx, view -> !view.cards().isEmpty() && view.cards().getFirst().aimed()
                && view.cards().getFirst().at().equals(ctx.abs(at)), "the machine looked at to come first");
    }

    private static ClientTestContext told(final ClientTestContext ctx, final Predicate<GlassesViewPayload> what,
                                          final String said) {
        return ctx.thenWaitUntil(() -> GlassesClient.shown() != null && what.test(GlassesClient.shown()), WAIT, said,
                () -> "they show " + GlassesClient.shown());
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return (MainframeBlockEntity) level.getBlockEntity(ctx.abs(TestPhones.MAINFRAME));
    }

    private static PersonalComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(TestPhones.COMPUTER));
    }
}
