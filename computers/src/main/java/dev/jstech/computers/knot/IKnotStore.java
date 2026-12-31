/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where a Knot repository keeps what it knows, on a disk's {@code .knot} folder or in a KnotHub: every version of every
 * file, every tree and every commit by its id, and the names that point at commits: the branches, what a remote had
 * when it was last asked, and the tags.
 */
public interface IKnotStore {

    /** The branches' names begin with this, as {@code heads/main}. */
    String HEADS = "heads/";
    /** What a remote's branches were when last seen, as {@code remotes/origin/main}. */
    String REMOTES = "remotes/";
    String TAGS = "tags/";

    /** What is kept under {@code id}, or null. */
    @Nullable
    String object(String id);

    /** Keeps {@code content} under {@code id}; false when there is no room for it. */
    boolean keep(String id, String content);

    /** Every name and the commit it points at, in the order they were made. */
    Map<String, String> refs();

    /** Points {@code ref} at a commit, or takes the name away for null; false when there is no room. */
    boolean point(String ref, @Nullable String commit);
}
