/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.interactor;

import dev.jstech.computers.block.part.AbstractBusPart;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.client.os.StorageInsightsApp;
import dev.jstech.computers.database.WhereItems;
import dev.jstech.computers.machine.ItemRecipes;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.ItemDetailPayload;
import dev.jstech.computers.operation.payload.ItemRecipesPayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.RequestItemDetailPayload;
import dev.jstech.computers.operation.payload.RequestItemRecipesPayload;
import dev.jstech.computers.operation.payload.wan.FederationStatePayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/**
 * The payloads that describe one item: how much of it the network holds and where, and the recipes that make or use
 * it.
 */
public final class ItemInfoPayloads {

    private ItemInfoPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestItemDetailPayload.TYPE, RequestItemDetailPayload.STREAM_CODEC,
                ComputerAccess.machine(RequestItemDetailPayload::host), ItemInfoPayloads::handleRequestItemDetail);
        registrar.playToClient(ItemDetailPayload.TYPE, ItemDetailPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(ItemInfoPayloads::handleItemDetail));
        ComputerAccess.accept(registrar, RequestItemRecipesPayload.TYPE, RequestItemRecipesPayload.STREAM_CODEC,
                ComputerAccess.machine(RequestItemRecipesPayload::hostPos), ItemInfoPayloads::handleRequestItemRecipes);
        registrar.playToClient(ItemRecipesPayload.TYPE, ItemRecipesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        NetworkInteractorApp.acceptItemRecipes(payload)));
    }

    private static void handleRequestItemDetail(final RequestItemDetailPayload payload, final ServerPlayer player,
                                                final ServerLevel level) {
        if (payload.item().isEmpty()) {
            return;
        }
        final StorageKey key = StorageKey.of(payload.item());
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        // A computer on no network is answered too, with none of it held: its window would go on loading for ever.
        PacketDistributor.sendToPlayer(player, host == null || host.networkUuid() == null
                ? new ItemDetailPayload(key.stack(1), 0L, List.of(), List.of(), List.of())
                : collectItemDetail(level, host.networkUuid(), key));
    }

    private static void handleItemDetail(final ItemDetailPayload payload, final Player player) {
        StorageInsightsApp.acceptDetail(payload);
    }

    /** One item's detail: the network total, where it is stored, what it makes, and which buses filter it. */
    private static ItemDetailPayload collectItemDetail(final ServerLevel level, final NetworkUuid network,
                                                       final StorageKey key) {
        final NetworkSystem system = NetworkSystem.get(level);
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final long total = storage.count(key);

        // Where it is stored: per storage node that holds any, labelled as the Network tab labels them.
        final List<NetworkItemEntry.StorageShare> stored = new ArrayList<>();
        for (final var share : storage.breakdown(key).entrySet()) {
            if (stored.size() >= ItemDetailPayload.MAX_STORED) {
                break;
            }
            stored.add(new NetworkItemEntry.StorageShare(
                    NetworkInteractorPayloads.serverLabel(system, share.getKey()), share.getValue()));
        }

        // What it makes: the products of any pattern that consumes it as an ingredient.
        final List<ItemStack> uses = new ArrayList<>();
        final Set<StorageKey> seen = new HashSet<>();
        final MainframeBlockEntity mf = resolveMainframe(level, network);
        if (mf != null) {
            for (final var pattern : mf.networkPatterns()) {
                if (uses.size() >= ItemDetailPayload.MAX_USES) {
                    break;
                }
                if (pattern.ingredientTotals().containsKey(key)) {
                    final StorageKey rk = StorageKey.of(pattern.result());
                    if (seen.add(rk)) {
                        uses.add(pattern.result().copy());
                    }
                }
            }
            for (final var proc : mf.networkProcessingPatterns()) {
                if (uses.size() >= ItemDetailPayload.MAX_USES) {
                    break;
                }
                final boolean consumes = proc.inputs().stream().anyMatch(in -> in.key().equals(key));
                final var out = proc.primaryOutput();
                if (consumes && out != null && seen.add(out.key())) {
                    uses.add(out.key().stack(1));
                }
            }
        }

        // Which buses filter it: walk the network's cable positions and read each bus's filter.
        final List<ItemDetailPayload.BusRef> buses = new ArrayList<>();
        for (final BlockPos cablePos : Cables.blocksOf(level, system.connectivity().positionsOf(network))) {
            if (buses.size() >= ItemDetailPayload.MAX_BUSES) {
                break;
            }
            if (!(Loaded.blockEntity(level, cablePos) instanceof CableBlockEntity cable)) {
                continue;
            }
            // The wire carries so many buses at most: one cable's six faces are counted against it too.
            for (final Direction dir : Direction.values()) {
                if (buses.size() < ItemDetailPayload.MAX_BUSES && cable.getPart(dir)
                        instanceof AbstractBusPart bus
                        && bus.filterKeys().contains(key)) {
                    buses.add(new ItemDetailPayload.BusRef(bus.name(), bus.type().text()));
                }
            }
        }
        return new ItemDetailPayload(key.stack(1), total, stored, uses, buses);
    }

    /**
     * Answers the details panel: what makes the item and what uses it, on this network or on the federated one the
     * panel shows.
     */
    private static void handleRequestItemRecipes(final RequestItemRecipesPayload payload, final ServerPlayer player,
                                                 final ServerLevel level) {
        final var host = niHost(player, level, payload.hostPos(), payload.monitorPos());
        if (host == null || host.networkUuid() == null) {
            return;
        }
        final MainframeBlockEntity mainframe = payload.network().isEmpty()
                ? resolveMainframe(level, host.networkUuid())
                : farMainframe(level, host.networkUuid(), payload.network(), payload.key());
        // Where it lies, by database, table and server: for the panel's own network, which holds the tables.
        final List<ItemRecipesPayload.Where> where = new ArrayList<>();
        if (payload.network().isEmpty() && mainframe != null) {
            for (final WhereItems.Where row : WhereItems.of(level, mainframe, payload.key())) {
                where.add(new ItemRecipesPayload.Where(row.table(), row.server(), row.qty(), row.away()));
            }
        }
        PacketDistributor.sendToPlayer(player, new ItemRecipesPayload(payload.hostPos(), payload.key(),
                payload.network(), ItemRecipes.madeBy(mainframe, payload.key(), ItemRecipesPayload.MAX_LINES),
                ItemRecipes.usedIn(mainframe, payload.key(), ItemRecipesPayload.MAX_LINES), where));
    }

    /*
     * The Mainframe of the federated network {@code network} names, reached from {@code home} and letting it see its
     * items or craft there; with every network shown together, the first in the order of the ports that makes
     * {@code key}. Null when none is.
     */
    @Nullable
    private static MainframeBlockEntity farMainframe(final ServerLevel level, final NetworkUuid home,
                                                     final String network, final StorageKey key) {
        final boolean all = FederationStatePayload.ALL.equals(network);
        for (final FederationPath path : WanFederation.of(level).inPortOrder(home, level.getGameTime())) {
            if (!path.allows(WanRight.SEE) && !path.allows(WanRight.CRAFT)
                    || !all && !path.target().asString().equals(network)) {
                continue;
            }
            final MainframeBlockEntity far = resolveMainframe(level, path.target());
            if (far != null && (!all || !ItemRecipes.madeBy(far, key, 1).isEmpty())) {
                return far;
            }
        }
        return null;
    }
}
