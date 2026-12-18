/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: Virtual Studio's Install as Service for a Blazar site (computers/docs/design/internet.md), the
 * site built at {@code built} on the studio's computer put on the server {@code server} of its network as a service.
 * The server answers with a {@link Result}; the dialog asks first for the network's {@link Servers}.
 *
 * @param hostPos the studio's computer
 * @param built   the site's built file, by its path on that computer
 * @param server  the server, by its hostname
 * @param name    the service's name
 * @param shownAs the name it is shown as in the lists
 * @param port    the port it listens on
 * @param https   whether over HTTPS, with the network's certificate
 * @param limitMb its memory limit
 * @param start   whether it starts with the server
 * @param restart whether it is started again when it falls
 */
public record SiteInstallPayload(IHostAddress hostPos, String built, String server, String name, String shownAs,
                                 int port, boolean https, int limitMb, boolean start, boolean restart)
        implements CustomPacketPayload {

    /** The longest path, name or line carried. */
    public static final int MOST_TEXT = 256;
    /** The most servers listed, and the most lines a result says. */
    public static final int MOST_ROWS = 64;

    public static final CustomPacketPayload.Type<SiteInstallPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_install"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SiteInstallPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                buf.writeUtf(p.built(), MOST_TEXT);
                buf.writeUtf(p.server(), MOST_TEXT);
                buf.writeUtf(p.name(), MOST_TEXT);
                buf.writeUtf(p.shownAs(), MOST_TEXT);
                buf.writeVarInt(p.port());
                buf.writeBoolean(p.https());
                buf.writeVarInt(p.limitMb());
                buf.writeBoolean(p.start());
                buf.writeBoolean(p.restart());
            },
            buf -> new SiteInstallPayload(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                    buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarInt(),
                    buf.readBoolean(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean()));

    public SiteInstallPayload {
        built = TextBounds.clip(built, MOST_TEXT);
        server = TextBounds.clip(server, MOST_TEXT);
        name = TextBounds.clip(name, MOST_TEXT);
        shownAs = TextBounds.clip(shownAs, MOST_TEXT);
        port = Math.clamp(port, 1, 65_535);
        limitMb = Math.max(1, limitMb);
    }

    @Override
    public CustomPacketPayload.Type<SiteInstallPayload> type() {
        return TYPE;
    }

    /** Client to server: the servers of the studio's computer's network, asked for by the dialog. */
    public record ServersRequest(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<ServersRequest> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_install_servers_request"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ServersRequest> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.hostPos()),
                buf -> new ServersRequest(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<ServersRequest> type() {
            return TYPE;
        }
    }

    /** Server to client: the computers of the network a site may be installed on, by their hostnames. */
    public record Servers(IHostAddress hostPos, List<String> names) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Servers> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_install_servers"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Servers> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeVarInt(Math.min(p.names().size(), MOST_ROWS));
                    for (int i = 0; i < p.names().size() && i < MOST_ROWS; i++) {
                        buf.writeUtf(TextBounds.clip(p.names().get(i), MOST_TEXT), MOST_TEXT);
                    }
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final int count = Math.min(buf.readVarInt(), MOST_ROWS);
                    final List<String> names = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        names.add(buf.readUtf(MOST_TEXT));
                    }
                    return new Servers(host, names);
                });

        public Servers {
            names = List.copyOf(names);
        }

        @Override
        public CustomPacketPayload.Type<Servers> type() {
            return TYPE;
        }
    }

    /** Server to client: what the install did, line by line, and whether all of it was done. */
    public record Result(IHostAddress hostPos, List<Text> lines, boolean ok) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Result> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_install_result"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Result> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeVarInt(Math.min(p.lines().size(), MOST_ROWS));
                    for (int i = 0; i < p.lines().size() && i < MOST_ROWS; i++) {
                        TextCodecs.STREAM_CODEC.encode(buf, p.lines().get(i));
                    }
                    buf.writeBoolean(p.ok());
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final int count = Math.min(buf.readVarInt(), MOST_ROWS);
                    final List<Text> lines = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        lines.add(TextCodecs.STREAM_CODEC.decode(buf));
                    }
                    return new Result(host, lines, buf.readBoolean());
                });

        public Result {
            lines = List.copyOf(lines);
        }

        @Override
        public CustomPacketPayload.Type<Result> type() {
            return TYPE;
        }
    }
}
