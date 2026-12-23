/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.portable.BroughtAppView;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/** What draws the apps mods bring to the portables, registered from client setup. */
@ApiStatus.Experimental
public final class PhoneApps {

    private PhoneApps() {
    }

    /** Says what the app declared under {@code id} is on a player's game; {@code made} makes one for each device. */
    public static void register(final ResourceLocation id, final Supplier<? extends PhoneApp> made) {
        BroughtAppView.register(id, made);
    }
}
