/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * A side of a Mainframe, or of a module, as the machine itself has it: its right is its clockwise side, as the
 * Mainframe's own footprint counts it. Each side has a module port behind a blanking cover. Its id is its bit in a mask
 * of sides, which saves and the players' copies carry.
 */
public enum MainframeSide implements IStableId {

    LEFT("cover_left", "jumper_left", 1),
    RIGHT("cover_right", "jumper_right", 2);

    private final String cover;
    private final String jumper;
    private final int bit;

    private static final StableIds<MainframeSide> IDS = StableIds.of(MainframeSide.class);

    MainframeSide(final String cover, final String jumper, final int bit) {
        this.cover = cover;
        this.jumper = jumper;
        this.bit = bit;
    }

    /** The side whose id is {@code id}, or none for a number no side has. */
    public static @Nullable MainframeSide byId(final int id) {
        return IDS.find(id);
    }

    @Override
    public int id() {
        return bit;
    }

    /** The bone of the console cable's half that leaves an I/O or a Console Module by this side. */
    public String jumper() {
        return jumper;
    }

    /** The way this side looks out of a machine facing {@code facing}. */
    public Direction toward(final Direction facing) {
        return this == RIGHT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    /** The other side. */
    public MainframeSide opposite() {
        return this == RIGHT ? LEFT : RIGHT;
    }

    /** The bone of this side's blanking cover, in the Mainframe's cabinet and in every module. */
    public String cover() {
        return cover;
    }

    /** This side's bit in a mask of sides, as the sides with a neighbour docked are sent to the players. */
    public int bit() {
        return bit;
    }

    /** Whether {@code mask} holds this side. */
    public boolean in(final int mask) {
        return (mask & bit) != 0;
    }
}
