/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
/**
 * A computer as another mod reaches it on the server: what it is, what is installed on it, its files, a line at its
 * prompt, and the messages a program's window sends it.
 *
 * <p>{@link Computers} finds one by its address, the same one a program's window is opened with, and hands back an
 * {@link IComputer}. Nothing of that is meant for the client: a window asks its computer through a payload registered
 * with {@link ComputerMessages}, which lets a message through only from a player who has that computer's screen open.
 *
 * <p>{@link OwnComputers} and {@link OwnDevices} declare the computers and the devices a mod brings of its own.
 */
@ApiStatus.Experimental
package dev.jstech.computers.api.machine;

import org.jetbrains.annotations.ApiStatus;
