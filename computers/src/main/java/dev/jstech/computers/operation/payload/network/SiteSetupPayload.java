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
 * Client to server: a ready-made website's Setup (computers/docs/design/internet.md), the site {@code site} put on the
 * server the Setup runs on. The server answers with a {@link Result}; the wizard asks first for the {@link Address}
 * the site will answer at.
 *
 * @param hostPos the server the Setup runs on
 * @param site    the site, by its package's name
 * @param shownAs the name it is shown as in the server's lists
 * @param port    the port it answers on
 * @param folder  the folder it goes in
 * @param service whether it runs as a service, starting with the server and coming back when it falls
 * @param sample  whether it comes with its sample content
 */
public record SiteSetupPayload(IHostAddress hostPos, String site, String shownAs, int port, String folder,
                               boolean service, boolean sample) implements CustomPacketPayload {

    /** The longest name, folder or line carried. */
    public static final int MOST_TEXT = 256;
    /** The most lines a result says. */
    public static final int MOST_LINES = 32;

    public static final CustomPacketPayload.Type<SiteSetupPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_setup"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SiteSetupPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                buf.writeUtf(p.site(), MOST_TEXT);
                buf.writeUtf(p.shownAs(), MOST_TEXT);
                buf.writeVarInt(p.port());
                buf.writeUtf(p.folder(), MOST_TEXT);
                buf.writeBoolean(p.service());
                buf.writeBoolean(p.sample());
            },
            buf -> new SiteSetupPayload(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                    buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readUtf(MOST_TEXT), buf.readBoolean(),
                    buf.readBoolean()));

    public SiteSetupPayload {
        site = TextBounds.clip(site, MOST_TEXT);
        shownAs = TextBounds.clip(shownAs, MOST_TEXT);
        port = Math.clamp(port, 1, 65_535);
        folder = TextBounds.clip(folder, MOST_TEXT);
    }

    @Override
    public CustomPacketPayload.Type<SiteSetupPayload> type() {
        return TYPE;
    }

    /** Client to server: the address a site put on this server would answer at, asked for as the wizard opens. */
    public record AddressRequest(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<AddressRequest> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_setup_address_request"));

        public static final StreamCodec<RegistryFriendlyByteBuf, AddressRequest> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.hostPos()),
                buf -> new AddressRequest(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<AddressRequest> type() {
            return TYPE;
        }
    }

    /** Server to client: the name the server answers at on its network, empty when it is on none. */
    public record Address(IHostAddress hostPos, String name) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Address> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_setup_address"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Address> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.name(), MOST_TEXT);
                },
                buf -> new Address(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT)));

        public Address {
            name = TextBounds.clip(name, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Address> type() {
            return TYPE;
        }
    }

    /** Server to client: what Setup did, line by line, whether all of it was, and where the site answers. */
    public record Result(IHostAddress hostPos, boolean ok, String address, List<Text> lines)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Result> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "site_setup_result"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Result> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeBoolean(p.ok());
                    buf.writeUtf(p.address(), MOST_TEXT);
                    buf.writeVarInt(Math.min(p.lines().size(), MOST_LINES));
                    for (int i = 0; i < p.lines().size() && i < MOST_LINES; i++) {
                        TextCodecs.STREAM_CODEC.encode(buf, p.lines().get(i));
                    }
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final boolean ok = buf.readBoolean();
                    final String address = buf.readUtf(MOST_TEXT);
                    final int count = Math.min(buf.readVarInt(), MOST_LINES);
                    final List<Text> lines = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        lines.add(TextCodecs.STREAM_CODEC.decode(buf));
                    }
                    return new Result(host, ok, address, lines);
                });

        public Result {
            address = TextBounds.clip(address, MOST_TEXT);
            lines = List.copyOf(lines);
        }

        @Override
        public CustomPacketPayload.Type<Result> type() {
            return TYPE;
        }
    }
}
