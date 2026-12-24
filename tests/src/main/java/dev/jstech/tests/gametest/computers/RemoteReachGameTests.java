/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.os.helm.HelmPlan;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * How far one computer reaches into another over their network: a line typed into a remote shell whose far end went
 * away runs on no machine; a computer that lets nobody in is out of reach of ssh, Courier and Remote Control; its
 * firewall stops a remote shell and its shares; a share gives away its folder and nothing above it; and each server of
 * a rack is a computer of its own, whichever of them the rack's monitor shows, if any.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RemoteReachGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");
    private static final String FAR = "far";
    private static final String KEPT = "C:\\work\\keep.txt";
    private static final String WATCHER = String.join("\n",
            "using System.*; using System.Network.*; namespace Tests;",
            "class Watcher : IScript {",
            "    public void OnInit() {",
            "        Network.OnEvent(e => Console.PrintLine(\"event \" + e.Level + \" \" + e.Text));",
            "    }",
            "    public void OnTick() { }",
            "    public void OnDestroy() { }",
            "}");

    private RemoteReachGameTests() {
    }

    /**
     * A line typed into a session whose far computer has gone off was meant for that computer: the one the player sits
     * at drops it and says so, and takes the next line as its own.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void sshLine_isRunOnNoComputerWhenTheFarEndWentOff(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    final ServerCliComputer here = shell(helper, pair.local());
                    helper.assertTrue(here.makeDir("C:\\work").ok() && here.writeFile(KEPT, "mine").ok(),
                            "a file of this computer's own");
                    final ICliComputer.OpResult connected = here.sshConnect(FAR);
                    helper.assertTrue(connected.ok(), "ssh connects; said " + connected.message().english());
                    pair.far().togglePower();
                })
                .thenWaitUntil(() -> helper.assertFalse(pair.far().computerRunning(), "the far computer goes off"))
                .thenExecute(() -> {
                    final String line = "del " + KEPT;
                    helper.assertTrue(SshTerminal.targetOf(pair.local(), helper.getLevel(), line) == null,
                            "the session has no far end to send the line to");
                    final List<String> said = TestShell.shell(helper, pair.local(), line);
                    helper.assertTrue(TestShell.says(said, "was not run"), "the line is dropped; said " + said);
                    helper.assertTrue(shell(helper, pair.local()).readFile(KEPT).ok(),
                            "and this computer's file of that name is still there");
                    helper.assertTrue(pair.local().console().sshTarget() == null, "the session is over");
                    TestShell.shell(helper, pair.local(), line);
                    helper.assertFalse(shell(helper, pair.local()).readFile(KEPT).ok(),
                            "typed again it is this computer's line, and runs here");
                })
                .thenSucceed();
    }

    /** A computer told to let nobody in is out of reach of ssh, a playbook and Remote Control, until told otherwise. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void remoteOff_keepsOutSshCourierAndRemoteControl(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    final ServerCliComputer here = shell(helper, pair.local());
                    final ServerCliComputer there = shell(helper, pair.far());
                    helper.assertTrue(there.setConfig("remote", "off").ok(), "it is told to let nobody in");
                    final ICliComputer.OpResult refused = here.sshConnect(FAR);
                    helper.assertTrue(!refused.ok() && refused.message().english().contains("refused"),
                            "ssh is refused; said " + refused.message().english());
                    helper.assertFalse(here.remoteMachines().containsValue(pair.far()),
                            "Remote Control does not offer it; got " + here.remoteMachines().keySet());
                    final Courier.Run kept = play(helper, pair.local());
                    helper.assertTrue(kept.output().stream().anyMatch(line -> line.text().equals(
                            "unreachable: [" + FAR + "]")), "a playbook cannot reach it; got " + kept.output());
                    helper.assertFalse(there.readFile("shop.conf").ok(), "nor writes anything on it");

                    helper.assertTrue(there.setConfig("remote", "on").ok(), "and it lets them in again");
                    helper.assertTrue(here.remoteMachines().containsValue(pair.far()), "Remote Control offers it");
                    final Courier.Run run = play(helper, pair.local());
                    helper.assertTrue(there.readFile("shop.conf").ok(), "the playbook writes its file there; got "
                            + run.output());
                    helper.assertTrue(here.sshConnect(FAR).ok(), "and ssh connects");
                    there.setConfig("remote", "off");
                    helper.assertTrue(SshTerminal.targetOf(pair.local(), helper.getLevel(), "dir") == null,
                            "a session already open closes as soon as it lets nobody in");
                })
                .thenSucceed();
    }

    /** A computer's firewall stops a remote shell on port 22 and its shares on Frames' 445, each on its own. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void firewall_stopsTheRemoteShellAndTheShares(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    final ServerCliComputer here = shell(helper, pair.local());
                    share(helper, shell(helper, pair.far()), "hi");
                    helper.assertTrue(here.readFile("\\\\far\\pub\\note.txt").ok(), "open, the share is read");

                    final Firewall shut = Firewall.OPEN.withPolicy(Firewall.Direction.IN, Firewall.Action.BLOCK);
                    pair.far().console().setFirewall(shut);
                    final ICliComputer.OpResult stopped = here.sshConnect(FAR);
                    helper.assertTrue(!stopped.ok() && stopped.message().english().contains("timed out"),
                            "shut, nothing answers ssh; said " + stopped.message().english());
                    helper.assertFalse(here.readFile("\\\\far\\pub\\note.txt").ok(), "nor the share");
                    final ICliComputer.FsResult seen = here.listDisk("\\\\");
                    helper.assertTrue(seen.entries() == null || seen.entries().stream()
                            .noneMatch(entry -> entry.name().equals(FAR)), "and it is not among those that share");

                    pair.far().console().setFirewall(shut.with(-1, new Firewall.Rule("Shares",
                            Firewall.Direction.IN, PortProtocol.TCP, 445, Firewall.Action.ALLOW,
                            Firewall.Profile.ALL, true)));
                    helper.assertTrue(here.readFile("\\\\far\\pub\\note.txt").ok(), "a rule for 445 opens the share");
                    helper.assertFalse(here.sshConnect(FAR).ok(), "and not the remote shell");
                })
                .thenSucceed();
    }

    /** Steps up written in a share's path stop at the folder shared, and a file renamed over it is the far one. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void share_givesAwayItsFolderAndNothingAboveIt(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    final ServerCliComputer here = shell(helper, pair.local());
                    final ServerCliComputer there = shell(helper, pair.far());
                    share(helper, there, "hi");
                    helper.assertTrue(there.makeDir("C:\\secret").ok()
                            && there.writeFile("C:\\secret\\keys.txt", "key").ok(), "a folder beside the shared one");
                    helper.assertFalse(here.readFile("\\\\far\\pub\\..\\secret\\keys.txt").ok(),
                            "what is beside the shared folder is not read through it");
                    helper.assertTrue(here.writeFile("\\\\far\\pub\\..\\up.txt", "x").ok()
                            && there.readFile("C:\\pub\\up.txt").ok() && !there.readFile("C:\\up.txt").ok(),
                            "a file written a step up lands in the shared folder");

                    helper.assertTrue(here.writeFile("C:\\up.txt", "mine").ok(), "this computer has one of that name");
                    final ICliComputer.FsResult renamed = here.renamePath("\\\\far\\pub\\up.txt", "down.txt");
                    helper.assertTrue(renamed.ok(), "a file of the share is renamed; said "
                            + renamed.message().english());
                    helper.assertTrue(there.readFile("C:\\pub\\down.txt").ok()
                            && !there.readFile("C:\\pub\\up.txt").ok() && here.readFile("C:\\up.txt").ok(),
                            "on the computer that shares it, and not here");
                    helper.assertFalse(here.renamePath("\\\\far\\pub", "mine").ok(),
                            "the shared folder itself keeps its name");
                })
                .thenSucceed();
    }

    /**
     * Two servers in a rack whose monitor can show neither, having no KVM switch: both share their own folder, both
     * are nodes of a cluster, and a program waiting on the network hears it on both.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void rackServers_areEachAComputerWhateverTheMonitorShows(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = world.placeSeededRack(RACK, Direction.EAST);
        TestWorldBuilder.mountDefaultServer(rack, 1);
        helper.assertTrue(rack.unitHost(0).installOs(DEBIAN) && rack.unitHost(1).installOs(DEBIAN),
                "both servers take a system");
        final int[] started = new int[2];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(rack.unitHost(0).networkUuid())
                        && mainframe.networkUuid().equals(rack.unitHost(1).networkUuid())
                        && up(rack, 0) && up(rack, 1),
                        "both servers are up on the network"))
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer main = shell(helper, mainframe);
                    for (int row = 0; row < 2; row++) {
                        final int at = row;
                        final String name = "web-" + row;
                        rack.consoleOf(row).setChosenHostname(name);
                        // In its own shell, as a player starts one: the rack answers for that server meanwhile.
                        HostIndex.hostnameOf(helper.getLevel(), mainframe.networkUuid(), name).orElseThrow()
                                .inShell(helper.getLevel(), there -> {
                                    share(helper, there, name);
                                    started[at] = watch(helper, rack, at);
                                    return name;
                                });
                    }
                    for (int row = 0; row < 2; row++) {
                        final ICliComputer.FsResult read = main.readFile("\\\\web-" + row + "\\pub\\note.txt");
                        helper.assertTrue(read.ok() && ("web-" + row).equals(read.message().english()),
                                "each server's share holds its own file; got " + read.message().english());
                    }
                    act(helper, mainframe, Helmsman.Verb.INIT, "");
                    act(helper, mainframe, Helmsman.Verb.JOIN, "web-0");
                    act(helper, mainframe, Helmsman.Verb.JOIN, "web-1");
                    helper.assertTrue(Helmsman.act(helper.getLevel(), mainframe, Helmsman.Verb.CREATE, "shop",
                            "webshop", 3).ok(), "a deployment of three copies is made");
                    final Helmsman.View view = Helmsman.view(helper.getLevel(), mainframe);
                    helper.assertTrue(view.nodes().size() == 3
                            && view.nodes().stream().allMatch(Helmsman.NodeRow::ready), "every node answers; got "
                            + view.nodes());
                    helper.assertTrue(view.nodes().stream().filter(Helmsman.NodeRow::controlPlane)
                                    .allMatch(node -> node.name().equals(mainframe.hostname())),
                            "and the one that keeps the cluster is its control plane");
                    helper.assertFalse(Helmsman.act(helper.getLevel(), mainframe, Helmsman.Verb.REMOVE_NODE,
                            mainframe.hostname(), "", 0).ok(), "which stays in it");
                })
                // A server's programs run when the game's server has time for them, so what they do is waited for.
                .thenWaitUntil(() -> helper.assertTrue(rack.unitHost(0).programs().listensToNetwork()
                        && rack.unitHost(1).programs().listensToNetwork(), "both programs wait on the network"))
                .thenExecute(() -> NetworkEvents.record(helper.getLevel(), mainframe.networkUuid(),
                        EventLevel.WARN, mainframe.nodeUuid(), "UPS-1", Text.literal("on battery")))
                .thenWaitUntil(() -> {
                    for (int row = 0; row < 2; row++) {
                        final List<String> said =
                                rack.unitHost(row).programs().byId(started[row]).process().console();
                        helper.assertTrue(said.contains("event warn on battery"), "server " + row
                                + "'s program heard the network; got " + said);
                    }
                })
                .thenExecute(() -> rack.unitHost(1).setPowered(false))
                .thenWaitUntil(() -> helper.assertFalse(rack.unitHost(1).isRunning(), "a server goes off"))
                .thenExecute(() -> {
                    final Helmsman.View view = Helmsman.view(helper.getLevel(), mainframe);
                    helper.assertTrue(view.pods().stream().allMatch(HelmPlan.Pod::ready),
                            "its pod moves to another node; got " + view.pods());
                    helper.assertTrue(view.events().stream()
                            .anyMatch(event -> event.kind() == Helmsman.EventKind.DOWN), "the node is noted lost");
                    helper.assertTrue(view.events().stream()
                                    .noneMatch(event -> event.kind() == Helmsman.EventKind.READY),
                            "and no deployment ready again, having never been short; got " + view.events());
                })
                .thenSucceed();
    }

    /* Two computers on one network, a Mainframe at its head. */
    private static Pair pair(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        return new Pair(world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), FRAMES_XP),
                world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), FRAMES_XP));
    }

    private static ServerCliComputer shell(final GameTestHelper helper, final PersonalComputerBlockEntity on) {
        return new ServerCliComputer(on, helper.getLevel());
    }

    private static ServerCliComputer shell(final GameTestHelper helper, final MainframeBlockEntity on) {
        return new ServerCliComputer(on, helper.getLevel());
    }

    /* Shares C:\pub of the computer at {@code shell} for writing, with a note in it saying {@code note}. */
    private static void share(final GameTestHelper helper, final ServerCliComputer shell, final String note) {
        helper.assertTrue(shell.makeDir("C:\\pub").ok() && shell.writeFile("C:\\pub\\note.txt", note).ok(),
                "a folder with a note in it is made");
        final ICliComputer.OpResult shared = shell.setConfig("share", "C:\\pub write");
        helper.assertTrue(shared.ok(), "and shared; said " + shared.message().english());
    }

    /* Runs from {@code from} a playbook that writes shop.conf on the far computer. */
    private static Courier.Run play(final GameTestHelper helper, final PersonalComputerBlockEntity from) {
        final String playbook = String.join("\n", "- name: settings", "  hosts: web", "  tasks:",
                "    - name: write the settings", "      file: shop.conf", "      content: port=80");
        return Courier.run(helper.getLevel(), from, from, "site.yml", playbook, "machines", "[web]\n" + FAR);
    }

    private static boolean up(final ServerRackBlockEntity rack, final int row) {
        return rack.unitHost(row).isRunning() && rack.unitHost(row).nodeUuid() != null
                && rack.unitHost(row).programs() != null;
    }

    /* Starts the watcher on the server in {@code row}, and gives back its number there. */
    private static int watch(final GameTestHelper helper, final ServerRackBlockEntity rack, final int row) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Watcher.sgs", WATCHER)));
        helper.assertTrue(built.ok(), "the watcher compiles: " + String.join("\n", built.lines()));
        final MachinePrograms.Started started =
                rack.unitHost(row).programs().start("watcher.asm", built.assembly(), 1, rack);
        helper.assertTrue(started.ok(), "the watcher starts: " + started.message());
        return started.id();
    }

    private static void act(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                            final Helmsman.Verb verb, final String name) {
        final Helmsman.Result done = Helmsman.act(helper.getLevel(), mainframe, verb, name, "", 0);
        helper.assertTrue(done.ok(), verb + " " + name + ": " + GameText.resolve(done.message()));
    }

    /* The computer a test acts at, and another of its network. */
    private record Pair(PersonalComputerBlockEntity local, PersonalComputerBlockEntity far) {
    }
}
