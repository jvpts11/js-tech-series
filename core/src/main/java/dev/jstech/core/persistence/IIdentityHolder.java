/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import java.util.Map;
import org.jetbrains.annotations.ApiStatus;

/** A block entity that holds things with identities, each in a place of its own, such as its slots. */
@ApiStatus.Experimental
public interface IIdentityHolder {

    /** What it holds now, by its place; places nothing with an identity is in are left out. */
    Map<Integer, IIdentified> identified();
}
