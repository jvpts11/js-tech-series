/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

/**
 * One setting of a machine's configuration: the option as it is written out whole ({@code services.openssh.enable},
 * whichever braces it stood in), what it is given, and where.
 *
 * @param at    where the option's own name stands
 * @param given where what it is given stands
 */
public record NixSetting(String option, INixValue value, NixSpot at, NixSpot given) {
}
