/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.computers.os.harbor.OwnImage;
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
 * @param images   the images the machine has: those the containers were made of, and those players built
 * @param registry the images there are to run: the network registry's, and those on its Mirror
 * @param ramMb    the machine's memory
 * @param logs     the selected container's last lines
 * @param said     what the command came to, empty for none
 */
public record HarborPayload(IHostAddress hostPos, boolean ask, String action, String selected, List<Row> rows,
                            List<ImageRow> images, List<ImageRow> registry, int ramMb, List<String> logs, String said)
        implements CustomPacketPayload {

    private static final int MAX = 32;
    private static final int TEXT = 96;

    public static final CustomPacketPayload.Type<HarborPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "harbor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HarborPayload> STREAM_CODEC =
            StreamCodec.of(HarborPayload::write, HarborPayload::read);

    public HarborPayload {
        rows = List.copyOf(rows.subList(0, Math.min(MAX, rows.size())));
        // As many as players built: what they make has no most.
        images = List.copyOf(images);
        registry = List.copyOf(registry);
        logs = List.copyOf(logs.subList(0, Math.min(MAX, logs.size())));
    }

    /** The window asking, with {@code action} and the log of {@code selected}. */
    public static HarborPayload asking(final IHostAddress hostPos, final String action, final String selected) {
        return new HarborPayload(hostPos, true, action, selected, List.of(), List.of(), List.of(), 0, List.of(), "");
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

    /**
     * One image: its name and tag, its size in bytes, how many days ago it was made, and whether a player built it.
     */
    public record ImageRow(String ref, long bytes, int madeDays, boolean own) {

        private static final long MEGABYTE = 1_024L * 1_024L;

        /** One of the network registry's own. */
        public static ImageRow of(final HarborImages.Image image) {
            return new ImageRow(image.ref(), image.sizeMb() * MEGABYTE, image.madeDays(), false);
        }

        /** One a player built, seen on the world's day {@code today}. */
        public static ImageRow of(final OwnImage image, final long today) {
            return new ImageRow(image.ref(), image.bytes(), (int) Math.max(0L, today - image.made()), true);
        }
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
        writeImages(buf, p.images());
        writeImages(buf, p.registry());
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
        final List<ImageRow> images = readImages(buf);
        final List<ImageRow> registry = readImages(buf);
        final int ramMb = buf.readVarInt();
        final int logCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<String> logs = new ArrayList<>(logCount);
        for (int i = 0; i < logCount; i++) {
            logs.add(buf.readUtf(TEXT));
        }
        return new HarborPayload(hostPos, ask, action, selected, rows, images, registry, ramMb, logs,
                buf.readUtf(TEXT));
    }

    private static void writeImages(final RegistryFriendlyByteBuf buf, final List<ImageRow> images) {
        buf.writeVarInt(images.size());
        for (final ImageRow i : images) {
            buf.writeUtf(clip(i.ref()), TEXT);
            buf.writeVarLong(i.bytes());
            buf.writeVarInt(i.madeDays());
            buf.writeBoolean(i.own());
        }
    }

    private static List<ImageRow> readImages(final RegistryFriendlyByteBuf buf) {
        final int count = buf.readVarInt();
        final List<ImageRow> images = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            images.add(new ImageRow(buf.readUtf(TEXT), buf.readVarLong(), buf.readVarInt(), buf.readBoolean()));
        }
        return images;
    }

    private static String clip(final String text) {
        return text.length() > TEXT ? text.substring(0, TEXT) : text;
    }
}
