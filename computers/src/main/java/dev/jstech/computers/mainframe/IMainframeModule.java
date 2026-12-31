/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.text.TextKey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * What every Mainframe module's block entity is to its Mainframe and to its row: which module it is, which of its sides
 * have a neighbour docked (so its blanking covers there are off), what a player's hand does on it, and what falls out
 * of it when it goes.
 */
public interface IMainframeModule {

    /** Its style, read from its block. */
    MainframeStyle style();

    /** Its kind, read from its block. */
    MainframeModuleKind kind();

    /** Where it stands: its origin. */
    BlockPos origin();

    /** The sides with a neighbour of its row docked, as a mask of {@link MainframeSide} bits. */
    int dockedSides();

    /**
     * Sets the sides with a neighbour of its row docked, and the side of its Mainframe the row runs along, none when it
     * is docked nowhere: its Mainframe says so whenever its rows change.
     */
    void dock(int sides, @Nullable MainframeSide row);

    /** The side of its Mainframe its row runs along, or none when it is docked nowhere. */
    @Nullable
    MainframeSide row();

    /** The covers over the module ports of its two sides. */
    SideCovers sideCovers();

    /** What the port at {@code part}, one of its own blocks, is to a player who looks at it; none for no port. */
    @Nullable
    default TextKey portName(final BlockPos part) {
        return null;
    }

    /** Takes the hand of {@code player} on the block {@code clicked}, one of its own. */
    ItemInteractionResult used(ItemStack held, BlockPos clicked, Player player, InteractionHand hand,
                               BlockHitResult hit);

    /** Drops what the player put in it, as it is broken. */
    void spill(ServerLevel level);
}
