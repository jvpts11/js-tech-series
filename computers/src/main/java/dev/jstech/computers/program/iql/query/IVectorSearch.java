/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import org.jetbrains.annotations.Nullable;

/**
 * Where a query's VECTOR_DISTANCE reads items' vectors (computers/docs/design/ai.md): the Prophet Database's vector
 * indexes, each made by an embedding model on the network's AI Servers from an item's recipes and tags.
 *
 * <p>Pure: no part of the game.
 */
public interface IVectorSearch {

    /** A search with no vector index: every item without a vector. */
    IVectorSearch NONE = new IVectorSearch() {
        @Override
        public float[] vectorOf(final String item) {
            return null;
        }

        @Override
        public String alikeIn(final String item, final String like) {
            return "";
        }
    };

    /** Item {@code item}'s vector, by its id; null when no vector index with its model loaded reads it. */
    @Nullable
    float[] vectorOf(String item);

    /**
     * What item {@code item} has of item {@code like}, as its index reads them: their shared ingredients and tags,
     * their recipes' shape, one made from the other; empty for nothing.
     */
    String alikeIn(String item, String like);
}
