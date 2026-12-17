/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Droidix for PCs' Your Phone: asked by the window, answered with the Droidix phones the player carries, each with
 * its name, its battery and whether it is on the network.
 *
 * @param hostPos the computer
 * @param ask     whether this is the window asking
 * @param phones  the phones
 */
public record YourPhonePayload(IHostAddress hostPos, boolean ask, List<Phone> phones) implements CustomPacketPayload {

    private static final int MAX = 8;
    private static final int TEXT_MAX = 64;

    public static final CustomPacketPayload.Type<YourPhonePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "your_phone"));

    public static final StreamCodec<RegistryFriendlyByteBuf, YourPhonePayload> STREAM_CODEC =
            StreamCodec.of(YourPhonePayload::write, YourPhonePayload::read);

    public YourPhonePayload {
        phones = List.copyOf(phones.subList(0, Math.min(MAX, phones.size())));
    }

    /** The window asking. */
    public static YourPhonePayload asking(final IHostAddress hostPos) {
        return new YourPhonePayload(hostPos, true, List.of());
    }

    @Override
    public CustomPacketPayload.Type<YourPhonePayload> type() {
        return TYPE;
    }

    /** One phone: its name, its battery in percent, whether it is on the network. */
    public record Phone(String name, int battery, boolean online) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final YourPhonePayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeVarInt(p.phones().size());
        for (final Phone phone : p.phones()) {
            // A phone renamed past what the other side reads would fail the write and drop the player: it is cut.
            buf.writeUtf(TextBounds.clip(phone.name(), TEXT_MAX), TEXT_MAX);
            buf.writeVarInt(phone.battery());
            buf.writeBoolean(phone.online());
        }
    }

    private static YourPhonePayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Phone> phones = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            phones.add(new Phone(buf.readUtf(TEXT_MAX), buf.readVarInt(), buf.readBoolean()));
        }
        return new YourPhonePayload(hostPos, ask, phones);
    }
}
