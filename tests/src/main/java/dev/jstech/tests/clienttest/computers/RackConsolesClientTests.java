/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.KvmChannelScreen;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.EraParts;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * The servers of one rack on one monitor, behind a KVM Switch: they share the rack's address, and each keeps its own
 * console on the player's screen, its name at the prompt and the lines typed on it, whichever was up before it.
 */
public final class RackConsolesClientTests {

    private static final int WAIT = 80;
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");
    private static final int FIRST_ROW = 0;
    private static final int SECOND_ROW = 2;
    private static final int KVM_ROW = 4;
    private static final BlockPos MONITOR = new BlockPos(6, 2, 6);
    private static final BlockPos AT_THE_MONITOR = new BlockPos(6, 2, 8);

    private RackConsolesClientTests() {
    }

    @ClientTest(timeoutTicks = 9000)
    public static void rack_everyServerKeepsItsOwnConsole(final ClientTestContext ctx) {
        final EraKit kit = EraKit.ADVANCED;
        final String[] prompts = new String[2];
        ctx.thenGive(0)
                .thenBuild(0, world -> {
                    EraNetwork.lay(world, kit);
                    final ServerRackBlockEntity rack = world.blockEntity(EraNetwork.RACK, ServerRackBlockEntity.class);
                    rack.getServers().setStackInSlot(SECOND_ROW, EraNetwork.server(kit));
                    rack.insertDrive(SECOND_ROW, new ItemStack(EraParts.diskFor(kit.era())));
                    rack.getServers().setStackInSlot(KVM_ROW, new ItemStack(kit.kvmSwitch()));
                    for (final int row : List.of(FIRST_ROW, SECOND_ROW)) {
                        if (!rack.unitHost(row).installOs(DEBIAN)) {
                            throw new IllegalStateException("could not install the system on row " + row);
                        }
                    }
                    world.placeMonitor(MONITOR, Direction.NORTH, kit.monitor());
                });
        channel(ctx, GLFW.GLFW_KEY_1, FIRST_ROW)
                .then(EraJourney.SETTLE, () -> prompts[0] = ctx.screen(CommandPromptScreen.class).promptShown());
        say(ctx, "echo first machine");
        channel(leave(ctx), GLFW.GLFW_KEY_2, SECOND_ROW)
                .then(EraJourney.SETTLE, () -> {
                    prompts[1] = ctx.screen(CommandPromptScreen.class).promptShown();
                    ctx.assertTrue(!prompts[1].equals(prompts[0]), "the second server names itself at its prompt, not "
                            + prompts[0]);
                    ctx.assertTrue(!shows(ctx, "first machine"), "and holds none of the first one's lines: "
                            + text(ctx));
                });
        say(ctx, "echo second machine");
        channel(leave(ctx), GLFW.GLFW_KEY_1, FIRST_ROW)
                .thenWaitUntil(() -> shows(ctx, "first machine"), WAIT, "the first server to have its lines again")
                .then(0, () -> {
                    ctx.assertTrue(!shows(ctx, "second machine"), "and not the second one's: " + text(ctx));
                    ctx.assertTrue(ctx.screen(CommandPromptScreen.class).promptShown().equals(prompts[0]),
                            "at its own prompt: " + ctx.screen(CommandPromptScreen.class).promptShown());
                })
                .thenScreenshot(EraJourney.SETTLE, "rack-consoles");
    }

    /* The monitor opened on the KVM's bar and the key of a channel pressed, until that server's prompt is up. */
    private static ClientTestContext channel(final ClientTestContext ctx, final int key, final int row) {
        return ctx.thenTeleport(EraJourney.SETTLE, AT_THE_MONITOR, Direction.NORTH)
                .thenRightClick(EraJourney.SETTLE, MONITOR)
                .thenAwaitScreen(KvmChannelScreen.class, WAIT)
                .then(EraJourney.SETTLE, () -> ctx.key(key))
                .thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(EraNetwork.RACK))
                                instanceof ServerRackBlockEntity rack && rack.activeChannel() == row, WAIT,
                        "the key to put row " + row + " on the monitor", level -> "")
                .thenAwaitScreen(CommandPromptScreen.class, EraJourney.BOOT_WAIT);
    }

    private static void say(final ClientTestContext ctx, final String line) {
        ctx.then(EraJourney.SETTLE, () -> {
                    ctx.type(line);
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenWaitUntil(() -> shows(ctx, line.substring("echo ".length())), WAIT,
                        "the machine to answer " + line);
    }

    private static ClientTestContext leave(final ClientTestContext ctx) {
        return ctx.thenWaitUntil(EraJourney.away(ctx), WAIT, "the monitor to be left");
    }

    private static boolean shows(final ClientTestContext ctx, final String words) {
        final CommandPromptScreen<?> screen = ctx.openScreen(CommandPromptScreen.class);
        return screen != null && screen.scrollbackText().stream().anyMatch(line -> line.strip().equals(words));
    }

    private static String text(final ClientTestContext ctx) {
        final CommandPromptScreen<?> screen = ctx.screen(CommandPromptScreen.class);
        return String.join(" / ", screen.scrollbackText());
    }
}
