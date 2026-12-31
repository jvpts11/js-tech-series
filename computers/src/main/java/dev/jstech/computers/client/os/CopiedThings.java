/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/**
 * What a player copied last on a computer of the game that is no text: a picture of the screen, or files. Text goes to
 * the game's own clipboard, which is the player's real one, so whichever was copied last is told by that: a text there
 * other than the one that was as this was copied came after it.
 */
public final class CopiedThings {

    @Nullable
    private static byte[] picture;
    @Nullable
    private static IHostAddress on;
    private static List<String> files = List.of();
    private static String text = "";

    /** How wide a picture of the screen is at most, in pixels. */
    private static final int WIDEST = 1_024;

    private CopiedThings() {
    }

    /** Copies those files of that computer. */
    static void files(final IHostAddress host, final List<String> paths) {
        picture = null;
        on = host;
        files = List.copyOf(paths);
        text = clipboard();
    }

    /** Copies that picture, a PNG. */
    public static void picture(final byte[] png) {
        picture = png.clone();
        on = null;
        files = List.of();
        text = clipboard();
    }

    /**
     * Copies a picture of the screen, as the key that prints it does: the whole desktop, or the window in front alone
     * when {@code window} says so and there is one.
     */
    static void shoot(final DesktopState desktop, final boolean window) {
        final DesktopWindow front = window ? desktop.wm().front() : null;
        if (front == null) {
            DesktopPhoto.take(desktop.host(), WIDEST, CopiedThings::taken);
        } else {
            DesktopPhoto.take(desktop.host(), desktop.titleOf(front), WIDEST, seen -> taken(seen.png()));
        }
    }

    /** The picture copied last, a PNG; empty when something else was copied since. */
    public static Optional<byte[]> picture() {
        return picture == null || !clipboard().equals(text) ? Optional.empty() : Optional.of(picture.clone());
    }

    /** The files of {@code host} copied last; empty when something else was copied since. */
    public static List<String> files(final IHostAddress host) {
        return host.equals(on) && clipboard().equals(text) ? files : List.of();
    }

    /** Lets go of it all, as when the player leaves the world their computers are in. */
    static void forget() {
        picture = null;
        on = null;
        files = List.of();
    }

    private static void taken(final byte[] png) {
        if (png.length > 0) {
            picture(png);
        }
    }

    private static String clipboard() {
        return Minecraft.getInstance().keyboardHandler.getClipboard();
    }
}
