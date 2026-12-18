/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.internet.PortForward;
import dev.jstech.computers.internet.PortForwards;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.tests.testkit.computers.WanFixtures;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.faceRearTowardCable;

/**
 * Programs talking through ports (computers/docs/design/internet.md): a program listening on a port takes the
 * connection another computer's program asks for by the computer's hostname, the two send values both ways, and the
 * end of one program closes the connection at the other; a port nobody listens on refuses; a single message reaches
 * the program bound to its port with the address it came from; and two programs cannot take one port.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SigmaPortsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    /** Long enough for values to go to and fro across the federation's links. */
    private static final int ACROSS = 40;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    /** The namespaces a program brings in, on one line so its source keeps its line numbers. */
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Network.*; "
            + "namespace Tests; ";
    private static final String ECHO_SERVER = """
            class Echo : IScript {
                public void OnInit() {
                    Port.Listen(7000, c => {
                        Console.PrintLine("took " + c.Remote);
                        c.OnReceive(m => m.Connection.Send("echo " + m.Value));
                    });
                    Port.Bind(5000, d => Console.PrintLine("datagram " + d.Value + " from " + d.From));
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private SigmaPortsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void aConnection_carriesValuesBothWaysAndEndsWithItsProgram(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        final int[] server = new int[1];
        final int[] client = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(pair.computer().networkUuid() != null, "the computer is on the network");
                    server[0] = start(helper, pair.computer(), ECHO_SERVER);
                })
                .thenExecuteAfter(2, () -> client[0] = start(helper, pair.mainframe(), """
                        class Asker : IScript {
                            public void OnInit() {
                                Port.Connect("%s", 7000, c => {
                                    if (!c.Open) { Console.PrintLine("refused " + c.Error); return; }
                                    Console.PrintLine("open to " + c.Remote + " port " + c.RemotePort);
                                    c.OnReceive(m => Console.PrintLine("heard " + m.Value));
                                    c.OnClose(x => Console.PrintLine("closed " + x.Open));
                                    c.Send("hello");
                                });
                            }
                            public void OnTick() { }
                            public void OnDestroy() { }
                        }
                        """.formatted(pair.computer().hostname())))
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> asked = said(pair.mainframe(), client[0]);
                    final String address = MachineAddresses.of(helper.getLevel().getServer(), pair.computer())
                            .orElseThrow().ipv4().toString();
                    helper.assertTrue(asked.contains("open to " + address + " port 7000"),
                            "the connection opens to the computer's address; got " + asked + " / "
                                    + state(pair.mainframe(), client[0]) + " / server "
                                    + said(pair.computer(), server[0]) + " " + state(pair.computer(), server[0]));
                    helper.assertTrue(asked.contains("heard echo hello"),
                            "and the value sent comes back from the far program; got " + asked);
                    helper.assertTrue(said(pair.computer(), server[0]).stream().anyMatch(l -> l.startsWith("took ")),
                            "the listening program took it; got " + said(pair.computer(), server[0]));
                    pair.computer().programs().stop(server[0]);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(said(pair.mainframe(), client[0])
                                .contains("closed false"),
                        "the end of the far program closes the connection; got " + said(pair.mainframe(), client[0])))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void aPortNobodyListensOn_refusesTheConnection(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        final int[] client = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> client[0] = start(helper, pair.mainframe(), """
                        class Asker : IScript {
                            public void OnInit() {
                                Port.Connect("%s", 8080, c => Console.PrintLine("open " + c.Open + ": " + c.Error));
                                Port.Connect("nowhere-at-all", 8080, c => Console.PrintLine("named " + c.Error));
                            }
                            public void OnTick() { }
                            public void OnDestroy() { }
                        }
                        """.formatted(pair.computer().hostname())))
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> asked = said(pair.mainframe(), client[0]);
                    helper.assertTrue(asked.stream().anyMatch(l -> l.startsWith("open false: connection refused by ")),
                            "a port nobody listens on refuses; got " + asked);
                    helper.assertTrue(asked.contains("named no computer answers to nowhere-at-all"),
                            "a name nothing answers to is refused saying so; got " + asked);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void aSingleMessage_reachesTheProgramBoundToItsPort(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        final int[] server = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> server[0] = start(helper, pair.computer(), ECHO_SERVER))
                .thenExecuteAfter(2, () -> run(helper, pair.mainframe(), """
                        class Sender {
                            static void Main() {
                                Port.SendTo("%s", 5000, "ping");
                                Port.SendTo("%s", 5001, "lost");
                                try {
                                    Port.SendTo("nowhere-at-all", 5000, "never");
                                } catch (NetworkException failed) {
                                    Console.PrintLine("no such computer");
                                }
                            }
                        }
                        """.formatted(pair.computer().hostname(), pair.computer().hostname())))
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> heard = said(pair.computer(), server[0]);
                    final String from = MachineAddresses.of(helper.getLevel().getServer(), pair.mainframe())
                            .orElseThrow().ipv4().toString();
                    helper.assertTrue(heard.contains("datagram ping from " + from),
                            "the message arrives with the sender's address; got " + heard);
                    helper.assertTrue(heard.stream().noneMatch(l -> l.contains("lost")),
                            "one sent to a port nobody is bound to is lost; got " + heard);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void twoPrograms_cannotTakeOnePort(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    start(helper, pair.computer(), ECHO_SERVER);
                    helper.assertValueEqual(run(helper, pair.computer(), """
                            class Second {
                                static void Main() {
                                    try {
                                        Port.Listen(7000, c => { });
                                    } catch (IOException taken) {
                                        Console.PrintLine("taken: " + taken.Message);
                                    }
                                    Port.Listen(7001, c => { });
                                    Console.PrintLine("7001 is free");
                                }
                            }
                            """), List.of("taken: port 7000 is already open on this machine for another program",
                            "7001 is free"), "what the second program was told");
                })
                .thenSucceed();
    }

    /**
     * Across federated networks, over IPv4 a computer is reached only through its gateway's port forwarding, and each
     * end sees the other network's public address; over IPv6 it is reached straight, with no rule.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void anotherNetworksComputer_isReachedThroughARuleOverIpv4AndStraightOverIpv6(
            final GameTestHelper helper) {
        final MainframeBlockEntity near = WanFixtures.nearMainframe(helper);
        WanFixtures.nearGateway(helper);
        final MainframeBlockEntity far = WanFixtures.farMainframe(helper);
        final WanGatewayBlockEntity farGateway = WanFixtures.farGateway(helper);
        final CraftingComputerBlockEntity server = WanFixtures.farCraftingComputer(helper);
        WanFixtures.line(helper);
        final MinecraftServer game = helper.getLevel().getServer();
        final int[] programs = new int[4];
        final String[] publics = new String[2];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(near.networkUuid() != null && far.networkUuid() != null
                        && server.networkUuid() != null && WanFederation.of(helper.getLevel()).path(
                                near.networkUuid(), far.networkUuid(), helper.getLevel().getGameTime()).isPresent()
                        && Addresses.publicOf(game, near.networkUuid()).isPresent()
                        && Addresses.publicOf(game, far.networkUuid()).isPresent(), "federated, both addressed"))
                .thenExecute(() -> {
                    publics[0] = Addresses.publicOf(game, near.networkUuid()).orElseThrow().toString();
                    publics[1] = Addresses.publicOf(game, far.networkUuid()).orElseThrow().toString();
                    programs[0] = start(helper, server, ECHO_SERVER);
                })
                .thenExecuteAfter(2, () -> programs[1] = start(helper, near, asker(publics[1])))
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> asked = said(near, programs[1]);
                    helper.assertTrue(asked.stream().anyMatch(l -> l.startsWith("refused the network holding "
                                    + publics[1] + " does not let this one call its computers")),
                            "with no right to call, the far network's port refuses; got " + asked);
                    farGateway.setPortSettings(WanFixtures.FAR_PORT,
                            farGateway.portSettings(WanFixtures.FAR_PORT).with(WanRight.CALL, true));
                })
                // The far gateway publishes its port as it stands now on its next turn: the way then lets calls.
                .thenWaitUntil(() -> helper.assertTrue(WanFederation.of(helper.getLevel()).path(near.networkUuid(),
                        far.networkUuid(), helper.getLevel().getGameTime()).map(p -> p.allows(WanRight.CALL))
                        .orElse(false), "the way to the far network lets calls"))
                .thenExecute(() -> programs[1] = start(helper, near, asker(publics[1])))
                .thenExecuteAfter(ACROSS, () -> {
                    final List<String> asked = said(near, programs[1]);
                    helper.assertTrue(asked.stream().anyMatch(l -> l.startsWith("refused " + publics[1]
                                    + " forwards nothing on TCP 7000")),
                            "with the right but no rule the far gateway sends it nowhere; got " + asked);
                    PortForwards.put(game, far.networkUuid(), -1, new PortForward("Echo", 7000, PortProtocol.TCP,
                            server.hostname(), 7000, true));
                    programs[2] = start(helper, near, asker(publics[1]));
                })
                // A round trip across the federation crosses its links four times: open, taken, hello, echo.
                .thenExecuteAfter(ACROSS, () -> {
                    final List<String> asked = said(near, programs[2]);
                    helper.assertTrue(asked.contains("open to " + publics[1] + " port 7000")
                                    && asked.contains("heard echo hello"),
                            "through the rule it opens to the far network's address and answers; got " + asked);
                    helper.assertTrue(said(server, programs[0]).contains("took " + publics[0]),
                            "and the far program sees this network's address; got " + said(server, programs[0]));
                    PortForwards.remove(game, far.networkUuid(), 0);
                    final String ipv6 = MachineAddresses.of(game, server).orElseThrow().ipv6();
                    helper.assertTrue(!ipv6.isEmpty(), "the far computer has an IPv6 address");
                    programs[3] = start(helper, near, asker(ipv6));
                })
                .thenExecuteAfter(ACROSS, () -> {
                    final List<String> asked = said(near, programs[3]);
                    helper.assertTrue(asked.stream().anyMatch(l -> l.startsWith("open to ") && l.contains(":"))
                                    && asked.contains("heard echo hello"),
                            "over IPv6 it opens straight, with no rule; got " + asked);
                })
                .thenSucceed();
    }

    /**
     * The tools see the ports: netstat lists what a computer's programs listen on and the connection open to it, and nc
     * finds a port open or refused and sends a single message.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void netstatAndNc_seeThePortsAndTheConnections(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper)
                .placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final PersonalComputerBlockEntity asker = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(4, 2, 3), UBUNTU);
        faceRearTowardCable(helper, new BlockPos(4, 2, 3));
        final int[] programs = new int[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(server.networkUuid() != null && asker.networkUuid() != null,
                            "both computers are on the network");
                    programs[0] = start(helper, server, ECHO_SERVER);
                })
                .thenExecuteAfter(2, () -> programs[1] = start(helper, mainframe, asker(server.hostname())))
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt there = new TerminalAt(server, helper.getLevel());
                    final String listening = there.type("netstat -tlnp");
                    helper.assertTrue(listening.contains("0.0.0.0:7000") && listening.contains("LISTEN"),
                            "netstat -tlnp lists the port the program listens on; got " + listening);
                    helper.assertTrue(there.type("netstat -ulnp").contains("0.0.0.0:5000"),
                            "netstat -ulnp the one it is bound to");
                    final String open = there.type("netstat");
                    helper.assertTrue(open.contains(":7000") && open.contains("ESTABLISHED"),
                            "netstat the connection the Mainframe opened to it; got " + open);
                    final TerminalAt here = new TerminalAt(asker, helper.getLevel());
                    final String probed = here.type("nc -zv " + server.hostname() + " 7000");
                    helper.assertTrue(probed.contains("succeeded!"), "nc -z finds the port open; got " + probed);
                    final String refused = here.type("nc -zv " + server.hostname() + " 7001");
                    helper.assertTrue(refused.contains("Connection refused"),
                            "and a port nobody listens on refused; got " + refused);
                    here.type("nc -u " + server.hostname() + " 5000 hello there");
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(said(server, programs[0]).stream()
                                .anyMatch(l -> l.startsWith("datagram hello there from ")),
                        "nc -u sends the words as one message; got " + said(server, programs[0])))
                .thenSucceed();
    }

    // helpers

    /* A program that asks for a connection to port 7000 of {@code target}, says hello, and says what it heard. */
    private static String asker(final String target) {
        return """
                class Asker : IScript {
                    public void OnInit() {
                        Port.Connect("%s", 7000, c => {
                            if (!c.Open) { Console.PrintLine("refused " + c.Error); return; }
                            Console.PrintLine("open to " + c.Remote + " port " + c.RemotePort);
                            c.OnReceive(m => Console.PrintLine("heard " + m.Value));
                            c.Send("hello");
                        });
                    }
                    public void OnTick() { }
                    public void OnDestroy() { }
                }
                """.formatted(target);
    }

    /** A Mainframe and a computer on its network. */
    private record Pair(MainframeBlockEntity mainframe, PersonalComputerBlockEntity computer) {
    }

    private static Pair pair(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity computer = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2));
        return new Pair(mainframe, computer);
    }

    /* Starts {@code source} on {@code computer}, left running, and gives back its number. */
    private static int start(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                             final String source) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Script.sgs",
                PRELUDE + source)));
        helper.assertTrue(built.ok(), "the script compiles: " + String.join("\n", built.lines()));
        final MachinePrograms.Started started = computer.programs().start("script.asm", built.assembly(), 1,
                computer);
        helper.assertTrue(started.ok(), "the program starts: " + started.message());
        return started.id();
    }

    /* Runs {@code source} on {@code computer} to its end and gives back what it printed. */
    private static List<String> run(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                                    final String source) {
        final int id = start(helper, computer, source);
        computer.programs().tick(100000);
        return said(computer, id);
    }

    private static List<String> said(final AbstractComputerBlockEntity computer, final int program) {
        return computer.programs().byId(program).process().console();
    }

    /* How a program stands, and what it last said of itself, for a failure to show. */
    private static String state(final AbstractComputerBlockEntity computer, final int program) {
        return computer.programs().byId(program).process().state() + " "
                + computer.programs().byId(program).process().message().english();
    }
}
