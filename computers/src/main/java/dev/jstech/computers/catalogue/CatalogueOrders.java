/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.persistence.SaveLayout;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The orders of the software catalogue on their way, by the player who paid for them
 * (computers/docs/design/survival.md). Each comes down near its player once it is due; one whose player is away, or
 * under no open sky, waits for them.
 */
public final class CatalogueOrders extends SavedData {

    private final Map<UUID, List<CatalogueOrder>> orders = new HashMap<>();

    public static final String DATA_NAME = "jsc_catalogue_orders";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":catalogue_orders");
    private static final Codec<Map<UUID, List<CatalogueOrder>>> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC,
            CatalogueOrder.CODEC.listOf());
    private static final String KEPT = "Orders";
    /* How often the orders due are looked at, in ticks. */
    private static final int LOOKED_EVERY = 20;
    /* Farther than this from the player, in blocks, or this much over or under them, they are told where it lands. */
    private static final double FAR = 20.0;
    private static final int LEVELS_AWAY = 6;

    public CatalogueOrders() {
    }

    public static SavedData.Factory<CatalogueOrders> factory() {
        return new SavedData.Factory<>(CatalogueOrders::new, CatalogueOrders::load);
    }

    /** The server's orders. */
    public static CatalogueOrders get(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    /** Hears the server's ticks, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % LOOKED_EVERY == 0) {
                get(event.getServer()).send(event.getServer());
            }
        });
    }

    /** Keeps {@code order} for the player {@code buyer}. */
    public void add(final UUID buyer, final CatalogueOrder order) {
        orders.computeIfAbsent(buyer, one -> new ArrayList<>()).add(order);
        setDirty();
    }

    /** The orders of the player {@code buyer} still on their way. */
    public List<CatalogueOrder> of(final UUID buyer) {
        return List.copyOf(orders.getOrDefault(buyer, List.of()));
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), orders)
                .resultOrPartial(why -> JsComputers.LOGGER.error("Could not write the catalogue's orders: {}", why))
                .ifPresent(written -> tag.put(KEPT, written));
        return LAYOUT.stamp(tag);
    }

    /* Lets go of the capsule of each order due whose player is there to have it. */
    private void send(final MinecraftServer server) {
        if (orders.isEmpty()) {
            return;
        }
        for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
            final List<CatalogueOrder> theirs = orders.get(player.getUUID());
            if (theirs != null && player.isAlive() && !player.isSpectator()) {
                send(player, player.serverLevel(), theirs);
                if (theirs.isEmpty()) {
                    orders.remove(player.getUUID());
                }
            }
        }
    }

    private void send(final ServerPlayer player, final ServerLevel level, final List<CatalogueOrder> theirs) {
        final long now = level.getGameTime();
        for (int at = 0; at < theirs.size(); at++) {
            final CatalogueOrder order = theirs.get(at);
            if (order.due() > now) {
                continue;
            }
            final BlockPos spot = LandingSpot.near(level, player.blockPosition()).orElse(null);
            if (spot == null) {
                if (!order.told()) {
                    theirs.set(at, order.asTold());
                    setDirty();
                    player.displayClientMessage(GameText.component(CatalogueTexts.WAITS), true);
                }
                continue;
            }
            theirs.remove(at);
            setDirty();
            DeliveryCapsule.launch(level, spot, player.getUUID(), order.disks());
            final boolean near = spot.distToCenterSqr(player.position()) <= FAR * FAR
                    && Math.abs(spot.getY() - player.getBlockY()) <= LEVELS_AWAY;
            player.displayClientMessage(near ? GameText.component(CatalogueTexts.COMING) : GameText.component(
                    CatalogueTexts.COMING_AT.with(spot.getX(), spot.getY(), spot.getZ())), true);
            // One at a time: two capsules let go of at once would be told as one.
            return;
        }
    }

    private static CatalogueOrders load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final CompoundTag tag = LAYOUT.read(saved);
        final CatalogueOrders data = new CatalogueOrders();
        if (tag.contains(KEPT)) {
            CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(KEPT))
                    .resultOrPartial(why -> JsComputers.LOGGER.error("Could not read the catalogue's orders: {}", why))
                    .ifPresent(read -> read.forEach((buyer, list) -> data.orders.put(buyer, new ArrayList<>(list))));
        }
        return data;
    }
}
