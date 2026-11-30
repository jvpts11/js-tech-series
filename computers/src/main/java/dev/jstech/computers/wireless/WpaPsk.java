/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * The pre-shared key WPA makes of a passphrase and a network's name, as wpa_passphrase prints it and wpa_supplicant
 * reads it back from its configuration (computers/docs/design/wireless.md): PBKDF2 with HMAC-SHA1, the name as the
 * salt, 4096 rounds, 256 bits, written as 64 hexadecimal digits.
 */
public final class WpaPsk {

    private static final int ROUNDS = 4096;
    private static final int BITS = 256;

    private WpaPsk() {
    }

    /** The key {@code passphrase} makes for the network called {@code ssid}. */
    public static String of(final String passphrase, final String ssid) {
        try {
            final PBEKeySpec spec = new PBEKeySpec(passphrase.toCharArray(), ssid.getBytes(StandardCharsets.UTF_8),
                    ROUNDS, BITS);
            final byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
            return HexFormat.of().formatHex(key);
        } catch (final GeneralSecurityException e) {
            throw new IllegalStateException("every Java runtime carries PBKDF2WithHmacSHA1", e);
        }
    }

    /** Whether {@code key}, 64 hexadecimal digits, is the one {@code passphrase} makes for {@code ssid}. */
    public static boolean matches(final String key, final String passphrase, final String ssid) {
        return key.equalsIgnoreCase(of(passphrase, ssid));
    }
}
