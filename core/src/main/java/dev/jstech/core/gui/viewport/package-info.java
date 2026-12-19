/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */

/**
 * The plain mathematics of a 3D view in a window, with no game types, so a unit test can check it: the camera, how a
 * click reaches back into the scene, which cell it lands on, which heights are shown, and how a view is kept.
 *
 * <p>{@link Orbit3D} is the camera a modelling program has: it circles a point from a turn and a tilt, at a distance,
 * through a lens or straight on, and gives the view and projection matrices a renderer draws with. It turns by a drag,
 * pans, zooms, fits a box, takes the named views ({@link Orbit3D.Preset}) and turns a pixel back into a {@link Ray}.
 * {@link CellPicker} walks that ray cell by cell through a box until a cell holds something, or meets the floor, and
 * says which face it came in through ({@link CellHit}, {@link CellFace}), so a click knows where a block goes.
 * {@link LayerView} says which heights show whole, which as ghosts and which not at all (a drawing's "hide above",
 * a projector's ghosts below, a seismic slice). {@link ViewState} keeps a camera and its layers as one line of text a
 * window's state or a file holds, and {@link PathWalk} walks a path of points, as a pulse along a cable.
 *
 * <p>The view that draws with these is {@code dev.jstech.core.client.gui.viewport.Viewport3D}, a component a program
 * puts in its window; J's Computers' AutodeckCAD and the Network Manager's holographic volume use them.
 */
package dev.jstech.core.gui.viewport;
