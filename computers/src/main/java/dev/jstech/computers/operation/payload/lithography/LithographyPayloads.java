/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.lithography;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.LithoKeys;
import dev.jstech.computers.client.os.LithographyApp;
import dev.jstech.computers.lithography.LithographyDesk;
import dev.jstech.computers.lithography.ModelCasting;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The lithography program's window (computers/docs/design/survival.md, "Masks"): it asks its computer for a look at a
 * station linked to it, or has the station write a mask, and is answered with what it shows.
 */
public final class LithographyPayloads {

    /* How a cast names the model it asks for: its place on the Models tab after this. */
    private static final String MODEL_PATH = "model/";

    private LithographyPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, LithographyRequestPayload.TYPE, LithographyRequestPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(LithographyRequestPayload::hostPos,
                        asked -> asked.action() == LithographyRequestPayload.LOOK), LithographyPayloads::handle);
        registrar.playToClient(LithographyStatePayload.TYPE, LithographyStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> {
                    LithographyApp.accept(payload);
                    LithoKeys.accept(payload);
                }));
        registrar.playToClient(LithographyModelsPayload.TYPE, LithographyModelsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> LithographyApp.acceptModels(payload)));
    }

    private static void handle(final LithographyRequestPayload payload, final ServerPlayer player,
                               final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity computer)) {
            return;
        }
        final Text leftOut = leftOut(level, computer, payload);
        final Optional<TextKey> refused = !leftOut.isEmpty() ? Optional.empty() : switch (payload.action()) {
            case LithographyRequestPayload.WRITE -> LithographyDesk.write(level, computer, payload.station(),
                    payload.mask());
            case LithographyRequestPayload.CAST -> ModelCasting.cast(level, computer, payload.station(),
                    modelIndex(payload.mask()));
            case LithographyRequestPayload.LOOK_OVER -> {
                ModelCasting.lookOver(level, computer);
                yield Optional.empty();
            }
            default -> Optional.empty();
        };
        PacketDistributor.sendToPlayer(player, new LithographyModelsPayload(payload.hostPos(),
                ModelCasting.rows(level, computer),
                ModelCasting.casts(LithographyDesk.stationAt(level, computer, payload.station()))));
        PacketDistributor.sendToPlayer(player, new LithographyStatePayload(payload.hostPos(),
                LithographyDesk.look(level, computer, payload.station()),
                refused.map(TextKey::text).orElse(leftOut), refused.isPresent() || !leftOut.isEmpty()));
    }

    /* What the program says of the part an action needs and its setup left out; empty when nothing is missing. */
    private static Text leftOut(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                final LithographyRequestPayload payload) {
        final String part = switch (payload.action()) {
            case LithographyRequestPayload.CAST -> ProgramParts.MODELS;
            case LithographyRequestPayload.WRITE -> switch (LithographyDesk.look(level, computer, payload.station())
                    .machine()) {
                case MOULDER -> ProgramParts.MOULDS;
                case PRINTER -> ProgramParts.FILMS;
                case STATION -> "";
            };
            default -> "";
        };
        return part.isEmpty() || PartSetup.has(computer, ProgramParts.LITHOGRAPHY, part) ? Text.EMPTY
                : PartSetup.leftOut(ProgramParts.LITHOGRAPHY, part);
    }

    /** The id a model listed {@code index}th on the Models tab is asked for by. */
    public static ResourceLocation modelId(final int index) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, MODEL_PATH + index);
    }

    /* The model's place a cast asks for, read off its id; -1 for an id that names none. */
    private static int modelIndex(final ResourceLocation id) {
        final String path = id.getPath();
        if (!path.startsWith(MODEL_PATH)) {
            return -1;
        }
        try {
            return Integer.parseInt(path.substring(MODEL_PATH.length()));
        } catch (final NumberFormatException notAPlace) {
            return -1;
        }
    }
}
