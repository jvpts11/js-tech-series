/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanRight;
import java.util.List;
import java.util.Objects;

/**
 * How a computer answers the telephone (computers/docs/design/internet.md): whether its modem takes calls at all, the
 * password a caller signs in with, and what the caller's network may do here while the call lasts. Frames' Dial-Up
 * Server sets it, as Linux's pppd does.
 *
 * @param allow    whether the modem answers
 * @param password the password a caller must give, empty for none
 * @param rights   what a caller's network may do on this one, and whether this one relays for it
 */
public record DialUpServer(boolean allow, String password, PortSettings rights) {

    /** The rights a Dial-Up Server offers, in the order its window lists them; relaying comes after. */
    public static final List<WanRight> OFFERED = List.of(WanRight.SEE, WanRight.TAKE, WanRight.SEND, WanRight.CRAFT,
            WanRight.CALL);
    /** A modem that answers no one, offering what a new server offers once it is turned on. */
    public static final DialUpServer OFF = new DialUpServer(false, "", PortSettings.NEW.with(WanRight.TAKE, true)
            .with(WanRight.SEND, true).with(WanRight.CALL, true));

    public DialUpServer {
        password = Objects.requireNonNullElse(password, "");
        if (password.length() > DialUpConnection.MOST_TEXT) {
            password = password.substring(0, DialUpConnection.MOST_TEXT);
        }
        // What the caller may do is what the call carries: the port switch itself is always on.
        rights = Objects.requireNonNullElse(rights, PortSettings.NEW).withOn(true);
    }

    /** Whether {@code typed} is the password a caller needs: any, when none is set. */
    public boolean admits(final String typed) {
        return password.isEmpty() || password.equals(typed);
    }

    /** The same server answering or not. */
    public DialUpServer allowing(final boolean answer) {
        return new DialUpServer(answer, password, rights);
    }

    /** The same server with another password. */
    public DialUpServer withPassword(final String newPassword) {
        return new DialUpServer(allow, newPassword, rights);
    }

    /** The same server with other rights. */
    public DialUpServer withRights(final PortSettings newRights) {
        return new DialUpServer(allow, password, newRights);
    }
}
