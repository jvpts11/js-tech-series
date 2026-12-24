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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Tab at a prompt, as a player presses it: at a console that is the whole glass and in a terminal window, going round
 * the folders both ways, taking the line back with Escape, and running the line it made.
 */
public final class TabCompletionClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String TERMINAL = "jsc:command_prompt";

    private TabCompletionClientTests() {
    }

    /** At a UNIX console the folders stand under the line while Tab goes round them, and are gone with the line. */
    @ClientTest(timeoutTicks = 3600)
    public static void console_goesRoundTheFoldersAndRunsTheLine(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.setBlock(COMPUTER, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity machine = world.blockEntity(COMPUTER, MainframeBlockEntity.class);
                    // A graphics card gives the machine the port its monitor links to.
                    TestWorldBuilder.installMainframeParts(machine, StorageTier.SSD, true);
                    machine.installOs(system("unix"));
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> said(ctx, "Console Login: player"), SCREEN_WAIT, "the console to sign in")
                .then(SETTLE, () -> line(ctx, "mkdir tabalpha"))
                .then(SETTLE, () -> line(ctx, "mkdir tabbeta"))
                .then(SETTLE, () -> line(ctx, "mkdir tabgamma"))
                .then(SETTLE * 3, () -> ctx.type("cd "))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenWaitUntil(() -> prompt(ctx).typed().length() > 3, SCREEN_WAIT, "a folder to be written after cd")
                .thenAssert(0, () -> prompt(ctx).typed().endsWith("/"), "a folder is written with its stroke")
                .thenAssert(0, () -> shows(prompt(ctx).choicesShown(), "tabalpha/", "tabbeta/", "tabgamma/"),
                        "every folder there stands under the line")
                .thenScreenshot(2, "tab-console-folders")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAssert(1, () -> prompt(ctx) != null && prompt(ctx).typed().equals("cd "),
                        "Escape puts back what was typed and leaves the prompt open")
                .thenAssert(0, () -> prompt(ctx).choicesShown().isEmpty(), "and the folders are gone")
                .then(1, () -> ctx.type("tab"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenWaitUntil(() -> prompt(ctx).typed().equals("cd tabalpha/"), SCREEN_WAIT, "the first of the three")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenAssert(0, () -> prompt(ctx).typed().equals("cd tabbeta/"), "the next press goes on at once")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_SHIFT))
                .thenAssert(0, () -> prompt(ctx).typed().equals("cd tabalpha/"), "Shift and Tab goes back")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenScreenshot(2, "tab-console-chosen")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenAssert(1, () -> prompt(ctx).choicesShown().isEmpty(), "running the line takes the folders away")
                .then(SETTLE * 3, () -> line(ctx, "pwd"))
                .thenWaitUntil(() -> said(ctx, "/tabbeta"), SCREEN_WAIT, "the prompt to stand in the folder chosen")
                .thenAssert(0, () -> !said(ctx, "tabgamma/"), "what stood under the line was never printed");
    }

    /** In a Linux terminal window the folders stand under the line as they do at the console. */
    @ClientTest(timeoutTicks = 3600)
    public static void window_onLinuxShowsTheFoldersAndRunsTheLine(final ClientTestContext ctx) {
        atTheTerminal(ctx, "ubuntu", "jsc:gnome")
                .then(SETTLE, () -> shell(ctx).typeLines(List.of("mkdir tabalpha", "mkdir tabbeta")))
                .then(SETTLE * 4, () -> ctx.type("cd "))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenWaitUntil(() -> shell(ctx).typed().length() > 3, SCREEN_WAIT, "a folder to be written after cd")
                .thenAssert(0, () -> shows(shell(ctx).choicesShown(), "tabalpha/", "tabbeta/"),
                        "every folder there stands under the line")
                .thenScreenshot(2, "tab-window-folders")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAssert(1, () -> shell(ctx) != null && shell(ctx).typed().equals("cd "),
                        "Escape puts back what was typed and leaves the desktop open")
                .then(1, () -> ctx.type("tab"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_SHIFT))
                .thenWaitUntil(() -> shell(ctx).typed().equals("cd tabbeta/"), SCREEN_WAIT,
                        "Shift and Tab to begin from the last")
                .thenScreenshot(2, "tab-window-chosen")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> shell(ctx).prompt().contains("tabbeta"), SCREEN_WAIT,
                        "the prompt to stand in the folder chosen");
    }

    /** On Frames only the line changes: nothing is shown under it, and a name with a space goes in quotes. */
    @ClientTest(timeoutTicks = 3600)
    public static void window_onFramesOnlyChangesTheLine(final ClientTestContext ctx) {
        atTheTerminal(ctx, "frames_xp", null)
                .then(SETTLE, () -> shell(ctx).typeLines(List.of("mkdir \"tab alpha\"", "mkdir tabbeta")))
                .then(SETTLE * 4, () -> ctx.type("cd TAB"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenWaitUntil(() -> shell(ctx).typed().equals("cd \"tab alpha\\\""), SCREEN_WAIT,
                        "the folder with a space in its name to be quoted", () -> shell(ctx).typed())
                .thenAssert(0, () -> shell(ctx).choicesShown().isEmpty(), "nothing stands under the line")
                .thenScreenshot(2, "tab-window-frames")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> shell(ctx).prompt().contains("tab alpha"), SCREEN_WAIT,
                        "the prompt to stand in the folder chosen")
                .then(SETTLE, () -> ctx.type("run calcu"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .thenWaitUntil(() -> shell(ctx).typed().startsWith("run Calculator"), SCREEN_WAIT,
                        "the desktop's own programs after run");
    }

    /* A desktop with its terminal window open and filling it; {@code desktop} is the one a Linux is given, or null. */
    private static ClientTestContext atTheTerminal(final ClientTestContext ctx, final String system,
                                                   @Nullable final String desktop) {
        return ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            system(system));
                    if (desktop != null) {
                        pc.console().install(desktop);
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(TERMINAL))
                .thenWaitUntil(() -> shell(ctx) != null, SCREEN_WAIT, "the terminal to open")
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(TERMINAL).toggleMaximize())
                // What the build earned would stand over the terminal in the pictures.
                .then(SETTLE, () -> ctx.mc().getToasts().clear());
    }

    private static void line(final ClientTestContext ctx, final String text) {
        ctx.type(text);
        ctx.key(GLFW.GLFW_KEY_ENTER);
    }

    /* Whether every one of {@code names} stands somewhere in the rows. */
    private static boolean shows(final List<String> rows, final String... names) {
        return List.of(names).stream().allMatch(name -> rows.stream().anyMatch(row -> row.contains(name)));
    }

    private static boolean said(final ClientTestContext ctx, final String what) {
        final CommandPromptScreen<?> prompt = prompt(ctx);
        return prompt != null && prompt.scrollbackText().stream().anyMatch(row -> row.contains(what));
    }

    @Nullable
    private static CommandPromptScreen<?> prompt(final ClientTestContext ctx) {
        return ctx.screen(CommandPromptScreen.class);
    }

    @Nullable
    private static ShellApp shell(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(TERMINAL);
        return window != null && window.app() instanceof ShellApp app ? app : null;
    }

    private static ResourceLocation system(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
