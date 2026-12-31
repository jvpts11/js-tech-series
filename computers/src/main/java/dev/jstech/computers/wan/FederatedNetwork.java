/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import java.util.List;

/**
 * Another network as the one federated with it reads of it (computers/docs/design/operations.md): what the prompt's
 * {@code net list} and IQL's {@code networks} table answer.
 *
 * @param name      its name, as a statement's {@code ON NETWORK} takes it
 * @param domain    the domain its computers' full names end in
 * @param address   its public address, empty while it has none
 * @param hops      how many lines lie on the way to it: 1 for one linked to this network's own gateway
 * @param perTick   how many items the way carries in a tick, less than one across a telephone call
 * @param lagMs     what the way's calls add to every call across it, in milliseconds
 * @param computers how many computers it has, or {@link #UNSEEN} when it does not let this network see it
 * @param may       what this network may do there, as the words a port's rights go by
 */
public record FederatedNetwork(String name, String domain, String address, int hops, double perTick, int lagMs,
                               int computers, List<String> may) {

    /** The number of computers of a network that keeps to itself what it has. */
    public static final int UNSEEN = -1;

    public FederatedNetwork {
        may = List.copyOf(may);
    }

    /** Whether {@code typed} is this network: its name or its domain, whatever the case. */
    public boolean goesBy(final String typed) {
        return this.name.equalsIgnoreCase(typed) || this.domain.equalsIgnoreCase(typed);
    }

    /** Its speed as a figure of a table, whole when it is: {@code 512}, or {@code 0.2} over a telephone. */
    public String speed() {
        return this.perTick == Math.rint(this.perTick) ? Long.toString((long) this.perTick)
                : Double.toString(Math.round(this.perTick * 100.0) / 100.0);
    }
}
