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
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.HttpService;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * A browser's pages (computers/docs/design/internet.md): the computer the window runs on asks through its own
 * network, a redirect is followed to the page it points at, and when no page comes the window learns why by its kind
 * (no such name, nothing listening, a certificate it cannot trust) to draw its own page for it; once the player goes
 * on anyway, the page comes, not marked secure.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BrowserGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    /* Ticks a site's program is given to run its first lines and listen, however busy the server is. */
    private static final int LISTENING = 20;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Network.*; namespace Tests; ";
    private static final String SITE = """
            class Site : IScript {
                public void OnInit() {
                    HttpServer server = Http.Serve(8080);
                    server.Get("/", Home);
                    server.Get("/old", Moved);
                    HttpServer secure = Http.ServeSecure(8443);
                    secure.Get("/", Home);
                }
                static void Home(HttpRequest request) {
                    request.SetHeader("Content-Type", "text/html");
                    request.Respond(200, "<title>Overworld Supply</title><h1>Stock</h1>");
                }
                static void Moved(HttpRequest request) {
                    request.SetHeader("Location", "/");
                    request.Respond(302, "");
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private BrowserGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void visit_bringsThePageFollowsRedirectsAndNamesEachRefusal(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> start(helper, server, SITE))
                // The site listens once its program has run its first lines, on the program's own turns.
                .thenIdle(LISTENING)
                .thenExecute(() -> {
                    final String host = server.hostname();
                    visit(helper, mainframe, 1, "http://" + host + ":8080/", true, pages);
                    visit(helper, mainframe, 2, "http://" + host + ":8080/old", true, pages);
                    visit(helper, mainframe, 3, "http://nobody-here:8080/", true, pages);
                    visit(helper, mainframe, 4, "http://" + host + ":9999/", true, pages);
                    visit(helper, mainframe, 5, "https://" + host + ":8443/", true, pages);
                    visit(helper, mainframe, 6, "https://" + host + ":8443/", false, pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 6,
                        "every visit comes back, a page or why not; got " + pages.size()))
                .thenExecute(() -> {
                    final BrowsePayload home = byWindow(pages, 1);
                    helper.assertTrue(home.status() == 200 && home.body().contains("<h1>Stock</h1>"),
                            "the page comes with its status and its HTML; got " + home);
                    final BrowsePayload moved = byWindow(pages, 2);
                    helper.assertTrue(moved.status() == 200 && moved.url().endsWith(":8080/"),
                            "a redirect is followed to the page it points at; got " + moved.url());
                    helper.assertTrue(HttpRefusal.NO_HOST.serializedName().equals(byWindow(pages, 3).refusal()),
                            "a name nobody answers to is told as such; got " + byWindow(pages, 3).refusal());
                    helper.assertTrue(HttpRefusal.REFUSED.serializedName().equals(byWindow(pages, 4).refusal()),
                            "a port nothing serves is refused; got " + byWindow(pages, 4).refusal());
                    helper.assertTrue(byWindow(pages, 5).refusal().startsWith("cert_"),
                            "a certificate the computer cannot trust stops the page; got " + byWindow(pages, 5));
                    final BrowsePayload anyway = byWindow(pages, 6);
                    helper.assertTrue(anyway.status() == 200 && !anyway.secure(),
                            "gone on anyway, the page comes and is not secure; got " + anyway);
                })
                .thenSucceed();
    }

    /*
     * A portable's browser asks as a device of the network with no programs, from an address the Mainframe leases it:
     * the page comes, a certificate it cannot trust stops it, and a device on no network is told so at once.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void visitFromADevice_asksThroughItsNetworkAndKnowsWhenItHasNone(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> start(helper, server, SITE))
                .thenIdle(LISTENING)
                .thenExecute(() -> {
                    final NetworkHosts.Host phone = new NetworkHosts.Host(mainframe, 0,
                            new NodeUuid(UUID.randomUUID()), "", "qphone-test", null, null, 0, true, null);
                    final IHttpRequester device = HttpService.forDevice(helper.getLevel(), mainframe.networkUuid(),
                            phone);
                    final String host = server.hostname();
                    deviceVisit(helper, device, 1, "http://" + host + ":8080/", pages);
                    deviceVisit(helper, device, 2, "https://" + host + ":8443/", pages);
                    deviceVisit(helper, null, 3, "http://" + host + ":8080/", pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 3,
                        "every visit from the device comes back; got " + pages.size()))
                .thenExecute(() -> {
                    final BrowsePayload home = byWindow(pages, 1);
                    helper.assertTrue(home.status() == 200 && home.body().contains("<title>Overworld Supply</title>"),
                            "the device's page comes through its network; got " + home);
                    helper.assertTrue(byWindow(pages, 2).refusal().startsWith("cert_"),
                            "the device trusts no certificate it cannot check; got " + byWindow(pages, 2));
                    helper.assertTrue(HttpRefusal.NO_NETWORK.serializedName().equals(byWindow(pages, 3).refusal()),
                            "a device on no network is told so; got " + byWindow(pages, 3).refusal());
                })
                .thenSucceed();
    }

    /* Asks for the page as a device's browser asks, the answer added when it comes. */
    private static void deviceVisit(final GameTestHelper helper, @Nullable final IHttpRequester device,
                                    final int window, final String url, final List<BrowsePayload> pages) {
        final BrowsePayload.Fetch fetch = new BrowsePayload.Fetch(IHostAddress.NOWHERE, window, "GET", url, "",
                List.of(), true);
        BrowsePayloads.visit(device, helper.getLevel().getServer(), fetch, pages::add);
    }

    /* Asks for the page as the window {@code window} asks, the answer added when it comes. */
    private static void visit(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                              final int window, final String url, final boolean verify,
                              final List<BrowsePayload> pages) {
        final BrowsePayload.Fetch fetch = new BrowsePayload.Fetch(Hosts.addressOf(computer), window, "GET", url, "",
                List.of(), verify);
        BrowsePayloads.visit(computer.services().http(), helper.getLevel().getServer(), fetch, pages::add);
    }

    private static BrowsePayload byWindow(final List<BrowsePayload> pages, final int window) {
        return pages.stream().filter(p -> p.window() == window).findFirst().orElseThrow();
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
}
