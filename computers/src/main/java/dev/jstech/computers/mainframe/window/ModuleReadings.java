/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What the window of a Mainframe's module says of it, worked out on the server: how it stands, five facts of it, what
 * asks for attention and what to do about it, and the figures and names its picture is drawn from, whose order is each
 * kind's own.
 *
 * @param state   how it stands, in a word or two
 * @param tone    the state's colour
 * @param facts   its facts, top to bottom
 * @param title   what asks for attention, or what there is to know
 * @param note    what to do about it
 * @param noted   the title's colour
 * @param figures the numbers its picture is drawn from
 * @param words   the names and short words its picture is drawn from
 */
public record ModuleReadings(Text state, Tone tone, List<Fact> facts, Text title, Text note, Tone noted,
                             List<Integer> figures, List<Text> words) {

    /** Nothing read yet. */
    public static final ModuleReadings NONE = new ModuleReadings(Text.EMPTY, Tone.DIM, List.of(), Text.EMPTY,
            Text.EMPTY, Tone.DIM, List.of(), List.of());

    /* The most of anything a module tells, past any there is. */
    private static final int MOST = 64;
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Integer>> NUMBERS =
            ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(MOST));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Text>> WORDS =
            TextCodecs.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(MOST));

    public static final StreamCodec<RegistryFriendlyByteBuf, ModuleReadings> STREAM_CODEC = StreamCodec.of(
            (buf, read) -> {
                TextCodecs.STREAM_CODEC.encode(buf, read.state());
                buf.writeVarInt(read.tone().id());
                Fact.LIST.encode(buf, read.facts());
                TextCodecs.STREAM_CODEC.encode(buf, read.title());
                TextCodecs.STREAM_CODEC.encode(buf, read.note());
                buf.writeVarInt(read.noted().id());
                NUMBERS.encode(buf, read.figures());
                WORDS.encode(buf, read.words());
            },
            buf -> new ModuleReadings(TextCodecs.STREAM_CODEC.decode(buf), Tone.byId(buf.readVarInt()),
                    Fact.LIST.decode(buf), TextCodecs.STREAM_CODEC.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                    Tone.byId(buf.readVarInt()), NUMBERS.decode(buf), WORDS.decode(buf)));

    public ModuleReadings {
        facts = List.copyOf(facts);
        figures = List.copyOf(figures);
        words = List.copyOf(words);
    }

    /** The colour something is said in, by what it means. */
    public enum Tone implements IStableId {
        PLAIN(0), DIM(1), ACCENT(2), GREEN(3), AMBER(4), RED(5);

        private static final StableIds<Tone> IDS = StableIds.of(Tone.class);

        private final int id;

        Tone(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        static Tone byId(final int id) {
            return IDS.byId(id, PLAIN);
        }
    }

    /** One fact of a module: its name, what it is now, and the colour of that. */
    public record Fact(Text name, Text value, Tone tone) {

        private static final StreamCodec<RegistryFriendlyByteBuf, List<Fact>> LIST = StreamCodec.composite(
                TextCodecs.STREAM_CODEC, Fact::name,
                TextCodecs.STREAM_CODEC, Fact::value,
                ByteBufCodecs.VAR_INT.map(Tone::byId, Tone::id), Fact::tone,
                Fact::new).<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(MOST));

        static Fact of(final TextKey name, final Text value, final Tone tone) {
            return new Fact(name.text(), value, tone);
        }

        static Fact of(final TextKey name, final Text value) {
            return of(name, value, Tone.PLAIN);
        }

        static Fact of(final TextKey name, final TextKey value, final Tone tone) {
            return of(name, value.text(), tone);
        }
    }

    /** The same, with something else to say in the note's place. */
    ModuleReadings noting(final Text title, final Text note, final Tone tone) {
        return new ModuleReadings(this.state, this.tone, this.facts, title, note, tone, this.figures, this.words);
    }

    /** Figure {@code n}, or 0 where the module told fewer. */
    public int figure(final int n) {
        return n >= 0 && n < this.figures.size() ? this.figures.get(n) : 0;
    }

    /** Word {@code n}, or none where the module told fewer. */
    public Text word(final int n) {
        return n >= 0 && n < this.words.size() ? this.words.get(n) : Text.EMPTY;
    }
}
