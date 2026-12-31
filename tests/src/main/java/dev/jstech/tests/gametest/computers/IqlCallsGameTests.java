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
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.machine.IqlService;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.IWorldCall;
import dev.jstech.computers.vm.program.IWorldFunction;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A program speaking the network's own language, as a real computer answers it: a computer with no cable stops a
 * program that speaks it, a cabled one runs statements on its Mainframe with one engine kept for all of them, and a
 * computer in no world cannot be reached.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IqlCallsGameTests {

    private IqlCallsGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    /** Ticks for a cable to carry the network to the machines on it. */
    private static final int PROPAGATE = 10;
    private static final String TEXT = "string";
    private static final String NO_MAINFRAME = "this computer is not on a network with a Mainframe";

    /** Where a call says what it moved and how many rows it brought back; the test does not count them here. */
    private static final IWorldCall UNCOUNTED = bytes -> {
    };

    private static MemberId statement(final String name, final String... parameters) {
        return new MemberId("Iql", name, List.of(parameters));
    }

    /** Makes one of the calls the way a program's line does, straight to what the machine bound for it. */
    private static Object ask(final MachineServices host, final MemberId id, final Object... arguments) {
        final IWorldFunction bound = host.bind(id);
        if (bound == null) {
            throw new IllegalStateException(id.describe() + " is not answered by the machine");
        }
        return bound.call(UNCOUNTED, null, arguments, 1);
    }

    private static Values.ListValue listOf(final Object... values) {
        final Values.ListValue list = new Values.ListValue();
        list.items().addAll(List.of(values));
        return list;
    }

    /**
     * A running Mainframe, a rack whose server runs Debian (a database's files need a system to lie on) and a
     * router, with a computer cabled to them.
     */
    private static PersonalComputerBlockEntity cabled(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.placeSeededRack(new BlockPos(2, 2, 1)).unitHost(0)
                .installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        return world.placeRunningPersonalComputer(new BlockPos(5, 2, 2));
    }

    /** Iql.Connect opens a database of the network by a connection string; its statements run in that database. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void iql_connectRunsStatementsInItsDatabase(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = cabled(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + PROPAGATE, () -> {
                    final IqlService iql = pc.services().iql();
                    helper.assertTrue(iql.run("CREATE DATABASE shop").ok()
                            && iql.run("CREATE TABLE shop.prices (item ITEM, price REAL)").ok()
                            && iql.run("INSERT INTO shop.prices VALUES ('diamond', 8.5), ('coal', 0.1)").ok(),
                            "the database and its table are made");
                    if (!(helper.getBlockEntity(new BlockPos(1, 2, 2)) instanceof MainframeBlockEntity mainframe)) {
                        throw new IllegalStateException("no Mainframe at (1,2,2)");
                    }
                    final Object opened = ask(pc.services(), statement("Connect", TEXT),
                            "Server=" + mainframe.hostname() + ";Database=shop;User=clerk");
                    helper.assertTrue(opened instanceof Values.Obj connection
                                    && "shop".equals(connection.get("Database"))
                                    && "clerk".equals(connection.get("User")),
                            "the connection names its database and user");
                    final IWorldFunction query = pc.services().bind(new MemberId("IqlConnection", "Query",
                            List.of(TEXT)));
                    final Object rows = query.call(UNCOUNTED, opened, new Object[] {
                            "QUERY item, price FROM prices WHERE price > 1"}, 1);
                    helper.assertTrue(rows instanceof Values.ListValue list && list.items().size() == 1,
                            "its query runs in its own database; got " + rows);
                    try {
                        ask(pc.services(), statement("Connect", TEXT), "Server=nowhere;Database=shop");
                        helper.fail("a server that is not the network's Mainframe is refused");
                    } catch (final Halt refused) {
                        helper.assertTrue(refused.reason() == Halt.Reason.REFUSED || refused.reason()
                                == Halt.Reason.NO_NETWORK, "refused; got " + refused.reason());
                    }
                })
                .thenSucceed();
    }

    /**
     * Server=mainframe means the network's own Mainframe whatever its hostname, so a program written elsewhere connects
     * unchanged; a computer that truly goes by that name is found first, and the refusal says which name to write.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void iql_connectReadsMainframeAsTheNetworksOwn(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = cabled(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + PROPAGATE, () -> {
                    if (!(helper.getBlockEntity(new BlockPos(1, 2, 2)) instanceof MainframeBlockEntity mainframe)) {
                        throw new IllegalStateException("no Mainframe at (1,2,2)");
                    }
                    helper.assertTrue(mainframe.console().setChosenHostname("network-b"), "the Mainframe is renamed");
                    helper.assertTrue(ask(pc.services(), statement("Connect", TEXT), "Server=mainframe")
                            instanceof Values.Obj, "the word reaches the network's own Mainframe");
                    helper.assertTrue(ask(pc.services(), statement("Connect", TEXT), "Server=network-b")
                            instanceof Values.Obj, "and so does its hostname");
                    helper.assertTrue(pc.console().setChosenHostname("mainframe"), "the computer takes the word");
                    try {
                        ask(pc.services(), statement("Connect", TEXT), "Server=mainframe");
                        helper.fail("a computer truly named mainframe is the one the name means");
                    } catch (final Halt refused) {
                        helper.assertTrue(refused.getMessage().contains("which is network-b"),
                                "the refusal names the Mainframe; got " + refused.getMessage());
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void iql_stopsAProgramOnAComputerWithNoCable(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    try {
                        ask(pc.services(), statement("Run", TEXT), "QUERY items");
                        helper.fail("a statement stops a program on a machine with no Mainframe to run it");
                    } catch (final Halt halt) {
                        helper.assertTrue(halt.reason() == Halt.Reason.NO_NETWORK
                                        && NO_MAINFRAME.equals(halt.getMessage()),
                                "it says there is no Mainframe; got " + halt.getMessage());
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void iql_runsStatementsOnTheMainframeOfACabledComputer(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = cabled(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + PROPAGATE, () -> {
                    helper.assertTrue(pc.networkUuid() != null, "the computer joined the Mainframe's network");
                    final MachineServices host = pc.services();

                    helper.assertTrue(ask(host, statement("Query", TEXT), "QUERY items") instanceof Values.ListValue,
                            "a query comes back as the rows it read");
                    final Object bad = ask(host, statement("Run", TEXT), "garbage tokens");
                    helper.assertTrue(bad instanceof Values.Obj result && Boolean.FALSE.equals(result.get("Ok")),
                            "a statement the engine refuses is answered as refused");
                    try {
                        ask(host, statement("Query", TEXT), "garbage tokens");
                        helper.fail("a refused query stops the program");
                    } catch (final Halt halt) {
                        helper.assertTrue(halt.reason() == Halt.Reason.REFUSED, "as refused; got " + halt.reason());
                    }
                    try {
                        ask(host, statement("RunFile", TEXT), "missing.iql");
                        helper.fail("a file of statements that is not there stops the program");
                    } catch (final Halt halt) {
                        helper.assertTrue(halt.reason() == Halt.Reason.NO_OBJECT, "as missing; got " + halt.reason());
                    }
                    final IqlService iql = pc.services().iql();
                    helper.assertTrue(iql != null && iql.onNetwork() && iql.run("QUERY items").ok(),
                            "a statement goes through the network's door to the engine its Mainframe runs");
                })
                .thenSucceed();
    }

    /**
     * A program hands a procedure its values as a list, one or several, each arriving as the value it is; and what an
     * item's row says of its name is a string, as any other column of any other row.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void iql_execTakesAListOfValuesAndRowsHoldStrings(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = cabled(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    if (helper.getBlockEntity(new BlockPos(2, 2, 1)) instanceof ServerRackBlockEntity rack) {
                        rack.getServerStorage(0).insert(Items.COBBLESTONE, 64);
                    }
                })
                .thenExecuteAfter(PROPAGATE, () -> {
                    final IqlService iql = pc.services().iql();
                    helper.assertTrue(iql.run("CREATE DATABASE shop").ok()
                            && iql.run("CREATE TABLE shop.notes (what TEXT, n INT)").ok()
                            && iql.run("CREATE PROCEDURE note @what TEXT, @n INT = 1 AS "
                                    + "{ INSERT INTO shop.notes VALUES (@what, @n) }").ok(), "the procedure is made");
                    final Object two = ask(pc.services(), statement("Exec", TEXT, "List<string>"), "note",
                            listOf("it's done", "42"));
                    helper.assertTrue(two instanceof Values.Obj result && Boolean.TRUE.equals(result.get("Ok")),
                            "two values are taken; got "
                                    + (two instanceof Values.Obj said ? said.get("Message") : two));
                    final Object one = ask(pc.services(), statement("Exec", TEXT, "List<string>"), "note",
                            listOf("alone"));
                    helper.assertTrue(one instanceof Values.Obj result && Boolean.TRUE.equals(result.get("Ok")),
                            "and one, the other its default; got "
                                    + (one instanceof Values.Obj said ? said.get("Message") : one));
                    final Object kept = ask(pc.services(), statement("Query", TEXT),
                            "QUERY what, n FROM shop.notes ORDER BY n DESC");
                    helper.assertTrue(kept instanceof Values.ListValue rows && rows.items().size() == 2
                                    && rows.items().getFirst() instanceof Values.MapValue first
                                    && "it's done".equals(first.entries().get("what"))
                                    && "42".equals(String.valueOf(first.entries().get("n"))),
                            "each value arrived whole and in its place; got " + kept);

                    final Object items = ask(pc.services(), statement("Query", TEXT), "QUERY items");
                    helper.assertTrue(items instanceof Values.ListValue rows && !rows.items().isEmpty()
                                    && rows.items().getFirst() instanceof Values.MapValue first
                                    && "Cobblestone".equals(first.entries().get("name"))
                                    && first.entries().get("detail") instanceof String,
                            "an item's name is a string a program can hold; got " + items);
                })
                .thenSucceed();
    }

    /**
     * A file of statements run at the prompt is read the way the studio writes it: one statement a line, with
     * comments and blank lines left out. It used to be read as one statement, so any file of two failed.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void iql_runsEveryStatementOfAFileRunAtThePrompt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = cabled(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    if (helper.getBlockEntity(new BlockPos(2, 2, 1)) instanceof ServerRackBlockEntity rack) {
                        rack.getServerStorage(0).insert(Items.COBBLESTONE, 64);
                    }
                })
                .thenExecuteAfter(PROPAGATE, () -> {
                    DiskFilesystem.write(pc.systemDisk(), "hold.iql", FileType.IQL,
                            "-- keep some stone back\nLOCK 10 cobblestone\n\nUNLOCK cobblestone\n",
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final IqlService iql = pc.services().iql();
                    helper.assertTrue(iql != null, "the computer reaches its Mainframe's engine");
                    final ICliComputer.FsResult ran = iql.runFile("hold.iql");
                    helper.assertTrue(ran.ok(), "both statements run, the comment and the blank line left out; got "
                            + ran.message());

                    DiskFilesystem.write(pc.systemDisk(), "broken.iql", FileType.IQL,
                            "LOCK 10 cobblestone\nnot a statement\n", Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ICliComputer.FsResult refused = iql.runFile("broken.iql");
                    helper.assertTrue(!refused.ok() && refused.message().english().contains("not a statement"),
                            "a line that is not a statement is named; got " + refused.message());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void iql_cannotBeReachedFromAComputerInNoWorld(final GameTestHelper helper) {
        final PersonalComputerBlockEntity placed = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2));
        final PersonalComputerBlockEntity loose =
                new PersonalComputerBlockEntity(placed.getBlockPos(), placed.getBlockState());

        try {
            ask(loose.services(), statement("Run", TEXT), "QUERY items");
            helper.fail("a computer in no world cannot run a statement");
        } catch (final Halt halt) {
            helper.assertTrue("this machine cannot reach Iql".equals(halt.getMessage()),
                    "it says IQL cannot be reached; got " + halt.getMessage());
        }
        helper.succeed();
    }
}
