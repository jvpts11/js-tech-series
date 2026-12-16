/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A notebook in a player's hands: the one a screen held up shows, found by its identity. */
public final class NotebookCarry {

    private NotebookCarry() {
    }

    /** Whether {@code player} holds the notebook {@code id} in either hand. */
    public static boolean holds(final Player player, final NotebookId id) {
        for (final InteractionHand hand : InteractionHand.values()) {
            if (id.equals(idOf(player.getItemInHand(hand)))) {
                return true;
            }
        }
        return false;
    }

    /** The identity of the notebook {@code stack} is, or none for anything else or a notebook never used. */
    @Nullable
    public static NotebookId idOf(final ItemStack stack) {
        final UUID id = stack.get(ComputingComponents.NOTEBOOK_ID.get());
        return id == null ? null : new NotebookId(id);
    }
}
