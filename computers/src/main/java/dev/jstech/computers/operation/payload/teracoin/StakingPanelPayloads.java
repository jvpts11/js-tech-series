/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.teracoin;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.client.os.StakingPanelApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.teracoin.MiningPools;
import dev.jstech.computers.teracoin.Staking;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.StakingPools;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The Staking Panel's requests (computers/docs/design/teracoin.md, "Ethera"): it shows any of the network's Staking
 * Pools, their stakers and their validators; a pool's settings, its name, its fee and where the fee goes, are changed
 * only from the panel on the pool's own server, which is how a pool is owned, as a Mining Pool is.
 */
public final class StakingPanelPayloads {

    private StakingPanelPayloads() {
    }

    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, StakingPanelRequestPayload.TYPE, StakingPanelRequestPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(StakingPanelRequestPayload::hostPos,
                        asked -> asked.action() == StakingPanelRequestPayload.LOOK), StakingPanelPayloads::handle);
        registrar.playToClient(StakingPanelStatePayload.TYPE, StakingPanelStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> StakingPanelApp.accept(payload)));
    }

    private static void handle(final StakingPanelRequestPayload payload, final ServerPlayer player,
                               final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost host)) {
            return;
        }
        final List<ServerServices.Host> pools = StakingPools.on(level, host.networkUuid());
        final int chosen = pools.isEmpty() ? 0 : Math.max(0, Math.min(payload.pool(), pools.size() - 1));
        if (!pools.isEmpty() && payload.action() != StakingPanelRequestPayload.LOOK
                && MiningPools.ownedFrom(pools.get(chosen), payload.hostPos())) {
            final StakingPool pool = StakingPools.state(level, pools.get(chosen));
            switch (payload.action()) {
                case StakingPanelRequestPayload.SET_FEE -> pool.setFee((int) payload.value());
                case StakingPanelRequestPayload.SET_FEE_ADDRESS -> {
                    // An address with a letter wrong is not taken, and the panel shows the one there was.
                    if (payload.text().isBlank()
                            || TeracoinState.of(level.getServer()).ethera().pays(payload.text().trim())) {
                        pool.setFeeAddress(payload.text());
                    }
                }
                case StakingPanelRequestPayload.RENAME -> pool.rename(payload.text());
                default -> {
                }
            }
            TeracoinState.of(level.getServer()).staking().touched();
            TeracoinState.of(level.getServer()).setDirty();
        }
        PacketDistributor.sendToPlayer(player, state(level, payload.hostPos(), pools, chosen));
    }

    private static StakingPanelStatePayload state(final ServerLevel level, final IHostAddress hostPos,
                                                  final List<ServerServices.Host> pools, final int chosen) {
        final TeracoinState state = TeracoinState.of(level.getServer());
        final Staking staking = state.staking();
        final long now = level.getServer().overworld().getGameTime();
        final List<String> names = new ArrayList<>();
        for (final ServerServices.Host pool : pools) {
            names.add(StakingPools.state(level, pool).shownName());
        }
        final int rate = (int) Math.round(staking.rateWithProposals() * 10_000);
        if (pools.isEmpty()) {
            return new StakingPanelStatePayload(hostPos, names, 0, StakingPanelStatePayload.Pool.NONE,
                    Staking.epochOf(now), Staking.slotOf(now), staking.onChainCount(), rate);
        }
        final ServerServices.Host at = pools.get(chosen);
        final StakingPool pool = StakingPools.state(level, at);
        final long total = pool.staked();
        final List<StakingPanelStatePayload.Staker> stakers = new ArrayList<>();
        for (final Map.Entry<String, Long> one : pool.stakes().entrySet()) {
            boolean leaving = false;
            for (final StakingPool.Leaving waiting : pool.leaving()) {
                leaving |= waiting.address().equals(one.getKey());
            }
            stakers.add(new StakingPanelStatePayload.Staker(one.getKey(), playerOf(level, state, one.getKey()),
                    one.getValue(), total <= 0L ? 0 : (int) (one.getValue() * 1000L / total),
                    pool.earnedBy(one.getKey()), leaving));
        }
        final List<StakingPanelStatePayload.Row> rows = new ArrayList<>();
        for (final int index : pool.validators()) {
            final Validator one = staking.validator(index);
            if (one != null) {
                rows.add(new StakingPanelStatePayload.Row(one.number(), one.index(), one.balance(),
                        one.status().id(), one.uptimePermille(), one.lastReward()));
            }
        }
        return new StakingPanelStatePayload(hostPos, names, chosen, new StakingPanelStatePayload.Pool(
                pool.shownName(), StakingPools.server(at), StakingPools.address(level, at.machine()), at.hostname(),
                MiningPools.ownedFrom(at, hostPos), pool.feePermille(), pool.feeAddress(), total, pool.pooled(),
                pool.feesEarned(), stakers, rows), Staking.epochOf(now), Staking.slotOf(now), staking.onChainCount(),
                rate);
    }

    /* The player who made the wallet of {@code address}, by name, when the server knows them. */
    private static String playerOf(final ServerLevel level, final TeracoinState state, final String address) {
        final UUID owner = state.ownerOf(address);
        if (owner == null || level.getServer().getProfileCache() == null) {
            return "";
        }
        return level.getServer().getProfileCache().get(owner).map(GameProfile::getName).orElse("");
    }
}
