/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import org.jetbrains.annotations.ApiStatus;

/**
 * The folders every system keeps for the person at it, wherever each keeps them: {@code IComputerFiles.folder} says
 * where one is on a computer.
 */
@ApiStatus.Experimental
public enum ComputerFolder {

    /** The person's own folder, where a program keeps what is theirs; the root of the disk on a system with none. */
    HOME,

    /** What the desktop shows over its wallpaper. */
    DESKTOP,

    /** What the person writes. */
    DOCUMENTS,

    /** The person's pictures. */
    PICTURES,

    /** What the person brings in from elsewhere. */
    DOWNLOADS
}
