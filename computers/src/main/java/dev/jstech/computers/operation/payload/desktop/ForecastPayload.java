/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the forecasting models the Predictive Cache of the computer at {@code hostPos} can load, and the
 * one it has loaded, for its properties dialog (computers/docs/design/ai.md).
 *
 * @param hostPos the computer
 * @param models  the network's trained forecasting models, by name
 * @param current the one loaded on the computer, empty for none
 */
public record ForecastPayload(IHostAddress hostPos, List<String> models, String current)
        implements CustomPacketPayload {

    /** The most models the dialog offers. */
    public static final int MOST_MODELS = 32;
    private static final int NAME = 64;

    public static final CustomPacketPayload.Type<ForecastPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "forecast_models"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ForecastPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, ForecastPayload::hostPos,
            ByteBufCodecs.stringUtf8(NAME).apply(ByteBufCodecs.list(MOST_MODELS)), ForecastPayload::models,
            ByteBufCodecs.stringUtf8(NAME), ForecastPayload::current, ForecastPayload::new);

    public ForecastPayload {
        models = (models.size() > MOST_MODELS ? models.subList(0, MOST_MODELS) : models).stream()
                .map(name -> TextBounds.clip(name, NAME)).toList();
        current = TextBounds.clip(current, NAME);
    }

    @Override
    public CustomPacketPayload.Type<ForecastPayload> type() {
        return TYPE;
    }
}
