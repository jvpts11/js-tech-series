/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.program.cli.tab.LineChoice;
import dev.jstech.computers.program.cli.tab.LineChoices;
import dev.jstech.computers.program.cli.tab.LineCompleter;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: how the word at the caret of a line can be finished, for the prompt that asked. All of it goes in
 * one answer, so going round the choices afterwards asks the machine nothing.
 *
 * @param question the number of the question it answers
 * @param choices  the ways of finishing the word, with where the word stands in the line
 */
public record LineChoicesPayload(int question, LineChoices choices) implements CustomPacketPayload {

    /* The longest a choice reads in the list under the line; one that is cut there is still written whole. */
    private static final int MOST_SHOWN = 96;

    private static final StreamCodec<RegistryFriendlyByteBuf, LineChoice> CHOICE = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(LineCompleter.LONGEST_CHOICE), LineChoice::word,
            ByteBufCodecs.BOOL, LineChoice::goesOn,
            ByteBufCodecs.stringUtf8(MOST_SHOWN), choice -> TextBounds.clip(choice.shown(), MOST_SHOWN),
            LineChoice::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, List<LineChoice>> CHOICES =
            CHOICE.apply(ByteBufCodecs.list(LineCompleter.MOST_CHOICES));

    public static final Type<LineChoicesPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "line_choices"));

    /* More fields than the composite form takes, so it is written and read by hand. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LineChoicesPayload> STREAM_CODEC =
            StreamCodec.of(LineChoicesPayload::write, LineChoicesPayload::read);

    @Override
    public Type<LineChoicesPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final LineChoicesPayload payload) {
        final LineChoices choices = payload.choices();
        ByteBufCodecs.VAR_INT.encode(buf, payload.question());
        ByteBufCodecs.VAR_INT.encode(buf, choices.start());
        ByteBufCodecs.VAR_INT.encode(buf, choices.end());
        ByteBufCodecs.VAR_INT.encode(buf, (int) choices.quote());
        ByteBufCodecs.stringUtf8(LineCompleter.LONGEST_CHOICE).encode(buf, choices.shared());
        CHOICES.encode(buf, choices.choices());
        ByteBufCodecs.VAR_INT.encode(buf, choices.total());
        ByteBufCodecs.BOOL.encode(buf, choices.listed());
    }

    private static LineChoicesPayload read(final RegistryFriendlyByteBuf buf) {
        final int question = ByteBufCodecs.VAR_INT.decode(buf);
        final int start = ByteBufCodecs.VAR_INT.decode(buf);
        final int end = ByteBufCodecs.VAR_INT.decode(buf);
        final char quote = (char) ByteBufCodecs.VAR_INT.decode(buf).intValue();
        final String shared = ByteBufCodecs.stringUtf8(LineCompleter.LONGEST_CHOICE).decode(buf);
        final List<LineChoice> choices = CHOICES.decode(buf);
        final int total = ByteBufCodecs.VAR_INT.decode(buf);
        return new LineChoicesPayload(question, new LineChoices(start, end, quote, shared, choices, total,
                ByteBufCodecs.BOOL.decode(buf)));
    }
}
