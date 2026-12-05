/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.jei.payload;

import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.PatternStudioPayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers and handles the payloads the recipe-viewer integration sends: a recipe dropped into the Pattern
 * Studio's bench or machine draft. This class has no dependency on the viewer's types and is always loaded;
 * the payloads are only ever sent by the viewer plugin, which exists only when the viewer is installed.
 */
@TextHolder
public final class JeiPayloads {

    private static final TextKey PLACED_ON_BENCH =
            TextKey.of("jsc.pattern_studio.placed_on_bench", "Recipe placed on the bench");
    private static final TextKey PLACED_IN_MACHINE_DRAFT =
            TextKey.of("jsc.pattern_studio.placed_in_machine_draft", "Recipe placed in the machine draft");

    private JeiPayloads() {
    }

    /** Hands the mod's bus the payloads, once, from the mod's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, JeiPayloads::register);
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        ComputerAccess.accept(registrar, SetPatternPayload.TYPE, SetPatternPayload.STREAM_CODEC,
                ComputerAccess.machine(SetPatternPayload::host), JeiPayloads::handleSetPattern);
        ComputerAccess.accept(registrar, SetProcessingPatternPayload.TYPE, SetProcessingPatternPayload.STREAM_CODEC,
                ComputerAccess.machine(SetProcessingPatternPayload::host), JeiPayloads::handleSetProcessingPattern);
    }

    private static void handleSetPattern(final SetPatternPayload payload, final ServerPlayer player,
                                         final ServerLevel level) {
        // The host is resolved through the monitor the player is at, never from the position alone.
        final IOsHost host = PatternStudioPayloads.studioHost(player, level, payload.host(), payload.monitorPos());
        if (host == null) {
            return;
        }
        PatternStudioPayloads.applyBenchGrid(host, level, payload.grid(), payload.recipeId());
        PacketDistributor.sendToPlayer(player,
                PatternStudioPayloads.buildState(level, host, PLACED_ON_BENCH.text(), 0));
    }

    private static void handleSetProcessingPattern(final SetProcessingPatternPayload payload,
                                                   final ServerPlayer player, final ServerLevel level) {
        final IOsHost host = PatternStudioPayloads.studioHost(player, level, payload.host(), payload.monitorPos());
        if (host == null) {
            return;
        }
        PatternStudioPayloads.applyProcessingCells(host, payload.inputs(), payload.outputs(), payload.chances(),
                payload.tools());
        PacketDistributor.sendToPlayer(player,
                PatternStudioPayloads.buildState(level, host, PLACED_IN_MACHINE_DRAFT.text(), 1));
    }
}
