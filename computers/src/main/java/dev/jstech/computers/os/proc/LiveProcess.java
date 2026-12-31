/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

/**
 * A process as a task manager or {@code top} shows it at this moment: its number and its parent's, what it is, whose
 * it is, and what it uses now.
 *
 * @param pid         its number
 * @param ppid        its parent's number, 0 for none
 * @param name        the name a task manager lists it by
 * @param image       the file it runs from
 * @param user        the account it runs as
 * @param description what it is
 * @param group       where Frames' Processes page groups it
 * @param cpuPermille its share of the machine's processors now, in thousandths
 * @param memKb       what it holds now, in kilobytes
 * @param diskKbps    what it reads and writes now, in kilobytes a second
 * @param netKbps     what it sends and receives now, in kilobits a second
 * @param gpuPermille its share of the graphics chip now, in thousandths
 * @param engine      the graphics engine it uses ({@code 3D}, {@code Compute}), empty for none
 * @param nice        its scheduling priority, as a Unix shows it
 * @param role        what ending it does
 */
public record LiveProcess(int pid, int ppid, String name, String image, String user, String description,
                          ProcessDef.Group group, int cpuPermille, long memKb, int diskKbps, int netKbps,
                          int gpuPermille, String engine, int nice, ProcessDef.Role role) {

    public LiveProcess {
        name = name == null ? "" : name;
        image = image == null ? "" : image;
        user = user == null ? "" : user;
        description = description == null ? "" : description;
        engine = engine == null ? "" : engine;
    }

    /**
     * The command the process goes by: the last part of the file it runs from, what a window's program is called in
     * its id, or its whole image when that is neither, as a kernel's thread and the daemon of one ssh session have.
     */
    public String command() {
        if (image.startsWith("/")) {
            return image.substring(image.lastIndexOf('/') + 1);
        }
        final int colon = image.indexOf(':');
        return colon > 0 && image.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") ? image.substring(colon + 1) : image;
    }

    /**
     * The same process with those thousandths of the machine's processors and of its graphics card, as when work past
     * what they can do is shared out.
     */
    public LiveProcess sharing(final int cpu, final int gpu) {
        return new LiveProcess(pid, ppid, name, image, user, description, group, cpu, memKb, diskKbps, netKbps, gpu,
                engine, nice, role);
    }

    /** The same process moving that much more on the disk, in kilobytes a second, and on the line, in kilobits. */
    public LiveProcess moving(final long disk, final long line) {
        return new LiveProcess(pid, ppid, name, image, user, description, group, cpuPermille, memKb,
                (int) Math.min(Integer.MAX_VALUE, diskKbps + disk), (int) Math.min(Integer.MAX_VALUE, netKbps + line),
                gpuPermille, engine, nice, role);
    }

    /** How much power it draws, as Frames' Power usage column says it, from its processor and graphics shares. */
    public PowerUse power() {
        return PowerUse.of(cpuPermille, gpuPermille);
    }

    /** Frames' Power usage, from Very low to Very high. */
    public enum PowerUse {
        VERY_LOW, LOW, MODERATE, HIGH, VERY_HIGH;

        /* Where each step begins, in thousandths of the busier of the processor and the graphics chip. */
        private static final int LOW_FROM = 10;
        private static final int MODERATE_FROM = 40;
        private static final int HIGH_FROM = 200;
        private static final int VERY_HIGH_FROM = 500;

        /** The step a process stands at, by its processor and graphics shares. */
        public static PowerUse of(final int cpuPermille, final int gpuPermille) {
            final int busiest = Math.max(cpuPermille, gpuPermille);
            if (busiest >= VERY_HIGH_FROM) {
                return VERY_HIGH;
            }
            if (busiest >= HIGH_FROM) {
                return HIGH;
            }
            if (busiest >= MODERATE_FROM) {
                return MODERATE;
            }
            return busiest >= LOW_FROM ? LOW : VERY_LOW;
        }
    }
}
