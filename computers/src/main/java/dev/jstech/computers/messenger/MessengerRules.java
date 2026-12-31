/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

/**
 * How a Messenger Service is run (computers/docs/design/programs.md), which its server's keeper decides.
 *
 * @param open      whether it asks for no account at all: whoever opens the Messenger is in it by their own name
 * @param federated whether people of the networks this one is federated with may be friends here, and rooms may be open
 *                  to them
 */
public record MessengerRules(boolean open, boolean federated) {

    /** As a service starts: with accounts, and friends from the networks one trusts. */
    public static final MessengerRules AT_FIRST = new MessengerRules(false, true);

    public MessengerRules withOpen(final boolean now) {
        return new MessengerRules(now, federated);
    }

    public MessengerRules withFederated(final boolean now) {
        return new MessengerRules(open, now);
    }
}
