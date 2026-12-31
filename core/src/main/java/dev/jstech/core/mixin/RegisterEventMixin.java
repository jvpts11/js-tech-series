/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.mixin;

import dev.jstech.core.unify.RemovedCopies;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Leaves unmade the items a modpack takes out of the game ({@link RemovedCopies}). The loader is handed how to make an
 * item rather than the item, so one skipped here was never made at all; no event lets another mod say an item is not
 * to be. With nothing on the modpack's list it changes nothing.
 */
@Mixin(RegisterEvent.class)
public abstract class RegisterEventMixin {

    @Shadow
    @Final
    private ResourceKey<? extends Registry<?>> registryKey;

    @Inject(method = "register(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceLocation;"
            + "Ljava/util/function/Supplier;)V", at = @At("HEAD"), cancellable = true)
    private void jscore$leaveUnmade(final ResourceKey<?> registry, final ResourceLocation name,
                                    final Supplier<?> value, final CallbackInfo info) {
        if (this.registryKey.equals(Registries.ITEM) && registry.equals(Registries.ITEM)
                && RemovedCopies.leavesUnmade(name)) {
            info.cancel();
        }
    }
}
