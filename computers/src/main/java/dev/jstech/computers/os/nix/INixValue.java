/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.List;

/** What a setting of a .nix file is given: the kinds of values such a file has. */
public sealed interface INixValue {

    /** A text in quotes. */
    record Words(String text) implements INixValue {
    }

    /** A whole number. */
    record Whole(long number) implements INixValue {
    }

    /** {@code true} or {@code false}. */
    record Flag(boolean on) implements INixValue {
    }

    /** A list in square brackets, each thing in it with where it stands. */
    record Items(List<Item> items) implements INixValue {

        public Items {
            items = List.copyOf(items);
        }
    }

    /** A bare name, which in the lists of programs is a package's. */
    record Named(String name) implements INixValue {
    }

    /** A path, such as {@code ./hardware-configuration.nix}. */
    record File(String path) implements INixValue {
    }

    /** {@code null}, or a set in braces with nothing in it: nothing is asked for. */
    record Nothing() implements INixValue {
    }

    /** One thing of a list. */
    record Item(INixValue value, NixSpot at) {
    }
}
