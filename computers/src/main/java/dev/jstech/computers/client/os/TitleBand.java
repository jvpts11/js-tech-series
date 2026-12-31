/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * A window's title bar as its program sees it, for one that keeps its tabs or its toolbar there: where the bar is, the
 * room between the desktop's own buttons at either end, and where the program's content begins under it.
 *
 * @param x        the bar's left end, on the desktop
 * @param y        its top
 * @param width    how wide it is, the desktop's buttons included
 * @param height   how tall it is
 * @param from     the first pixel across past the desktop's buttons at the left
 * @param end      the pixel across where its buttons at the right begin
 * @param contentX the left edge of the program's content
 * @param contentY the top of it
 */
public record TitleBand(int x, int y, int width, int height, int from, int end, int contentX, int contentY) {
}
