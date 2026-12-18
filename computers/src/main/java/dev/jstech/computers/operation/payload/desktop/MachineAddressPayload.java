/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a computer's addresses, for the Address page of its Settings (computers/docs/design/internet.md):
 * the full name it is known by, its IPv4 address and how it got it, its gateway and DNS server, its IPv6 address, and
 * why the address last asked for was refused. Every text is cut to its bound here.
 *
 * @param hostPos       the computer
 * @param fqdn          its full name on the network
 * @param ipv4          its IPv4 address, empty while it is on no network
 * @param ipv6          its IPv6 address, empty when its system has none
 * @param fixed         whether its IPv4 address is fixed rather than leased
 * @param reserved      whether it holds one of the network's own addresses, the Mainframe's or the WAN Gateway's,
 *                      which no one sets by hand
 * @param gateway       its default gateway
 * @param dns           its DNS server
 * @param renewsInTicks how long until its lease renews, zero for a fixed address
 * @param notice        why the address last asked for was refused, empty when it was not
 * @param taken         the hostnames the network's other computers hold, for a rename to say whether one is free
 */
public record MachineAddressPayload(IHostAddress hostPos, String fqdn, String ipv4, String ipv6, boolean fixed,
                                    boolean reserved, String gateway, String dns, long renewsInTicks, Text notice,
                                    List<String> taken) implements CustomPacketPayload {

    private static final int MOST = 253;
    /** The most hostnames of the network sent for a rename to check against. */
    public static final int MOST_TAKEN = 512;
    private static final StreamCodec<ByteBuf, List<String>> NAMES =
            ByteBufCodecs.stringUtf8(Hostnames.MOST).apply(ByteBufCodecs.list(MOST_TAKEN));

    public static final CustomPacketPayload.Type<MachineAddressPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "machine_address"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MachineAddressPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                IHostAddress.STREAM_CODEC.encode(buf, payload.hostPos());
                buf.writeUtf(payload.fqdn(), MOST);
                buf.writeUtf(payload.ipv4(), MOST);
                buf.writeUtf(payload.ipv6(), MOST);
                buf.writeBoolean(payload.fixed());
                buf.writeBoolean(payload.reserved());
                buf.writeUtf(payload.gateway(), MOST);
                buf.writeUtf(payload.dns(), MOST);
                buf.writeVarLong(payload.renewsInTicks());
                TextCodecs.STREAM_CODEC.encode(buf, payload.notice());
                NAMES.encode(buf, payload.taken());
            },
            buf -> new MachineAddressPayload(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST),
                    buf.readUtf(MOST), buf.readUtf(MOST), buf.readBoolean(), buf.readBoolean(), buf.readUtf(MOST),
                    buf.readUtf(MOST), buf.readVarLong(), TextCodecs.STREAM_CODEC.decode(buf), NAMES.decode(buf)));

    public MachineAddressPayload {
        fqdn = TextBounds.clip(fqdn, MOST);
        ipv4 = TextBounds.clip(ipv4, MOST);
        ipv6 = TextBounds.clip(ipv6, MOST);
        gateway = TextBounds.clip(gateway, MOST);
        dns = TextBounds.clip(dns, MOST);
        renewsInTicks = Math.max(0L, renewsInTicks);
        final List<String> names = new ArrayList<>();
        for (final String name : taken) {
            if (names.size() < MOST_TAKEN) {
                names.add(TextBounds.clip(name, Hostnames.MOST));
            }
        }
        taken = List.copyOf(names);
    }

    /** The hostname this computer goes by: the head of its full name. */
    public String hostname() {
        final int dot = fqdn.indexOf('.');
        return dot < 0 ? fqdn : fqdn.substring(0, dot);
    }

    /** The network's zone this computer's names end in: the tail of its full name, empty while it has none. */
    public String zone() {
        final int dot = fqdn.indexOf('.');
        return dot < 0 ? "" : fqdn.substring(dot + 1);
    }

    @Override
    public CustomPacketPayload.Type<MachineAddressPayload> type() {
        return TYPE;
    }

    /**
     * Client to server: the Address page of the computer at {@code hostPos} asks what it shows.
     *
     * @param hostPos the computer
     */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_machine_address"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: the Address page's Apply: the address from the Mainframe, or the fixed one typed with the
     * prefix, gateway and DNS server typed beside it.
     *
     * @param hostPos the computer
     * @param fixed   whether a fixed address is set
     * @param ipv4    the fixed address typed, when it is
     * @param prefix  the prefix typed, as /16 or a dotted mask
     * @param gateway the gateway typed
     * @param dns     the DNS server typed
     */
    public record Set(IHostAddress hostPos, boolean fixed, String ipv4, String prefix, String gateway, String dns)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Set> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "set_machine_address"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Set> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Set::hostPos,
                ByteBufCodecs.BOOL, Set::fixed,
                ByteBufCodecs.stringUtf8(MOST), Set::ipv4,
                ByteBufCodecs.stringUtf8(MOST), Set::prefix,
                ByteBufCodecs.stringUtf8(MOST), Set::gateway,
                ByteBufCodecs.stringUtf8(MOST), Set::dns,
                Set::new);

        public Set {
            ipv4 = TextBounds.clip(ipv4, MOST);
            prefix = TextBounds.clip(prefix, MOST);
            gateway = TextBounds.clip(gateway, MOST);
            dns = TextBounds.clip(dns, MOST);
        }

        @Override
        public CustomPacketPayload.Type<Set> type() {
            return TYPE;
        }
    }
}
