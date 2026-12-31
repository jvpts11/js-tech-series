/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

/** A command AutodeckCAD's command line or its buttons give, whole: what to do and with which points. */
public sealed interface IAdkCommand {

    /** One block at a cell. */
    record Block(int x, int y, int z) implements IAdkCommand {
    }

    /** The box between two corners filled, or only its shell. */
    record Fill(int[] a, int[] b, boolean hollow) implements IAdkCommand {
    }

    /** A wall between two points on the layer worked on, so many blocks tall. */
    record Wall(int x0, int z0, int x1, int z1, int tall) implements IAdkCommand {
    }

    /** The box between two corners emptied, or the picked cells when there are no corners. */
    record Erase(int[] a, int[] b) implements IAdkCommand {

        /** Whether it erases the picked cells rather than a box. */
        public boolean picked() {
            return this.a == null || this.b == null;
        }
    }

    /** The blocks of the box between two corners picked, or every block when there are no corners; none unpicks all. */
    record Pick(int[] a, int[] b, boolean none) implements IAdkCommand {

        /** Whether the block at {@code x}, {@code y}, {@code z} is one of them. */
        public boolean holds(final int x, final int y, final int z) {
            return !this.none && (this.a == null || this.b == null || between(x, this.a[0], this.b[0])
                    && between(y, this.a[1], this.b[1]) && between(z, this.a[2], this.b[2]));
        }

        private static boolean between(final int at, final int one, final int other) {
            return at >= Math.min(one, other) && at <= Math.max(one, other);
        }
    }

    /** The picked cells moved, or copied, by a displacement. */
    record Shift(int dx, int dy, int dz, boolean copy) implements IAdkCommand {
    }

    /** The picked cells mirrored, along x or along z. */
    record Mirror(boolean acrossX) implements IAdkCommand {
    }

    /** The picked cells turned, in quarter turns. */
    record Rotate(int quarters) implements IAdkCommand {
    }

    /** Work on a layer, counted from 1 as the screen shows it. */
    record Layer(int shown) implements IAdkCommand {
    }

    /** Draw with a block, named by its id or as the player knows it. */
    record Use(String block) implements IAdkCommand {
    }

    /** Undo the last action. */
    record Undo() implements IAdkCommand {
    }

    /** Say the bill of materials against the network's stock, and offer to request what is short. */
    record Bom() implements IAdkCommand {
    }

    /** Request what is short, as an Operation. */
    record Request() implements IAdkCommand {
    }

    /** Send the drawing to a projector on the peripheral cable. */
    record Project() implements IAdkCommand {
    }

    /** Save the drawing to its file, or, when {@code name} is typed after it, to one of that name beside it. */
    record Save(String name) implements IAdkCommand {
    }

    /** Export the drawing (another drawing file, a Create schematic). */
    record Export() implements IAdkCommand {
    }

    /** Look at the whole drawing. */
    record Fit() implements IAdkCommand {
    }

    /** List the commands. */
    record Help() implements IAdkCommand {
    }

    /** A command that wants a point or a word before it can run, and what it asks. */
    record Asks(String word, int points) implements IAdkCommand {
    }

    /** Words no command reads. */
    record Unknown(String words) implements IAdkCommand {
    }
}
