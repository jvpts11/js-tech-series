/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */

/**
 * The 3D view a program puts in its window, and what it draws: one component for every program with a view in 3D, so
 * each draws, turns and picks the same way.
 *
 * <p>A program fills a {@link ViewportScene}: cells of blocks, each shown as it is or as a ghost, a missing or wrong
 * block, a place to clear or an unknown one ({@link CellLook}); boxes standing for machines or parts, moved by their
 * group's offset when drawn out of their seats; lines, labels, pulses and the floor. It puts a {@link Viewport3D} in
 * its window on that scene, gives it a {@link ViewportLook} (textured, flat, wireframe or hologram, with its colours
 * and helpers) and the layers to show, and gives the presses it wants to an {@link IViewportTool}, which is told the
 * cell under the pointer. The view draws into a surface of its own on the graphics card, again only when something
 * changed, so it draws the same on the screen and on a monitor in the world. {@link ScenePaint} paints the same scene
 * straight into the world, as a block entity's renderer does, and {@link ViewportTexts} has the words of the view's
 * helpers.
 *
 * <p>The camera, the picking and the layers are plain Java in {@code dev.jstech.core.gui.viewport}, checked by unit
 * tests. An example that compiles is J's Computers' AutodeckCAD
 * ({@code computers/src/main/java/dev/jstech/computers/client/os/AutodeckApp.java}).
 */
package dev.jstech.core.client.gui.viewport;
