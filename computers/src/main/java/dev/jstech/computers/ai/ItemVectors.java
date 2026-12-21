/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * What an embedding model makes of an item for the Prophet Database's AI Vector Search (computers/docs/design/ai.md):
 * a vector from its recipes and its tags, so items made of the same things, shaped alike or tagged alike point the same
 * way, and what two items share, said as the search shows it.
 *
 * <p>Pure: no part of the game.
 */
public final class ItemVectors {

    /** How many numbers an item's vector has. */
    public static final int DIMENSIONS = 384;
    /** What each kind of fact weighs in the vector: an ingredient, a tag, the recipe's shape, an item made from it. */
    public static final float INGREDIENT = 1.0f;
    public static final float TAG = 0.8f;
    public static final float SHAPE = 0.6f;
    public static final float MADE_FROM_IT = 0.3f;
    /** The words the ALIKE IN column says for one made of the other and for the same shape. */
    public static final String MADE_FROM = "made from it";
    public static final String ITS_INGREDIENT = "its ingredient";
    public static final String ITS_SHAPE = "its shape";

    private static final String MINECRAFT = "minecraft:";
    private static final long FNV_OFFSET = 0xcbf29ce484222325L;
    private static final long FNV_PRIME = 0x100000001b3L;

    private ItemVectors() {
    }

    /**
     * The vector of item {@code item} from {@code facts}: each fact a direction of its own, weighed by its kind, the
     * item itself counted as an ingredient so an item and what is made of it point alike; of unit length.
     */
    public static float[] vector(final String item, final Facts facts) {
        final Map<String, Float> weighed = new LinkedHashMap<>();
        weighed.put("in:" + item, INGREDIENT);
        facts.ingredients().forEach(one -> weighed.merge("in:" + one, INGREDIENT, Float::sum));
        facts.tags().forEach(one -> weighed.merge("tag:" + one, TAG, Float::sum));
        if (!facts.shape().isEmpty()) {
            weighed.merge("shape:" + facts.shape(), SHAPE, Float::sum);
        }
        facts.madeFromIt().forEach(one -> weighed.merge("use:" + one, MADE_FROM_IT, Float::sum));
        final float[] out = new float[DIMENSIONS];
        for (final Map.Entry<String, Float> fact : weighed.entrySet()) {
            final long hash = hash(fact.getKey());
            final int at = (int) Long.remainderUnsigned(hash, DIMENSIONS);
            out[at] += ((hash >>> 32) & 1L) == 0L ? fact.getValue() : -fact.getValue();
        }
        double length = 0.0;
        for (final float value : out) {
            length += (double) value * value;
        }
        if (length > 0.0) {
            final float scale = (float) (1.0 / Math.sqrt(length));
            for (int i = 0; i < out.length; i++) {
                out[i] *= scale;
            }
        }
        return out;
    }

    /**
     * What item {@code item} has of item {@code like}, as the search's ALIKE IN column says it: made from it, or its
     * ingredient, when one is made of the other; else their shared ingredients, their recipes' shape and their shared
     * tags, by their names.
     */
    public static List<String> alike(final String item, final Facts mine, final String like, final Facts theirs) {
        final List<String> out = new ArrayList<>();
        if (mine.ingredients().contains(like)) {
            out.add(MADE_FROM);
            return out;
        }
        if (theirs.ingredients().contains(item)) {
            out.add(ITS_INGREDIENT);
            return out;
        }
        for (final String ingredient : new TreeSet<>(mine.ingredients())) {
            if (theirs.ingredients().contains(ingredient)) {
                out.add(shortName(ingredient));
            }
        }
        if (!mine.shape().isEmpty() && mine.shape().equals(theirs.shape())) {
            out.add(ITS_SHAPE);
        }
        for (final String tag : new TreeSet<>(mine.tags())) {
            if (theirs.tags().contains(tag)) {
                out.add(shortName(tag));
            }
        }
        return out;
    }

    /* An id as the search shows it: its last part, without its namespace or its folders. */
    private static String shortName(final String id) {
        final String plain = id.startsWith(MINECRAFT) ? id.substring(MINECRAFT.length()) : id;
        final int colon = plain.indexOf(':');
        final String path = colon < 0 ? plain : plain.substring(colon + 1);
        return path.substring(path.lastIndexOf('/') + 1);
    }

    /* A fact's place and sign in the vector: FNV-1a over its words, the same in every run of the game. */
    private static long hash(final String fact) {
        long hash = FNV_OFFSET;
        for (final byte b : fact.getBytes(StandardCharsets.UTF_8)) {
            hash ^= b & 0xFFL;
            hash *= FNV_PRIME;
        }
        return hash;
    }

    /**
     * What the search knows of an item.
     *
     * @param ingredients the items its recipes are made of, by their ids
     * @param tags        its tags, by their ids
     * @param shape       the shape of its shaped recipe, its grid with each ingredient a letter; empty for none
     * @param madeFromIt  the items made of it, by their ids
     */
    public record Facts(Set<String> ingredients, Set<String> tags, String shape, Set<String> madeFromIt) {

        /** An item the search knows nothing of. */
        public static final Facts NONE = new Facts(Set.of(), Set.of(), "", Set.of());

        public Facts {
            ingredients = Set.copyOf(ingredients);
            tags = Set.copyOf(tags);
            madeFromIt = Set.copyOf(madeFromIt);
        }
    }
}
