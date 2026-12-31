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
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.LongText;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

/**
 * The filesystem contents of a disk volume: an immutable, path-keyed map of {@link StoredFile}
 * entries plus a set of explicit, empty-capable directory paths.
 *
 * <p>Files are stored by their full path; directories are normally implicit in those paths, but a
 * hierarchical volume also keeps a separate set of directory paths so an <em>empty</em> folder
 * (one with no files yet) still persists. Directories cost no disk weight; only files consume
 * space. Flat volumes (MC-DOS) never populate the directory set, so they behave exactly as before.
 *
 * <p>Persistence and network sync mirror the {@code ServerStorageContents} pattern: a private
 * {@code Line} record serialises each file, and the directory set serialises as a plain string
 * list under an optional field so older disks (without the field) still load.
 *
 * <p>Two contents are equal when their files and their directories are. What the files weigh together, and how
 * many there are of each kind, is kept once worked out and handed on to the contents made from these with one file
 * put in or taken out, changed by that file alone: a disk a program adds a line to each tick is then weighed once,
 * not once for every line, each time through every file it holds.
 */
public final class FilesystemContents {

    private final Map<String, StoredFile> files;
    private final Set<String> directories;
    /* What the files weigh on a disk of the era last asked about; null until one is asked. */
    private Weighed weighed;
    /* How many files there are of each extension, in the order each first came; null until asked. */
    private Map<String, Integer> kinds;

    /** An empty filesystem (no files and no directories). */
    public static final FilesystemContents EMPTY = new FilesystemContents(Map.of(), Set.of());
    /** The most files a disk keeps: as many as its contents can be sent with to the players who hold it. */
    public static final int MOST_FILES = 16_384;
    /** The most folders a disk keeps made on their own, for the same reason. */
    public static final int MOST_DIRS = 4_096;

    /** The contents holding {@code files} and {@code directories}, each copied so nothing changes them after. */
    public FilesystemContents(final Map<String, StoredFile> files, final Set<String> directories) {
        this(Collections.unmodifiableMap(new LinkedHashMap<>(files)),
                Collections.unmodifiableSet(new LinkedHashSet<>(directories)), null, null);
    }

    /* Of collections already this object's own, with what is known of the ones it was made from. */
    private FilesystemContents(final Map<String, StoredFile> files, final Set<String> directories,
                               final Weighed weighed, final Map<String, Integer> kinds) {
        this.files = files;
        this.directories = directories;
        this.weighed = weighed;
        this.kinds = kinds;
    }

    /**
     * Convenience constructor for a volume with files but no explicit empty directories.
     * Equivalent to {@code new FilesystemContents(files, Set.of())}.
     *
     * @param files the path-keyed file map
     */
    public FilesystemContents(final Map<String, StoredFile> files) {
        this(files, Set.of());
    }

    // Codec / StreamCodec (mirrors ServerStorageContents)

