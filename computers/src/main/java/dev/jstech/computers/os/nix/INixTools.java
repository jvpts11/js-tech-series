/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.tty.ITtyProcess;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What the tools of a NixOS machine ask of it (computers/docs/design/nixos.md): to be built again from its
 * configuration, to go back, to have a program for a moment, and to let go of what it no longer needs.
 */
public interface INixTools {

    /**
     * nixos-rebuild: builds the machine from its configuration, and does with it what {@code action} says.
     *
     * @param action   one of {@link #ACTIONS}
     * @param rollback whether it goes back to the generation before instead of building one
     */
    Answer rebuild(String action, boolean rollback);

    /** The generations it has, the newest first, with what was not the same in each. */
    Answer generations();

    /** nixos-generate-config: writes down what the machine is made of, and a configuration when it has none. */
    Answer writeConfiguration();

    /**
     * nix-collect-garbage: lets go of what no generation needs.
     *
     * @param olderThan generations built more than that many days ago go first, 0 for every one but what runs and
     *                  what starts, or a negative number for none
     */
    Answer collect(int olderThan);

    /** nix-shell -p: has those programs until the shell is left. */
    Answer shell(List<String> programs);

    /** Leaves such a shell, taking what it had off the machine; false when the session is in none. */
    boolean leaveShell();

    /** Whether the session is in a shell of nix-shell's. */
    boolean inShell();

    /** Whether the machine's account may do what the administrator does: in the group wheel, or not told otherwise. */
    boolean administers();

    /** What nixos-rebuild does with a build, by the words it takes. */
    List<String> ACTIONS = List.of("switch", "boot", "test", "build", "dry-activate");

    /** What came of one of them: whether it worked, what it says, and what goes on working in front of the prompt. */
    record Answer(boolean ok, List<CliLine> lines, @Nullable ITtyProcess tool) {

        public Answer {
            lines = List.copyOf(lines);
        }
    }
}
