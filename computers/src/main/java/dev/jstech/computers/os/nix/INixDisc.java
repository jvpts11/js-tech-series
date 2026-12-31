/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.core.text.Text;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What NixOS's installation medium finds of the machine it was started on: what may be asked for in a configuration,
 * what the machine is made of, and what stands in the way of a program.
 */
public interface INixDisc {

    /** The options there are for this machine. */
    NixOptions options();

    /** What the machine is made of, with its new file systems mounted as they are. */
    NixWriter.Hardware hardware(List<NixWriter.Mounted> mounts);

    /** The desktops a first configuration names, for whoever has none yet. */
    List<String> usual();

    /** How many network cards it has. */
    int networkCards();

    /** Why those programs cannot be brought here, or null when they can. */
    @Nullable
    Text refuses(List<String> programs);

    /** How big that program is once it is on the disk, in megabytes. */
    int sizeMb(String program);

    /** How big the system is without any program, in megabytes. */
    int systemMb();
}
