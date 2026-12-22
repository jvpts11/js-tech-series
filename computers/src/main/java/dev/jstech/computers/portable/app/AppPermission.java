/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

/**
 * What an app made by a player asks for before it has it (computers/docs/design/wireless.md): the camera, the location
 * and the notifications, each asked the first time the app wants it and kept in the Privacy of the device's settings.
 */
@TextHolder
public enum AppPermission implements IStableName {

    CAMERA("camera", TextKey.of("jsc.phone_app.permission.camera", "Camera"),
            TextKey.of("jsc.phone_app.permission.camera.asks", "\"%s\" would like to use the camera")),
    LOCATION("location", TextKey.of("jsc.phone_app.permission.location", "Location"),
            TextKey.of("jsc.phone_app.permission.location.asks", "\"%s\" would like to use your location")),
    NOTIFICATIONS("notifications", TextKey.of("jsc.phone_app.permission.notifications", "Notifications"),
            TextKey.of("jsc.phone_app.permission.notifications.asks", "\"%s\" would like to send you notifications"));

    private final String serializedName;
    private final TextKey word;
    private final TextKey question;

    private static final StableNames<AppPermission> NAMES = StableNames.of(AppPermission.class);

    AppPermission(final String serializedName, final TextKey word, final TextKey question) {
        this.serializedName = serializedName;
        this.word = word;
        this.question = question;
    }

    /** The permission of that name, or null when none is. */
    @Nullable
    public static AppPermission byName(@Nullable final String name) {
        return NAMES.find(name);
    }

    /** What it is called in the settings. */
    public TextKey word() {
        return word;
    }

    /** What its device asks the first time, given the app's title. */
    public TextKey question() {
        return question;
    }

    @Override
    public String serializedName() {
        return serializedName;
    }
}
