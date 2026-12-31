/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import java.util.random.RandomGenerator;

/**
 * A Teracoin address and the key that spends from it. An address is written as a bitcoin's of the bech32 kind is:
 * {@code trc1q}, or {@code trc1z} for a wallet that signs with ML-DSA, and thirty letters of the bech32 alphabet,
 * which leaves out the letters easily taken for others. The key is longer and is never shown; whoever holds a wallet
 * file holding it may spend what the address has. Pure.
 */
public final class TeracoinAddress {

    /** What every address starts with, those of the ML-DSA wallets aside. */
    public static final String PREFIX = "trc1q";
    /** The letters of an address, its prefix included. */
    public static final int LENGTH = PREFIX.length() + 30;
    /** The letters of a key. */
    public static final int KEY_LENGTH = 52;

    /* The bech32 alphabet: no 1, b, i or o. */
    private static final String ALPHABET = "qpzry9x8gf2tvdw0s3jn54khce6mua7l";
    /* How many letters at an address's end check the others, and the numbers bech32 works them out with. */
    private static final int CHECK_LETTERS = 6;
    private static final int[] GENERATOR = {0x3B6A57B2, 0x26508E6D, 0x1EA119FA, 0x3D4233DD, 0x2A1462B3};

    private TeracoinAddress() {
    }

    /** A new address, drawn at random. */
    public static String create(final RandomGenerator random) {
        return create(PREFIX, random);
    }

    /**
     * A new address starting with {@code prefix}, as long as a Teracoin address, drawn at random but for its last
     * letters, which are worked out from the others.
     */
    public static String create(final String prefix, final RandomGenerator random) {
        final String body = prefix + letters(random, LENGTH - prefix.length() - CHECK_LETTERS);
        return body + checkOf(body);
    }

    /**
     * Whether the last letters of {@code address} are the ones its others work out to, which any one letter mistyped
     * breaks. An address made before they were worked out is a good one all the same, and only its chain can tell it.
     */
    public static boolean checks(final String address) {
        final int body = address.length() - CHECK_LETTERS;
        return body > 0 && address.substring(body).equals(checkOf(address.substring(0, body)));
    }

    /** Whether {@code text} is written as an address starting with {@code prefix} is. */
    public static boolean validWith(final String prefix, final String text) {
        if (text.length() != LENGTH || !text.startsWith(prefix)) {
            return false;
        }
        for (int i = prefix.length(); i < text.length(); i++) {
            if (ALPHABET.indexOf(text.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    /** A new key, drawn at random. */
    public static String key(final RandomGenerator random) {
        return letters(random, KEY_LENGTH);
    }

    /** Whether {@code text} is written as an address is, whether or not the chain knows it. */
    public static boolean valid(final String text) {
        return Coin.TRC.valid(text);
    }

    /** Whether {@code text} is written as a key is. */
    public static boolean validKey(final String text) {
        if (text.length() != KEY_LENGTH) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (ALPHABET.indexOf(text.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    /** {@code address} shortened as a list shows it, its first eight letters and its last four: trc1q8f3...7h4x. */
    public static String shortForm(final String address) {
        return address.length() <= 15 ? address
                : address.substring(0, 8) + "..." + address.substring(address.length() - 4);
    }

    /* The six letters bech32 ends {@code body} with: the remainder of its code over the letters before them. */
    private static String checkOf(final String body) {
        final int split = body.lastIndexOf('1');
        int sum = 1;
        for (int i = 0; i < split; i++) {
            sum = step(sum, body.charAt(i) >> 5);
        }
        sum = step(sum, 0);
        for (int i = 0; i < body.length(); i++) {
            if (i != split) {
                sum = step(sum, i < split ? body.charAt(i) & 31 : Math.max(0, ALPHABET.indexOf(body.charAt(i))));
            }
        }
        for (int i = 0; i < CHECK_LETTERS; i++) {
            sum = step(sum, 0);
        }
        sum ^= 1;
        final StringBuilder out = new StringBuilder(CHECK_LETTERS);
        for (int i = CHECK_LETTERS - 1; i >= 0; i--) {
            out.append(ALPHABET.charAt(sum >> 5 * i & 31));
        }
        return out.toString();
    }

    /* One letter more in bech32's remainder. */
    private static int step(final int sum, final int value) {
        final int top = sum >>> 25;
        int next = (sum & 0x1FFFFFF) << 5 ^ value;
        for (int i = 0; i < GENERATOR.length; i++) {
            if ((top >> i & 1) != 0) {
                next ^= GENERATOR[i];
            }
        }
        return next;
    }

    private static String letters(final RandomGenerator random, final int count) {
        final StringBuilder out = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            out.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return out.toString();
    }
}
