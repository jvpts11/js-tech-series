/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a Vaultis Coldkey keeps (computers/docs/design/teracoin.md, "The cold wallet"): its Teracoin address, the key
 * that spends from it, which no computer's files ever hold, and the balance it last saw, which its screen shows in the
 * hand.
 *
 * @param address  its Teracoin address
 * @param key      the key that spends from it
 * @param lastSeen the balance it last saw, in hundred-millionths of a TRC
 */
public record ColdkeyData(String address, String key, long lastSeen) {

    /** The letters of a text at most, on the wire. */
    private static final int MOST = 128;

    public static final Codec<ColdkeyData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.STRING.fieldOf("address").forGetter(ColdkeyData::address),
            Codec.STRING.fieldOf("key").forGetter(ColdkeyData::key),
            Codec.LONG.optionalFieldOf("last_seen", 0L).forGetter(ColdkeyData::lastSeen)
    ).apply(builder, ColdkeyData::new));

    public static final StreamCodec<ByteBuf, ColdkeyData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MOST), ColdkeyData::address,
            ByteBufCodecs.stringUtf8(MOST), ColdkeyData::key,
            ByteBufCodecs.VAR_LONG, ColdkeyData::lastSeen,
            ColdkeyData::new);

    /** The same Coldkey having seen {@code balance}. */
    public ColdkeyData seeing(final long balance) {
        return new ColdkeyData(address, key, balance);
    }
}
