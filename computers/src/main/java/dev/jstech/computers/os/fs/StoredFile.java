/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.ai.CheckpointFile;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.vm.listing.PackedListing;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.util.Sizes;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * An immutable value representing a single file stored on a disk.
 *
 * <p>{@code content} is the serialised file payload as a UTF-8 string: plain text for text
 * types ({@link FileType#IQL}, {@link FileType#TXT}, etc.) and a serialised representation
 * for binary-ish types such as {@link FileType#CRAFT}.
 *
 * <p>This class is pure and carries no Minecraft dependency. Two files are equal when their path, type, content and
 * times are.
 *
 * <p>A file keeps what it weighs once that has been worked out: weighing one reads its whole content, and for an
 * archive or a database opens it, so a disk that weighed every file again each time one of them changed spent, on
 * each line a program added to a log, the price of every other file it held.
 */
public final class StoredFile {

    private final String path;
    private final FileType type;
    private final String content;
    private final long modified;
    private final long tick;
    /* What the content weighs in bytes, or {@link #UNWEIGHED}; the same whoever works it out, so no lock is needed. */
    private long bytes = UNWEIGHED;

    /** The tick of a file nothing says the tick of. */
    public static final long NO_TICK = -1L;

    /**
     * The most UTF-16 units a file holds. A file is shown and saved whole by the player's game, and every message that
     * carries one takes a string this long: one longer would be refused by dropping the player.
     */
    public static final int MOST_CHARS = 1 << 20;
    /** The most a compiled program's file holds, packed: a database engine or a game written in Sigma# fits. */
    public static final int MOST_PROGRAM_CHARS = 1 << 20;
    /**
     * How long each file is of a text kept over several of them, as a database's and a package of a mirror's are, and
     * how long a program's listing may be before it is kept packed. It is also what says that another part follows, so
     * it stays what the files already on disks were written with.
     */
    public static final int PART_CHARS = 32_767;
    /* The kinds whose files weigh what they say they hold, and not their own letters alone. */
    private static final Set<FileType> HOLDERS = Set.of(FileType.BAK, FileType.DS, FileType.MDL, FileType.CKPT,
            FileType.ARK);
    private static final long UNWEIGHED = -1L;
    /* How many contents were weighed since the game started, for the tests of what a write costs. */
    private static final AtomicLong WEIGHED = new AtomicLong();

    /**
     * A file.
     *
     * @param path     the full path of the file within the volume (e.g. {@code "script.iql"} for FLAT, or
     *                 {@code "scripts/daily.iql"} for HIERARCHICAL)
     * @param type     the file type
     * @param content  the file's text content encoded as a UTF-8 string
     * @param modified the world's day time (total ticks) the file was last written, as the machines' clocks have it;
     *                 {@code 0} means unknown
     * @param tick     the world's own tick it was last written in, which no bed and no command moves;
     *                 {@link #NO_TICK} for one written before that was kept
     */
    public StoredFile(final String path, final FileType type, final String content, final long modified,
                      final long tick) {
        this.path = path;
        this.type = type;
        this.content = content;
        this.modified = modified;
        this.tick = tick;
    }

    /** A file whose clock's time is known and its world's tick is not. */
    public StoredFile(final String path, final FileType type, final String content, final long modified) {
        this(path, type, content, modified, NO_TICK);
    }

    /** A file with an unknown modification time (0). */
    public StoredFile(final String path, final FileType type, final String content) {
        this(path, type, content, 0L);
    }

    /** The most a file holding {@code content} may hold: a text's, or a packed program's. */
    public static int mostOf(final String content) {
        return content.startsWith(PackedListing.HEAD) ? MOST_PROGRAM_CHARS : MOST_CHARS;
    }

    /** How many contents were weighed since the game started: what a test of a write's cost counts. */
    public static long weighed() {
        return WEIGHED.get();
    }

    /**
     * What a file of that type holding that content weighs, in bytes: its text, except that a recording weighs the
     * recording it names and an archive adds the recordings packed into it. A backup's and a database's file say what
     * they weigh in a text anyone can write, so neither ever weighs less than that text: one that says nothing at all
     * would fill a world's save from a disk with no room.
     */
    public static long bytesOf(final FileType type, final String content) {
        WEIGHED.incrementAndGet();
        final long text = content.getBytes(StandardCharsets.UTF_8).length;
        if (type.recording()) {
            final RecordingFile recording = RecordingFile.read(content);
            return recording == null ? text : recording.bytes();
        }
        if (type == FileType.BAK) {
            final BackupFile backup = BackupFile.read(content);
            return backup == null ? text : Math.max(text, backup.bytes());
        }
        // An AI's file weighs what it holds: a dataset its samples, a model and its checkpoints the model's weights.
        if (type == FileType.DS) {
            final DatasetFile dataset = DatasetFile.read(content);
            return dataset == null ? text : dataset.bytes();
        }
        if (type == FileType.MDL) {
            final ModelFile model = ModelFile.read(content);
            return model == null ? text : model.bytes();
        }
        if (type == FileType.CKPT) {
            final CheckpointFile checkpoint = CheckpointFile.read(content);
            return checkpoint == null ? text : checkpoint.bytes();
        }
        // A network engine's file weighs what the engine wrote into it, whatever its extension.
        final DatabaseFile data = DatabaseFile.read(content);
        if (data != null) {
            return Math.max(text, data.bytes());
        }
        return type == FileType.ARK ? Sizes.plus(text, Archive.recordingBytes(content)) : text;
    }

    /** The full path of the file within its volume. */
    public String path() {
        return path;
    }

    /** The file's type. */
    public FileType type() {
        return type;
    }

    /** The file's text content. */
    public String content() {
        return content;
    }

    /** The world's day time the file was last written, {@code 0} when unknown. */
    public long modified() {
        return modified;
    }

    /** The world's own tick the file was last written in, or {@link #NO_TICK}. */
    public long tick() {
        return tick;
    }

    /**
     * When the file last changed, as a program reads it: the world's tick, which is what a program's own clock counts.
     * One written before that was kept answers with the clock's time it has, until it is written again.
     */
    public long changed() {
        return tick == NO_TICK ? modified : tick;
    }

    /** The same file, as old as it was, by another path and as the kind that path makes it. */
    public StoredFile at(final String newPath, final FileType newType) {
        return new StoredFile(newPath, newType, content, modified, tick);
    }

    /**
     * The same file with {@code addition}, of {@code added} bytes, at its end, written at that moment. One that weighs
     * its own text is not weighed again: a program that adds a line to a long log pays for the line, not for the log.
     */
    StoredFile grown(final String addition, final long added, final long now, final long at) {
        final StoredFile out = new StoredFile(path, type, content + addition, now, at);
        if (weighsItsText()) {
            out.bytes = byteSize() + added;
        }
        return out;
    }

    /* Whether nothing but its letters says what it weighs, which its beginning tells of a database's file. */
    private boolean weighsItsText() {
        return !type.recording() && !HOLDERS.contains(type) && DatabaseFile.read(content) == null;
    }

    /** The file's size in bytes, as {@link #bytesOf} weighs it: worked out the first time it is asked, and kept. */
    public long byteSize() {
        long known = this.bytes;
        if (known == UNWEIGHED) {
            known = bytesOf(type, content);
            this.bytes = known;
        }
        return known;
    }

    /**
     * Returns the disk-space cost in mB-equivalents on a disk of {@code era}, rounded up
     * ({@link EraStorage#weightOfBytes}).
     */
    public long weight(final Era era) {
        return FsPaths.sizeMbEq(byteSize(), era);
    }

    @Override
    public boolean equals(final Object other) {
        return other == this || other instanceof StoredFile file && modified == file.modified && tick == file.tick
                && Objects.equals(path, file.path) && Objects.equals(type, file.type)
                && Objects.equals(content, file.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, type, content, modified, tick);
    }

    @Override
    public String toString() {
        return "StoredFile[path=" + path + ", type=" + type + ", content=" + content + ", modified=" + modified
                + ", tick=" + tick + "]";
    }
}
