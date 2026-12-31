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
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.TextBounds;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What the widgets of a desk show at a glance (computers/docs/design/interface.md): asked by a desktop that has them,
 * and answered with how the network's machines are, the craft that is running, the hottest machine and the weather.
 *
 * @param hostPos the machine whose desk it is
 * @param ask     whether this is the question
 * @param network the network; {@link Network#NONE} for a machine on none
 * @param craft   the craft that has the most left to make, when one runs
 * @param heat    the hottest machine, when one has a temperature
 * @param sky     the weather
 */
public record DeskGlancePayload(IHostAddress hostPos, boolean ask, Network network, Optional<Craft> craft,
                                Optional<Heat> heat, Sky sky) implements CustomPacketPayload {

    /** Not known, for a time of the world's day. */
    public static final long UNKNOWN = -1L;
    public static final Type<DeskGlancePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            JsComputers.MODID, "desk_glance"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DeskGlancePayload> STREAM_CODEC =
            StreamCodec.of(DeskGlancePayload::write, DeskGlancePayload::read);

    private static final int MOST_NAME = 64;

    /** The desktop asking. */
    public static DeskGlancePayload asking(final IHostAddress hostPos) {
        return new DeskGlancePayload(hostPos, true, Network.NONE, Optional.empty(), Optional.empty(), Sky.CLEAR);
    }

    @Override
    public Type<DeskGlancePayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final DeskGlancePayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos);
        buf.writeBoolean(p.ask);
        buf.writeUtf(TextBounds.clip(p.network.name(), MOST_NAME), MOST_NAME);
        buf.writeVarInt(p.network.up());
        buf.writeVarInt(p.network.total());
        buf.writeUtf(TextBounds.clip(p.network.down(), MOST_NAME), MOST_NAME);
        buf.writeBoolean(p.craft.isPresent());
        p.craft.ifPresent(craft -> {
            StorageKey.STREAM_CODEC.encode(buf, craft.item());
            buf.writeVarLong(craft.made());
            buf.writeVarLong(craft.total());
            buf.writeVarLong(craft.doneAt() + 1);
        });
        buf.writeBoolean(p.heat.isPresent());
        p.heat.ifPresent(heat -> {
            buf.writeUtf(TextBounds.clip(heat.machine(), MOST_NAME), MOST_NAME);
            buf.writeVarInt(heat.celsius());
        });
        buf.writeByte(p.sky.kind());
        buf.writeVarLong(p.sky.changesAt() + 1);
        buf.writeVarInt(p.sky.celsius());
    }

    private static DeskGlancePayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final Network network = new Network(buf.readUtf(MOST_NAME), buf.readVarInt(), buf.readVarInt(),
                buf.readUtf(MOST_NAME));
        final Optional<Craft> craft = buf.readBoolean() ? Optional.of(new Craft(StorageKey.STREAM_CODEC.decode(buf),
                buf.readVarLong(), buf.readVarLong(), buf.readVarLong() - 1)) : Optional.empty();
        final Optional<Heat> heat = buf.readBoolean()
                ? Optional.of(new Heat(buf.readUtf(MOST_NAME), buf.readVarInt())) : Optional.empty();
        return new DeskGlancePayload(host, ask, network, craft, heat, new Sky(buf.readByte(), buf.readVarLong() - 1,
                buf.readVarInt()));
    }

    /**
     * How the network's machines are.
     *
     * @param name  what the network is called
     * @param up    how many run
     * @param total how many there are
     * @param down  one that does not run, empty while they all do
     */
    public record Network(String name, int up, int total, String down) {

        public static final Network NONE = new Network("", 0, 0, "");
    }

    /**
     * A craft that is running.
     *
     * @param item   what it makes
     * @param made   how much it has made
     * @param total  how much was asked for
     * @param doneAt the time of the world's day it should be done at, at the pace it has gone; {@link #UNKNOWN} before
     *               it has made any
     */
    public record Craft(StorageKey item, long made, long total, long doneAt) {
    }

    /** A machine and how hot it is. */
    public record Heat(String machine, int celsius) {
    }

    /**
     * The weather over the machine.
     *
     * @param kind      one of this record's kinds
     * @param changesAt the time of the world's day it changes at; {@link #UNKNOWN} where the weather stands still
     * @param celsius   how warm it is where the machine stands, as its own cooling has it
     */
    public record Sky(byte kind, long changesAt, int celsius) {

        public static final byte IS_CLEAR = 0;
        public static final byte RAIN = 1;
        public static final byte STORM = 2;
        public static final Sky CLEAR = new Sky(IS_CLEAR, UNKNOWN, 0);
    }
}
