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
import dev.jstech.computers.client.os.YourIqlWorkbenchApp;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The YourIQL Workbench as a player uses it: a script run beside what its words mean, a cell changed in the grid, the
 * server's own pages, and a schema drawn as a model that is changed and sent back to the server.
 */
public final class YourIqlClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 120;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 3);
    private static final BlockPos COMPUTER_CABLE = new BlockPos(4, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 3);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 3);
    private static final String WORKBENCH = "jsc:youriql_workbench";
    private static final String OPEN_ORDERS = """
            QUERY o.id, o.who, p.item, o.qty
            FROM quarry.orders o
              JOIN quarry.plan p ON p.item = o.item
            WHERE o.state = 'open'
            ORDER BY o.id;

            UPDATE quarry.plan SET wanted = 640 WHERE item = 'rail';
            """;
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_10");

    private YourIqlClientTests() {
    }

    /** A script's rows in the grid with what was run under them; then a cell changed where it stands. */
    @ClientTest(timeoutTicks = 3000)
    public static void workbench_runsAScriptAndChangesACell(final ClientTestContext ctx) {
        final AtomicReference<MainframeBlockEntity> mainframe = new AtomicReference<>();
        open(ctx, mainframe)
                .then(2, () -> {
                    workbench(ctx).branch("db/quarry");
                    workbench(ctx).branch("db/quarry/tables");
                    workbench(ctx).branch("db/quarry/t/plan");
                    workbench(ctx).typeStatement(OPEN_ORDERS);
                    ctx.clickDesktop(workbench(ctx).at("run"));
                })
                .thenWaitUntil(() -> !workbench(ctx).rows().isEmpty() && workbench(ctx).idle(), SCREEN_WAIT,
                        "the rows the script read")
                .then(0, () -> expect(ctx, workbench(ctx).lastWrong().isEmpty(), "both statements went; got "
                        + workbench(ctx).lastWrong()))
                .thenScreenshot(10, "workbench-query")
                .then(2, () -> {
                    workbench(ctx).typeStatement("QUERY * FROM quarry.plan ORDER BY wanted DESC;");
                    ctx.clickDesktop(workbench(ctx).at("run"));
                })
                .thenWaitUntil(() -> !workbench(ctx).rows().isEmpty() && workbench(ctx).rows().getFirst().size() == 3
                        && workbench(ctx).idle(), SCREEN_WAIT, "the plan's own rows")
                .then(4, () -> ctx.clickDesktop(workbench(ctx).at("rows.edit")))
                .then(4, () -> ctx.clickDesktop(workbench(ctx).at("cell.0.1")))
                .then(2, () -> {
                    "700".chars().forEach(letter -> ctx.mc().screen.charTyped((char) letter, 0));
                })
                .thenScreenshot(2, "workbench-cell")
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> workbench(ctx).rows().getFirst().get(1).equals("700"), SCREEN_WAIT,
                        "the cell to hold what was typed")
                .thenServer(2, level -> {
                    final Database quarry = quarry(mainframe.get(), level);
                    ctx.assertTrue(quarry.table("plan").rows().stream().anyMatch(row -> row.get(1).shown()
                            .equals("700")), "and the server's table with it; got " + quarry.table("plan").rows());
                })
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("rows.edit")))
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("page.status")))
                .thenScreenshot(10, "workbench-status")
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("page.users")))
                .thenScreenshot(4, "workbench-users")
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("page.dashboard")))
                .thenScreenshot(4, "workbench-dashboard")
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("page.export")))
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("export.quarry")))
                .thenScreenshot(4, "workbench-export")
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("top.home")))
                .thenScreenshot(4, "workbench-home")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** A schema drawn with its references, a table put on the drawing, and what is new made on the server. */
    @ClientTest(timeoutTicks = 3000)
    public static void workbench_drawsASchemaAndSendsItBack(final ClientTestContext ctx) {
        final AtomicReference<MainframeBlockEntity> mainframe = new AtomicReference<>();
        open(ctx, mainframe)
                .then(2, () -> workbench(ctx).draw("quarry"))
                .then(2, () -> {
                    final DataModel model = workbench(ctx).shownModel();
                    expect(ctx, model != null && model.table("orders") != null
                                    && model.table("orders").column("who").references().equals("people(who)"),
                            "the schema with what each table references");
                    place(model, "people", 12, 16, 0);
                    place(model, "orders", 146, 16, 1);
                    place(model, "plan", 148, 118, 2);
                    place(model, "trusted", 10, 126, 0);
                })
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("list.orders")))
                .thenScreenshot(4, "workbench-model")
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("tool.table")))
                .then(2, () -> ctx.clickDesktop(workbench(ctx).onDrawing(270, 20)))
                .then(2, () -> expect(ctx, workbench(ctx).shownModel().tables().size() == 5,
                        "a new table where the drawing was pressed"))
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("below.foreign_keys")))
                .thenScreenshot(4, "workbench-new-table")
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("forward")))
                .thenWaitUntil(() -> workbench(ctx).shownModel() == null && workbench(ctx).idle(), SCREEN_WAIT,
                        "the script to be written in the server's tab")
                .thenScreenshot(6, "workbench-script")
                .thenServer(SETTLE, level -> ctx.assertTrue(quarry(mainframe.get(), level).table("table5") == null,
                        "nothing of it runs until the player has read it"))
                .then(2, () -> ctx.clickDesktop(workbench(ctx).at("run")))
                .thenWaitUntilServer(level -> quarry(mainframe.get(), level).table("table5") != null, SCREEN_WAIT,
                        "the new table on the server", level -> quarry(mainframe.get(), level).tables().keySet()
                                .toString())
                .thenScreenshot(6, "workbench-forward")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    private static void place(final DataModel model, final String table, final int x, final int y, final int hue) {
        model.table(table).move(x, y);
        model.table(table).hue(hue);
    }

    private static Database quarry(final MainframeBlockEntity mainframe, final ServerLevel level) {
        return DatabaseStore.of(level.getServer()).on(mainframe.networkUuid().value()).stream()
                .filter(one -> one.name().equals("quarry")).findFirst().orElseThrow();
    }

    private static ClientTestContext open(final ClientTestContext ctx,
                                          final AtomicReference<MainframeBlockEntity> mainframe) {
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    world.setBlock(COMPUTER_CABLE, ComputingModule.ETHERNET_CABLE);
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, FRAMES_10);
                    pc.console().install(WORKBENCH);
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.mainframe().installEngine(NetworkEngines.PROPHET_YOURIQL.program());
                    net.mainframe().activateEngine(NetworkEngines.PROPHET_YOURIQL.program());
                    net.seed(Items.IRON_INGOT, 64);
                    mainframe.set(net.mainframe());
                })
                .thenWaitUntilServer(level -> mainframe.get().networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to have its network", level -> "none")
                .thenServer(SETTLE, level -> {
                    for (final String statement : List.of("CREATE DATABASE quarry", "CREATE DATABASE shop",
                            "CREATE TABLE quarry.people (who TEXT PRIMARY KEY, network TEXT, since INT)",
                            "CREATE TABLE quarry.plan (item ITEM PRIMARY KEY, wanted INT, made INT)",
                            "CREATE TABLE quarry.orders (id INT PRIMARY KEY, who TEXT NOT NULL REFERENCES people(who),"
                                    + " item ITEM REFERENCES plan(item), qty INT, state TEXT DEFAULT 'open')",
                            "CREATE TABLE quarry.trusted (who TEXT REFERENCES people(who), may_craft BOOL)",
                            "INSERT INTO quarry.people VALUES ('mira', 'MainNetwork', 121), ('kai', 'MainNetwork',"
                                    + " 122), ('rosa', 'Northgate', 124)",
                            "INSERT INTO quarry.plan VALUES ('rail', 512, 0), ('torch', 256, 0), ('lantern', 32, 0),"
                                    + " ('music_disc_pigstep', 1, 0)",
                            "INSERT INTO quarry.orders (id, who, item, qty) VALUES (41, 'mira', 'lantern', 32),"
                                    + " (42, 'kai', 'rail', 64), (44, 'rosa', 'music_disc_pigstep', 1),"
                                    + " (45, 'kai', 'torch', 128)")) {
                        run(mainframe.get(), level, statement);
                    }
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> {
                    ctx.mc().getToasts().clear();
                    DesktopScreen.requestOpen(WORKBENCH);
                })
                .thenWaitUntil(() -> workbench(ctx) != null && workbench(ctx).idle(), SCREEN_WAIT,
                        "the Workbench with the network's YourIQL");
    }

    private static void run(final MainframeBlockEntity mainframe, final ServerLevel level, final String statement) {
        final IqlEngine.Outcome outcome = mainframe.networkOperations().query(IqlEngine.viewOf(
                new ServerCliComputer(mainframe, level)), statement, 64);
        if (!outcome.ok()) {
            throw new IllegalStateException(statement + ": " + outcome.message());
        }
    }

    /* An assertion read when its step runs, so its words may say what the window shows then. */
    private static void expect(final ClientTestContext ctx, final boolean condition, final String message) {
        ctx.assertTrue(condition, message);
    }

    private static void leave(final ClientTestContext ctx) {
        for (int i = 0; i < 3 && ctx.mc().screen != null; i++) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    @Nullable
    private static YourIqlWorkbenchApp workbench(final ClientTestContext ctx) {
        return ctx.mc().screen instanceof DesktopScreen ? YourIqlWorkbenchApp.latest() : null;
    }
}
