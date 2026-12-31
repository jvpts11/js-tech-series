/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what Droidix for PCs' Your phone shows: the Droidix phones the player carries, and what came of
 * what was last asked.
 *
 * @param hostPos the computer
 * @param phones  the phones
 * @param note    what came of a file handed over or a picture kept; empty for nothing
 */
public record YourPhonePayload(IHostAddress hostPos, List<Phone> phones, Text note) implements CustomPacketPayload {

    /* As many as an inventory has places for. */
    private static final int MOST_PHONES = 41;
    private static final int MOST_NAME = 64;
    private static final int MOST_FILES = 128;
    private static final int MOST_FILE = 255;

    public static final CustomPacketPayload.Type<YourPhonePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "your_phone"));

    public static final StreamCodec<RegistryFriendlyByteBuf, YourPhonePayload> STREAM_CODEC =
            StreamCodec.of(YourPhonePayload::write, YourPhonePayload::read);

    public YourPhonePayload {
        phones = List.copyOf(phones.subList(0, Math.min(MOST_PHONES, phones.size())));
    }

    @Override
    public CustomPacketPayload.Type<YourPhonePayload> type() {
        return TYPE;
    }

    /**
     * One phone.
     *
     * @param device  its id
     * @param name    its name
     * @param battery its battery in percent
     * @param on      the Wi-Fi it is on; empty for none
     * @param files   the songs and the apps' packages on it, by their files' names
     */
    public record Phone(UUID device, String name, int battery, String on, List<String> files) {

        public Phone {
            files = List.copyOf(files.subList(0, Math.min(MOST_FILES, files.size())));
        }
    }

    private static void write(final RegistryFriendlyByteBuf buf, final YourPhonePayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeVarInt(p.phones().size());
        for (final Phone phone : p.phones()) {
            UUIDUtil.STREAM_CODEC.encode(buf, phone.device());
            // A phone renamed past what the other side reads would fail the write and drop the player: it is cut.
            buf.writeUtf(TextBounds.clip(phone.name(), MOST_NAME), MOST_NAME);
            buf.writeVarInt(phone.battery());
            buf.writeUtf(TextBounds.clip(phone.on(), MOST_NAME), MOST_NAME);
            buf.writeVarInt(phone.files().size());
            phone.files().forEach(file -> buf.writeUtf(TextBounds.clip(file, MOST_FILE), MOST_FILE));
        }
        TextCodecs.STREAM_CODEC.encode(buf, p.note());
    }

    private static YourPhonePayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final int count = Math.max(0, Math.min(buf.readVarInt(), MOST_PHONES));
        final List<Phone> phones = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final UUID device = UUIDUtil.STREAM_CODEC.decode(buf);
            final String name = buf.readUtf(MOST_NAME);
            final int battery = buf.readVarInt();
            final String on = buf.readUtf(MOST_NAME);
            final int many = Math.max(0, Math.min(buf.readVarInt(), MOST_FILES));
            final List<String> files = new ArrayList<>(many);
            for (int f = 0; f < many; f++) {
                files.add(buf.readUtf(MOST_FILE));
            }
            phones.add(new Phone(device, name, battery, on, files));
        }
        return new YourPhonePayload(hostPos, phones, TextCodecs.STREAM_CODEC.decode(buf));
    }
}
