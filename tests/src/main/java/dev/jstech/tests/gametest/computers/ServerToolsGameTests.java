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
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.beacon.Beacon;
import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.helm.HelmPlan;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Linux servers' tools on a real machine in a real world: Harborer's containers holding their memory, stopped
 * past their limit and kept off a port already published; Helmsman's control plane running its pods on itself;
 * Courier writing a file where it differs and leaving it where it does not; and Beacon scraping the machine it runs on.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ServerToolsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");

    private ServerToolsGameTests() {
    }

    /** A running container holds its program's memory, up to its limit, under its own name; the engine its own. */
    @GameTest(template = ARENA)
    public static void harbor_aRunningContainerHoldsItsProgramsMemory(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        final Harbor.Result run = Harbor.run(pc, "shop", "webshop:2.1", 1_024, "8080:80", 0L);
        helper.assertTrue(run.ok(), "the container starts: " + GameText.resolve(run.message()));
        final RamLedger ledger = MachineMemory.ledgerOf(pc);
        helper.assertTrue(ledger.entries().stream().anyMatch(e -> e.name().equals(Harbor.SHIM + ":shop")
                && e.mb() == 180), "it holds its program's 180 MB: " + ledger.entries());
        helper.assertTrue(ledger.entries().stream().anyMatch(e -> e.name().equals(Harbor.ENGINE)),
                "and the engine holds its own");
        helper.assertTrue(Harbor.stop(pc, "shop", 20L).ok(), "it stops");
        helper.assertFalse(MachineMemory.ledgerOf(pc).entries().stream()
                .anyMatch(e -> e.name().equals(Harbor.SHIM + ":shop")), "and gives its memory back");
        helper.succeed();
    }

    /** A program that asks more than its container's limit is stopped at once, with the code a killed program has. */
    @GameTest(template = ARENA)
    public static void harbor_aProgramPastItsLimitStopsAtOnce(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        final Harbor.Result run = Harbor.run(pc, "index", "itemindex:5", 512, "", 0L);
        helper.assertFalse(run.ok(), "the index asks 1.2 GB of a 512 MB container");
        final Container index = Harbor.find(Harbor.containers(pc), "index");
        helper.assertTrue(index != null && !index.running() && index.exitCode() == Container.KILLED,
                "it is kept, stopped with 137: " + index);
        helper.succeed();
    }

    /** Two running containers cannot publish the same port of the machine. */
    @GameTest(template = ARENA)
    public static void harbor_aPortPublishedOnceIsNotPublishedTwice(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        helper.assertTrue(Harbor.run(pc, "shop", "webshop", 1_024, "8080:80", 0L).ok(), "the first shop starts");
        final Harbor.Result second = Harbor.run(pc, "shop2", "webshop", 1_024, "8080:80", 0L);
        helper.assertFalse(second.ok(), "a second on the same port does not: " + GameText.resolve(second.message()));
        helper.succeed();
    }

    /** A control plane alone in its cluster runs every copy a deployment asks on itself, and writes it down. */
    @GameTest(template = ARENA)
    public static void helmsman_aControlPlaneRunsItsPodsOnItself(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        helper.assertTrue(Helmsman.act(helper.getLevel(), pc, Helmsman.Verb.INIT, "", "", 0).ok(), "init");
        helper.assertTrue(Helmsman.act(helper.getLevel(), pc, Helmsman.Verb.CREATE, "shop", "webshop", 2).ok(),
                "a deployment of two copies is made");
        final Helmsman.View view = Helmsman.view(helper.getLevel(), pc);
        helper.assertTrue(view.nodes().size() == 1 && view.nodes().getFirst().controlPlane(),
                "one node, the control plane: " + view.nodes());
        final List<HelmPlan.Pod> pods = view.pods();
        helper.assertTrue(pods.size() == 2 && pods.stream().allMatch(HelmPlan.Pod::ready)
                && pods.stream().allMatch(p -> p.node().equals(pc.hostname())), "both run on it: " + pods);
        helper.assertTrue(view.events().stream().anyMatch(e -> e.words().contains("shop")),
                "and the deployment is in the events: " + view.events());
        helper.succeed();
    }

    /** Courier writes a file where its words differ, and leaves it the second time, when they are the same. */
    @GameTest(template = ARENA)
    public static void courier_writesAFileOnlyWhereItDiffers(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        final String playbook = String.join("\n", "- name: settings", "  hosts: web", "  tasks:",
                "    - name: write the settings", "      file: shop.conf", "      content: port=80");
        final String inventory = "[web]\n" + pc.hostname();
        final Courier.Run first = Courier.run(helper.getLevel(), pc, pc, "site.yml", playbook, "machines",
                inventory);
        helper.assertTrue(first.job().hosts().size() == 1 && first.job().hosts().getFirst().changed() == 1,
                "the first run changes the machine: " + first.output());
        helper.assertTrue("port=80".equals(GameText.resolve(new ServerCliComputer(pc, helper.getLevel())
                .readFile("shop.conf").message())), "and the file says what the play wrote");
        final Courier.Run second = Courier.run(helper.getLevel(), pc, pc, "site.yml", playbook, "machines",
                inventory);
        helper.assertTrue(second.job().hosts().getFirst().changed() == 0 && !second.job().failed(),
                "the second leaves it: " + second.output());
        helper.assertTrue(Courier.jobs(pc).size() == 2, "both jobs are kept for Courier Tower");
        helper.succeed();
    }

    /** A Serviceward package is named as its service is at the prompt or by its id, kept by the id, or refused. */
    @GameTest(template = ARENA)
    public static void serviceward_aPackageIsAServiceThatExists(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        final ServerCliComputer shell = new ServerCliComputer(pc, helper.getLevel());
        helper.assertTrue(shell.cluster("apply", List.of("prod", pc.hostname())).ok(), "the cluster is named");
        for (final String typed : List.of("loadbal", "jsc:load_balancer", "load_balancer")) {
            helper.assertTrue(shell.cluster("package", List.of(typed)).ok(), typed + " names the Load Balancer");
        }
        helper.assertFalse(shell.cluster("package", List.of("nosuch")).ok(), "a word that names no service does not");
        helper.assertTrue(pc.console().settings().clusterPackages().equals(List.of("jsc:load_balancer")),
                "one package, by its id; got " + pc.console().settings().clusterPackages());
        pc.console().install("jsc:load_balancer");
        helper.assertTrue(shell.clusterLines().stream().anyMatch(line -> line.contains("load_balancer")
                && line.contains("running")), "so it runs on the node that has it; got " + shell.clusterLines());
        helper.succeed();
    }

    /** Beacon scraping a network of one machine counts it up, and draws no alert for it. */
    @GameTest(template = ARENA)
    public static void beacon_countsTheMachineItRunsOn(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = linux(helper);
        final Beacon.Snapshot snapshot = Beacon.scrape(helper.getLevel(), pc, pc);
        helper.assertTrue(snapshot.total() >= 1 && snapshot.up() >= 1, "the machine is up: " + snapshot);
        helper.assertTrue(snapshot.alerts().stream().noneMatch(a -> a.machine().equals(pc.hostname())),
                "and fires no alert: " + snapshot.alerts());
        helper.succeed();
    }

    /** Each server of a rack is a machine of its own to Beacon: its watts are in the sum and its row has its heat. */
    @GameTest(template = ARENA)
    public static void beacon_countsTheWattsAndHeatOfEachServerOfARack(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = world.placeSeededRack(new BlockPos(2, 2, 1));
        TestWorldBuilder.mountDefaultServer(rack, 1);
        final List<String> names = List.of("alpha", "beta");
        for (int i = 0; i < names.size(); i++) {
            helper.assertTrue(rack.unitHost(i).installOs(DEBIAN), "Debian goes on the server " + i);
            rack.unitHost(i).console().setChosenHostname(names.get(i));
        }
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), DEBIAN);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final Beacon.Snapshot snapshot = Beacon.scrape(helper.getLevel(), pc, pc);
                    int servers = 0;
                    for (int i = 0; i < names.size(); i++) {
                        final String name = names.get(i);
                        final int watts = rack.unitHost(i).asItself(rack::lineWatts);
                        helper.assertTrue(watts > 0, name + " draws something");
                        servers += watts;
                        helper.assertTrue(snapshot.machines().stream().anyMatch(row -> row.name().equals(name)
                                        && row.up() && row.celsius() > 0
                                        && row.celsius() == rack.thermal().celsius()),
                                name + " is up, as hot as its rack; got " + snapshot.machines());
                    }
                    helper.assertValueEqual(snapshot.watts(), pc.lineWatts() + mainframe.lineWatts() + servers,
                            "the watts of every machine, the rack's two among them");
                })
                .thenSucceed();
    }

    private static PersonalComputerBlockEntity linux(final GameTestHelper helper) {
        return TestWorldBuilder.at(helper.getLevel(), helper.absolutePos(BlockPos.ZERO))
                .placeRunningPersonalComputer(WHERE, DEBIAN);
    }
}
