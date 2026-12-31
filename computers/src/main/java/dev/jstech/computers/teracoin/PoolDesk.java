/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import java.util.function.Predicate;

/**
 * A pool as whoever is at its own server's prompt has it: what it keeps, the server it is on, the moment it is asked
 * at, and what writes a change to it back. A pool's settings are changed only on its own server, which is how one is
 * owned (computers/docs/design/teracoin.md).
 *
 * @param pool    the pool, a Mining Pool or a Staking Pool
 * @param server  the server's name, which the pool goes by until its owner names it
 * @param now     the world's time, in ticks
 * @param pays    whether the chain it works on pays to an address, false with a letter of it mistyped
 * @param changed writes what was changed back
 * @param <P>     the kind of pool
 */
public record PoolDesk<P>(P pool, String server, long now, Predicate<String> pays, Runnable changed) {
}
