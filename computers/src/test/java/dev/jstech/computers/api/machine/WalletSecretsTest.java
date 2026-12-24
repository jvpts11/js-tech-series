/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class WalletSecretsTest {

    private static final String KEY = "qpzry9x8gf2tvdw0s3jn54khce6mua7lqpzry9x8gf2tvdw0s3jn";

    @Test
    void hidden_takesTheKeysAndThePinOutOfAWallet() {
        final String shown = WalletSecrets.hidden("Blockwright Crypto Wallet, Teracoin\naddress=trc1q8f3\nkey=" + KEY
                + "\neta_key=" + KEY + "\npin=9f86d081\n");
        assertFalse(shown.contains(KEY) || shown.contains("9f86d081"));
        assertTrue(shown.contains("address=trc1q8f3") && shown.contains("eta_key=" + WalletSecrets.HIDDEN));
    }

    @Test
    void hidden_findsAKeyWhereverItStands() {
        assertEquals("C:/w.txt:3: key=(hidden), my own", WalletSecrets.hidden("C:/w.txt:3: key=" + KEY + ", my own"));
    }

    @Test
    void hidden_leavesAnyOtherTextAsItIs() {
        final String text = "pin=1234\nkey=value\n" + "b".repeat(52);
        assertSame(text, WalletSecrets.hidden(text));
    }
}
