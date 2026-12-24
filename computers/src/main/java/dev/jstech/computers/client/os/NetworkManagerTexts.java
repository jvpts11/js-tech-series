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

/**
 * What the Network Manager says: its tabs, tables, hardware readout, map, node tooltips and the detail of an
 * Operation. Node and machine names, ids, counts and the query language's keywords are data. Kept apart from the
 * window so the language generator can read it on a server too, where windows do not exist.
 */
@TextHolder
final class NetworkManagerTexts {

    // The tabs.
    static final TextKey DEVICES = TextKey.of("jsc.network_manager.devices", "Devices");
    static final TextKey PROCESSES = TextKey.of("jsc.network_manager.processes", "Processes");
    static final TextKey HARDWARE = TextKey.of("jsc.network_manager.hardware", "Hardware");
    static final TextKey MAP = TextKey.of("jsc.network_manager.map", "Map");
    static final TextKey LOG = TextKey.of("jsc.network_manager.log", "Log");
    static final TextKey LOG_TITLE = TextKey.of("jsc.network_manager.log_title", "Network log");
    static final TextKey STATS = TextKey.of("jsc.network_manager.stats", "Stats");
    static final TextKey LOADING = TextKey.of("jsc.network_manager.loading", "Loading network...");
    static final TextKey NETWORK_LINE = TextKey.of("jsc.network_manager.network_line", "Network %s   -   %s node(s)");
    static final TextKey NAMED_LINE = TextKey.of("jsc.network_manager.named_line",
            "   -   network %s   -   %s node(s)");
    static final TextKey NO_NETWORK = TextKey.of("jsc.network_manager.no_network", "(none)");
    // Naming the network.
    static final TextKey RENAME = TextKey.of("jsc.network_manager.rename", "Rename...");
    static final TextKey RENAME_TITLE = TextKey.of("jsc.network_manager.rename_title", "Rename network");
    static final TextKey RENAME_LABEL = TextKey.of("jsc.network_manager.rename_label", "Network name");
    static final TextKey RENAME_HINT = TextKey.of("jsc.network_manager.rename_hint",
            "Federated networks see this name, in their BorderLink and in their Network window. Up to 32 letters.");
    static final TextKey OK = TextKey.of("jsc.network_manager.ok", "OK");

    // Devices.
    static final TextKey NODE_COLUMN = TextKey.of("jsc.network_manager.node_column", "NODE");
    static final TextKey TYPE_COLUMN = TextKey.of("jsc.network_manager.type_column", "TYPE");
    static final TextKey STATUS_COLUMN = TextKey.of("jsc.network_manager.status_column", "STATUS");
    static final TextKey UPTIME_COLUMN = TextKey.of("jsc.network_manager.uptime_column", "UPTIME");
    /* How long a machine has been up, in days and hours of the game: "2d 04h". */
    static final TextKey UPTIME = TextKey.of("jsc.network_manager.uptime", "%sd %sh");
    /* The same, for an uptime too long for its column: the days alone, "124d". */
    static final TextKey UPTIME_DAYS = TextKey.of("jsc.network_manager.uptime_days", "%sd");
    static final TextKey UNNAMED = TextKey.of("jsc.network_manager.unnamed", "unnamed");
    static final TextKey ONLINE = TextKey.of("jsc.network_manager.online", "online");
    static final TextKey OFFLINE = TextKey.of("jsc.network_manager.offline", "offline");

    // Processes.
    static final TextKey CRAFT_SLOTS = TextKey.of("jsc.network_manager.craft_slots", "Craft slots  %s / %s");
    static final TextKey RUNNING_COUNT = TextKey.of("jsc.network_manager.running_count", "%s running");
    static final TextKey NO_OPERATIONS = TextKey.of("jsc.network_manager.no_operations", "No Operations in flight.");

    // Hardware.
    static final TextKey ORCHESTRATION = TextKey.of("jsc.network_manager.orchestration", "Orchestration capacity");
    static final TextKey PER_TICK = TextKey.of("jsc.network_manager.per_tick", "%s it/t");
    static final TextKey QUEUES = TextKey.of("jsc.network_manager.queues", "Parallel queues");
    static final TextKey RAM_BUFFER = TextKey.of("jsc.network_manager.ram_buffer", "RAM buffer");
    static final TextKey ITEM_EQUIVALENTS = TextKey.of("jsc.network_manager.item_equivalents", "%s it");
    static final TextKey NETWORK_STORAGE = TextKey.of("jsc.network_manager.network_storage", "Network storage");
    static final TextKey ITEMS = TextKey.of("jsc.network_manager.items", "%s items");
    static final TextKey MAINFRAMES = TextKey.of("jsc.network_manager.mainframes", "Mainframes");
    static final TextKey SERVERS = TextKey.of("jsc.network_manager.servers", "Servers");
    static final TextKey SUBFRAMES = TextKey.of("jsc.network_manager.subframes", "Subframes");
    static final TextKey SUPERCOMPUTERS = TextKey.of("jsc.network_manager.supercomputers", "Supercomputers");
    static final TextKey SUPERCOMPUTER_NODES = TextKey.of("jsc.network_manager.supercomputer_nodes",
            "Supercomputer nodes");
    static final TextKey CRAFTING_COMPUTERS =
            TextKey.of("jsc.network_manager.crafting_computers", "Crafting computers");
    static final TextKey PERSONAL_COMPUTERS =
            TextKey.of("jsc.network_manager.personal_computers", "Personal computers");
    static final TextKey CLUSTER_MANAGERS = TextKey.of("jsc.network_manager.cluster_managers", "Cluster managers");
    static final TextKey ACCESS_POINTS = TextKey.of("jsc.network_manager.access_points", "Access points");
    static final TextKey PORTABLES = TextKey.of("jsc.network_manager.portables", "Portables");
    // An access point's hover card (computers/docs/design/wireless.md).
    static final TextKey REACH_AND_SPEED = TextKey.of("jsc.network_manager.reach_and_speed",
            "Reach %s blocks · %s it/t");
    static final TextKey NODES = TextKey.of("jsc.network_manager.nodes", "NODES");

