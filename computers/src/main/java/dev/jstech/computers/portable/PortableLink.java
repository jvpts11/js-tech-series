/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.id.StableCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The link a portable is on while an access point reaches it, as its item carries it for its tooltip and its system:
 * the network by the name it was given (its short id while it has none), the access point's name, the Wi-Fi the link
 * goes at, the older of the device's and the
 * access point's, and the name of the Wi-Fi it is on, which its settings show as a phone's do.
 */
public record PortableLink(String network, String accessPoint, WirelessStandard speed, String wifi) {

    /** The longest name either end goes by. */
    public static final int MOST_NAME = 32;
    public static final Codec<PortableLink> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("network").forGetter(PortableLink::network),
            Codec.STRING.fieldOf("access_point").forGetter(PortableLink::accessPoint),
            StableCodecs.byName(WirelessStandard.class).fieldOf("speed").forGetter(PortableLink::speed),
            Codec.STRING.optionalFieldOf("wifi", "").forGetter(PortableLink::wifi)
    ).apply(i, PortableLink::new));
    public static final StreamCodec<ByteBuf, PortableLink> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MOST_NAME), PortableLink::network,
            ByteBufCodecs.stringUtf8(MOST_NAME), PortableLink::accessPoint,
            ByteBufCodecs.stringUtf8(MOST_NAME).map(WirelessStandard::byName, WirelessStandard::serializedName),
            PortableLink::speed,
            ByteBufCodecs.stringUtf8(MOST_NAME), PortableLink::wifi,
            PortableLink::new);

    /** The name of the Wi-Fi it is on; the access point's, for a link made before Wi-Fi had names. */
    public String shownName() {
        return wifi.isEmpty() ? accessPoint : wifi;
    }
}
