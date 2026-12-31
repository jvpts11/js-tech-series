/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the assembly screens of the computers say: the slots' names, the state pill, the tiles and the power
 * buttons, most of them shared by every computer. Kept apart from the screens so the language generator can read
 * it on a server too, where screens do not exist.
 */
@TextHolder
final class AssemblyTexts {

    // The name field.
    static final TextKey NAME = TextKey.of("jsc.assembly.name", "Name");
    static final TextKey NAME_THIS_COMPUTER = TextKey.of("jsc.assembly.name_this_computer", "Name this computer...");
    static final TextKey NAME_THIS_PC = TextKey.of("jsc.assembly.name_this_pc", "Name this PC...");
    static final TextKey NAME_THIS_SERVER = TextKey.of("jsc.assembly.name_this_server", "Name this server...");
    static final TextKey NAME_THIS_NODE = TextKey.of("jsc.assembly.name_this_node", "Name this node...");

    // Which computer the screen is.
    static final TextKey TITLE_PC = TextKey.of("jsc.assembly.title_pc", "PC");
    /** Quince's own computers, which are no PCs: the Russet line, from the 128K to the Studio. */
    static final TextKey TITLE_RUSSET = TextKey.of("jsc.assembly.title_russet", "RUSSET");
    static final TextKey TITLE_WORKSTATION = TextKey.of("jsc.assembly.title_workstation", "WORKSTATION");
    // Sun's and Pakard's workstations are headed with their line, as Quince's are with theirs.
    static final TextKey TITLE_SPARKSTATION = TextKey.of("jsc.assembly.title_sparkstation", "SPARKSTATION");
    static final TextKey TITLE_ULTRA = TextKey.of("jsc.assembly.title_ultra", "ULTRA");
    static final TextKey TITLE_BLADE = TextKey.of("jsc.assembly.title_blade", "BLADE");
    static final TextKey TITLE_ZX = TextKey.of("jsc.assembly.title_zx", "ZX");
    /** A pizza box's cover, which comes off from the top: its switch's name in place of the side panel's. */
    static final TextKey LID = TextKey.of("jsc.assembly.lid", "LID");
    static final TextKey TITLE_CRAFTING = TextKey.of("jsc.assembly.title_crafting", "CC");
    static final TextKey TITLE_CLUSTER_MANAGEMENT = TextKey.of("jsc.assembly.title_cluster_management", "CMC");
    static final TextKey TITLE_MAINFRAME = TextKey.of("jsc.assembly.title_mainframe", "MAINFRAME");
    static final TextKey TITLE_SUBFRAME = TextKey.of("jsc.assembly.title_subframe", "SUBFRAME");
    /** What a Subframe adds to its Mainframe, and its door's switch where a Mainframe has its failover's. */
    static final TextKey ADDS_TO = TextKey.of("jsc.assembly.adds_to", "ADDS TO");
    static final TextKey ADDS_TO_LENDS = TextKey.of("jsc.assembly.adds_to.lends", "Lends %s items per tick to %s.");
    static final TextKey ADDS_TO_NOTHING = TextKey.of("jsc.assembly.adds_to.nothing",
            "Lends nothing now: it needs a Mainframe on its network, running the same engine.");
    static final TextKey ADDS_TO_RUNS = TextKey.of("jsc.assembly.adds_to.runs",
            "Runs the network while its Mainframe is gone.");
    static final TextKey IN_CHARGE = TextKey.of("jsc.assembly.in_charge", "IN CHARGE");
    static final TextKey FRONT_GRILLE = TextKey.of("jsc.assembly.front_grille", "FRONT GRILLE");
    /** Something it adds: "+2", "+8,192". */
    static final TextKey ADDED = TextKey.of("jsc.assembly.added", "+%s");
    /** A Pakard Hyperdome, whose cabinet holds the Mainframe and its standby in two partitions. */
    static final TextKey TITLE_HYPERDOME = TextKey.of("jsc.assembly.hyperdome_partitions", "PAKARD HYPERDOME");
    /* The Hyperdome's two partitions under its board, each in its colour, and which one takes over. */
    static final TextKey PARTITION = TextKey.of("jsc.assembly.partition", "PARTITION %s");
    static final TextKey PARTITION_MAINFRAME = TextKey.of("jsc.assembly.partition_mainframe", "MAINFRAME");
    static final TextKey NPAR = TextKey.of("jsc.assembly.npar", "nPar %s");
    static final TextKey TITLE_WAN_GATEWAY = TextKey.of("jsc.assembly.title_wan_gateway", "WAN GATEWAY");
    static final TextKey TITLE_SERVER = TextKey.of("jsc.assembly.title_server", "SERVER");
    static final TextKey TITLE_RIG = TextKey.of("jsc.assembly.title_rig", "RIG");
    static final TextKey NAME_THIS_RIG = TextKey.of("jsc.assembly.name_this_rig", "Name this rig");
    // The Mining Computer's frame and what its front panel shows.
    static final TextKey SUPPLY = TextKey.of("jsc.assembly.supply", "SUPPLY %s");
    static final TextKey SUPPLIES = TextKey.of("jsc.assembly.supplies", "SUPPLIES");
    static final TextKey SUPPLIES_OF = TextKey.of("jsc.assembly.supplies_of", "%s of %s");
    static final TextKey SUPPLY_GIVES = TextKey.of("jsc.assembly.supply_gives", "Supply %s: %s W of %s W");
    static final TextKey SUPPLY_SHORT = TextKey.of("jsc.assembly.supply_short",
            "Supply %s: asked for %s W, gives %s W");
    static final TextKey SUPPLY_DEAD = TextKey.of("jsc.assembly.supply_dead", "Supply %s has failed");
    static final TextKey SUPPLY_SILENT = TextKey.of("jsc.assembly.supply_silent",
            "Supply %s gives nothing: its cards are off.");
    static final TextKey SUPPLIES_SHARE = TextKey.of("jsc.assembly.supplies_share",
            "The cards are shared among them, from the left. The first feeds the board too.");
    static final TextKey MINING = TextKey.of("jsc.assembly.mining", "MINING");
    static final TextKey HASHRATE = TextKey.of("jsc.assembly.hashrate", "HASHRATE");
    static final TextKey CARDS = TextKey.of("jsc.assembly.cards", "CARDS");
    static final TextKey CARDS_ON_RISERS = TextKey.of("jsc.assembly.cards_on_risers", "%s on %s risers");
    static final TextKey MINE_AT_START = TextKey.of("jsc.assembly.mine_at_start", "MINE AT START");
    static final TextKey SEAT_IN_WORLD = TextKey.of("jsc.assembly.seat_in_world",
            "Seat the cards on the risers in the world, the rig off.");
    static final TextKey TITLE_SUPERCOMPUTER_NODE = TextKey.of("jsc.assembly.title_supercomputer_node",
            "SUPERCOMPUTER NODE");

