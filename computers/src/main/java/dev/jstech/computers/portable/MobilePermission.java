/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import org.jetbrains.annotations.Nullable;

/**
 * What an app made by a player asks its phone's owner for before it may have it (computers/docs/design/wireless.md):
 * the camera, where the device is, and to notify. An app asks the first time it wants each, and Privacy in the
 * settings lists what each may.
 *
 * <p>Pure: no part of the game.
 */
public enum MobilePermission implements IStableName {

    CAMERA("camera"),
    LOCATION("location"),
    NOTIFICATIONS("notifications");

    private final String serializedName;

    private static final StableNames<MobilePermission> NAMES = StableNames.of(MobilePermission.class);

    MobilePermission(final String serializedName) {
        this.serializedName = serializedName;
    }

    /** The permission of that serialized name, or null when none is. */
    @Nullable
    public static MobilePermission byName(@Nullable final String name) {
        return NAMES.find(name);
    }

    @Override
    public String serializedName() {
        return serializedName;
    }
}
