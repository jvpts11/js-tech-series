/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a portable's Files shows of apps' packages (computers/docs/design/wireless.md): those on the
 * device, the computers of its network, and the packages on the one looked at.
 *
 * @param device    the device's id
 * @param downloads the packages on the device
 * @param computers the personal computers of its network
 * @param looked    the one looked at, by its node; empty for none
 * @param found     the packages on it
 * @param note      what the last thing done in it came to; empty for nothing
 */
public record PortableFilesPayload(UUID device, List<FileRow> downloads, List<PortableGalleryPayload.Target> computers,
                                   String looked, List<FileRow> found, Text note) implements CustomPacketPayload {

    /** The most files listed of each. */
    public static final int MOST_FILES = 32;
    /** The longest a path runs. */
    public static final int MOST_PATH = 256;
    private static final int MOST_NODE = 64;

    public static final CustomPacketPayload.Type<PortableFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_files"));

    private static final StreamCodec<ByteBuf, List<FileRow>> FILES = FileRow.STREAM_CODEC.apply(
            ByteBufCodecs.list(MOST_FILES));
    private static final StreamCodec<ByteBuf, List<PortableGalleryPayload.Target>> COMPUTERS =
            PortableGalleryPayload.Target.STREAM_CODEC.apply(ByteBufCodecs.list(PortableGalleryPayload.MOST_TARGETS));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableFilesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableFilesPayload::device,
                    FILES, PortableFilesPayload::downloads,
                    COMPUTERS, PortableFilesPayload::computers,
                    ByteBufCodecs.stringUtf8(MOST_NODE), PortableFilesPayload::looked,
                    FILES, PortableFilesPayload::found,
                    TextCodecs.STREAM_CODEC, PortableFilesPayload::note,
                    PortableFilesPayload::new);

    public PortableFilesPayload {
        downloads = List.copyOf(downloads.subList(0, Math.min(MOST_FILES, downloads.size())));
        computers = List.copyOf(computers.subList(0, Math.min(PortableGalleryPayload.MOST_TARGETS, computers.size())));
        found = List.copyOf(found.subList(0, Math.min(MOST_FILES, found.size())));
    }

    @Override
    public CustomPacketPayload.Type<PortableFilesPayload> type() {
        return TYPE;
    }

    /**
     * A package's file.
     *
     * @param path  where it is, or its name on the device
     * @param chars how long it is, in characters
     */
    public record FileRow(String path, int chars) {

        public static final StreamCodec<ByteBuf, FileRow> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_PATH), FileRow::path,
                ByteBufCodecs.VAR_INT, FileRow::chars,
                FileRow::new);

        public FileRow {
            path = TextBounds.clip(path, MOST_PATH);
        }
    }
}