    /**
     * One persisted line: path + extension string + content.
     * The extension is stored as a string so unknown extensions survive round-trips.
     */
    private record Line(String path, String ext, String content, long mod, long tick) {
        // A file of multi-byte text can pass what one string tag holds well before it reaches the most a file holds.
        static final Codec<Line> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Codec.STRING.fieldOf("path").forGetter(Line::path),
                Codec.STRING.fieldOf("ext").forGetter(Line::ext),
                LongText.CODEC.fieldOf("content").forGetter(Line::content),
                Codec.LONG.optionalFieldOf("mod", 0L).forGetter(Line::mod),
                Codec.LONG.optionalFieldOf("tick", StoredFile.NO_TICK).forGetter(Line::tick)
        ).apply(builder, Line::new));

        static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Line::path,
                ByteBufCodecs.STRING_UTF8, Line::ext,
                ByteBufCodecs.stringUtf8(StoredFile.MOST_PROGRAM_CHARS), Line::content,
                ByteBufCodecs.VAR_LONG, Line::mod,
                ByteBufCodecs.VAR_LONG, Line::tick,
                Line::new);
    }

    private static FilesystemContents fromParts(final List<Line> lines, final List<String> dirs) {
        final Map<String, StoredFile> map = new LinkedHashMap<>();
        for (final Line line : lines) {
            // The kind comes from the stored extension; a kind the machines do not know is stored with none.
            final FileType type = FileType.of(line.ext());
            // A file that grew past what a file holds before there was a cap is cut to it, so the disk travels.
            final String content = TextBounds.clip(line.content(), StoredFile.mostOf(line.content()));
            map.put(line.path(), new StoredFile(line.path(), type, content, line.mod(), line.tick()));
        }
        return new FilesystemContents(map, new LinkedHashSet<>(dirs));
    }

    private static <T> List<T> first(final List<T> all, final int most) {
        return all.size() > most ? all.subList(0, most) : all;
    }

    private static List<Line> toLines(final FilesystemContents contents) {
        final List<Line> lines = new ArrayList<>(contents.files.size());
        contents.files.forEach((path, file) ->
                lines.add(new Line(path, file.type().extension(), file.content(), file.modified(), file.tick())));
        return lines;
    }

    private static List<String> toDirs(final FilesystemContents contents) {
        return new ArrayList<>(contents.directories);
    }

    /** Persistent codec (NBT / JSON). The {@code dirs} field is optional for back-compatibility. */
    public static final Codec<FilesystemContents> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Line.CODEC.listOf().optionalFieldOf("files", List.of()).forGetter(FilesystemContents::toLines),
            Codec.STRING.listOf().optionalFieldOf("dirs", List.of()).forGetter(FilesystemContents::toDirs)
    ).apply(builder, FilesystemContents::fromParts));

    /**
     * Network stream codec (packet sync). A disk saved with more than it may hold, before the limits were kept, is
     * sent with what fits: a list longer than its cap is not cut on the way but drops the player from the game, and a
     * disk sits in an inventory that is sent again at every login.
     */
    public static final StreamCodec<RegistryFriendlyByteBuf, FilesystemContents> STREAM_CODEC =
            StreamCodec.composite(
                    Line.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_FILES))
                            .map(Function.identity(), lines -> first(lines, MOST_FILES)),
                    FilesystemContents::toLines,
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(MOST_DIRS))
                            .map(Function.identity(), dirs -> first(dirs, MOST_DIRS)),
                    FilesystemContents::toDirs,
                    FilesystemContents::fromParts);

    // Space accounting

    /**
     * Returns the total disk weight consumed by all stored files, in mB-equivalents on a disk of
     * {@code era}. Directories are free, so they do not contribute.
     */
    public long usedWeight(final Era era) {
        final Weighed known = this.weighed;
        if (known != null && Objects.equals(known.era(), era)) {
            return known.weight();
        }
        long sum = 0L;
        for (final StoredFile file : files.values()) {
            sum += file.weight(era);
        }
        this.weighed = new Weighed(era, sum);
        return sum;
    }

    /** The path-keyed files, in the order they were put in; never changed. */
    public Map<String, StoredFile> files() {
        return files;
    }

    /** The folders kept on their own, in the order they were made; never changed. */
    public Set<String> directories() {
        return directories;
    }

    /** How many files there are of each extension, in the order each first came; never changed. */
    public Map<String, Integer> kinds() {
        Map<String, Integer> known = this.kinds;
        if (known == null) {
            final Map<String, Integer> counted = new LinkedHashMap<>();
            for (final StoredFile file : files.values()) {
                counted.merge(file.type().extension(), 1, Integer::sum);
            }
            known = Collections.unmodifiableMap(counted);
            this.kinds = known;
        }
        return known;
    }

    // Immutable mutations

    /**
     * Returns a new {@link FilesystemContents} with {@code file} added (or replacing any
     * existing entry at the same path). The directory set is preserved.
     *
     * @param file the file to add or replace
     * @return a new instance containing the updated entry
     */
    public FilesystemContents with(final StoredFile file) {
        final Map<String, StoredFile> copy = new LinkedHashMap<>(files);
        final StoredFile had = copy.put(file.path(), file);
        return new FilesystemContents(Collections.unmodifiableMap(copy), directories, weighedWith(had, file),
                kindsWith(had, file));
    }

    /**
     * Returns a new {@link FilesystemContents} with the entry at {@code path} removed.
     * If no such entry exists the returned instance is equal to {@code this}.
     *
     * @param path the path of the file to remove
     * @return a new instance without that entry
     */
    public FilesystemContents without(final String path) {
        if (!files.containsKey(path)) {
            return this;
        }
        final Map<String, StoredFile> copy = new LinkedHashMap<>(files);
        final StoredFile had = copy.remove(path);
        return new FilesystemContents(Collections.unmodifiableMap(copy), directories, weighedWith(had, null),
                kindsWith(had, null));
    }

    /**
     * Returns a new {@link FilesystemContents} with the directory {@code path} present. If it is
     * already present the returned instance is equal to {@code this}.
     *
     * @param path the directory path to add
     * @return a new instance that includes the directory
     */
    public FilesystemContents withDir(final String path) {
        if (directories.contains(path)) {
            return this;
        }
        final Set<String> copy = new LinkedHashSet<>(directories);
        copy.add(path);
        return new FilesystemContents(files, Collections.unmodifiableSet(copy), weighed, kinds);
    }

    /**
     * Returns a new {@link FilesystemContents} with the directory {@code path} removed from the
     * explicit directory set. Files are untouched (callers that delete a folder remove its files
     * separately). If the directory is absent the returned instance is equal to {@code this}.
     *
     * @param path the directory path to remove
     * @return a new instance without that directory entry
     */
    public FilesystemContents withoutDir(final String path) {
        if (!directories.contains(path)) {
            return this;
        }
        final Set<String> copy = new LinkedHashSet<>(directories);
        copy.remove(path);
        return new FilesystemContents(files, Collections.unmodifiableSet(copy), weighed, kinds);
    }

    /**
     * Returns {@code true} if {@code path} is present in the explicit directory set.
     *
     * @param path the directory path to test
     * @return true if the directory exists explicitly
     */
    public boolean hasDir(final String path) {
        return directories.contains(path);
    }

    @Override
    public boolean equals(final Object other) {
        return other == this || other instanceof FilesystemContents contents && files.equals(contents.files)
                && directories.equals(contents.directories);
    }

    @Override
    public int hashCode() {
        return 31 * files.hashCode() + directories.hashCode();
    }

    @Override
    public String toString() {
        return "FilesystemContents[files=" + files + ", directories=" + directories + "]";
    }

    /*
     * What these weigh with {@code had} taken out and {@code put} in, either of them null for none: the weight known
     * changed by those two alone, or nothing known when none is.
     */
    private Weighed weighedWith(final StoredFile had, final StoredFile put) {
        final Weighed known = this.weighed;
        if (known == null) {
            return null;
        }
        final Era era = known.era();
        return new Weighed(era, known.weight() - (had == null ? 0L : had.weight(era))
                + (put == null ? 0L : put.weight(era)));
    }

    /* The count of each kind with {@code had} taken out and {@code put} in; nothing known when none is. */
    private Map<String, Integer> kindsWith(final StoredFile had, final StoredFile put) {
        final Map<String, Integer> known = this.kinds;
        if (known == null) {
            return null;
        }
        final String was = had == null ? null : had.type().extension();
        final String is = put == null ? null : put.type().extension();
        if (Objects.equals(was, is)) {
            return known;
        }
        final Map<String, Integer> counted = new LinkedHashMap<>(known);
        if (was != null) {
            counted.computeIfPresent(was, (kind, count) -> count > 1 ? count - 1 : null);
        }
        if (is != null) {
            counted.merge(is, 1, Integer::sum);
        }
        return Collections.unmodifiableMap(counted);
    }

    /* What the files weigh together on a disk of {@code era}. */
    private record Weighed(Era era, long weight) {
    }
}
