/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: who and what on the Messenger goes by what was looked for, on this network and on the ones
 * federated with it whose rooms are open to it.
 */
public record MessengerFoundPayload(String asked, List<MessengerStatePayload.Person> people,
                                    List<MessengerStatePayload.Room> rooms) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessengerFoundPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger_found"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessengerFoundPayload> STREAM_CODEC =
            StreamCodec.of((buf, found) -> {
                buf.writeUtf(found.asked);
                buf.writeCollection(found.people,
                        (to, one) -> MessengerStatePayload.Person.STREAM_CODEC.encode(buf, one));
                buf.writeCollection(found.rooms, (to, one) -> MessengerStatePayload.Room.STREAM_CODEC.encode(buf, one));
            }, buf -> new MessengerFoundPayload(buf.readUtf(),
                    buf.readList(from -> MessengerStatePayload.Person.STREAM_CODEC.decode(buf)),
                    buf.readList(from -> MessengerStatePayload.Room.STREAM_CODEC.decode(buf))));

    public MessengerFoundPayload {
        people = List.copyOf(people);
        rooms = List.copyOf(rooms);
    }

    @Override
    public CustomPacketPayload.Type<MessengerFoundPayload> type() {
        return TYPE;
    }
}
