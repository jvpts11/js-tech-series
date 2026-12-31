/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine's configuration may ask for by name: the desktops, the services and the programs there are for it. The
 * machine answers with its Mirror's; a configuration is checked against this before anything of it is made.
 */
public interface INixShelf {

    /** The desktops there are, by the names a configuration has for them ({@code plasma6}). */
    List<Entry> desktops();

    /** The programs that run in the background here, by the names their options go by ({@code harborer}). */
    List<Entry> services();

    /** The program known by that name as a package, or null when there is none. */
    @Nullable
    Entry program(String name);

    /** The names programs are known by, to end one half typed and to say what a wrong one may have meant. */
    List<String> programs();

    /**
     * Something a configuration may ask for.
     *
     * @param name    what a configuration calls it
     * @param id      the program it is
     * @param version the version there is of it
     * @param port    the port it listens at, 0 for none that anything else could want
     * @param engine  whether it keeps databases, which its {@code databases} names
     */
    record Entry(String name, String id, String version, int port, boolean engine) {
    }
}
