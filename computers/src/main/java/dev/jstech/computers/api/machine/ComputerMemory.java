/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

/**
 * What a computer has of memory and how much of it is free now, in megabytes.
 *
 * @param totalMb      the memory its modules add up to
 * @param freeMb       what of it nothing holds
 * @param videoTotalMb the video memory its graphics cards add up to, with what the processor's own graphics share
 * @param videoFreeMb  what of that nothing holds
 */
public record ComputerMemory(int totalMb, int freeMb, int videoTotalMb, int videoFreeMb) {
}
