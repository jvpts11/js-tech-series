/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.weather.cycle.Sky;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a portable's Weather app shows (computers/docs/design/wireless.md): the sky and the air where
 * it is, and the spells its network's forecast sees coming, worked out by the network's last weather job or, without
 * one, by the network's own computers a few hours ahead.
 *
 * @param device  the device's id
 * @param place   the name of the biome it is in
 * @param celsius the air's temperature there
 * @param sky     the sky over it now
 * @param joined  whether it is on a network, which its forecast comes from
 * @param by      the supercomputer whose job worked the forecast out, empty for none
 * @param dayTime the world's time of the forecast's first tick
 * @param reach   how far the forecast sees, in ticks
 * @param spells  its spells, in ticks from its first
 */
public record PortableWeatherPayload(UUID device, Text place, int celsius, Sky sky, boolean joined, String by,
                                     long dayTime, int reach, List<WeatherDays.Spell> spells)
        implements CustomPacketPayload {

    /** The most spells told, more than ten days of weather have. */
    public static final int MOST_SPELLS = 64;
    private static final int MOST_NAME = 64;

    public static final CustomPacketPayload.Type<PortableWeatherPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_weather"));

    private static final StreamCodec<ByteBuf, Sky> SKY = ByteBufCodecs.idMapper(PortableWeatherPayload::sky,
            PortableWeatherPayload::number);
    private static final StreamCodec<ByteBuf, WeatherDays.Spell> SPELL = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WeatherDays.Spell::from,
            ByteBufCodecs.VAR_INT, WeatherDays.Spell::to,
            SKY, WeatherDays.Spell::sky,
            ByteBufCodecs.VAR_INT, WeatherDays.Spell::sure,
            WeatherDays.Spell::new);

    public static final StreamCodec<ByteBuf, PortableWeatherPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                UUIDUtil.STREAM_CODEC.encode(buf, p.device());
                TextCodecs.STREAM_CODEC.encode(buf, p.place());
                ByteBufCodecs.VAR_INT.encode(buf, p.celsius());
                SKY.encode(buf, p.sky());
                ByteBufCodecs.BOOL.encode(buf, p.joined());
                ByteBufCodecs.stringUtf8(MOST_NAME).encode(buf, p.by());
                ByteBufCodecs.VAR_LONG.encode(buf, p.dayTime());
                ByteBufCodecs.VAR_INT.encode(buf, p.reach());
                SPELL.apply(ByteBufCodecs.list(MOST_SPELLS)).encode(buf, p.spells());
            },
            buf -> new PortableWeatherPayload(UUIDUtil.STREAM_CODEC.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), SKY.decode(buf), ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.stringUtf8(MOST_NAME).decode(buf), ByteBufCodecs.VAR_LONG.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), SPELL.apply(ByteBufCodecs.list(MOST_SPELLS)).decode(buf)));

    public PortableWeatherPayload {
        spells = List.copyOf(spells.subList(0, Math.min(MOST_SPELLS, spells.size())));
    }

    @Override
    public CustomPacketPayload.Type<PortableWeatherPayload> type() {
        return TYPE;
    }

    /* The sky of that number; clear for one there is not. */
    private static Sky sky(final int number) {
        return switch (number) {
            case 1 -> Sky.RAIN;
            case 2 -> Sky.THUNDER;
            default -> Sky.CLEAR;
        };
    }

    private static int number(final Sky sky) {
        return switch (sky) {
            case CLEAR -> 0;
            case RAIN -> 1;
            case THUNDER -> 2;
        };
    }
}
