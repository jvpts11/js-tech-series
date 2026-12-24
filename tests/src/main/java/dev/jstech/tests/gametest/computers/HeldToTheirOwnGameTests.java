/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.DomainConflicts;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralTexts;
import dev.jstech.computers.neural.SampleOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableTouchPayload;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.AppRun;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.portable.app.OwnApp;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.wan.FederationEdge;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What belongs to somebody stays so: a SAMPLE writes over no other item's samples, a telephone locked with a code
 * passes no touch on to the app running behind its lock, and two federated networks that gave themselves one domain
 * are both told of it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HeldToTheirOwnGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final int STOCK = 64;
    private static final int SAMPLED = 16;
    private static final String DATASET = "datasets/shared.ds";
    private static final String DOMAIN = "one-domain-for-two.com";
    private static final String CODE = "1234";
    private static final String COUNTER = """
            using System.*;
            using Phone.*;
            namespace Counter;
            class MainPage : Page {
                int times = 0;
                public override void Build(Screen s) {
                    s.Title("Counter");
                    s.Button("Add", Add);
                }
                void Add() {
                    times = times + 1;
                    Storage.SetInt("times", times);
                    Rebuild();
                }
            }
            """;

    private HeldToTheirOwnGameTests() {
    }

    /** A SAMPLE of iron into the file that holds cobblestone's samples is refused before it reads any iron. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void sample_intoAnotherItemsDataset_isRefusedAndReadsNothing(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.COBBLESTONE, STOCK);
                    net.seed(Items.IRON_INGOT, STOCK);
                })
                .thenWaitUntil(() -> helper.assertTrue(net.cc().nodeUuid() != null
                        && held(helper, net, Items.COBBLESTONE) == STOCK
                        && held(helper, net, Items.IRON_INGOT) == STOCK, "both are stored"))
                .thenExecute(() -> {
                    final SampleOperation stone = sampled(helper, net, Items.COBBLESTONE);
                    helper.assertTrue(stone.toRecord().status() == OperationRecord.STATUS_COMPLETED,
                            "the first SAMPLE writes its dataset; ended " + stone.toRecord());
                    final SampleOperation iron = sampled(helper, net, Items.IRON_INGOT);
                    helper.assertTrue(iron.toRecord().status() == OperationRecord.STATUS_FAILED
                                    && iron.toRecord().cause().key().equals(NeuralTexts.PATH_TAKEN.key()),
                            "the second is refused, its path taken; ended " + iron.toRecord());
                    helper.assertTrue(held(helper, net, Items.IRON_INGOT) == STOCK, "no iron was read away");
                    final Optional<DatasetFile> kept = NeuralFiles.read(helper.getLevel(),
                            net.mainframe().networkUuid(), net.cc().nodeUuid(), DATASET).map(DatasetFile::read);
                    helper.assertTrue(kept.isPresent() && kept.get().samples() == SAMPLED,
                            "the cobblestone's samples are all there; holds " + kept);
                    final SampleOperation more = sampled(helper, net, Items.COBBLESTONE);
                    helper.assertTrue(more.toRecord().status() == OperationRecord.STATUS_COMPLETED,
                            "more of the same item still grows it; ended " + more.toRecord());
                })
                .thenSucceed();
    }

    /** Behind a lock that asks for a code, the button of a running app does nothing; unlocked, it works. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void lockedPhone_passesNoTouchToItsRunningApp(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "locked-touch-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        final AppPackage app = TestPhones.app(MobileFamily.DROIDIX, "Counter", "title: Counter\n", COUNTER);
        helper.assertTrue(TestPhones.state(player, phone).own().install(app), "it goes on the device");
        TestPhones.act(player, phone, Action.RAISED, "", "", 0L);
        TestPhones.act(player, phone, Action.SHOWN, "APP:player/" + app.id(), "", 0L);
        TestPhones.act(player, phone, Action.OWN_OPEN, app.id(), "", 0L);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(button(phone, app) >= 0L, "its page shows, with its button");
                })
                .thenExecute(() -> {
                    helper.assertTrue(PortableDevices.get(player.server).setLock(Portables.id(phone),
                            MobileLock.DIGITS_4, CODE), "the device takes the code");
                    phone.set(ComputingComponents.PORTABLE_SHOWN.get(), Portables.shown(phone).lock());
                    press(player, phone, app);
                    phone.set(ComputingComponents.PORTABLE_SHOWN.get(), Portables.shown(phone).unlock());
                })
                .thenExecuteFor(20, () -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(kept(player, phone, app) == null, "the touch on the locked device did nothing");
                })
                .thenExecute(() -> press(player, phone, app))
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue("1".equals(kept(player, phone, app)), "unlocked, its button counts once");
                })
                .thenSucceed();
    }

    /** Two networks with one domain are told of it once each, once they are federated and not before. */
    @GameTest(template = ARENA)
    public static void oneDomainOfTwoNetworks_isToldToBothOnceFederated(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerLevel level = server.overworld();
        final NetworkUuid one = NetworkUuid.random();
        final NetworkUuid other = NetworkUuid.random();
        helper.assertTrue(Domains.add(server, one, DOMAIN, false).isEmpty()
                && Domains.add(server, other, DOMAIN, false).isEmpty(), "each network gives itself the domain");
        DomainConflicts.look(server);
        helper.assertTrue(told(level, one) == 0 && told(level, other) == 0, "apart, neither hears of the other");
        final long now = level.getGameTime();
        final DataLink line = new DataLink(DataLine.ACCESS, HardwareEra.STANDARD);
        final WanFederation federation = WanFederation.of(level);
        federation.publish(new FederationEdge(one, other, 7001L, 1, 7002L, 1, line, 64L, PortSettings.NEW), now);
        federation.publish(new FederationEdge(other, one, 7002L, 1, 7001L, 1, line, 64L, PortSettings.NEW), now);
        DomainConflicts.look(server);
        DomainConflicts.look(server);
        helper.assertTrue(told(level, one) == 1 && told(level, other) == 1,
                "federated, each log says it once; " + told(level, one) + " and " + told(level, other));
        helper.assertTrue(DomainConflicts.with(level, one, DOMAIN).filter(other::equals).isPresent(),
                "and each finds who holds it too");
        federation.withdraw(7001L, 1);
        federation.withdraw(7002L, 1);
        Domains.forget(server, one);
        Domains.forget(server, other);
        helper.succeed();
    }

    /* How many times the log of {@code network} says it shares a domain. */
    private static int told(final ServerLevel level, final NetworkUuid network) {
        return NetworkEventLog.of(level).newest(network, level.getGameTime(),
                event -> event.message() instanceof Text.Translated said
                        && said.key().equals(DomainConflicts.CONFLICT), STOCK).size();
    }

    /* A SAMPLE of {@code item} into the one dataset, from the Crafting Computer, run to its end. */
    private static SampleOperation sampled(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                           final Item item) {
        final NodeUuid via = net.cc().nodeUuid();
        final SampleOperation sample = SampleOperation.items(helper.getLevel(), net.mainframe().networkUuid(),
                StorageKey.of(item), SAMPLED, null, "", via, DATASET, "IQL");
        for (int tick = 0; tick < STOCK && !sample.isDone(); tick++) {
            sample.tick(SAMPLED);
        }
        return sample;
    }

    private static long held(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                             final Item item) {
        return net.storage(helper.getLevel()).count(item);
    }

    /* What the app kept of its count, or null before it counted anything. */
    private static String kept(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        final OwnApp own = TestPhones.state(player, phone).own().find(app.id());
        return own == null ? null : own.kept("times");
    }

    private static void press(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        AppRuns.touch(new PortableTouchPayload(Portables.id(phone), app.id(), new UiEventPayload(
                IHostAddress.of(player.blockPosition()), 0, 0L, button(phone, app), "click", "", 0, 0)), player,
                player.serverLevel());
    }

    /* The number of the button its page shows, or -1 before it shows one. */
    private static long button(final ItemStack phone, final AppPackage app) {
        final AppRun run = AppRuns.find(Portables.id(phone), app.id());
        if (run == null) {
            throw new GameTestAssertException(app.id() + " does not run");
        }
        final Object content = run.window() == null ? null : run.window().get(UiWidgets.CONTENT);
        final List<Values.Obj> children = content instanceof Values.Obj column
                && column.get(UiWidgets.CHILDREN) instanceof Values.ListValue all
                ? all.items().stream().map(Values.Obj.class::cast).toList() : List.of();
        return children.stream().filter(widget -> "Button".equals(widget.type())).findFirst()
                .map(widget -> Numbers.toLong(widget.get(UiWidgets.ID))).orElse(-1L);
    }
}
