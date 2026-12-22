/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.teracoin.Coin;

/**
 * A wallet whose key is searched.
 *
 * @param coin    the coin whose chain it is on
 * @param address its address there
 */
public record QuantumTarget(Coin coin, String address) {
}
