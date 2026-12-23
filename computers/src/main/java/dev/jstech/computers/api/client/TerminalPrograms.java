/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.AddonTerminalKeys;
import dev.jstech.computers.client.os.TtyEditors;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/** The programs that take a computer's terminal, registered from client setup. */
@ApiStatus.Experimental
public final class TerminalPrograms {

    private TerminalPrograms() {
    }

    /**
     * Says what draws the terminal handed over under {@code program}.
     *
     * @param program the id a command hands the terminal over to
     * @param opened  makes a fresh program each time one opens, since each keeps what it is showing
     */
    public static void register(final ResourceLocation program, final Supplier<? extends TerminalProgram> opened) {
        TtyEditors.register(program.toString(), () -> new AddonTerminalKeys(opened.get()));
    }
}
