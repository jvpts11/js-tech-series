/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.teracoin;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.teracoin.Validator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A Staking Panel's whole state, as the network answers every request: the network's staking pools by name, the one
 * shown with its stakers and validators, and Ethera's line: the epoch and slot, the validators on the chain and the
 * yearly rate in hundredths of a percent.
 */
public record StakingPanelStatePayload(IHostAddress hostPos, List<String> pools, int chosen, Pool pool, long epoch,
                                       int slot, int onChain, int rateBasis) implements CustomPacketPayload {

    /** The most of each list sent. */
    public static final int MOST_POOLS = 16;
    public static final int MOST_STAKERS = 64;
    public static final int MOST_VALIDATORS = 64;
    private static final int MOST_TEXT = 128;

    public static final CustomPacketPayload.Type<StakingPanelStatePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "staking_panel_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StakingPanelStatePayload> STREAM_CODEC =
            StreamCodec.of(StakingPanelStatePayload::write, StakingPanelStatePayload::read);

    public StakingPanelStatePayload {
        pools = List.copyOf(pools.size() > MOST_POOLS ? pools.subList(0, MOST_POOLS) : pools);
    }

    @Override
    public CustomPacketPayload.Type<StakingPanelStatePayload> type() {
        return TYPE;
    }

    private static String clip(final String text) {
        return text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final StakingPanelStatePayload payload) {
        IHostAddress.write(buf, payload.hostPos);
        buf.writeVarInt(payload.pools.size());
        for (final String name : payload.pools) {
            buf.writeUtf(clip(name), MOST_TEXT);
        }
        buf.writeVarInt(payload.chosen);
        final Pool pool = payload.pool;
        buf.writeUtf(clip(pool.name()), MOST_TEXT);
        buf.writeUtf(clip(pool.server()), MOST_TEXT);
        buf.writeUtf(clip(pool.serverAddress()), MOST_TEXT);
        buf.writeUtf(clip(pool.hostname()), MOST_TEXT);
        buf.writeBoolean(pool.yours());
        buf.writeVarInt(pool.feePermille());
        buf.writeUtf(clip(pool.feeAddress()), MOST_TEXT);
        buf.writeVarLong(pool.staked());
        buf.writeVarLong(pool.pooled());
        buf.writeVarLong(pool.feesEarned());
        final List<Staker> stakers = pool.stakers().subList(0, Math.min(MOST_STAKERS, pool.stakers().size()));
        buf.writeVarInt(stakers.size());
        for (final Staker staker : stakers) {
            buf.writeUtf(clip(staker.address()), MOST_TEXT);
            buf.writeUtf(clip(staker.player()), MOST_TEXT);
            buf.writeVarLong(staker.staked());
            buf.writeVarInt(staker.sharePermille());
            buf.writeVarLong(staker.earned());
            buf.writeBoolean(staker.leaving());
        }
        final List<Row> rows = pool.validators().subList(0, Math.min(MOST_VALIDATORS, pool.validators().size()));
        buf.writeVarInt(rows.size());
        for (final Row row : rows) {
            buf.writeVarInt(row.number());
            buf.writeVarInt(row.index());
            buf.writeVarLong(row.balance());
            buf.writeVarInt(row.status());
            buf.writeVarInt(row.uptimePermille());
            buf.writeLong(row.lastReward());
        }
        buf.writeVarLong(payload.epoch);
        buf.writeVarInt(payload.slot);
        buf.writeVarInt(payload.onChain);
        buf.writeVarInt(payload.rateBasis);
    }

    private static StakingPanelStatePayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.read(buf);
        final int poolCount = Math.min(MOST_POOLS, buf.readVarInt());
        final List<String> pools = new ArrayList<>(poolCount);
        for (int i = 0; i < poolCount; i++) {
            pools.add(buf.readUtf(MOST_TEXT));
        }
        final int chosen = buf.readVarInt();
        final String name = buf.readUtf(MOST_TEXT);
        final String server = buf.readUtf(MOST_TEXT);
        final String serverAddress = buf.readUtf(MOST_TEXT);
        final String hostname = buf.readUtf(MOST_TEXT);
        final boolean yours = buf.readBoolean();
        final int fee = buf.readVarInt();
        final String feeAddress = buf.readUtf(MOST_TEXT);
        final long staked = buf.readVarLong();
        final long pooled = buf.readVarLong();
        final long fees = buf.readVarLong();
        final int stakerCount = Math.min(MOST_STAKERS, buf.readVarInt());
        final List<Staker> stakers = new ArrayList<>(stakerCount);
        for (int i = 0; i < stakerCount; i++) {
            stakers.add(new Staker(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarLong(),
                    buf.readVarInt(), buf.readVarLong(), buf.readBoolean()));
        }
        final int rowCount = Math.min(MOST_VALIDATORS, buf.readVarInt());
        final List<Row> rows = new ArrayList<>(rowCount);
        for (int i = 0; i < rowCount; i++) {
            rows.add(new Row(buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt(), buf.readVarInt(),
                    buf.readLong()));
        }
        return new StakingPanelStatePayload(hostPos, pools, chosen, new Pool(name, server, serverAddress, hostname,
                yours, fee, feeAddress, staked, pooled, fees, stakers, rows), buf.readVarLong(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt());
    }

    /**
     * The pool shown: its name, its server, the server's address and the name it goes by on the network, whether the
     * panel runs on that server (which is how a pool is owned), its fee and where it goes, what is staked in it, what
     * it pools and has not yet staked, what its fee has paid, its stakers and its validators.
     */
    public record Pool(String name, String server, String serverAddress, String hostname, boolean yours,
                       int feePermille, String feeAddress, long staked, long pooled, long feesEarned,
                       List<Staker> stakers, List<Row> validators) {

        /** No pool on the network. */
        public static final Pool NONE = new Pool("", "", "", "", false, 0, "", 0L, 0L, 0L, List.of(), List.of());

        public Pool {
            stakers = List.copyOf(stakers);
            validators = List.copyOf(validators);
        }

        /** Whether a pool is shown. */
        public boolean any() {
            return !server.isEmpty();
        }

        /** The validators active now. */
        public int active() {
            int count = 0;
            for (final Row row : validators) {
                count += row.status() == Validator.Status.ACTIVE.id() ? 1 : 0;
            }
            return count;
        }
    }

    /**
     * A staker: its address, the player who made its wallet when known, what it staked, its share in thousandths,
     * what it earned, and whether it waits to be paid back.
     */
    public record Staker(String address, String player, long staked, int sharePermille, long earned,
                         boolean leaving) {
    }

    /** One of the pool's validators: its number in the pool and on the chain, its balance, status and uptime. */
    public record Row(int number, int index, long balance, int status, int uptimePermille, long lastReward) {
    }
}
