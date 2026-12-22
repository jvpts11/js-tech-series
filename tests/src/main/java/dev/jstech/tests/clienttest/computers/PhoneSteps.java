/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.portable.MobileSession;
import dev.jstech.computers.client.portable.MobileTap;
import dev.jstech.computers.client.portable.PortableScreen;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.Portables;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWifi;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The steps a client test takes with a telephone: handed over, joined to the Wi-Fi, held up, tapped and put down. */
public final class PhoneSteps {

    private static final int SETTLE = 6;
    private static final int WAIT = 200;

    private PhoneSteps() {
    }

    /** Puts {@code devices} in the hotbar, one a slot, and joins each to the Wi-Fi in reach; nothing slides. */
    public static ClientTestContext give(final ClientTestContext ctx, final List<? extends Item> devices) {
        return ctx.then(SETTLE, () -> {
                    for (int slot = 0; slot < devices.size(); slot++) {
                        ctx.give(slot, new ItemStack(devices.get(slot)));
                    }
                })
                .thenWaitUntilServer(level -> TestWifi.pickInReachForAll(ctx.serverPlayer()), WAIT,
                        "every device to know the Wi-Fi in reach", level -> "the access point gives no network")
                .then(0, () -> MotionClock.setReduced(true));
    }

    /** Takes the device in the hotbar's slot {@code slot}, waits for its start and holds it up, unlocked. */
    public static ClientTestContext raise(final ClientTestContext ctx, final int slot) {
        return ctx.then(0, () -> ctx.selectHotbar(slot))
                .thenWaitUntil(() -> ready(ctx), WAIT, "the device to finish its start")
                .then(2, () -> Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                        .useItem(ctx.player(), InteractionHand.MAIN_HAND))
                .thenAwaitScreen(PortableScreen.class, WAIT)
                .then(SETTLE, () -> tap(ctx, MobileTap.UNLOCK));
    }

    /** Puts the device held up down again. */
    public static ClientTestContext put(final ClientTestContext ctx) {
        return ctx.then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE)).thenAwaitNoScreen(WAIT);
    }

    /** Taps {@code tap} on the device held up. */
    public static void tap(final ClientTestContext ctx, final MobileTap tap) {
        session(ctx).tap(tap, PacketDistributor::sendToServer);
    }

    public static MobileSession session(final ClientTestContext ctx) {
        return PortableViews.session(device(ctx));
    }

    /** The device in the player's main hand. */
    public static UUID device(final ClientTestContext ctx) {
        return Objects.requireNonNull(Portables.id(ctx.player().getMainHandItem()), "a device carried");
    }

    private static boolean ready(final ClientTestContext ctx) {
        final ItemStack held = ctx.player().getMainHandItem();
        return held.getItem() instanceof PortableItem && PortableBoot.stage(Portables.onSince(held),
                ctx.mc().level.getGameTime()) == PortableBoot.Stage.READY;
    }
}
