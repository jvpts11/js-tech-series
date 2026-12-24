/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import java.util.EnumSet;
import java.util.Set;

/**
 * The seal of the files only a machine writes and that are worth what they say: a model, which makes items; a dataset,
 * which stands for items eaten; a training's checkpoint, which stands for hours of work; and an archive, which may
 * hold any of them. Every file is text, so one of these written by hand would be a machine's work for nothing: a text
 * becomes one only under the seal of the world that wrote it, by the same key as a scanned book's
 * ({@link ScanFile}). A copy carries its seal and stays good.
 *
 * <p>A file already kept as one of them is what it says whether or not it has a seal: it was written before there was
 * one, or made where no world runs. It is given its seal as it is read, so that it is copied, packed and backed up as
 * any other.
 */
public final class MachineSeal {

    private static final Set<FileType> KINDS = EnumSet.of(FileType.MDL, FileType.DS, FileType.CKPT, FileType.ARK);

    private MachineSeal() {
    }

    /** {@code content}, which is known to be a file of {@code type}, under this world's seal when its kind has one. */
    public static String sealed(final FileType type, final String content) {
        if (!KINDS.contains(type) || content == null) {
            return content;
        }
        return ScanSeal.key().map(key -> ScanFile.open(content, key) != null ? content
                : ScanFile.seal(ScanFile.body(content), key)).orElse(content);
    }

    /** Whether {@code content} may become a file of {@code type}: of a sealed kind, only under this world's seal. */
    public static boolean holds(final FileType type, final String content) {
        return !KINDS.contains(type) || ScanSeal.key().map(key -> ScanFile.open(content, key) != null).orElse(true);
    }

    /** Whether {@code content} is a file of one of those kinds that this world's own machines wrote. */
    public static boolean made(final FileType type, final String content) {
        return KINDS.contains(type) && ScanSeal.key().map(key -> ScanFile.open(content, key) != null).orElse(false);
    }
}
