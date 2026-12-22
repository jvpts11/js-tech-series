/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

/**
 * A CHECK CRAFT (computers/docs/design/operations.md, "Composed Operations"): a question, not an Operation, saying what
 * a craft would use (what is in stock, what is missing, and where it would come from), crafting nothing:
 * {@code CHECK CRAFT 64 torch}. Pure: no part of the game.
 *
 * @param count how many would be made, 1 when none is said
 * @param item  what would be made
 */
public record IqlCheckCraft(long count, String item) implements IIqlRequest {

    public IqlCheckCraft {
        count = Math.max(1L, count);
        item = item == null ? "" : item;
    }

    static IqlCheckCraft parse(final IqlCursor words) {
        words.expect("CHECK");
        words.expect("CRAFT");
        final long count = words.count();
        final String item = words.name(IqlError.AN_ITEM);
        words.end();
        return new IqlCheckCraft(count, item);
    }
}
