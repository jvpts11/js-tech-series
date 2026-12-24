/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * What OpenSouk does on its own (computers/docs/design/teracoin.md, "OpenSouk"), once a second: pays what each site
 * owes from its escrow as soon as the buyers' TRC have reached it, pays the orders of anything else whose three days
 * passed with no dispute, sends again the items an order could not send yet, once its buyer's network is reached, and
 * sends those of an order refunded, or of a listing taken down, home to its seller until they are there.
 */
public final class SoukTicks {

    /** The ticks of a game day. */
    public static final long DAY_TICKS = 24_000L;
    private static final int SECOND = 20;
    private static final int RETRY_SECONDS = 10;

    private SoukTicks() {
    }

    /** Hands the game's bus what this listens to, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, SoukTicks::onServerTick);
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> {
            // What arrived since the last second is heard of before it is forgotten.
            final SoukState souk = SoukState.of(event.getServer());
            souk.sites().forEach(site -> SoukTransfers.settle(event.getServer(), site));
            souk.noteChanges();
            SoukTransfers.clear();
            SoukSessions.clear();
            SoukPayments.forget(0L, true);
        });
    }

    /** Does a second's work at once: what the tick does every second, for the tests. */
    public static void second(final MinecraftServer server, final boolean retry) {
        final long now = server.overworld().getGameTime();
        SoukPayments.forget(now, false);
        final SoukState souk = SoukState.of(server);
        final TeracoinState chains = TeracoinState.of(server);
        for (final SoukSite site : souk.sites()) {
            SoukTransfers.settle(server, site);
            site.releaseDue(now);
            pay(server, chains.chain(), site, now);
            if (retry) {
                deliver(server, site);
            }
        }
        souk.noteChanges();
    }

    private static void onServerTick(final ServerTickEvent.Post event) {
        final int tick = event.getServer().getTickCount();
        if (tick % SECOND == 0) {
            second(event.getServer(), tick % (SECOND * RETRY_SECONDS) == 0);
        }
    }

    /* Pays what the site owes, oldest first, while its escrow holds enough. */
    private static void pay(final MinecraftServer server, final TeracoinChain chain, final SoukSite site,
                            final long now) {
        if (site.escrow().isEmpty()) {
            return;
        }
        for (final SoukSite.Payout payout : site.owed()) {
            if (payout.address().isEmpty() || payout.amount() <= 0L) {
                site.settled(payout);
                continue;
            }
            if (chain.balance(site.escrow()) < payout.amount()) {
                return;
            }
            final String label = new SoukLabel(payout.kind(), payout.order()).written();
            if (chain.send(site.escrow(), site.escrowKey(), payout.address(), payout.amount(), label, now,
                    server.overworld().getDayTime()) == TeracoinChain.SendResult.SENT) {
                site.settled(payout);
                TeracoinState.of(server).setDirty();
            }
        }
    }

    /*
     * Sends again the items of the orders paid for a network that could not be sent to yet, and those of the orders
     * refunded and of the listings closed, back to their sellers.
     */
    private static void deliver(final MinecraftServer server, final SoukSite site) {
        final List<SoukSite.Order> waiting = site.ordersWaiting();
        final List<SoukSite.Order> goingBack = site.ordersGoingBack();
        final List<SoukSite.Listing> goingHome = site.listingsGoingHome();
        if (waiting.isEmpty() && goingBack.isEmpty() && goingHome.isEmpty()) {
            return;
        }
        SoukService.byId(server, site.id()).ifPresent(up -> {
            waiting.forEach(order -> SoukDelivery.toBuyer(up.level(), up, site, order));
            goingBack.forEach(order -> SoukDelivery.toSeller(up.level(), up, site, order));
            goingHome.forEach(listing -> SoukDelivery.home(up.level(), up, site, listing));
        });
    }
}
