/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * The ids things are kept under in Knot: worked out from what they hold, so the same file, tree or commit has the same
 * id in every repository, and two repositories know what the other lacks by asking for ids alone.
 */
public final class KnotIds {

    /** How many letters an id has, half of SHA-1's: a world's repositories are far from where two would meet. */
    public static final int LENGTH = 20;

    private KnotIds() {
    }

    /** The id of a file that reads {@code content}. */
    public static String ofFile(final String content) {
        return of("file", content);
    }

    /** The id of something of {@code kind} that holds {@code content}. */
    static String of(final String kind, final String content) {
        try {
            final MessageDigest sha = MessageDigest.getInstance("SHA-1");
            sha.update((kind + " " + content.length() + "\n").getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(sha.digest(content.getBytes(StandardCharsets.UTF_8)))
                    .substring(0, LENGTH);
        } catch (final NoSuchAlgorithmException none) {
            throw new IllegalStateException("SHA-1 is missing from the Java runtime", none);
        }
    }
}
