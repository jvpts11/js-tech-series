/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what Frames 12's Autopilot answered on the machine at {@code hostPos}, for its pane; and, for the
 * empty request a desktop opens with, whether it runs there at all.
 *
 * @param hostPos   the machine
 * @param request   what it was asked, which a yes sends back; empty for the question whether it runs
 * @param said      its answer, a sentence each
 * @param plan      what it did or would do, a row each, each done or waiting
 * @param asks      whether a row waits for the player's yes
 * @param open      a program it opens, by its id; empty for none
 * @param available whether it runs on that machine, which puts its box in the taskbar
 * @param tops      the INT8 TOPS of the machine's neural processor, which its pane names
 */
public record AutopilotReplyPayload(IHostAddress hostPos, String request, List<Text> said,
                                    List<Autopilot.Row> plan, boolean asks, String open, boolean available, int tops)
        implements CustomPacketPayload {

    private static final int MOST_LINES = 16;
    private static final int MOST_ID = 128;

    public static final CustomPacketPayload.Type<AutopilotReplyPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "autopilot_reply"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Autopilot.Row> ROW = StreamCodec.of(
            (buf, row) -> {
                TextCodecs.STREAM_CODEC.encode(buf, row.text());
                buf.writeVarInt(row.count());
                buf.writeBoolean(row.done());
            },
            buf -> new Autopilot.Row(TextCodecs.STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readBoolean()));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Text>> LINES =
            TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_LINES)).cast();
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Autopilot.Row>> ROWS =
            ROW.apply(ByteBufCodecs.list(MOST_LINES));

    public static final StreamCodec<RegistryFriendlyByteBuf, AutopilotReplyPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                buf.writeUtf(p.request(), AskAutopilotPayload.MOST_REQUEST);
                LINES.encode(buf, p.said());
                ROWS.encode(buf, p.plan());
                buf.writeBoolean(p.asks());
                buf.writeUtf(p.open(), MOST_ID);
                buf.writeBoolean(p.available());
                buf.writeVarInt(p.tops());
            },
            buf -> new AutopilotReplyPayload(IHostAddress.STREAM_CODEC.decode(buf),
                    buf.readUtf(AskAutopilotPayload.MOST_REQUEST), LINES.decode(buf), ROWS.decode(buf),
                    buf.readBoolean(), buf.readUtf(MOST_ID), buf.readBoolean(), buf.readVarInt()));

    public AutopilotReplyPayload {
        said = List.copyOf(said.size() > MOST_LINES ? new ArrayList<>(said.subList(0, MOST_LINES)) : said);
        plan = List.copyOf(plan.size() > MOST_LINES ? new ArrayList<>(plan.subList(0, MOST_LINES)) : plan);
    }

    /** The reply carrying what Autopilot answered to that request, and whether and on what it runs. */
    public static AutopilotReplyPayload of(final IHostAddress host, final String request, final Autopilot.Reply reply,
                                           final boolean available, final int tops) {
        return new AutopilotReplyPayload(host, request, reply.said(), reply.plan(), reply.asks(), reply.open(),
                available, tops);
    }

    @Override
    public CustomPacketPayload.Type<AutopilotReplyPayload> type() {
        return TYPE;
    }
}
