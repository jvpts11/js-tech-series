/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.DesktopPhoto;
import dev.jstech.computers.client.os.PhotoToPaint;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import java.util.function.Consumer;
import org.jetbrains.annotations.ApiStatus;

/**
 * Pictures of the desktop a player has open, as they see it: its windows, its panel and its wallpaper, without the
 * game around the monitor's glass. A program asks for one the moment the player asked it to look, and never on its
 * own: everything open on the desktop is in it.
 */
@ApiStatus.Experimental
public final class DesktopPictures {

    private DesktopPictures() {
    }

    /**
     * Takes a picture of the desktop of {@code computer} once this frame is drawn, brought down to {@code widest}
     * pixels across when it is wider, and hands it to {@code taken} as a PNG, on the game's thread; empty when the
     * player left the desktop before it was drawn.
     *
     * @return whether one is coming: not when this player has no desktop of that computer in front of them, nor while
     *         another picture is still being taken
     */
    public static boolean take(final IHostAddress computer, final int widest, final Consumer<byte[]> taken) {
        return DesktopPhoto.take(computer, widest, taken);
    }

    /**
     * What the windows on show on the desktop of {@code computer} are called, the one in front first; empty when this
     * player has no desktop of that computer in front of them.
     */
    public static List<String> windows(final IHostAddress computer) {
        return DesktopPhoto.windows(computer);
    }

    /**
     * Takes a picture of one window of that desktop, whole even where others stand over it, once this frame is drawn,
     * and hands it to {@code taken} on the game's thread; one with no pixels when the player left before that.
     *
     * @param title what the window is called, or some words of it, whatever their case
     * @return whether one is coming: not when no window on show is called so, nor when {@link #take} would take none
     */
    public static boolean takeWindow(final IHostAddress computer, final String title, final int widest,
                                     final Consumer<WindowPicture> taken) {
        return DesktopPhoto.take(computer, title, widest, taken);
    }

    /**
     * Hands {@code ready} the picture that a file of a computer is of, as a PNG, on the game's thread: a paint
     * program's picture, or a photograph, which is fetched first. Empty when what the file holds is no picture.
     *
     * @param content what the file holds
     */
    public static void ofFile(final String content, final Consumer<byte[]> ready) {
        PhotoToPaint.png(content, ready);
    }
}
