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
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A saved view read as the table it gives: after a FROM, narrowed, sorted, joined and counted; one made in a database
 * found there; one that reads itself refused; and what a QUERY says of a state no Operation has, and of a disk's room.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SavedViewsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos RACK = new BlockPos(3, 2, 2);

    private SavedViewsGameTests() {
    }

    /** A view stands after FROM as a table does: its rows are kept, sorted, cut, joined and counted by the query. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void view_standsAfterFromAsATable(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    scores(helper, mainframe);
                    ok(helper, mainframe, "CREATE VIEW best AS QUERY player, MAX(points) AS most FROM scores.plays"
                            + " GROUP BY player");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY player, most FROM best WHERE most > 5"
                            + " ORDER BY most DESC LIMIT 1"), List.of(List.of("ana", "9")),
                            "the view's rows, kept, sorted and cut");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY COUNT(*) FROM best"),
                            List.of(List.of("3")), "a row a player");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY b.most FROM scores.plays p JOIN best b"
                            + " ON b.player = p.player WHERE p.points = 2"), List.of(List.of("9")),
                            "joined with a table");
                    ok(helper, mainframe, "CREATE VIEW stone AS QUERY items WHERE item = cobblestone");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY qty FROM stone WHERE qty > 0").size(), 0,
                            "one written in the short form is read too, and has no rows while there is no stone");
                })
                .thenSucceed();
    }

    /** One made as {@code scores.best} is that database's: found there by either name, and gone with it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void view_madeInADatabaseIsFoundThere(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    scores(helper, mainframe);
                    // Its statement names the database's own table alone, whichever database is in use.
                    ok(helper, mainframe, "CREATE VIEW scores.best AS QUERY MAX(points) AS most FROM plays");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY * FROM scores.best"),
                            List.of(List.of("9")), "by its whole name, with master in use");
                    ok(helper, mainframe, "USE scores");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY most FROM best"),
                            List.of(List.of("9")), "by its own, with its database in use");
                    helper.assertValueEqual(cells(helper, mainframe, "QUERY database, view FROM views"),
                            List.of(List.of("scores", "best")), "and listed under its database");
                    ok(helper, mainframe, "USE master");
                    ok(helper, mainframe, "DROP DATABASE scores");
                    helper.assertFalse(mainframe.iqlCatalog().contains(IqlDefinition.ObjectType.VIEW, "scores.best"),
                            "dropped with it");
                })
                .thenSucceed();
    }

    /** A view that reads itself, one that reads nothing and one nobody made are each refused, with the reason. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void view_thatGivesNoTableIsRefusedWithTheReason(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE VIEW ring AS QUERY * FROM ring");
                    refused(helper, mainframe, "QUERY * FROM ring", "recursion too deep");
                    ok(helper, mainframe, "CREATE VIEW maker AS CRAFT 1 stick");
                    refused(helper, mainframe, "QUERY * FROM maker", "reads no rows");
                    refused(helper, mainframe, "QUERY * FROM nowhere", "nowhere");
                    helper.assertTrue(mainframe.liveOperations().isEmpty(), "and none of them starts anything");
                })
                .thenSucceed();
    }

    /** A state no Operation has is told apart from no Operation in it, and both names of the column are read. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void operations_sayWhichStatesThereAre(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    refused(helper, mainframe, "QUERY operations WHERE status = active", "pending, running, waiting");
                    refused(helper, mainframe, "QUERY operations WHERE state = busy OR item = coal", "busy");
                    ok(helper, mainframe, "QUERY operations WHERE status = running");
                    ok(helper, mainframe, "QUERY operations WHERE state != failed");
                })
                .thenSucceed();
    }

    /** The disks table says the room a disk has left, which its system and files take of too. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void disks_countTheRoomTheSystemTakes(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenExecute(() -> {
                    final List<List<String>> disks = cells(helper, mainframe, "QUERY size, used, free FROM disks");
                    helper.assertValueEqual(disks.size(), 2, "the server's two drives");
                    long taken = 0L;
                    for (final List<String> disk : disks) {
                        taken += Long.parseLong(disk.get(0)) - Long.parseLong(disk.get(1))
                                - Long.parseLong(disk.get(2));
                    }
                    helper.assertTrue(taken > 0L, "the system's room is neither used by items nor free; " + disks);
                })
                .thenSucceed();
    }

    /* A database scores with a table of plays: ana's 2 and 9, bia's 7 and caio's 4. */
    private static void scores(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        ok(helper, mainframe, "CREATE DATABASE scores");
        ok(helper, mainframe, "CREATE TABLE scores.plays (player TEXT, points INT)");
        ok(helper, mainframe, "INSERT INTO scores.plays VALUES ('ana', 2), ('ana', 9), ('bia', 7), ('caio', 4)");
    }

    private static List<List<String>> cells(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                            final String statement) {
        final IqlEngine.Outcome read = run(helper, mainframe, statement);
        helper.assertTrue(read.ok(), statement + " reads; said " + read.message());
        return read.table().rows().stream().map(row -> row.stream().map(Text::english).toList()).toList();
    }

    private static void ok(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String statement) {
        final IqlEngine.Outcome outcome = run(helper, mainframe, statement);
        helper.assertTrue(outcome.ok(), statement + " runs; said " + outcome.message());
    }

    private static void refused(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                final String statement, final String why) {
        final IqlEngine.Outcome outcome = run(helper, mainframe, statement);
        helper.assertTrue(!outcome.ok() && outcome.message().contains(why),
                statement + " is refused saying \"" + why + "\"; said " + outcome.message());
    }

    private static IqlEngine.Outcome run(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }

    /* A running Mainframe, a cable and a rack with one server running Debian, which keeps a database's files. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST)
                .unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        return mainframe;
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        if (helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no rack at " + RACK);
    }
}
