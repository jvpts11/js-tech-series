/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import dev.jstech.computers.api.machine.IComputer;
import org.jetbrains.annotations.ApiStatus;

/**
 * A language model loaded in a machine's memory, as it was when asked.
 *
 * @param model    which model it is
 * @param computer the machine it is loaded on
 * @param window   the context window it was loaded with, in tokens
 * @param tokens   the tokens a tick the machine gives it, its heat and what of it sits in system memory counted
 * @param free     what of those no conversation holds now
 */
@ApiStatus.Experimental
public record LoadedLanguageModel(LanguageModelDef model, IComputer computer, long window, long tokens, long free) {

    /** How many conversations more it can carry at once now. */
    public int roomFor() {
        return (int) Math.min(Integer.MAX_VALUE, free / model.tokens());
    }
}
