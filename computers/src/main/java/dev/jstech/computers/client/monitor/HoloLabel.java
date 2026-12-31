/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

/**
 * Words over a point of a hologram's volume.
 *
 * @param x      where they stand, in the volume's own units
 * @param y      how high
 * @param z      how deep
 * @param text   what they say
 * @param colour in what colour, alpha included
 * @param rank   how much it matters that they are read, 0 the most, when there is no room for all
 */
record HoloLabel(double x, double y, double z, String text, int colour, int rank) {
}
