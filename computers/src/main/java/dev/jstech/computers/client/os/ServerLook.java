/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.ServerEditions;
import dev.jstech.core.text.TextKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What a Frames server wears over the desktop it shares with another edition
 * (computers/docs/design/operating-systems.md): its programs, its menus and where everything stands are Frames XP's and
 * Frames 7's, but it comes up in a dress of its own, plain, with its name in the corner over the taskbar.
 */
enum ServerLook {

    /** Frames Server 2003 on XP's desktop: the classic grey windows and taskbar over a plain blue. */
    SERVER_2003("frames_server_2003", OsSkin.FRAMES_SERVER_2003, DesktopTheme.SERVER_2003),
    /** Frames Server 2008 on Frames 7's: its frames and its taskbar with no glass, over a deep teal. */
    SERVER_2008("frames_server_2008", OsSkin.FRAMES_SERVER_2008, DesktopTheme.SERVER_2008);

    private final ResourceLocation system;
    private final OsSkin skin;
    private final DesktopTheme theme;

    /* How far over the taskbar its name stands, and how far from the side. */
    private static final float OVER = 9.67F;
    private static final int ASIDE = 8;

    ServerLook(final String system, final OsSkin skin, final DesktopTheme theme) {
        this.system = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system);
        this.skin = skin;
        this.theme = theme;
    }

    /** The look of the server {@code system}, or null for a system that is none. */
    @Nullable
    static ServerLook of(@Nullable final ResourceLocation system) {
        for (final ServerLook look : values()) {
            if (look.system.equals(system)) {
                return look;
            }
        }
        return null;
    }

    OsSkin skin() {
        return this.skin;
    }

    DesktopTheme theme() {
        return this.theme;
    }

    /** What its edition is called. */
    String edition() {
        final TextKey edition = ServerEditions.of(this.system.toString());
        return edition == null ? "" : ShellPen.say(edition);
    }

    /** Writes the system's name and its edition over the end of the taskbar, on the wallpaper. */
    void drawCorner(final ShellPen pen, final String name, final int right, final int taskbarY) {
        pen.textTo(ShellPen.say(ServerEditions.named(this.system.toString(), name)), right - ASIDE, taskbarY - OVER,
                this.theme.iconText(), ShellPen.SMALL);
    }
}
