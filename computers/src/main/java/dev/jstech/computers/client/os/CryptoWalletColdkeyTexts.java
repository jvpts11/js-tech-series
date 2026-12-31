/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The Crypto Wallet's words for a Vaultis Coldkey, and what the device's own screen says. */
@TextHolder
final class CryptoWalletColdkeyTexts {

    static final TextKey TITLE = TextKey.of("jsc.crypto_wallet.coldkey.title", "Sign on the Coldkey");
    static final TextKey CONFIRM = TextKey.of("jsc.crypto_wallet.coldkey.confirm", "Confirm on your Coldkey");
    static final TextKey NEVER_LEAVES = TextKey.of("jsc.crypto_wallet.coldkey.never_leaves",
            "Its key never leaves it. Check what its screen says, then press its right button to sign.");
    static final TextKey WAITING = TextKey.of("jsc.crypto_wallet.coldkey.waiting", "Waiting for the Coldkey");
    static final TextKey CLOSE = TextKey.of("jsc.crypto_wallet.coldkey.close", "Close");
    static final TextKey HINT = TextKey.of("jsc.crypto_wallet.coldkey.hint", "Left: reject. Right: sign.");
    static final TextKey SEND_LINE = TextKey.of("jsc.crypto_wallet.coldkey.send_line", "Send %s TRC");
    static final TextKey TO_LINE = TextKey.of("jsc.crypto_wallet.coldkey.to_line", "to %s");
    static final TextKey BUTTONS = TextKey.of("jsc.crypto_wallet.coldkey.buttons", "L: no   R: yes");
    static final TextKey SIGNED = TextKey.of("jsc.crypto_wallet.coldkey.signed", "Signed.");
    static final TextKey UNPLUG = TextKey.of("jsc.crypto_wallet.coldkey.unplug", "Unplug me when done.");
    static final TextKey NOTE_SIGN = TextKey.of("jsc.crypto_wallet.note.sign_on_coldkey",
            "Sign it on the Coldkey: press its right button.");
    static final TextKey NOTE_REJECTED = TextKey.of("jsc.crypto_wallet.note.rejected",
            "Rejected on the Coldkey: nothing was sent.");
    static final TextKey NOTE_NO_PRINTS = TextKey.of("jsc.crypto_wallet.note.coldkey_no_prints",
            "A Coldkey signs payments and does not pay for prints: pick another wallet.");
    static final TextKey IN_PORT = TextKey.of("jsc.crypto_wallet.coldkey.in_port", "the Vaultis Coldkey in %s");

    private CryptoWalletColdkeyTexts() {
    }
}
