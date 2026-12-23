/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import org.jetbrains.annotations.ApiStatus;

/**
 * What a family of systems does when a program asks for more memory than is free
 * (computers/docs/design/operating-systems.md, Memory and crashes).
 */
@ApiStatus.Experimental
public enum MemoryShortfall {

    /** Frames stops at its crash page: the machine is down until it restarts. */
    CRASH_PAGE,

    /** The Unix families end the heaviest program to make room, as their out-of-memory killers do. */
    END_HEAVIEST,

    /**
     * Quince's systems: the classic ones refuse what does not fit its partition, the later ones pause and ask the
     * player which program to force quit.
     */
    ASK_OR_REFUSE,

    /** The systems that run one program at a time just refuse it. */
    REFUSE
}
