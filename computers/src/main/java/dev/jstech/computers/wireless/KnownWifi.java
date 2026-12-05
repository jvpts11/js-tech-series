/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * A Wi-Fi a device was joined to by its player, which it joins again by itself whenever it is in reach, as a phone
 * does at home: the network, and the password it was given, which stops working when the network's changes.
 *
 * @param network  the network's id
 * @param password the password the device was given; empty for an open Wi-Fi
 */
public record KnownWifi(String network, String password) {

    /** The most Wi-Fi networks one device remembers. */
    public static final int MOST = 16;

    public static final Codec<KnownWifi> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("network").forGetter(KnownWifi::network),
            Codec.STRING.optionalFieldOf("password", "").forGetter(KnownWifi::password)
    ).apply(instance, KnownWifi::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, KnownWifi> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(40), KnownWifi::network,
            ByteBufCodecs.stringUtf8(NetworkWifi.MOST_PASSWORD), KnownWifi::password,
            KnownWifi::new);
}
