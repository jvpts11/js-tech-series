/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * A network another one reaches, as the other sees it now (computers/docs/design/network.md).
 *
 * @param name    the name its players gave it, or its short id while it has none, which is what {@code SEND ... TO
 *                NETWORK} names it by
 * @param network the network itself
 * @param calls   whether it lets the other one's computers call its own: ask a site there, open a connection
 */
@ApiStatus.Experimental
public record FederatedNetwork(String name, INetwork network, boolean calls) {

    public FederatedNetwork {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(network, "network");
    }
}
