/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.framer;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import java.util.ArrayList;
import java.util.List;

/**
 * What Framer runs on a machine: the programs every Frames comes with, which it answers with its own, and the Frames
 * programs installed on that machine. A program sold on its own has to be installed first, as on a Frames, and with
 * Framer there its setup runs on Linux too.
 */
public final class Framer {

    /** Framer's own id. */
    public static final String ID = JsComputers.MODID + ":framer";

    private Framer() {
    }

    /** Whether {@code machine} has Framer. */
    public static boolean on(final IOsHost machine) {
        return machine.console() != null && machine.console().isInstalled(ID);
    }

    /**
     * Whether {@code machine} takes {@code program}'s setup through Framer: a window program made for Frames, on a
     * machine that has Framer and a system the program was not made for.
     */
    public static boolean takes(final IOsHost machine, final ProgramSpec program) {
        return windowed(program) && machine.installedOs() != null
                && !program.platforms().contains(machine.installedOs().platform()) && on(machine);
    }

    /** The programs Framer runs on {@code machine}, by id. */
    public static List<String> runsOn(final IOsHost machine) {
        final List<String> out = new ArrayList<>();
        if (!on(machine)) {
            return out;
        }
        for (final ProgramSpec program : OsRegistry.programs()) {
            if (windowed(program) && (program.preinstalled()
                    || machine.console().isInstalled(program.id().toString()))) {
                out.add(program.id().toString());
            }
        }
        return out;
    }

    private static boolean windowed(final ProgramSpec program) {
        return program.kind() == ProgramKind.APP && program.platforms().contains(Platform.FRAMES);
    }
}
