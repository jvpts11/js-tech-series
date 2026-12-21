/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.lithography;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the lithography program's Models tab (computers/docs/design/ai.md), the model files on the
 * computer's network a Tallas die could be cast from, and whether the station looked at writes such a die's mask set.
 *
 * @param hostPos the computer the program runs on
 * @param models  the models, by their files' names
 * @param casts   whether the station looked at writes a Tallas die's mask set: an Exa station
 */
public record LithographyModelsPayload(IHostAddress hostPos, List<Row> models, boolean casts)
        implements CustomPacketPayload {

    /** The most models the tab lists. */
    public static final int MOST_MODELS = 64;
    private static final int NAME = 128;

    public static final CustomPacketPayload.Type<LithographyModelsPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "lithography_models"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LithographyModelsPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, LithographyModelsPayload::hostPos,
                    Row.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_MODELS)), LithographyModelsPayload::models,
                    ByteBufCodecs.BOOL, LithographyModelsPayload::casts, LithographyModelsPayload::new);

    public LithographyModelsPayload {
        models = List.copyOf(models.subList(0, Math.min(models.size(), MOST_MODELS)));
    }

    @Override
    public CustomPacketPayload.Type<LithographyModelsPayload> type() {
        return TYPE;
    }

    /**
     * One model the tab lists.
     *
     * @param name       its file's name
     * @param parameters its parameters
     * @param state      whether a die takes it: {@link #FITS}, {@link #TOO_BIG} or {@link #UNTRAINED}
     * @param dieMm2     the die it would be cast into, in square millimetres
     * @param layers     the layers of that die's mask set
     */
    public record Row(String name, long parameters, int state, int dieMm2, int layers) {

        public static final int FITS = 0;
        public static final int TOO_BIG = 1;
        public static final int UNTRAINED = 2;

        public static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(NAME), Row::name, ByteBufCodecs.VAR_LONG, Row::parameters,
                ByteBufCodecs.VAR_INT, Row::state, ByteBufCodecs.VAR_INT, Row::dieMm2, ByteBufCodecs.VAR_INT,
                Row::layers, Row::new);

        public Row {
            name = name.length() > NAME ? name.substring(0, NAME) : name;
        }
    }
}
