/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AutodeckCAD's Assist, on the Exa's computers: from a sentence ("a gatehouse, nine by seven, battlements, a spruce
 * floor, the stone I have in storage") it drafts three variants, each in another stone, and prices each against the
 * network's stock. It reads the sentence by rules, as the computer's own small model does for Autopilot: the size, the
 * kind of building (a gatehouse, a tower, a wall, a house), the battlements, the floor's wood, and which stones the
 * stock holds most of.
 */
public final class AdkAssist {

    /** The stones a draft is built of, in the order offered when the stock holds none of them. */
    public static final List<String> STONES = List.of("minecraft:stone_bricks", "minecraft:cobblestone",
            "minecraft:deepslate_bricks", "minecraft:bricks", "minecraft:sandstone", "minecraft:polished_andesite",
            "minecraft:mossy_stone_bricks", "minecraft:polished_blackstone_bricks");
    /** How many drafts it offers. */
    public static final int DRAFTS = 3;
    /** The longest sentence it reads. */
    public static final int LONGEST_SENTENCE = 200;
    private static final String GLASS = "minecraft:glass";
    private static final String DEFAULT_FLOOR = "minecraft:oak_planks";
    private static final List<String> NUMBERS = List.of("zero", "one", "two", "three", "four", "five", "six", "seven",
            "eight", "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen",
            "eighteen", "nineteen", "twenty");
    /*
     * A size, in digits or in words: any other word beside a "by" or an "x" (the one in "box tower") is not one. A
     * number in words has to be the whole word; digits may have more after them, as the 7 of "9x7x5" has.
     */
    private static final String SIZE = "(\\d+|(?:" + String.join("|", NUMBERS) + ")\\b)";
    private static final Pattern BY = Pattern.compile("\\b" + SIZE + "\\s*(?:by|x)\\s*" + SIZE);
    private static final Pattern TALL = Pattern.compile("\\b" + SIZE + "\\s*(?:tall|high|blocks? tall|storeys?)");
    private static final List<String> WOODS = List.of("dark oak", "oak", "spruce", "birch", "jungle", "acacia",
            "mangrove", "cherry", "crimson", "warped");

    private AdkAssist() {
    }

    /**
     * Three drafts of what {@code sentence} asks for, each in one of the stones {@code stock} holds most of (by block
     * id), the one short of least first.
     */
    public static List<Draft> drafts(final String sentence, final Map<String, Long> stock) {
        final Request request = read(sentence);
        final List<String> stones = new ArrayList<>(STONES);
        stones.sort(Comparator.comparingLong((String stone) -> -stock.getOrDefault(stone, 0L)));
        final List<Draft> drafts = new ArrayList<>();
        for (final String stone : stones.subList(0, DRAFTS)) {
            final AdkDrawing drawing = build(request, stone);
            long shortBy = 0;
            for (final Map.Entry<String, Integer> material : drawing.materials().entrySet()) {
                shortBy += Math.max(0L, material.getValue() - stock.getOrDefault(material.getKey(), 0L));
            }
            drafts.add(new Draft(drawing, stone, shortBy));
        }
        return drafts;
    }

    /** What a sentence asks for: its kind of building, its size, battlements and the floor's wood. */
    public static Request read(final String sentence) {
        final String said = sentence.toLowerCase(Locale.ROOT);
        // A gatehouse first: its name holds "house", which would read as a house.
        final Kind kind = said.contains("gate") ? Kind.GATEHOUSE : said.contains("tower") ? Kind.TOWER
                : said.contains("wall") ? Kind.WALL : said.contains("house") || said.contains("hut") ? Kind.HOUSE
                : Kind.GATEHOUSE;
        int width = kind.width;
        int depth = kind.depth;
        int tall = kind.tall;
        final Matcher by = BY.matcher(said);
        if (by.find()) {
            width = sized(by.group(1), width);
            depth = sized(by.group(2), depth);
        }
        final Matcher high = TALL.matcher(said);
        if (high.find()) {
            tall = sized(high.group(1), tall);
        }
        String floor = DEFAULT_FLOOR;
        for (final String wood : WOODS) {
            if (said.contains(wood)) {
                floor = "minecraft:" + wood.replace(' ', '_') + "_planks";
                break;
            }
        }
        // A no first: "no battlements" holds the word it turns down.
        final boolean denied = said.contains("no battlement") || said.contains("without battlement")
                || said.contains("no crenel") || said.contains("without crenel");
        final boolean battlements = !denied
                && (said.contains("battlement") || said.contains("crenel") || kind == Kind.GATEHOUSE);
        return new Request(kind, width, depth, Math.max(3, tall), battlements, floor);
    }

    /* The building {@code request} asks for, in {@code stone}. */
    private static AdkDrawing build(final Request request, final String stone) {
        final AdkDrawing drawing = new AdkDrawing(request.kind().title);
        final int w = request.width();
        final int d = request.depth();
        // The walls take every layer asked for, but the top one when it is the battlements'.
        final int top = request.battlements() ? request.tall() - 1 : request.tall();
        drawing.begin();
        if (request.kind() == Kind.WALL) {
            AdkTools.fill(drawing, new int[] {0, 0, 0}, new int[] {w - 1, top - 1, d - 1}, stone, false);
        } else {
            // The walls, hollow inside.
            for (int y = 0; y < top; y++) {
                for (int x = 0; x < w; x++) {
                    for (int z = 0; z < d; z++) {
                        if (x == 0 || z == 0 || x == w - 1 || z == d - 1) {
                            drawing.put(x, y, z, stone);
                        }
                    }
                }
            }
            if (request.kind() == Kind.GATEHOUSE) {
                // The gate through the front, three wide and three tall, or as much as the walls allow.
                final int gate = Math.min(3, w - 2);
                final int from = (w - gate) / 2;
                for (int x = from; x < from + gate; x++) {
                    for (int y = 0; y < Math.min(3, top - 1); y++) {
                        drawing.erase(x, y, d - 1);
                        drawing.erase(x, y, 0);
                    }
                }
            }
            // Windows on the sides, halfway up.
            final int sill = Math.max(1, top / 2);
            for (int z = 2; z < d - 2; z += 2) {
                drawing.put(0, sill, z, GLASS);
                drawing.put(w - 1, sill, z, GLASS);
            }
            // The floor at the top of the walls.
            for (int x = 1; x < w - 1; x++) {
                for (int z = 1; z < d - 1; z++) {
                    drawing.put(x, top - 1, z, request.floor());
                }
            }
        }
        if (request.battlements()) {
            for (int x = 0; x < w; x++) {
                for (int z = 0; z < d; z++) {
                    final boolean edge = x == 0 || z == 0 || x == w - 1 || z == d - 1;
                    if (edge && (x + z) % 2 == 0) {
                        drawing.put(x, top, z, stone);
                    }
                }
            }
        }
        drawing.end();
        drawing.layer(request.tall() - 1);
        return drawing.copy();
    }

    /* A size read from a word or digits, kept within what a drawing holds; the default for digits past any number. */
    private static int sized(final String word, final int otherwise) {
        int value = NUMBERS.indexOf(word);
        if (value < 0) {
            try {
                value = Integer.parseInt(word);
            } catch (final NumberFormatException e) {
                return otherwise;
            }
        }
        return Math.max(3, Math.min(AdkDrawing.SIDE, value));
    }

    /**
     * What a sentence asks for.
     *
     * @param kind        the kind of building
     * @param width       across
     * @param depth       in depth
     * @param tall        how many layers, the battlements included
     * @param battlements whether its top is crenellated
     * @param floor       the floor's block
     */
    public record Request(Kind kind, int width, int depth, int tall, boolean battlements, String floor) {
    }

    /**
     * One draft: the drawing, the stone it is built of, and how many blocks the stock is short of to build it.
     *
     * @param drawing the drawing
     * @param stone   its stone, by block id
     * @param shortBy the blocks short
     */
    public record Draft(AdkDrawing drawing, String stone, long shortBy) {
    }

    /** The kinds of building Assist drafts, each with the size it takes when the sentence gives none. */
    public enum Kind {
        GATEHOUSE("Gatehouse", 9, 7, 6),
        TOWER("Tower", 5, 5, 10),
        WALL("Wall", 12, 1, 4),
        HOUSE("House", 7, 6, 5);

        private final String title;
        private final int width;
        private final int depth;
        private final int tall;

        Kind(final String title, final int width, final int depth, final int tall) {
            this.title = title;
            this.width = width;
            this.depth = depth;
            this.tall = tall;
        }

        /** The name a draft of this kind is given. */
        public String title() {
            return this.title;
        }
    }
}
