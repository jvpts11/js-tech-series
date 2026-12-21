/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * A kind of model an add-on brings (computers/docs/design/ai.md): a model trained on its own kinds of dataset, which
 * the add-on then uses where it means to (installed in a robot, say). J's Computers makes, trains and keeps it as any
 * other model file, and never knows what it does.
 */
@ApiStatus.Experimental
public interface IModelType {

    /** The type's id. */
    ResourceLocation id();

    /** The type's name, in English, as the Neural Manager lists it. */
    String name();

    /** The ids of the dataset types it learns from. */
    Set<ResourceLocation> learns();

    /** The architecture it is built on, by its name: {@code transformer}, {@code ssm}, and so on. */
    String architecture();
}
