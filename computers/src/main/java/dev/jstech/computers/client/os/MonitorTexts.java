/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the system monitors of the Unix desktops and Quince OS X say: GNOME's, KDE Plasma's, CDE's Process Manager and
 * Quince's Activity Monitor.
 */
@TextHolder
final class MonitorTexts {

    static final TextKey TITLE = TextKey.of("jsc.monitor.title", "System Monitor");
    static final TextKey PAGE_OF = TextKey.of("jsc.monitor.page_of", "%s - %s");

    // The pages, and what heads a graph.
    static final TextKey PROCESSES = TextKey.of("jsc.monitor.processes", "Processes");
    static final TextKey RESOURCES = TextKey.of("jsc.monitor.resources", "Resources");
    static final TextKey FILE_SYSTEMS = TextKey.of("jsc.monitor.file_systems", "File Systems");
    static final TextKey OVERVIEW = TextKey.of("jsc.monitor.overview", "Overview");
    static final TextKey APPLICATIONS = TextKey.of("jsc.monitor.applications", "Applications");
    static final TextKey HISTORY = TextKey.of("jsc.monitor.history", "History");
    static final TextKey CARDS = TextKey.of("jsc.monitor.cards", "Cards");
    static final TextKey NETWORK = TextKey.of("jsc.monitor.network", "Network");
    static final TextKey CPU = TextKey.of("jsc.monitor.cpu", "CPU");
    static final TextKey MEMORY = TextKey.of("jsc.monitor.memory", "Memory");
    static final TextKey MEMORY_AND_SWAP = TextKey.of("jsc.monitor.memory_and_swap", "Memory and Swap");
    static final TextKey SWAP = TextKey.of("jsc.monitor.swap", "Swap");
    static final TextKey DISK = TextKey.of("jsc.monitor.disk", "Disk");
    static final TextKey GRAPHICS = TextKey.of("jsc.monitor.graphics", "Graphics");
    static final TextKey POWER = TextKey.of("jsc.monitor.power", "Power");
    static final TextKey TEMPERATURE = TextKey.of("jsc.monitor.temperature", "Temperature");
    static final TextKey POWER_AND_TEMPERATURE = TextKey.of("jsc.monitor.power_and_temperature",
            "Power and Temperature");

    // The columns.
    static final TextKey PROCESS_NAME = TextKey.of("jsc.monitor.process_name", "Process Name");
    static final TextKey USER = TextKey.of("jsc.monitor.user", "User");
    static final TextKey CPU_SHARE = TextKey.of("jsc.monitor.cpu_share", "% CPU");
    static final TextKey ID = TextKey.of("jsc.monitor.id", "ID");
    static final TextKey PRIORITY = TextKey.of("jsc.monitor.priority", "Priority");
    static final TextKey THREADS = TextKey.of("jsc.monitor.threads", "Threads");
    static final TextKey REAL_MEMORY = TextKey.of("jsc.monitor.real_memory", "Real Mem");
    static final TextKey KIND = TextKey.of("jsc.monitor.kind", "Kind");
    static final TextKey OWNER = TextKey.of("jsc.monitor.owner", "Owner");
    static final TextKey CPU_PERCENT = TextKey.of("jsc.monitor.cpu_percent", "CPU%");
    static final TextKey RAM = TextKey.of("jsc.monitor.ram", "RAM");
    static final TextKey SIZE = TextKey.of("jsc.monitor.size", "Size");
    static final TextKey COMMAND = TextKey.of("jsc.monitor.command", "Command");
    static final TextKey DEVICE = TextKey.of("jsc.monitor.device", "Device");
    static final TextKey TOTAL = TextKey.of("jsc.monitor.total", "Total");
    static final TextKey AVAILABLE = TextKey.of("jsc.monitor.available", "Available");
    static final TextKey USED = TextKey.of("jsc.monitor.used", "Used");

