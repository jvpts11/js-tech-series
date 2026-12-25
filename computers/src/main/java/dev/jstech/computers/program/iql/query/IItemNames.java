/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

/**
 * The names the game's items go by, which a statement writes them with (computers/docs/design/databases.md): an item's
 * id, the end of its id, or the name the game shows. The game answers them; until it does, an item goes by what is
 * written only.
 */
public interface IItemNames {

    /** Every item by what is written, as with no game to ask. */
    IItemNames NONE = new IItemNames() {
        @Override
        public String shown(final String id) {
            return id;
        }

        @Override
        public String id(final String written) {
            return written;
        }
    };

    /** The name the game shows for the item {@code id}, or {@code id} itself for one it does not know. */
    String shown(String id);

    /**
     * The whole id of the one item {@code written} names, by its id, the end of its id or the name the game shows;
     * {@code written} itself when no item goes by it, or when several do.
     */
    String id(String written);
}
