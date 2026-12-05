/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import dev.jstech.computers.vm.program.InputSent;
import org.junit.jupiter.api.Test;

/** What a PC keyboard sends a kernel for what the player typed: a key's code going down, then going up. */
class KernelHooksTest {

    private static final int RELEASED = 0x80;
    private static final int SHIFT = 0x2A;

    @Test
    void codesOf_aLetterIsItsKeyDownAndUp() {
        assertArrayEquals(new int[] {0x1E, 0x1E | RELEASED}, KernelHooks.codesOf(typed("a")));
        assertArrayEquals(new int[] {0x10, 0x10 | RELEASED}, KernelHooks.codesOf(typed("q")));
        assertArrayEquals(new int[] {0x02, 0x02 | RELEASED}, KernelHooks.codesOf(typed("1")));
        assertArrayEquals(new int[] {0x39, 0x39 | RELEASED}, KernelHooks.codesOf(typed(" ")));
    }

    @Test
    void codesOf_aCapitalIsTheLetterWithShiftHeldAroundIt() {
        assertArrayEquals(new int[] {SHIFT, 0x1E, 0x1E | RELEASED, SHIFT | RELEASED},
                KernelHooks.codesOf(typed("A")));
        assertArrayEquals(new int[] {SHIFT, 0x02, 0x02 | RELEASED, SHIFT | RELEASED},
                KernelHooks.codesOf(typed("!")));
    }

    @Test
    void codesOf_enterBackspaceTabAndEscapeAreTheirOwnKeys() {
        assertArrayEquals(new int[] {0x1C, 0x1C | RELEASED}, KernelHooks.codesOf(pressed(257)));
        assertArrayEquals(new int[] {0x0E, 0x0E | RELEASED}, KernelHooks.codesOf(pressed(259)));
        assertArrayEquals(new int[] {0x0F, 0x0F | RELEASED}, KernelHooks.codesOf(pressed(258)));
        assertArrayEquals(new int[] {0x01, 0x01 | RELEASED}, KernelHooks.codesOf(pressed(256)));
    }

    /** What a PC's keyboard has no key for sends nothing, and so does what is not a key at all. */
    @Test
    void codesOf_whatNoKeySendsIsNothing() {
        assertArrayEquals(new int[0], KernelHooks.codesOf(typed("Σ")));
        assertArrayEquals(new int[0], KernelHooks.codesOf(typed("ab")));
        assertArrayEquals(new int[0], KernelHooks.codesOf(pressed(290)));
        assertArrayEquals(new int[0], KernelHooks.codesOf(new InputSent(InputSent.CLICK, 0, "", 4, 4, 0)));
    }

    private static InputSent typed(final String character) {
        return new InputSent(InputSent.CHAR, 0, character, 0, 0, 0);
    }

    private static InputSent pressed(final int key) {
        return new InputSent(InputSent.KEY, key, "", 0, 0, 0);
    }
}
