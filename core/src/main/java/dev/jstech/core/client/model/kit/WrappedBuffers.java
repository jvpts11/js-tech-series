/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Tells the game's own buffers, which the world is drawn into, from any others. Once a shader pack has been used, Iris
 * (or Oculus, which keeps its names) hands every block entity a wrapper round them, and goes on doing so after the pack
 * is turned off, until the game is started again; the wrapper only names the kinds of drawing anew, so what is inside
 * is what tells. It is asked by name, so neither is needed to run.
 */
final class WrappedBuffers {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String WRAPPER_NAME = "net.irisshaders.iris.layer.BufferSourceWrapper";
    private static final boolean SHADER_MODS = ModList.get().isLoaded("iris") || ModList.get().isLoaded("oculus");
    @Nullable
    private static final Class<?> WRAPPER = SHADER_MODS ? wrapper() : null;
    @Nullable
    private static final MethodHandle ORIGINAL = WRAPPER == null ? null : original(WRAPPER);

    private WrappedBuffers() {
    }

    /** Whether {@code buffers} are the game's own, as they are or inside a shader mod's wrapper. */
    static boolean areTheGames(final MultiBufferSource buffers) {
        final MultiBufferSource games = Minecraft.getInstance().renderBuffers().bufferSource();
        if (buffers == games) {
            return true;
        }
        if (ORIGINAL == null || buffers.getClass() != WRAPPER) {
            return false;
        }
        try {
            return (MultiBufferSource) ORIGINAL.invokeExact(buffers) == games;
        } catch (final Throwable failed) {
            return false;
        }
    }

    private static @Nullable Class<?> wrapper() {
        try {
            return Class.forName(WRAPPER_NAME);
        } catch (final ClassNotFoundException missing) {
            LOGGER.info("A shader mod is loaded that wraps no buffers by the name known; they are taken as they come");
            return null;
        }
    }

    private static @Nullable MethodHandle original(final Class<?> wrapper) {
        try {
            return MethodHandles.publicLookup().findVirtual(wrapper, "getOriginal",
                    MethodType.methodType(MultiBufferSource.class)).asType(MethodType.methodType(
                            MultiBufferSource.class, MultiBufferSource.class));
        } catch (final ReflectiveOperationException missing) {
            LOGGER.info("The shader mod's wrapper does not say what it wraps; it is taken as another's buffers");
            return null;
        }
    }
}
