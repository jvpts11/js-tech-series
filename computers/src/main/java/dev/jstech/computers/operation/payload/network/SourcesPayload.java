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
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Linux Mint's Software Sources (computers/docs/design/internet.md): the window asks for its sources and the mirrors
 * it can choose ({@link Ask}), the machine answers ({@link View}), and a mirror chosen for a line is written
 * ({@link Choose}).
 */
public final class SourcesPayload {

    /** The longest name carried. */
    public static final int MOST_TEXT = 128;
    /** The most mirrors listed. */
    public static final int MOST_ROWS = 64;
    /** The source code repositories, as a {@link Choose} line. */
    public static final int SOURCE_CODE = 2;
    /** The debug symbols, as a {@link Choose} line. */
    public static final int DEBUG = 3;

    private SourcesPayload() {
    }

    /** Client to server: the computer's sources and the mirrors it can choose. */
    public record Ask(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ask> TYPE = typeOf("sources_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.hostPos()),
                buf -> new Ask(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: points the line {@code line} (0 Main, 1 Base) at {@code address}, or for {@link #SOURCE_CODE}
     * and {@link #DEBUG} turns that component on ({@code yes}) or off.
     */
    public record Choose(IHostAddress hostPos, int line, String address) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Choose> TYPE = typeOf("sources_choose");
        public static final StreamCodec<RegistryFriendlyByteBuf, Choose> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeVarInt(p.line());
                    buf.writeUtf(p.address(), MOST_TEXT);
                },
                buf -> new Choose(IHostAddress.STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readUtf(MOST_TEXT)));

        public Choose {
            address = TextBounds.clip(address, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Choose> type() {
            return TYPE;
        }
    }

    /** Server to client: the mirror each line points at, the optional components, and the mirrors to choose. */
    public record View(IHostAddress hostPos, String main, String base, boolean sourceCode, boolean debug,
                       List<Choice> choices) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<View> TYPE = typeOf("sources_view");
        public static final StreamCodec<RegistryFriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.main(), MOST_TEXT);
                    buf.writeUtf(p.base(), MOST_TEXT);
                    buf.writeBoolean(p.sourceCode());
                    buf.writeBoolean(p.debug());
                    buf.writeVarInt(Math.min(p.choices().size(), MOST_ROWS));
                    for (int i = 0; i < p.choices().size() && i < MOST_ROWS; i++) {
                        final Choice choice = p.choices().get(i);
                        buf.writeUtf(TextBounds.clip(choice.address(), MOST_TEXT), MOST_TEXT);
                        buf.writeUtf(TextBounds.clip(choice.where(), MOST_TEXT), MOST_TEXT);
                        buf.writeVarInt(choice.percent());
                        buf.writeVarInt(choice.pingMs());
                    }
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final String main = buf.readUtf(MOST_TEXT);
                    final String base = buf.readUtf(MOST_TEXT);
                    final boolean sourceCode = buf.readBoolean();
                    final boolean debug = buf.readBoolean();
                    final int count = Math.min(buf.readVarInt(), MOST_ROWS);
                    final List<Choice> choices = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        choices.add(new Choice(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarInt(),
                                buf.readVarInt()));
                    }
                    return new View(host, main, base, sourceCode, debug, choices);
                });

        public View {
            main = TextBounds.clip(main, MOST_TEXT);
            base = TextBounds.clip(base, MOST_TEXT);
            choices = List.copyOf(choices);
        }

        @Override
        public CustomPacketPayload.Type<View> type() {
            return TYPE;
        }
    }

    /** One mirror to choose: its name, its network (empty for the computer's own), how complete, how far. */
    public record Choice(String address, String where, int percent, int pingMs) {
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> typeOf(final String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path));
    }
}
