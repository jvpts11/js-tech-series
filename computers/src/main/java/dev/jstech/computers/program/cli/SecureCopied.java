/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.Text;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What came of an scp.
 *
 * @param files   the files that went, in the order they did
 * @param refusal why it stopped short, null when all of it went
 */
public record SecureCopied(List<File> files, @Nullable Text refusal) {

    public SecureCopied {
        files = List.copyOf(files);
    }

    /** One that carried nothing, and why. */
    public static SecureCopied refused(final Text why) {
        return new SecureCopied(List.of(), why);
    }

    /**
     * A file that went.
     *
     * @param name  its name
     * @param bytes how long it is
     */
    public record File(String name, int bytes) {
    }
}
