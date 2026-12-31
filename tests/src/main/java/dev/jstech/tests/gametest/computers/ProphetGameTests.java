/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.prophet.ProphetEngine;
import dev.jstech.computers.engine.prophet.ProphetTexts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ProphetActionPayload;
import dev.jstech.computers.operation.payload.ProphetConsolePayload;
import dev.jstech.computers.operation.payload.prophet.ProphetPayloads;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.NeedsMods;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * The Prophet Database, the state-oriented engine: in the version of each age; Prophet YourIQL, the light one, from
 * the Legacy on; a state kept, made up counting what is on its way and held; a state nothing can make, which says so;
 * a watch, which fires once and makes up to a level; states and watches let go and listed; a statement written wrong;
 * reactions paused; what the Mainframe keeps of it in its save; and the Reactive Console's answer.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ProphetGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int ROWS = 64;
    private static final ResourceLocation PROPHET = NetworkEngines.PROPHET_DATABASE.program();

    private ProphetGameTests() {
    }

    @GameTest(template = ARENA)
    public static void prophet_installsInEveryAgeInTheVersionOfItsAge(final GameTestHelper helper) {
        installs(helper, PROPHET, List.of(new Age(ComputingModule.VINTAGE_MAINFRAME.get(), "7"),
                new Age(ComputingModule.LEGACY_MAINFRAME.get(), "9i"),
                new Age(ComputingModule.TRANSITION_MAINFRAME.get(), "11g"),
                new Age(ComputingModule.MAINFRAME.get(), "12c"),
                new Age(ComputingModule.ADVANCED_MAINFRAME.get(), "23ai")));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void yourIql_installsFromTheLegacyInTheVersionOfItsAge(final GameTestHelper helper) {
        installs(helper, NetworkEngines.PROPHET_YOURIQL.program(), List.of(
                new Age(ComputingModule.VINTAGE_MAINFRAME.get(), null),
                new Age(ComputingModule.LEGACY_MAINFRAME.get(), "3.23"),
                new Age(ComputingModule.TRANSITION_MAINFRAME.get(), "5.1"),
                new Age(ComputingModule.MAINFRAME.get(), "5.6"),
                new Age(ComputingModule.ADVANCED_MAINFRAME.get(), "9.0")));
        helper.succeed();
    }

    /** A state kept is made up once, counting what is on its way, and then held. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void keep_makesUpWhatItLacksOnceAndHolds(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    final IqlEngine.Outcome kept = query(helper, net, "KEEP oak_planks >= 16");
                    helper.assertTrue(kept.ok() && kept.message().equals("Oak Planks kept at 16 or more"),
                            "KEEP answers; said " + kept.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(held(helper, net, Items.OAK_PLANKS) >= 16,
                        "the planks are made up to the level; held " + held(helper, net, Items.OAK_PLANKS)))
                .thenIdle(60)
                .thenExecute(() -> {
                    final List<ProphetEngine.StateRow> states = engine().states(net.mainframe());
                    helper.assertTrue(states.size() == 1 && GameText.resolve(states.get(0).status()).equals("Holding"),
                            "the state holds; " + states);
                    final List<ProphetEngine.ReactionRow> reactions = engine().reactions(net.mainframe());
                    helper.assertTrue(reactions.size() == 1, "it asked once, counting what was on its way; did "
                            + reactions.stream().map(r -> GameText.resolve(r.what())).toList());
                    helper.assertTrue(held(helper, net, Items.OAK_PLANKS) == 16L,
                            "and made no more than the level; held " + held(helper, net, Items.OAK_PLANKS));
                })
                .thenSucceed();
    }

    /**
     * A craft asked for to keep a state goes in the Mainframe's save while it is on its way, so a reload neither
     * forgets it nor asks for it again, and leaves the save once it has landed.
     */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void keep_savesTheCraftOnItsWayTillItLands(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> helper.assertTrue(query(helper, net, "KEEP oak_planks >= 16").ok(), "kept"))
                .thenWaitUntil(() -> helper.assertTrue(flying(helper, net).stream().anyMatch(row ->
                                row.getString("Item").contains("oak_planks") && row.getLong("Asked") > 0),
                        "the craft on its way is in the save; " + flying(helper, net)))
                .thenWaitUntil(() -> helper.assertTrue(held(helper, net, Items.OAK_PLANKS) >= 16,
                        "the planks are made up to the level; held " + held(helper, net, Items.OAK_PLANKS)))
                .thenWaitUntil(() -> helper.assertTrue(flying(helper, net).isEmpty(),
                        "landed, it leaves the save; " + flying(helper, net)))
                .thenSucceed();
    }

    /* The crafts on their way that the Mainframe's save keeps for Prophet, a row each. */
    private static List<CompoundTag> flying(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final ListTag rows = net.mainframe().saveWithoutMetadata(helper.getLevel().registryAccess())
                .getCompound("EngineData").getCompound(PROPHET.toString()).getList("Flying", Tag.TAG_COMPOUND);
        final List<CompoundTag> out = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            out.add(rows.getCompound(i));
        }
        return out;
    }

    /** A state nothing on the network can make says it cannot hold, and why. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void keep_saysWhenNothingCanMakeIt(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> helper.assertTrue(query(helper, net, "KEEP diamond >= 4").ok(), "kept"))
                .thenWaitUntil(() -> {
                    final List<ProphetEngine.StateRow> states = engine().states(net.mainframe());
                    helper.assertTrue(states.size() == 1
                                    && GameText.resolve(states.get(0).status()).equals("Cannot hold"),
                            "the state cannot hold; " + states);
                })
                .thenExecute(() -> helper.assertTrue(engine().reactions(net.mainframe()).stream()
                                .anyMatch(r -> GameText.resolve(r.what()).equals(
                                        "nothing on the network makes Diamond")),
                        "and says why"))
                .thenSucceed();
    }

    /** A watch fires once when its condition comes true, makes up to its level, and is armed again after. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void watch_firesOnceAndMakesUpToItsLevel(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    final IqlEngine.Outcome set = query(helper, net, "WATCH oak_planks < 4 DO CRAFT oak_planks TO 8");
                    helper.assertTrue(set.ok() && set.message().startsWith("watch 1 set"),
                            "the watch is set; said " + set.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(held(helper, net, Items.OAK_PLANKS) >= 8,
                        "it fired and made the planks up to 8; held " + held(helper, net, Items.OAK_PLANKS)))
                .thenWaitUntil(() -> {
                    final List<ProphetEngine.WatchRow> watches = engine().watches(net.mainframe());
                    helper.assertTrue(watches.size() == 1 && watches.get(0).times() == 1 && watches.get(0).armed(),
                            "fired once, and armed again once the planks were back over 4; " + watches);
                    final CompoundTag saved = net.mainframe().saveWithoutMetadata(helper.getLevel().registryAccess())
                            .getCompound("EngineData").getCompound(PROPHET.toString());
                    helper.assertTrue(saved.getList("Watches", Tag.TAG_COMPOUND).getCompound(0).getInt("Fired") == 1,
                            "the times it fired are saved, so a reload keeps the count; " + saved);
                })
                .thenSucceed();
    }

    /** States and watches are listed, and let go. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void forget_letsGoAndShowStatesLists(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    engine().configure(net.mainframe(), new ProphetEngine.Settings(20, 1024, false));
                    query(helper, net, "KEEP oak_planks BETWEEN 8 AND 64");
                    query(helper, net, "WATCH oak_log < 2 DO QUERY items");
                    final IqlEngine.Outcome listed = query(helper, net, "SHOW STATES");
                    helper.assertTrue(listed.ok() && listed.table().rows().size() == 2,
                            "one state and one watch are listed; said " + listed.message());
                    helper.assertTrue(GameText.resolve(listed.table().rows().get(0).get(0))
                                    .equals("KEEP oak_planks BETWEEN 8 AND 64"),
                            "the state as written; " + listed.table().rows().get(0));
                    helper.assertTrue(query(helper, net, "FORGET oak_planks").ok()
                            && query(helper, net, "FORGET WATCH 1").ok(), "both let go");
                    helper.assertTrue(engine().states(net.mainframe()).isEmpty()
                            && engine().watches(net.mainframe()).isEmpty(), "and gone");
                    helper.assertFalse(query(helper, net, "FORGET oak_planks").ok(), "a state not kept cannot go");
                })
                .thenSucceed();
    }

    /**
     * A state names its item by its id, by the end of its id when one mod alone has a thing of that name, or by the
     * name the game shows, in any case, with or without quotes. Mekanism has a Steel Ingot of its own, which is the
     * series' one here, so that name means one thing. It has a Geiger Counter too, and that is another: while the
     * network holds neither, the name is answered with both ids; once it holds the series' one, it is taken for that.
     */
    @NeedsMods("mekanism")
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void keep_namesItsItemByItsShownNameOrTheEndOfItsId(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        final Item counter = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("jscore",
                "geiger_counter"));
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    engine().configure(net.mainframe(), new ProphetEngine.Settings(20, 1024, false));
                    helper.assertTrue(query(helper, net, "KEEP Oak Planks >= 4").ok(), "kept by the name shown");
                    helper.assertTrue(query(helper, net, "KEEP steel_ingot >= 4").ok(), "kept by its id's end");
                    helper.assertTrue(kept(net).equals(List.of("item|minecraft:oak_planks", "item|jscore:steel_ingot")),
                            "each is the item meant; got " + kept(net));
                    helper.assertTrue(query(helper, net, "FORGET \"oak planks\"").ok()
                            && query(helper, net, "FORGET steel_ingot").ok(), "let go the same ways");
                    helper.assertTrue(BuiltInRegistries.ITEM.containsKey(
                            ResourceLocation.fromNamespaceAndPath("mekanism", "ingot_steel")), "Mekanism is here");
                    helper.assertTrue(query(helper, net, "KEEP Steel Ingot >= 4").ok()
                            && query(helper, net, "FORGET ingot_steel").ok() && kept(net).isEmpty(),
                            "copies of one thing are that thing, by either's name; kept " + kept(net));
                    final IqlEngine.Outcome shared = query(helper, net, "KEEP Geiger Counter >= 4");
                    helper.assertTrue(!shared.ok() && shared.message().contains("jscore:geiger_counter")
                                    && shared.message().contains("mekanism:geiger_counter"),
                            "a name two things share is answered with both ids; said " + shared.message());
                    net.seed(counter, 2);
                })
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().networkIndex().snapshot()
                        .getOrDefault(StorageKey.of(counter), 0L) == 2L, "the network indexes the counters"))
                .thenExecute(() -> {
                    helper.assertTrue(query(helper, net, "KEEP Geiger Counter BETWEEN 4 AND 8").ok(),
                            "taken for the counter the network holds");
                    helper.assertTrue(kept(net).equals(List.of("item|jscore:geiger_counter")), "got " + kept(net));
                })
                .thenSucceed();
    }

    /** A Prophet Database statement written wrong is answered with how it is written; the core still answers. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void malformed_isAnsweredWithItsSyntax(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    expectRefused(helper, query(helper, net, "KEEP coal >"), ProphetTexts.USAGE_KEEP.text());
                    expectRefused(helper, query(helper, net, "WATCH coal < 4 DO"), ProphetTexts.USAGE_WATCH.text());
                    expectRefused(helper, query(helper, net, "KEEP nothing_at_all >= 4"),
                            ProphetTexts.UNKNOWN_ITEM.with("nothing_at_all"));
                    helper.assertTrue(query(helper, net, "QUERY items").ok(), "the language's core still answers");
                })
                .thenSucceed();
    }

    /** With reactions paused nothing is made; switched on again, the state is made up. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void paused_reactsToNothingUntilSwitchedOn(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    engine().configure(net.mainframe(), new ProphetEngine.Settings(20, 1024, false));
                    query(helper, net, "KEEP oak_planks >= 8");
                })
                .thenIdle(80)
                .thenExecute(() -> helper.assertTrue(held(helper, net, Items.OAK_PLANKS) == 0L
                        && engine().reactions(net.mainframe()).isEmpty(), "paused, it made nothing"))
                .thenExecute(() -> engine().configure(net.mainframe(), new ProphetEngine.Settings(20, 1024, true)))
                .thenWaitUntil(() -> helper.assertTrue(held(helper, net, Items.OAK_PLANKS) >= 8,
                        "switched on, it makes the state up"))
                .thenSucceed();
    }

    /** The states, the watches and the settings go in the Mainframe's save, under the engine's package. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void states_goInTheMainframesSave(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    engine().configure(net.mainframe(), new ProphetEngine.Settings(100, 256, false));
                    query(helper, net, "KEEP oak_planks >= 8");
                    query(helper, net, "WATCH oak_log < 2 DO QUERY items");
                    final CompoundTag saved = net.mainframe().saveWithoutMetadata(helper.getLevel().registryAccess())
                            .getCompound("EngineData").getCompound(PROPHET.toString());
                    helper.assertTrue(saved.getList("Keeps", Tag.TAG_COMPOUND).size() == 1
                                    && saved.getList("Watches", Tag.TAG_COMPOUND).size() == 1,
                            "the state and the watch are saved; " + saved);
                    helper.assertTrue(saved.getInt("Interval") == 100 && saved.getLong("MaxBatch") == 256L
                            && !saved.getBoolean("Reacting"), "and the settings");
                })
                .thenSucceed();
    }

    /** The Reactive Console is answered with the states, the watches and the settings; a check applies nothing. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void console_isAnsweredWithStatesWatchesAndSettings(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = planksNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    final ProphetConsolePayload checked = act(helper, net, ProphetActionPayload.CHECK,
                            "KEEP oak_planks >= 8");
                    helper.assertTrue(checked.ok() && checked.states().isEmpty(),
                            "a check reads the statement and applies nothing");
                    helper.assertFalse(act(helper, net, ProphetActionPayload.CHECK, "KEEP coal >").ok(),
                            "a check of a statement written wrong says so");
                    final ProphetConsolePayload applied = act(helper, net, ProphetActionPayload.APPLY,
                            "KEEP oak_planks >= 8");
                    helper.assertTrue(applied.ok() && applied.states().size() == 1
                                    && applied.states().get(0).written().equals("KEEP oak_planks >= 8"),
                            "applied, the state is listed; said " + GameText.resolve(applied.message()));
                    helper.assertTrue(GameText.resolve(applied.engine()).equals("Prophet Database 12c"),
                            "with the engine and its version; " + GameText.resolve(applied.engine()));
                    final ProphetConsolePayload configured = act(helper, net, ProphetActionPayload.SETTINGS,
                            "40;256;false");
                    helper.assertTrue(configured.settings().interval() == 40
                            && configured.settings().maxBatch() == 256L && !configured.settings().reacting(),
                            "the settings are set");
                    net.mainframe().activateEngine(NetworkEngines.MIDSOFT_IQL_SERVER.program());
                    final ProphetConsolePayload refused = act(helper, net, ProphetActionPayload.REFRESH, "");
                    helper.assertTrue(!refused.ok() && GameText.resolve(refused.message())
                                    .startsWith("No compatible Prophet Database"),
                            "on another engine it finds no Prophet; " + GameText.resolve(refused.message()));
                    helper.assertFalse(query(helper, net, "KEEP oak_planks >= 8").ok(),
                            "and the Midsoft IQL Server keeps no states");
                })
                .thenSucceed();
    }

    /* Places each age's Mainframe and installs {@code engine} on it: in the age's version, or refused. */
    private static void installs(final GameTestHelper helper, final ResourceLocation engine, final List<Age> ages) {
        final BlockPos at = new BlockPos(2, 2, 2);
        for (final Age age : ages) {
            helper.setBlock(at, age.block());
            if (!(helper.getBlockEntity(at) instanceof MainframeBlockEntity mainframe)) {
                throw new IllegalStateException("no Mainframe at " + at);
            }
            final Era era = mainframe.cabinetEra();
            helper.assertTrue(mainframe.installEngine(engine) == (age.version() != null),
                    engine + " on a " + era + " Mainframe");
            if (age.version() != null) {
                helper.assertValueEqual(mainframe.installedEngines().get(engine), age.version(),
                        "the version of " + engine + " a " + era + " Mainframe installs");
            }
            helper.setBlock(at, Blocks.AIR);
        }
    }

    /* A crafting network running the Prophet Database, with the planks recipe and eight logs in its server. */
    private static TestWorldBuilder.CraftingNetwork planksNetwork(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.runAfterDelay(SETTLE, () -> {
            net.mainframe().installEngine(PROPHET);
            net.mainframe().activateEngine(PROPHET);
            net.cc().loadPattern(CraftFiles.oakPlanks());
            net.seed(Items.OAK_LOG, 8);
        });
        return net;
    }

    private static void ready(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        helper.assertTrue(net.mainframe().runningEngine() instanceof ProphetEngine, "the Prophet Database runs");
        helper.assertFalse(net.mainframe().networkPatterns().isEmpty(), "the network knows the planks recipe");
        helper.assertTrue(net.mainframe().networkIndex().snapshot().getOrDefault(StorageKey.of(Items.OAK_LOG), 0L)
                == 8L, "the network indexes the logs");
    }

    private static IqlEngine.Outcome query(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                           final String statement) {
        return net.mainframe().networkOperations().query(
                IqlEngine.viewOf(new ServerCliComputer(net.cc(), helper.getLevel())), statement, ROWS);
    }

    private static ProphetConsolePayload act(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                             final int action, final String arg) {
        return ProphetPayloads.act(helper.getLevel(), net.cc(), null,
                new ProphetActionPayload(IHostAddress.of(net.cc().getBlockPos()), 3, action, arg));
    }

    /* The items the network keeps states for, by their ids, in the order they were declared. */
    private static List<String> kept(final TestWorldBuilder.CraftingNetwork net) {
        return engine().states(net.mainframe()).stream().map(ProphetEngine.StateRow::item).toList();
    }

    private static ProphetEngine engine() {
        final INetworkEngine engine = NetworkEngines.get(PROPHET);
        if (engine instanceof ProphetEngine prophet) {
            return prophet;
        }
        throw new IllegalStateException("the Prophet Database is not registered");
    }

    private static long held(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                             final Item item) {
        return net.storage(helper.getLevel()).count(StorageKey.of(item));
    }

    private static void expectRefused(final GameTestHelper helper, final IqlEngine.Outcome outcome,
                                      final Text expected) {
        helper.assertTrue(!outcome.ok() && outcome.message().equals(expected.english()),
                "refused with \"" + expected.english() + "\"; got " + outcome.ok() + " \"" + outcome.message() + "\"");
    }

    /** An age's Mainframe, and the version of an engine it installs, or null when it installs none. */
    private record Age(Block block, @Nullable String version) {
    }
}
