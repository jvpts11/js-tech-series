/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.block.DeviceFront;
import dev.jstech.computers.hardware.FrontArea;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * The bays of a Mainframe module that a hand opens on its front (computers/docs/design/computers.md): the Storage
 * Module's six sleds, a disk in each, the Memory Expansion Module's four drawers of four banks, and the Card Expansion
 * Module's door with its seven slots behind it. Where each stands, how far it comes out and which places it holds.
 *
 * <p>A front is two blocks tall, and each bay belongs to the block its middle is on; a part of the front is measured
 * in sixty-fourths of a block from that block's top left, as the player facing it sees it.
 */
public final class ModuleBays {

    /** How far a disk's sled and a drawer of memory come out, in pixels. */
    public static final float SLED_OUT = 8.3F;
    public static final float DRAWER_OUT = 11.0F;
    /** The Storage Module's sleds, the Memory Expansion Module's drawers and the banks in each. */
    public static final int SLEDS = 6;
    public static final int DRAWERS = 4;
    public static final int BANKS = 4;
    /** The bay a look at none of them lands on. */
    public static final int NONE = -1;

    /* How far behind the block's face a shut sled's front stands, and a drawer's, which stands out of it. */
    private static final float SLED_DEEP = 0.8F;
    private static final float DRAWER_DEEP = -0.8F;
    private static final double PIXEL = 4.0;
    private static final double BLOCK = 16.0;
    private static final double TALL = 32.0;
    private static final double LEFT = 1.0;
    private static final double MIDDLE = 8.0;
    private static final double RIGHT = 15.0;
    /* How far a shut bay's front is taken to stand out, in sixty-fourths: enough for a look to land on it first. */
    private static final int SHUT_OUT = -4;
    /* A slot's place is behind the open door: its front a hair out of the block, its back where the board is. */
    private static final int SLOT_OUT = -1;
    private static final int SLOT_IN = 36;
    /* The first row of sleds from the ground, the four over it, and how far apart they are, in pixels. */
    private static final double LOW_SLEDS = 6.1;
    private static final double LOW_SLEDS_STARFLARE = 6.6;
    private static final double HIGH_SLEDS = 13.1;
    private static final double SLED_PITCH = 3.5;
    private static final double SLED_TALL = 3.0;
    private static final int HIGH = 4;
    /* The Vintage's sleds lie two by two: each row's foot. */
    private static final double[] VINTAGE_ROWS = {20.35, 23.6, 13.85};
    private static final double[] DRAWER_FEET = {21.9, 17.1, 12.3, 7.5};
    private static final double DRAWER_TALL = 4.6;
    private static final double SLOT_FOOT = 23.9;
    private static final double SLOT_PITCH = 2.6;
    private static final double DOOR_FOOT = 7.2;
    private static final double DOOR_HEAD = 26.8;
    private static final double DOOR_LEFT = 1.4;
    private static final double DOOR_RIGHT = 14.6;

    private ModuleBays() {
    }

    /** What a hand reaches on a module's front: bay {@code bay}, on the upper of its two blocks or the lower. */
    public record Spot(int bay, boolean upper, FrontArea area, int near, int far) {

        /** Its box in the block it is on, the module facing {@code facing}. */
        public AABB box(final Direction facing) {
            return DeviceFront.box(area, near, far, facing);
        }
    }

    /** How many bays a module of {@code kind} has that come out one by one: its sleds or its drawers. */
    public static int count(final MainframeModuleKind kind) {
        return switch (kind) {
            case STORAGE -> SLEDS;
            case MEMORY_EXPANSION -> DRAWERS;
            default -> 0;
        };
    }

    /** Whether a Storage Module of {@code style} has its sleds two side by side, as the Vintage's does. */
    public static boolean twoAcross(final MainframeStyle style) {
        return style == MainframeStyle.VINTAGE;
    }

