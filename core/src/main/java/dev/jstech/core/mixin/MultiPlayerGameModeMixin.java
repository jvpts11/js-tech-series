/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.mixin;

import dev.jstech.core.client.moving.StructureAim;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A click on a block aboard a moving structure names the place on the block in the yard's places, where the block
 * stands: the game's aim met it in the world, and both the game's own guess at the click and the server read the
 * place on the block itself ({@link StructureAim#onBlock}). Any other click goes as the game sends it.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @ModifyVariable(method = "useItemOn", at = @At("HEAD"), argsOnly = true)
    private BlockHitResult jscore$clickOnTheBlock(final BlockHitResult hit) {
        return StructureAim.onBlock(hit);
    }
}
