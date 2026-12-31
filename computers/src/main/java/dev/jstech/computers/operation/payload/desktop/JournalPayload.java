/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalMark;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a computer's system wrote down of itself, for the window that reads it: the Frames' Event
 * Viewer and Quince's Console.
 *
 * @param host    the computer
 * @param name    what the computer is called on its network
 * @param entries every line it keeps, oldest first
 */
public record JournalPayload(IHostAddress host, String name, List<JournalEntry> entries)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<JournalPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "machine_journal"));

    private static final StreamCodec<RegistryFriendlyByteBuf, JournalEntry> ENTRY = StreamCodec.of((buf, one) -> {
        buf.writeVarLong(one.at());
        buf.writeVarInt(one.boot());
        buf.writeByte(one.level().id());
        buf.writeByte(one.source().id());
        buf.writeByte(one.mark().id());
        buf.writeUtf(one.unit());
        TextCodecs.STREAM_CODEC.encode(buf, one.words());
    }, buf -> new JournalEntry(buf.readVarLong(), buf.readVarInt(), EventLevel.byId(buf.readByte()),
            JournalSource.byId(buf.readByte()), JournalMark.byId(buf.readByte()), buf.readUtf(),
            TextCodecs.STREAM_CODEC.decode(buf)));

    public static final StreamCodec<RegistryFriendlyByteBuf, JournalPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, JournalPayload::host, ByteBufCodecs.STRING_UTF8, JournalPayload::name,
            ENTRY.apply(ByteBufCodecs.list()), JournalPayload::entries, JournalPayload::new);

    public JournalPayload {
        entries = List.copyOf(entries);
    }

    @Override
    public CustomPacketPayload.Type<JournalPayload> type() {
        return TYPE;
    }

    /**
     * Client to server: asks for it.
     *
     * @param host the computer
     */
    public record Ask(IHostAddress host) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ask> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ask_machine_journal"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Ask::host, Ask::new);

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }
}
