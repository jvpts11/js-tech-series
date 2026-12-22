/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.io.IOException;

/** What was read as a video is none, or is broken. */
public final class VideoException extends IOException {

    private static final long serialVersionUID = 1L;

    public VideoException(final String message) {
        super(message);
    }
}
