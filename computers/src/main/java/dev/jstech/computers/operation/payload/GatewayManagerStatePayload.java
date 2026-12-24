/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Server to client: everything the Gateway Manager shows. The host and whether ComputerCraft is there
 * at all, every Gateway on the host's ports, the selected one in detail (its two sides, its buffer, its
 * permissions, the computers and shares it sees, its log), and a status line for the last action.
 *
 * @param hostPos the computer that was asked, whose windows it is for
 * @param asked   the Gateway it was asked about, or {@link #NONE}: only a window still on that one takes the answer
 */
public record GatewayManagerStatePayload(IHostAddress hostPos, long asked, Head head, List<WireGateway> gateways,
                                         Detail detail, Text status) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GatewayManagerStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "gateway_manager_state"));

    public static final int MAX_GATEWAYS = 16;
    /**
     * The position that stands for no Gateway: past the edge of every world, so a Gateway at the world's origin, whose
     * position written as a number is 0, is still one.
     */
    public static final long NONE = Long.MIN_VALUE;
    public static final int MAX_ROWS = 64;
    public static final int BUFFER_SLOTS = 9;

    /** The host: its name, whether CC: Tweaked is installed and which, and the fleet's load. */
    public record Head(String hostName, boolean ccInstalled, String ccVersion, int callsThisMinute, int ccReachable) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Head> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(64), Head::hostName,
                ByteBufCodecs.BOOL, Head::ccInstalled,
                ByteBufCodecs.stringUtf8(32), Head::ccVersion,
                ByteBufCodecs.VAR_INT, Head::callsThisMinute,
                ByteBufCodecs.VAR_INT, Head::ccReachable,
                Head::new);
    }

    /** One Gateway in the rail: where it stands and how it is linked, with its two lights. */
    public record WireGateway(long pos, String name, Text place, Text link, boolean linked, boolean ccLinked) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireGateway> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, WireGateway::pos,
                ByteBufCodecs.stringUtf8(32), WireGateway::name,
                TextCodecs.STREAM_CODEC, WireGateway::place,
                TextCodecs.STREAM_CODEC, WireGateway::link,
                ByteBufCodecs.BOOL, WireGateway::linked,
                ByteBufCodecs.BOOL, WireGateway::ccLinked,
                WireGateway::new);
    }

    /** One line of the log: when, who, what, how it went, and the colour of the result. */
    public record WireLog(String when, Text who, Text what, Text result, int tone) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireLog> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(16), WireLog::when,
                TextCodecs.STREAM_CODEC, WireLog::who,
                TextCodecs.STREAM_CODEC, WireLog::what,
                TextCodecs.STREAM_CODEC, WireLog::result,
                ByteBufCodecs.VAR_INT, WireLog::tone,
                WireLog::new);
    }

    /** One ComputerCraft computer the Gateway knows. */
    public record WireComputer(int id, String label, boolean on, boolean agent, Text lastSeen) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireComputer> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, WireComputer::id,
                ByteBufCodecs.stringUtf8(48), WireComputer::label,
                ByteBufCodecs.BOOL, WireComputer::on,
                ByteBufCodecs.BOOL, WireComputer::agent,
                TextCodecs.STREAM_CODEC, WireComputer::lastSeen,
                WireComputer::new);
    }

    /**
     * The selected Gateway in full: this side (host, link, network, budget), the ComputerCraft side
     * (network, what was served), the names, the buffer, the last requests, the permissions, and the
     * two tables.
     */
    public record Detail(long pos, String name, Text link, boolean linked, int types, int servers,
                         boolean mainframeOnline,
                         int budgetPermille, boolean ccOnline, int wiredComputers, int wiredDevices,
                         int calls, int operations, String peripheralName, int rednetId,
                         List<ItemStack> buffer, List<WireLog> recent, boolean read, boolean operationsAllowed,
                         int ceiling, int cap, List<WireComputer> computers, List<WireLog> log) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Detail> STREAM_CODEC = StreamCodec.of(
                (buf, d) -> {
                    buf.writeVarLong(d.pos()).writeUtf(d.name(), 32);
                    TextCodecs.STREAM_CODEC.encode(buf, d.link());
                    buf.writeBoolean(d.linked())
                            .writeVarInt(d.types()).writeVarInt(d.servers()).writeBoolean(d.mainframeOnline())
                            .writeVarInt(d.budgetPermille()).writeBoolean(d.ccOnline())
                            .writeVarInt(d.wiredComputers()).writeVarInt(d.wiredDevices())
                            .writeVarInt(d.calls()).writeVarInt(d.operations())
                            .writeUtf(d.peripheralName(), 48).writeVarInt(d.rednetId());
                    ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(BUFFER_SLOTS)).encode(buf, d.buffer());
                    WireLog.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ROWS)).encode(buf, d.recent());
                    buf.writeBoolean(d.read()).writeBoolean(d.operationsAllowed())
                            .writeVarInt(d.ceiling()).writeVarInt(d.cap());
                    WireComputer.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ROWS)).encode(buf, d.computers());
                    WireLog.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ROWS)).encode(buf, d.log());
                },
                buf -> {
                    final long pos = buf.readVarLong();
                    final String name = buf.readUtf(32);
                    final Text link = TextCodecs.STREAM_CODEC.decode(buf);
                    final boolean linked = buf.readBoolean();
                    final int types = buf.readVarInt();
                    final int servers = buf.readVarInt();
                    final boolean mainframeOnline = buf.readBoolean();
                    final int budget = buf.readVarInt();
                    final boolean ccOnline = buf.readBoolean();
                    final int wiredComputers = buf.readVarInt();
                    final int wiredDevices = buf.readVarInt();
                    final int calls = buf.readVarInt();
                    final int operations = buf.readVarInt();
                    final String peripheralName = buf.readUtf(48);
                    final int rednetId = buf.readVarInt();
                    final List<ItemStack> buffer =
                            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(BUFFER_SLOTS)).decode(buf);
                    final List<WireLog> recent = WireLog.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ROWS)).decode(buf);
                    final boolean read = buf.readBoolean();
                    final boolean operationsAllowed = buf.readBoolean();
                    final int ceiling = buf.readVarInt();
                    final int cap = buf.readVarInt();
                    final List<WireComputer> computers =
                            WireComputer.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ROWS)).decode(buf);
                    final List<WireLog> log = WireLog.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ROWS)).decode(buf);
                    return new Detail(pos, name, link, linked, types, servers, mainframeOnline, budget, ccOnline,
                            wiredComputers,
                            wiredDevices, calls, operations, peripheralName, rednetId, buffer,
                            recent, read, operationsAllowed, ceiling, cap, computers, log);
                });

        /** No Gateway selected. */
        public static Detail none() {
            return new Detail(NONE, "", Text.EMPTY, false, 0, 0, false, 0, false, 0, 0, 0, 0, "", -1, emptyBuffer(),
                    List.of(), true, true, 1, 1, List.of(), List.of());
        }

        /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
        public Detail {
            buffer = List.copyOf(buffer);
            recent = List.copyOf(recent);
            computers = List.copyOf(computers);
            log = List.copyOf(log);
        }

        public boolean present() {
            return pos != NONE;
        }

        private static List<ItemStack> emptyBuffer() {
            final List<ItemStack> empty = new ArrayList<>(BUFFER_SLOTS);
            for (int i = 0; i < BUFFER_SLOTS; i++) {
                empty.add(ItemStack.EMPTY);
            }
            return empty;
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, GatewayManagerStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, GatewayManagerStatePayload::hostPos,
                    ByteBufCodecs.VAR_LONG, GatewayManagerStatePayload::asked,
                    Head.STREAM_CODEC, GatewayManagerStatePayload::head,
                    WireGateway.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_GATEWAYS)), GatewayManagerStatePayload::gateways,
                    Detail.STREAM_CODEC, GatewayManagerStatePayload::detail,
                    TextCodecs.STREAM_CODEC, GatewayManagerStatePayload::status,
                    GatewayManagerStatePayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public GatewayManagerStatePayload {
        gateways = List.copyOf(gateways);
    }

    /** The state as it stands, an answer to nobody yet: what a command line reads, and what a window is sent of it. */
    public GatewayManagerStatePayload(final Head head, final List<WireGateway> gateways, final Detail detail,
                                      final Text status) {
        this(IHostAddress.NOWHERE, NONE, head, gateways, detail, status);
    }

    /** The same state, as the answer to a window of {@code host} that asked about the Gateway {@code gateway}. */
    public GatewayManagerStatePayload answering(final IHostAddress host, final long gateway) {
        return new GatewayManagerStatePayload(host, gateway, head, gateways, detail, status);
    }

    @Override
    public CustomPacketPayload.Type<GatewayManagerStatePayload> type() {
        return TYPE;
    }
}
