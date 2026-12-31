/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.TeamPeekerApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * TeamPeeker used by hand (computers/docs/design/programs.md): the box that asks for the partner's code opens with the
 * keyboard in it, so the code is typed with the keys and not set from outside; Enter with nothing typed asks nothing;
 * and a refusal is said whole in that box, with the code still there to type again.
 */
public final class TeamPeekerTypingClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final int ANSWER_WAIT = 160;
    private static final String NOBODY = "nobody-here";
    private static final String CODE = "123456";
    private static final String KEY = JsComputers.MODID + ":teampeeker";
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private TeamPeekerTypingClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void codeBox_takesTheKeysTypedAndSaysARefusalWhole(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), rl("frames_xp"), rl("teampeeker"));
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen(KEY))
                .thenWaitUntil(() -> window(ctx) != null, SCREEN_WAIT, "TeamPeeker to open")
                .then(SETTLE, () -> app(ctx).askCodeOf(NOBODY))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenAssert(SETTLE, () -> app(ctx).modalActive() && !app(ctx).refusalShown(),
                        "Enter with no code typed asks nothing and leaves the box up")
                .then(SETTLE, () -> ctx.type(CODE))
                .thenAssert(SETTLE, () -> CODE.equals(app(ctx).codeTyped()),
                        "the keys typed go into the code's box as it opens")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> app(ctx).refusalShown(), ANSWER_WAIT,
                        "the box to come back saying why the partner was not reached")
                .thenAssert(0, () -> CODE.equals(app(ctx).codeTyped()), "with the code still in it")
                .thenScreenshot(SETTLE, "teampeeker-refused");
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(KEY);
    }

    /* TeamPeeker's app, which the test has waited for. */
    private static TeamPeekerApp app(final ClientTestContext ctx) {
        final DesktopWindow window = window(ctx);
        ctx.assertTrue(window != null && window.app() instanceof TeamPeekerApp, "TeamPeeker is open");
        return (TeamPeekerApp) window.app();
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
