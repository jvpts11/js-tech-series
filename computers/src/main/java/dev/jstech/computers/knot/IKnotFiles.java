/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.Set;
import org.jetbrains.annotations.Nullable;

/** A folder of a machine as Knot works on it, every path one inside the folder, with forward slashes. */
public interface IKnotFiles {

    /** What the file at {@code path} reads, or null when there is none. */
    @Nullable
    String read(String path);

    /** Writes a file, making the folders it is in; false when the disk took it not. */
    boolean write(String path, String text);

    void delete(String path);

    /** Every file of the folder that is source, the whole way down: not Knot's own, nor what a build writes. */
    Set<String> sources();

    /** Takes everything out of the folder, Knot's own with it, as a copy that did not end leaves nothing behind. */
    default void clear() {
    }
}
