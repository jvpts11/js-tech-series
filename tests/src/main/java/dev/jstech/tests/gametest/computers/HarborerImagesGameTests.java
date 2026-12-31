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
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Harborer running programs of a player's own (computers/docs/design/virtual-machines.md): an image built from a
 * Harborfile runs its program in a container, which answers on the port it publishes and on no other, writes only to
 * files of its own, and goes to another machine through the network's Mirror.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HarborerImagesGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    /* Ticks a container's program is given to run its first lines and listen, however busy the server is. */
    private static final int LISTENING = 30;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final String HARBORER = "jsc:harborer";
    private static final String FOLDER = "/home/shop";
    private static final String SHOP = """
            using System.*; using System.IO.*; using System.Collections.*; using System.Network.*;
            namespace Tests;
            class Shop : IScript {
                public void OnInit() {
                    File.Write("day.txt", "open");
                    HttpServer server = Http.Serve(80);
                    server.Get("/", Home);
                    Console.PrintLine("shop open");
                }
                static void Home(HttpRequest request) {
                    request.Respond(200, "the shop is " + File.Read("day.txt"));
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;
    private static final String HARBORFILE = """
            # the shop, in a container
            FROM sigma
            COPY Shop.asm .
            EXPOSE 80
            CMD Shop.asm
            """;

    private HarborerImagesGameTests() {
    }

    /** Two containers of one image listen on the same port of their own, each published on another of the machine's. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void ownImage_runsInContainersThatAnswerOnTheirPorts(final GameTestHelper helper) {
        final Network net = network(helper);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                // A machine coming up stops every container, so it is waited for.
                .thenWaitUntil(() -> helper.assertTrue(net.first().isRunning() && !net.first().needsPost()
                        && !net.first().booting(), "the machine is up"))
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net.first(), "harborer build -t shop:1.0 " + FOLDER, "Successfully tagged shop:1.0");
                    holds(helper, net.first(), "harborer images", "shop:1.0");
                    holds(helper, net.first(), "harborer run -d -p 9090:80 --name one shop:1.0", "Started one");
                    holds(helper, net.first(), "harborer run -d -p 9091:80 --name two shop:1.0", "Started two");
                    holds(helper, net.first(), "harborer run -d -p 9090:80 --name late shop:1.0",
                            "already allocated to one");
                })
                .thenIdle(LISTENING)
                .thenExecute(() -> {
                    final String host = net.first().hostname();
                    visit(helper, net.second(), 1, "http://" + host + ":9090/", pages);
                    visit(helper, net.second(), 2, "http://" + host + ":9091/", pages);
                    visit(helper, net.second(), 3, "http://" + host + "/", pages);
                    holds(helper, net.first(), "harborer logs one", "shop open");
                    holds(helper, net.first(), "netstat -a", "9090");
                    helper.assertFalse(net.first().services().files().exists("/home/shop/day.txt")
                            || net.first().services().files().exists("/day.txt"),
                            "what it wrote is in its container, not on the machine");
                })
                .thenWaitUntil(() -> helper.assertValueEqual(pages.size(), 3, "answers back"))
                .thenExecute(() -> {
                    helper.assertTrue(page(pages, 1).status() == 200
                            && page(pages, 1).body().contains("the shop is open"), "one answers: " + page(pages, 1));
                    helper.assertTrue(page(pages, 2).body().contains("the shop is open"), "two too: " + page(pages, 2));
                    helper.assertFalse(page(pages, 3).body().contains("the shop is open"),
                            "the port it opened in its container is not the machine's: " + page(pages, 3));
                    TestShell.shell(helper, net.first(), "harborer stop one");
                    final Container one = Harbor.find(Harbor.containers(net.first()), "one");
                    helper.assertTrue(one != null && !one.running() && one.exitCode() == 0, "stopped: " + one);
                    helper.assertFalse(net.first().programs().portTaken(9090, false, 0), "its port is free again: "
                            + net.first().programs().openPorts());
                    holds(helper, net.first(), "harborer logs one", "shop open");
                    holds(helper, net.first(), "harborer start one", "Started one");
                })
                .thenSucceed();
    }

    /** Pushed to the Mirror, an image is pulled by the first run of it on another machine. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void ownImage_goesThroughTheMirrorToAnotherMachine(final GameTestHelper helper) {
        final Network net = network(helper);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net.second(), "harborer run shop:1.0", "Unable to find image 'shop:1.0'");
                    TestShell.shell(helper, net.first(), "harborer build -t shop:1.0 " + FOLDER);
                    holds(helper, net.first(), "harborer push shop:1.0", "no Mirror Server of this network keeps");
                    helper.assertTrue(MirrorDisk.makePlayer(new ServerCliComputer(net.first(), helper.getLevel()),
                            MirrorRepositories.player("ours"), MirrorDisk.Release.OPEN), "the Mirror keeps a player's");
                    holds(helper, net.first(), "harborer push shop:1.0", "pushed to");
                    holds(helper, net.second(), "harborer run -d -P --name far shop:1.0", "Started far");
                    helper.assertValueEqual(Harbor.find(Harbor.containers(net.second()), "far").ports(), "80:80",
                            "-P publishes the port its Harborfile exposes");
                })
                .thenIdle(LISTENING)
                .thenExecute(() -> visit(helper, net.first(), 1, "http://" + net.second().hostname() + "/", pages))
                .thenWaitUntil(() -> helper.assertValueEqual(pages.size(), 1, "answers back"))
                .thenExecute(() -> helper.assertTrue(page(pages, 1).body().contains("the shop is open"),
                        "it answers there: " + page(pages, 1)))
                .thenSucceed();
    }

    /** The registry's own images answer on what they publish, from what the network has now. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void registryImages_answerOnTheirPorts(final GameTestHelper helper) {
        final Network net = network(helper);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net.first(), "harborer run -d -p 9090:80 --name shop webshop", "Started shop");
                    holds(helper, net.first(), "harborer run -d -p 9100:9090 --name eye beacon", "Started eye");
                    final String host = net.first().hostname();
                    visit(helper, net.second(), 1, "http://" + host + ":9090/", pages);
                    visit(helper, net.second(), 2, "http://" + host + ":9100/metrics", pages);
                    visit(helper, net.second(), 3, "http://" + host + ":9090/nothing", pages);
                })
                .thenWaitUntil(() -> helper.assertValueEqual(pages.size(), 3, "answers back"))
                .thenExecute(() -> {
                    helper.assertTrue(page(pages, 1).status() == 200 && page(pages, 1).body().contains("In stock"),
                            "the shop shows its stock: " + page(pages, 1));
                    helper.assertTrue(page(pages, 2).body().contains("up{machine=\"" + net.second().hostname()
                            + "\"} 1"), "Beacon counts the machines up: " + page(pages, 2));
                    helper.assertValueEqual(page(pages, 3).status(), 404, "a page it has not");
                })
                .thenSucceed();
    }

    /** What is wrong with a Harborfile, or a build that cannot be done, is said, and nothing is made. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void build_saysWhyItCannot(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2), UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.console().install(HARBORER);
                    holds(helper, pc, "harborer build -t shop:1.0 /home", "failed to read Harborfile");
                    holds(helper, pc, "harborer build /home", "requires a name");
                    pc.services().files().makeFolder(FOLDER);
                    write(helper, pc, "Harborfile", "FROM sigma\nCOPY Shop.asm .\nCMD Shop.asm\n");
                    holds(helper, pc, "harborer build -t shop:1.0 " + FOLDER, "COPY failed: Shop.asm");
                    holds(helper, pc, "harborer build -t webshop:9 " + FOLDER, "give yours another name");
                    write(helper, pc, "Harborfile", "FROM sigma\nCMD Shop.asm\n");
                    holds(helper, pc, "harborer build -t shop:1.0 " + FOLDER, "which no COPY brought");
                    helper.assertTrue(new ServerCliComputer(pc, helper.getLevel()).harborImages().isEmpty(),
                            "nothing was made");
                })
                .thenSucceed();
    }

    /* Two Linux computers on a Mainframe's network, the first with the shop's project and a Mirror, both Harborer. */
    private static Network network(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity first = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final PersonalComputerBlockEntity second = world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), UBUNTU);
        first.console().install(MirrorServers.PROGRAM.toString());
        first.console().install(HARBORER);
        second.console().install(HARBORER);
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Shop.sgs", SHOP)));
        helper.assertTrue(built.ok(), "the shop compiles: " + String.join("\n", built.lines()));
        first.services().files().makeFolder(FOLDER);
        write(helper, first, "Shop.asm", built.assembly());
        write(helper, first, "Harborfile", HARBORFILE);
        return new Network(mainframe, first, second);
    }

    private static void write(final GameTestHelper helper, final PersonalComputerBlockEntity pc, final String name,
                              final String text) {
        helper.assertTrue(pc.services().files().installFile(FOLDER + "/" + name, text).ok(), name + " is written");
    }

    private static void holds(final GameTestHelper helper, final PersonalComputerBlockEntity pc, final String line,
                              final String words) {
        final List<String> said = TestShell.shell(helper, pc, line);
        helper.assertTrue(TestShell.says(said, words), line + " says " + words + "; got " + said);
    }

    private static void visit(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                              final int window, final String url, final List<BrowsePayload> pages) {
        BrowsePayloads.visit(computer.services().http(), helper.getLevel().getServer(), new BrowsePayload.Fetch(
                Hosts.addressOf(computer), window, "GET", url, "", List.of(), true), pages::add);
    }

    private static BrowsePayload page(final List<BrowsePayload> pages, final int window) {
        return pages.stream().filter(one -> one.window() == window).findFirst().orElseThrow();
    }

    private record Network(MainframeBlockEntity mainframe, PersonalComputerBlockEntity first,
                           PersonalComputerBlockEntity second) {
    }
}
