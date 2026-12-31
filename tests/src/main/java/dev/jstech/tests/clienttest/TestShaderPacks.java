/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest;

import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Has Iris draw the world with a shader pack during a test, or without one again. It is reached by reflection, through
 * its own settings: a run has it only with -PwithIris, and then its shaderpacks folder holds the pack.
 */
public final class TestShaderPacks {

    /** A deferred pack, which draws the world into buffers of its own and lights it afterwards. */
    public static final String DEFERRED = "ComplementaryReimagined_r5.9.3.zip";
    /** How long a pack may take to be built, or put away, in ticks. */
    public static final int WAIT = 600;
    private static final String IRIS = "iris";
    private static final String IRIS_CLASS = "net.irisshaders.iris.Iris";

    private TestShaderPacks() {
    }

    /** Whether this run has Iris, and so a test may draw with a pack. */
    public static boolean here() {
        return ModList.get().isLoaded(IRIS);
    }

    /** Draws the world with the pack {@code pack}, or with none. */
    public static void draw(@Nullable final String pack) {
        try {
            final Class<?> iris = Class.forName(IRIS_CLASS);
            final Object settings = iris.getMethod("getIrisConfig").invoke(null);
            if (pack != null) {
                settings.getClass().getMethod("setShaderPackName", String.class).invoke(settings, pack);
            }
            settings.getClass().getMethod("setShadersEnabled", boolean.class).invoke(settings, pack != null);
            settings.getClass().getMethod("save").invoke(settings);
            iris.getMethod("reload").invoke(null);
        } catch (final ReflectiveOperationException failed) {
            throw new IllegalStateException("Iris could not be told to draw with " + pack, failed);
        }
    }
}
