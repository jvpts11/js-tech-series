/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

/**
 * What one network may do on another it is federated with, each granted by the port of the network acted on: see its
 * items (a SELECT that only reads), take items from it, send items into it, and have items crafted there; and on its
 * own, with no one asking, have what its orders lack filled from that network's stock or crafted there, and keep there
 * what it has no room for (computers/docs/design/network.md).
 */
public enum WanRight {
    SEE,
    TAKE,
    SEND,
    CRAFT,
    FILL,
    CRAFT_FOR,
    STORE,
    /** The far network's programs call this network's servers by their ports (computers/docs/design/network.md). */
    CALL
}
