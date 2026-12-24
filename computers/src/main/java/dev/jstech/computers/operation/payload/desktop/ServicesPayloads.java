/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.client.os.FramesServicesApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.FramesServices;
import dev.jstech.computers.neural.PredictiveForecasts;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The Services window's payloads (computers/docs/design/internet.md): a Frames computer's services asked for and sent,
 * and what is done to one applied as {@code sc} would.
 */
public final class ServicesPayloads {

    /** The verb the Predictive Cache's dialog chooses its forecast model with, the model's name as its word. */
    public static final String FORECAST = "forecast";

    private ServicesPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, ServicesPayload.Request.TYPE, ServicesPayload.Request.STREAM_CODEC,
                ComputerAccess.machineOrFace(ServicesPayload.Request::hostPos),
                (payload, player, level) -> tell(player, level, payload.hostPos()));
        ComputerAccess.accept(registrar, ServicesPayload.Act.TYPE, ServicesPayload.Act.STREAM_CODEC,
                ComputerAccess.machine(ServicesPayload.Act::hostPos), ServicesPayloads::handleAct);
        registrar.playToClient(ServicesPayload.TYPE, ServicesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> FramesServicesApp.accept(payload)));
        registrar.playToClient(ForecastPayload.TYPE, ForecastPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> FramesServicesApp.acceptForecast(payload)));
    }

    private static void handleAct(final ServicesPayload.Act payload, final ServerPlayer player,
                                  final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) {
            if (FORECAST.equals(payload.verb())) {
                final Text refused = PredictiveForecasts.choose(level, machine, payload.arg());
                if (!refused.isEmpty()) {
                    player.displayClientMessage(GameText.component(refused), false);
                }
            } else {
                FramesServices.act(machine, payload.verb(), payload.name(), payload.arg());
            }
        }
        tell(player, level, payload.hostPos());
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host) {
        if (Hosts.at(level, host) instanceof IOsHost machine) {
            PacketDistributor.sendToPlayer(player, new ServicesPayload(host, FramesServices.of(machine)));
            PacketDistributor.sendToPlayer(player, new ForecastPayload(host, PredictiveForecasts.models(level,
                    machine), PredictiveForecasts.current(level, machine)));
        }
    }
}
