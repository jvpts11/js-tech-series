/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.IStableName;
import java.util.Locale;
import java.util.random.RandomGenerator;
import org.jetbrains.annotations.Nullable;

/**
 * The world's two chains (computers/docs/design/teracoin.md): Teracoin, mined on processors, cards and ASICs, and
 * Ethera, mined on graphics cards until its Merge and staked after it. Both count in hundred-millionths and write
 * their addresses alike, each with its own start: {@code trc1q} and {@code eta1q}, and {@code trc1z} and
 * {@code eta1z} for a wallet that signs with ML-DSA, which no quantum computer forges. Pure.
 */
public enum Coin implements IStableId, IStableName {
    /** Teracoin. */
    TRC(0, "trc", "trc1q", "trc1z", "TRC"),
    /** Ethera, the second chain. */
    ETA(1, "eta", "eta1q", "eta1z", "ETA");

    private final int id;
    private final String serializedName;
    private final String prefix;
    private final String quantumSafePrefix;
    private final String symbol;

    Coin(final int id, final String serializedName, final String prefix, final String quantumSafePrefix,
         final String symbol) {
        this.id = id;
        this.serializedName = serializedName;
        this.prefix = prefix;
        this.quantumSafePrefix = quantumSafePrefix;
        this.symbol = symbol;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public String serializedName() {
        return serializedName;
    }

    /** What its addresses start with, those of the ML-DSA wallets aside. */
    public String prefix() {
        return prefix;
    }

    /** Its symbol, as amounts are written: 2.5 ETA. */
    public String symbol() {
        return symbol;
    }

    /** A new address of this coin, drawn at random. */
    public String create(final RandomGenerator random) {
        return create(random, false);
    }

    /** The same, of a wallet that signs with ML-DSA when {@code quantumSafe}. */
    public String create(final RandomGenerator random, final boolean quantumSafe) {
        return TeracoinAddress.create(quantumSafe ? quantumSafePrefix : prefix, random);
    }

    /** Whether {@code text} is written as one of this coin's addresses is. */
    public boolean valid(final String text) {
        return TeracoinAddress.validWith(prefix, text) || quantumSafe(text);
    }

    /** Whether {@code address} is one of this coin's whose wallet signs with ML-DSA. */
    public boolean quantumSafe(final String address) {
        return TeracoinAddress.validWith(quantumSafePrefix, address);
    }

    /** {@code units} with this coin's symbol: 16.48210037 ETA. */
    public String format(final long units) {
        return Trc.format(units) + " " + symbol;
    }

    /** The coin a player named, trc or eta in any case; null for any other word. */
    @Nullable
    public static Coin named(final String typed) {
        final String word = typed.trim().toLowerCase(Locale.ROOT);
        for (final Coin coin : values()) {
            if (coin.serializedName.equals(word)) {
                return coin;
            }
        }
        return null;
    }

    /** The coin whose addresses {@code address} is written as, or null when it is neither's. */
    @Nullable
    public static Coin of(final String address) {
        for (final Coin coin : values()) {
            if (coin.valid(address)) {
                return coin;
            }
        }
        return null;
    }
}