    // The state pill.
    static final TextKey OFFLINE = TextKey.of("jsc.assembly.offline", "OFFLINE");
    static final TextKey ONLINE = TextKey.of("jsc.assembly.online", "ONLINE");
    static final TextKey READY = TextKey.of("jsc.assembly.ready", "READY");
    /* Its board came out of the chain blank: switched on, only its fans turn. */
    static final TextKey NO_FIRMWARE = TextKey.of("jsc.assembly.no_firmware", "NO FIRMWARE");
    static final TextKey CONFLICT = TextKey.of("jsc.assembly.conflict", "CONFLICT");
    /* A passive failover member: powered and synced, not orchestrating. */
    static final TextKey STANDBY = TextKey.of("jsc.assembly.standby", "STANDBY");
    static final TextKey UNASSEMBLED = TextKey.of("jsc.assembly.unassembled", "UNASSEMBLED");
    static final TextKey ERROR = TextKey.of("jsc.assembly.error", "ERROR");
    static final TextKey WARN = TextKey.of("jsc.assembly.warn", "WARN");

    // The slots.
    static final TextKey CPU = TextKey.of("jsc.assembly.cpu", "CPU");
    static final TextKey RAM = TextKey.of("jsc.assembly.ram", "RAM");
    static final TextKey DISK = TextKey.of("jsc.assembly.disk", "DISK");
    static final TextKey GPU_BASEBOARD = TextKey.of("jsc.assembly.gpu_baseboard", "GPU BASEBOARD");
    static final TextKey VIDEO_MEMORY = TextKey.of("jsc.assembly.video_memory", "VIDEO MEMORY");
    static final TextKey VIDEO_MEMORY_POOLED = TextKey.of("jsc.assembly.video_memory_pooled", "%s pooled");
    static final TextKey GPU = TextKey.of("jsc.assembly.gpu", "GPU");
    static final TextKey PCIE = TextKey.of("jsc.assembly.pcie", "PCIE");

