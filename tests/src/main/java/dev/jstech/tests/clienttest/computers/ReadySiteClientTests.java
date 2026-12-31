/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.client.os.CodeWorkspace;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.VirtualStudioApp;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.client.os.web.BrowserView;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.computers.top500.Top500;
import dev.jstech.core.state.ServerState;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The ready-made websites in the browsers of their time (computers/docs/design/internet.md), each with the look it was
 * made with, and the same page in a browser that knows less of it. The computer serves the sites itself.
 */
public final class ReadySiteClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final int PAGE_WAIT = 200;
    private static final int PICTURES_WAIT = 100;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private ReadySiteClientTests() {
    }

    @ClientTest(timeoutTicks = 3600)
    public static void sitesOfTheFirstYears_onFrames95(final ClientTestContext ctx) {
        final ClientTestContext steps = desktop(ctx, "frames_95", "netscope", "mosaik");
        serve(ctx, steps, ReadySite.HOMEPAGE, 8001);
        serve(ctx, steps, ReadySite.PORTAL, 8002);
        page(ctx, steps, "mosaik", "localhost:8001/", "site-home-mosaik");
        page(ctx, steps, "netscope", "localhost:8001/", "site-home");
        page(ctx, steps, "netscope", "localhost:8001/guestbook", "site-guestbook");
        page(ctx, steps, "netscope", "localhost:8002/", "site-portal");
        page(ctx, steps, "netscope", "localhost:8002/stock", "site-portal-stock");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void theBoard_onFramesXp(final ClientTestContext ctx) {
        final ClientTestContext steps = desktop(ctx, "frames_xp", "internet_expedition");
        serve(ctx, steps, ReadySite.BOARD, 8001);
        page(ctx, steps, "internet_expedition", "localhost:8001/", "site-board");
        page(ctx, steps, "internet_expedition", "localhost:8001/forum?f=0", "site-forum");
        page(ctx, steps, "internet_expedition", "localhost:8001/thread?t=0", "site-thread");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void theBlogAndTheWiki_onFrames7(final ClientTestContext ctx) {
        final ClientTestContext steps = desktop(ctx, "frames_7", "fireferret", "mosaik");
        serve(ctx, steps, ReadySite.BLOG, 8001);
        serve(ctx, steps, ReadySite.WIKI, 8002);
        page(ctx, steps, "fireferret", "localhost:8001/", "site-blog");
        page(ctx, steps, "fireferret", "localhost:8001/post?p=3", "site-blog-post");
        page(ctx, steps, "fireferret", "localhost:8002/page?p=4", "site-wiki");
        page(ctx, steps, "fireferret", "localhost:8002/edit?p=4", "site-wiki-edit");
        page(ctx, steps, "mosaik", "localhost:8002/page?p=4", "site-wiki-mosaik");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void theSitesOfToday_onFrames10(final ClientTestContext ctx) {
        final ClientTestContext steps = desktop(ctx, "frames_10", "chromo", "ledge");
        steps.thenServer(SETTLE, level -> {
            final ServerCliComputer shell = new ServerCliComputer(computer(ctx, level), level);
            for (final String folder : new String[] {"", "\\debian", "\\mint", "\\ppa", "\\ppa\\steve"}) {
                shell.makeDir("C:\\Mirror" + folder);
            }
            shell.writeFile("C:\\Mirror\\debian\\Packages", "nginx 1.22\nfirefarm 2.1\ngimp 2.10\nnetdesk 1.0\n");
            shell.writeFile("C:\\Mirror\\mint\\Packages", "nemo 5.6\nxed 3.4\n");
            shell.writeFile("C:\\Mirror\\ppa\\steve\\Packages", "torches 1.0\n");
            ranked(level);
        });
        serve(ctx, steps, ReadySite.SUPPLY, 8001);
        serve(ctx, steps, ReadySite.STATUS, 8002);
        serve(ctx, steps, ReadySite.MIRROR_PAGE, 8003);
        serve(ctx, steps, ReadySite.TOP500, 8004);
        page(ctx, steps, "ledge", "localhost:8001/", "site-shop");
        page(ctx, steps, "ledge", "localhost:8002/", "site-status");
        page(ctx, steps, "chromo", "localhost:8003/", "site-mirror");
        page(ctx, steps, "chromo", "localhost:8004/", "site-top500");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void virtualStudio_showsAPageBesideItsStyleSheet(final ClientTestContext ctx) {
        final String key = JsComputers.MODID + ":virtual_studio";
        final String sheet = CodeWorkspace.HOME + "/MineShop/Site.css";
        final ProjectTemplate.Offer site = new ProjectTemplate.Offer(ProjectTemplate.BLAZAR_WEB_APP,
                LanguageLevel.SIGMA_SHARP);
        desktop(ctx, "frames_10", "virtual_studio")
                .then(SETTLE, () -> DesktopScreen.requestOpen(key))
                .thenWaitUntil(() -> studio(ctx, key) != null, SCREEN_WAIT, "the studio to open")
                .then(SETTLE, () -> {
                    window(ctx, key).setMaximized(true);
                    studio(ctx, key).createProject(site, "MineShop");
                })
                .thenWaitUntil(() -> "MineShop".equals(studio(ctx, key).solutionName()), PAGE_WAIT,
                        "the studio to open the site it made")
                .then(SETTLE * 4, () -> studio(ctx, key).openFile(sheet))
                .thenWaitUntil(() -> studio(ctx, key).text().contains(".card {"), PAGE_WAIT, "the site's sheet",
                        () -> studio(ctx, key).openFile() + ": " + studio(ctx, key).explorerLabels())
                .then(SETTLE * 4, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(1, "site-studio")
                .then(SETTLE, () -> studio(ctx, key).buildSolution())
                .thenWaitUntil(() -> studio(ctx, key).outputLines().stream()
                                .anyMatch(line -> line.startsWith("Build succeeded")), PAGE_WAIT, "the site to build",
                        () -> String.join(" / ", studio(ctx, key).outputLines()));
    }

    /**
     * A build is seen going by in the studio, ends where its Cancel button is pressed, and leaves alone what has not
     * changed since the last one; the same sources at the prompt have a line each over a bar.
     */
    @ClientTest(timeoutTicks = 3_000)
    public static void virtualStudio_showsHowFarABuildHasCome(final ClientTestContext ctx) {
        final String key = JsComputers.MODID + ":virtual_studio";
        final ProjectTemplate.Offer site = new ProjectTemplate.Offer(ProjectTemplate.BLAZAR_WEB_APP,
                LanguageLevel.SIGMA_SHARP);
        desktop(ctx, "frames_11", "virtual_studio", "sgsc")
                .thenServer(SETTLE, level -> {
                    final ServerCliComputer shell = new ServerCliComputer(computer(ctx, level), level);
                    final StringBuilder many = new StringBuilder("namespace Work;\nclass Shelf\n{\n");
                    for (int i = 0; i < 100; i++) {
                        many.append("    public int Box").append(i).append("() { return ").append(i).append("; }\n");
                    }
                    shell.makeDir("C:\\work");
                    shell.writeFile("C:\\work\\Program.sgs", "using System.IO.*;\nnamespace Work;\nclass Program\n{\n"
                            + "    static void Main() { Console.PrintLine(\"\" + new Shelf().Box1()); }\n}\n");
                    shell.writeFile("C:\\work\\Shelf.sgs", many.append("}\n").toString());
                    shell.writeFile("C:\\work\\Prices.sgs", "namespace Work;\nclass Prices { public int Iron = 4; }\n");
                })
                .then(SETTLE, () -> DesktopScreen.requestOpen(key))
                .thenWaitUntil(() -> studio(ctx, key) != null, SCREEN_WAIT, "the studio to open")
                .then(SETTLE, () -> {
                    window(ctx, key).setMaximized(true);
                    studio(ctx, key).createProject(site, "MineShop");
                })
                .thenWaitUntil(() -> "MineShop".equals(studio(ctx, key).solutionName()), PAGE_WAIT,
                        "the studio to open the site it made")
                .then(SETTLE * 4, () -> studio(ctx, key).buildSolution())
                .thenWaitUntil(() -> studio(ctx, key).buildPercent() >= 40, PAGE_WAIT, "the build to be half way")
                .then(0, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(1, "studio-building")
                .then(0, () -> ctx.clickDesktop(studio(ctx, key).cancelBuildPoint()))
                .thenAssert(1, () -> studio(ctx, key).buildPercent() < 0 && studio(ctx, key).outputLines().getLast()
                        .equals("Build cancelled"), "Cancel to end it")
                .then(SETTLE, () -> studio(ctx, key).buildSolution())
                .thenWaitUntil(() -> studio(ctx, key).outputLines().contains("Build succeeded: MineShop"), PAGE_WAIT,
                        "the site to build", () -> String.join(" / ", studio(ctx, key).outputLines()))
                .then(SETTLE * 4, () -> studio(ctx, key).buildSolution())
                .thenWaitUntil(() -> studio(ctx, key).outputLines().contains("MineShop: nothing changed, kept"),
                        PAGE_WAIT, "what did not change to be kept",
                        () -> String.join(" / ", studio(ctx, key).outputLines()))
                .thenScreenshot(1, "studio-kept")
                .then(SETTLE, () -> DesktopScreen.requestOpen(JsComputers.MODID + ":command_prompt"))
                .thenWaitUntil(() -> window(ctx, JsComputers.MODID + ":command_prompt") != null, SCREEN_WAIT,
                        "the prompt to open")
                .then(SETTLE * 2, () -> ctx.type("sgsc C:\\work\\Program.sgs C:\\work\\Shelf.sgs C:\\work\\Prices.sgs"))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenScreenshot(18, "prompt-building")
                .thenScreenshot(60, "prompt-built");
    }

    /* A computer on that system with those programs, its network keeping something of what sites show, and its desk. */
    private static ClientTestContext desktop(final ClientTestContext ctx, final String os, final String... programs) {
        final ResourceLocation[] installed = new ResourceLocation[programs.length];
        for (int i = 0; i < programs.length; i++) {
            installed[i] = rl(programs[i]);
        }
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    final Map<Item, Integer> stock = Map.of(Items.IRON_INGOT, 1_843, Items.COPPER_INGOT, 912,
                            Items.GOLD_INGOT, 538, Items.REDSTONE, 340, Items.DIAMOND, 21);
                    stock.forEach(net::seed);
                    TestWorldBuilder.installDesktop(net.cc(), rl(os), installed);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    /* Sets {@code site} up on the computer with its sample content and starts it on {@code port}. */
    private static void serve(final ClientTestContext ctx, final ClientTestContext steps, final ReadySite site,
                              final int port) {
        steps.thenServer(SETTLE, level -> {
            final CraftingComputerBlockEntity computer = computer(ctx, level);
            final ReadySiteSetup.Done done = ReadySiteSetup.install(level, HostIndex.nodeOf(level,
                    computer.networkUuid(), computer.nodeUuid()).orElseThrow(), new ReadySiteSetup.Request(site,
                    site.pack(), port, ReadySiteSetup.defaultFolder(site, false), false, true));
            ctx.assertTrue(done.ok(), site + " is set up and started; said " + done.lines());
        });
    }

    /* Opens {@code address} in a browser as wide as the desktop, waits for its pictures, and pictures it. */
    private static void page(final ClientTestContext ctx, final ClientTestContext steps, final String program,
                             final String address, final String label) {
        final String key = JsComputers.MODID + ":" + program;
        steps.then(SETTLE, () -> {
                    // One window of each browser: asked for again, it goes on to the next page.
                    if (browser(ctx, key) == null) {
                        DesktopScreen.requestOpen(key);
                    }
                })
                .thenWaitUntil(() -> browser(ctx, key) != null, SCREEN_WAIT, program + " to open")
                .then(SETTLE, () -> {
                    window(ctx, key).setMaximized(true);
                    browser(ctx, key).engine().go(address);
                })
                .thenWaitUntil(() -> browser(ctx, key).engine().phase() == BrowserView.Phase.PAGE, PAGE_WAIT,
                        label + " to come", () -> browser(ctx, key).engine().phase() + ", "
                                + browser(ctx, key).engine().refusal())
                .thenAssert(2, () -> browser(ctx, key).engine().dressed(), label + " has a look of its own")
                .thenWaitUntil(() -> missing(browser(ctx, key)).isEmpty(), PICTURES_WAIT,
                        "the pictures of " + label, () -> "without " + missing(browser(ctx, key)))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(1, label);
    }

    /* The files the page shows that have not come. */
    private static Set<String> missing(final BrowserApp app) {
        final Set<String> wanted = app.engine().page().pictures();
        wanted.removeIf(WebInline.Picture::ofTheGame);
        app.pictures().cameFrom().forEach(wanted::remove);
        return wanted;
    }

    private static CraftingComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(COMPUTER)) instanceof CraftingComputerBlockEntity computer) {
            return computer;
        }
        throw new ClientTestFailure("no computer at " + COMPUTER);
    }

    /* Puts five supercomputers on the server's list, which only a run of LINPACK does in a game. */
    @SuppressWarnings("unchecked")
    private static void ranked(final ServerLevel level) {
        try {
            final Field list = Top500.class.getDeclaredField("LIST");
            list.setAccessible(true);
            ((ServerState<Map<String, Top500.Entry>>) list.get(null)).set(level.getServer(), Map.of(
                    "a", new Top500.Entry("Exa Works", "steve", "Quince Labs", 8, "exa", 1.42e18, 512_000, 1),
                    "b", new Top500.Entry("Deep Shaft", "alex", "Lighthouse Base", 6, "advanced", 4.12e17, 88_000, 2),
                    "c", new Top500.Entry("Old Iron", "sam", "Museum", 4, "standard", 9.6e16, 64_000, 3),
                    "d", new Top500.Entry("Red Dust", "steve", "Garage", 2, "standard", 7.1e16, 20_000, 4),
                    "e", new Top500.Entry("First Try", "nova", "Cellar", 1, "legacy", 2.0e15, 3_000, 5)));
        } catch (final ReflectiveOperationException gone) {
            throw new ClientTestFailure("the TOP500's list is kept elsewhere: " + gone);
        }
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String key) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(key);
    }

    @Nullable
    private static VirtualStudioApp studio(final ClientTestContext ctx, final String key) {
        final DesktopWindow window = window(ctx, key);
        return window != null && window.app() instanceof VirtualStudioApp app ? app : null;
    }

    @Nullable
    private static BrowserApp browser(final ClientTestContext ctx, final String key) {
        final DesktopWindow window = window(ctx, key);
        return window != null && window.app() instanceof BrowserApp app ? app : null;
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