    // What is under a graph, and in the middle of a dial.
    static final TextKey CPU_N = TextKey.of("jsc.monitor.cpu_n", "CPU%s %s%%");
    static final TextKey SHARE_OF = TextKey.of("jsc.monitor.share_of", "%s (%s%%) of %s");
    static final TextKey OF = TextKey.of("jsc.monitor.of", "%s of %s");
    static final TextKey NO_SWAP = TextKey.of("jsc.monitor.no_swap", "none");
    static final TextKey RECEIVING = TextKey.of("jsc.monitor.receiving", "Receiving");
    static final TextKey SENDING = TextKey.of("jsc.monitor.sending", "Sending");
    static final TextKey MBPS = TextKey.of("jsc.monitor.mbps", "%s Mbps");
    static final TextKey MB_PER_SECOND = TextKey.of("jsc.monitor.mb_per_second", "%s MB/s");
    static final TextKey PERCENT = TextKey.of("jsc.monitor.percent", "%s %%");
    static final TextKey SHARE = TextKey.of("jsc.monitor.share", "%s%%");
    static final TextKey WATTS = TextKey.of("jsc.monitor.watts", "%s W");
    static final TextKey DEGREES = TextKey.of("jsc.monitor.degrees", "%s \u00B0C");
    static final TextKey CLOCK_AND_HEAT = TextKey.of("jsc.monitor.clock_and_heat", "%s GHz, %s \u00B0C");
    static final TextKey CLOCK = TextKey.of("jsc.monitor.clock", "%s GHz");
    static final TextKey NETWORK_MBPS = TextKey.of("jsc.monitor.network_mbps", "Network, Mbps");
    static final TextKey DOWN = TextKey.of("jsc.monitor.down", "Down %s");
    static final TextKey UP = TextKey.of("jsc.monitor.up", "Up %s");
    static final TextKey USING_MOST = TextKey.of("jsc.monitor.using_most", "Using the most");
    static final TextKey USING_NETWORK = TextKey.of("jsc.monitor.using_network", "On the network");
    static final TextKey VIDEO_MEMORY = TextKey.of("jsc.monitor.video_memory", "Video memory");
    static final TextKey NEURAL = TextKey.of("jsc.monitor.neural", "Neural processor");
    static final TextKey NO_CARD = TextKey.of("jsc.monitor.no_card", "This computer has no graphics card.");
    static final TextKey TOPS = TextKey.of("jsc.monitor.tops", "%s TOPS");
    static final TextKey SYSTEM_DISK = TextKey.of("jsc.monitor.system_disk", "%s, the system's");

    // What is done with a process.
    static final TextKey END_PROCESS = TextKey.of("jsc.monitor.end_process", "End Process");
    static final TextKey KILL = TextKey.of("jsc.monitor.kill", "Kill Process");
    static final TextKey KILL_TREE = TextKey.of("jsc.monitor.kill_tree", "Kill Process and Its Children");
    static final TextKey CHANGE_PRIORITY = TextKey.of("jsc.monitor.change_priority", "Change Priority");
    static final TextKey SEARCH = TextKey.of("jsc.monitor.search", "Search");
    static final TextKey HELP = TextKey.of("jsc.monitor.help", "Help");

    // CDE's Process Manager.
    static final TextKey PROCESS_MANAGER = TextKey.of("jsc.monitor.process_manager", "Process Manager");
    static final TextKey FIND = TextKey.of("jsc.monitor.find", "Find:");
    static final TextKey SAMPLING_EVERY = TextKey.of("jsc.monitor.sampling_every", "Sampling Every:");
    static final TextKey SECS = TextKey.of("jsc.monitor.secs", "Secs");
    static final TextKey MENU_PROCESS = TextKey.of("jsc.monitor.menu_process", "Process");
    static final TextKey MENU_VIEW = TextKey.of("jsc.monitor.menu_view", "View");
    static final TextKey MENU_SAMPLING = TextKey.of("jsc.monitor.menu_sampling", "Sampling");
    static final TextKey EXIT = TextKey.of("jsc.monitor.exit", "Exit");
    static final TextKey ALL_PROCESSES = TextKey.of("jsc.monitor.all_processes", "All Processes");
    static final TextKey MY_PROCESSES = TextKey.of("jsc.monitor.my_processes", "My Processes");
    static final TextKey SYSTEM_PROCESSES = TextKey.of("jsc.monitor.system_processes", "System Processes");
    static final TextKey SAMPLE_NOW = TextKey.of("jsc.monitor.sample_now", "Sample Now");
    static final TextKey EVERY = TextKey.of("jsc.monitor.every", "Every %s Seconds");
    static final TextKey STOP_SAMPLING = TextKey.of("jsc.monitor.stop_sampling", "Stop Sampling");
    static final CountText SORTED = new CountText(
            TextKey.of("jsc.monitor.sorted_one", "One process, sorted by %s"),
            TextKey.of("jsc.monitor.sorted_many", "%s processes, sorted by %s"));