    // The tiles.
    static final TextKey CAPACITY = TextKey.of("jsc.assembly.capacity", "CAPACITY");
    static final TextKey RAM_BUFFER = TextKey.of("jsc.assembly.ram_buffer", "RAM BUFFER");
    static final TextKey QUEUES = TextKey.of("jsc.assembly.queues", "QUEUES");
    static final TextKey GPU_BONUS = TextKey.of("jsc.assembly.gpu_bonus", "GPU BONUS");
    static final TextKey GPU_BONUS_VALUE = TextKey.of("jsc.assembly.gpu_bonus_value", "+%s%% (%s)");
    static final TextKey QUEUE_CPU = TextKey.of("jsc.assembly.queue_cpu", "CPU: %s it/t");
    static final TextKey QUEUE_GPU = TextKey.of("jsc.assembly.queue_gpu", "GPU %s - %s: %s it/t");
    static final TextKey QUEUE_HELD = TextKey.of("jsc.assembly.queue_held",
            "A card's queue runs at most at the CPU's speed, and no faster than the card");
    static final TextKey ITEMS_PER_TICK = TextKey.of("jsc.assembly.items_per_tick", "it/t");
    static final TextKey ITEMS = TextKey.of("jsc.assembly.items", "it");
    static final TextKey NETWORK = TextKey.of("jsc.assembly.network", "NETWORK");
    static final TextKey GRAPHICS = TextKey.of("jsc.assembly.graphics", "GRAPHICS");
    static final TextKey LINK_ROW = TextKey.of("jsc.assembly.link_row", "%s X%s");
    // The bridge across linked graphics cards, as its tooltip in its seat tells it.
    static final TextKey BRIDGE_LINKS_TWO = TextKey.of("jsc.assembly.bridge_links_two", "Links two %s");
    static final TextKey BRIDGE_LINKS_THREE = TextKey.of("jsc.assembly.bridge_links_three", "Links three %s");
    static final TextKey BRIDGE_LINKS_FOUR = TextKey.of("jsc.assembly.bridge_links_four", "Links four %s");
    static final TextKey BRIDGE_GAIN = TextKey.of("jsc.assembly.bridge_gain", "One card to the machine: %s");
    static final TextKey VRAM_MIRRORED = TextKey.of("jsc.assembly.vram_mirrored", "VRAM mirrored: %s GB, not %s");
    static final TextKey VRAM_POOLED = TextKey.of("jsc.assembly.vram_pooled", "VRAM pooled: %s GB");
    static final TextKey BRIDGE_DRAW = TextKey.of("jsc.assembly.bridge_draw", "Draws as the cards draw");
    static final TextKey BRIDGE_IDLE = TextKey.of("jsc.assembly.bridge_idle", "Links no cards as they sit");
    /* Tridex's SLI: the two cards share the picture line by line, the 2D card handing its picture on through them. */
    static final TextKey BRIDGE_SLI_LINES = TextKey.of("jsc.assembly.bridge_sli_lines",
            "Two %s: each draws every other line, %s");
    static final TextKey BRIDGE_SLI_PASSTHROUGH = TextKey.of("jsc.assembly.bridge_sli_passthrough",
            "The VGA card passes its picture through them");
    static final TextKey LINKED = TextKey.of("jsc.assembly.linked", "LINKED");
    // What the power draws (DRAW, below): the parts against the supply's rating, and what that takes from the line.
    static final TextKey NO_POWER = TextKey.of("jsc.assembly.no_power", "NO POWER");
    /** The DRAW readout of a machine whose supply has failed. */
    static final TextKey DRAW_FAILED = TextKey.of("jsc.assembly.draw_failed", "FAILED");
    static final TextKey DRAW_PARTS = TextKey.of("jsc.assembly.draw_parts", "Parts: %s W of %s W (%s%%)");
    static final TextKey DRAW_LINE = TextKey.of("jsc.assembly.draw_line", "From the line: %s W = %s FE/t");
    static final TextKey DRAW_SUPPLY = TextKey.of("jsc.assembly.draw_supply", "%s, %s%% efficient");
    static final TextKey DRAW_NONE = TextKey.of("jsc.assembly.draw_none",
            "No energy reaches it: J's Energy or FE, by cable");
    static final TextKey ONE_SERVER = TextKey.of("jsc.assembly.one_server", "%s server");
    static final TextKey SERVERS = TextKey.of("jsc.assembly.servers", "%s servers");
    static final TextKey CRAFT = TextKey.of("jsc.assembly.craft", "CRAFT");
    static final TextKey NO_CARD = TextKey.of("jsc.assembly.no_card", "NO CARD");
    static final TextKey RECIPE_ROM = TextKey.of("jsc.assembly.recipe_rom", "RECIPE ROM");
    static final TextKey OF = TextKey.of("jsc.assembly.of", "%s / %s");

