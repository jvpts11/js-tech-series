/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.monitor.MonitorPictures;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.buffer.Unpooled;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A monitor's face in every state its machine passes through: whatever the machine shows, the picture sent to the
 * players who see the monitor is written and read back as the same kind of picture. One that cannot be written would
 * close the connection of everyone in sight of the monitor, and again as each came back to it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MonitorPictureStatesGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final BlockPos MONITOR = PC.east();

    private MonitorPictureStatesGameTests() {
    }

    /*
     * From the switch to the system: the self-test, the system coming up and what it comes up to are each sent whole,
     * tick by tick, and so is the Rescue Stick's session the machine is then started in.
     */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void picture_ofEveryStateAMachinePassesThroughIsWrittenAndRead(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(PC);
        world.placeMonitor(MONITOR, Direction.WEST);
        final Set<String> seen = new LinkedHashSet<>();
        helper.onEachTick(() -> seen.add(sentWhole(helper, MonitorPictures.describe(helper.getLevel(),
                monitor(helper)))));
        helper.startSequence()
                .thenWaitUntil(() -> {
                    final IMonitorPicture now = MonitorPictures.describe(helper.getLevel(), monitor(helper));
                    helper.assertTrue(now instanceof IMonitorPicture.Desktop || now instanceof IMonitorPicture.Console,
                            "the machine comes up to its system; it shows " + now + " after " + seen);
                })
                .thenExecute(() -> {
                    helper.assertTrue(seen.stream().anyMatch(kind -> kind.startsWith("Session")),
                            "the machine was seen in a session on its way up: " + seen);
                    pc.console().startRescue();
                })
                .thenWaitUntil(() -> {
                    final IMonitorPicture now = MonitorPictures.describe(helper.getLevel(), monitor(helper));
                    helper.assertTrue(now instanceof IMonitorPicture.Session session
                            && session.opening() instanceof RescuePayloads.State,
                            "started from the Rescue Stick the machine shows its session; it shows " + now);
                    helper.assertValueEqual(sentWhole(helper, now), "Session State", "the stick's session as read");
                })
                .thenSucceed();
    }

    /* A session no picture knows how to carry goes out as dark glass, and writing it fails nobody. */
    @GameTest(template = ARENA)
    public static void picture_thatCannotBeWrittenIsSentDark(final GameTestHelper helper) {
        final IHostAddress at = IHostAddress.of(helper.absolutePos(PC));
        final IMonitorPicture unknown = new IMonitorPicture.Session(null,
                new RescuePayloads.Act(at, at, RescuePayloads.START, 0, 0), null, 0L);
        final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        // Something before it on the wire, as a payload has, to see that only the picture is taken back.
        wire.writeVarInt(7);
        IMonitorPicture.STREAM_CODEC.encode(wire, unknown);
        helper.assertValueEqual(wire.readVarInt(), 7, "what was written before the picture");
        helper.assertTrue(IMonitorPicture.STREAM_CODEC.decode(wire) instanceof IMonitorPicture.Dark,
                "the picture is read as dark glass");
        helper.assertValueEqual(wire.readableBytes(), 0, "bytes left of the picture that failed");
        helper.succeed();
    }

    /*
     * Writes {@code picture} as the server sends it and reads it as a player's game does; what kind it was, which the
     * one read must be too: a picture written dark because it could not be written is caught here.
     */
    private static String sentWhole(final GameTestHelper helper, final IMonitorPicture picture) {
        final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        IMonitorPicture.STREAM_CODEC.encode(wire, picture);
        final IMonitorPicture read = IMonitorPicture.STREAM_CODEC.decode(wire);
        final String kind = kindOf(picture);
        helper.assertValueEqual(kindOf(read), kind, "the picture a player's game reads");
        helper.assertValueEqual(wire.readableBytes(), 0, "bytes left unread of a " + kind);
        return kind;
    }

    private static String kindOf(final IMonitorPicture picture) {
        return picture instanceof IMonitorPicture.Session session
                ? "Session " + session.opening().getClass().getSimpleName() : picture.getClass().getSimpleName();
    }

    private static MonitorBlockEntity monitor(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(MONITOR) instanceof MonitorBlockEntity monitor)) {
            throw new IllegalStateException("no monitor at " + MONITOR);
        }
        return monitor;
    }
}
