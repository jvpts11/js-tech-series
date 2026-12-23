/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import java.util.Objects;

/**
 * One file or folder of a listing.
 *
 * @param name     its name with its extension, and no path
 * @param folder   whether it is a folder
 * @param readOnly whether the computer refuses to change it
 * @param changed  the world's day time, in ticks, it was last changed at; 0 when nobody knows
 */
public record FileEntry(String name, boolean folder, boolean readOnly, long changed) {

    public FileEntry {
        Objects.requireNonNull(name, "name");
    }
}
