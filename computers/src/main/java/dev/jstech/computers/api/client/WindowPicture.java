/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/**
 * One window of a desktop, as the player would see it with nothing over it.
 *
 * @param title  what its title bar says
 * @param width  how wide it is, frame and all, in the desktop's own pixels
 * @param height how tall
 * @param words  what is in it, a line to each thing: what it is, where it stands in the window and what it says. Only
 *               the window of a program written on the computers tells that; empty for any other
 * @param png    the picture
 */
@ApiStatus.Experimental
public record WindowPicture(String title, int width, int height, List<String> words, byte[] png) {

    public WindowPicture {
        words = List.copyOf(words);
        png = png.clone();
    }

    @Override
    public byte[] png() {
        return this.png.clone();
    }
}
