/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a disk's item says of its files, the files themselves kept in the world's save (see {@link DiskFiles}): how
 * many there are, what they weigh, the first few by name and how many of each kind. It is all a tooltip shows, and
 * small enough to go to the players with the item however many files the disk holds.
 *
 * @param total  how many files the disk holds
 * @param weight what they weigh on it, in mB-equivalents at its own era
 * @param names  the first files' names, at most {@link #MOST_NAMES}
 * @param kinds  how many files of each extension
 */
public record FilesSummary(int total, long weight, List<String> names, Map<String, Integer> kinds) {

    /** A disk with no files. */
    public static final FilesSummary EMPTY = new FilesSummary(0, 0L, List.of(), Map.of());
    /** The most file names the summary keeps, as many as a tooltip lists. */
    public static final int MOST_NAMES = 16;
    /* The most kinds of file it counts: the kinds a machine knows, with room to spare. */
    private static final int MOST_KINDS = 64;

    public static final Codec<FilesSummary> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.INT.fieldOf("total").forGetter(FilesSummary::total),
            Codec.LONG.optionalFieldOf("weight", 0L).forGetter(FilesSummary::weight),
            Codec.STRING.listOf().optionalFieldOf("names", List.of()).forGetter(FilesSummary::names),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("kinds", Map.of())
                    .forGetter(FilesSummary::kinds)
    ).apply(builder, FilesSummary::new));

    public static final StreamCodec<ByteBuf, FilesSummary> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FilesSummary::total,
            ByteBufCodecs.VAR_LONG, FilesSummary::weight,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(MOST_NAMES)), FilesSummary::names,
            ByteBufCodecs.<ByteBuf, String, Integer, Map<String, Integer>>map(LinkedHashMap::new,
                    ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT, MOST_KINDS),
            FilesSummary::kinds,
            FilesSummary::new);

    public FilesSummary {
        names = List.copyOf(names);
        kinds = Map.copyOf(kinds);
    }

    /** The summary of {@code files}, which weigh {@code weight} on their disk. */
    public static FilesSummary of(final FilesystemContents files, final long weight) {
        if (files.files().isEmpty()) {
            return EMPTY;
        }
        // The first names and the counts the contents keep: a summary costs the same however many files there are.
        final List<String> names = new ArrayList<>(MOST_NAMES);
        for (final StoredFile file : files.files().values()) {
            if (names.size() >= MOST_NAMES) {
                break;
            }
            final int slash = file.path().lastIndexOf('/');
            names.add(slash < 0 ? file.path() : file.path().substring(slash + 1));
        }
        final Map<String, Integer> kinds = new LinkedHashMap<>();
        for (final Map.Entry<String, Integer> kind : files.kinds().entrySet()) {
            if (kinds.size() >= MOST_KINDS) {
                break;
            }
            kinds.put(kind.getKey(), kind.getValue());
        }
        return new FilesSummary(files.files().size(), weight, names, kinds);
    }

    public boolean isEmpty() {
        return total == 0;
    }
}
