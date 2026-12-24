/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CodeTriesTest {

    private static final UUID STEVE = UUID.randomUUID();
    private static final UUID ALEX = UUID.randomUUID();
    private static final long NOW = 1_000L;

    private CodeTries tries;

    @BeforeEach
    void setUp() {
        this.tries = new CodeTries();
    }

    @Test
    void wrong_afterAFewMistakesMakesEachWaitTwiceTheLast() {
        for (int i = 0; i < CodeTries.MISTAKES; i++) {
            this.tries.wrong(STEVE, NOW);
        }
        assertEquals(0L, this.tries.waits(STEVE, NOW), "the first few are taken for mistakes");
        this.tries.wrong(STEVE, NOW);
        assertEquals(CodeTries.FIRST_WAIT, this.tries.waits(STEVE, NOW));
        this.tries.wrong(STEVE, NOW + CodeTries.FIRST_WAIT);
        assertEquals(2 * CodeTries.FIRST_WAIT, this.tries.waits(STEVE, NOW + CodeTries.FIRST_WAIT));
    }

    @Test
    void wrong_neverMakesAnybodyWaitLongerThanTheLongest() {
        for (int i = 0; i < 100; i++) {
            this.tries.wrong(STEVE, NOW);
        }
        assertEquals(CodeTries.LONGEST_WAIT, this.tries.waits(STEVE, NOW));
        assertEquals(0L, this.tries.waits(STEVE, NOW + CodeTries.LONGEST_WAIT));
    }

    @Test
    void wrong_makesOnlyWhoTriedWait() {
        for (int i = 0; i <= CodeTries.MISTAKES; i++) {
            this.tries.wrong(STEVE, NOW);
        }
        assertEquals(0L, this.tries.waits(ALEX, NOW));
    }

    @Test
    void wrong_isForgottenAfterALongWhile() {
        for (int i = 0; i < CodeTries.MISTAKES; i++) {
            this.tries.wrong(STEVE, NOW);
        }
        final long later = NOW + CodeTries.FORGOTTEN_AFTER + 1;
        this.tries.wrong(STEVE, later);
        assertEquals(0L, this.tries.waits(STEVE, later));
    }
}
