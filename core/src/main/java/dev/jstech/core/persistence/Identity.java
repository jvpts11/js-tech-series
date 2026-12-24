/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * An id something carries that only one thing in the world may have: what kind of thing it names, and the id.
 *
 * @param kind what it names, in the namespace of the mod that gives it
 * @param id   the id
 */
@ApiStatus.Experimental
public record Identity(ResourceLocation kind, UUID id) {

    public Identity {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(id, "id");
    }
}
