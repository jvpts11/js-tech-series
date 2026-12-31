/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.NetworkPulsePayload.Issue;
import dev.jstech.computers.operation.payload.NetworkPulsePayload.Row;
import dev.jstech.computers.operation.payload.NetworkPulsePayload.Service;
import dev.jstech.computers.operation.payload.network.NetworkPulsePayloads;
import dev.jstech.core.util.ShortId;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * How a network says it is, for the Network Manager: its machines with how hard each works, what crossed it and what it
 * draws, second by second; the services on it, which are stopped and started from there; and what wants a hand.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkPulseGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    /* Long enough for two seconds of the network to have been measured. */
    private static final int TWO_SECONDS = 45;

    private NetworkPulseGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void build_tellsEveryMachineWithWhatItIsAndHowHardItWorks(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        final CraftingComputerBlockEntity crafting = net.cc();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(crafting.networkUuid()), "the computer joins the network"))
                .thenExecuteAfter(TWO_SECONDS, () -> {
                    final String id = ShortId.of(crafting.nodeUuid().asString());
                    final NetworkPulsePayload pulse = NetworkPulsePayloads.build(helper.getLevel(), mainframe, id);
                    final Row main = row(pulse, ShortId.of(mainframe.nodeUuid().asString()));
                    helper.assertFalse(main.hostname().isEmpty(), "the Mainframe's hostname is told");
                    helper.assertFalse(main.address().isEmpty(), "and its address");
                    helper.assertFalse(main.era().isEmpty(), "and its era, which gives it its picture");
                    helper.assertTrue(main.memory() > 0, "a running system takes memory; got " + main.memory());
                    final Row other = row(pulse, id);
                    helper.assertTrue(other.cpu() >= 0, "the Crafting Computer tells its processor");
                    helper.assertValueEqual(pulse.picked().id(), id, "the hour told is of the one picked");
                    helper.assertTrue(pulse.picked().memory().length > 0, "with a value for each second measured");
                    helper.assertTrue(pulse.overview().capacity() > 0L, "the network can orchestrate something");
                    helper.assertTrue(last(pulse.overview().watts()) > 0, "its machines draw something; got "
                            + Arrays.toString(pulse.overview().watts()));
                    final NetworkPulsePayload.Lane base = pulse.lanes().getFirst();
                    helper.assertValueEqual(base.number(), 0, "the first queue is the processor's");
                    helper.assertFalse(base.item().isEmpty(), "told by the processor that runs it");
                    helper.assertTrue(base.speed() > 0L, "at its speed");
                    helper.assertTrue(pulse.issues().stream().noneMatch(issue -> issue.kind() == Issue.DOWN),
                            "nothing is down; got " + pulse.issues());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void build_countsWhatAnInsertMoved(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(
                        mainframe.submitNetworkInsert(Items.COBBLESTONE, 40, "test") != null, "the INSERT starts"))
                .thenWaitUntil(() -> {
                    final int[] items = NetworkPulsePayloads.build(helper.getLevel(), mainframe, "").overview()
                            .itemFlow();
                    helper.assertTrue(Arrays.stream(items).sum() > 0, "the items that crossed are counted; got "
                            + Arrays.toString(items));
                })
                .thenExecute(() -> {
                    final NetworkPulsePayload.Overview now = NetworkPulsePayloads.build(helper.getLevel(), mainframe,
                            "").overview();
                    helper.assertTrue(now.storageTotal() >= now.storageUsed() && now.storageUsed() >= 40L,
                            "and what is kept is told; got " + now.storageUsed() + " of " + now.storageTotal());
                    helper.assertTrue(now.items() >= 40L, "all of it items; got " + now.items());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void switchService_stopsTheEngineAndStartsItAgain(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String node = ShortId.of(mainframe.nodeUuid().asString());
                    final String engine = String.valueOf(mainframe.activeEngine());
                    helper.assertTrue(service(helper, mainframe, engine).map(Service::running).orElse(false),
                            "the engine that plans the network's work is listed, running");
                    NetworkPulsePayloads.switchService(helper.getLevel(), mainframe, node, engine, false);
                    helper.assertFalse(service(helper, mainframe, engine).map(Service::running).orElse(true),
                            "stopped from the Network Manager, it is down");
                    helper.assertTrue(mainframe.runningEngine() == null, "and the network has no engine");
                    NetworkPulsePayloads.switchService(helper.getLevel(), mainframe, node, engine, true);
                    helper.assertTrue(service(helper, mainframe, engine).map(Service::running).orElse(false),
                            "started again, it runs");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void build_saysAMachineIsDownOnceItIsOff(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        final CraftingComputerBlockEntity crafting = net.cc();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(crafting.networkUuid()), "the computer joins the network"))
                .thenExecuteAfter(TWO_SECONDS, crafting::togglePower)
                .thenExecuteAfter(TWO_SECONDS, () -> {
                    final String id = ShortId.of(crafting.nodeUuid().asString());
                    final NetworkPulsePayload pulse = NetworkPulsePayloads.build(helper.getLevel(), mainframe, id);
                    final Optional<Issue> down = pulse.issues().stream()
                            .filter(issue -> issue.kind() == Issue.DOWN && issue.node().equals(id)).findFirst();
                    helper.assertTrue(down.isPresent(), "the computer switched off wants a hand; got "
                            + pulse.issues());
                    helper.assertTrue(down.get().since() != NetworkPulsePayload.NEVER,
                            "and since when is told, having been seen up before");
                    helper.assertTrue(row(pulse, id).downSince() != NetworkPulsePayload.NEVER,
                            "on its row as well");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void payload_comesBackAsItWasSent(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(
                new BlockPos(1, 2, 2));
        final NetworkPulsePayload sent = new NetworkPulsePayload(mainframe.hostAddress(),
                new NetworkPulsePayload.Overview(1_024L, 50L, 300L, 30L, 20L, new int[] {1, 2}, new int[] {900},
                        new int[] {4}, new int[0], new int[] {7, 8}),
                List.of(new Row("a1b2c3", "web-01", "10.0.0.2", "jscore:standard", 40, NetworkPulsePayload.Issue.DOWN,
                        12, NetworkPulsePayload.NEVER, "Web Server", "Rack A", 3)),
                List.of(new Issue(Issue.CERTIFICATE, "", "shop.iron.net", 3, NetworkPulsePayload.NEVER)),
                new NetworkPulsePayload.Hour("a1b2c3", new int[] {40}, new int[] {41}, new int[] {42}),
                List.of(new NetworkPulsePayload.Lane(-1, "", 64L, "")),
                List.of(new Service("jsc:web_server", "Web Server", "a1b2c3", "web-01", 80, true)));
        final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        NetworkPulsePayload.STREAM_CODEC.encode(wire, sent);
        final NetworkPulsePayload got = NetworkPulsePayload.STREAM_CODEC.decode(wire);
        helper.assertValueEqual(wire.readableBytes(), 0, "nothing is left on the wire");
        helper.assertValueEqual(got.rows(), sent.rows(), "the machines");
        helper.assertValueEqual(got.issues(), sent.issues(), "what wants a hand");
        helper.assertValueEqual(got.lanes(), sent.lanes(), "the queues");
        helper.assertValueEqual(got.services(), sent.services(), "the services");
        helper.assertTrue(Arrays.equals(got.overview().fileFlow(), sent.overview().fileFlow())
                && Arrays.equals(got.overview().watts(), sent.overview().watts()), "the histories");
        helper.assertTrue(Arrays.equals(got.picked().traffic(), sent.picked().traffic()), "the hour of the one picked");
        helper.succeed();
    }

    private static Row row(final NetworkPulsePayload pulse, final String id) {
        return pulse.rows().stream().filter(row -> row.id().equals(id)).findFirst().orElseThrow(() ->
                new IllegalStateException("no row for " + id + " in " + pulse.rows()));
    }

    private static Optional<Service> service(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                              final String program) {
        return NetworkPulsePayloads.build(helper.getLevel(), mainframe, "").services().stream()
                .filter(one -> one.program().equals(program)).findFirst();
    }

    private static int last(final int[] values) {
        return values.length == 0 ? 0 : values[values.length - 1];
    }

    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        return mainframe;
    }
}
