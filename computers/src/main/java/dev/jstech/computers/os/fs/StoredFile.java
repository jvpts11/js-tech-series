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
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.util.Sizes;

import java.nio.charset.StandardCharsets;

/**
 * An immutable value representing a single file stored on a disk.
 *
 * <p>{@code content} is the serialised file payload as a UTF-8 string: plain text for text
 * types ({@link FileType#IQL}, {@link FileType#TXT}, etc.) and a serialised representation
 * for binary-ish types such as {@link FileType#CRAFT}.
 *
 * <p>This record is pure and carries no Minecraft dependency.
 *
 * @param path    the full path of the file within the volume (e.g. {@code "script.iql"}
 *                for FLAT, or {@code "scripts/daily.iql"} for HIERARCHICAL)
 * @param type    the file type
 * @param content the file's text content encoded as a UTF-8 string
 * @param modified the world game time (total ticks) the file was last written; {@code 0} means unknown
 */
public record StoredFile(String path, FileType type, String content, long modified) {

    /**
     * The most UTF-16 units a file holds. A disk travels to the player's game with every file on it, and the wire
     * refuses a longer string by dropping the player, so no file grows past it.
     */
    public static final int MOST_CHARS = 32_767;

    /** A file with an unknown modification time (0). */
    public StoredFile(final String path, final FileType type, final String content) {
        this(path, type, content, 0L);
    }

    /**
     * What a file of that type holding that content weighs, in bytes: its text, except that a recording weighs the
     * recording it names and an archive adds the recordings packed into it.
     */
    public static long bytesOf(final FileType type, final String content) {
        final long text = content.getBytes(StandardCharsets.UTF_8).length;
        if (type.recording()) {
            final RecordingFile recording = RecordingFile.read(content);
            return recording == null ? text : recording.bytes();
        }
        if (type == FileType.BAK) {
            final BackupFile backup = BackupFile.read(content);
            return backup == null ? text : backup.bytes();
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
            return data.bytes();
        }
        return type == FileType.ARK ? Sizes.plus(text, Archive.recordingBytes(content)) : text;
    }

    /** The file's size in bytes, as {@link #bytesOf} weighs it. */
    public long byteSize() {
        return bytesOf(type, content);
    }

    /**
     * Returns the disk-space cost in mB-equivalents on a disk of {@code era}, rounded up
     * ({@link EraStorage#weightOfBytes}).
     */
    public long weight(final Era era) {
        return FsPaths.sizeMbEq(byteSize(), era);
    }
}
