/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.web.WebLook;
import dev.jstech.computers.machine.BlazarLanguage;
import dev.jstech.computers.machine.BlazarSites;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.machine.SiteInstaller;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.operation.payload.network.BrowsePicturePayload;
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.blazar.BlazarRuntime;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.computers.sigma.blazar.SiteWeight;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A Blazar site (computers/docs/design/internet.md): a component built into a site that serves itself on port 80, its
 * page rendered from its fields, a click sent back as a form that sets a bound field and runs a handler, each browser
 * kept apart by its own session's cookie, a browser past what its memory limit holds answered 503, and its status page
 * read from its own network.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BlazarGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    /* Nobody's number: asked of a port by the test, no program of the machine. */
    private static final int NO_PROGRAM = 0;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final String COUNTER = """
            @page "/counter"
            <title>Counter</title>
            <h1>Count: @count</h1>
            <input @bind="step">
            <button @onclick="Add">Add</button>
            @code {
                int count = 0;
                int step = 1;
                void Add() { count = count + step; }
            }
            """;
    private static final String ITEM = """
            @page "/item"
            <h1>Item: @shown, seen @seen</h1>
            <button @onclick="See">See</button>
            @code {
                string shown = "";
                int seen = 0;
                public override void OnInitialized() { shown = Param("item"); }
                void See() { seen++; }
            }
            """;

    private BlazarGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void site_rendersTakesAClickAndKeepsEachBrowserApart(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final List<BrowsePayload> pages = new ArrayList<>();
        final String[] address = new String[1];
        final int[] site = new int[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IProgrammingLanguage.CompileResult built =
                            start(helper, server, "Counter.blz", COUNTER, site);
                    site[1] = built.binary().length();
                    address[0] = "http://" + server.hostname() + "/counter";
                })
                .thenWaitUntil(() -> listens(helper, server, 80))
                .thenExecute(() -> visit(helper, mainframe, 1, "GET", address[0], "", List.of(), pages))
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 1, "the page comes"))
                .thenExecute(() -> {
                    final BrowsePayload first = pages.getFirst();
                    helper.assertTrue(first.status() == 200 && first.body().contains("Count: 0"),
                            "the page renders from its fields; got " + first.status() + " " + first.body());
                    helper.assertTrue(first.body().contains("name=\"_e0\"") && first.body().contains("name=\"_b0\""),
                            "the button and the input carry the names a form sends; got " + first.body());
                    final String cookie = cookieOf(first);
                    helper.assertTrue(cookie.startsWith(BlazarRuntime.cookieFor(80) + "="),
                            "the site gives the browser a session under its own port's cookie; got "
                                    + first.headers());
                    visit(helper, mainframe, 2, "POST", address[0], "_b0=5&_e0=Add",
                            List.of("Cookie: " + cookie, "Content-Type: application/x-www-form-urlencoded"), pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 2, "the click's page comes"))
                .thenExecute(() -> {
                    helper.assertTrue(pages.get(1).body().contains("Count: 5"),
                            "the bound field is set, then the handler runs; got " + pages.get(1).body());
                    visit(helper, mainframe, 3, "GET", address[0], "", List.of(), pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 3, "the other browser's page comes"))
                .thenExecute(() -> {
                    helper.assertTrue(pages.get(2).body().contains("Count: 0"),
                            "a browser with no cookie has a session of its own; got " + pages.get(2).body());
                    // A limit that holds the two sessions there are and no more: the next browser is turned away.
                    final SiteWeight weight = SiteWeight.of(site[1]);
                    BlazarSites.limit(server.programs(), site[0],
                            weight.baseMb() + (int) Math.ceil(3 * weight.sessionMb()));
                    visit(helper, mainframe, 4, "GET", address[0], "", List.of(), pages);
                    visit(helper, mainframe, 5, "GET", address[0].replace("/counter", BlazarSites.STATUS_PATH), "",
                            List.of(), pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 5, "the full site's answers come"))
                .thenExecute(() -> {
                    helper.assertTrue(byWindow(pages, 4).status() == 503,
                            "a browser past the sessions the limit holds is answered 503; got "
                                    + byWindow(pages, 4).status());
                    helper.assertTrue(byWindow(pages, 5).status() == 200
                                    && byWindow(pages, 5).body().contains("Blazar status"),
                            "the site's own network reads its status page; got " + byWindow(pages, 5).body());
                    final BlazarSites.Weight weighed = BlazarSites.weight(server.programs(), site[0]);
                    helper.assertTrue(weighed != null && weighed.sessions() == 2
                                    && weighed.usedMb() > weighed.baseMb(),
                            "the site weighs its base and its two sessions; got " + weighed);
                })
                .thenSucceed();
    }

    /**
     * A page reads what its address says after the ? before it is first shown, and a browser that goes on to another
     * address of the same page is shown that one, not the one it left.
     */
    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void page_readsItsAddressAsItBeginsAndBeginsAgainAtAnother(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final List<BrowsePayload> pages = new ArrayList<>();
        final String[] address = new String[1];
        final List<String> session = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    start(helper, server, "Item.blz", ITEM, new int[1]);
                    address[0] = "http://" + server.hostname() + "/item?item=";
                })
                .thenWaitUntil(() -> listens(helper, server, 80))
                .thenExecute(() -> visit(helper, mainframe, 1, "GET", address[0] + "iron%20ore", "", List.of(),
                        pages))
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 1, "the page comes"))
                .thenExecute(() -> {
                    helper.assertTrue(pages.getFirst().body().contains("Item: iron ore, seen 0"),
                            "it reads its address as it begins; got " + pages.getFirst().body());
                    session.add("Cookie: " + cookieOf(pages.getFirst()));
                    session.add("Content-Type: application/x-www-form-urlencoded");
                    visit(helper, mainframe, 2, "POST", address[0] + "iron%20ore", "_e0=See", session, pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 2, "the click's page comes"))
                .thenExecute(() -> {
                    helper.assertTrue(byWindow(pages, 2).body().contains("Item: iron ore, seen 1"),
                            "a click at the same address goes on from it; got " + byWindow(pages, 2).body());
                    visit(helper, mainframe, 3, "GET", address[0] + "coal", "", session, pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 3, "the other address's page comes"))
                .thenExecute(() -> helper.assertTrue(byWindow(pages, 3).body().contains("Item: coal, seen 0"),
                        "it begins again at the other; got " + byWindow(pages, 3).body()))
                .thenSucceed();
    }

    /*
     * Install as Service: the site built and written on the studio's computer is copied to a Linux server of its
     * network, here the same machine, set up as a systemd unit held to its memory limit, started, and answering.
     */
    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void install_putsTheSiteOnAServerAsAService(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IProgrammingLanguage.CompileResult built = BlazarLanguage.INSTANCE.compile(List.of(
                            new IProgrammingLanguage.SourceText("Counter.blz", COUNTER)));
                    helper.assertTrue(built.ok(), "the site builds: " + built.complaints());
                    final ServerCliComputer shell = new ServerCliComputer(server, helper.getLevel());
                    shell.makeDir("/home/shop");
                    helper.assertTrue(shell.writeMade("/home/shop/shop.blzapp", built.binary()).ok(),
                            "the built site is on the studio's disk");
                    final SiteInstaller.Installed done = SiteInstaller.install(helper.getLevel(), server,
                            new SiteInstaller.Request("home/shop/shop.blzapp", server.hostname(), "mine-shop",
                                    "Mine Shop", 8080, false, 256, true, true));
                    helper.assertTrue(done.ok(), "the site is installed and started; said " + done.lines());
                    final String unit = shell.readFile("/etc/systemd/system/mine-shop.service").message().english();
                    helper.assertTrue(unit.contains("MemoryMax=256M") && unit.contains("--port 8080"),
                            "the unit holds the site to its limit and its port; got " + unit);
                    helper.assertTrue(ServiceRunner.report(server, "mine-shop").run().active(),
                            "the service runs");
                })
                .thenWaitUntil(() -> listens(helper, server, 8080))
                .thenExecute(() -> visit(helper, mainframe, 1, "GET",
                        "http://" + server.hostname() + ":8080/counter", "", List.of(), pages))
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 1, "the installed site's page comes"))
                .thenExecute(() -> helper.assertTrue(pages.getFirst().status() == 200
                                && pages.getFirst().body().contains("Count: 0"),
                        "the installed site answers on its port; got " + pages.getFirst().status()))
                .thenSucceed();
    }

    /** Put on a Gentoo, the site is a service of the init Gentoo has: a script of OpenRC's, and no systemd unit. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void install_onGentooWritesAScriptOfItsOwnInit(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2),
                ResourceLocation.fromNamespaceAndPath("jsc", "gentoo"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IProgrammingLanguage.CompileResult built = BlazarLanguage.INSTANCE.compile(List.of(
                            new IProgrammingLanguage.SourceText("Counter.blz", COUNTER)));
                    final ServerCliComputer shell = new ServerCliComputer(server, helper.getLevel());
                    shell.makeDir("/home/shop");
                    helper.assertTrue(shell.writeMade("/home/shop/shop.blzapp", built.binary()).ok(),
                            "the built site is on the disk");
                    final SiteInstaller.Installed done = SiteInstaller.install(helper.getLevel(), server,
                            new SiteInstaller.Request("home/shop/shop.blzapp", server.hostname(), "mine-shop",
                                    "Mine Shop", 8080, false, 256, true, true));
                    helper.assertTrue(done.ok(), "the site is installed and started; said " + done.lines());
                    final String script = shell.readFile("/etc/init.d/mine-shop").message().english();
                    helper.assertTrue(script.contains("openrc-run") && script.contains("memory.max 256M")
                                    && script.contains("--port 8080"),
                            "the script holds the site to its limit and its port; got " + script);
                    helper.assertFalse(shell.readFile("/etc/systemd/system/mine-shop.service").ok(),
                            "and no unit of an init it does not run is written");
                    helper.assertTrue(ServiceRunner.report(server, "mine-shop").run().active(), "the service runs");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void readySite_setupWritesBuildsAndServesItWithItsSampleContent(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final List<BrowsePayload> pages = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ReadySiteSetup.Done portal = ReadySiteSetup.install(helper.getLevel(), hostOf(helper, server),
                            new ReadySiteSetup.Request(ReadySite.PORTAL, "Overworld Portal", 80,
                                    "/srv/overworld-portal", true, true));
                    helper.assertTrue(portal.ok(), "the portal is set up and started; said " + portal.lines());
                    helper.assertTrue(portal.address().equals(server.hostname().toLowerCase(Locale.ROOT)),
                            "with no name of the network's DNS the site answers at the server's name; got "
                                    + portal.address());
                    final ServerCliComputer shell = new ServerCliComputer(server, helper.getLevel());
                    helper.assertTrue(shell.readFile("/srv/overworld-portal/Pages/Index.blz").ok()
                                    && shell.readFile("/srv/overworld-portal/overworld-portal.blzapp").ok(),
                            "the pages are there to edit, beside the built site");
                    helper.assertTrue(ServiceRunner.report(server, "overworld-portal").run().active(),
                            "the portal runs as a service");
                    final ReadySiteSetup.Done board = ReadySiteSetup.install(helper.getLevel(), hostOf(helper, server),
                            new ReadySiteSetup.Request(ReadySite.BOARD, "Miners Board", 8081, "/srv/miners-board",
                                    false, true));
                    helper.assertTrue(board.ok(), "the board is set up and started once; said " + board.lines());
                })
                .thenWaitUntil(() -> listens(helper, server, 80))
                .thenWaitUntil(() -> listens(helper, server, 8081))
                .thenExecute(() -> {
                    visit(helper, mainframe, 1, "GET", "http://" + server.hostname() + "/", "", List.of(), pages);
                    visit(helper, mainframe, 2, "GET", "http://" + server.hostname() + ":8081/thread?t=0", "",
                            List.of(), pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 2, "both sites answer"))
                .thenExecute(() -> {
                    final BrowsePayload portal = byWindow(pages, 1);
                    helper.assertTrue(portal.status() == 200 && portal.body().contains("Overworld Portal")
                                    && portal.body().contains("The east mine opened its third level"),
                            "the portal shows its sample news; got " + portal.status() + " " + portal.body());
                    final BrowsePayload thread = byWindow(pages, 2);
                    helper.assertTrue(thread.status() == 200
                                    && thread.body().contains("Who else digs at y -54?")
                                    && thread.body().contains("Bring a bucket and a door."),
                            "the board reads the thread its address names; got " + thread.body());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void aPagesSheetAndPictures_comeToTheBrowserThatKnowsThem(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final Seen today = new Seen();
        final Seen early = new Seen();
        final Seen reader = new Seen();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ReadySiteSetup.Done blog = ReadySiteSetup.install(helper.getLevel(), hostOf(helper, server),
                            new ReadySiteSetup.Request(ReadySite.BLOG, "Mining Log", 80, "/srv/mining-log", true,
                                    true));
                    helper.assertTrue(blog.ok(), "the blog is set up and started; said " + blog.lines());
                })
                .thenWaitUntil(() -> listens(helper, server, 80))
                .thenExecute(() -> {
                    final String url = "http://" + server.hostname() + "/";
                    final IHttpRequester http = mainframe.services().http();
                    BrowsePayloads.visit(http, helper.getLevel().getServer(), new BrowsePayload.Fetch(
                            Hosts.addressOf(mainframe), 1, "GET", url, "", List.of(), true, WebLook.STYLES), today);
                    BrowsePayloads.visit(http, helper.getLevel().getServer(), new BrowsePayload.Fetch(
                            Hosts.addressOf(mainframe), 2, "GET", url, "", List.of(), true, WebLook.COLOURS), early);
                    BrowsePayloads.visit(http, helper.getLevel().getServer(), new BrowsePayload.Fetch(
                            Hosts.addressOf(mainframe), 3, "GET", url, "", List.of(), true), reader);
                })
                .thenWaitUntil(() -> helper.assertTrue(today.pictures.size() == 3 && early.pictures.size() == 2
                        && reader.pages.size() == 1, "the pages and their pictures come; got " + today.pictures.keySet()
                        + ", " + early.pictures.keySet()))
                .thenExecute(() -> {
                    helper.assertTrue(today.pages.getFirst().sheets().contains(".sheet {"),
                            "a browser of today gets the sheet with the page; got " + today.pages.getFirst().sheets());
                    helper.assertTrue(today.pictures.keySet().equals(Set.of("/dusk.pix", "/mine.pix", "/me.pix"))
                                    && today.pictures.values().stream().allMatch(ColourPicture::is),
                            "and every picture, the sheet's among them; got " + today.pictures.keySet());
                    helper.assertTrue(early.pages.getFirst().sheets().isEmpty()
                                    && early.pictures.keySet().equals(Set.of("/mine.pix", "/me.pix")),
                            "one that knows no sheet asks for none, nor for its pictures; got " + early.pictures.keySet());
                    helper.assertTrue(reader.pictures.isEmpty() && reader.pages.getFirst().sheets().isEmpty(),
                            "and what only reads the page asks for the page");
                })
                .thenSucceed();
    }

    /** A window that keeps what comes for it. */
    private static final class Seen implements BrowsePayloads.IWindow {

        private final List<BrowsePayload> pages = new ArrayList<>();
        private final Map<String, String> pictures = new HashMap<>();

        @Override
        public void page(final BrowsePayload page) {
            pages.add(page);
        }

        @Override
        public void picture(final BrowsePicturePayload picture) {
            pictures.put(picture.src(), picture.picture());
        }
    }

    private static IProgrammingLanguage.CompileResult start(final GameTestHelper helper,
                                                            final AbstractComputerBlockEntity computer,
                                                            final String file, final String source, final int[] site) {
        final IProgrammingLanguage.CompileResult built = BlazarLanguage.INSTANCE.compile(List.of(
                new IProgrammingLanguage.SourceText(file, source)));
        helper.assertTrue(built.ok(), "the site builds: " + built.complaints());
        final MachinePrograms.Started started = computer.programs().start("site.asm", built.binary(), 1, computer);
        helper.assertTrue(started.ok(), "the site starts: " + started.message());
        site[0] = started.id();
        return built;
    }

    private static BrowsePayload byWindow(final List<BrowsePayload> pages, final int window) {
        return pages.stream().filter(p -> p.window() == window).findFirst().orElseThrow();
    }

    /* A site just started is refused until it has its port open, which a busy machine takes a while over. */
    private static void listens(final GameTestHelper helper, final AbstractComputerBlockEntity server,
                                final int port) {
        helper.assertTrue(server.programs().portTaken(port, false, NO_PROGRAM), "a site listens on port " + port);
    }

    private static void visit(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                              final int window, final String method, final String url, final String body,
                              final List<String> headers, final List<BrowsePayload> pages) {
        final BrowsePayload.Fetch fetch = new BrowsePayload.Fetch(Hosts.addressOf(computer), window, method, url,
                body, headers, true);
        BrowsePayloads.visit(computer.services().http(), helper.getLevel().getServer(), fetch, pages::add);
    }

    /* The server as its network lists it, which is what a site is put on. */
    private static NetworkHosts.Host hostOf(final GameTestHelper helper, final AbstractComputerBlockEntity server) {
        return HostIndex.nodeOf(helper.getLevel(), server.networkUuid(), server.nodeUuid()).orElseThrow();
    }

    /* The session the page's answer gives, as the browser sends it back. */
    private static String cookieOf(final BrowsePayload page) {
        for (final String header : page.headers()) {
            if (header.toLowerCase(Locale.ROOT).startsWith("set-cookie:")) {
                return header.substring(header.indexOf(':') + 1).split(";")[0].trim();
            }
        }
        return "";
    }
}
