/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NextgreStudioApp;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.nextgre.NextgrePlanView;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestPlanner;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Nextgre Planner Studio as a player uses it: the network's databases in its tree, a query with its rows and its
 * chosen column drawn, a craft's plan drawn and then run, the boxes filling in with what each step took, two plans
 * side by side, a rule of the planner switched off, its statistics, another mod's among them, and the plans kept.
 */
public final class NextgreClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 120;
    private static final int WORK_WAIT = 600;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 3);
    private static final BlockPos COMPUTER_CABLE = new BlockPos(4, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 3);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 3);
    private static final String STUDIO = "jsc:nextgre_studio";
    private static final String CRAFT_RAILS = "CRAFT 32 rail";
    private static final String LACKS = """
            -- what the quarry still lacks
            QUERY p.item, p.wanted, i.qty, p.wanted - i.qty AS missing
            FROM quarry.plan p
              JOIN items i ON i.item = p.item
            WHERE i.qty < p.wanted
            ORDER BY missing DESC;
            """;
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_11");

    private NextgreClientTests() {
    }

    /** A query's rows with the last column of numbers drawn, over the network's databases in the tree. */
    @ClientTest(timeoutTicks = 3000)
    public static void studio_readsRowsBesideTheTree(final ClientTestContext ctx) {
        openStudio(ctx)
                .thenScreenshot(20, "nextgre-dashboardless")
                .then(2, () -> {
                    studio(ctx).branch("db/quarry");
                    studio(ctx).branch("db/quarry/t/plan");
                    studio(ctx).typeStatement(LACKS);
                    ctx.clickDesktop(studio(ctx).at("run"));
                })
                .thenWaitUntil(() -> !studio(ctx).rows().isEmpty(), SCREEN_WAIT, "the rows the query read")
                .then(0, () -> expect(ctx, studio(ctx).rows().size() == 3
                        && studio(ctx).rows().getFirst().getLast().startsWith("624"),
                        "what is lacking, the most first; got " + studio(ctx).rows()))
                .thenScreenshot(10, "nextgre-query")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("shown.history")))
                .thenScreenshot(4, "nextgre-ran")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("tab.0")))
                .thenScreenshot(10, "nextgre-dashboard")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** A plan explained, then run and measured; two plans side by side; the statistics, a rule, and the history. */
    @ClientTest(timeoutTicks = 3000)
    public static void studio_explainsRunsAndKeepsAPlan(final ClientTestContext ctx) {
        openStudio(ctx)
                .then(2, () -> {
                    studio(ctx).typeStatement(CRAFT_RAILS);
                    ctx.clickDesktop(studio(ctx).at("explain"));
                })
                .thenWaitUntil(() -> studio(ctx).plan() != null, SCREEN_WAIT, "the plan to come back in its own tab")
                .then(0, () -> expect(ctx, studio(ctx).plan().state() == NextgrePlanView.PLANNED
                                && studio(ctx).plan().nodes().getFirst().work().item().equals("minecraft:rail")
                                && studio(ctx).plan().nodes().getFirst().work().count() == 32,
                        "the craft at the top, planned and not run; got " + studio(ctx).plan().nodes()))
                .then(0, () -> expect(ctx, studio(ctx).plan().chosen() != null, "one plan is chosen"))
                .thenScreenshot(4, "nextgre-explain")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("tab.1")))
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("analyze")))
                .thenWaitUntil(() -> studio(ctx).plan() != null
                                && studio(ctx).plan().state() == NextgrePlanView.DONE
                                && studio(ctx).plan().nodes().getFirst().work().took() >= 0, WORK_WAIT,
                        "the craft to run and its plan to fill in")
                .thenScreenshot(4, "nextgre-analyze")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("plan.steps")))
                .thenScreenshot(4, "nextgre-steps")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("plan.two_plans")))
                .thenScreenshot(4, "nextgre-two")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("plan.statistics")))
                .then(2, () -> expect(ctx, studio(ctx).known().statistics().stream().anyMatch(row -> row.value()
                                .toString().contains(TestPlanner.STATISTIC_VALUE)),
                        "the statistics, another mod's among them; got " + studio(ctx).known().statistics()))
                .thenScreenshot(1, "nextgre-statistics")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("plan.rules")))
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("rule.nextgre:weigh_machines")))
                .thenWaitUntil(() -> studio(ctx).known().rules().stream().anyMatch(rule -> rule.id().equals(
                                "nextgre:weigh_machines") && !rule.on()), SCREEN_WAIT, "the rule to be switched off")
                .thenScreenshot(2, "nextgre-rules")
                .then(2, () -> ctx.clickDesktop(studio(ctx).at("plan.history")))
                .then(2, () -> expect(ctx, studio(ctx).known().history().size() >= 2,
                        "both plans are kept; got " + studio(ctx).known().history()))
                .thenScreenshot(1, "nextgre-history")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** A hint is marked on the box it changed. */
    @ClientTest(timeoutTicks = 2400)
    public static void studio_marksTheHintsWhereTheyChangedThePlan(final ClientTestContext ctx) {
        openStudio(ctx)
                .then(2, () -> {
                    studio(ctx).typeStatement(CRAFT_RAILS + " MAX PARALLEL 1");
                    ctx.key(GLFW.GLFW_KEY_F7);
                })
                .thenWaitUntil(() -> studio(ctx).plan() != null, SCREEN_WAIT, "the plan to come back")
                .then(0, () -> expect(ctx, studio(ctx).plan().nodes().getFirst().hints().contains("MAX PARALLEL 1"),
                        "the hint on the box it changed; got " + studio(ctx).plan().nodes()))
                .thenScreenshot(2, "nextgre-hint")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    private static ClientTestContext openStudio(final ClientTestContext ctx) {
        final AtomicReference<MainframeBlockEntity> mainframe = new AtomicReference<>();
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    world.setBlock(COMPUTER_CABLE, ComputingModule.ETHERNET_CABLE);
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, FRAMES_11);
                    pc.console().install(STUDIO);
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.mainframe().installEngine(NetworkEngines.NEXTGRE_IQL.program());
                    net.mainframe().activateEngine(NetworkEngines.NEXTGRE_IQL.program());
                    net.cc().loadPattern(CraftFiles.oakPlanks());
                    net.cc().loadPattern(made(Items.STICK, 4, Items.OAK_PLANKS, 0, 3));
                    net.cc().loadPattern(rails());
                    net.seed(Items.OAK_LOG, 8);
                    net.seed(Items.IRON_INGOT, 64);
                    net.seed(Items.TORCH, 211);
                    net.seed(Items.RAIL, 16);
                    net.seed(Items.LANTERN, 30);
                    mainframe.set(net.mainframe());
                })
                .thenWaitUntilServer(level -> mainframe.get().networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to have its network", level -> "none")
                .thenServer(SETTLE, level -> {
                    for (final String statement : List.of("CREATE DATABASE quarry", "CREATE DATABASE shop",
                            "CREATE TABLE quarry.plan (item ITEM PRIMARY KEY, wanted INT, made INT)",
                            "INSERT INTO quarry.plan VALUES ('rail', 640, 0)",
                            "INSERT INTO quarry.plan VALUES ('torch', 256, 0)",
                            "INSERT INTO quarry.plan VALUES ('lantern', 32, 0)",
                            "CREATE VIEW quarry.lacking AS QUERY item, wanted FROM quarry.plan WHERE made < wanted")) {
                        run(mainframe.get(), level, statement);
                    }
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(STUDIO))
                .thenWaitUntil(() -> studio(ctx) != null && studio(ctx).known() != null
                                && !studio(ctx).known().statistics().isEmpty(), SCREEN_WAIT,
                        "the studio with the network's NextgreIQL");
    }

    private static void run(final MainframeBlockEntity mainframe, final ServerLevel level, final String statement) {
        final IqlEngine.Outcome outcome = mainframe.networkOperations().query(IqlEngine.viewOf(
                new ServerCliComputer(mainframe, level)), statement, 64);
        if (!outcome.ok()) {
            throw new IllegalStateException(statement + ": " + outcome.message());
        }
    }

    private static CraftingPattern made(final Item result, final int count, final Item from, final int... places) {
        final List<ItemStack> grid = CraftFiles.emptyGrid();
        for (final int place : places) {
            grid.set(place, new ItemStack(from));
        }
        return new CraftingPattern(grid, new ItemStack(result, count));
    }

    private static CraftingPattern rails() {
        final List<ItemStack> grid = CraftFiles.emptyGrid();
        for (final int place : new int[] {0, 2, 3, 5, 6, 8}) {
            grid.set(place, new ItemStack(Items.IRON_INGOT));
        }
        grid.set(4, new ItemStack(Items.STICK));
        return new CraftingPattern(grid, new ItemStack(Items.RAIL, 16));
    }

    /* An assertion read when its step runs, so its words may say what the window shows then. */
    private static void expect(final ClientTestContext ctx, final boolean condition, final String message) {
        ctx.assertTrue(condition, message);
    }

    private static void leave(final ClientTestContext ctx) {
        ctx.key(GLFW.GLFW_KEY_ESCAPE);
        if (ctx.mc().screen != null) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
        if (ctx.mc().screen != null) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    @Nullable
    private static NextgreStudioApp studio(final ClientTestContext ctx) {
        if (!(ctx.mc().screen instanceof DesktopScreen desktop)) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(STUDIO);
        return window != null && window.app() instanceof NextgreStudioApp app ? app : null;
    }
}