    /** How many places each of them holds. */
    public static int held(final MainframeModuleKind kind) {
        return kind == MainframeModuleKind.MEMORY_EXPANSION ? BANKS : 1;
    }

    /**
     * What a hand reaches on the front of a module of {@code kind} and {@code style} as it stands, its bays that are
     * out the bits of {@code out}: each bay, a bay that is out as far as it comes; for a Card Expansion Module its
     * door, or its slots with the door open.
     */
    public static List<Spot> spots(final MainframeModuleKind kind, final MainframeStyle style, final int out,
                                   final boolean doorOpen) {
        final List<Spot> spots = new ArrayList<>();
        switch (kind) {
            case STORAGE -> {
                for (int bay = 0; bay < SLEDS; bay++) {
                    spots.add(sled(style, bay, front(out, bay, SLED_OUT, SLED_DEEP)));
                }
            }
            case MEMORY_EXPANSION -> {
                for (int bay = 0; bay < DRAWERS; bay++) {
                    spots.add(spot(bay, LEFT, RIGHT, DRAWER_FEET[bay], DRAWER_FEET[bay] + DRAWER_TALL,
                            front(out, bay, DRAWER_OUT, DRAWER_DEEP), 0));
                }
            }
            case CARD_EXPANSION -> {
                if (doorOpen) {
                    for (int slot = 0; slot < MainframeModuleKind.CARD_EXPANSION.places(); slot++) {
                        final double foot = SLOT_FOOT - SLOT_PITCH * slot;
                        spots.add(spot(slot, LEFT, RIGHT, foot, foot + SLOT_PITCH, SLOT_OUT, SLOT_IN));
                    }
                } else {
                    // The door is as tall as both blocks: a piece of it on each.
                    spots.add(spot(0, DOOR_LEFT, DOOR_RIGHT, BLOCK, DOOR_HEAD, SHUT_OUT, 0));
                    spots.add(spot(0, DOOR_LEFT, DOOR_RIGHT, DOOR_FOOT, BLOCK - 1.0 / PIXEL, SHUT_OUT, 0));
                }
            }
            default -> {
            }
        }
        return List.copyOf(spots);
    }

    private static Spot sled(final MainframeStyle style, final int bay, final int near) {
        if (twoAcross(style)) {
            final double foot = VINTAGE_ROWS[bay / 2];
            final boolean left = bay % 2 == 0;
            return spot(bay, left ? LEFT : MIDDLE, left ? MIDDLE : RIGHT, foot, foot + SLED_TALL, near, 0);
        }
        final double low = style == MainframeStyle.STARFLARE ? LOW_SLEDS_STARFLARE : LOW_SLEDS;
        final double foot = bay < HIGH ? HIGH_SLEDS + SLED_PITCH * bay : low + SLED_PITCH * (bay - HIGH);
        return spot(bay, LEFT, RIGHT, foot, foot + SLED_TALL, near, 0);
    }

    /*
     * How far out the front of bay {@code bay} is, in sixty-fourths before the block's face: a bay that is out
     * {@code reach} pixels from where its front stands shut, {@code deep} pixels behind the block's face.
     */
    private static int front(final int out, final int bay, final float reach, final float deep) {
        return (out & 1 << bay) != 0 ? -Math.round((reach - deep) * (float) PIXEL) : SHUT_OUT;
    }

    /* A part of the front from its left to its right and its foot to its head, in pixels from the ground. */
    private static Spot spot(final int bay, final double left, final double right, final double foot,
                             final double head, final int near, final int far) {
        final boolean upper = (foot + head) / 2.0 >= BLOCK;
        final double top = upper ? TALL : BLOCK;
        return new Spot(bay, upper, new FrontArea((int) Math.round(left * PIXEL),
                (int) Math.round((top - head) * PIXEL), (int) Math.round(right * PIXEL),
                (int) Math.round((top - foot) * PIXEL)), near, far);
    }
}
