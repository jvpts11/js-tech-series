/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.operation.payload.paradox.ParadoxBuildPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxPayloads;
import dev.jstech.computers.operation.payload.paradox.RequestParadoxFactsPayload;
import dev.jstech.computers.paradox.NetworkCables;
import dev.jstech.computers.paradox.PlanBuild;
import dev.jstech.computers.paradox.PlanFloor;
import dev.jstech.computers.paradox.PlanLoaders;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestMachines;
import dev.jstech.tests.testkit.computers.CraftingFixtures;
import dev.jstech.tests.testkit.computers.CraftingRig;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What Visual Paradox asks of a network and has it do: the machines a plan may count on and the recipes put in them, by
 * hand or as new ones join; how long they really take; the cables and the racks as a drawing takes them; what is
 * missing made; and the network's own words in its Messenger.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ParadoxGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final String PLAN = "Stone works";

    private ParadoxGameTests() {
    }

    /** The kiln by its item, and the network's one Crafting Computer as its bench. */
    @GameTest(template = ARENA)
    public static void floor_countsTheMachinesItFeeds(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        CraftingFixtures.kilnRig(helper, net);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final PlanFloor floor = floor(helper, net);
                    helper.assertTrue(floor.counts().getOrDefault(kiln(), 0) == 1
                            && floor.counts().getOrDefault(PlanFloor.BENCH, 0) == 1, "one kiln and one bench; got "
                            + floor.counts());
                })
                .thenSucceed();
    }

    /** A recipe asked about changes nothing; sent, it is in the interface, once however often it is sent. */
    @GameTest(template = ARENA)
    public static void floor_putsARecipeInItsMachineOnce(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        final CraftingRig rig = CraftingFixtures.kilnRig(helper, net);
        final NetworkRecipe recipe = NetworkRecipe.ofProcessing(CraftingFixtures.cobblePattern(200));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final PlanFloor.Outcome asked = floor(helper, net).put(List.of(kiln()), recipe, false);
                    helper.assertTrue(asked.found() == 1 && asked.takes() == 1 && asked.there() == 0,
                            "one kiln takes it; got " + asked);
                    helper.assertTrue(rig.part().patterns().isEmpty(), "and only asking puts nothing in it");
                    helper.assertTrue(floor(helper, net).put(List.of(kiln()), recipe, true).takes() == 1,
                            "sent, it goes in");
                    final PlanFloor.Outcome again = floor(helper, net).put(List.of(kiln()), recipe, true);
                    helper.assertTrue(again.there() == 1 && again.takes() == 0 && rig.part().patterns().size() == 1,
                            "and a second time it is there already; got " + again);
                    helper.assertTrue(floor(helper, net).put(List.of("minecraft:furnace"), recipe, true).found() == 0,
                            "a machine the network has none of is not found");
                })
                .thenSucceed();
    }

    /** A plan kept with its network gives its recipe to a machine that joins, and makes its jobs once all are in. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void loaders_giveANewMachineItsRecipe_thenMakeTheJobs(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        final AtomicReference<CraftingRig> rig = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.mainframe().installAutomationEngine();
                    PlanLoaders.keep(helper.getLevel().getServer(), net.mainframe().networkUuid(), new PlanLoaders.Plan(
                            PLAN, List.of(new PlanLoaders.Loaded(List.of(kiln()), NetworkRecipe.ofProcessing(
                                    CraftingFixtures.cobblePattern(200)), 1)), true,
                            List.of("CREATE JOB stone_low AS CRAFT 64 stone WHEN qty(stone) < 32")));
                    PlanLoaders.look(helper.getLevel().getServer());
                    helper.assertTrue(jobs(net.mainframe()).isEmpty(), "no job is made while the kiln is not there");
                    rig.set(CraftingFixtures.kilnRig(helper, net));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    PlanLoaders.look(helper.getLevel().getServer());
                    helper.assertTrue(rig.get().part().patterns().size() == 1, "the kiln that joined has the recipe");
                    helper.assertTrue(jobs(net.mainframe()).equals(List.of("stone_low")),
                            "and the plan's job is made now; got " + jobs(net.mainframe()));
                    final PlanLoaders.Arrival last = PlanLoaders.lastIn(helper.getLevel().getServer(),
                            net.mainframe().networkUuid(), PLAN);
                    helper.assertTrue(last != null && last.machine().equals(kiln()) && last.count() == 1,
                            "the plan is told which came in; got " + last);
                    final PlanLoaders.Plan kept = PlanLoaders.kept(helper.getLevel().getServer(),
                            net.mainframe().networkUuid(), PLAN);
                    helper.assertTrue(kept != null && kept.jobs().isEmpty(), "the jobs are made only once");
                })
                .thenExecute(() -> PlanLoaders.forget(helper.getLevel().getServer(), net.mainframe().networkUuid()))
                .thenSucceed();
    }

    /** What a recipe took in its machines is kept, and told to a drawing that asks by what it makes and takes. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void times_ofARecipeAreWhatItsMachinesTook(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        final CraftingRig rig = CraftingFixtures.kilnRig(helper, net);
        final AtomicReference<NetworkProcessingOperation> op = new AtomicReference<>();
        final String cobble = CraftingFixtures.storageKey(Items.COBBLESTONE).id();
        final String stone = CraftingFixtures.storageKey(Items.STONE).id();
        final String key = MachineTimes.key(stone, List.of(cobble));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.COBBLESTONE, 8);
                    helper.assertTrue(rig.hold(CraftingFixtures.cobblePattern(400)), "the kiln's interface takes it");
                    op.set(net.mainframe().submitNetworkProcessing(CraftingFixtures.cobblePattern(400), 4, "stone"));
                })
                .thenWaitUntil(() -> helper.assertTrue(op.get() != null && op.get().isDone()
                        && facts(helper, net, List.of(stone), List.of()).stock().getOrDefault(stone, 0L) == 4L,
                        "four stone made and stored"))
                .thenExecute(() -> {
                    final ParadoxFactsPayload told = facts(helper, net, List.of(stone, cobble), List.of(key));
                    final ParadoxFactsPayload.Runs runs = told.recipes().get(key);
                    helper.assertTrue(runs != null && runs.timed() >= 1 && runs.seconds() > 0.0F
                            && runs.seconds() < 20.0F, "its runs were timed; got " + runs);
                    helper.assertTrue(runs.spans().stream().mapToDouble(Float::doubleValue).sum() >= 1.0,
                            "and counted where they came back; got " + runs.spans());
                    helper.assertTrue(told.stock().getOrDefault(cobble, 0L) == 4L
                            && told.machines().getOrDefault(kiln(), 0) == 1, "beside what the network holds; got "
                            + told.stock() + ", " + told.machines());
                })
                .thenSucceed();
    }

    /** The runs of cable join every machine to the Mainframe, and the rack is told row by row. */
    @GameTest(template = ARENA)
    public static void network_isReadWithItsCablesAndItsRacks(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ParadoxNetworkPayload told = ParadoxPayloads.read(helper.getLevel(),
                            IHostAddress.of(net.cc().getBlockPos()), net.mainframe());
                    final Set<String> ends = told.runs().stream().flatMap(one -> Stream.of(one.from(), one.to()))
                            .filter(one -> !one.startsWith(NetworkCables.MEETING)).collect(Collectors.toSet());
                    helper.assertTrue(told.map().nodes().stream().allMatch(node -> ends.contains(node.id())),
                            "every machine is at the end of some cable; got " + told.runs());
                    helper.assertTrue(told.runs().stream().anyMatch(one -> one.blocks() > 0 && !one.link().isEmpty()),
                            "a run says its cable and how long it is; got " + told.runs());
                    helper.assertTrue(told.room().racks().size() == 1 && told.room().racks().getFirst().rows().size()
                            == 1, "one rack with its one server; got " + told.room());
                    final ParadoxNetworkPayload.Row row = told.room().racks().getFirst().rows().getFirst();
                    helper.assertTrue(row.item().startsWith("jsc:") && row.height() == 1
                            && told.room().racks().getFirst().sheds() >= 1_000, "told by its item, and what the rack"
                            + " takes away; got " + told.room());
                    helper.assertTrue(told.room().crafts() == 0, "with nothing being made");
                })
                .thenSucceed();
    }

    /** What a drawing lacks comes down to what the network has recipes for, and is made when it is asked. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void build_tellsWhatIsMissing_andMakesIt(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        final String planks = BuiltInRegistries.ITEM.getKey(Items.OAK_PLANKS).toString();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 16);
                    net.cc().loadPattern(CraftingFixtures.planksPattern(4));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final ParadoxMissingPayload told = build(helper, net, planks, false);
                    helper.assertTrue(told.things().size() == 1 && told.things().getFirst().need() == 24
                            && told.things().getFirst().made(), "24 planks, which the network makes; got " + told);
                    helper.assertTrue(told.raw().stream().anyMatch(one -> one.thing().equals(
                                    CraftingFixtures.storageKey(Items.OAK_LOG).id()) && one.need() == 6L
                                    && one.have() == 16L), "from 6 of its 16 logs; got " + told.raw());
                    build(helper, net, planks, true);
                })
                .thenWaitUntil(() -> helper.assertTrue(net.storage(helper).count(
                        CraftingFixtures.storageKey(Items.OAK_PLANKS)) == 24L, "the planks made; got "
                        + net.storage(helper).count(CraftingFixtures.storageKey(Items.OAK_PLANKS))))
                .thenSucceed();
    }

    /** The network says it in its open room, and says so when it has no Messenger or no such room. */
    @GameTest(template = ARENA)
    public static void tell_saysItInTheMessenger(final GameTestHelper helper) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(query(helper, net, "TELL 'Out of iron'").ok(), "with no Messenger it is said"
                            + " to nobody");
                    net.rack().unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
                    net.rack().consoleOf(0).install(Programs.MESSENGER_SERVICE.toString());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome told = query(helper, net, "TELL 'Out of iron'");
                    helper.assertTrue(told.ok(), "it is said; got " + told.message());
                    final MessengerBook book = net.rack().messengerAt(0);
                    helper.assertTrue(book.rooms().stream().anyMatch(room -> {
                        final MessengerLine last = book.log().last(room.key(), "");
                        return last != null && last.text().equals("Out of iron");
                    }), "in the network's open room; got " + book.log().rooms());
                    helper.assertFalse(query(helper, net, "TELL 'Hello' IN 'Nowhere'").ok(),
                            "a room there is none of is told so");
                })
                .thenSucceed();
    }

    /* The kiln has no item of its own, so it goes by its block's name. */
    private static String kiln() {
        return BuiltInRegistries.BLOCK.getKey(TestMachines.KILN.get()).toString();
    }

    private static PlanFloor floor(final GameTestHelper helper, final CraftingFixtures.Network net) {
        net.cc().forgetFloor();
        return PlanFloor.of(helper.getLevel(), net.mainframe().networkUuid());
    }

    private static List<String> jobs(final MainframeBlockEntity mainframe) {
        return mainframe.iqlCatalog().ofType(IqlDefinition.ObjectType.JOB).stream().map(one -> one.name()).toList();
    }

    private static ParadoxFactsPayload facts(final GameTestHelper helper, final CraftingFixtures.Network net,
                                             final List<String> things, final List<String> recipes) {
        return ParadoxPayloads.told(helper.getLevel(), new RequestParadoxFactsPayload(
                IHostAddress.of(net.cc().getBlockPos()), PLAN, things, recipes));
    }

    private static ParadoxMissingPayload build(final GameTestHelper helper, final CraftingFixtures.Network net,
                                               final String item, final boolean really) {
        return PlanBuild.answer(helper.getLevel(), net.cc(), net.mainframe(), new ParadoxBuildPayload(
                IHostAddress.of(net.cc().getBlockPos()), List.of(new ParadoxBuildPayload.Need(item, 24)), false,
                really, false));
    }

    private static IqlEngine.Outcome query(final GameTestHelper helper, final CraftingFixtures.Network net,
                                           final String statement) {
        return net.mainframe().networkOperations().query(IqlEngine.viewOf(new ServerCliComputer(net.mainframe(),
                helper.getLevel())), statement, 64);
    }
}
