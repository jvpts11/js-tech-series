/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.mainframe.MainframeStyle;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A Mainframe module of a mod's own, declared with {@link OwnDevices#mainframeModule}: a block one wide, two tall and
 * two deep that docks on a Mainframe's side, or on the module before it, as this mod's eight do.
 *
 * <p>Its model has the blanking covers of its two sides as the bones {@code cover_left} and {@code cover_right}, which
 * come off where a neighbour is docked; one with no such bones keeps its sides as they are.
 *
 * @param style     the Mainframe it is made for: a module docks only on the Mainframe of its own style
 * @param model     where its model is, in the mod's own files: {@code mymod:lab_module} is drawn from
 *                  {@code geo/lab_module.geo.json} and {@code textures/model/mainframe/lab_module.png} of
 *                  {@code mymod}
 * @param behaviour makes what it does, for each that stands in the world; null for nothing
 */
public record OwnMainframeModule(MainframeStyle style, ResourceLocation model,
                                 @Nullable Function<IOwnMainframeModule, ? extends MainframeModuleBehaviour>
                                         behaviour) {

    public OwnMainframeModule {
        Objects.requireNonNull(style, "style");
        Objects.requireNonNull(model, "model");
    }
}
