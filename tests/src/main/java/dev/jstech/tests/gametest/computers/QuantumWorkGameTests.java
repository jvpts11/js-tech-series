/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.engine.nextgre.NextgrePlanView;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.quantum.OptimizeOperation;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.QuantumSite;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * GameTests for what a network asks of its quantum computer (computers/docs/design/quantum.md): the recipes of a craft
 * weighed against one another, on the core's planner and on NextgreIQL's; the servers its raw materials are drawn from;
 * the order the Mainframe's waiting Operations run in; and a planner that goes on alone when the computer warms.
 *
 * <p>The craft is of sticks, which five recipes make: from bamboo, two for one stick and first in the network's order,
 * and from the planks of four trees, two for four sticks.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class QuantumWorkGameTests {

    private static final String ARENA = "empty";
    private static final ResourceLocation NEXTGRE = NetworkEngines.NEXTGRE_IQL.program();
    private static final StorageKey STICKS = StorageKey.of(Items.STICK);
    private static final int ROWS = 64;
    /* The sticks asked for, and what either way takes to make them. */
    private static final int ASKED = 8;
    private static final int BAMBOO_TAKEN = 16;
    private static final int PLANKS_TAKEN = 4;
    private static final int STOCK = 32;
    private static final int SERVERS = 5;
    /* A line of Operations, each moving so many items more than the next, long enough to wait as it is ordered. */
    private static final int LINE = 16;
    private static final int STEP = 10;
    /* Room for the crafts, and for a search held until it is given up. */
    private static final int LONG = 1_200;

    private QuantumWorkGameTests() {
    }

    /** With no quantum computer ready, the planner takes the first recipe; with one, the best of them all. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void craft_isPlannedByTheRecipesTheQuantumComputerChose(final GameTestHelper helper) {
        final boolean[] watered = {true};
        final TestWorldBuilder.CraftingNetwork net = sticksNetwork(helper);
        final QuantumComputerBlockEntity[] computer = new QuantumComputerBlockEntity[1];
        final INetworkOperation[] craft = new INetworkOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, net))
                .thenExecute(() -> craft[0] = ask(net))
                .thenWaitUntil(() -> settled(helper, net, craft[0], ASKED))
                .thenExecute(() -> {
                    helper.assertTrue(count(helper, net, Items.BAMBOO) == STOCK - BAMBOO_TAKEN,
                            "alone, the planner takes the bamboo; left " + count(helper, net, Items.BAMBOO));
                    helper.assertTrue(optimized(net.mainframe()).isEmpty(), "and asks nothing of a quantum computer");
                    computer[0] = QuantumSite.ready(helper, watered);
                })
                .thenWaitUntil(() -> joined(helper, net.mainframe(), computer[0]))
                .thenExecute(() -> craft[0] = ask(net))
                .thenWaitUntil(() -> helper.assertTrue(computer[0].solving() && live(net.mainframe()) == 1,
                        "the search is on the processor, and among the Operations in flight"))
                .thenWaitUntil(() -> settled(helper, net, craft[0], 2 * ASKED))
                .thenExecute(() -> {
                    helper.assertTrue(count(helper, net, Items.BAMBOO) == STOCK - BAMBOO_TAKEN
                                    && planks(helper, net) == 4 * STOCK - PLANKS_TAKEN,
                            "with its answer, four planks and no bamboo; planks left " + planks(helper, net));
                    final List<OperationRecord> asked = optimized(net.mainframe());
                    helper.assertTrue(asked.size() == 1
                                    && asked.getFirst().status() == OperationRecord.STATUS_COMPLETED,
                            "the search is one OPTIMIZE in the log, answered: " + asked);
                    final OperationRecord record = asked.getFirst();
                    helper.assertTrue(record.requested() == 5 && record.moved() == 5
                                    && record.moves().getFirst().from().equals("craft-plan")
                                    && record.moves().getFirst().qty() == 13
                                    && record.moves().getFirst().to().equals("STARLING-01"),
                            "five choices on 13 qubits, by STARLING-01: " + record.moves());
                })
                .thenSucceed();
    }

    /** The computer gone warm, its search is held, given up in time, and the craft goes on as its planner has it. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void craft_goesOnAloneWhenTheComputerWarms(final GameTestHelper helper) {
        final boolean[] watered = {true};
        final TestWorldBuilder.CraftingNetwork net = sticksNetwork(helper);
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, watered);
        final INetworkOperation[] craft = new INetworkOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> {
                    indexed(helper, net);
                    joined(helper, net.mainframe(), computer);
                })
                .thenExecute(() -> craft[0] = ask(net))
                .thenWaitUntil(() -> helper.assertTrue(computer.queued() == 1, "the search is the computer's"))
                // Its processor started over before the search is through: calibrated again in a minute.
                .thenExecute(computer::recalibrate)
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().activeOperationRecords().stream().anyMatch(
                        each -> each.type() == OperationRecord.TYPE_OPTIMIZE
                                && each.status() == OperationRecord.STATUS_WAITING), "the search is held"))
                .thenExecute(() -> helper.assertFalse(craft[0].isDone(), "and the craft waits for it"))
                .thenIdle(OptimizeOperation.PATIENCE)
                .thenWaitUntil(() -> settled(helper, net, craft[0], ASKED))
                .thenExecute(() -> {
                    helper.assertTrue(count(helper, net, Items.BAMBOO) == STOCK - BAMBOO_TAKEN,
                            "made as the planner has it, from the bamboo");
                    final OperationRecord given = optimized(net.mainframe()).getFirst();
                    helper.assertTrue(given.status() == OperationRecord.STATUS_FAILED
                                    && given.cause().key().equals(OptimizeOperation.WENT_WARM.key())
                                    && given.cause().arguments().equals(List.of("STARLING-01")),
                            "the search failed, and says why: " + given.cause());
                    helper.assertTrue(computer.queued() == 0, "and is off the computer's queue");
                })
                .thenSucceed();
    }

    /** A craft called off lets go of what it asked, on the computer too. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void craft_calledOffLetsGoOfItsSearch(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = sticksNetwork(helper);
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        final INetworkOperation[] craft = new INetworkOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> {
                    indexed(helper, net);
                    joined(helper, net.mainframe(), computer);
                })
                .thenExecute(() -> craft[0] = ask(net))
                .thenWaitUntil(() -> helper.assertTrue(computer.queued() == 1, "the search is the computer's"))
                .thenExecute(() -> helper.assertTrue(net.mainframe().cancelOperation(craft[0].operationId()),
                        "the craft is called off"))
                .thenWaitUntil(() -> helper.assertTrue(computer.queued() == 0
                                && optimized(net.mainframe()).stream().anyMatch(each ->
                                each.status() == OperationRecord.STATUS_DISCARDED),
                        "its search is let go of: " + optimized(net.mainframe())))
                .thenExecute(() -> helper.assertTrue(count(helper, net, Items.BAMBOO) == STOCK
                        && count(helper, net, Items.STICK) == 0, "and nothing is made"))
                .thenSucceed();
    }

    /** NextgreIQL sends the search first, and its plan is the one the quantum computer found. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void nextgre_weighsThePlanTheQuantumComputerFound(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = sticksNetwork(helper);
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    net.mainframe().installEngine(NEXTGRE);
                    net.mainframe().activateEngine(NEXTGRE);
                })
                .thenWaitUntil(() -> {
                    indexed(helper, net);
                    joined(helper, net.mainframe(), computer);
                })
                .thenExecute(() -> {
                    final MainframeBlockEntity.Started<IqlEngine.Outcome> asked = net.mainframe().capturingStarted(
                            () -> net.mainframe().networkOperations().query(IqlEngine.viewOf(
                                    new ServerCliComputer(net.cc(), helper.getLevel())), "CRAFT 8 stick", ROWS));
                    helper.assertTrue(asked.answer().ok(), "the craft is taken: " + asked.answer().message());
                    helper.assertTrue(asked.operations().size() == 1 && net.mainframe().findOperation(
                                    asked.operations().getFirst()).liveRecord().type() == OperationRecord.TYPE_CRAFT,
                            "the statement started the craft alone, the search being its planner's: "
                                    + asked.operations());
                    helper.assertTrue(asked.operations().getFirst().equals(net.mainframe().lastStartedBy("")),
                            "and @last names the craft");
                })
                .thenWaitUntil(() -> helper.assertTrue(live(net.mainframe()) == 1, "its search goes out first"))
                .thenWaitUntil(() -> helper.assertTrue(count(helper, net, Items.STICK) == ASKED, "the sticks made"))
                .thenExecute(() -> {
                    if (!(NetworkEngines.get(NEXTGRE) instanceof NextgreEngine engine)) {
                        throw new IllegalStateException("NextgreIQL is not registered");
                    }
                    final NextgrePlanView plan = engine.history(net.mainframe()).getFirst();
                    helper.assertTrue(plan.alternatives().stream().anyMatch(each ->
                                    GameText.resolve(each.description()).equals(
                                            "as STARLING-01 found it, among 5 alternatives")),
                            "the plan it found is weighed with the engine's own: " + plan.alternatives());
                    helper.assertTrue(planks(helper, net) == 4 * STOCK - PLANKS_TAKEN,
                            "and is the one run; planks left " + planks(helper, net));
                })
                .thenSucceed();
    }

    /** What is on several servers is a problem of its own: which of them to draw it from. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void craft_asksWhichServersToDrawFrom(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        final INetworkOperation[] craft = new INetworkOperation[1];
        helper.startSequence()
                .thenExecuteAfter(14, () -> {
                    net.cc().loadPattern(CraftFiles.oakPlanks());
                    for (int slot = 0; slot < SERVERS; slot++) {
                        if (slot > 0) {
                            TestWorldBuilder.mountDefaultServer(net.rack(), slot);
                        }
                        net.rack().getServerStorage(slot).insert(Items.OAK_LOG, ASKED);
                    }
                })
                .thenWaitUntil(() -> {
                    helper.assertTrue(count(helper, net, Items.OAK_LOG) == SERVERS * ASKED, "five servers of logs");
                    joined(helper, net.mainframe(), computer);
                })
                .thenExecute(() -> craft[0] = net.mainframe().submitCraftRequest(StorageKey.of(Items.OAK_PLANKS),
                        ASKED, false, "test", null))
                .thenWaitUntil(() -> helper.assertTrue(craft[0].isDone()
                        && count(helper, net, Items.OAK_PLANKS) == ASKED, "the planks made"))
                .thenExecute(() -> {
                    final List<OperationRecord> asked = optimized(net.mainframe());
                    helper.assertTrue(asked.size() == 1 && asked.getFirst().requested() == SERVERS
                                    && asked.getFirst().moves().getFirst().from().equals("bus-routes"),
                            "one problem, the five servers the logs are on; no recipe was to choose: " + asked);
                })
                .thenSucceed();
    }

    /** A long line is put in the order that leaves the shortest wait, the ones with the least to move first. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void schedule_runsTheWaitingOperationsShortestFirst(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        final ItemStackHandler end = new ItemStackHandler(LINE * LINE);
        helper.startSequence()
                .thenWaitUntil(() -> joined(helper, mainframe, computer))
                .thenExecute(() -> StorageNetworkFixture.rack(helper).getServerStorage(0)
                        .insert(Items.COBBLESTONE, STEP * LINE * LINE))
                .thenExecuteAfter(5, () -> {
                    // The longest first, so a line left as it came would run in the very opposite order.
                    for (int n = LINE; n > 0; n--) {
                        pull(helper, mainframe, end, n * STEP);
                    }
                })
                .thenWaitUntil(() -> helper.assertTrue(live(mainframe) == 1, "the line is sent to be ordered"))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.activeOperationRecords().isEmpty(), "all of it runs"))
                .thenExecute(() -> {
                    final List<OperationRecord> log = mainframe.recentOperations();
                    final OperationRecord order = optimized(mainframe).getLast();
                    helper.assertTrue(order.status() == OperationRecord.STATUS_COMPLETED && order.requested() > 5
                                    && order.moves().getFirst().from().equals(QuantumProblem.Kind.SCHEDULE.word()),
                            "ordered among those waiting: " + order);
                    /*
                     * The log has the newest on top. The longest left was on its way as the order came, so its place
                     * is by what it had left; the others had not moved.
                     */
                    final List<Long> after = log.subList(0, log.indexOf(order)).stream()
                            .filter(each -> each.type() == OperationRecord.TYPE_SELECT)
                            .map(OperationRecord::requested).toList().reversed();
                    final long longest = after.stream().mapToLong(Long::longValue).max().orElse(0L);
                    final List<Long> waited = after.stream().filter(each -> each != longest).toList();
                    helper.assertTrue(waited.size() > 3 && waited.getFirst() == STEP
                                    && waited.equals(waited.stream().sorted().toList()),
                            "the shortest first from then on: " + after);
                })
                .thenSucceed();
    }

    /* The standard crafting network with the five recipes and all they take. */
    private static TestWorldBuilder.CraftingNetwork sticksNetwork(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.runAfterDelay(14, () -> {
            helper.assertTrue(net.cc().loadPattern(sticks(Items.BAMBOO, 1)), "the bamboo's recipe loads");
            net.seed(Items.BAMBOO, STOCK);
            for (final Item plank : trees()) {
                helper.assertTrue(net.cc().loadPattern(sticks(plank, 4)), "the recipe of " + plank + " loads");
                net.seed(plank, STOCK);
            }
        });
        return net;
    }

    private static List<Item> trees() {
        return List.of(Items.OAK_PLANKS, Items.SPRUCE_PLANKS, Items.BIRCH_PLANKS, Items.JUNGLE_PLANKS);
    }

    private static CraftingPattern sticks(final Item of, final int made) {
        final List<ItemStack> grid = CraftFiles.emptyGrid();
        grid.set(0, new ItemStack(of));
        grid.set(3, new ItemStack(of));
        return new CraftingPattern(grid, new ItemStack(Items.STICK, made));
    }

    private static INetworkOperation ask(final TestWorldBuilder.CraftingNetwork net) {
        return net.mainframe().submitCraftRequest(STICKS, ASKED, false, "test", null);
    }

    private static void pull(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                             final ItemStackHandler end, final int amount) {
        final NetworkSelectOperation pull = mainframe.submitNetworkSelect(Items.COBBLESTONE, amount,
                StorageNetworkFixture.port(end), "test");
        helper.assertTrue(pull != null, amount + " asked for");
        pull.setPriority(OperationPriority.MEDIUM);
    }

    private static void indexed(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final Map<StorageKey, Long> known = net.mainframe().networkIndex().snapshot();
        helper.assertTrue(net.mainframe().networkPatterns().size() == 5 && planks(helper, net) == 4 * STOCK
                        && known.getOrDefault(StorageKey.of(Items.BAMBOO), 0L) == STOCK
                        && known.getOrDefault(StorageKey.of(Items.JUNGLE_PLANKS), 0L) == STOCK,
                "the five recipes and all they take are known");
    }

    private static void joined(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                               final QuantumComputerBlockEntity computer) {
        helper.assertTrue(computer.ready() && mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(computer.network())
                        && computer.hostname().equals("STARLING-01"),
                "the quantum computer is ready on the network; " + computer.shown());
    }

    private static void settled(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                final INetworkOperation craft, final int sticks) {
        helper.assertTrue(craft != null && craft.isDone() && count(helper, net, Items.STICK) == sticks,
                sticks + " sticks made; " + count(helper, net, Items.STICK) + "; in flight "
                        + net.mainframe().activeOperationRecords() + "; settled " + net.mainframe().recentOperations());
    }

    /* The OPTIMIZE Operations in flight. */
    private static long live(final MainframeBlockEntity mainframe) {
        return mainframe.activeOperationRecords().stream()
                .filter(each -> each.type() == OperationRecord.TYPE_OPTIMIZE).count();
    }

    /* Those settled, the latest first. */
    private static List<OperationRecord> optimized(final MainframeBlockEntity mainframe) {
        return mainframe.recentOperations().stream()
                .filter(each -> each.type() == OperationRecord.TYPE_OPTIMIZE).toList();
    }

    private static long count(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                              final Item item) {
        return net.storage(helper.getLevel()).count(StorageKey.of(item));
    }

    private static long planks(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        long all = 0L;
        for (final Item plank : trees()) {
            all += count(helper, net, plank);
        }
        return all;
    }
}