    // The map and a node's tooltip.
    static final TextKey MAP_HINT =
            TextKey.of("jsc.network_manager.map_hint", "drag nodes  -  middle-drag to pan  -  wheel to zoom");
    // The map's Index view: how the network's index lies on its frames.
    static final TextKey INDEX_VIEW = TextKey.of("jsc.network_manager.index.view", "Index");
    static final TextKey INDEX_PART = TextKey.of("jsc.network_manager.index.part", "index %s-%s, %s rows");
    static final TextKey INDEX_HOP = TextKey.of("jsc.network_manager.index.hop", "hop %s ms (%s)");
    static final TextKey INDEX_FACT_PART = TextKey.of("jsc.network_manager.index.fact_part", "Part");
    static final TextKey INDEX_KINDS = TextKey.of("jsc.network_manager.index.kinds", "kinds %s to %s");
    static final TextKey INDEX_ROWS = TextKey.of("jsc.network_manager.index.rows", "Rows");
    static final TextKey INDEX_MEMORY = TextKey.of("jsc.network_manager.index.memory", "Memory");
    static final TextKey INDEX_MEMORY_OF = TextKey.of("jsc.network_manager.index.memory_of", "%s of %s");
    static final TextKey INDEX_CPU = TextKey.of("jsc.network_manager.index.cpu", "CPU");
    static final TextKey INDEX_ADDS_CORES = TextKey.of("jsc.network_manager.index.adds_cores", "adds %s cores");
    static final TextKey INDEX_OWN_CORES = TextKey.of("jsc.network_manager.index.own_cores", "%s cores");
    static final TextKey INDEX_LINK = TextKey.of("jsc.network_manager.index.link", "Link");
    static final TextKey INDEX_LINK_HOP = TextKey.of("jsc.network_manager.index.link_hop", "%s, %s ms");
    static final TextKey INDEX_OWN = TextKey.of("jsc.network_manager.index.own", "its own, no hop");
    static final TextKey INDEX_LOOKUPS = TextKey.of("jsc.network_manager.index.lookups", "Lookups");
    static final TextKey INDEX_SHARE = TextKey.of("jsc.network_manager.index.share", "%s%% land here");
    static final TextKey INDEX_ON_FRAMES = TextKey.of("jsc.network_manager.index.on_frames",
            "The index on %s frames");
    static final TextKey INDEX_EXPLAIN = TextKey.of("jsc.network_manager.index.explain",
            "Each frame keeps the rows of its item kinds. A lookup on another frame pays a hop on the data cable:"
                    + " fibre or HBW is the shortest.");
    static final TextKey INDEX_SLOW = TextKey.of("jsc.network_manager.index.slow", "%s, on %s: %s ms a lookup.");
    static final TextKey INDEX_ALONE = TextKey.of("jsc.network_manager.index.alone",
            "The index lies on the Mainframe alone: Subframes split it when they lend their memory.");
    static final TextKey INDEX_CABLE = TextKey.of("jsc.network_manager.index.cable", "the data cable");
    static final TextKey KIND_AND_STATE = TextKey.of("jsc.network_manager.kind_and_state", "%s  -  %s");
    static final TextKey CPU = TextKey.of("jsc.network_manager.cpu", "CPU %s");
    static final TextKey CPU_AND_VRAM = TextKey.of("jsc.network_manager.cpu_and_vram", "CPU %s   VRAM %s MB");
    static final TextKey OS = TextKey.of("jsc.network_manager.os", "OS %s");
    static final TextKey STORAGE_OF = TextKey.of("jsc.network_manager.storage_of", "Storage %s / %s MB free");
    static final TextKey STORAGE_FREE = TextKey.of("jsc.network_manager.storage_free", "Storage %s MB free");
    static final TextKey PRIVATE = TextKey.of("jsc.network_manager.private", "Private %s%%");
    static final TextKey ID = TextKey.of("jsc.network_manager.id", "id %s");

