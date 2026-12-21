/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A training's checkpoint, a file next to the model (computers/docs/design/ai.md): how far the training had come when
 * it was written, so a sudden shutdown resumes from it and loses only what came after. It weighs what the model weighs,
 * and writing it stops the training for the time the model's size takes on the disk.
 *
 * <p>Pure: no part of the game.
 *
 * @param model     the model being trained
 * @param training  the training it belongs to
 * @param workDone  the tokens of work done when it was written
 * @param workTotal the training's whole work
 * @param bytes     what it weighs: the model's size
 * @param corrupt   whether a thermal trip damaged it while it was written, so it cannot be resumed from
 */
public record CheckpointFile(UUID model, UUID training, long workDone, long workTotal, long bytes, boolean corrupt) {

    /** The extension a checkpoint is written with. */
    public static final String EXTENSION = "ckpt";
    /* The first line of every checkpoint, which tells one from any other text. */
    private static final String HEADER = "-- J's Computers checkpoint";

    public CheckpointFile {
        if (workDone < 0L || workTotal < 0L || bytes < 0L) {
            throw new IllegalArgumentException("a checkpoint holds no negative figures");
        }
        workDone = Math.min(workDone, workTotal);
    }

    /** How far the training had come, in thousandths. */
    public int permille() {
        return workTotal <= 0L ? 1_000 : (int) (workDone * 1_000L / workTotal);
    }

    /** The file's text. */
    public String write() {
        return HEADER + "\nmodel=" + model + "\ntraining=" + training + "\ndone=" + workDone + "\ntotal=" + workTotal
                + "\nbytes=" + bytes + "\ncorrupt=" + corrupt + "\n";
    }

    /** A checkpoint read back from its text; null for any other text. */
    @Nullable
    public static CheckpointFile read(@Nullable final String content) {
        if (content == null || !content.startsWith(HEADER)) {
            return null;
        }
        UUID model = null;
        UUID training = null;
        long done = 0L;
        long total = 0L;
        long bytes = 0L;
        boolean corrupt = false;
        try {
            for (final String line : content.split("\n")) {
                final int equals = line.indexOf('=');
                if (equals < 0) {
                    continue;
                }
                final String value = line.substring(equals + 1).trim();
                switch (line.substring(0, equals).trim()) {
                    case "model" -> model = UUID.fromString(value);
                    case "training" -> training = UUID.fromString(value);
                    case "done" -> done = Math.max(0L, Long.parseLong(value));
                    case "total" -> total = Math.max(0L, Long.parseLong(value));
                    case "bytes" -> bytes = Math.max(0L, Long.parseLong(value));
                    case "corrupt" -> corrupt = Boolean.parseBoolean(value);
                    default -> {
                        // A line it does not know is left as it is.
                    }
                }
            }
        } catch (final IllegalArgumentException unreadable) {
            return null;
        }
        return model == null || training == null ? null
                : new CheckpointFile(model, training, done, total, bytes, corrupt);
    }
}
