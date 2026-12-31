/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.PostieApp;
import dev.jstech.computers.client.os.SiteSetupApp;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.client.os.web.BrowserView;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The browsers of the eras, each on a system it ships with (computers/docs/design/internet.md): its start page, a page
 * the computer serves itself laid out under its chrome, its own page for a name nobody answers to, and the one for a
 * certificate it cannot trust.
 */
public final class BrowserClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final int PAGE_WAIT = 160;
    private static final String TITLE = "Overworld Supply";
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Network.*; namespace Tests; ";
    private static final String SITE = """
            class Site : IScript {
                public void OnInit() {
                    HttpServer server = Http.Serve(8080);
                    server.Get("/", Home);
                    HttpServer secure = Http.ServeSecure(8443);
                    secure.Get("/", Home);
                }
                static void Home(HttpRequest request) {
                    request.SetHeader("Content-Type", "text/html");
                    request.Respond(200, "<title>Overworld Supply</title><h1>Stock</h1><p>Straight from the network."
                        + "</p><ul><li><img src='item:minecraft:iron_ingot' alt='Iron'> Iron Ingot, 640</li>"
                        + "<li><img src='item:minecraft:copper_ingot' alt='Copper'> Copper Ingot, 1280</li>"
                        + "</ul><form action='/order'><input name='item' value='iron'>"
                        + "<button>Order</button></form><p><a href='/about'>About the shop</a></p>");
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private BrowserClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void ledge_onFrames10_showsItsPagesAndWhyNoneCame(final ClientTestContext ctx) {
        browse(ctx, "frames_10", "ledge", "ledge10");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void chromo_installedOnFrames10_showsItsPagesAndWhyNoneCame(final ClientTestContext ctx) {
        browse(ctx, "frames_10", "chromo", "chromo");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void internetExpedition_onFramesXp_showsItsPagesAndWhyNoneCame(final ClientTestContext ctx) {
        browse(ctx, "frames_xp", "internet_expedition", "expedition");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void netscope_onFrames95_showsItsPagesAndWhyNoneCame(final ClientTestContext ctx) {
        browse(ctx, "frames_95", "netscope", "netscope");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void fireferret_onFrames7_wearsTheClassicLook(final ClientTestContext ctx) {
        browse(ctx, "frames_7", "fireferret", "fireferret7");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void fireferret_onUbuntu_wearsTheGnomeLook(final ClientTestContext ctx) {
        browse(ctx, "ubuntu", "fireferret", "fireferret-gnome", "gnome");
    }

    /* Postie on Frames 10: a request typed and sent to the computer's own site, its answer read apart. */
    @ClientTest(timeoutTicks = 2400)
    public static void postie_sendsARequestAndReadsTheAnswer(final ClientTestContext ctx) {
        final String key = JsComputers.MODID + ":postie";
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), rl("frames_10"), rl("postie"));
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenServer(SETTLE * 4, level -> startSite(ctx, level))
                .then(SETTLE, () -> DesktopScreen.requestOpen(key))
                .thenWaitUntil(() -> postie(ctx, key) != null, SCREEN_WAIT, "Postie to open")
                .then(SETTLE, () -> {
                    postie(ctx, key).request("GET", "localhost:8080/", "");
                    postie(ctx, key).send();
                })
                .thenWaitUntil(() -> postie(ctx, key).answer() != null, PAGE_WAIT, "the answer to come")
                .thenAssert(SETTLE, () -> postie(ctx, key).answer().status() == 200,
                        "the server answers 200")
                .thenScreenshot(2, "postie-answer");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void siteSetup_onFramesXp_putsThePortalUpAndSaysWhere(final ClientTestContext ctx) {
        final String key = JsComputers.MODID + ":overworld_portal";
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), rl("frames_xp"), rl("overworld_portal"));
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen(key))
                .thenWaitUntil(() -> setup(ctx, key) != null, SCREEN_WAIT, "the portal's Setup to open")
                .thenScreenshot(SETTLE * 2, "site-setup-form")
                .then(SETTLE, () -> setup(ctx, key).pressInstall())
                .thenWaitUntil(() -> setup(ctx, key).page() != SiteSetupApp.Page.WORKING, PAGE_WAIT,
                        "Setup to finish")
                .thenAssert(SETTLE, () -> setup(ctx, key).page() == SiteSetupApp.Page.DONE
                                && setup(ctx, key).link().startsWith("http://"),
                        "the portal is up and the last page says where it answers")
                .thenScreenshot(2, "site-setup-done");
    }

    @Nullable
    private static SiteSetupApp setup(final ClientTestContext ctx, final String key) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(key);
        return window != null && window.app() instanceof SiteSetupApp app ? app : null;
    }

    @Nullable
    private static PostieApp postie(final ClientTestContext ctx, final String key) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(key);
        return window != null && window.app() instanceof PostieApp app ? app : null;
    }

    /*
     * The browser {@code program} on {@code os}: its start page, the computer's own page at localhost, a name nobody
     * answers to and a certificate it cannot trust, each pictured under {@code label}. A system that comes up at a
     * prompt is given {@code desktop} first, a desktop to run the browser on.
     */
    private static void browse(final ClientTestContext ctx, final String os, final String program,
                               final String label, final String... desktop) {
        final String key = JsComputers.MODID + ":" + program;
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), rl(os), programs(program, desktop));
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenServer(SETTLE * 4, level -> startSite(ctx, level))
                .then(SETTLE, () -> DesktopScreen.requestOpen(key))
                .thenWaitUntil(() -> browser(ctx, key) != null, SCREEN_WAIT, program + " to open")
                .thenScreenshot(SETTLE * 3, label + "-start")
                .then(SETTLE, () -> go(ctx, key, "localhost:8080"))
                .thenWaitUntil(() -> phase(ctx, key) == BrowserView.Phase.PAGE, PAGE_WAIT, "the page to come",
                        () -> "phase " + phase(ctx, key) + ", refusal " + refusal(ctx, key))
                .thenAssert(SETTLE, () -> TITLE.equals(browser(ctx, key).engine().page().title()),
                        "the page read is the one served")
                .thenScreenshot(2, label + "-page")
                // With a domain, or a word alone would be looked for with the search.
                .then(SETTLE, () -> go(ctx, key, "nobody-here.com"))
                .thenWaitUntil(() -> refusal(ctx, key) == HttpRefusal.NO_HOST, PAGE_WAIT,
                        "the browser's page for a name nobody answers to", () -> "refusal " + refusal(ctx, key))
                .thenScreenshot(2, label + "-no-host")
                .then(SETTLE, () -> go(ctx, key, "https://localhost:8443/"))
                .thenWaitUntil(() -> refusal(ctx, key) != null && refusal(ctx, key).certificate(), PAGE_WAIT,
                        "the browser's page for a certificate it cannot trust", () -> "refusal " + refusal(ctx, key))
                .thenScreenshot(2, label + "-not-private");
    }

    /* Types {@code address} into the browser's address, emptied first, and presses Enter. */
    private static void go(final ClientTestContext ctx, final String key, final String address) {
        browser(ctx, key).engine().retypeAddress();
        ctx.type(address);
        ctx.key(GLFW.GLFW_KEY_ENTER);
    }

    @Nullable
    private static BrowserApp browser(final ClientTestContext ctx, final String key) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(key);
        return window != null && window.app() instanceof BrowserApp app ? app : null;
    }

    @Nullable
    private static BrowserView.Phase phase(final ClientTestContext ctx, final String key) {
        final BrowserApp app = browser(ctx, key);
        return app == null ? null : app.engine().phase();
    }

    @Nullable
    private static HttpRefusal refusal(final ClientTestContext ctx, final String key) {
        final BrowserApp app = browser(ctx, key);
        return app == null || app.engine().phase() != BrowserView.Phase.REFUSED ? null : app.engine().refusal();
    }

    /* The shop the computer serves itself, on 8080 and over HTTPS on 8443. */
    private static void startSite(final ClientTestContext ctx, final ServerLevel level) {
        if (!(level.getBlockEntity(ctx.abs(COMPUTER)) instanceof AbstractComputerBlockEntity computer)) {
            throw new ClientTestFailure("no computer at " + COMPUTER);
        }
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Site.sgs",
                PRELUDE + SITE)));
        ctx.assertTrue(built.ok(), "the site compiles: " + String.join("\n", built.lines()));
        final MachinePrograms.Started started = computer.programs().start("site.asm", built.assembly(), 1,
                computer);
        ctx.assertTrue(started.ok(), "the site starts: " + started.message());
    }

    /* The desktop first, if any, then {@code program}, as they are installed; Chromo as its installer would put it. */
    private static ResourceLocation[] programs(final String program, final String... desktop) {
        final ResourceLocation[] out = new ResourceLocation[desktop.length + 1];
        for (int i = 0; i < desktop.length; i++) {
            out[i] = rl(desktop[i]);
        }
        out[desktop.length] = rl(program);
        return out;
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
