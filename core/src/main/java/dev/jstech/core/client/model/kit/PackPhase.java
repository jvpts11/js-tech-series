/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.logging.LogUtils;
import dev.jstech.core.client.instancing.Instancing;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Tells a shader pack that what is drawn is a block entity, as the shader mod itself tells it of each one it draws: a
 * pack has a program for them and lights them by it, and faces drawn from the Core's own shapes would otherwise take
 * another's. Asked of Iris (or Oculus, which keeps its names) by name, so neither is needed to run; without the answer
 * nothing is drawn this way.
 */
final class PackPhase {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PHASES = "net.irisshaders.iris.layer.GbufferPrograms";
    private static final boolean SHADER_MODS = ModList.get().isLoaded("iris") || ModList.get().isLoaded("oculus");
    @Nullable
    private static final MethodHandle BEGIN = SHADER_MODS ? phase("beginBlockEntities") : null;
    @Nullable
    private static final MethodHandle END = SHADER_MODS ? phase("endBlockEntities") : null;

    /* Set once the mod refuses, so it is not asked again every frame. */
    private static boolean refused;

    private PackPhase() {
    }

    /** Whether a pack draws the world and can be told what it is drawing. */
    static boolean known() {
        return BEGIN != null && END != null && !refused && Instancing.shaderPack();
    }

    /** Runs {@code draw}, the pack told that it draws block entities. */
    static void blockEntities(final Runnable draw) {
        if (BEGIN == null || END == null) {
            draw.run();
            return;
        }
        try {
            BEGIN.invokeExact();
        } catch (final Throwable failed) {
            refused = true;
            LOGGER.warn("The shader mod would not be told of block entities; they are drawn one by one", failed);
            draw.run();
            return;
        }
        try {
            draw.run();
        } finally {
            end();
        }
    }

    private static void end() {
        try {
            END.invokeExact();
        } catch (final Throwable failed) {
            refused = true;
            LOGGER.warn("The shader mod would not be told the block entities are drawn", failed);
        }
    }

    private static @Nullable MethodHandle phase(final String name) {
        try {
            return MethodHandles.publicLookup().findStatic(Class.forName(PHASES), name,
                    MethodType.methodType(void.class));
        } catch (final ReflectiveOperationException missing) {
            LOGGER.info("A shader mod is loaded that names no phase for block entities; they are drawn one by one");
            return null;
        }
    }
}
