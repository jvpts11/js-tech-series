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

/** The words of the Crypto Wallet's Pay window, which a website opens to be paid. */
@TextHolder
final class CryptoWalletPayTexts {

    static final TextKey TITLE = TextKey.of("jsc.crypto_wallet.pay.title", "Pay");
    static final TextKey ASKS = TextKey.of("jsc.crypto_wallet.pay.asks", "OpenSouk asks you to pay");
    static final TextKey CERTIFICATE = TextKey.of("jsc.crypto_wallet.pay.certificate", "%s (certificate: %s)");
    static final TextKey NO_CERTIFICATE = TextKey.of("jsc.crypto_wallet.pay.no_certificate",
            "%s (no certificate vouches for this name)");
    static final TextKey FOR = TextKey.of("jsc.crypto_wallet.pay.for", "For");
    static final TextKey FOR_LINE = TextKey.of("jsc.crypto_wallet.pay.for_line", "%s, from %s (%s)");
    static final TextKey FOR_ALONE = TextKey.of("jsc.crypto_wallet.pay.for_alone", "%s, from %s");
    static final TextKey AMOUNT = TextKey.of("jsc.crypto_wallet.pay.amount", "Amount");
    static final TextKey TRC = TextKey.of("jsc.crypto_wallet.pay.trc", "%s TRC");
    static final TextKey FROM = TextKey.of("jsc.crypto_wallet.pay.from", "From");
    static final TextKey FROM_LINE = TextKey.of("jsc.crypto_wallet.pay.from_line", "%s, %s TRC -> %s TRC");
    static final TextKey FROM_COLDKEY = TextKey.of("jsc.crypto_wallet.pay.from_coldkey",
            "%s, the Vaultis Coldkey in USB %s");
    static final TextKey FEE = TextKey.of("jsc.crypto_wallet.pay.fee", "Network fee");
    static final TextKey FEE_NONE = TextKey.of("jsc.crypto_wallet.pay.fee_none", "none: Teracoin has no fee");
    static final TextKey TO = TextKey.of("jsc.crypto_wallet.pay.to", "To");
    static final TextKey TO_LINE = TextKey.of("jsc.crypto_wallet.pay.to_line", "OpenSouk escrow, %s");
    static final TextKey HELD = TextKey.of("jsc.crypto_wallet.pay.held", "Held");
    static final TextKey HELD_ITEMS = TextKey.of("jsc.crypto_wallet.pay.held_items", "until the items reach you");
    static final TextKey HELD_NONE = TextKey.of("jsc.crypto_wallet.pay.held_none",
            "not held: the file is yours at once");
    static final TextKey HELD_CONFIRM = TextKey.of("jsc.crypto_wallet.pay.held_confirm",
            "until you confirm, or three days pass");
    static final TextKey REFUND = TextKey.of("jsc.crypto_wallet.pay.refund", "Refund");
    static final TextKey REFUND_LINE = TextKey.of("jsc.crypto_wallet.pay.refund_line", "back to %s, if any");
    static final TextKey CONFIRM_PIN = TextKey.of("jsc.crypto_wallet.pay.confirm_pin",
            "Confirm with your wallet's PIN");
    static final TextKey CHOOSE_PIN = TextKey.of("jsc.crypto_wallet.pay.choose_pin",
            "Choose a PIN: every payment will ask for it");
    static final TextKey PAY = TextKey.of("jsc.crypto_wallet.pay.pay", "Pay %s TRC");
    static final TextKey REJECT = TextKey.of("jsc.crypto_wallet.pay.reject", "Reject");
    static final TextKey COLDKEY_STEPS = TextKey.of("jsc.crypto_wallet.pay.coldkey_steps",
            "Its key never leaves it. Check what its screen says, then press its right button.");
    static final TextKey MOVE_SALE = TextKey.of("jsc.crypto_wallet.move.souk_sale", "OpenSouk order %s sold, from %s");
    static final TextKey MOVE_FEE = TextKey.of("jsc.crypto_wallet.move.souk_fee",
            "Your site's fee on OpenSouk order %s, from %s");
    static final TextKey MOVE_REFUND = TextKey.of("jsc.crypto_wallet.move.souk_refund",
            "OpenSouk order %s refunded, from %s");
    static final TextKey NOTE_PAID = TextKey.of("jsc.crypto_wallet.note.paid",
            "Paid: the site holds it until it is delivered.");
    static final TextKey NOTE_WRONG_PIN = TextKey.of("jsc.crypto_wallet.note.wrong_pin",
            "That is not this wallet's PIN.");
    static final TextKey NOTE_PAY_GONE = TextKey.of("jsc.crypto_wallet.note.pay_gone",
            "The payment is gone: it waited too long, or what it was for was sold.");
    static final TextKey NOTE_NO_PIN = TextKey.of("jsc.crypto_wallet.note.no_pin",
            "A PIN has four letters or digits at least.");

    private CryptoWalletPayTexts() {
    }
}
