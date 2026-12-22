/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/** How a wallet's key stands against a quantum computer (computers/docs/design/teracoin.md). */
public enum WalletKey implements IStableId {
    /** Its public key is not on the chain, as the wallet never signed anything: there is nothing to start from. */
    HIDDEN(0),
    /** Its public key is on the chain, and a processor of enough logical qubits finds its key from it. */
    EXPOSED(1),
    /** It signs with ML-DSA, which no quantum computer forges. */
    QUANTUM_SAFE(2);

    private static final StableIds<WalletKey> IDS = StableIds.of(WalletKey.class);

    private final int id;

    WalletKey(final int id) {
        this.id = id;
    }

    /** How the key of {@code address} stands on {@code chain}. */
    public static WalletKey of(final TeracoinChain chain, final String address) {
        return chain.coin().quantumSafe(address) ? QUANTUM_SAFE : chain.exposed(address) ? EXPOSED : HIDDEN;
    }

    /** The one whose id is {@code id}; hidden for a number none has. */
    public static WalletKey byId(final int id) {
        return IDS.byId(id, HIDDEN);
    }

    @Override
    public int id() {
        return id;
    }
}
