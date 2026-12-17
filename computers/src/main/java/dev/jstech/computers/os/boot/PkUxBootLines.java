/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * What a PK-UX machine reads out on its way up and on its way down (computers/docs/design/operating-systems.md).
 *
 * <p>The Itanic's boot loader names itself and loads the kernel; the kernel names the release, the memory and the
 * processor; then {@code /sbin/rc} lists every step of the start-up with its {@code OK} at the end of a dotted line,
 * the way PK-UX always did, and the console asks for a login. Its way down is the same list, run backwards.
 */
final class PkUxBootLines {

    /* The width a start-up step is padded to with dots before its OK, as rc prints it. */
    private static final int STEP_WIDTH = 41;

    private PkUxBootLines() {
    }

    /** What the boot loader and the kernel print as it comes up. */
    static List<String> kernel(final IOsHost machine, final OsDef system) {
        final Era era = machine.installedEra() != null ? machine.installedEra() : HardwareEra.LEGACY;
        final String release = KernelNames.release(Platform.PK_UX, system.id().getPath());
        final List<String> out = new ArrayList<>();
        out.add("Loading.: PK-UX Primary Boot: 0/0/1/0.0x0.0x0");
        out.add("Starting: PK-UX Primary Boot");
        out.add(Branding.systemCopyright(system.displayName(), era) + "  All rights reserved");
        out.add("PK-UX Boot Loader for IPF  --  Revision 2.035");
        out.add("Booting kernel...");
        out.add("PK-UX " + release + " (" + system.displayName() + ") 64-bit");
        out.add("Physical: " + machine.ramTotalMb() * 1_024L + " Kbytes, lockable: "
                + machine.ramTotalMb() * 1_024L * 80 / 100 + " Kbytes");
        out.add("cpu0: " + BootLines.cpuName(machine));
        out.add("Boot device's PK-UX HW path is: 0/0/1/0.0x0.0x0");
        out.add("System Console is on the Built-In Serial Interface");
        return out;
    }

    /** The boot loader and the kernel, then rc's list of steps, each with its OK. */
    static BootSequence up(final IOsHost machine, final OsDef system) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        for (final String line : kernel(machine, system)) {
            out.line(Text.literal(line));
        }
        out.line(Text.literal("        PK-UX Start-up in progress"));
        out.line(Text.literal("        __________________________"));
        final List<String> steps = new ArrayList<>(List.of("Mount file systems", "Configure system crash dumps",
                "Start syslog daemon"));
        if (machine.networkAttached()) {
            steps.add("Start network");
        }
        if (!BootLines.desktopOf(machine).isEmpty()) {
            steps.add("Start CDE login server");
        }
        for (final String step : steps) {
            out.line(Text.literal("        " + step(step)));
        }
        out.line(Text.literal("The system is ready."));
        out.line(Text.EMPTY);
        out.line(Text.literal("GenericSysName [" + Installers.hostName(machine) + "]"));
        out.line(Text.literal("Console Login:"));
        return out.build();
    }

    /**
     * The machine stopping: the steps run backwards, each with its OK, and the firmware's last word.
     *
     * @param restarting the machine is coming straight back up
     */
    static BootSequence down(final boolean restarting) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        out.line(Text.literal("        Shutdown in progress"));
        out.line(Text.literal("        ____________________"));
        for (final String step : List.of("Stop CDE login server", "Stop network", "Stop syslog daemon",
                "Unmount file systems")) {
            out.line(Text.literal("        " + step(step)));
        }
        out.line(Text.literal("Transition to run-level " + (restarting ? 6 : 0) + " is complete."));
        out.line(Text.literal(restarting ? "Rebooting..." : "System has halted"));
        if (!restarting) {
            out.line(Text.literal("OK to turn off power or reset system"));
        }
        return out.build();
    }

    /* One step of rc's list, its name padded with dots up to its OK. */
    private static String step(final String name) {
        return name + " " + ".".repeat(Math.max(3, STEP_WIDTH - name.length())) + " OK";
    }
}
