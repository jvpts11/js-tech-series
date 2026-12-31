/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.wan;

import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.operation.payload.NetworkEventsPayload;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanMode;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client: what Nouvell BorderLink shows of its gateway, each of its four ports' line, far end, mode, state
 * and switches, and the newest lines the gateway wrote into its network's log.
 *
 * @param hostPos     the gateway
 * @param name        the gateway's name
 * @param networkName what the network it stands on is called: the name its players gave it, else its short id
 * @param version     the version of BorderLink it runs
 * @param ports       its four ports, in order
 * @param log         the gateway's own events, newest first, at most {@link #LOG_ROWS}
 */
public record BorderLinkStatePayload(IHostAddress hostPos, String name, String networkName, String version,
                                     List<Port> ports, List<NetworkEventsPayload.Row> log)
        implements CustomPacketPayload {

    /** How many of the gateway's own events go with its state. */
    public static final int LOG_ROWS = 24;
    public static final CustomPacketPayload.Type<BorderLinkStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "borderlink_state"));
    private static final int MOST_PORTS = 4;
    private static final int NAME = 64;
    private static final int SHORT = 32;

    public static final StreamCodec<RegistryFriendlyByteBuf, BorderLinkStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, BorderLinkStatePayload::hostPos,
                    ByteBufCodecs.stringUtf8(NAME), BorderLinkStatePayload::name,
                    ByteBufCodecs.stringUtf8(NetworkNames.MOST), BorderLinkStatePayload::networkName,
                    ByteBufCodecs.stringUtf8(SHORT), BorderLinkStatePayload::version,
                    Port.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_PORTS)), BorderLinkStatePayload::ports,
                    NetworkEventsPayload.Row.STREAM_CODEC.apply(ByteBufCodecs.list(LOG_ROWS)),
                    BorderLinkStatePayload::log,
                    BorderLinkStatePayload::new);

    public BorderLinkStatePayload {
        ports = List.copyOf(ports);
        log = List.copyOf(log);
    }

    /** How many of the ports with a card have their line up. */
    public int linesUp() {
        int up = 0;
        for (final Port port : this.ports) {
            if (port.up()) {
                up++;
            }
        }
        return up;
    }

    /** How many of the ports have a card. */
    public int cards() {
        int cards = 0;
        for (final Port port : this.ports) {
            if (port.hasCard()) {
                cards++;
            }
        }
        return cards;
    }

    @Override
    public CustomPacketPayload.Type<BorderLinkStatePayload> type() {
        return TYPE;
    }

    /**
     * One port.
     *
     * @param state   its line: none (no card), up or down, as the gateway's lamps say it
     * @param mode    what its line does, or last did while it is down, the {@code WanMode} by its id
     * @param line    the line plugged in, or the card's own when none is, by its name; empty with no card
     * @param far     the gateway at the far end, or the one last seen there
     * @param network the far network's short id, in a federation
     * @param networkName the name the far network's players gave it; empty for none, in a federation or not
     * @param bits    the port's switches
     * @param ici     its link between dimensions, when its card is the Interdimensional Communication Interface
     * @param gap     where its line stops when it reaches no gateway, empty for one that does
     */
    public record Port(byte state, byte mode, String line, String far, String network, String networkName,
                       int bits, Ici ici, Text gap) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Port> STREAM_CODEC = StreamCodec.of(
                Port::write, Port::read);

        /** A port of a line card. */
        public Port(final byte state, final byte mode, final String line, final String far, final String network,
                    final String networkName, final int bits) {
            this(state, mode, line, far, network, networkName, bits, Ici.NONE);
        }

        /** A port whose line, if it has one, reaches a gateway. */
        public Port(final byte state, final byte mode, final String line, final String far, final String network,
                    final String networkName, final int bits, final Ici ici) {
            this(state, mode, line, far, network, networkName, bits, ici, Text.EMPTY);
        }

        public Port {
            ici = ici == null ? Ici.NONE : ici;
        }

        /** What the far network is called: the name its players gave it, else its short id. */
        public String farNetwork() {
            return networkName.isEmpty() ? network : networkName;
        }

        private static void write(final RegistryFriendlyByteBuf buf, final Port port) {
            buf.writeByte(port.state());
            buf.writeByte(port.mode());
            buf.writeUtf(port.line(), SHORT);
            buf.writeUtf(port.far(), NAME);
            buf.writeUtf(port.network(), SHORT);
            buf.writeUtf(port.networkName(), NetworkNames.MOST);
            buf.writeVarInt(port.bits());
            buf.writeBoolean(port.ici().present());
            buf.writeUtf(port.ici().target(), WanGatewayBlockEntity.MOST_ICI_TARGET);
            TextCodecs.STREAM_CODEC.encode(buf, port.ici().first());
            TextCodecs.STREAM_CODEC.encode(buf, port.ici().second());
            TextCodecs.STREAM_CODEC.encode(buf, port.gap());
        }

        private static Port read(final RegistryFriendlyByteBuf buf) {
            return new Port(buf.readByte(), buf.readByte(), buf.readUtf(SHORT), buf.readUtf(NAME), buf.readUtf(SHORT),
                    buf.readUtf(NetworkNames.MOST), buf.readVarInt(), new Ici(buf.readBoolean(),
                    buf.readUtf(WanGatewayBlockEntity.MOST_ICI_TARGET), TextCodecs.STREAM_CODEC.decode(buf),
                    TextCodecs.STREAM_CODEC.decode(buf)), TextCodecs.STREAM_CODEC.decode(buf));
        }

        /** Whether its card is the Interdimensional Communication Interface. */
        public boolean interdimensional() {
            return ici.present();
        }

        /** Whether the port has a card. */
        public boolean hasCard() {
            return state != WanGatewayBlockEntity.LINE_NONE;
        }

        /** Whether the port's line is up. */
        public boolean up() {
            return state == WanGatewayBlockEntity.LINE_UP;
        }

        /** The port's mode, NONE for an id that names none. */
        public WanMode wanMode() {
            return WanMode.byId(mode);
        }

        /** The line in the port, or null for a name that names none. */
        @Nullable
        public DataLink link() {
            return DataLink.byName(line);
        }

        /** Items a tick the line carries. */
        public long speed() {
            final DataLink link = link();
            return link == null ? 0L : link.throughput();
        }

        /** The port's switches. */
        public PortSettings settings() {
            return PortSettings.of(bits);
        }
    }

    /**
     * A port's link between dimensions, as BorderLink shows it.
     *
     * @param present whether the port's card is the Interdimensional Communication Interface
     * @param target  the address it dials, empty when it only answers
     * @param first   what the link does, or why it does not: the first line under the port
     * @param second  the second line: its figures, or what to do
     */
    public record Ici(boolean present, String target, Text first, Text second) {

        /** A port of a line card. */
        public static final Ici NONE = new Ici(false, "", Text.EMPTY, Text.EMPTY);

        public Ici {
            target = target == null ? "" : target;
            first = first == null ? Text.EMPTY : first;
            second = second == null ? Text.EMPTY : second;
        }
    }
}
