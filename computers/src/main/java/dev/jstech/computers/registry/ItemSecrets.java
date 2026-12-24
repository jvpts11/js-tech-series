/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.registry;

import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.computers.wireless.KnownWifi;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * What an item carries that no player's game is told: the key of a Vaultis Coldkey, and the Wi-Fi passwords a device
 * remembers. An item's components go to everybody who sees it, held, framed or dropped, so in the place of each secret
 * goes a sign that means something to this server alone, and only until it stops.
 *
 * <p>The sign is there for what comes back: a creative player's game sends the items of their inventory to the server
 * as it knows them, and the server puts each secret back where its sign is, so that moving a Coldkey in creative mode
 * never empties it. What is saved is the secret itself, as it always was.
 */
public final class ItemSecrets {

    /** A Coldkey's data on the wire: its address and what it last saw, never the key that spends from it. */
    static final StreamCodec<ByteBuf, ColdkeyData> COLDKEY = ColdkeyData.STREAM_CODEC.map(
            data -> new ColdkeyData(data.address(), secretOf(data.key()), data.lastSeen()),
            data -> new ColdkeyData(data.address(), signOf(data.key()), data.lastSeen()));
    /** A Wi-Fi network a device knows, on the wire: which one, never its password. */
    static final StreamCodec<RegistryFriendlyByteBuf, KnownWifi> KNOWN_WIFI = KnownWifi.STREAM_CODEC.map(
            known -> new KnownWifi(known.network(), secretOf(known.password())),
            known -> new KnownWifi(known.network(), signOf(known.password())));

    /* The sign each secret goes by, and the secret each sign stands for; written from the threads that send. */
    private static final Map<String, String> SIGNS = new ConcurrentHashMap<>();
    private static final Map<String, String> SECRETS = new ConcurrentHashMap<>();

    private ItemSecrets() {
    }

    /**
     * {@code stack} as the players who see the block that holds it may be told it: a copy without its secrets, or
     * the stack itself when it has none. For an update that carries items in their saved form.
     */
    public static ItemStack shown(final ItemStack stack) {
        final ColdkeyData coldkey = stack.get(ComputingComponents.COLDKEY.get());
        final List<KnownWifi> known = stack.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of());
        if (coldkey == null && known.isEmpty()) {
            return stack;
        }
        final ItemStack shown = stack.copy();
        if (coldkey != null) {
            shown.set(ComputingComponents.COLDKEY.get(), new ColdkeyData(coldkey.address(), "", coldkey.lastSeen()));
        }
        if (!known.isEmpty()) {
            shown.set(ComputingComponents.KNOWN_WIFI.get(),
                    known.stream().map(one -> new KnownWifi(one.network(), "")).toList());
        }
        return shown;
    }

    /* The sign that goes in the place of {@code secret}, the same one each time; none for nothing. */
    private static String signOf(final String secret) {
        if (secret.isEmpty()) {
            return secret;
        }
        return SIGNS.computeIfAbsent(secret, any -> {
            // As long as a Wi-Fi password may be, the shorter of the two texts it stands in for.
            final String sign = UUID.randomUUID().toString().replace("-", "");
            SECRETS.put(sign, secret);
            return sign;
        });
    }

    /* The secret {@code sign} stands for; what was sent itself when it is no sign of this server's. */
    private static String secretOf(final String sign) {
        return SECRETS.getOrDefault(sign, sign);
    }
}
