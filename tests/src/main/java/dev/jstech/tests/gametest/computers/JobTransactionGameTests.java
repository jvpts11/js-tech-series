/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A job that begins a transaction and never commits it: nobody is there to end it once the run is over, so what it
 * changed is undone, as a real server undoes what a session that ended left open.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class JobTransactionGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int ROWS = 64;
    private static final long STOCK = 1000L;
    private static final String JOB = "cleaner";
    /* How the databases know a job from a player. */
    private static final String ACTOR = "job:" + JOB;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");

    private JobTransactionGameTests() {
    }

    /** Whether the run is ended by hand or by the Automation Engine, the table is as it was before it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void job_leavesNoTransactionOpen(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.orders (item TEXT, qty INT)");
                    ok(helper, mainframe, "INSERT INTO shop.orders VALUES ('torch', 64)");
                    ok(helper, mainframe, "CREATE PROCEDURE clear AS { BEGIN TRANSACTION; DELETE FROM shop.orders; }");
                    IqlEngine.asJob(JOB, () -> query(mainframe, "EXEC clear"));
                    helper.assertTrue(RowRunner.inTransaction(mainframe.networkUuid(), ACTOR),
                            "the procedure leaves its transaction open");
                    IqlEngine.jobEnded(mainframe, JOB);
                    helper.assertFalse(RowRunner.inTransaction(mainframe.networkUuid(), ACTOR),
                            "it is closed as the run ends");
                    helper.assertValueEqual(orders(helper, mainframe), 1, "and what it deleted is back");
                    // The items first, which say it ran: no statement of items is taken inside a transaction.
                    ok(helper, mainframe, "CREATE PROCEDURE sweep AS { DROP 10 cobblestone; BEGIN TRANSACTION; "
                            + "DELETE FROM shop.orders; }");
                    mainframe.installAutomationEngine();
                    ok(helper, mainframe, "CREATE JOB " + JOB + " AS EXEC sweep EVERY 5t");
                })
                .thenWaitUntil(() -> helper.assertTrue(stock(helper, mainframe) < STOCK, "the job runs; left "
                        + stock(helper, mainframe)))
                .thenExecute(() -> {
                    helper.assertFalse(RowRunner.inTransaction(mainframe.networkUuid(), ACTOR),
                            "the job's own run leaves none open either");
                    helper.assertValueEqual(orders(helper, mainframe), 1, "and the table is whole");
                    ok(helper, mainframe, "DROP JOB " + JOB);
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    private static IqlEngine.Outcome query(final MainframeBlockEntity mainframe, final String statement) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            throw new IllegalStateException("the Mainframe is not in a server's world");
        }
        return mainframe.networkOperations().query(IqlEngine.viewOf(new ServerCliComputer(mainframe, level)),
                statement, ROWS);
    }

    private static void ok(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String statement) {
        final IqlEngine.Outcome outcome = query(mainframe, statement);
        helper.assertTrue(outcome.ok(), statement + " runs; said " + outcome.message());
    }

    private static int orders(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return DatabaseStore.of(helper.getLevel().getServer()).named(mainframe.networkUuid().value(), "shop")
                .table("orders").rowCount();
    }

    private static long stock(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(Items.COBBLESTONE);
    }

    /* A running Mainframe, a cable and a rack with one server running Debian. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        world.placeSeededRack(RACK, Direction.EAST).unitHost(0).installOs(DEBIAN);
        return mainframe;
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        if (helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no rack at " + RACK);
    }
}
