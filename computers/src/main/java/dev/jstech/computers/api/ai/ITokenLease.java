/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import org.jetbrains.annotations.ApiStatus;

/**
 * The tokens a conversation holds of the machine its model is loaded on, while it answers. The machine works, heats
 * and draws for them, and generates that much less of anything else.
 *
 * <p>It ends by itself ten seconds after it was last renewed, and at once when the machine goes off or lets the model
 * go; so renew it while the answer is being written, and see that it still {@link #stands} before going on.
 */
@ApiStatus.Experimental
public interface ITokenLease {

    /** The tokens a tick it holds. */
    long tokens();

    /** Whether it still stands. */
    boolean stands();

    /** Holds on for ten seconds more. */
    void renew();

    /**
     * Its conversation is {@code tokens} long now, everything the model reads of it counted: what it takes on the
     * machine's cards grows to that. Nothing for a hold that was taken for no conversation.
     */
    void reaches(long tokens);

    /** Lets the tokens go. */
    void release();
}
