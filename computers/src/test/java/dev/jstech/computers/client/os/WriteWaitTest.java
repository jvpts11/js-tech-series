/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WriteWaitTest {

    @Test
    void leave_goesAtOnceWithNothingOnItsWay() {
        assertTrue(new WriteWait().leave());
    }

    @Test
    void leave_waitsForTheWriteAndGoesOnceItIsOnTheDisk() {
        final WriteWait wait = new WriteWait();
        wait.sent();
        assertFalse(wait.leave());
        assertTrue(wait.answered(true));
        assertTrue(wait.leave());
    }

    /** The disk was full: the editor stays with the text, and leaving is asked for afresh. */
    @Test
    void answered_withARefusalDropsTheLeave() {
        final WriteWait wait = new WriteWait();
        wait.sent();
        assertFalse(wait.leave());
        assertFalse(wait.answered(false));
        wait.sent();
        assertFalse(wait.answered(true));
    }

    @Test
    void answered_withNoLeaveAskedForGoesNowhere() {
        final WriteWait wait = new WriteWait();
        wait.sent();
        assertFalse(wait.answered(true));
    }

    @Test
    void answered_waitsForTheLastWriteOfSeveral() {
        final WriteWait wait = new WriteWait();
        wait.sent();
        wait.sent();
        assertFalse(wait.leave());
        assertFalse(wait.answered(true));
        assertTrue(wait.answered(true));
    }

    /** A machine that is gone never answers, so asking a second time leaves whatever became of the write. */
    @Test
    void leave_askedTwiceGoesWithoutTheAnswer() {
        final WriteWait wait = new WriteWait();
        wait.sent();
        assertFalse(wait.leave());
        assertTrue(wait.leave());
    }
}
