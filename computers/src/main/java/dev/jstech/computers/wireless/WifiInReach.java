/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * One Wi-Fi network in reach of a phone, a tablet or a computer with a Wi-Fi card, as its Wi-Fi picker lists it
 * (computers/docs/design/wireless.md).
 *
 * @param network   its id
 * @param name      what it is called
 * @param secured   whether it asks for a password
 * @param signal    how strong its signal is here, in whole percent
 * @param known     whether the device was joined to it before, and joins it by itself
 * @param connected whether the device is on it now
 */
public record WifiInReach(String network, String name, boolean secured, int signal, boolean known,
                          boolean connected) {

    /** The longest a network's id runs. */
    public static final int MOST_ID = 40;

    public static final StreamCodec<RegistryFriendlyByteBuf, WifiInReach> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MOST_ID), WifiInReach::network,
            ByteBufCodecs.stringUtf8(NetworkWifi.MOST_NAME), WifiInReach::name,
            ByteBufCodecs.BOOL, WifiInReach::secured,
            ByteBufCodecs.VAR_INT, WifiInReach::signal,
            ByteBufCodecs.BOOL, WifiInReach::known,
            ByteBufCodecs.BOOL, WifiInReach::connected,
            WifiInReach::new);

    /** Its signal as bars, one to four, as a picker draws it. */
    public int bars() {
        return barsOf(signal);
    }

    /** A signal of {@code percent} as bars, one to four, as every picker and network icon draws it. */
    public static int barsOf(final int percent) {
        return Math.max(1, Math.min(4, 1 + percent / 26));
    }
}