    // Log and stats.
    static final TextKey NO_LOG = TextKey.of("jsc.network_manager.no_log", "No Operations logged yet.");
    // The Operations view's filters, its columns and the count under it.
    static final TextKey ALL_TYPES = TextKey.of("jsc.network_manager.log.all_types", "All types");
    static final TextKey LOG_ID = TextKey.of("jsc.network_manager.log.id", "ID");
    static final TextKey LOG_WHAT = TextKey.of("jsc.network_manager.log.what", "WHAT");
    static final TextKey LOG_BY = TextKey.of("jsc.network_manager.log.by", "BY");
    static final TextKey LOG_MANY = TextKey.of("jsc.network_manager.log.many", "%s Operations %s");
    static final TextKey LOG_ONE = TextKey.of("jsc.network_manager.log.one", "1 Operation %s");
    static final TextKey IN_LAST_HOUR = TextKey.of("jsc.network_manager.log.in_last_hour", "in the last hour");
    static final TextKey IN_LAST_DAY = TextKey.of("jsc.network_manager.log.in_last_day", "in the last day");
    static final TextKey IN_LAST_WEEK = TextKey.of("jsc.network_manager.log.in_last_week", "in the last 7 days");
    static final TextKey IN_LOG = TextKey.of("jsc.network_manager.log.in_log", "kept in the log");
    static final TextKey NONE_IN_PERIOD =
            TextKey.of("jsc.network_manager.log.none", "No Operations match these filters.");
    static final TextKey NO_STATS =
            TextKey.of("jsc.network_manager.no_stats", "No Operations settled in this period.");
    static final TextKey OPS_PER_HOUR = TextKey.of("jsc.network_manager.ops_per_hour", "PER HOUR");
    static final TextKey WAIT = TextKey.of("jsc.network_manager.wait", "AVG WAIT");
    static final TextKey RUN = TextKey.of("jsc.network_manager.run", "AVG RUN");
    static final TextKey FAIL = TextKey.of("jsc.network_manager.fail", "FAILED");
    // The day's peak, its time of day, and the graph of the capacity used under it.
    static final TextKey PEAK_TODAY = TextKey.of("jsc.network_manager.peak_today",
            "Peak today: %s Operations at once, at %s");
    static final TextKey NO_PEAK = TextKey.of("jsc.network_manager.no_peak", "Peak today: nothing has run yet");
    static final TextKey CAPACITY_GRAPH = TextKey.of("jsc.network_manager.capacity_graph",
            "ORCHESTRATION CAPACITY USED, THE LAST 2 HOURS");
    static final TextKey GRAPH_FROM = TextKey.of("jsc.network_manager.graph_from", "-2 h");
    static final TextKey GRAPH_NOW = TextKey.of("jsc.network_manager.graph_now", "now");
    static final TextKey STAT_SECONDS = TextKey.of("jsc.network_manager.stat_seconds", "%s s");
    static final TextKey SECONDS = TextKey.of("jsc.network_manager.seconds", "%ss");
    static final TextKey TICKS = TextKey.of("jsc.network_manager.ticks", "%st");

    // An Operation's detail.
    static final TextKey CLOSE = TextKey.of("jsc.network_manager.close", "Close");
    static final TextKey CANCEL = TextKey.of("jsc.network_manager.cancel", "Cancel");
    static final TextKey PRIORITY = TextKey.of("jsc.network_manager.priority", "PRIORITY");
    static final TextKey ALL = TextKey.of("jsc.network_manager.all", "all");
    static final TextKey AMOUNT = TextKey.of("jsc.network_manager.amount", "%s of %s   %s");
    static final TextKey TIMING = TextKey.of("jsc.network_manager.timing", "waited %s, ran %s");
    static final TextKey STAGES = TextKey.of("jsc.network_manager.stages", "STAGES");
    static final TextKey SOURCES = TextKey.of("jsc.network_manager.sources", "SOURCES");
    static final TextKey MACHINE_AND_ASKED = TextKey.of("jsc.network_manager.machine_and_asked", "MACHINE AND REQUEST");
    static final TextKey NOTHING_ASKED = TextKey.of("jsc.network_manager.nothing_asked", "no fields");
    static final TextKey NO_SUB_OPERATIONS = TextKey.of("jsc.network_manager.no_sub_operations", "No sub-operations.");

    // What state an Operation is in.
    static final TextKey DONE = TextKey.of("jsc.network_manager.done", "done");
    static final TextKey PARTIAL = TextKey.of("jsc.network_manager.partial", "partial");
    static final TextKey FAILED = TextKey.of("jsc.network_manager.failed", "failed");
    static final TextKey RUNNING = TextKey.of("jsc.network_manager.running", "running");
    static final TextKey WAITING = TextKey.of("jsc.network_manager.waiting", "waiting");
    static final TextKey LOCKED = TextKey.of("jsc.network_manager.locked", "locked");
    static final TextKey QUEUED = TextKey.of("jsc.network_manager.queued", "queued");
    static final TextKey DISCARDED = TextKey.of("jsc.network_manager.discarded", "discarded");

    private NetworkManagerTexts() {
    }
}
