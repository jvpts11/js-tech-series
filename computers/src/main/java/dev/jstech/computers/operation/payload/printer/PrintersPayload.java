/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.printer;

import dev.jstech.computers.printer.PrintedDocument;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the printers the computer at {@code hostPos} can print on, as its Print dialog lists them.
 *
 * @param hostPos  the computer
 * @param machine  the computer's host name, which the dialog says the printers are on
 * @param printers its printers, in the order the server finds them, the first being the default
 */
public record PrintersPayload(IHostAddress hostPos, String machine, List<Row> printers) implements CustomPacketPayload {

    /** The most printers one computer lists. */
    public static final int MAX_PRINTERS = 16;

    public static final CustomPacketPayload.Type<PrintersPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "printers"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PrintersPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, PrintersPayload::hostPos,
            ByteBufCodecs.stringUtf8(PrintedDocument.MAX_NAME), PrintersPayload::machine,
            Row.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_PRINTERS)), PrintersPayload::printers,
            PrintersPayload::new);

    public PrintersPayload {
        printers = List.copyOf(printers);
    }

    @Override
    public CustomPacketPayload.Type<PrintersPayload> type() {
        return TYPE;
    }

    /**
     * One printer.
     *
     * @param pos    its packed position
     * @param model  its {@code PrinterModel} name
     * @param status what it is doing
     * @param port   the port it is on
     * @param paper  the sheets in its tray
     * @param paused  whether its printing is paused
     * @param waiting how many documents wait in its queue
     * @param chosen  whether it is the machine's default printer, the one the Print dialog offers first
     */
    public record Row(long pos, String model, Text status, String port, int paper, boolean paused, int waiting,
                      boolean chosen) {

        private static final StreamCodec<ByteBuf, String> MODEL = ByteBufCodecs.stringUtf8(48);
        private static final StreamCodec<ByteBuf, String> PORT = ByteBufCodecs.stringUtf8(16);

        public static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.of(
                (buf, row) -> {
                    buf.writeVarLong(row.pos());
                    MODEL.encode(buf, row.model());
                    TextCodecs.STREAM_CODEC.encode(buf, row.status());
                    PORT.encode(buf, row.port());
                    buf.writeVarInt(row.paper());
                    buf.writeBoolean(row.paused());
                    buf.writeVarInt(row.waiting());
                    buf.writeBoolean(row.chosen());
                },
                buf -> new Row(buf.readVarLong(), MODEL.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                        PORT.decode(buf), buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readBoolean()));
    }
}
