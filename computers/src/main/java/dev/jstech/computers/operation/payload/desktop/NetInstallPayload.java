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
 * An install server's clients for Ignis-UX's window: asked by the window, answered by the server with the system it
 * installs and how far each client it names has got.
 *
 * @param hostPos the install server
 * @param ask     whether this is the window asking
 * @param system  the system it installs, as a person reads it, empty when it is no install server
 * @param clients its clients
 */
public record NetInstallPayload(IHostAddress hostPos, boolean ask, String system, List<Client> clients)
        implements CustomPacketPayload {

    private static final int MAX = 32;
    private static final int TEXT_MAX = 64;

    public static final CustomPacketPayload.Type<NetInstallPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "net_install"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetInstallPayload> STREAM_CODEC =
            StreamCodec.of(NetInstallPayload::write, NetInstallPayload::read);

    public NetInstallPayload {
        clients = List.copyOf(clients.subList(0, Math.min(MAX, clients.size())));
    }

    /** The window asking. */
    public static NetInstallPayload asking(final IHostAddress hostPos) {
        return new NetInstallPayload(hostPos, true, "", List.of());
    }

    @Override
    public CustomPacketPayload.Type<NetInstallPayload> type() {
        return TYPE;
    }

    /** How far a client has got; sent by its id, so the order it is declared in is free. */
    public enum Stage {
        WAITING("waiting"), BOOTING("booting"), INSTALLING("installing"), DONE("done");

        private final String id;

        Stage(final String id) {
            this.id = id;
        }

        /** The stage sent as {@code id}, waiting for one this side does not know. */
        static Stage byId(final String id) {
            for (final Stage stage : values()) {
                if (stage.id.equals(id)) {
                    return stage;
                }
            }
            return WAITING;
        }
    }

    /** One client: its name, how far it has got, and its install's share done, in percent. */
    public record Client(String name, Stage stage, int percent) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final NetInstallPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        // Cut to what the other side reads: a longer name would fail the write and drop the player.
        buf.writeUtf(TextBounds.clip(p.system(), TEXT_MAX), TEXT_MAX);
        buf.writeVarInt(p.clients().size());
        for (final Client client : p.clients()) {
            buf.writeUtf(TextBounds.clip(client.name(), TEXT_MAX), TEXT_MAX);
            buf.writeUtf(client.stage().id, TEXT_MAX);
            buf.writeVarInt(client.percent());
        }
    }

    private static NetInstallPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String system = buf.readUtf(TEXT_MAX);
        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Client> clients = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            clients.add(new Client(buf.readUtf(TEXT_MAX), Stage.byId(buf.readUtf(TEXT_MAX)), buf.readVarInt()));
        }
        return new NetInstallPayload(hostPos, ask, system, clients);
    }
}
