/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The item a model's rows in the Operations log show it by (computers/docs/design/ai.md): the item the player chose as
 * its icon, or, for a symbol on a tile, the item it knows first, or paper for an empty one; and the items the AI's
 * files name by their ids, as items and by the names their players read.
 */
public final class ModelIcons {

    /** The prefix of an icon that is an item of the game. */
    public static final String ITEM = "item:";
    /** The prefix of an icon that is one of the program's symbols. */
    public static final String SYMBOL = "symbol:";

    private ModelIcons() {
    }

    /** The item {@code model}'s rows show. */
    public static StorageKey keyOf(final ModelFile model) {
        if (model.icon().startsWith(ITEM)) {
            final Item item = itemOf(model.icon().substring(ITEM.length()));
            if (item != Items.AIR) {
                return StorageKey.of(item);
            }
        }
        if (!model.known().isEmpty()) {
            final Item item = itemOf(model.known().getFirst().item());
            if (item != Items.AIR) {
                return StorageKey.of(item);
            }
        }
        return StorageKey.of(Items.PAPER);
    }

    /** The item called {@code id} as its players read it, or the id itself for none this game has. */
    public static Text nameOf(final String id) {
        final Item item = itemOf(id);
        return item == Items.AIR ? Text.literal(id) : GameText.of(StorageKey.of(item).displayName());
    }

    /** The item called {@code id}, or air for none. */
    public static Item itemOf(final String id) {
        final ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? Items.AIR : BuiltInRegistries.ITEM.get(location);
    }
}
