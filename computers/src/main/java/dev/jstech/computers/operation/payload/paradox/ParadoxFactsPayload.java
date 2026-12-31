/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.host.IHostAddress;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a plan of production, or a drawing of automation, goes by of the network the computer is on:
 * its machines, what it holds of the things asked for, how long its machines took and what they gave lately, and the
 * last machine that joined the plan by itself.
 *
 * @param host     the computer that asked
 * @param network  what the network is called, or empty for a computer on none
 * @param machines how many machines of each kind it feeds, by the item that shows each
 * @param stock    how much it holds of each thing asked for, by its id
 * @param recipes  what is known of the runs of each recipe asked for
 * @param offers   what the networks it is federated with hold of those things and let it take
 * @param arrival  the last machine that joined the plan
 * @param sent     whether the network keeps the plan, and gives it every machine that joins
 */
public record ParadoxFactsPayload(IHostAddress host, String network, Map<String, Integer> machines,
                                  Map<String, Long> stock, Map<String, Runs> recipes, List<Offer> offers,
                                  Arrival arrival, boolean sent) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParadoxFactsPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "paradox_facts"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParadoxFactsPayload> STREAM_CODEC =
            StreamCodec.of(ParadoxFactsPayload::write, ParadoxFactsPayload::read);

    public ParadoxFactsPayload {
        machines = Map.copyOf(machines);
        stock = Map.copyOf(stock);
        recipes = Map.copyOf(recipes);
        offers = List.copyOf(offers);
    }

    @Override
    public CustomPacketPayload.Type<ParadoxFactsPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final ParadoxFactsPayload payload) {
        IHostAddress.write(buf, payload.host());
        buf.writeUtf(payload.network());
        buf.writeMap(payload.machines(), FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarInt);
        buf.writeMap(payload.stock(), FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarLong);
        buf.writeMap(payload.recipes(), FriendlyByteBuf::writeUtf, Runs.STREAM_CODEC);
        Offer.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.offers());
        Arrival.STREAM_CODEC.encode(buf, payload.arrival());
        buf.writeBoolean(payload.sent());
    }

    private static ParadoxFactsPayload read(final RegistryFriendlyByteBuf buf) {
        return new ParadoxFactsPayload(IHostAddress.read(buf), buf.readUtf(),
                buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarInt),
                buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarLong),
                buf.readMap(FriendlyByteBuf::readUtf, Runs.STREAM_CODEC),
                Offer.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), Arrival.STREAM_CODEC.decode(buf),
                buf.readBoolean());
    }

    /** What a network federated with this one holds of a thing and lets it take. */
    public record Offer(String thing, String network, long amount) {

        static final StreamCodec<ByteBuf, Offer> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Offer::thing,
                ByteBufCodecs.STRING_UTF8, Offer::network,
                ByteBufCodecs.VAR_LONG, Offer::amount,
                Offer::new);
    }

    /**
     * What is known of the runs of a recipe on the network.
     *
     * @param timed   how many of its last runs were timed
     * @param seconds what they took on the average
     * @param spans   the runs that came back in each {@link MachineTimes#SPAN_TICKS} of the last ten minutes
     */
    public record Runs(int timed, float seconds, List<Float> spans) {

        static final StreamCodec<ByteBuf, Runs> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Runs::timed,
                ByteBufCodecs.FLOAT, Runs::seconds,
                ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list(MachineTimes.SPANS)), Runs::spans,
                Runs::new);

        public Runs {
            spans = List.copyOf(spans);
        }

        /** How many runs came back in the last minute. */
        public double perMinute() {
            final int minute = 1_200 / MachineTimes.SPAN_TICKS;
            double out = 0.0;
            // The span under way is not over: the six before it are a whole minute.
            for (int i = Math.max(0, this.spans.size() - 1 - minute); i < this.spans.size() - 1; i++) {
                out += this.spans.get(i);
            }
            return out;
        }
    }

    /**
     * A machine that joined the plan by itself.
     *
     * @param machine the item that shows it, or empty for none lately
     * @param count   how many of its kind there are now
     * @param needed  how many the plan needs
     */
    public record Arrival(String machine, int count, int needed) {

        public static final Arrival NONE = new Arrival("", 0, 0);

        static final StreamCodec<ByteBuf, Arrival> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Arrival::machine,
                ByteBufCodecs.VAR_INT, Arrival::count,
                ByteBufCodecs.VAR_INT, Arrival::needed,
                Arrival::new);
    }
}
