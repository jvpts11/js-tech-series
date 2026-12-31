/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * The version each program is at, as a package manager or an About box would say it.
 *
 * <p>A version is part of a program's face: the package line says {@code screenfetch 3.9.1}, not the
 * build number of the mod it happens to ship in. The numbers here are written by hand, one per program,
 * and a program without one is at 1.0, which is what a first release is.
 */
public final class ProgramVersions {

    /** What a program with no version of its own is at. */
    public static final String DEFAULT = "1.0";

    private static final Map<String, String> BY_PATH = Map.ofEntries(
            Map.entry("minesweeper", "5.1"),
            Map.entry("solitaire", "5.1"),
            Map.entry("snake", "1.2"),
            Map.entry("kubiki", "1.0"),
            Map.entry("ark", "6.7"),
            Map.entry("paint", "5.1"),
            Map.entry("soundfoundry", "2.9"),
            Map.entry("soundfoundry_server", "2.6"),
            Map.entry("exceed", "12.0"),
            Map.entry("messenger", "7.5"),
            Map.entry("messenger_service", "7.5"),
            Map.entry("crypto_wallet", "1.0"),
            Map.entry("mining_panel", "1.0"),
            Map.entry("miner", "1.0"),
            Map.entry("mining_pool", "1.0"),
            Map.entry("staking_pool", "1.0"),
            Map.entry("opensouk", "2.4"),
            Map.entry("shop_manager", "1.2"),
            Map.entry("staking_panel", "1.0"),
            Map.entry("lightkeep", "4.2"),
            Map.entry("quizkit", "2.3"),
            Map.entry("knot", "2.4"),
            Map.entry("knothub", "2.4"),
            Map.entry("isms", "19.3"),
            Map.entry("iqlengine", "16.0"),
            Map.entry("nextgreiql", "16.0"),
            Map.entry("nextgre_studio", "8.4"),
            Map.entry("youriql", "9.0"),
            Map.entry("youriql_workbench", "8.0"),
            Map.entry("visual_paradox", "17.3"),
            Map.entry("contraption_manager", "1.4"),
            Map.entry("morton_sysinfo", "4.0"),
            Map.entry("threedmarc", "3.3"),
            Map.entry("nerdbench", "6.3"),
            Map.entry("prophetdb", "23ai"),
            Map.entry("prophet_developer", "23.1"),
            Map.entry("autodeck", "R10"),
            Map.entry("prophet_console", "8.0"),
            Map.entry("crafting_manager", "3.2"),
            Map.entry("pattern_studio", "2.0"),
            Map.entry("cluster_manager", "1.4"),
            Map.entry("gateway_manager", "1.0"),
            Map.entry("storage_insights", "2.1"),
            Map.entry("craft_planner", "1.8"),
            Map.entry("automation_engine", "4.0"),
            Map.entry("automation_manager", "4.0"),
            Map.entry("neural_manager", "3.0"),
            Map.entry("neurosim", "4.2"),
            Map.entry("lantern", "7.0"),
            Map.entry("theia", "0.9"),
            Map.entry("espresso", "1.0"),
            Map.entry("opencompute", "3.0"),
            Map.entry("tensorstream", "2.15"),
            Map.entry("tensorserve", "2.15"),
            Map.entry("pylantern", "2.5"),
            Map.entry("vserve", "0.8"),
            Map.entry("predictive_cache", "1.2"),
            Map.entry("load_balancer", "1.0"),
            Map.entry("integrity_monitor", "2.3"),
            Map.entry("remote_control", "1.1"),
            Map.entry("mirror_server", "2.5"),
            Map.entry("framer", "9.0"),
            Map.entry("screenfetch", "3.9.1"),
            // A compiler's major number is the version of the language it knows: sgsc 3.0 is Σ# 3.
            Map.entry("sgsc", "3.0"),
            Map.entry("scc", "3.0"),
            Map.entry("sigma", "1.0"),
            Map.entry("virtual_studio", "17.0"),
            Map.entry("virtual_studio_code", "1.85"),
            Map.entry("exposure", "4.2"),
            Map.entry("vim", "9.1"),
            Map.entry("emacs", "29.2"),
            Map.entry("kde_plasma", "5.27"),
            Map.entry("gnome", "45.2"),
            Map.entry("cinnamon", "6.0"),
            Map.entry("cde", "2.5.2"),
            Map.entry("command_prompt", "6.1"),
            Map.entry("files", "6.1"),
            Map.entry("editor", "6.1"),
            Map.entry("calculator", "6.1"),
            Map.entry("settings", "6.1"),
            Map.entry("system_monitor", "6.1"),
            Map.entry("task_manager", "6.1"),
            Map.entry("network_manager", "2.0"),
            Map.entry("network", "2.0"),
            Map.entry("this_pc", "6.1"),
            Map.entry("disks", "6.1"));

    private ProgramVersions() {
    }

    /** The version of the program with that registry id. */
    public static String of(final ResourceLocation id) {
        return id == null ? DEFAULT : BY_PATH.getOrDefault(id.getPath(), DEFAULT);
    }

    /** The same, from the id written out ({@code jsc:minesweeper}) or the bare path. */
    public static String of(final String id) {
        if (id == null) {
            return DEFAULT;
        }
        final int colon = id.indexOf(':');
        return BY_PATH.getOrDefault(colon >= 0 ? id.substring(colon + 1) : id, DEFAULT);
    }
}
