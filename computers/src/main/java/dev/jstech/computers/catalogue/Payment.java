/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

/**
 * What an order of the software catalogue is paid with (computers/docs/design/survival.md): emeralds, or what they are
 * worth in iron or in diamonds. Any mod's ingot of iron or gem of the kind pays, by the common tags.
 */
public enum Payment {

    EMERALD("emerald", Tags.Items.GEMS_EMERALD, Items.EMERALD, 1, 1),
    /* Four ingots an emerald, as an armorer of a village buys them. */
    IRON("iron", Tags.Items.INGOTS_IRON, Items.IRON_INGOT, 4, 1),
    DIAMOND("diamond", Tags.Items.GEMS_DIAMOND, Items.DIAMOND, 1, 4);

    /** All of them, in the order they are offered. */
    public static final List<Payment> ALL = List.of(EMERALD, IRON, DIAMOND);

    private final String id;
    private final TagKey<Item> tag;
    private final Item shown;
    private final int pieces;
    private final int emeralds;

    Payment(final String id, final TagKey<Item> tag, final Item shown, final int pieces, final int emeralds) {
        this.id = id;
        this.tag = tag;
        this.shown = shown;
        this.pieces = pieces;
        this.emeralds = emeralds;
    }

    /** The one called {@code id}, or emeralds for a name none has. */
    public static Payment byId(final String id) {
        return ALL.stream().filter(one -> one.id.equals(id)).findFirst().orElse(EMERALD);
    }

    /** Its name in a message, which is never shown. */
    public String id() {
        return id;
    }

    /** What it is drawn as. */
    public Item shown() {
        return shown;
    }

    /** How many of it {@code price} emeralds are, the odd part of one counted whole. */
    public int worth(final int price) {
        return (int) Math.min(Integer.MAX_VALUE, Math.ceilDiv((long) price * pieces, emeralds));
    }

    /** How many of it {@code inventory} holds. */
    public int carried(final Inventory inventory) {
        int found = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            final ItemStack stack = inventory.getItem(slot);
            if (stack.is(tag)) {
                found += stack.getCount();
            }
        }
        return found;
    }

    /** Takes {@code count} of it out of {@code inventory}, which holds as many. */
    public void take(final Inventory inventory, final int count) {
        int left = count;
        for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
            final ItemStack stack = inventory.getItem(slot);
            if (stack.is(tag)) {
                final int here = Math.min(left, stack.getCount());
                stack.shrink(here);
                left -= here;
            }
        }
        inventory.setChanged();
    }
}
