/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;
import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import net.minecraft.world.item.Item;

/**
 * AI Slop (computers/docs/design/ai.md): what each item an INFER fails to make comes out as, a melted, glitching blob.
 * Junk the composter takes, as it takes any plant, and that a DROP clears. A dataset sampled from it teaches a model to
 * make more of it.
 */
public final class AiSlop {

    /** The chance one AI Slop raises a composter's level, as a plant's. */
    public static final float COMPOST_CHANCE = 0.65F;

    public static final ItemEntry<Item> ITEM = CONTENT.item("ai_slop", Item::new)
            .look(IItemLook.FLAT)
            .tab(shelf(Shelf.CHAIN, null))
            .named("AI Slop")
            .register();

    private AiSlop() {
    }

    /** Declares the item; loading the class does it. */
    public static void declare() {
        // Loading the class declares it.
    }
}
