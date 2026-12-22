/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.text.TextBounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The machine a pair of augmented reality glasses leads its wearer to (computers/docs/design/peripherals.md), chosen
 * in the Network Manager.
 *
 * @param at   where it stands
 * @param node its node on the network
 * @param name what it is called
 */
public record GlassesMark(GlobalPos at, String node, String name) {

    private static final int MOST_NODE = 64;
    private static final int MOST_NAME = 64;

    public static final Codec<GlassesMark> CODEC = RecordCodecBuilder.create(i -> i.group(
            GlobalPos.CODEC.fieldOf("at").forGetter(GlassesMark::at),
            Codec.STRING.fieldOf("node").forGetter(GlassesMark::node),
            Codec.STRING.fieldOf("name").forGetter(GlassesMark::name)).apply(i, GlassesMark::new));
    public static final StreamCodec<ByteBuf, GlassesMark> STREAM_CODEC = StreamCodec.composite(
            GlobalPos.STREAM_CODEC, GlassesMark::at,
            ByteBufCodecs.stringUtf8(MOST_NODE), GlassesMark::node,
            ByteBufCodecs.stringUtf8(MOST_NAME * 3), GlassesMark::name,
            GlassesMark::new);

    public GlassesMark {
        name = TextBounds.clip(name, MOST_NAME);
    }
}
