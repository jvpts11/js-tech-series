/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.id.IStableName;
import org.jetbrains.annotations.ApiStatus;

/**
 * The interactive shell a system ships.
 *
 * <p>The command syntax comes from the kernel's shell family; the shell only flavours how the prompt looks, and
 * each has a shape of its own: zsh ends in a percent sign with spaces about the path, bash runs the path up
 * against its dollar sign, and System V's sh leaves a space before the dollar. The shape is said here, with the
 * shell, so a system that ships a new one brings its prompt along instead of falling to somebody else's.
 */
@ApiStatus.Experimental
public enum ShellKind implements IStableName {

    /**
     * The DOS family's command interpreter. Its own prompt is a drive and a path, drawn by that family; asked
     * for a Unix one, it gives the plain shape.
     */
    CMD("cmd", ":", "$"),

    /** The Bourne shell, which System V and FreeBSD ship. */
    SH("sh", ":", " $"),

    /** bash, which most Linux distributions ship. */
    BASH("bash", ":", "$"),

    /** zsh, which Arch ships. */
    ZSH("zsh", " ", " %"),

    /**
     * OpenBSD's ksh. Its prompt is the machine's name and no path, and a user's dollar: the player signs in as
     * themselves, and only root's ends in a hash.
     */
    KSH("ksh", "", "$"),

    /** fish, which CachyOS ships: a space before the path and an arrow after it. */
    FISH("fish", " ", ">"),

    /** TACL, NonStop OS's command interpreter: its own name and an arrow, no machine and no path. */
    TACL("tacl", "", ">");

    private final String serializedName;
    /** What stands between the machine's name and the path. */
    private final String beforePath;
    /** What closes the prompt after the path. */
    private final String end;

    ShellKind(final String serializedName, final String beforePath, final String end) {
        this.serializedName = serializedName;
        this.beforePath = beforePath;
        this.end = end;
    }

    @Override
    public String serializedName() {
        return this.serializedName;
    }

    /** The prompt this shell stands at in {@code cwd}, for the player logged in on {@code hostname}. */
    public String prompt(final String hostname, final String cwd) {
        if (this == KSH) {
            return hostname + this.end;
        }
        if (this == TACL) {
            return "TACL" + this.end;
        }
        return "player@" + hostname + this.beforePath + cwd + this.end;
    }
}
