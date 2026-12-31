/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.supercomputer;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.client.os.SupercomputerApps;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.SupercomputerAppPayload;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * What the computer does for the windows of the supercomputer's programs: the Weather program, the Seismic Viewer and
 * the Cluster Manager's tabs ask, by their window's number, and the answer goes back to that window.
 */
public final class SupercomputerAppPayloads {

    /* What the Cluster Manager's tabs ask that changes nothing. */
    private static final Set<Integer> CLUSTER_READS = Set.of(ClusterAnswers.JOBS, ClusterAnswers.INVENTORY,
            ClusterAnswers.IMAGES, ClusterAnswers.MONITOR, ClusterAnswers.ALERTS, ClusterAnswers.RESEARCH);

    private SupercomputerAppPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, SupercomputerAppPayload.TYPE, SupercomputerAppPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(SupercomputerAppPayload::hostPos, SupercomputerAppPayloads::reads),
                SupercomputerAppPayloads::handle);
        registrar.playToClient(SupercomputerAppReplyPayload.TYPE, SupercomputerAppReplyPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(SupercomputerAppPayloads::handleReply));
    }

    /** Whether that is only a question for what a window shows, which one on a monitor in the world may ask too. */
    public static boolean reads(final SupercomputerAppPayload asked) {
        return switch (asked.app()) {
            case SupercomputerAppPayload.WEATHER -> asked.action() == WeatherAnswers.OUTLOOK;
            case SupercomputerAppPayload.SEISMIC -> asked.action() != SeismicAnswers.MARK;
            case SupercomputerAppPayload.CLUSTER -> CLUSTER_READS.contains(asked.action());
            default -> false;
        };
    }

    /** What the computer at {@code payload}'s address answers, or null when there is none there to ask. */
    @Nullable
    public static SupercomputerAppReplyPayload answer(final ServerLevel level, final ServerPlayer player,
                                                      final SupercomputerAppPayload payload) {
        final BlockEntity at = Hosts.at(level, payload.hostPos());
        if (!(at instanceof IOsHost host)) {
            return null;
        }
        final NetworkUuid network = host.networkUuid();
        return switch (payload.app()) {
            case SupercomputerAppPayload.WEATHER -> {
                final List<String> rows = WeatherAnswers.answer(level, network,
                        at instanceof AbstractServerHostBlockEntity, payload.action(), payload.arg(), player.getUUID());
                yield rows == null ? null : reply(payload, true, rows, List.of());
            }
            case SupercomputerAppPayload.SEISMIC -> {
                final SeismicAnswers.Answer answer = SeismicAnswers.answer(level, network, host, payload.action(),
                        payload.arg(), player);
                yield answer == null ? null : reply(payload, answer.ok(), answer.rows(), answer.numbers());
            }
            case SupercomputerAppPayload.CLUSTER -> {
                final SeismicAnswers.Answer answer = ClusterAnswers.answer(level, network, host, payload.action(),
                        payload.arg(), player.getUUID());
                yield answer == null ? null : reply(payload, answer.ok(), answer.rows(), answer.numbers());
            }
            default -> null;
        };
    }

    private static void handle(final SupercomputerAppPayload payload, final ServerPlayer player,
                               final ServerLevel level) {
        final SupercomputerAppReplyPayload reply = answer(level, player, payload);
        if (reply != null) {
            PacketDistributor.sendToPlayer(player, reply);
        }
    }

    private static void handleReply(final SupercomputerAppReplyPayload payload, final Player player) {
        SupercomputerApps.accept(payload);
    }

    private static SupercomputerAppReplyPayload reply(final SupercomputerAppPayload payload, final boolean ok,
                                                      final List<String> rows, final List<Integer> numbers) {
        return new SupercomputerAppReplyPayload(payload.window(), payload.app(), payload.action(), ok, rows, numbers);
    }
}
