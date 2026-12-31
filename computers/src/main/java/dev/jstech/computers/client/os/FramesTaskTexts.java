/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Frames' Task Managers say beyond what the task managers of every system do. */
@TextHolder
final class FramesTaskTexts {

    static final TextKey FRAMES_TITLE = TextKey.of("jsc.frames_task.title", "Frames Task Manager");
    static final TextKey CLOSE_WARNING = TextKey.of("jsc.frames_task.close_warning",
            "WARNING: Pressing CTRL+ALT+DEL again will restart your computer. You will lose unsaved information in all"
                    + " programs that are running.");
    static final TextKey USER_NAME = TextKey.of("jsc.frames_task.user_name", "User Name");
    static final TextKey DESCRIPTION = TextKey.of("jsc.frames_task.description", "Description");
    static final TextKey ALL_USERS = TextKey.of("jsc.frames_task.all_users", "Show processes from all users");
    static final TextKey NEW_TASK = TextKey.of("jsc.frames_task.new_task", "New Task...");
    static final TextKey COMMIT = TextKey.of("jsc.frames_task.commit", "Commit: %s / %s");
    static final TextKey PHYSICAL_MEMORY_IS = TextKey.of("jsc.frames_task.physical_memory_is",
            "Physical Memory: %s%%");
    static final TextKey TOTALS = TextKey.of("jsc.frames_task.totals", "Totals");
    static final TextKey HANDLES = TextKey.of("jsc.frames_task.handles", "Handles");
    static final TextKey THREADS = TextKey.of("jsc.frames_task.threads", "Threads");
    static final TextKey PHYSICAL_MEMORY_K = TextKey.of("jsc.frames_task.physical_memory_k", "Physical Memory (K)");
    static final TextKey PHYSICAL_MEMORY_MB = TextKey.of("jsc.frames_task.physical_memory_mb",
            "Physical Memory (MB)");
    static final TextKey TOTAL = TextKey.of("jsc.frames_task.total", "Total");
    static final TextKey AVAILABLE = TextKey.of("jsc.frames_task.available", "Available");
    static final TextKey SYSTEM_CACHE = TextKey.of("jsc.frames_task.system_cache", "System Cache");
    static final TextKey CACHED = TextKey.of("jsc.frames_task.cached", "Cached");
    static final TextKey FREE = TextKey.of("jsc.frames_task.free", "Free");
    static final TextKey COMMIT_CHARGE_K = TextKey.of("jsc.frames_task.commit_charge_k", "Commit Charge (K)");
    static final TextKey LIMIT = TextKey.of("jsc.frames_task.limit", "Limit");
    static final TextKey PEAK = TextKey.of("jsc.frames_task.peak", "Peak");
    static final TextKey KERNEL_MEMORY_K = TextKey.of("jsc.frames_task.kernel_memory_k", "Kernel Memory (K)");
    static final TextKey KERNEL_MEMORY_MB = TextKey.of("jsc.frames_task.kernel_memory_mb", "Kernel Memory (MB)");
    static final TextKey PAGED = TextKey.of("jsc.frames_task.paged", "Paged");
    static final TextKey NONPAGED = TextKey.of("jsc.frames_task.nonpaged", "Nonpaged");
    static final TextKey SYSTEM = TextKey.of("jsc.frames_task.system", "System");
    static final TextKey UP_TIME = TextKey.of("jsc.frames_task.up_time", "Up Time");
    static final TextKey COMMIT_GB = TextKey.of("jsc.frames_task.commit_gb", "Commit (GB)");
    static final TextKey PHYSICAL_HISTORY = TextKey.of("jsc.frames_task.physical_history",
            "Physical Memory Usage History");
    static final TextKey RESOURCE_MONITOR = TextKey.of("jsc.frames_task.resource_monitor", "Resource Monitor...");
    static final TextKey ADAPTER = TextKey.of("jsc.frames_task.adapter", "Adapter Name");
    static final TextKey NETWORK_UTILIZATION = TextKey.of("jsc.frames_task.network_utilization",
            "Network Utilization");
    static final TextKey LINK_SPEED = TextKey.of("jsc.frames_task.link_speed", "Link Speed");
    static final TextKey STATE = TextKey.of("jsc.frames_task.state", "State");
    static final TextKey LOCAL_AREA = TextKey.of("jsc.frames_task.local_area", "Local Area Connection");
    static final TextKey OPERATIONAL = TextKey.of("jsc.frames_task.operational", "Operational");
    static final TextKey DISCONNECTED = TextKey.of("jsc.frames_task.disconnected", "Disconnected");
    static final TextKey USER = TextKey.of("jsc.frames_task.user", "User");
    static final TextKey ID = TextKey.of("jsc.frames_task.id", "ID");
    static final TextKey SESSION = TextKey.of("jsc.frames_task.session", "Session");
    static final TextKey ACTIVE = TextKey.of("jsc.frames_task.active", "Active");
    static final TextKey CONSOLE = TextKey.of("jsc.frames_task.console", "Console");
    static final TextKey SERVICES_BUTTON = TextKey.of("jsc.frames_task.services_button", "Services...");
    static final TextKey PID = TextKey.of("jsc.frames_task.pid", "PID");
    static final TextKey APP_HISTORY = TextKey.of("jsc.frames_task.app_history", "App history");
    static final TextKey APPS = TextKey.of("jsc.frames_task.apps", "Apps (%s)");
    static final TextKey BACKGROUND = TextKey.of("jsc.frames_task.background", "Background processes (%s)");
    static final TextKey FRAMES_PROCESSES = TextKey.of("jsc.frames_task.frames_processes", "Frames processes (%s)");
    static final TextKey MORE_DETAILS = TextKey.of("jsc.frames_task.more_details", "More details");
    static final TextKey FEWER_DETAILS = TextKey.of("jsc.frames_task.fewer_details", "Fewer details");
    static final TextKey OPEN_RESOURCE_MONITOR = TextKey.of("jsc.frames_task.open_resource_monitor",
            "Open Resource Monitor");
    static final TextKey OPEN_SERVICES = TextKey.of("jsc.frames_task.open_services", "Open Services");
    static final TextKey TIMES_OPENED = TextKey.of("jsc.frames_task.times_opened", "Times opened");
    static final TextKey UTILIZATION_OF = TextKey.of("jsc.frames_task.utilization_of", "%% Utilization");
    static final TextKey SECONDS = TextKey.of("jsc.frames_task.seconds", "60 seconds");
    static final TextKey SPEED = TextKey.of("jsc.frames_task.speed", "Speed");
    static final TextKey BASE_SPEED = TextKey.of("jsc.frames_task.base_speed", "Base speed:");
    static final TextKey SOCKETS = TextKey.of("jsc.frames_task.sockets", "Sockets:");
    static final TextKey CORES = TextKey.of("jsc.frames_task.cores", "Cores:");
    static final TextKey LOGICAL = TextKey.of("jsc.frames_task.logical", "Logical cores:");
    static final TextKey ARCHITECTURE = TextKey.of("jsc.frames_task.architecture", "Architecture:");
    static final TextKey UP_TIME_LOWER = TextKey.of("jsc.frames_task.up_time_lower", "Up time");
    static final TextKey DISK_N = TextKey.of("jsc.frames_task.disk_n", "Disk %s (%s)");
    static final TextKey DISK = TextKey.of("jsc.frames_task.disk", "Disk");
    static final TextKey ETHERNET = TextKey.of("jsc.frames_task.ethernet", "Ethernet");
    static final TextKey UP_DOWN = TextKey.of("jsc.frames_task.up_down", "%s up, %s down");
    static final TextKey GPU_N = TextKey.of("jsc.frames_task.gpu_n", "GPU %s");
    static final TextKey OF_GB = TextKey.of("jsc.frames_task.of_gb", "%s of %s GB");
    static final TextKey GB = TextKey.of("jsc.frames_task.gb", "%s GB");
    static final TextKey ACTIVE_TIME = TextKey.of("jsc.frames_task.active_time", "Active time");
    static final TextKey RESPONSE = TextKey.of("jsc.frames_task.response", "Average response time");
    static final TextKey CAPACITY = TextKey.of("jsc.frames_task.capacity", "Capacity:");
    static final TextKey USED = TextKey.of("jsc.frames_task.used", "Used:");
    static final TextKey READ = TextKey.of("jsc.frames_task.read_speed", "Read speed");
    static final TextKey WRITE = TextKey.of("jsc.frames_task.write_speed", "Write speed");
    static final TextKey THROUGHPUT = TextKey.of("jsc.frames_task.throughput", "Throughput");
    static final TextKey SEND = TextKey.of("jsc.frames_task.send", "Send");
    static final TextKey RECEIVE = TextKey.of("jsc.frames_task.receive", "Receive");
    static final TextKey DEDICATED = TextKey.of("jsc.frames_task.dedicated", "Dedicated GPU memory");
    static final TextKey SHARED = TextKey.of("jsc.frames_task.shared", "Shared GPU memory");
    static final TextKey MEMORY_IN_USE = TextKey.of("jsc.frames_task.memory_in_use", "Memory in use");
    static final TextKey RUN_NEW_TASK = TextKey.of("jsc.frames_task.run_new_task", "Run new task");
    static final TextKey EFFICIENCY_MODE = TextKey.of("jsc.frames_task.efficiency_mode", "Efficiency mode");
    static final TextKey SEARCH_HINT = TextKey.of("jsc.frames_task.search_hint",
            "Type a name, a publisher or a PID");
    static final TextKey FIND_PROCESS = TextKey.of("jsc.frames_task.find_process", "Find a process");
    static final TextKey HOME = TextKey.of("jsc.frames_task.home", "Home");
    static final TextKey HARDWARE = TextKey.of("jsc.frames_task.hardware", "Hardware");
    static final TextKey MODELS = TextKey.of("jsc.frames_task.models", "Models");
    static final TextKey CALM = TextKey.of("jsc.frames_task.calm", "This PC is at ease");
    static final TextKey WORKING = TextKey.of("jsc.frames_task.working", "This PC is working");
    static final TextKey WORKING_HARD = TextKey.of("jsc.frames_task.working_hard", "This PC is working hard");
    static final TextKey SHORT_OF_MEMORY = TextKey.of("jsc.frames_task.short_of_memory",
            "This PC is short of memory");
    static final TextKey USING_THE_MOST = TextKey.of("jsc.frames_task.using_the_most", "Using the most");
    static final TextKey NPU = TextKey.of("jsc.frames_task.npu", "NPU");
    static final TextKey TOPS = TextKey.of("jsc.frames_task.tops", "%s TOPS");
    static final TextKey AUTOPILOT = TextKey.of("jsc.frames_task.autopilot", "Autopilot");
    static final TextKey SAYS_CALM = TextKey.of("jsc.frames_task.says_calm",
            "Nothing here is asking for much. There is nothing you need to do.");
    static final TextKey SAYS_MODEL = TextKey.of("jsc.frames_task.says_model",
            "A model is answering, so the graphics card is busy. It lets go when it finishes. Nothing is wrong.");
    static final TextKey SAYS_CPU = TextKey.of("jsc.frames_task.says_cpu",
            "%s is using most of the processor. It is slower for the rest until it is done.");
    static final TextKey SAYS_MEMORY = TextKey.of("jsc.frames_task.says_memory",
            "Memory is nearly full, and %s holds the most of it. Closing it gives the rest room.");
    static final TextKey SLOW_IT_DOWN = TextKey.of("jsc.frames_task.slow_it_down", "Slow it down");
    static final TextKey END_IT = TextKey.of("jsc.frames_task.end_it", "End task...");
    static final TextKey NO_MODELS = TextKey.of("jsc.frames_task.no_models",
            "No model is loaded on this computer.");
    static final TextKey NO_STARTUP = TextKey.of("jsc.frames_task.no_startup",
            "There are no startup items to display.");
    static final TextKey SET_PRIORITY = TextKey.of("jsc.frames_task.set_priority", "Set priority");
    static final TextKey END_TREE = TextKey.of("jsc.frames_task.end_tree", "End process tree");
    static final TextKey GO_TO_DETAILS = TextKey.of("jsc.frames_task.go_to_details", "Go to details");

    private FramesTaskTexts() {
    }
}
