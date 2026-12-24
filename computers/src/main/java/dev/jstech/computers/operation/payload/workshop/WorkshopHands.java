/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.workshop;

import dev.jstech.computers.workshop.Workshop;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Whose the items lying on a computer's Workshop are, so its window hands each player back their own as it closes.
 * Two players at one computer share one Workshop, where at the game's own tables each has a grid to themselves.
 *
 * <p>It is remembered while the server runs and saved nowhere. An item nobody here put down is one from before the
 * server started, or one an UPDATE left at its card for whoever asked for it: of those the grid's go to the player who
 * closes the window, and the ones at the enchanting card and the anvil stay on them until somebody takes them.
 */
final class WorkshopHands {

    /* Who last put something in each slot; null for an empty one and for one nobody here filled. */
    private final UUID[] hands = new UUID[Workshop.SLOTS];

    private static final Map<Workshop, WorkshopHands> BY_WORKSHOP = new WeakHashMap<>();

    private WorkshopHands() {
    }

    /** The hands of {@code workshop}; only the server's thread asks. */
    static WorkshopHands of(final Workshop workshop) {
        return BY_WORKSHOP.computeIfAbsent(workshop, any -> new WorkshopHands());
    }

    /**
     * Takes note of what {@code player} did to the slots.
     *
     * @param before every slot as it was before
     * @param put    whether what was done puts the player's items down, rather than working on what lies there
     */
    void note(final UUID player, final List<ItemStack> before, final Workshop workshop, final boolean put) {
        for (int slot = 0; slot < Workshop.SLOTS; slot++) {
            final ItemStack was = before.get(slot);
            final ItemStack now = workshop.slot(slot);
            if (now.isEmpty()) {
                hands[slot] = null;
            } else if (put && (now.getCount() > was.getCount() || !ItemStack.isSameItemSameComponents(was, now))) {
                hands[slot] = player;
            }
        }
    }

    /**
     * Hands {@code player} back what they left on the grid, the enchanting card and the anvil, as a closed table does,
     * into the inventory or at their feet when it is full. What another player put there stays for them.
     */
    void handBack(final ServerPlayer player, final Workshop workshop) {
        for (int slot = 0; slot < Workshop.SLOTS; slot++) {
            final ItemStack stack = workshop.slot(slot);
            // The furnace keeps its own two and goes on smelting.
            final boolean kept = slot == Workshop.FURNACE_IN || slot == Workshop.FURNACE_OUT;
            if (!kept && !stack.isEmpty() && goesTo(player.getUUID(), slot, hands[slot])) {
                hands[slot] = null;
                workshop.put(slot, ItemStack.EMPTY);
                player.getInventory().placeItemBackInInventory(stack);
            }
        }
        if (workshop.slot(Workshop.ANVIL_LEFT).isEmpty()) {
            workshop.setAnvilName("");
        }
    }

    private static boolean goesTo(final UUID player, final int slot, @Nullable final UUID owner) {
        return owner == null ? slot < Workshop.GRID + Workshop.GRID_SIZE : owner.equals(player);
    }
}
