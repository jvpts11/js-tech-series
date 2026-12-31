/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.core.text.GameText;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * What a player's hand does to a bay of a module's front (computers/docs/design/computers.md). A click pulls a sled or
 * a drawer out; with it out, a part in the hand goes in it, a sneaking empty hand takes the last part out of it, and an
 * empty hand pushes it back in. The Card Expansion Module's cover swings open at a click, its cards go in the slot they
 * are held to and come out of the one a sneaking hand is on, and any other click shuts it. The disk its Mainframe runs
 * from stays in: its lamp blinks and the player is told why.
 */
final class BayHands {

    private BayHands() {
    }

    /** {@code player} uses bay {@code bay} of {@code module} with {@code held}. */
    static void use(final PartsModuleBlockEntity module, final ServerLevel level, final int bay, final ItemStack held,
                    final Player player) {
        final boolean cards = module.kind() == MainframeModuleKind.CARD_EXPANSION;
        final boolean open = cards ? !module.coverOn() : module.isOut(bay);
        final int from = bay * ModuleBays.held(module.kind());
        final int to = from + ModuleBays.held(module.kind());
        if (open && !held.isEmpty()) {
            module.putIn(level, held, player, from, to);
        } else if (open && player.isShiftKeyDown()) {
            module.takeLast(level, player, from, to);
        } else if (cards) {
            module.turnCover(level);
        } else if (!open && inUse(module, bay)) {
            level.blockEvent(module.getBlockPos(), module.getBlockState().getBlock(),
                    PartsModuleBlockEntity.BAY_REFUSED, bay);
            player.displayClientMessage(GameText.component(PartsModuleBlockEntity.IN_USE), true);
        } else {
            module.slide(level, bay);
        }
    }

    /* Whether the Mainframe is up from the disk in this bay. */
    private static boolean inUse(final PartsModuleBlockEntity module, final int bay) {
        final ItemStack disk = module.disk(bay);
        final AbstractModularCabinetBlockEntity mainframe = disk.isEmpty() ? null : module.mainframe();
        return mainframe != null && mainframe.isRunning() && mainframe.systemDisk() == disk;
    }
}
