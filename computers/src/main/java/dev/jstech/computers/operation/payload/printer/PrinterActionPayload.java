/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.printer;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A Printers folder's command on one of the machine's printers: pause or carry on printing, empty its queue, or make it
 * the default the Print dialog offers first. The machine answers with its printers as they then stand.
 *
 * @param hostPos the machine
 * @param printer the printer, by its packed position
 * @param action  one of the {@code ACTION_} values
 */
public record PrinterActionPayload(IHostAddress hostPos, long printer, int action) implements CustomPacketPayload {

    /** Pause the printer, or let a paused one carry on. */
    public static final int ACTION_PAUSE = 0;
    /** Take every document out of its queue. */
    public static final int ACTION_PURGE = 1;
    /** Make it the machine's default printer. */
    public static final int ACTION_DEFAULT = 2;

    public static final CustomPacketPayload.Type<PrinterActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "printer_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PrinterActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, PrinterActionPayload::hostPos,
                    ByteBufCodecs.VAR_LONG, PrinterActionPayload::printer,
                    ByteBufCodecs.VAR_INT, PrinterActionPayload::action,
                    PrinterActionPayload::new);

    @Override
    public CustomPacketPayload.Type<PrinterActionPayload> type() {
        return TYPE;
    }
}
