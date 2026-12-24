/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * The writes a terminal editor sent the machine and has not heard of yet, and a leave asked for while one was on its
 * way.
 *
 * <p>The machine may refuse a write (a full disk, a file nobody may write, a medium taken out), so an editor that left
 * as it sent one would take the only copy of the text with it. A leave asked for meanwhile is held until the answer:
 * the editor goes once the text is on the disk, and stays when it is not.
 */
final class WriteWait {

    private int writing;
    private boolean leaving;

    /** A write went out to the machine. */
    void sent() {
        this.writing++;
    }

    /**
     * Asks to leave: true when the editor may go at once, false when it is held for the machine's answer. Asked again
     * while it is held it goes, since a machine that is gone never answers and nobody is to be kept at its editor.
     */
    boolean leave() {
        if (this.writing == 0 || this.leaving) {
            this.leaving = false;
            return true;
        }
        this.leaving = true;
        return false;
    }

    /**
     * The machine answered the oldest write: true when a leave was held for it and may go now, false when none was,
     * another write is still on its way, or this one was refused, which drops the leave.
     */
    boolean answered(final boolean ok) {
        this.writing = Math.max(0, this.writing - 1);
        if (!ok) {
            this.leaving = false;
            return false;
        }
        if (this.leaving && this.writing == 0) {
            this.leaving = false;
            return true;
        }
        return false;
    }
}