    // The Mainframe's operations.
    static final TextKey QUEUED = TextKey.of("jsc.assembly.queued", "QUEUED");
    static final TextKey RUNNING = TextKey.of("jsc.assembly.running", "RUNNING");
    static final TextKey DONE = TextKey.of("jsc.assembly.done", "DONE");

    // The Server's assembly.
    static final TextKey ORCHESTRATION = TextKey.of("jsc.assembly.orchestration", "ORCHESTRATION");
    static final TextKey RAM_BUFFER_SHORT = TextKey.of("jsc.assembly.ram_buffer_short", "RAM BUF");
    static final TextKey DRAW = TextKey.of("jsc.assembly.draw", "DRAW");
    static final TextKey DRAW_OF = TextKey.of("jsc.assembly.draw_of", "%s / %s W");
    static final TextKey NO_WATTS = TextKey.of("jsc.assembly.no_watts", "-- W");
    static final TextKey POWER = TextKey.of("jsc.assembly.power", "POWER");
    static final TextKey STORAGE = TextKey.of("jsc.assembly.storage", "STORAGE");
    static final TextKey DRIVES_IN_BAYS = TextKey.of("jsc.assembly.drives_in_bays", "drives mount in the rack bays");
    /* A rack server's own bays at its front: how many hold a drive, and where they go. */
    static final TextKey DRIVES = TextKey.of("jsc.assembly.drives", "DRIVES");
    static final TextKey DRIVES_COUNT = TextKey.of("jsc.assembly.drives_count", "%s / %s");
    static final TextKey DRIVES_TRAVEL = TextKey.of("jsc.assembly.drives_travel",
            "Its drives go with it, into the bays of the rack or tank it is mounted in");
    static final TextKey DRIVES_IN_FLOOR_BAYS = TextKey.of("jsc.assembly.drives_in_floor_bays",
            "drives mount in its Floor Server's bays");
    static final TextKey INSERT_TO_BEGIN =
            TextKey.of("jsc.assembly.insert_to_begin", "Insert a motherboard and PSU to begin");
    static final TextKey ALL_CHECKS_PASSED = TextKey.of("jsc.assembly.all_checks_passed", "All checks passed");
    static final TextKey CARD_IDLE = TextKey.of("jsc.assembly.card_idle",
            "%s does nothing: no free slot of the board takes it");
    /** Said to an AI Server whose own supply falls short of its cards: what in its rack feeds it. */
    static final TextKey SHELF_FEEDS = TextKey.of("jsc.assembly.shelf_feeds",
            "A Power Shelf in its AI Rack feeds it in full");
    static final TextKey MORE = TextKey.of("jsc.assembly.more", "+%s more");

    // The case: which way it faces, what its top row seats, the board's bus.
    static final TextKey REAR = TextKey.of("jsc.assembly.rear", "REAR");
    static final TextKey FRONT = TextKey.of("jsc.assembly.front", "FRONT");
    static final TextKey DIMM = TextKey.of("jsc.assembly.dimm", "DIMM");
    static final TextKey SIMM = TextKey.of("jsc.assembly.simm", "SIMM");
    static final TextKey BUS_ISA = TextKey.of("jsc.assembly.bus_isa", "ISA");
    static final TextKey BUS_PCI = TextKey.of("jsc.assembly.bus_pci", "PCI");
    static final TextKey BUS_SBUS = TextKey.of("jsc.assembly.bus_sbus", "SBus");

