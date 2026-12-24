/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import dev.jstech.computers.os.ProgramKind;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every program's work on its computer, as data (computers/docs/design/programs.md): the programs that weigh more
 * than a window at rest by their id, and the rest by their kind. The limits bite as a real machine's do: work past
 * the processors' cores slows everything in step, so a busy machine opens programs later; the professional programs
 * ask more cores than one processor of their era has, which only a Workstation Computer's second socket gives, until
 * a later era's processors catch up with them.
 */
public final class Workloads {

    /** The process a Crafting Computer works a plan in, holding the plan's step tree. */
    public static final String CRAFT_PROCESS = "craftd";
    /** What each remote session on its screen takes of the computer reached: about 4% of a core. */
    public static final Workload REMOTE_SESSION = new Workload(40, 0, "", 0, 0, 0, 1);
    /* What the planner holds at least, and what each step of the plan adds, in kilobytes. */
    private static final int CRAFT_BASE_KB = 8 * 1_024;
    private static final int CRAFT_KB_PER_STEP = 256;
    /* The work the machine does for its devices, by process: a base share of one core and what each megabyte adds. */
    private static final Map<String, int[]> HOSTED = Map.of(
            CRAFT_PROCESS, new int[] {60, 6},
            "litho", new int[] {180, 2},
            "mould", new int[] {120, 2},
            // A running guest is its hypervisor's process on the host, busy with the guest's own work.
            "hpvmapp", new int[] {300, 0},
            "vntsd", new int[] {280, 0},
            "qemu-system-x86_64", new int[] {320, 0},
            "harborer-shim", new int[] {80, 0},
            "zsched", new int[] {40, 0});

    /* The programs that weigh more than a window at rest, by the path of their id. */
    private static final Map<String, Workload> BY_PROGRAM = Map.ofEntries(
            // Mask design and plan tuning ran on workstations: two processors in the eras of single cores.
            Map.entry("lithography", new Workload(240, 120, "3D", 64, 400, 0, 2)),
            Map.entry("nextgre_studio", new Workload(190, 0, "", 0, 300, 400, 2)),
            // Drafting in 3D was a workstation's work as well: two processors, the drawing turned on the graphics chip.
            Map.entry("autodeck", new Workload(260, 180, "3D", 64, 300, 0, 2)),
            Map.entry("pattern_studio", new Workload(60, 0, "", 0, 120, 0, 1)),
            Map.entry("virtual_studio", new Workload(110, 0, "", 0, 600, 0, 1)),
            Map.entry("virtual_studio_code", new Workload(70, 0, "", 0, 200, 0, 1)),
            Map.entry("prophet_console", new Workload(50, 0, "", 0, 0, 200, 1)),
            Map.entry("crafting_manager", new Workload(40, 0, "", 0, 200, 100, 1)),
            Map.entry("craft_planner", new Workload(90, 0, "", 0, 100, 0, 1)),
            Map.entry("cluster_manager", new Workload(45, 0, "", 0, 0, 600, 1)),
            Map.entry("network_manager", new Workload(35, 0, "", 0, 0, 300, 1)),
            Map.entry("media_player", new Workload(80, 180, "3D", 16, 700, 0, 1)),
            Map.entry("qtunes", new Workload(70, 0, "", 0, 500, 0, 1)),
            Map.entry("soundfoundry", new Workload(160, 0, "", 0, 900, 0, 1)),
            Map.entry("paint", new Workload(30, 60, "3D", 8, 0, 0, 1)),
            Map.entry("exposure", new Workload(150, 260, "3D", 48, 800, 0, 1)),
            Map.entry("ark", new Workload(260, 420, "3D", 96, 300, 0, 1)),
            Map.entry("kubiki", new Workload(120, 300, "3D", 32, 0, 0, 1)),
            Map.entry("snake", new Workload(40, 80, "3D", 4, 0, 0, 1)),
            Map.entry("minesweeper", new Workload(6, 0, "", 0, 0, 0, 1)),
            Map.entry("solitaire", new Workload(8, 20, "3D", 0, 0, 0, 1)),
            Map.entry("messenger", new Workload(20, 0, "", 0, 0, 120, 1)),
            Map.entry("knot", new Workload(30, 0, "", 0, 100, 200, 1)),
            Map.entry("mining_panel", new Workload(25, 0, "", 0, 0, 100, 1)),
            Map.entry("staking_panel", new Workload(25, 0, "", 0, 0, 100, 1)),
            Map.entry("shop_manager", new Workload(20, 0, "", 0, 0, 80, 1)),
            Map.entry("crypto_wallet", new Workload(20, 0, "", 0, 0, 80, 1)),
            Map.entry("defrag", new Workload(120, 0, "", 0, 4_000, 0, 1)),
            Map.entry("backup_console", new Workload(60, 0, "", 0, 2_500, 400, 1)),
            Map.entry("easy_disc_creator", new Workload(90, 0, "", 0, 1_800, 0, 1)),
            Map.entry("system_monitor", new Workload(30, 0, "", 0, 0, 0, 1)),
            Map.entry("task_manager", new Workload(25, 0, "", 0, 0, 0, 1)),
            Map.entry("remote_control", new Workload(60, 80, "3D", 16, 0, 1_500, 1)));
    /* The rest, by their kind. */
    private static final Map<ProgramKind, Workload> BY_KIND = new EnumMap<>(Map.of(
            ProgramKind.APP, Workload.RESTING,
            ProgramKind.HYBRID, Workload.RESTING,
            ProgramKind.SERVICE, Workload.BACKGROUND,
            ProgramKind.NETWORK_ENGINE, new Workload(30, 0, "", 0, 200, 300, 1),
            ProgramKind.DESKTOP_ENVIRONMENT, Workload.BACKGROUND,
            ProgramKind.OPERATING_SPACE, Workload.BACKGROUND));
    private static final int PERMILLE = 1_000;
    /* The programs that work on pictures, film and music, and their share with AltiVec, in percent of without. */
    private static final Set<String> MEDIA = Set.of("qtunes", "media_player", "exposure", "soundfoundry", "paint",
            "preview");
    private static final int ALTIVEC_PERCENT = 25;

