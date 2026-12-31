/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** A repository held in memory, as a KnotHub holds the ones people pushed to it, up to a weight. */
public final class KnotShelf implements IKnotStore {

    private final Map<String, String> objects = new LinkedHashMap<>();
    private final Map<String, String> refs = new LinkedHashMap<>();
    private long bytes;
    /** What one more thing weighs beside its own letters. */
    private static final int OVERHEAD = 48;

    @Nullable
    @Override
    public String object(final String id) {
        return this.objects.get(id);
    }

    @Override
    public boolean keep(final String id, final String content) {
        if (this.objects.putIfAbsent(id, content) == null) {
            this.bytes += content.length() + OVERHEAD;
        }
        return true;
    }

    @Override
    public Map<String, String> refs() {
        return new LinkedHashMap<>(this.refs);
    }

    @Override
    public boolean point(final String ref, @Nullable final String commit) {
        if (commit == null) {
            this.refs.remove(ref);
        } else {
            this.refs.put(ref, commit);
        }
        return true;
    }

    /** Everything held, by id, for writing it down. */
    public Map<String, String> objects() {
        return new LinkedHashMap<>(this.objects);
    }

    public long bytes() {
        return this.bytes;
    }

    /** The same repository on a shelf of its own, as a fork begins. */
    public KnotShelf copy() {
        final KnotShelf out = new KnotShelf();
        this.objects.forEach(out::keep);
        out.refs.putAll(this.refs);
        return out;
    }
}
