/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.teracoin.TeracoinAddress;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a crypto wallet keeps that spends what is in it: its keys, and the mark of its PIN. A wallet is a file of text
 * as any other, so whoever hands on what a file holds or what a command printed (to another player, to somebody far
 * from this world) hides them first, wherever in the text they stand and whatever the file is called.
 */
@ApiStatus.Experimental
public final class WalletSecrets {

    /** What stands where a key stood. */
    public static final String HIDDEN = "(hidden)";
    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9]+");
    private static final Pattern PIN = Pattern.compile("(?m)^(\\s*pin=)\\S+");

    private WalletSecrets() {
    }

    /** {@code text} with every key and PIN in it hidden; the same text when it holds none. */
    public static String hidden(final String text) {
        final Matcher words = WORD.matcher(text);
        final StringBuilder out = new StringBuilder(text.length());
        boolean found = false;
        while (words.find()) {
            if (TeracoinAddress.validKey(words.group())) {
                found = true;
                words.appendReplacement(out, HIDDEN);
            }
        }
        words.appendTail(out);
        // A PIN's mark is told from any other word only by the wallet it stands in.
        return found ? PIN.matcher(out).replaceAll("$1" + HIDDEN) : text;
    }
}
