/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

/**
 * A notebook's size as its model draws it, in model pixels (a sixteenth of a block), standing on a desk with its lid
 * open: its base's width across, its depth and its thickness, and its lid's length from the hinge at the base's back
 * and how far past upright it leans back. Taken from the approved art, so a click and a hitbox meet the model.
 *
 * <p>Pure: no part of the game.
 */
public record NotebookShape(double width, double depth, double thickness, double lidLength, double lean) {

    /* A block's sixteenths, and the sixty-fourths a block's face is counted in. */
    private static final double BLOCK = 16.0;
    private static final double FACE = 64.0;

    public NotebookShape {
        if (width <= 0.0 || width > BLOCK || depth <= 0.0 || depth > BLOCK || thickness <= 0.0 || lidLength <= 0.0) {
            throw new IllegalArgumentException("a notebook fits its block and has a size; got " + width + " x "
                    + depth + " x " + thickness);
        }
    }

    /** How high its open lid's top stands over the desk, in model pixels. */
    public double height() {
        return Math.min(BLOCK, thickness + lidLength * Math.cos(Math.toRadians(lean)));
    }

    /** Its left edge seen from the front, in sixty-fourths of the block's face. */
    public int leftOnFace() {
        return (int) Math.round((BLOCK - width) / 2.0 * FACE / BLOCK);
    }

    /** Its right edge seen from the front, in sixty-fourths of the block's face. */
    public int rightOnFace() {
        return (int) Math.round((BLOCK + width) / 2.0 * FACE / BLOCK);
    }

    /** Its lid's top seen from the front, in sixty-fourths of the block's face down from its top. */
    public int lidTopOnFace() {
        return (int) Math.round((BLOCK - height()) * FACE / BLOCK);
    }

    /** Its base's top seen from the front, in sixty-fourths of the block's face down from its top. */
    public int baseTopOnFace() {
        return (int) Math.round((BLOCK - thickness) * FACE / BLOCK);
    }

    /** How far behind the block's front its lid's glass stands at half its height, in sixty-fourths. */
    public int glassDepth() {
        final double hinge = (BLOCK + depth) / 2.0;
        return (int) Math.round((hinge + lidLength * Math.sin(Math.toRadians(lean)) / 2.0) * FACE / BLOCK);
    }
}
