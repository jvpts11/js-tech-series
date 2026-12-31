/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.catalogue.Catalogue;
import dev.jstech.computers.catalogue.CatalogueContent;
import dev.jstech.computers.catalogue.CatalogueOrders;
import dev.jstech.computers.catalogue.DeliveryRocket;
import dev.jstech.computers.catalogue.Payment;
import dev.jstech.computers.catalogue.RocketFlight;
import dev.jstech.computers.client.catalogue.CatalogueScreen;
import dev.jstech.computers.gui.layout.CatalogueLayout;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * The software catalogue as a player uses it: opened from the hand, its numbers turned through, an order written in
 * what it is paid with and sent; and the rocket it comes down in, pictured from its fire in the sky to its climb.
 */
public final class CatalogueClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 80;
    private static final BlockPos STANDS = new BlockPos(4, 2, 1);
    private static final BlockPos LANDS = new BlockPos(6, 2, 10);
    /* How high up the rocket its pictures are aimed, in blocks. */
    private static final double LOOKS_AT = 3.0;

    private CatalogueClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void catalogue_isReadAndSendsAnOrder(final ClientTestContext ctx) {
        ctx.thenGive(0, new ItemStack(CatalogueContent.CATALOGUE.get()))
                .thenTeleport(SETTLE, STANDS, Direction.SOUTH)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .then(SETTLE, () -> ctx.mc().gameMode.useItem(ctx.player(), InteractionHand.MAIN_HAND))
                .thenAwaitScreen(CatalogueScreen.class, WAIT)
                .thenScreenshot(SETTLE, "catalogue-first")
                .then(1, () -> press(ctx, CatalogueLayout.cellX(3), CatalogueLayout.cellY(3)))
                .then(1, () -> press(ctx, CatalogueLayout.ADD_X, CatalogueLayout.COMES_Y))
                .then(1, () -> press(ctx, CatalogueLayout.cellX(1), CatalogueLayout.cellY(1)))
                .then(1, () -> press(ctx, CatalogueLayout.ADD_X, CatalogueLayout.COMES_Y))
                .then(1, () -> press(ctx, CatalogueLayout.ADD_X, CatalogueLayout.COMES_Y))
                .then(1, () -> press(ctx, CatalogueLayout.payX(1), CatalogueLayout.PAY_Y))
                .then(1, () -> {
                    final CatalogueScreen open = ctx.screen(CatalogueScreen.class);
                    ctx.assertTrue(open.lines().size() == 2 && open.lines().getLast().count() == 2,
                            "one of the first and two of the second: " + open.lines());
                    ctx.assertEquals(Payment.IRON, open.pays(), "paid for in iron");
                })
                .thenScreenshot(SETTLE, "catalogue-order-in-iron")
                .then(1, () -> press(ctx, CatalogueLayout.WIDTH, CatalogueLayout.tabY(1)))
                .thenScreenshot(SETTLE, "catalogue-legacy")
                .then(1, () -> press(ctx, CatalogueLayout.payX(2), CatalogueLayout.PAY_Y))
                .then(1, () -> press(ctx, CatalogueLayout.WIDTH, CatalogueLayout.tabY(4)))
                .thenScreenshot(SETTLE, "catalogue-advanced-in-diamonds")
                .then(1, () -> press(ctx, CatalogueLayout.WIDTH, CatalogueLayout.tabY(5)))
                .thenScreenshot(SETTLE, "catalogue-exa")
                .then(1, () -> ctx.assertEquals(Catalogue.numbers().size() - 1,
                        ctx.screen(CatalogueScreen.class).number(), "the last number is open"))
                .then(1, () -> press(ctx, CatalogueLayout.SEND_X, CatalogueLayout.SEND_Y))
                .thenAwaitNoScreen(WAIT)
                .thenWaitUntilServer(level -> CatalogueOrders.get(level.getServer())
                                .of(ctx.serverPlayer().getUUID()).size() == 1, WAIT, "the order to be on its way",
                        level -> "none came");
    }

    @ClientTest(timeoutTicks = 1_100)
    public static void rocket_comesDownOpensAndClimbsAway(final ClientTestContext ctx) {
        final DeliveryRocket[] rocket = new DeliveryRocket[1];
        ctx.thenGive(0).thenTeleport(SETTLE, STANDS, Direction.SOUTH)
                .then(SETTLE, () -> ctx.mc().options.hideGui = true)
                .thenServer(SETTLE, level -> rocket[0] = DeliveryRocket.launch(level, ctx.abs(LANDS),
                        ctx.serverPlayer().getUUID(), List.of(InstallerStacks.forProgram(
                                ResourceLocation.fromNamespaceAndPath("jsc", "snake")))));
        for (final int age : new int[] {14, 34, 46, 62, 78, 92, 101, 108, 126, 152}) {
            at(ctx, age, false, "rocket-" + age);
        }
        ctx.thenServer(1, level -> ctx.assertTrue(rocket[0].take(ctx.serverPlayer()), "its parcel is taken"));
        for (final int since : new int[] {14, 26, 50, 66, 84}) {
            at(ctx, since, true, "rocket-taken-" + since);
        }
        ctx.then(1, () -> ctx.mc().options.hideGui = false)
                .thenWaitUntilServer(level -> rocket[0].isRemoved(), 200, "the rocket to be gone",
                        level -> "it is there");
    }

    /* Looks at the rocket until it is so old, or so long without its parcel, and takes its picture. */
    private static void at(final ClientTestContext ctx, final int ticks, final boolean taken, final String label) {
        ctx.thenWaitUntil(() -> {
            final DeliveryRocket seen = seen(ctx);
            if (seen == null) {
                return false;
            }
            ctx.lookAt(seen.position().add(0.0, LOOKS_AT, 0.0));
            return (taken ? seen.taken(0) : seen.age(0)) >= ticks;
        }, RocketFlight.GONE + RocketFlight.OPEN, label).then(0, () -> ctx.screenshot(label));
    }

    /* The rocket as the player's own game has it. */
    private static DeliveryRocket seen(final ClientTestContext ctx) {
        for (final Entity entity : ctx.mc().level.entitiesForRendering()) {
            if (entity instanceof DeliveryRocket rocket) {
                return rocket;
            }
        }
        return null;
    }

    /* Presses the catalogue just inside the place at {@code x}, {@code y} of its layout. */
    private static void press(final ClientTestContext ctx, final int x, final int y) {
        final CatalogueScreen open = ctx.screen(CatalogueScreen.class);
        final int left = (open.width - CatalogueLayout.WIDTH - CatalogueLayout.TAB_W - CatalogueLayout.TAB_OUT) / 2;
        final int top = (open.height - CatalogueLayout.HEIGHT) / 2;
        ctx.click(left + x + 4, top + y + 4);
    }
}
