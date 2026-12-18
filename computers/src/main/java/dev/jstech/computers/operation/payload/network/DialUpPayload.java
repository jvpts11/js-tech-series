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
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what Dial-Up Networking shows on a computer (computers/docs/design/internet.md): its modem and the
 * number it answers at, its connections, the call it is in, and how its modem answers. Passwords never cross: only
 * whether one is kept.
 *
 * @param hostPos     the computer
 * @param modem       its modem's name, empty with none
 * @param port        the serial port the system finds the modem on
 * @param number      the number the modem answers at, empty until it has one
 * @param connections its dial-up connections, in the order they were made
 * @param call        the call it is in, or {@link Call#NONE}
 * @param answer      how its modem answers
 * @param notice      why the last thing done was refused, empty when it was not
 */
public record DialUpPayload(IHostAddress hostPos, String modem, String port, String number,
                            List<Connection> connections, Call call, Answer answer, Text notice)
        implements CustomPacketPayload {

    /** The longest text any field carries. */
    public static final int MOST_TEXT = 64;
    /** The most connections a window lists. */
    public static final int MOST_CONNECTIONS = 16;
    /** The most words one action carries: a connection's place and its four fields. */
    public static final int MOST_ARGS = 6;
    /** A call's stages: none, the modems shaking hands, up. */
    public static final int NO_CALL = 0;
    public static final int DIALLING = 1;
    public static final int UP = 2;

    public static final CustomPacketPayload.Type<DialUpPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "dial_up"));

    /**
     * A dial-up connection.
     *
     * @param name     what it is called
     * @param number   the number it dials
     * @param user     the user name it signs in with
     * @param password whether it keeps a password
     */
    public record Connection(String name, String number, String user, boolean password) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Connection> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_TEXT), Connection::name,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Connection::number,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Connection::user,
                ByteBufCodecs.BOOL, Connection::password,
                Connection::new);

        public Connection {
            name = TextBounds.clip(name, MOST_TEXT);
            number = TextBounds.clip(number, MOST_TEXT);
            user = TextBounds.clip(user, MOST_TEXT);
        }
    }

    /**
     * The call the computer is in.
     *
     * @param stage     {@link #NO_CALL}, {@link #DIALLING} or {@link #UP}
     * @param outgoing  whether this computer dialled it
     * @param farName   the far network's name, or its number
     * @param farNumber the far modem's number
     * @param bps       the speed the modems agreed on
     * @param lagMs     how long a call across it waits
     * @param elapsed   how many ticks since it was dialled, or since it came up once it is up
     * @param handshake how many ticks the modems take to agree
     */
    public record Call(int stage, boolean outgoing, String farName, String farNumber, int bps, int lagMs,
                       long elapsed, int handshake) {

        /** No call. */
        public static final Call NONE = new Call(NO_CALL, false, "", "", 0, 0, 0L, 0);

        public static final StreamCodec<RegistryFriendlyByteBuf, Call> STREAM_CODEC = StreamCodec.of(
                (buf, call) -> {
                    buf.writeVarInt(call.stage());
                    buf.writeBoolean(call.outgoing());
                    buf.writeUtf(call.farName(), MOST_TEXT);
                    buf.writeUtf(call.farNumber(), MOST_TEXT);
                    buf.writeVarInt(call.bps());
                    buf.writeVarInt(call.lagMs());
                    buf.writeVarLong(call.elapsed());
                    buf.writeVarInt(call.handshake());
                },
                buf -> new Call(buf.readVarInt(), buf.readBoolean(), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt()));

        public Call {
            farName = TextBounds.clip(farName, MOST_TEXT);
            farNumber = TextBounds.clip(farNumber, MOST_TEXT);
            elapsed = Math.max(0L, elapsed);
        }
    }

    /**
     * How the modem answers.
     *
     * @param allow    whether it answers
     * @param password whether a password is set
     * @param rights   what a caller's network may do here, as port switches
     */
    public record Answer(boolean allow, boolean password, int rights) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Answer> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Answer::allow,
                ByteBufCodecs.BOOL, Answer::password,
                ByteBufCodecs.VAR_INT, Answer::rights,
                Answer::new);
    }

    /** Client to server: what Dial-Up Networking shows, asked for. */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_dial_up"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: something done in Dial-Up Networking, by its verb: {@code new}, {@code dial} (place, user
     * name, password, keep it 1 or 0, number), {@code hangup}, {@code delete} (place), {@code answer} (1 or 0, the
     * rights), {@code password} (the new one) and {@code drop} (the caller).
     */
    public record Act(IHostAddress hostPos, String verb, List<String> args) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Act> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "act_dial_up"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Act::hostPos,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Act::verb,
                ByteBufCodecs.stringUtf8(MOST_TEXT).apply(ByteBufCodecs.list(MOST_ARGS)), Act::args,
                Act::new);

        public Act {
            verb = TextBounds.clip(verb, MOST_TEXT);
            args = args.stream().limit(MOST_ARGS).map(a -> TextBounds.clip(a, MOST_TEXT)).toList();
        }

        @Override
        public CustomPacketPayload.Type<Act> type() {
            return TYPE;
        }
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Connection>> CONNECTIONS =
            Connection.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_CONNECTIONS));

    public static final StreamCodec<RegistryFriendlyByteBuf, DialUpPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                IHostAddress.STREAM_CODEC.encode(buf, payload.hostPos());
                buf.writeUtf(payload.modem(), MOST_TEXT);
                buf.writeUtf(payload.port(), MOST_TEXT);
                buf.writeUtf(payload.number(), MOST_TEXT);
                CONNECTIONS.encode(buf, payload.connections());
                Call.STREAM_CODEC.encode(buf, payload.call());
                Answer.STREAM_CODEC.encode(buf, payload.answer());
                TextCodecs.STREAM_CODEC.encode(buf, payload.notice());
            },
            buf -> new DialUpPayload(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                    buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), CONNECTIONS.decode(buf),
                    Call.STREAM_CODEC.decode(buf), Answer.STREAM_CODEC.decode(buf),
                    TextCodecs.STREAM_CODEC.decode(buf)));

    public DialUpPayload {
        modem = TextBounds.clip(modem, MOST_TEXT);
        port = TextBounds.clip(port, MOST_TEXT);
        number = TextBounds.clip(number, MOST_TEXT);
        connections = List.copyOf(connections.size() > MOST_CONNECTIONS ? connections.subList(0, MOST_CONNECTIONS)
                : connections);
    }

    @Override
    public CustomPacketPayload.Type<DialUpPayload> type() {
        return TYPE;
    }
}
