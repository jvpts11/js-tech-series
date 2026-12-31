/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.interactor;

import dev.jstech.computers.audio.SoundfoundryShare;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.database.WhereItems;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.ManualLocking;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.ItemStandingPayload;
import dev.jstech.computers.operation.payload.NiSelectPayload;
import dev.jstech.computers.operation.payload.wan.FederationStatePayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/** Tells the Network Interactor's request window how an item stands, and holds some of it by hand for a player. */
public final class ItemStandingPayloads {

    private static final int TICKS_PER_SECOND = 20;

    private ItemStandingPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, ItemStandingPayload.Ask.TYPE, ItemStandingPayload.Ask.STREAM_CODEC,
                ComputerAccess.machine(ItemStandingPayload.Ask::host), ItemStandingPayloads::handle);
        registrar.playToClient(ItemStandingPayload.TYPE, ItemStandingPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        NetworkInteractorApp.acceptStanding(payload)));
    }

    private static void handle(final ItemStandingPayload.Ask asked, final ServerPlayer player,
                               final ServerLevel level) {
        final IComputerTerminalHost host = niHost(player, level, asked.host(), asked.monitor());
        final MainframeBlockEntity mainframe = host == null || host.networkUuid() == null ? null
                : resolveMainframe(level, host.networkUuid());
        if (mainframe == null) {
            return;
        }
        if (asked.network().isEmpty()) {
            if (asked.action() == ItemStandingPayload.Ask.LOCK && asked.amount() > 0L) {
                ManualLocking.lock(mainframe, new HandLocks.Request("", asked.key(), asked.amount(), null,
                        player.getUUID(), player.getGameProfile().getName(), HandLocks.FOREVER), host.hostname());
            } else if (asked.action() == ItemStandingPayload.Ask.UNLOCK) {
                mainframe.unlockType(asked.key());
            }
        }
        PacketDistributor.sendToPlayer(player, of(level, host, mainframe, asked));
    }

    /** How the item asked about stands, for a request made at {@code host}. */
    public static ItemStandingPayload of(final ServerLevel level, final IComputerTerminalHost host,
                                         final MainframeBlockEntity mainframe, final ItemStandingPayload.Ask asked) {
        final StorageKey key = asked.key();
        final long locked = mainframe.lockedTypes().getOrDefault(key, 0L);
        final long free = mainframe.networkIndex().available(key);
        if (!asked.network().isEmpty()) {
            return away(level, host, asked, free);
        }
        final AbstractComputerBlockEntity machine = host instanceof AbstractComputerBlockEntity one ? one : null;
        final DataLink link = machine == null ? null : SoundfoundryShare.ownLink(level, machine);
        final int busy = machine == null || machine.nodeUuid() == null ? 0 : mainframe.pulse().machine(ShortId.of(
                machine.nodeUuid().asString())).map(one -> one.trafficNow() / TICKS_PER_SECOND).orElse(0);
        final List<ItemStandingPayload.Place> where = new ArrayList<>();
        for (final WhereItems.Where row : WhereItems.of(level, mainframe, key)) {
            where.add(new ItemStandingPayload.Place(row.table() + NiSelectPayload.TABLE_MARK + row.server(),
                    row.server(), row.table(), row.qty(), !row.away()));
        }
        where.sort(Comparator.comparingLong(ItemStandingPayload.Place::qty).reversed());
        return new ItemStandingPayload(asked.host(), key, "", free, locked, free, link == null ? 0L
                : link.throughput(), busy, link == null ? "" : link.serializedName(), where);
    }

    /* How it stands on the federated network asked about, or on every one together, each a place of its own. */
    private static ItemStandingPayload away(final ServerLevel level, final IComputerTerminalHost host,
                                            final ItemStandingPayload.Ask asked, final long ours) {
        final StorageKey key = asked.key();
        final boolean all = FederationStatePayload.ALL.equals(asked.network());
        final List<ItemStandingPayload.Place> where = new ArrayList<>();
        long free = 0L;
        long locked = 0L;
        FederationPath way = null;
        for (final FederationPath path : WanFederation.of(level).inPortOrder(host.networkUuid(),
                level.getGameTime())) {
            if (!all && !path.target().asString().equals(asked.network())) {
                continue;
            }
            way = way == null ? path : way;
            final MainframeBlockEntity far = path.allows(WanRight.SEE) ? resolveMainframe(level, path.target()) : null;
            if (far == null) {
                continue;
            }
            final long there = far.networkIndex().available(key);
            free += there;
            locked += far.lockedTypes().getOrDefault(key, 0L);
            if (all) {
                if (there > 0L) {
                    where.add(new ItemStandingPayload.Place(path.target().asString(), NetworkNames.of(
                            level.getServer(), path.target()).orElse(path.target().asString()), Integer.toString(
                            path.out().getFirst().port()), there, path.allows(WanRight.TAKE)));
                }
                continue;
            }
            // What is in a table of theirs is theirs: it is seen and not taken.
            for (final WhereItems.Where row : WhereItems.of(DataWires.homeOf(level, path.target()), far, key)) {
                where.add(new ItemStandingPayload.Place(row.server(), row.server(), row.table(), row.qty(),
                        !row.away() && row.table().equals(ItemStandingPayload.FREE) && path.allows(WanRight.TAKE)));
            }
        }
        return new ItemStandingPayload(asked.host(), key, asked.network(), free, locked, ours, way == null ? 0L
                : way.speed(), 0L, way == null ? "" : way.out().getFirst().line().serializedName(), where);
    }
}
