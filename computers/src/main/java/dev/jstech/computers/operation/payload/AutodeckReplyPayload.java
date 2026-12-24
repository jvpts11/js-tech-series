/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What the computer answers an AutodeckCAD window: whether it worked and what to say, with the action's rows, and the
 * name of the network the computer is on, which the ribbon shows. The stock answers block ids with their counts; the
 * projectors their places, packed, with where each stands in the words; Assist its drafts as drawings' file text with
 * the blocks each is short of.
 *
 * @param window  the window that asked
 * @param action  what it asked, as {@link AutodeckActionPayload} names it
 * @param ok      whether it worked
 * @param message what to say
 * @param network the computer's network by its name, or its short id; empty off any network
 * @param words   the rows' words
 * @param numbers the rows' numbers
 */
public record AutodeckReplyPayload(int window, int action, boolean ok, Text message, String network,
                                   List<String> words, List<Long> numbers) implements CustomPacketPayload {

    /** The most rows an answer carries. */
    public static final int MAX_ROWS = 64;
    /** The longest network name an answer carries. */
    public static final int MAX_NETWORK = 64;

    public static final CustomPacketPayload.Type<AutodeckReplyPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "autodeck_reply"));

    private static final StreamCodec<ByteBuf, List<String>> WORDS =
            ByteBufCodecs.stringUtf8(StoredFile.MOST_CHARS).apply(ByteBufCodecs.list(MAX_ROWS));
    private static final StreamCodec<ByteBuf, List<Long>> NUMBERS =
            ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list(MAX_ROWS));

    // Written by hand: seven fields are more than the game's composite codec takes.
    public static final StreamCodec<RegistryFriendlyByteBuf, AutodeckReplyPayload> STREAM_CODEC =
            StreamCodec.of(AutodeckReplyPayload::write, AutodeckReplyPayload::read);

    /*
     * Held to what the packet carries, which past its caps would throw as it is written and drop the player. A word too
     * long is cut and not left out, since each row's word and number are matched by their place.
     */
    public AutodeckReplyPayload {
        network = TextBounds.clip(network, MAX_NETWORK);
        words = PayloadCodecs.first(words.stream().map(word -> TextBounds.clip(word, StoredFile.MOST_CHARS)).toList(),
                MAX_ROWS);
        numbers = PayloadCodecs.first(numbers, MAX_ROWS);
    }

    /** The same answer, telling the network {@code name}. */
    public AutodeckReplyPayload onNetwork(final String name) {
        return new AutodeckReplyPayload(this.window, this.action, this.ok, this.message, name, this.words,
                this.numbers);
    }

    @Override
    public CustomPacketPayload.Type<AutodeckReplyPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final AutodeckReplyPayload payload) {
        buf.writeVarInt(payload.window);
        buf.writeVarInt(payload.action);
        buf.writeBoolean(payload.ok);
        TextCodecs.STREAM_CODEC.encode(buf, payload.message);
        buf.writeUtf(payload.network, MAX_NETWORK);
        WORDS.encode(buf, payload.words);
        NUMBERS.encode(buf, payload.numbers);
    }

    private static AutodeckReplyPayload read(final RegistryFriendlyByteBuf buf) {
        final int window = buf.readVarInt();
        final int action = buf.readVarInt();
        final boolean ok = buf.readBoolean();
        final Text message = TextCodecs.STREAM_CODEC.decode(buf);
        final String network = buf.readUtf(MAX_NETWORK);
        return new AutodeckReplyPayload(window, action, ok, message, network, WORDS.decode(buf), NUMBERS.decode(buf));
    }
}
