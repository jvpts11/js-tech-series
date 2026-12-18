/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
import org.jetbrains.annotations.ApiStatus;

/**
 * How network names are told apart: two names with one key are one name on the server, and the key is what a
 * network's own domain is made of (computers/docs/design/internet.md).
 */
@ApiStatus.Experimental
public final class NetworkNameKey {

    private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");
    private static final Pattern NOT_PLAIN = Pattern.compile("[^a-z0-9]+");

    private NetworkNameKey() {
    }

    /**
     * {@code name}'s key: lower case, its accents dropped, and every run of anything but letters and digits made one
     * hyphen, none at either end ("Mesa Works" and "mesa-works!" are both {@code mesa-works}). Empty when the name
     * has no letter or digit at all.
     */
    public static String of(final String name) {
        final String bare = ACCENTS.matcher(Normalizer.normalize(name, Normalizer.Form.NFD)).replaceAll("");
        final String joined = NOT_PLAIN.matcher(bare.toLowerCase(Locale.ROOT)).replaceAll("-");
        int from = 0;
        int to = joined.length();
        while (from < to && joined.charAt(from) == '-') {
            from++;
        }
        while (to > from && joined.charAt(to - 1) == '-') {
            to--;
        }
        return joined.substring(from, to);
    }
}
