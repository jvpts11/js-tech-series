/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * A kind of dataset an add-on brings (computers/docs/design/ai.md): what it records into a dataset file (a robot's
 * actions, say), which a TRAIN teaches a model on the network's AI Servers as it teaches items. J's Computers knows
 * nothing of what the samples mean; it only needs what one costs to learn.
 */
@ApiStatus.Experimental
public interface IDatasetType {

    /** The type's id, which a dataset file of it names as its source. */
    ResourceLocation id();

    /** The type's name, in English, as the Neural Manager lists it. */
    String name();

    /** The tokens learning one sample of it costs, as an item's tokens on the AI's list do. */
    long tokensPerSample();
}