    // The front panel and the service panel.
    static final TextKey AUTO_START = TextKey.of("jsc.assembly.auto_start", "AUTO START");
    static final TextKey SIDE_PANEL = TextKey.of("jsc.assembly.side_panel", "SIDE PANEL");
    static final TextKey FAILOVER = TextKey.of("jsc.assembly.failover", "FAILOVER");
    static final TextKey LINES = TextKey.of("jsc.assembly.lines", "LINES");
    static final TextKey LINES_UP = TextKey.of("jsc.assembly.lines_up", "%s / %s UP");
    static final TextKey OPERATIONS = TextKey.of("jsc.assembly.operations", "OPERATIONS");
    static final TextKey LAMP_POWER = TextKey.of("jsc.assembly.lamp_power", "PWR");
    static final TextKey LAMP_DISK = TextKey.of("jsc.assembly.lamp_disk", "DISK");
    static final TextKey LAMP_NETWORK = TextKey.of("jsc.assembly.lamp_network", "NET");
    static final TextKey NOT_A_COMPUTER = TextKey.of("jsc.assembly.not_a_computer", "Not a computer yet");
    static final TextKey NEEDS_PARTS = TextKey.of("jsc.assembly.needs_parts",
            "Needs a board, a CPU, RAM, a disk and a PSU");
    static final TextKey THEN_SWITCH_ON = TextKey.of("jsc.assembly.then_switch_on", "Then press to switch on");
    static final TextKey AUTO_KEEPS_ON = TextKey.of("jsc.assembly.auto_keeps_on",
            "Auto start keeps it on: switch auto start off to switch it off here");
    static final TextKey CHECKS = TextKey.of("jsc.assembly.checks", "CHECKS");
    static final TextKey IN_THE_RACK = TextKey.of("jsc.assembly.in_the_rack", "in the rack");
    static final TextKey IN_ITS_FRONT = TextKey.of("jsc.assembly.in_its_front", "in its front");
    /* What the Crafting Card comes to, and its two stats: how many stages it runs at once, and how much faster. */
    static final TextKey CRAFT_RATE = TextKey.of("jsc.assembly.craft_rate", "%s items/s");
    static final TextKey CRAFT_THREADS = TextKey.of("jsc.assembly.craft_threads.long",
            "Its cards run %s stages at once, each at x%s of its processor's speed");
    static final TextKey CRAFT_SPEED = TextKey.of("jsc.assembly.craft_speed", "%s items a second of its era's parts");
    static final TextKey RAM_BUFFER_LINE = TextKey.of("jsc.assembly.ram_buffer_line", "RAM buffer: %s it");
    static final TextKey CLUSTERS_SHORT = TextKey.of("jsc.assembly.clusters_short", "CLUSTERS");
    static final TextKey IN_REACH = TextKey.of("jsc.assembly.in_reach", "%s in reach");
    static final TextKey NONE = TextKey.of("jsc.assembly.none", "none");
    static final TextKey INSTALLED = TextKey.of("jsc.assembly.installed", "installed");
    static final TextKey NOT_INSTALLED = TextKey.of("jsc.assembly.not_installed", "not installed");

