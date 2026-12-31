/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.contraption;

import dev.jstech.computers.contraption.ContraptionBook;
import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.contraption.ContraptionWatch;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the contraptions a network reaches, those it remembers and does not reach now, and all there is
 * to know of the one looked at.
 */
public record ContraptionsPayload(IHostAddress host, List<Row> rows, Optional<Detail> detail)
        implements CustomPacketPayload {

    public static final int MOST_ROWS = 128;
    public static final int MOST_THINGS = 128;
    private static final int KEY = 128;
    private static final int NAME = 64;

    public static final CustomPacketPayload.Type<ContraptionsPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "contraptions"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ContraptionsPayload> STREAM_CODEC =
            StreamCodec.of(ContraptionsPayload::write, ContraptionsPayload::read);

    /**
     * One contraption in the list.
     *
     * @param shape    what sort of thing it is, by its serialized name
     * @param state    what it does now, in words; when it was last seen for one out of reach
     * @param mood     how its state is lit: 0 still, 1 going, 2 waiting for something
     * @param reached  whether the network reaches it now
     */
    public record Row(String key, String name, String shape, Text state, byte mood, boolean reached) {

        public static final byte STILL = 0;
        public static final byte GOING = 1;
        public static final byte WAITING = 2;

        public Row {
            key = TextBounds.clip(key, KEY);
            name = TextBounds.clip(name, NAME);
        }
    }

    /**
     * Something aboard with a name.
     *
     * @param detail what it is, in words
     * @param x      where it stands among the blocks of the part numbered {@code part}
     */
    public record Thing(String id, String name, Text detail, int value, int part, float x, float y, float z) {

        public Thing {
            id = TextBounds.clip(id, KEY);
            name = TextBounds.clip(name, NAME);
        }
    }

    /**
     * The one looked at.
     *
     * @param speed    tenths of a block a second, and {@code climb} how many of them up, or down below nothing
     * @param turn     tenths of a turn a minute it goes round on the spot, 0 for what does not turn
     * @param heading  degrees from north towards east
     * @param items   how many items are stowed aboard, and {@code room} how many at most
     * @param stress   what its kinetic network carries, and {@code capacity} what it can, in su
     * @param blocks   how many blocks it is made of
     */
    public record Detail(String key, int height, int speed, int climb, int turn, int heading, int stores, long items,
                         long room, long stress, long capacity, int blocks, List<Thing> things, List<String> panel,
                         List<ContraptionRule> rules, List<Integer> heights) {

        public Detail {
            things = List.copyOf(things.subList(0, Math.min(MOST_THINGS, things.size())));
            panel = List.copyOf(panel);
            rules = List.copyOf(rules);
            heights = List.copyOf(heights);
        }
    }

    public ContraptionsPayload {
        rows = List.copyOf(rows.subList(0, Math.min(MOST_ROWS, rows.size())));
    }

    private static void write(final RegistryFriendlyByteBuf buf, final ContraptionsPayload payload) {
        IHostAddress.write(buf, payload.host);
        all(buf, payload.rows, (to, row) -> {
            to.writeUtf(row.key(), KEY);
            to.writeUtf(row.name(), NAME);
            to.writeUtf(row.shape(), NAME);
            TextCodecs.STREAM_CODEC.encode(to, row.state());
            to.writeByte(row.mood());
            to.writeBoolean(row.reached());
        });
        buf.writeBoolean(payload.detail.isPresent());
        payload.detail.ifPresent(one -> {
            buf.writeUtf(one.key(), KEY);
            buf.writeVarInt(one.height());
            buf.writeVarInt(one.speed());
            buf.writeVarInt(one.climb());
            buf.writeVarInt(one.turn());
            buf.writeVarInt(one.heading());
            buf.writeVarInt(one.stores());
            buf.writeVarLong(one.items());
            buf.writeVarLong(one.room());
            buf.writeVarLong(one.stress());
            buf.writeVarLong(one.capacity());
            buf.writeVarInt(one.blocks());
            all(buf, one.things(), (to, thing) -> {
                to.writeUtf(thing.id(), KEY);
                to.writeUtf(thing.name(), NAME);
                TextCodecs.STREAM_CODEC.encode(to, thing.detail());
                to.writeVarInt(thing.value());
                to.writeVarInt(thing.part());
                to.writeFloat(thing.x());
                to.writeFloat(thing.y());
                to.writeFloat(thing.z());
            });
            all(buf, one.panel(), (to, id) -> to.writeUtf(id, KEY));
            all(buf, one.rules(), ContraptionsPayload::writeRule);
            all(buf, one.heights(), FriendlyByteBuf::writeVarInt);
        });
    }

    private static ContraptionsPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final List<Row> rows = all(buf, MOST_ROWS, from -> new Row(from.readUtf(KEY), from.readUtf(NAME),
                from.readUtf(NAME), TextCodecs.STREAM_CODEC.decode(from), from.readByte(), from.readBoolean()));
        if (!buf.readBoolean()) {
            return new ContraptionsPayload(host, rows, Optional.empty());
        }
        return new ContraptionsPayload(host, rows, Optional.of(new Detail(buf.readUtf(KEY), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readVarInt(),
                all(buf, MOST_THINGS, from -> new Thing(
                        from.readUtf(KEY), from.readUtf(NAME), TextCodecs.STREAM_CODEC.decode(from),
                        from.readVarInt(), from.readVarInt(), from.readFloat(), from.readFloat(), from.readFloat())),
                all(buf, ContraptionBook.MOST_ON_PANEL, from -> from.readUtf(KEY)),
                all(buf, ContraptionRule.MOST, ContraptionsPayload::readRule),
                all(buf, ContraptionWatch.HEIGHTS, FriendlyByteBuf::readVarInt))));
    }

    static void writeRule(final RegistryFriendlyByteBuf buf, final ContraptionRule rule) {
        buf.writeUtf(rule.subject(), KEY);
        buf.writeUtf(rule.test().serializedName(), NAME);
        buf.writeVarInt(rule.value());
        all(buf, rule.acts(), (to, act) -> {
            to.writeUtf(act.thing(), KEY);
            to.writeVarInt(act.value());
        });
        buf.writeBoolean(rule.on());
    }

    static ContraptionRule readRule(final RegistryFriendlyByteBuf buf) {
        return new ContraptionRule(buf.readUtf(KEY), ContraptionRule.Is.named(buf.readUtf(NAME)), buf.readVarInt(),
                all(buf, ContraptionRule.MOST_ACTS, from -> new ContraptionRule.Act(from.readUtf(KEY),
                        from.readVarInt())), buf.readBoolean());
    }

    private static <T> void all(final RegistryFriendlyByteBuf buf, final List<T> list,
                                final BiConsumer<RegistryFriendlyByteBuf, T> one) {
        buf.writeVarInt(list.size());
        list.forEach(each -> one.accept(buf, each));
    }

    /* Bounded both ways: a count no server of ours sends reads as the most there may be. */
    private static <T> List<T> all(final RegistryFriendlyByteBuf buf, final int most,
                                   final Function<RegistryFriendlyByteBuf, T> one) {
        final int count = Math.max(0, Math.min(buf.readVarInt(), most));
        final List<T> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(one.apply(buf));
        }
        return out;
    }

    @Override
    public CustomPacketPayload.Type<ContraptionsPayload> type() {
        return TYPE;
    }
}
