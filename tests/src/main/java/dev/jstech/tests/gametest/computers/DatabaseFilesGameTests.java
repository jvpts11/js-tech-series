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
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Where a database's files go on a network whose servers are not all alike: chosen for it, only on those with a
 * system, which alone keep files; and a server named that has none is refused by its name, with what it lacks.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DatabaseFilesGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int WITH_SYSTEM = 0;
    private static final int BLANK = 1;

    private DatabaseFilesGameTests() {
    }

    /** A storage server with no system beside one with Debian no longer refuses the whole database. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void createDatabase_passesOverAServerWithNoSystem(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack =
                TestWorldBuilder.forGameTest(helper).placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        rack.unitHost(WITH_SYSTEM).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        TestWorldBuilder.mountBareServer(rack, BLANK);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final UUID blank = HostIndex.hostnameOf(helper.getLevel(), mainframe.networkUuid(),
                            rack.hostnameOf(BLANK)).orElseThrow().node().value();
                    final IqlEngine.Outcome made = run(helper, mainframe, "CREATE DATABASE scores");
                    helper.assertTrue(made.ok(), "the database is made; said " + made.message());
                    helper.assertFalse(made.message().contains(rack.hostnameOf(BLANK)),
                            "naming only the server its files are on; said " + made.message());
                    final Database scores = DatabaseStore.of(helper.getLevel().getServer())
                            .named(mainframe.networkUuid().value(), "scores");
                    helper.assertTrue(scores != null && !scores.fileServers().isEmpty()
                            && !scores.fileServers().contains(blank), "its files lie where files are kept; on "
                            + (scores == null ? List.of() : scores.fileServers()));
                    final IqlEngine.Outcome named = run(helper, mainframe, "CREATE DATABASE other ON "
                            + rack.hostnameOf(BLANK));
                    helper.assertTrue(!named.ok() && named.message().contains(rack.hostnameOf(BLANK))
                            && named.message().contains("no system installed"),
                            "named, it is refused with what it lacks; said " + named.message());
                    helper.assertTrue(run(helper, mainframe, "DROP DATABASE scores").ok(), "and dropped again");
                })
                .thenSucceed();
    }

    private static IqlEngine.Outcome run(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }
}
