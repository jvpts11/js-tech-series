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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class CoinTest {

    @Test
    void create_writesEachCoinsOwnStart() {
        final String eta = Coin.ETA.create(new Random(1));

        assertTrue(eta.startsWith("eta1q"));
        assertTrue(Coin.ETA.valid(eta));
        assertFalse(Coin.TRC.valid(eta));
        assertFalse(TeracoinAddress.valid(eta));
        assertEquals(TeracoinAddress.LENGTH, eta.length());
    }

    @Test
    void of_tellsTheCoinOfAnAddress() {
        assertEquals(Coin.TRC, Coin.of(Coin.TRC.create(new Random(2))));
        assertEquals(Coin.ETA, Coin.of(Coin.ETA.create(new Random(3))));
        assertNull(Coin.of("hello"));
    }

    @Test
    void named_readsTheWordAPlayerTypes() {
        assertEquals(Coin.ETA, Coin.named(" ETA "));
        assertEquals(Coin.TRC, Coin.named("trc"));
        assertNull(Coin.named("btc"));
    }

    @Test
    void chain_ofEtheraSendsOnlyToEtheraAddresses() {
        final TeracoinChain chain = new TeracoinChain(Coin.ETA, TeracoinRules.DEFAULT);
        final TeracoinChain.Keys keys = chain.createWallet(new Random(4));

        assertTrue(keys.address().startsWith("eta1q"));
        assertEquals(TeracoinChain.SendResult.BAD_ADDRESS, chain.send(keys.address(), keys.key(),
                TeracoinAddress.create(new Random(5)), 1L, "", 0L, 0L));
    }
}
