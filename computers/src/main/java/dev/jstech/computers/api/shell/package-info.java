/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
/**
 * The commands of a computer's prompt that other mods bring.
 *
 * <p>A mod writes an {@link IShellCommand} and registers it through {@code ComputersRegisterEvent.shellCommand}. It says
 * where the command exists, with a {@link CommandScope}: on which systems, on which machines, and with which package
 * installed. The prompt, the list of commands, the manual and what a word completes to all read that one answer, so a
 * computer never offers what it cannot do.
 */
@ApiStatus.Experimental
package dev.jstech.computers.api.shell;

import dev.jstech.computers.program.cli.CommandScope;
import org.jetbrains.annotations.ApiStatus;
