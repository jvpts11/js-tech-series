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
import dev.jstech.computers.client.os.FramesFirewallApp;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/**
 * Frames Firewall with Advanced Security: a rule made in its New Rule dialog is put in the computer's firewall and
 * listed, the Actions pane turns the rule picked off, and the Monitoring page's link blocks what no rule lets in.
 */
public final class FramesFirewallClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    /* Long enough for the advancement toasts of the first boot to leave the Actions pane in sight. */
    private static final int TOASTS_GONE = 120;
    private static final String TITLE = "Frames Firewall with Advanced Security";
    /* The Actions pane's lines: the page's name first, then New Rule; the picked rule's first after the page's six. */
    private static final int NEW_RULE = 1;
    private static final int TOGGLE_RULE = 6;
    private static final int BLOCK_INBOUND = 2;
    private static final int MONITORING = 2;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FRAMES_10 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10");

    private FramesFirewallClientTests() {
    }

    @ClientTest(timeoutTicks = 2000)
    public static void framesFirewall_makesARuleTurnsItOffAndBlocksInbound(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_10);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen("jsc:frames_firewall"))
                .thenWaitUntil(() -> firewall(ctx) != null && firewall(ctx).ready(), SCREEN_WAIT,
                        "the firewall window to open and hear from the computer")
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).linkPoint(NEW_RULE)))
                .thenWaitUntil(() -> firewall(ctx).dialogOpen(), SCREEN_WAIT, "New Rule to open its dialog")
                .then(SETTLE, () -> {
                    ctx.clickDesktop(firewall(ctx).dialogPoint("name"));
                    ctx.type("Telnet");
                })
                .then(SETTLE, () -> {
                    ctx.clickDesktop(firewall(ctx).dialogPoint("port"));
                    ctx.type("23");
                })
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).dialogPoint("action")))
                .thenScreenshot(2, "new-rule")
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).dialogOkPoint()))
                .thenWaitUntil(() -> firewall(ctx).rowNames().equals(List.of("Telnet")), SCREEN_WAIT,
                        "the rule to be listed", () -> "rows " + firewall(ctx).rowNames())
                .thenServer(0, level -> ctx.assertTrue(rules(ctx, level).equals(List.of(new Firewall.Rule("Telnet",
                                Firewall.Direction.IN, PortProtocol.TCP, 23, Firewall.Action.BLOCK,
                                Firewall.Profile.ALL, true))),
                        "the computer's firewall holds the rule made; got " + rules(ctx, level)))
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).rowPoint(0)))
                // The rule picked adds its own links under the page's, with its name over them.
                .then(TOASTS_GONE, () -> ctx.assertTrue(firewall(ctx).rowNames().size() == 1,
                        "the rule is still the one listed"))
                .thenScreenshot(2, "rules")
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).linkPoint(TOGGLE_RULE)))
                .thenWaitUntilServer(level -> !rules(ctx, level).isEmpty() && !rules(ctx, level).getFirst().on(),
                        SCREEN_WAIT, "Disable Rule to turn the rule off", level -> "rules " + rules(ctx, level))
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).pagePoint(MONITORING)))
                .then(SETTLE, () -> ctx.clickDesktop(firewall(ctx).linkPoint(BLOCK_INBOUND)))
                .thenWaitUntilServer(level -> computer(ctx, level).console().firewall().inbound()
                                == Firewall.Action.BLOCK, SCREEN_WAIT, "Block Inbound to set the policy",
                        level -> "policy " + computer(ctx, level).console().firewall().inbound())
                .thenScreenshot(2, "monitoring");
    }

    private static FramesFirewallApp firewall(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, TITLE, FramesFirewallApp.class);
    }

    private static List<Firewall.Rule> rules(final ClientTestContext ctx, final ServerLevel level) {
        return computer(ctx, level).console().firewall().rules();
    }

    /* The computer the test placed; a missing one fails the step instead of letting it pass. */
    private static AbstractComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(COMPUTER)) instanceof AbstractComputerBlockEntity computer) {
            return computer;
        }
        throw new ClientTestFailure("no computer at " + COMPUTER);
    }
}
