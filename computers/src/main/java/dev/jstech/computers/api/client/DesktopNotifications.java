/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The notices a program raises on the desktop it runs on, from the client: a balloon, a toast or a card, as the
 * system shows its own, kept in the list of notices where the system keeps one, with its sound, and silent while the
 * player has asked for quiet. The server raises one with {@code IComputer.announce}.
 */
@ApiStatus.Experimental
public final class DesktopNotifications {

    private DesktopNotifications() {
    }

    /**
     * Raises a notice on the desktop of {@code computer} when this player has it open; nothing otherwise.
     *
     * @param from  what it comes from, shown over the title where the system names it: the program's name
     * @param opens the program a click on it opens, or null when a click only puts it away
     */
    public static void show(final IHostAddress computer, final Component from, final Component title,
                            final Component body, @Nullable final ResourceLocation opens) {
        ActiveDesktop.raise(computer, title.getString(), body.getString(), opens == null ? "" : opens.toString(),
                DesktopBalloonPayload.NO_BATTERY, 0L, from.getString(), "");
    }
}
