/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Glimpse, PK-UX's per-process performance monitor at the prompt (computers/docs/design/operating-systems.md): the
 * processors, the disk, the memory and the swap as bars, then every process by its share of the processors, printed
 * once as this game's top does. gpm opens its window, GlancePlus.
 */
@TextHolder
final class GlanceCommands {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.glance.summary",
            "the machine's performance, process by process");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.glance.about",
            "Shows how busy the processors, the disk and the memory are, as bars, then every process with its number,"
                    + " its share of the processors, the memory it holds and its disk; gpm opens the same in a"
                    + " window.");
    private static final int BAR_W = 50;
    private static final int PERMILLE = 1_000;

    private GlanceCommands() {
    }

    /** The command. */
    static List<ICliCommand> all() {
        return List.of(new Glance());
    }

    /** glance: the screen, once. */
    static final class Glance implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.PK_UX);
        }

        @Override public String name() {
            return "glance";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final List<LiveProcess> all = new ArrayList<>(ctx.computer().liveProcesses());
            int cpu = 0;
            int disk = 0;
            for (final LiveProcess p : all) {
                cpu += p.cpuPermille();
                disk += p.diskKbps();
            }
            final ICliComputer.MemoryUse memory = ctx.computer().memory();
            final int mem = (int) (memory.usedMb() * PERMILLE / Math.max(1L, memory.totalMb()));
            ctx.out().line(String.format(Locale.ROOT, "Glimpse C.04.50   %s   PK-UX", ctx.computer().hostname()));
            ctx.out().line(bar("CPU  Util", Math.min(PERMILLE, cpu)));
            ctx.out().line(bar("Disk Util", Math.min(PERMILLE, disk / 20)));
            ctx.out().line(bar("Mem  Util", mem));
            ctx.out().line("");
            ctx.out().line("Process Name     PID   PRI  NI   CPU %   RSS     Disk KB/s");
            all.sort(Comparator.comparingInt(LiveProcess::cpuPermille).reversed());
            for (final LiveProcess p : all) {
                ctx.out().line(String.format(Locale.ROOT, "%-16s %5d %4d %3d %6.1f %6dK %8d",
                        ProcessToolCommands.command(p), p.pid(), 154 + p.nice(), 20 + p.nice(),
                        p.cpuPermille() / 10.0, p.memKb(), p.diskKbps()));
            }
        }

        private static String bar(final String label, final int permille) {
            final int filled = Math.min(BAR_W, permille * BAR_W / PERMILLE);
            return String.format(Locale.ROOT, "%s |%s%s| %3d%%", label, "=".repeat(filled), " ".repeat(BAR_W - filled),
                    permille / 10);
        }
    }
}
