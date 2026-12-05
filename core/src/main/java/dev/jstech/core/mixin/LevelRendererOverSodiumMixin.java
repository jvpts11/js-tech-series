/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexBuffer;
import dev.jstech.core.client.sky.GroundCovers;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * What the Core changes in the methods of the game's level drawing that Sodium replaces whole, for the land it draws
 * itself. The game will not let one mod inject into a method another replaced at the same priority, and would not
 * start: these come after Sodium's, at a higher one. Without Sodium they work as the game's methods are; with it, what
 * they look for in the game's own code is not there, and each is let go.
 */
@Mixin(value = LevelRenderer.class, priority = 1100)
public abstract class LevelRendererOverSodiumMixin {

    /* While a mod draws a level's ground itself (GroundCovers), the game's own blocks are not drawn. */
    @WrapOperation(method = "renderSectionLayer", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;draw()V"), require = 0)
    private void jscore$groundDrawnByItsMod(final VertexBuffer section, final Operation<Void> original) {
        if (!GroundCovers.covered()) {
            original.call(section);
        }
    }
}
