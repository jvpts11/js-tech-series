/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

/**
 * What a program weighs on its computer while it is open (computers/docs/design/programs.md): its share of one
 * processor core, the graphics chip's share it keeps busy and on which engine, the disk and the network it moves, and
 * the processor cores it asks of the machine before it installs. The memory it holds is its program's own figure.
 *
 * @param cpuPermille  thousandths of one core the program keeps busy while open
 * @param gpuPermille  thousandths of the graphics chip it keeps busy
 * @param engine       the chip's engine that work runs on: "3D", "Compute", or empty for none
 * @param vramMb       the video memory it holds beyond its window's
 * @param diskKbps     what it reads and writes on the disk, in kilobytes a second
 * @param netKbps      what it moves on the network, in kilobits a second
 * @param minCores     the processor cores, across every socket, the program asks before it installs
 */
public record Workload(int cpuPermille, int gpuPermille, String engine, int vramMb, int diskKbps, int netKbps,
                       int minCores) {

    /** A window that sits and waits for the player, as most do. */
    public static final Workload RESTING = new Workload(18, 0, "", 0, 0, 0, 1);
    /** A service in the background: a little of a core now and then. */
    public static final Workload BACKGROUND = new Workload(6, 0, "", 0, 0, 0, 1);

    public Workload {
        cpuPermille = Math.max(0, cpuPermille);
        gpuPermille = Math.max(0, Math.min(1_000, gpuPermille));
        vramMb = Math.max(0, vramMb);
        diskKbps = Math.max(0, diskKbps);
        netKbps = Math.max(0, netKbps);
        minCores = Math.max(1, minCores);
    }

    /** The same work, asking {@code cores} processor cores before it installs. */
    public Workload needingCores(final int cores) {
        return new Workload(cpuPermille, gpuPermille, engine, vramMb, diskKbps, netKbps, cores);
    }
}
