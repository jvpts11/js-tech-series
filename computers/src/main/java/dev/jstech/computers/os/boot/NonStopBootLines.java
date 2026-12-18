/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What a Pakard NS16200 reads out as NonStop OS comes up and goes down (computers/docs/design/servers-and-racks.md).
 *
 * <p>The system names the node and the release, loads each of its processors, says whether its pair runs in step
 * with it, and starts its system processes as process pairs, each with its primary here and its backup in the
 * partner; then it says either processor can fail, and stands at TACL.
 */
final class NonStopBootLines {

    /* The width a process's name is padded to before what became of it. */
    private static final int NAME_WIDTH = 14;
    private static final double MB_A_GB = 1_024.0;

    private NonStopBootLines() {
    }

    /** The node's name and the release, and each processor loaded. */
    static List<String> kernel(final IOsHost machine, final OsDef system) {
        final List<String> out = new ArrayList<>();
        final NeverstopFacts facts = machine.neverstop().orElse(null);
        out.add("Pakard NS16200  node " + node(machine) + (facts == null ? "" : "  rack unit " + facts.selfU()));
        out.add(system.displayName());
        out.add("");
        final ComputerBuild build = machine.currentBuild();
        final int processors = build == null ? 0 : build.cpus().size();
        final String memory = String.format(Locale.ROOT, "%.0f GB", machine.ramTotalMb() / MB_A_GB);
        for (int cpu = 0; cpu < Math.max(1, processors); cpu++) {
            out.add(pad("Processor " + cpu) + "loaded   " + BootLines.cpuName(machine) + ", " + memory);
        }
        return out;
    }

    /** The node and its processors, the pair, the system processes as pairs, and TACL. */
    static BootSequence up(final IOsHost machine, final OsDef system) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        for (final String line : kernel(machine, system)) {
            out.line(Text.literal(line));
        }
        final NeverstopFacts facts = machine.neverstop().orElse(null);
        final boolean paired = facts != null && facts.partnerU() > 0;
        if (paired) {
            out.line(Text.literal(pad("Pair") + "in step  with the NS16200 at " + facts.partnerU() + "U"));
        } else {
            out.line(Text.literal(pad("Pair") + "none     no second NS16200 in this rack"));
        }
        out.line(Text.EMPTY);
        out.line(Text.literal(pad("$SYSTEM") + "mirrored (primary and backup disk up)"));
        if (machine.networkAttached()) {
            out.line(Text.literal(pad("$ZTCP0") + "started  " + (paired ? "as a process pair" : "alone")));
        }
        out.line(Text.EMPTY);
        out.line(Text.literal(paired ? "Startup complete. Either processor can fail; its partner goes on."
                : "Startup complete. With no partner, a failure stops this node."));
        out.line(Text.EMPTY);
        return out.build();
    }

    /** The node stopping: its processes stopped, then the processors. */
    static BootSequence down(final boolean restarting) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        out.line(Text.literal(pad("$ZTCP0") + "stopped"));
        out.line(Text.literal(pad("$SYSTEM") + "stopped"));
        out.line(Text.literal("Processors halted."));
        out.line(Text.literal(restarting ? "Reloading the node..." : "The node is down."));
        return out.build();
    }

    /* The node's name as NonStop writes it: a backslash and the machine's name in capitals. */
    private static String node(final IOsHost machine) {
        return "\\" + Installers.hostName(machine).toUpperCase(Locale.ROOT);
    }

    private static String pad(final String name) {
        return name.length() >= NAME_WIDTH ? name + " " : name + " ".repeat(NAME_WIDTH - name.length());
    }
}
