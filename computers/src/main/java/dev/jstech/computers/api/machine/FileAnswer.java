/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.core.text.Text;
import java.util.Objects;

/**
 * What came of something asked of a computer's files.
 *
 * @param ok      whether it was done
 * @param message what the computer says of it, in the words its own prompt would use: why it was refused, or that it
 *                was done; empty for a file that was read
 * @param content what the file holds, for a file that was read; empty otherwise
 */
public record FileAnswer(boolean ok, Text message, String content) {

    public FileAnswer {
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(content, "content");
    }
}
