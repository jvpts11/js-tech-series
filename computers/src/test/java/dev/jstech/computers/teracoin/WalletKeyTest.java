/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class WalletKeyTest {

    private TeracoinChain chain;
    private TeracoinChain.Keys alice;
    private TeracoinChain.Keys bob;

    @BeforeEach
    void setUp() {
        chain = new TeracoinChain();
        alice = chain.createWallet(new Random(1));
        bob = chain.createWallet(new Random(2), true);
        chain.restore(holding(Map.of(alice.address(), Trc.of(50), bob.address(), Trc.of(50)), List.of()));
    }

    @Test
    void createWallet_startsAnMlDsaAddressItsOwnWay() {
        assertTrue(alice.address().startsWith("trc1q"));
        assertTrue(bob.address().startsWith("trc1z"));
        assertTrue(TeracoinAddress.valid(alice.address()) && TeracoinAddress.valid(bob.address()));
        assertEquals(Coin.TRC, Coin.of(bob.address()));
        assertEquals(Coin.ETA, Coin.of(new TeracoinChain(Coin.ETA, TeracoinRules.DEFAULT)
                .createWallet(new Random(3), true).address()));
    }

    @Test
    void send_showsTheSendersKeyAndNotTheReceivers() {
        assertEquals(WalletKey.HIDDEN, WalletKey.of(chain, alice.address()));

        chain.send(alice.address(), alice.key(), bob.address(), Trc.of(1), "", 0L, 0L);

        assertEquals(WalletKey.EXPOSED, WalletKey.of(chain, alice.address()));
        assertFalse(chain.exposed(bob.address()));
    }

    @Test
    void send_refusedShowsNothing() {
        chain.send(alice.address(), alice.key(), bob.address(), Trc.of(1_000), "", 0L, 0L);
        chain.send(alice.address(), bob.key(), bob.address(), Trc.of(1), "", 0L, 0L);

        assertFalse(chain.exposed(alice.address()));
    }

    @Test
    void cracked_findsTheKeyOnlyOnceItIsShown() {
        assertEquals("", chain.cracked(alice.address()));

        chain.pay(alice.address(), alice.key(), Trc.of(1), "minecraft:emerald", 0L, 0L);

        assertTrue(chain.crackable(alice.address()));
        assertEquals(alice.key(), chain.cracked(alice.address()));
        assertTrue(chain.owns(alice.address(), chain.cracked(alice.address())));
    }

    @Test
    void cracked_neverFindsAnMlDsaKey() {
        chain.send(bob.address(), bob.key(), alice.address(), Trc.of(1), "", 0L, 0L);

        assertTrue(chain.exposed(bob.address()));
        assertEquals(WalletKey.QUANTUM_SAFE, WalletKey.of(chain, bob.address()));
        assertFalse(chain.crackable(bob.address()));
        assertEquals("", chain.cracked(bob.address()));
    }

    @Test
    void restore_readsWhoeverTheLedgerSawSendAsExposed() {
        final LedgerEntry sent = new LedgerEntry(1L, LedgerEntry.Kind.SEND, alice.address(), bob.address(), 5L, "", 0,
                0L, 0L, LedgerEntry.PENDING);

        chain.restore(holding(Map.of(), List.of(sent)));

        assertTrue(chain.exposed(alice.address()));
        assertFalse(chain.exposed(bob.address()));
    }

    private TeracoinChain.Saved holding(final Map<String, Long> balances, final List<LedgerEntry> ledger) {
        return new TeracoinChain.Saved(0, TeracoinRules.START_DIFFICULTY, -1L, 0, 0L, 0L, 2L, balances,
                Map.of(alice.address(), alice.key(), bob.address(), bob.key()), ledger, List.of());
    }
}
