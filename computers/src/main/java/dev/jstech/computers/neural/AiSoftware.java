/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine needs installed to do AI work (computers/docs/design/ai.md). Each era's AI framework brings SAMPLE,
 * TRAIN and INFER to the machine; the processors do the work until a GPU toolkit, or a framework of the Standard on,
 * puts the graphics cards to it; and an inference service loads and serves models, as a framework does on its own.
 */
public final class AiSoftware {

    /** Every era's AI framework, oldest first. */
    public static final List<ResourceLocation> FRAMEWORKS = List.of(Programs.NEUROSIM, Programs.LANTERN,
            Programs.THEIA, Programs.ESPRESSO, Programs.TENSORSTREAM, Programs.PYLANTERN);
    /* The frameworks that drive the graphics cards themselves, as the Standard's did. */
    private static final List<ResourceLocation> CARD_FRAMEWORKS = List.of(Programs.ESPRESSO, Programs.TENSORSTREAM,
            Programs.PYLANTERN);
    /** The inference services, which load and serve models. */
    public static final List<ResourceLocation> SERVICES = List.of(Programs.TENSORSERVE, Programs.VSERVE);

    private AiSoftware() {
    }

    /** Whether {@code host} has an AI framework installed: whether it trains and generates. */
    public static boolean hasFramework(@Nullable final IOsHost host) {
        return anyOf(host, FRAMEWORKS);
    }

    /** Whether {@code host}'s graphics cards do AI work: a GPU toolkit, or a framework that drives them. */
    public static boolean usesCards(@Nullable final IOsHost host) {
        return anyOf(host, List.of(Programs.OPENCOMPUTE)) || anyOf(host, CARD_FRAMEWORKS);
    }

    /**
     * Whether {@code host} loads and serves models: an inference service, a framework doing it itself, or the
     * Predictive Cache, which loads a forecasting model to stage what will be asked for.
     */
    public static boolean serves(@Nullable final IOsHost host) {
        return hasFramework(host) || anyOf(host, SERVICES) || anyOf(host, List.of(Programs.PREDICTIVE_CACHE));
    }

    /** The newest AI framework {@code host} has installed, or null for none. */
    @Nullable
    public static ResourceLocation framework(@Nullable final IOsHost host) {
        ResourceLocation newest = null;
        for (final ResourceLocation id : FRAMEWORKS) {
            if (anyOf(host, List.of(id))) {
                newest = id;
            }
        }
        return newest;
    }

    private static boolean anyOf(@Nullable final IOsHost host, final List<ResourceLocation> programs) {
        final ComputerConsoleState console = host == null ? null : host.console();
        if (console == null) {
            return false;
        }
        for (final ResourceLocation id : programs) {
            if (console.isInstalled(id.toString())) {
                return true;
            }
        }
        return false;
    }
}