    private Workloads() {
    }

    /** The work of the program whose id path is {@code program}, or a window at rest for one with no entry. */
    public static Workload of(final String program) {
        return BY_PROGRAM.getOrDefault(pathOf(program), Workload.RESTING);
    }

    /** The work of the program {@code program} of kind {@code kind}: its own entry, or its kind's. */
    public static Workload of(final String program, final ProgramKind kind) {
        final Workload own = BY_PROGRAM.get(pathOf(program));
        return own != null ? own : BY_KIND.getOrDefault(kind, Workload.RESTING);
    }

    /** What a Crafting Computer holds while it works a plan of {@code steps} steps, in megabytes, one at least. */
    public static int craftMb(final int steps) {
        return Math.max(1, (CRAFT_BASE_KB + Math.max(0, steps) * CRAFT_KB_PER_STEP) / 1_024);
    }

    /**
     * The share of one core the machine spends on work it runs for a device, process {@code process} holding
     * {@code mb}: a base, and more as the work grows, as a bigger plan keeps more of the cards' threads busy.
     */
    public static int hostedCpu(final String process, final int mb) {
        // A guest's process is named "process:guest"; its cost is the process's.
        final int colon = process.indexOf(':');
        final int[] cost = HOSTED.get(colon < 0 ? process : process.substring(0, colon));
        return cost == null ? Workload.BACKGROUND.cpuPermille() : cost[0] + cost[1] * Math.max(0, mb);
    }

    /**
     * The share of one core a program keeps busy, less on a processor with AltiVec for the programs that work on
     * pictures, film and music, whose loops it runs several at a time: a PowerPC G4 or G5 does that work on less.
     */
    public static int cpuOn(final String program, final boolean altivec) {
        final int share = of(program).cpuPermille();
        return altivec && MEDIA.contains(pathOf(program)) ? share * ALTIVEC_PERCENT / 100 : share;
    }

    /** Whether the program works on pictures, film or music, which AltiVec does faster. */
    public static boolean media(final String program) {
        return MEDIA.contains(pathOf(program));
    }

    /** The processor cores the program asks before it installs. */
    public static int minCores(final String program) {
        return of(program).minCores();
    }

    /**
     * How much slower everything runs when work asks more than the processors have: one while it fits, and the
     * demand over the cores past them, which is how long each share now takes.
     */
    public static double slowdown(final int demandPermille, final int cores) {
        final int capacity = Math.max(1, cores) * PERMILLE;
        return demandPermille <= capacity ? 1.0 : (double) demandPermille / capacity;
    }

    /** The processors' busyness the open programs ask, in thousandths of one core. */
    public static int demand(final List<String> openPrograms) {
        int total = 0;
        for (final String program : openPrograms) {
            total += of(program).cpuPermille();
        }
        return total;
    }

    /* A program's id path, from "namespace:path" or the bare path. */
    private static String pathOf(final String program) {
        final int colon = program.indexOf(':');
        return colon < 0 ? program : program.substring(colon + 1);
    }
}
