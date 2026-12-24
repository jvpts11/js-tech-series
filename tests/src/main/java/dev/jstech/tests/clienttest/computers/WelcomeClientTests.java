/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.WelcomeApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.AiFixtures;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** A desktop's first window and its icons in a language longer than English: every line stays inside its card. */
public final class WelcomeClientTests {

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);
    private static final int SETTLE = 6;
    private static final int WAIT = 400;
    private static final int BOOT_WAIT = 2_400;
    /* How long the game's resources take to load again in another language, with room over it. */
    private static final int RELOAD_WAIT = 1_200;
    private static final String PORTUGUESE = "pt_br";
    private static final String ENGLISH = "en_us";

    private WelcomeClientTests() {
    }

    /** On Frames 12 in Portuguese the bin has its Portuguese name, and the welcome's cards hold what they say. */
    @ClientTest(timeoutTicks = 6_000)
    public static void framesTwelve_welcomesInThePlayersLanguage(final ClientTestContext ctx) {
        ctx.afterTest(() -> ctx.mc().getLanguageManager().setSelected(ENGLISH));
        ctx.thenBuild(0, world -> {
            AiFixtures.exaComputer(world, COMPUTER, ItemStack.EMPTY);
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        language(ctx, PORTUGUESE)
                .thenTeleport(SETTLE, AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenAssert(0, () -> desktop(ctx).deskIconLabels().contains("Lixeira"),
                        "the bin goes by its Portuguese name")
                .thenWaitUntil(() -> welcome(ctx) != null && welcome(ctx).ready(), WAIT,
                        "the welcome to say what the machine has", () -> "icons " + desktop(ctx).deskIconLabels())
                .thenScreenshot(SETTLE, "frames-12-welcome-pt");
        language(ctx, ENGLISH)
                .thenScreenshot(SETTLE, "frames-12-welcome");
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }

    /* The welcome on the open desktop, or null. */
    private static WelcomeApp welcome(final ClientTestContext ctx) {
        final DesktopWindow window = desktop(ctx).windowFor(WelcomeApp.KEY);
        return window != null && window.app() instanceof WelcomeApp app ? app : null;
    }

    private static ClientTestContext language(final ClientTestContext ctx, final String code) {
        final CompletableFuture<?>[] reload = new CompletableFuture<?>[1];
        return ctx.then(SETTLE, () -> {
            ctx.mc().getLanguageManager().setSelected(code);
            reload[0] = ctx.mc().reloadResourcePacks();
        }).thenWaitUntil(() -> reload[0] != null && reload[0].isDone() && ctx.mc().getOverlay() == null,
                RELOAD_WAIT, "the game to load " + code);
    }
}
