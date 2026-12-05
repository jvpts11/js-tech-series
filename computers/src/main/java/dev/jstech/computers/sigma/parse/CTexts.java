/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.parse;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * The words the new Σ's reader puts in its messages: what Σ# has that Σ does not, and what to write instead. They
 * fill the holes of the compiler's sentences, which are read in the player's language.
 */
@TextHolder
final class CTexts {

    static final TextKey BRACES_FOR_A_VALUE = TextKey.of("jsc.sigma.c.braces_for_a_value",
            "values in braces for anything but an array");
    static final TextKey FIELD_BY_FIELD = TextKey.of("jsc.sigma.c.field_by_field",
            "give the fields their values one by one");
    static final TextKey NO_CLASSES = TextKey.of("jsc.sigma.c.no_classes",
            "Σ has functions and structs: write a function, and keep its data in a struct");
    static final TextKey NO_STRINGS = TextKey.of("jsc.sigma.c.no_strings",
            "text in Σ is an array of char, as char name[32]");
    static final TextKey NO_NEW = TextKey.of("jsc.sigma.c.no_new",
            "declare an array with its length, char name[32], or get memory from calloc");
    static final TextKey NO_USING = TextKey.of("jsc.sigma.c.no_using", "bring a library in with use, as use standard;");
    static final TextKey NO_LAMBDAS = TextKey.of("jsc.sigma.c.no_lambdas",
            "write a function and hand its name over, as irq_install(1, kbd_irq)");
    static final TextKey NO_FOREACH = TextKey.of("jsc.sigma.c.no_foreach", "count through it with for");
    static final TextKey NO_STACKALLOC = TextKey.of("jsc.sigma.c.no_stackalloc",
            "declare an array with its length, as int values[16]");
    static final TextKey NO_EXCEPTIONS = TextKey.of("jsc.sigma.c.no_exceptions",
            "a function says it failed with what it gives back, and last_error() says why");

    private CTexts() {
    }
}
