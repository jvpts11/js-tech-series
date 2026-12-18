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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Every system's firewall decides who reaches its programs (computers/docs/design/internet.md): nftables with a policy
 * that drops lets in only the ports a rule accepts, the Frames Firewall's block rule set with netsh stops a port, and
 * pf's rules loaded from /etc/pf.conf are what pfctl shows and what passes; the firewall comes back with its system.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FirewallGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");
    private static final ResourceLocation OPENBSD = ResourceLocation.fromNamespaceAndPath("jsc", "openbsd");
    private static final ResourceLocation NETBSD = ResourceLocation.fromNamespaceAndPath("jsc", "netbsd");
    /** The namespaces a program brings in, on one line so its source keeps its line numbers. */
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Network.*; "
            + "namespace Tests; ";
    private static final String SERVER = """
            class Server : IScript {
                public void OnInit() {
                    Port.Listen(7000, c => Console.PrintLine("took " + c.Remote));
                    Port.Listen(7001, c => Console.PrintLine("took on 7001"));
                    Port.Bind(5000, d => Console.PrintLine("datagram " + d.Value));
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private FirewallGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void nftables_withAPolicyThatDropsLetsInOnlyWhatARuleAccepts(final GameTestHelper helper) {
        final Rig rig = rig(helper, UBUNTU);
        final int[] programs = new int[3];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    programs[0] = serve(helper, rig.server());
                    final TerminalAt term = new TerminalAt(rig.server(), helper.getLevel());
                    term.type("nft chain inet filter input { policy drop ; }");
                    term.type("nft add rule inet filter input tcp dport 7000 accept");
                    final String listed = term.type("nft list ruleset");
                    helper.assertTrue(listed.contains("policy drop;") && listed.contains("tcp dport 7000 accept"),
                            "nft lists the ruleset it was given; got " + listed);
                    programs[1] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7000));
                    programs[2] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7001));
                    run(helper, rig.mainframe(), sender(rig.server().hostname()));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(said(rig.mainframe(), programs[1]).stream().anyMatch(l -> l.startsWith("open")),
                            "the port a rule accepts is reached; got " + said(rig.mainframe(), programs[1]));
                    helper.assertTrue(said(rig.mainframe(), programs[2]).stream().anyMatch(l -> l.contains(
                            "timed out")), "one the policy drops times out; got " + said(rig.mainframe(), programs[2]));
                    helper.assertTrue(said(rig.server(), programs[0]).stream().noneMatch(l -> l.startsWith(
                            "datagram")), "and a single message to it is lost; got " + said(rig.server(), programs[0]));
                    new TerminalAt(rig.server(), helper.getLevel())
                            .type("nft add rule inet filter input udp dport 5000 accept");
                    run(helper, rig.mainframe(), sender(rig.server().hostname()));
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(said(rig.server(), programs[0]).contains(
                                "datagram ping"),
                        "accepted too, it arrives; got " + said(rig.server(), programs[0])))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void framesFirewall_blockRuleSetWithNetshStopsThePort(final GameTestHelper helper) {
        final Rig rig = rig(helper, FRAMES_10);
        final int[] programs = new int[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    serve(helper, rig.server());
                    final TerminalAt term = new TerminalAt(rig.server(), helper.getLevel());
                    final String added = term.type("netsh advfirewall firewall add rule name=\"Stock API\" dir=in "
                            + "action=block protocol=TCP localport=7001");
                    helper.assertTrue(added.contains("Ok."), "netsh adds the rule; got " + added);
                    final String shown = term.type("netsh advfirewall firewall show rule name=\"Stock API\"");
                    helper.assertTrue(shown.contains("Stock API") && shown.contains("Block"),
                            "and shows it; got " + shown);
                    programs[0] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7000));
                    programs[1] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7001));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(said(rig.mainframe(), programs[0]).stream().anyMatch(l -> l.startsWith("open")),
                            "the other port is reached; got " + said(rig.mainframe(), programs[0]));
                    helper.assertTrue(said(rig.mainframe(), programs[1]).stream().anyMatch(l -> l.contains(
                            "timed out")), "the blocked one is not; got " + said(rig.mainframe(), programs[1]));
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void pf_loadsTheRulesOfItsFileAndShowsThem(final GameTestHelper helper) {
        final Rig rig = rig(helper, OPENBSD);
        final int[] programs = new int[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    serve(helper, rig.server());
                    final ServerCliComputer cli = new ServerCliComputer(rig.server(), helper.getLevel());
                    cli.writeFile("/etc/pf.conf", "block in all\npass out all\npass in proto tcp to port 7000\n");
                    final TerminalAt term = new TerminalAt(rig.server(), helper.getLevel());
                    final String loaded = term.type("pfctl -f /etc/pf.conf");
                    final String rules = term.type("pfctl -sr");
                    helper.assertTrue(rules.contains("block drop in all") && rules.contains("port = 7000"),
                            "pfctl -sr shows the rules loaded; got " + rules.replace('\n', '|') + " (loading said '"
                                    + loaded.replace('\n', '|') + "')");
                    programs[0] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7000));
                    programs[1] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7001));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(said(rig.mainframe(), programs[0]).stream().anyMatch(l -> l.startsWith("open")),
                            "the port passed is reached; got " + said(rig.mainframe(), programs[0]));
                    helper.assertTrue(said(rig.mainframe(), programs[1]).stream().anyMatch(l -> l.contains(
                            "timed out")), "the rest is blocked; got " + said(rig.mainframe(), programs[1]));
                })
                .thenSucceed();
    }

    /** NetBSD's IPFilter: ipf -E turns it on, ipf -f loads a rules file, ipfstat -io shows them, ipf -D turns off. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void ipf_loadsTheRulesOfItsFileAndIpfstatShowsThem(final GameTestHelper helper) {
        final Rig rig = rig(helper, NETBSD);
        final int[] programs = new int[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    serve(helper, rig.server());
                    final ServerCliComputer cli = new ServerCliComputer(rig.server(), helper.getLevel());
                    cli.writeFile("/etc/ipf.conf", "block in all\npass out all\npass in proto tcp to port 7000\n");
                    final TerminalAt term = new TerminalAt(rig.server(), helper.getLevel());
                    term.type("ipf -E");
                    final String loaded = term.type("ipf -Fa -f /etc/ipf.conf");
                    final String rules = term.type("ipfstat -io");
                    helper.assertTrue(rules.contains("block") && rules.contains("7000"),
                            "ipfstat -io shows the rules loaded; got " + rules.replace('\n', '|') + " (loading said '"
                                    + loaded.replace('\n', '|') + "')");
                    programs[0] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7000));
                    programs[1] = start(helper, rig.mainframe(), asker(rig.server().hostname(), 7001));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(said(rig.mainframe(), programs[0]).stream().anyMatch(l -> l.startsWith("open")),
                            "the port passed is reached; got " + said(rig.mainframe(), programs[0]));
                    helper.assertTrue(said(rig.mainframe(), programs[1]).stream().anyMatch(l -> l.contains(
                            "timed out")), "the rest is blocked; got " + said(rig.mainframe(), programs[1]));
                    final TerminalAt term = new TerminalAt(rig.server(), helper.getLevel());
                    term.type("ipf -D");
                    final String off = term.type("ipfstat -io");
                    helper.assertTrue(off.contains("ipf: IP Filter: disabled"), "turned off, it says so; got " + off);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void firewall_comesBackWithItsSystem(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2), UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    final Firewall set = new Firewall(true, Firewall.Action.BLOCK, Firewall.Action.ALLOW, List.of(
                            new Firewall.Rule("Shop site", Firewall.Direction.IN, PortProtocol.TCP, 80,
                                    Firewall.Action.ALLOW, Firewall.Profile.ALL, true)));
                    pc.console().setFirewall(set);
                    final CompoundTag saved = new CompoundTag();
                    pc.console().save(saved);
                    pc.console().clear();
                    helper.assertValueEqual(pc.console().firewall(), Firewall.OPEN, "cleared, it is open again");
                    pc.console().load(saved);
                    helper.assertValueEqual(pc.console().firewall(), set, "and read back, as it was set");
                })
                .thenSucceed();
    }

    // helpers

    /** A Mainframe and a computer of {@code os} on its network. */
    private record Rig(MainframeBlockEntity mainframe, PersonalComputerBlockEntity server) {
    }

    private static Rig rig(final GameTestHelper helper, final ResourceLocation os) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        return new Rig(mainframe, world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), os));
    }

    /* A program that asks for a connection to {@code port} of {@code target} and says what came of it. */
    private static String asker(final String target, final int port) {
        return """
                class Asker : IScript {
                    public void OnInit() {
                        Port.Connect("%s", %d, c => Console.PrintLine(c.Open ? "open" : "refused " + c.Error));
                    }
                    public void OnTick() { }
                    public void OnDestroy() { }
                }
                """.formatted(target, port);
    }

    /* A program that sends one message to port 5000 of {@code target}. */
    private static String sender(final String target) {
        return """
                class Sender {
                    static void Main() {
                        Port.SendTo("%s", 5000, "ping");
                    }
                }
                """.formatted(target);
    }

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

    private static void run(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                            final String source) {
        start(helper, computer, source);
        computer.programs().tick(100000);
    }

    /*
     * Starts the server's program and runs its start at once, so its ports are open before anything connects: a
     * connection that arrived first would be refused for nobody listening, whatever the firewall says.
     */
    private static int serve(final GameTestHelper helper, final AbstractComputerBlockEntity server) {
        final int id = start(helper, server, SERVER);
        server.programs().tick(100000);
        helper.assertTrue(server.programs().openPorts().size() == 3,
                "the server listens on 7000 and 7001 and is bound to 5000; open " + server.programs().openPorts());
        return id;
    }

    private static List<String> said(final AbstractComputerBlockEntity computer, final int program) {
        return computer.programs().byId(program).process().console();
    }
}
