/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.shell;

import dev.jstech.computers.api.machine.IComputer;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/** A command's line while it is being typed, for {@link IShellCommand#choices}: Tab was pressed at one of its words. */
@ApiStatus.Experimental
public interface IShellTyping {

    /** The words typed after the command's own and before the one being typed, each word in quotes counted as one. */
    List<String> before();

    /** What is typed so far of the word Tab was pressed at, or an empty one for a word not begun. */
    String typed();

    /** The computer the line is typed on. */
    IComputer computer();
}
