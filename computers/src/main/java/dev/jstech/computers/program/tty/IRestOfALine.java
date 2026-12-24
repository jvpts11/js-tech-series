/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.tty;

/**
 * A tool that is several commands of one line, run one after another in front of the same terminal.
 *
 * <p>A tool is found again after a load by typing its line once more, which is right while the machine is as it was
 * when the line was typed. With several commands on a line it no longer is once the first of them has ended: typed
 * whole again, the line would do the first one twice. So this says what of the line is still to be done, and since
 * when, and that is what is written down instead.
 */
public interface IRestOfALine {

    /** The line as it is still to be run: the command in front, and whatever comes after it. */
    String lineLeft();

    /** The tick the command in front was started on. */
    long frontSince();
}
