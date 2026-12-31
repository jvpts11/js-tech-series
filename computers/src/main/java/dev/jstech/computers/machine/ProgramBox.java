/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.harbor.Harborfile;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What one program of the machine sees of it from inside a container (computers/docs/design/virtual-machines.md): the
 * container's folder as its whole disk, and its own ports, of which only those published are the machine's, each under
 * the number it was published on.
 *
 * <p>Pure: no Minecraft in it.
 *
 * @param root      the container's folder on the machine, with no slash after it
 * @param workdir   the folder the program runs in, from the container's root
 * @param published the machine's ports that lead in, each with the container's port behind it
 */
public record ProgramBox(String root, String workdir, Map<Integer, Integer> published) {

    /** A port the program has open that nothing outside reaches. */
    public static final int UNPUBLISHED = -1;

    public ProgramBox {
        published = Map.copyOf(new LinkedHashMap<>(published));
    }

    /**
     * The file on the machine that the program means by {@code path}: one of the container's own, wherever the path
     * goes. A path on another computer of the network is that computer's, in a container as out of one.
     */
    public String path(final String path) {
        if (path.startsWith("\\\\")) {
            return path;
        }
        final int drive = path.length() > 1 && path.charAt(1) == ':' ? 2 : 0;
        final String inside = Harborfile.inside(workdir, path.substring(drive));
        return inside.isEmpty() ? root : root + "/" + inside;
    }

    /** The container's port behind the machine's port {@code port}, or {@link #UNPUBLISHED} when it leads to none. */
    public int behind(final int port) {
        return published.getOrDefault(port, UNPUBLISHED);
    }

    /** The machine's port that leads to the container's port {@code port}, or {@link #UNPUBLISHED} when none does. */
    public int outside(final int port) {
        for (final Map.Entry<Integer, Integer> one : published.entrySet()) {
            if (one.getValue() == port) {
                return one.getKey();
            }
        }
        return UNPUBLISHED;
    }
}
