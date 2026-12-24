/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.List;

/**
 * Paths typed from a folder, as a file window's name field takes them. A folder is named the way the desktop names it:
 * its path from the top of the system disk, or from a drive's own name ({@code media:...}) first. Nothing here knows
 * of Minecraft.
 */
final class FolderPaths {

    private static final String MEDIA = "media:";

    private FolderPaths() {
    }

    /**
     * Where {@code typed}, a path with forward slashes that starts at no drive, leads from the folder {@code dir}: a
     * dot is the folder itself and two dots the one above, which at the top of a drive is still its top.
     */
    static String from(final String dir, final String typed) {
        final List<String> parts = new ArrayList<>(dir.isEmpty() ? List.of() : List.of(dir.split("/")));
        final int top = dir.startsWith(MEDIA) ? 1 : 0;
        for (final String part : typed.split("/")) {
            if (part.equals("..")) {
                if (parts.size() > top) {
                    parts.removeLast();
                }
            } else if (!part.isEmpty() && !part.equals(".")) {
                parts.add(part);
            }
        }
        return String.join("/", parts);
    }
}