    // Quince's Activity Monitor.
    static final TextKey ACTIVITY_MONITOR = TextKey.of("jsc.monitor.activity_monitor", "Activity Monitor");
    static final TextKey QUIT_PROCESS = TextKey.of("jsc.monitor.quit_process", "Quit Process");
    static final TextKey INSPECT = TextKey.of("jsc.monitor.inspect", "Inspect");
    static final TextKey SAMPLE = TextKey.of("jsc.monitor.sample", "Sample");
    static final TextKey SHOW = TextKey.of("jsc.monitor.show", "Show");
    static final TextKey FILTER = TextKey.of("jsc.monitor.filter", "Filter");
    static final TextKey SYSTEM_MEMORY = TextKey.of("jsc.monitor.system_memory", "System Memory");
    static final TextKey DISK_ACTIVITY = TextKey.of("jsc.monitor.disk_activity", "Disk Activity");
    static final TextKey ENERGY = TextKey.of("jsc.monitor.energy", "Energy");
    static final TextKey USER_SHARE = TextKey.of("jsc.monitor.user_share", "% User:");
    static final TextKey SYSTEM_SHARE = TextKey.of("jsc.monitor.system_share", "% System:");
    static final TextKey IDLE_SHARE = TextKey.of("jsc.monitor.idle_share", "% Idle:");
    static final TextKey PROCESS_COUNT = TextKey.of("jsc.monitor.process_count", "Processes: %s");
    static final TextKey THREAD_COUNT = TextKey.of("jsc.monitor.thread_count", "Threads: %s");
    static final TextKey FREE_IS = TextKey.of("jsc.monitor.free_is", "Free:");
    static final TextKey USED_IS = TextKey.of("jsc.monitor.used_is", "Used:");
    static final TextKey TOTAL_IS = TextKey.of("jsc.monitor.total_is", "Total:");
    static final TextKey SWAP_USED = TextKey.of("jsc.monitor.swap_used", "Swap used: %s");
    static final TextKey BUSY_IS = TextKey.of("jsc.monitor.busy_is", "Busy:");
    static final TextKey MOVED_IS = TextKey.of("jsc.monitor.moved_is", "Data moved:");
    static final TextKey RECEIVED_IS = TextKey.of("jsc.monitor.received_is", "Data received:");
    static final TextKey SENT_IS = TextKey.of("jsc.monitor.sent_is", "Data sent:");
    static final TextKey DRAWN_IS = TextKey.of("jsc.monitor.drawn_is", "Drawn now:");
    static final TextKey SUPPLY_IS = TextKey.of("jsc.monitor.supply_is", "Supply:");
    static final TextKey HEAT_IS = TextKey.of("jsc.monitor.heat_is", "Temperature:");
    static final TextKey ABOUT = TextKey.of("jsc.monitor.about", "%s (%s)");
    static final TextKey PARENT = TextKey.of("jsc.monitor.parent", "Parent Process:");
    static final TextKey RUN_BY = TextKey.of("jsc.monitor.run_by", "User:");
    static final TextKey HOLDS = TextKey.of("jsc.monitor.holds", "Real Memory Size:");
    static final TextKey RUNS = TextKey.of("jsc.monitor.runs", "Threads:");
    static final TextKey FROM_FILE = TextKey.of("jsc.monitor.from_file", "File:");
    static final TextKey DOES = TextKey.of("jsc.monitor.does", "What it is:");

    private MonitorTexts() {
    }
}
