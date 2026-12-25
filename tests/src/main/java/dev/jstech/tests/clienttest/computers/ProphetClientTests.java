/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.ProphetConsoleApp;
import dev.jstech.computers.client.os.ProphetDeveloperApp;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Prophet Reactive Console as a player uses it: a state declared at the prompt and applied, made up and held, with
 * its graph; a watch set; what the engine did; and its settings changed.
 */
public final class ProphetClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 120;
    private static final int WORK_WAIT = 800;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 3);
    private static final BlockPos COMPUTER_CABLE = new BlockPos(4, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 3);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 3);
    private static final String CONSOLE = "jsc:prophet_console";
    private static final String DEVELOPER = "jsc:prophet_developer";
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_11");

    private ProphetClientTests() {
    }

    /** A state declared and held, a watch set, what was done, and the settings changed. */
    @ClientTest(timeoutTicks = 3200)
    public static void console_declaresAStateAndShowsItHeld(final ClientTestContext ctx) {
        openConsole(ctx)
                // Checked, or left typed for another tab, a statement is not applied: only Apply and Enter do that.
                .then(2, () -> {
                    ctx.clickDesktop(console(ctx).promptCenter());
                    ctx.type("KEEP oak_planks >= 16");
                    ctx.clickDesktop(console(ctx).buttonCenter(true));
                })
                .thenWaitUntil(() -> !console(ctx).asking() && console(ctx).statusText().contains("reads well"),
                        SCREEN_WAIT, "the statement to be checked")
                .then(2, () -> ctx.clickDesktop(console(ctx).promptCenter()))
                .then(2, () -> ctx.type(" "))
                .then(2, () -> ctx.clickDesktop(console(ctx).tabCenter(ProphetConsoleApp.TAB_REACTIONS)))
                .then(2, () -> ctx.clickDesktop(console(ctx).tabCenter(ProphetConsoleApp.TAB_STATES)))
                .then(20, () -> expect(ctx, console(ctx).stateLines().isEmpty(),
                        "checking declares nothing; got " + console(ctx).stateLines()))
                .then(2, () -> {
                    console(ctx).typeStatement("KEEP oak_planks >= 16");
                    ctx.clickDesktop(console(ctx).buttonCenter(false));
                })
                .thenWaitUntil(() -> !console(ctx).asking() && !console(ctx).stateLines().isEmpty(), SCREEN_WAIT,
                        "the state to be listed")
                .thenWaitUntil(() -> console(ctx).stateLines().get(0).contains("| Holding |"), WORK_WAIT,
                        "the state to be made up and held")
                .then(0, () -> expect(ctx, console(ctx).graphPoints() > 0,
                        "its graph draws the levels seen; got " + console(ctx).graphPoints()))
                .thenScreenshot(2, "prophet-states")
                .then(2, () -> {
                    console(ctx).typeStatement("WATCH oak_log < 2 DO CRAFT oak_planks TO 32");
                    ctx.clickDesktop(console(ctx).buttonCenter(false));
                })
                .then(2, () -> ctx.clickDesktop(console(ctx).tabCenter(ProphetConsoleApp.TAB_SUBSCRIPTIONS)))
                .thenWaitUntil(() -> console(ctx).watchLines().size() == 1, SCREEN_WAIT, "the watch to be listed")
                .thenScreenshot(2, "prophet-subscriptions")
                .then(2, () -> ctx.clickDesktop(console(ctx).tabCenter(ProphetConsoleApp.TAB_REACTIONS)))
                .then(2, () -> expect(ctx, console(ctx).reactionLines().stream().anyMatch(line -> line.startsWith(
                        "asked for")), "what it did is listed; got " + console(ctx).reactionLines()))
                .thenScreenshot(1, "prophet-reactions")
                .then(2, () -> ctx.clickDesktop(console(ctx).tabCenter(ProphetConsoleApp.TAB_SETTINGS)))
                .then(2, () -> console(ctx).configure(100, 256L, true))
                .thenWaitUntil(() -> console(ctx).settings() != null && console(ctx).settings().interval() == 100,
                        SCREEN_WAIT, "the settings to be set")
                .thenScreenshot(2, "prophet-settings")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    private static ClientTestContext openConsole(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    world.setBlock(COMPUTER_CABLE, ComputingModule.ETHERNET_CABLE);
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, FRAMES_11);
                    pc.console().install(CONSOLE);
                    pc.console().install(DEVELOPER);
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.mainframe().installEngine(NetworkEngines.PROPHET_DATABASE.program());
                    net.mainframe().activateEngine(NetworkEngines.PROPHET_DATABASE.program());
                    net.cc().loadPattern(CraftFiles.oakPlanks());
                    net.seed(Items.OAK_LOG, 16);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(CONSOLE))
                .thenWaitUntil(() -> console(ctx) != null && console(ctx).settings() != null
                        && console(ctx).settings().interval() > 0, SCREEN_WAIT,
                        "the console with the network's Prophet Database");
    }

    /** The studio: a catalogue made from its worksheet and listed on its page, and a query's plan explained. */
    @ClientTest(timeoutTicks = 3200)
    public static void developer_makesACatalogueAndExplainsAPlan(final ClientTestContext ctx) {
        openConsole(ctx)
                .then(SETTLE, () -> DesktopScreen.requestOpen(DEVELOPER))
                .thenWaitUntil(() -> developer(ctx) != null && !developer(ctx).asking(), SCREEN_WAIT,
                        "the studio to open and read the network")
                .then(2, () -> developer(ctx).open(ProphetDeveloperApp.Page.WORKSHEET))
                .then(2, () -> {
                    developer(ctx).typeWorksheet("CREATE PLUGGABLE DATABASE team_red;");
                    developer(ctx).runWorksheet();
                })
                .thenWaitUntil(() -> !developer(ctx).asking(), SCREEN_WAIT, "the worksheet to run")
                // The Prophet Database keeps a catalogue's name in capitals, as Oracle does.
                .then(0, () -> expect(ctx, developer(ctx).resultSaid().contains("TEAM_RED"),
                        "the worksheet made the catalogue; it said " + developer(ctx).resultSaid()))
                .then(2, () -> developer(ctx).open(ProphetDeveloperApp.Page.CATALOGUES))
                .thenWaitUntil(() -> developer(ctx).catalogueLines().stream().anyMatch(line -> line.contains(
                        "TEAM_RED")), SCREEN_WAIT, "the catalogue to be listed")
                .thenScreenshot(2, "prophet-developer-catalogues")
                .then(2, () -> {
                    developer(ctx).open(ProphetDeveloperApp.Page.WORKSHEET);
                    developer(ctx).typeWorksheet("QUERY item, qty FROM items WHERE qty > 1");
                    developer(ctx).explainWorksheet();
                })
                .thenWaitUntil(() -> !developer(ctx).asking() && !developer(ctx).resultLines().isEmpty(), SCREEN_WAIT,
                        "the plan to come back")
                .thenScreenshot(2, "prophet-developer-plan")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* An assertion read when its step runs, so its words may say what the window shows then. */
    private static void expect(final ClientTestContext ctx, final boolean condition, final String message) {
        ctx.assertTrue(condition, message);
    }

    private static void leave(final ClientTestContext ctx) {
        ctx.key(GLFW.GLFW_KEY_ESCAPE);
        if (ctx.mc().screen != null) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
        if (ctx.mc().screen != null) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    @Nullable
    private static ProphetDeveloperApp developer(final ClientTestContext ctx) {
        if (!(ctx.mc().screen instanceof DesktopScreen desktop)) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(DEVELOPER);
        return window != null && window.app() instanceof ProphetDeveloperApp app ? app : null;
    }

    @Nullable
    private static ProphetConsoleApp console(final ClientTestContext ctx) {
        if (!(ctx.mc().screen instanceof DesktopScreen desktop)) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(CONSOLE);
        return window != null && window.app() instanceof ProphetConsoleApp app ? app : null;
    }
}