    // The case's two faces, and what the cooling face reads (computers/docs/design/temperature.md).
    static final TextKey FACE_BOARD = TextKey.of("jsc.assembly.face_board", "BOARD");
    static final TextKey FACE_COOLING = TextKey.of("jsc.assembly.face_cooling", "COOLING");
    static final TextKey COOLER = TextKey.of("jsc.assembly.cooler", "COOLER");
    static final TextKey COOLERS = TextKey.of("jsc.assembly.coolers", "COOLERS");
    static final TextKey TOP = TextKey.of("jsc.assembly.top", "TOP");
    static final TextKey TEMP = TextKey.of("jsc.assembly.temp", "TEMP");
    static final TextKey HEAT = TextKey.of("jsc.assembly.heat", "HEAT");
    static final TextKey BUDGET = TextKey.of("jsc.assembly.budget", "BUDGET");
    static final TextKey CABINET = TextKey.of("jsc.assembly.cabinet", "CABINET");
    static final TextKey AMBIENT = TextKey.of("jsc.assembly.ambient", "AMBIENT");
    static final TextKey CLOCK = TextKey.of("jsc.assembly.clock", "CLOCK");
    static final TextKey THROTTLED = TextKey.of("jsc.assembly.throttled", "THROTTLED");
    static final TextKey DEGREES = TextKey.of("jsc.assembly.degrees", "%s °C");
    static final TextKey WATTS = TextKey.of("jsc.assembly.watts", "%s W");
    static final TextKey PERCENT = TextKey.of("jsc.assembly.percent", "%s%%");
    static final TextKey TEMP_FULL = TextKey.of("jsc.assembly.temp_full", "%s °C: full speed");
    static final TextKey TEMP_FADING = TextKey.of("jsc.assembly.temp_fading", "%s °C: its boost fades, %s%% clock");
    static final TextKey TEMP_THROTTLED = TextKey.of("jsc.assembly.temp_throttled", "%s °C: throttled to %s%%");
    static final TextKey TEMP_LOAD = TextKey.of("jsc.assembly.temp_load", "Heat: %s W of a %s W budget");
    static final TextKey NO_COOLER = TextKey.of("jsc.assembly.no_cooler", "No cooler on the processor");
    static final TextKey NO_COOLERS = TextKey.of("jsc.assembly.no_coolers", "No cooler on %s processors");
    static final TextKey NO_FANS = TextKey.of("jsc.assembly.no_fans", "No case fans");
    static final TextKey OPEN_COOLING = TextKey.of("jsc.assembly.open_cooling", "Open COOLING to fit them");
    /* What an empty cooler seat over a processor says: it heats by itself, whatever the case takes away. */
    static final TextKey BARE_SEAT = TextKey.of("jsc.assembly.bare_seat", "No cooler on processor %s");
    static final TextKey BARE_HEATS = TextKey.of("jsc.assembly.bare_heats", "Under load it heats by itself,");
    static final TextKey BARE_WHATEVER = TextKey.of("jsc.assembly.bare_whatever", "whatever the case takes away:");
    static final TextKey BARE_LIMITS = TextKey.of("jsc.assembly.bare_limits", "from 90 °C it slows, at 100 °C");
    static final TextKey BARE_STOPS = TextKey.of("jsc.assembly.bare_stops", "the machine stops.");
    static final TextKey SEAT_COOLER = TextKey.of("jsc.assembly.seat_cooler", "Seat a cooler here.");
    static final TextKey SLOT_LONG = TextKey.of("jsc.assembly.slot_long", "%s slot, %s long");
    static final TextKey SLOT_WIRED = TextKey.of("jsc.assembly.slot_wired", "Wired %s");
    static final TextKey SLOT_SHARES = TextKey.of("jsc.assembly.slot_shares", "Shares lanes with slot %s:");
    static final TextKey SLOT_SHARES_BOTH = TextKey.of("jsc.assembly.slot_shares_both", "a card here puts both at %s");
    static final TextKey SLOT_RISER = TextKey.of("jsc.assembly.slot_riser", "Takes a card of any width on a riser");
    static final TextKey TOO_HOT = TextKey.of("jsc.assembly.too_hot", "Too hot to start after a thermal trip");
    static final TextKey COOLS_TO = TextKey.of("jsc.assembly.cools_to", "It starts again below %s °C: now %s °C");
    static final TextKey RADIATOR_TOP = TextKey.of("jsc.assembly.radiator_top", "Radiator: top, two fan seats");
    static final TextKey RADIATOR_FRONT = TextKey.of("jsc.assembly.radiator_front", "Radiator: front, two fan seats");
    static final TextKey SEAT_REAR = TextKey.of("jsc.assembly.seat_rear", "Rear fan seat");
    static final TextKey SEAT_TOP = TextKey.of("jsc.assembly.seat_top", "Top fan seat");
    static final TextKey SEAT_FRONT = TextKey.of("jsc.assembly.seat_front", "Front fan seat");
    static final TextKey TAKES_AWAY = TextKey.of("jsc.assembly.takes_away", "Takes away %s W");
    static final TextKey CABINET_TIP = TextKey.of("jsc.assembly.cabinet_tip",
            "The cabinet takes away %s W on its own, beside its coolers");

    // The Cluster Management Computer's readouts.
    static final TextKey NO_INTERFACE_CARD = TextKey.of("jsc.assembly.no_interface_card", "no interface card");
    /* Supercomputers, datacenters and HPC lanes in reach. */
    static final TextKey CLUSTERS = TextKey.of("jsc.assembly.clusters", "%s SC · %s DC · %s lanes");
    static final TextKey MANAGEMENT = TextKey.of("jsc.assembly.management", "MANAGEMENT");

    private AssemblyTexts() {
    }
}
