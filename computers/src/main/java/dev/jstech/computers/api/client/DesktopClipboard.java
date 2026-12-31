/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.CopiedThings;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * What the player copied last on a computer that is no text: files in its file manager, or a picture of its screen,
 * which the key that prints it copies. Text is on the game's own clipboard. A program looks here first when the player
 * pastes, and takes the text when there is nothing: what is here is gone the moment they copy a text.
 */
@ApiStatus.Experimental
public final class DesktopClipboard {

    private DesktopClipboard() {
    }

    /** The picture copied last, as a PNG; empty for none. */
    public static Optional<byte[]> picture() {
        return CopiedThings.picture();
    }

    /** The files of {@code computer} copied last, each whole as its prompt writes it; empty for none. */
    public static List<String> files(final IHostAddress computer) {
        return CopiedThings.files(computer);
    }

    /** Copies that picture, a PNG, for whatever the player pastes it in next. */
    public static void copy(final byte[] png) {
        CopiedThings.picture(png);
    }
}
