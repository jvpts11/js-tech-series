/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Harborer Desktop's talk with the machine: asked with what to do to a container ({@code stop:NAME},
 * {@code start:NAME}, {@code rm:NAME}, or nothing) and which one's log to show, answered with the containers, the
 * images pulled, the machine's memory, the log and what the command came to.
 *
 * @param hostPos  the machine
 * @param ask      whether this is the window asking
 * @param action   what to do, empty for nothing
 * @param selected the container whose log the window shows
 * @param rows     the containers
 * @param images   the images the containers were made of
 * @param ramMb    the machine's memory
 * @param logs     the selected container's last lines
 * @param said     what the command came to, empty for none
 */
public record HarborPayload(IHostAddress hostPos, boolean ask, String action, String selected, List<Row> rows,
                            List<ImageRow> images, int ramMb, List<String> logs, String said)
        implements CustomPacketPayload {

    private static final int MAX = 32;
    private static final int TEXT = 96;

    public static final CustomPacketPayload.Type<HarborPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "harbor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HarborPayload> STREAM_CODEC =
            StreamCodec.of(HarborPayload::write, HarborPayload::read);

    public HarborPayload {
        rows = List.copyOf(rows.subList(0, Math.min(MAX, rows.size())));
        images = List.copyOf(images.subList(0, Math.min(MAX, images.size())));
        logs = List.copyOf(logs.subList(0, Math.min(MAX, logs.size())));
    }

    /** The window asking, with {@code action} and the log of {@code selected}. */
    public static HarborPayload asking(final IHostAddress hostPos, final String action, final String selected) {
        return new HarborPayload(hostPos, true, action, selected, List.of(), List.of(), 0, List.of(), "");
    }

    @Override
    public CustomPacketPayload.Type<HarborPayload> type() {
        return TYPE;
    }

    /**
     * One container: its name and image, whether it runs and how it ended, its ports, its share of the processors in
     * tenths of a percent, what it holds and may hold.
     */
    public record Row(String name, String image, boolean running, int exitCode, String ports, int cpuTenths,
                      int heldMb, int limitMb) {
    }

    /** One image pulled: its name and tag, its size and how many days ago it was made. */
    public record ImageRow(String ref, int sizeMb, int madeDays) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final HarborPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeUtf(clip(p.action()), TEXT);
        buf.writeUtf(clip(p.selected()), TEXT);
        buf.writeVarInt(p.rows().size());
        for (final Row r : p.rows()) {
            buf.writeUtf(clip(r.name()), TEXT);
            buf.writeUtf(clip(r.image()), TEXT);
            buf.writeBoolean(r.running());
            buf.writeVarInt(r.exitCode());
            buf.writeUtf(clip(r.ports()), TEXT);
            buf.writeVarInt(r.cpuTenths());
            buf.writeVarInt(r.heldMb());
            buf.writeVarInt(r.limitMb());
        }
        buf.writeVarInt(p.images().size());
        for (final ImageRow i : p.images()) {
            buf.writeUtf(clip(i.ref()), TEXT);
            buf.writeVarInt(i.sizeMb());
            buf.writeVarInt(i.madeDays());
        }
        buf.writeVarInt(p.ramMb());
        buf.writeVarInt(p.logs().size());
        for (final String line : p.logs()) {
            buf.writeUtf(clip(line), TEXT);
        }
        buf.writeUtf(clip(p.said()), TEXT);
    }

    private static HarborPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String action = buf.readUtf(TEXT);
        final String selected = buf.readUtf(TEXT);
        final int rowCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Row> rows = new ArrayList<>(rowCount);
        for (int i = 0; i < rowCount; i++) {
            rows.add(new Row(buf.readUtf(TEXT), buf.readUtf(TEXT), buf.readBoolean(), buf.readVarInt(),
                    buf.readUtf(TEXT), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
        }
        final int imageCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<ImageRow> images = new ArrayList<>(imageCount);
        for (int i = 0; i < imageCount; i++) {
            images.add(new ImageRow(buf.readUtf(TEXT), buf.readVarInt(), buf.readVarInt()));
        }
        final int ramMb = buf.readVarInt();
        final int logCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<String> logs = new ArrayList<>(logCount);
        for (int i = 0; i < logCount; i++) {
            logs.add(buf.readUtf(TEXT));
        }
        return new HarborPayload(hostPos, ask, action, selected, rows, images, ramMb, logs, buf.readUtf(TEXT));
    }

    private static String clip(final String text) {
        return text.length() > TEXT ? text.substring(0, TEXT) : text;
    }
}
