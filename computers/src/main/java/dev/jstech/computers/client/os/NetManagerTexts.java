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
 * What the Network Manager's pages say: the places in its rail, the first page, the machines, the maps, the Operations,
 * the services, the log, the figures and the hardware. The names of machines, items and programs are data.
 */
@TextHolder
final class NetManagerTexts {

    // The rail, its groups and the names Frames XP gives them.
    static final TextKey OVERVIEW = TextKey.of("jsc.net_manager.page.overview", "Overview");
    static final TextKey DEVICES = TextKey.of("jsc.net_manager.page.devices", "Devices");
    static final TextKey MAP = TextKey.of("jsc.net_manager.page.map", "Map");
    static final TextKey OPERATIONS = TextKey.of("jsc.net_manager.page.operations", "Operations");
    static final TextKey SERVICES = TextKey.of("jsc.net_manager.page.services", "Services");
    static final TextKey LOG = TextKey.of("jsc.net_manager.page.log", "Log");
    static final TextKey STATS = TextKey.of("jsc.net_manager.page.stats", "Stats");
    static final TextKey ADDRESSING = TextKey.of("jsc.net_manager.page.addressing", "Addressing");
    static final TextKey WIRELESS = TextKey.of("jsc.net_manager.page.wireless", "Wireless");
    static final TextKey HARDWARE = TextKey.of("jsc.net_manager.page.hardware", "Hardware");
    static final TextKey GROUP_NETWORK = TextKey.of("jsc.net_manager.group.network", "Network");
    static final TextKey GROUP_WORK = TextKey.of("jsc.net_manager.group.work", "Work");
    static final TextKey GROUP_SETUP = TextKey.of("jsc.net_manager.group.setup", "Setup");
    static final TextKey XP_NETWORK = TextKey.of("jsc.net_manager.xp.network", "This network");
    static final TextKey XP_WORK = TextKey.of("jsc.net_manager.xp.work", "Its work");
    static final TextKey XP_SETUP = TextKey.of("jsc.net_manager.xp.setup", "Setting it up");
    static final CountText MACHINES = new CountText(
            TextKey.of("jsc.net_manager.machines.one", "%s machine"),
            TextKey.of("jsc.net_manager.machines", "%s machines"));
    static final TextKey UNNAMED_NETWORK = TextKey.of("jsc.net_manager.unnamed_network", "Network %s");
    // Words several pages share.
    static final TextKey PERCENT = TextKey.of("jsc.net_manager.percent", "%s%%");
    static final TextKey PER_TICK = TextKey.of("jsc.net_manager.per_tick", "%s it/t");
    static final TextKey USED_PER_TICK = TextKey.of("jsc.net_manager.used_per_tick", "%s of %s it/t");
    static final TextKey USED_ITEMS = TextKey.of("jsc.net_manager.used_items", "%s of %s items");
    static final TextKey DAY_AT = TextKey.of("jsc.net_manager.day_at", "day %s, %s");
    static final TextKey FIND_MACHINE = TextKey.of("jsc.net_manager.find_machine", "Find a machine");
    static final TextKey UP = TextKey.of("jsc.net_manager.up", "Up");
    static final TextKey DOWN = TextKey.of("jsc.net_manager.down", "Down");
    static final TextKey BUSY = TextKey.of("jsc.net_manager.busy", "Busy");
    static final TextKey UP_FOR = TextKey.of("jsc.net_manager.up_for", "Up %s");
    static final TextKey UP_DAYS = TextKey.of("jsc.net_manager.up_days", "%sd %sh");
    static final TextKey UP_MANY_DAYS = TextKey.of("jsc.net_manager.up_many_days", "%sd");
    static final TextKey UP_HOURS = TextKey.of("jsc.net_manager.up_hours", "%sh");
    static final TextKey DOWN_SINCE = TextKey.of("jsc.net_manager.down_since", "Down since day %s");
    static final TextKey RENAME = TextKey.of("jsc.net_manager.rename", "Rename");
    // The first page.
    static final TextKey WELL = TextKey.of("jsc.net_manager.overview.well", "%s is working well");
    static final TextKey WANTS_A_HAND = TextKey.of("jsc.net_manager.overview.wants_a_hand", "%s wants a hand");
    static final TextKey SENTENCES = TextKey.of("jsc.net_manager.overview.sentences", "%s %s");
    static final CountText ALL_UP = new CountText(
            TextKey.of("jsc.net_manager.overview.all_up.one", "%s machine, and it is up."),
            TextKey.of("jsc.net_manager.overview.all_up", "%s machines, all of them up."));
    static final CountText SOME_DOWN = new CountText(
            TextKey.of("jsc.net_manager.overview.some_down.one", "%2$s machines, one of them down."),
            TextKey.of("jsc.net_manager.overview.some_down", "%2$s machines, %1$s of them down."));
    static final TextKey NOTHING_TO_LOOK_AT = TextKey.of("jsc.net_manager.overview.nothing_to_look_at",
            "Nothing to look at.");
    static final CountText TO_LOOK_AT_COUNT = new CountText(
            TextKey.of("jsc.net_manager.overview.to_look_at_count.one", "One thing to look at."),
            TextKey.of("jsc.net_manager.overview.to_look_at_count", "%s things to look at."));
    static final TextKey ORCHESTRATION = TextKey.of("jsc.net_manager.overview.orchestration", "Orchestration");
    static final TextKey STORAGE = TextKey.of("jsc.net_manager.overview.storage", "Storage");
    static final TextKey TRAFFIC = TextKey.of("jsc.net_manager.overview.traffic", "Traffic");
    static final TextKey POWER = TextKey.of("jsc.net_manager.overview.power", "Power");
    static final TextKey TRAFFIC_HOUR = TextKey.of("jsc.net_manager.overview.traffic_hour", "Traffic, the last hour");
    static final TextKey ITEMS = TextKey.of("jsc.net_manager.overview.items", "Items");
    static final TextKey CRAFTING = TextKey.of("jsc.net_manager.overview.crafting", "Crafting");
    static final TextKey FILES = TextKey.of("jsc.net_manager.overview.files", "Files");
    static final TextKey HOUR_AGO = TextKey.of("jsc.net_manager.overview.hour_ago", "an hour ago");
    static final TextKey NOW = TextKey.of("jsc.net_manager.overview.now", "now");
    static final TextKey TO_LOOK_AT = TextKey.of("jsc.net_manager.overview.to_look_at", "To look at");
    static final TextKey ALL_IS_WELL = TextKey.of("jsc.net_manager.overview.all_is_well",
            "Everything is as it should be.");
    static final TextKey RUNNING_NOW = TextKey.of("jsc.net_manager.overview.running_now", "Running now");
    static final CountText ALL_OPERATIONS = new CountText(
            TextKey.of("jsc.net_manager.overview.all_operations.one", "The one Operation"),
            TextKey.of("jsc.net_manager.overview.all_operations", "All %s Operations"));
    static final TextKey NOTHING_RUNS = TextKey.of("jsc.net_manager.overview.nothing_runs", "Nothing is running.");
    static final TextKey BUSIEST = TextKey.of("jsc.net_manager.overview.busiest", "Busiest machines");
    static final TextKey BY_ON = TextKey.of("jsc.net_manager.overview.by_on", "by %s, on %s");
    static final TextKey BY = TextKey.of("jsc.net_manager.overview.by", "by %s");
    // What wants a hand, what it says under that, and what to do about it.
    static final TextKey IS_DOWN = TextKey.of("jsc.net_manager.issue.down", "%s is down");
    static final TextKey HAS_NO_POWER = TextKey.of("jsc.net_manager.issue.supply_failed",
            "The power supply of %s failed");
    static final TextKey PUT_ANOTHER_SUPPLY = TextKey.of("jsc.net_manager.issue.put_another_supply",
            "Off until another is put in");
    static final TextKey HAS_NO_SYSTEM = TextKey.of("jsc.net_manager.issue.no_system", "%s has no system");
    static final TextKey INSTALL_A_SYSTEM = TextKey.of("jsc.net_manager.issue.install_a_system",
            "It keeps nothing until one is installed");
    static final TextKey HAS_NO_LINK = TextKey.of("jsc.net_manager.issue.no_link", "%s lost the network");
    static final TextKey SHARES_NAME = TextKey.of("jsc.net_manager.issue.same_name", "Two machines are %s");
    static final TextKey STORAGE_IS_FULL = TextKey.of("jsc.net_manager.issue.storage_full", "Storage is at %s%%");
    static final TextKey IS_BUSY = TextKey.of("jsc.net_manager.issue.busy", "%s is at %s%% CPU");
    static final TextKey CERTIFICATE_OF = TextKey.of("jsc.net_manager.issue.certificate", "Certificate of %s");
    static final TextKey SINCE = TextKey.of("jsc.net_manager.issue.since", "Since %s");
    static final TextKey SINCE_BEFORE = TextKey.of("jsc.net_manager.issue.since_before", "Since before the world opened");
    static final TextKey NAMES_ANSWER_ONE = TextKey.of("jsc.net_manager.issue.names_answer_one",
            "Only one of them answers");
    static final TextKey ROOM_RUNS_OUT = TextKey.of("jsc.net_manager.issue.room_runs_out", "New items may not fit");
    static final CountText FOR_MINUTES = new CountText(
            TextKey.of("jsc.net_manager.issue.for_minutes.one", "For the last minute"),
            TextKey.of("jsc.net_manager.issue.for_minutes", "For the last %s minutes"));
    static final CountText RUNS_OUT_IN = new CountText(
            TextKey.of("jsc.net_manager.issue.runs_out_in.one", "Runs out tomorrow"),
            TextKey.of("jsc.net_manager.issue.runs_out_in", "Runs out in %s days"));
    static final TextKey RAN_OUT = TextKey.of("jsc.net_manager.issue.ran_out", "It ran out");
    static final TextKey SHOW_IT = TextKey.of("jsc.net_manager.issue.show_it", "Show it");
    static final TextKey OPEN_HARDWARE = TextKey.of("jsc.net_manager.issue.open_hardware", "Hardware");
    static final TextKey RENEW = TextKey.of("jsc.net_manager.issue.renew", "Renew");
    // The machines.
    static final TextKey ALL_COUNT = TextKey.of("jsc.net_manager.devices.all", "All %s");
    static final TextKey UP_COUNT = TextKey.of("jsc.net_manager.devices.up", "Up %s");
    static final TextKey DOWN_COUNT = TextKey.of("jsc.net_manager.devices.down", "Down %s");
    static final TextKey GROUPED = TextKey.of("jsc.net_manager.devices.grouped", "Grouped by kind");
    static final TextKey MACHINE = TextKey.of("jsc.net_manager.devices.machine", "Machine");
    static final TextKey ADDRESS = TextKey.of("jsc.net_manager.devices.address", "Address");
    static final TextKey CPU = TextKey.of("jsc.net_manager.devices.cpu", "CPU");
    static final TextKey MEMORY = TextKey.of("jsc.net_manager.devices.memory", "Memory");
    static final TextKey SYSTEM = TextKey.of("jsc.net_manager.devices.system", "System");
    static final TextKey RUNS = TextKey.of("jsc.net_manager.devices.runs", "Runs");
    static final TextKey RACK = TextKey.of("jsc.net_manager.devices.rack", "Rack");
    static final TextKey RACK_PLACE = TextKey.of("jsc.net_manager.devices.rack_place", "place %s");
    static final TextKey LINK = TextKey.of("jsc.net_manager.devices.link", "Link");
    static final TextKey PLACE = TextKey.of("jsc.net_manager.devices.place", "Place");
    static final TextKey CONNECT = TextKey.of("jsc.net_manager.devices.connect", "Connect");
    static final TextKey ON_THE_MAP = TextKey.of("jsc.net_manager.devices.on_the_map", "On the map");
    static final TextKey FIX_IP = TextKey.of("jsc.net_manager.devices.fix_ip", "Fix IP");
    static final TextKey PICK_ONE = TextKey.of("jsc.net_manager.devices.pick_one", "Click a machine to see it here.");
    static final TextKey NONE_FOUND = TextKey.of("jsc.net_manager.devices.none_found", "No machine is called that.");
    static final TextKey KIND_FRAMES = TextKey.of("jsc.net_manager.kind.frames", "Mainframe and Subframes");
    static final TextKey KIND_SERVERS = TextKey.of("jsc.net_manager.kind.servers", "Servers");
    static final TextKey KIND_CRAFTING = TextKey.of("jsc.net_manager.kind.crafting", "Crafting");
    static final TextKey KIND_COMPUTERS = TextKey.of("jsc.net_manager.kind.computers", "Personal computers");
    static final TextKey KIND_WIRELESS = TextKey.of("jsc.net_manager.kind.wireless", "Wireless");
    static final TextKey KIND_OUTSIDE = TextKey.of("jsc.net_manager.kind.outside", "Outside");
    // The kinds of machine, one of them.
    static final TextKey ONE_MAINFRAME = TextKey.of("jsc.net_manager.one.mainframe", "Mainframe");
    static final TextKey ONE_SUBFRAME = TextKey.of("jsc.net_manager.one.subframe", "Subframe");
    static final TextKey ONE_SERVER = TextKey.of("jsc.net_manager.one.server", "Server");
    static final TextKey ONE_COMPUTER = TextKey.of("jsc.net_manager.one.computer", "Personal computer");
    static final TextKey ONE_CRAFTING = TextKey.of("jsc.net_manager.one.crafting", "Crafting Computer");
    static final TextKey ONE_SUPERCOMPUTER = TextKey.of("jsc.net_manager.one.supercomputer", "Supercomputer");
    static final TextKey ONE_CLUSTER = TextKey.of("jsc.net_manager.one.cluster", "Cluster Manager");
    static final TextKey ONE_ACCESS_POINT = TextKey.of("jsc.net_manager.one.access_point", "Access Point");
    static final TextKey ONE_PORTABLE = TextKey.of("jsc.net_manager.one.portable", "Portable");
    static final TextKey ONE_GATEWAY = TextKey.of("jsc.net_manager.one.gateway", "WAN Gateway");
    // The Operations.
    static final TextKey RUNNING_COUNT = TextKey.of("jsc.net_manager.operations.running", "Running %s");
    static final TextKey WAITING_COUNT = TextKey.of("jsc.net_manager.operations.waiting", "Waiting %s");
    static final TextKey DONE_COUNT = TextKey.of("jsc.net_manager.operations.done", "Done today %s");
    static final TextKey FAILED_COUNT = TextKey.of("jsc.net_manager.operations.failed", "Failed %s");
    static final TextKey FIND_OPERATION = TextKey.of("jsc.net_manager.operations.find", "Find one");
    static final TextKey QUEUES = TextKey.of("jsc.net_manager.operations.queues", "Queues");
    static final TextKey QUEUES_ABOUT = TextKey.of("jsc.net_manager.operations.queues_about",
            "The processor and each graphics card take one Operation at a time.");
    static final TextKey GPU = TextKey.of("jsc.net_manager.operations.gpu", "GPU %s");
    static final TextKey LANE_FREE = TextKey.of("jsc.net_manager.operations.lane_free", "Free");
    static final TextKey OPERATION = TextKey.of("jsc.net_manager.operations.operation", "Operation");
    static final TextKey ASKED_BY = TextKey.of("jsc.net_manager.operations.asked_by", "Asked by");
    static final TextKey WHERE = TextKey.of("jsc.net_manager.operations.where", "Where");
    static final TextKey PROGRESS = TextKey.of("jsc.net_manager.operations.progress", "Progress");
    static final TextKey LEFT = TextKey.of("jsc.net_manager.operations.left", "Left");
    static final TextKey SECONDS_LEFT = TextKey.of("jsc.net_manager.operations.seconds_left", "%s s");
    static final TextKey MINUTES_LEFT = TextKey.of("jsc.net_manager.operations.minutes_left", "%s min");
    static final TextKey IS_WAITING = TextKey.of("jsc.net_manager.operations.is_waiting", "waiting");
    static final TextKey NONE_OF_THESE = TextKey.of("jsc.net_manager.operations.none", "None of these.");
    static final TextKey DONE_AND_TO_GO = TextKey.of("jsc.net_manager.operations.done_and_to_go",
            "%s: %s done, %s to go");
    static final TextKey SEE_THE_PLAN = TextKey.of("jsc.net_manager.operations.see_the_plan", "See it whole");
    static final TextKey CANCEL = TextKey.of("jsc.net_manager.operations.cancel", "Cancel");
    // The services.
    static final TextKey FIND_SERVICE = TextKey.of("jsc.net_manager.services.find", "Find a service");
    static final CountText SERVICE_COUNT = new CountText(
            TextKey.of("jsc.net_manager.services.count.one", "One service"),
            TextKey.of("jsc.net_manager.services.count", "%s services on %s machines"));
    static final TextKey NO_SERVICES = TextKey.of("jsc.net_manager.services.none",
            "No machine of this network runs a service.");
    static final TextKey ON_MACHINE = TextKey.of("jsc.net_manager.services.on_machine", "on %s");
    static final TextKey ON_MACHINE_PORT = TextKey.of("jsc.net_manager.services.on_machine_port", "on %s, port %s");
    static final TextKey SERVICE_ON = TextKey.of("jsc.net_manager.services.on", "On");
    static final TextKey SERVICE_STOPPED = TextKey.of("jsc.net_manager.services.stopped", "Stopped");
    static final TextKey PLANS_THE_WORK = TextKey.of("jsc.net_manager.services.plans_the_work",
            "plans the network's work");
    static final TextKey START = TextKey.of("jsc.net_manager.services.start", "Start");
    static final TextKey STOP = TextKey.of("jsc.net_manager.services.stop", "Stop");
    static final TextKey MANAGE = TextKey.of("jsc.net_manager.services.manage", "Manage");
    static final TextKey BACK_TO_ALL = TextKey.of("jsc.net_manager.services.back_to_all", "All services");
    // The log.
    static final TextKey EVERYTHING = TextKey.of("jsc.net_manager.log.everything", "Everything");
    static final TextKey TROUBLE_COUNT = TextKey.of("jsc.net_manager.log.trouble", "Trouble %s");
    static final TextKey LOG_OPERATIONS = TextKey.of("jsc.net_manager.log.operations", "Operations");
    static final TextKey FIND_IN_LOG = TextKey.of("jsc.net_manager.log.find", "Find in the log");
    static final TextKey SAVE_AS = TextKey.of("jsc.net_manager.log.save_as", "Save as..");
    static final TextKey TODAY = TextKey.of("jsc.net_manager.log.today", "Today, day %s");
    static final TextKey ON_DAY = TextKey.of("jsc.net_manager.log.on_day", "Day %s");
    static final TextKey BEFORE_DAYS = TextKey.of("jsc.net_manager.log.before_days", "Before the log kept the day");
    static final TextKey LOG_IS_EMPTY = TextKey.of("jsc.net_manager.log.empty", "Nothing has happened here yet.");
    static final TextKey NOTHING_LOGGED =TextKey.of("jsc.net_manager.log.nothing", "Nothing in the log is like that.");
    // The figures.
    static final TextKey LAST_HOUR = TextKey.of("jsc.net_manager.stats.last_hour", "Last hour");
    static final TextKey LAST_DAY = TextKey.of("jsc.net_manager.stats.last_day", "Last day");
    static final TextKey LAST_WEEK = TextKey.of("jsc.net_manager.stats.last_week", "Last 7 days");
    static final TextKey BY_KIND = TextKey.of("jsc.net_manager.stats.by_kind", "Operations by kind");
    static final TextKey OTHERS = TextKey.of("jsc.net_manager.stats.others", "Others");
    static final TextKey EACH_HOUR = TextKey.of("jsc.net_manager.stats.each_hour", "Operations each hour");
    static final TextKey MOST_ASKED = TextKey.of("jsc.net_manager.stats.most_asked", "Most asked for");
    static final TextKey ORCHESTRATION_USED = TextKey.of("jsc.net_manager.stats.orchestration_used",
            "Orchestration used");
    static final TextKey PEAK_AT = TextKey.of("jsc.net_manager.stats.peak_at", "%s at once, at %s");
    static final TextKey FINISHED = TextKey.of("jsc.net_manager.stats.finished", "Finished");
    static final TextKey FELL_SHORT = TextKey.of("jsc.net_manager.stats.fell_short", "Failed or in part");
    static final TextKey AVERAGE_WAIT = TextKey.of("jsc.net_manager.stats.average_wait", "Waited, on average");
    static final TextKey AVERAGE_RUN = TextKey.of("jsc.net_manager.stats.average_run", "Ran, on average");
    static final TextKey SECONDS = TextKey.of("jsc.net_manager.stats.seconds", "%s s");
    static final TextKey NOTHING_COUNTED = TextKey.of("jsc.net_manager.stats.nothing",
            "No Operation ran in that time.");
    // The hardware.
    static final TextKey WHAT_IT_CAN_DO = TextKey.of("jsc.net_manager.hardware.what_it_can_do",
            "What the whole network can do");
    static final TextKey ADDED_UP = TextKey.of("jsc.net_manager.hardware.added_up",
            "Everything your machines add up to, and how much of it is in use.");
    static final TextKey CRAFTS_AT_ONCE = TextKey.of("jsc.net_manager.hardware.crafts_at_once", "%s of %s at once");
    static final TextKey INDEX_MEMORY = TextKey.of("jsc.net_manager.hardware.index_memory", "Memory for the index");
    static final TextKey BUFFER = TextKey.of("jsc.net_manager.hardware.buffer", "Memory for moving items");
    static final TextKey OPTICAL = TextKey.of("jsc.net_manager.hardware.optical", "Fibre links");
    static final TextKey OPTICAL_UP = TextKey.of("jsc.net_manager.hardware.optical_up", "%s of %s up");
    static final TextKey USED_OF = TextKey.of("jsc.net_manager.hardware.used_of", "%s of %s");
    static final CountText WITH_QUEUES = new CountText(
            TextKey.of("jsc.net_manager.hardware.with_queues.one", "%s, in one queue"),
            TextKey.of("jsc.net_manager.hardware.with_queues", "%s, in %s queues"));
    static final CountText IN_DISKS = new CountText(
            TextKey.of("jsc.net_manager.hardware.in_servers.one", "in %s server"),
            TextKey.of("jsc.net_manager.hardware.in_servers", "in %s servers"));
    static final TextKey SLOWEST_LINK = TextKey.of("jsc.net_manager.hardware.slowest", "the slowest is %s's");
    static final CountText FROM_MACHINES = new CountText(
            TextKey.of("jsc.net_manager.hardware.from_machines.one", "from %s machine"),
            TextKey.of("jsc.net_manager.hardware.from_machines", "from %s machines"));
    static final TextKey WHAT_THERE_IS = TextKey.of("jsc.net_manager.hardware.what_there_is", "What there is");
    static final TextKey MANY_MAINFRAME = TextKey.of("jsc.net_manager.many.mainframe", "Mainframe");
    static final TextKey MANY_SUBFRAMES = TextKey.of("jsc.net_manager.many.subframes", "Subframes");
    static final TextKey MANY_SERVERS = TextKey.of("jsc.net_manager.many.servers", "Servers");
    static final TextKey MANY_SUPERCOMPUTERS = TextKey.of("jsc.net_manager.many.supercomputers", "Supers");
    static final TextKey MANY_CRAFTING = TextKey.of("jsc.net_manager.many.crafting", "Crafting");
    static final TextKey MANY_COMPUTERS = TextKey.of("jsc.net_manager.many.computers", "Computers");
    static final TextKey MANY_ACCESS_POINTS = TextKey.of("jsc.net_manager.many.access_points", "Access Points");
    static final TextKey MANY_PORTABLES = TextKey.of("jsc.net_manager.many.portables", "Portables");
    static final TextKey MANY_GATEWAYS = TextKey.of("jsc.net_manager.many.gateways", "Gateways");
    static final TextKey MANY_FEDERATED = TextKey.of("jsc.net_manager.many.federated", "Federated");
    // The Wi-Fi.
    static final CountText DEVICES_AND_REACH = new CountText(
            TextKey.of("jsc.net_manager.wireless.devices_and_reach.one", "%s device, %s blocks"),
            TextKey.of("jsc.net_manager.wireless.devices_and_reach", "%s devices, %s blocks"));
    static final TextKey POINT_AND_BLOCKS = TextKey.of("jsc.net_manager.wireless.point_and_blocks", "%s, %s blocks");
    static final TextKey SAVE = TextKey.of("jsc.net_manager.wireless.save", "Save");
    static final TextKey PUT_BACK = TextKey.of("jsc.net_manager.wireless.put_back", "Put back");
    static final TextKey ON_IT_NOW = TextKey.of("jsc.net_manager.wireless.on_it_now", "On it now");
    static final TextKey NOBODY_ON_IT = TextKey.of("jsc.net_manager.wireless.nobody", "Nobody is on it.");
    static final TextKey WHERE_IT_REACHES = TextKey.of("jsc.net_manager.wireless.where_it_reaches",
            "Where it reaches");
    // The maps.
    static final TextKey HIERARCHY = TextKey.of("jsc.net_manager.map.hierarchy", "Hierarchy");
    static final TextKey FLOOR_PLAN = TextKey.of("jsc.net_manager.map.floor_plan", "Floor plan");
    static final TextKey INDEX = TextKey.of("jsc.net_manager.map.index", "Index");
    static final TextKey FIT = TextKey.of("jsc.net_manager.map.fit", "Fit");
    static final TextKey FLOOR = TextKey.of("jsc.net_manager.map.floor", "Floor");
    static final TextKey AT_HEIGHT = TextKey.of("jsc.net_manager.map.at_height", "y %s");
    static final TextKey FIBRE = TextKey.of("jsc.net_manager.map.fibre", "Fibre");
    static final TextKey HBW = TextKey.of("jsc.net_manager.map.hbw", "HBW");
    static final TextKey ETHERNET = TextKey.of("jsc.net_manager.map.ethernet", "Ethernet");
    static final TextKey WIFI = TextKey.of("jsc.net_manager.map.wifi", "Wi-Fi");
    static final CountText IN_GROUPS = new CountText(
            TextKey.of("jsc.net_manager.map.in_groups.one", "%s in one group"),
            TextKey.of("jsc.net_manager.map.in_groups", "%s in %s groups"));
    static final TextKey CLICK_A_STACK = TextKey.of("jsc.net_manager.map.click_a_stack", "Click a stack to open it");
    static final TextKey STACK_OF = TextKey.of("jsc.net_manager.map.stack_of", "%s, %s");
    static final TextKey YOU = TextKey.of("jsc.net_manager.map.you", "You");
    static final TextKey NORTH = TextKey.of("jsc.net_manager.map.north", "N");
    static final TextKey BLOCKS = TextKey.of("jsc.net_manager.map.blocks", "%s blocks");
    static final TextKey RACK_NAMED = TextKey.of("jsc.net_manager.map.rack", "Rack %s");
    static final TextKey SECTION_NAMED = TextKey.of("jsc.net_manager.map.section", "Section %s");
    static final TextKey THROUGH = TextKey.of("jsc.net_manager.map.through", "Through %s");
    static final TextKey AT_PLACE = TextKey.of("jsc.net_manager.map.at_place", "%s, %s, %s");
    static final TextKey KINDS_IN_PARTS = TextKey.of("jsc.net_manager.map.kinds_in_parts", "%s kinds in %s parts");
    static final TextKey KINDS_IN_ONE = TextKey.of("jsc.net_manager.map.kinds_in_one", "%s kinds, all in the Mainframe");
    static final TextKey INDEX_ABOUT = TextKey.of("jsc.net_manager.map.index_about",
            "Where the network keeps what it knows of its items. Every lookup goes to one part.");
    static final TextKey KINDS = TextKey.of("jsc.net_manager.map.kinds", "%s kinds");
    static final TextKey LOOKUPS = TextKey.of("jsc.net_manager.map.lookups", "lookups");
    static final TextKey MILLISECONDS = TextKey.of("jsc.net_manager.map.milliseconds", "%s ms");
    static final TextKey OWN_MEMORY = TextKey.of("jsc.net_manager.map.own_memory", "its own memory");
    static final TextKey LETTERS = TextKey.of("jsc.net_manager.map.letters", "%s to %s");
    static final TextKey LAST_LOOKUPS = TextKey.of("jsc.net_manager.map.last_lookups", "Last lookups");
    static final TextKey IS_SLOW = TextKey.of("jsc.net_manager.map.is_slow", "%s is slow");
    static final TextKey WHY_SLOW = TextKey.of("jsc.net_manager.map.why_slow",
            "It is on %s cable, and each lookup on its part waits %s ms for the way there and back. A faster cable, or"
                    + " more memory in a frame that is nearer, would take the wait away.");
    static final TextKey SHOW_ON_FLOOR = TextKey.of("jsc.net_manager.map.show_on_floor", "Show it on the floor plan");
    static final TextKey INDEX_WELL = TextKey.of("jsc.net_manager.map.index_well", "Every part answers at once");
    static final TextKey INDEX_WELL_ABOUT = TextKey.of("jsc.net_manager.map.index_well_about",
            "No part of the index waits on a slow cable. A Subframe with memory to spare takes a part of its own.");
    static final TextKey PART_BY_PART = TextKey.of("jsc.network_map.part_by_part", "Its parts, on a hologram");
    static final TextKey BACK_TO_MAP = TextKey.of("jsc.network_map.back_to_map", "The Map on a hologram");
    static final TextKey LEAD_GLASSES = TextKey.of("jsc.network_map.lead_glasses", "Lead my AR glasses here");
    // The addresses.
    static final TextKey DOMAIN =TextKey.of("jsc.net_manager.addressing.domain", "Domain");
    static final TextKey AND_DOMAIN = TextKey.of("jsc.net_manager.addressing.and_domain", "and %s");
    static final TextKey INSIDE = TextKey.of("jsc.net_manager.addressing.inside", "Inside");
    static final CountText ADDRESSES_TAKEN = new CountText(
            TextKey.of("jsc.net_manager.addressing.taken.one", "%s address taken"),
            TextKey.of("jsc.net_manager.addressing.taken", "%s addresses taken"));
    static final TextKey OUTSIDE = TextKey.of("jsc.net_manager.addressing.outside", "Outside");
    static final TextKey NO_ADDRESS = TextKey.of("jsc.net_manager.addressing.no_address", "none");
    static final TextKey NO_GATEWAY = TextKey.of("jsc.net_manager.addressing.no_gateway", "no WAN Gateway yet");
    static final TextKey THROUGH_ONE = TextKey.of("jsc.net_manager.addressing.through_one", "through %s");
    static final TextKey THROUGH_MANY = TextKey.of("jsc.net_manager.addressing.through_many",
            "through %s gateways (CARP)");
    static final TextKey IPV6 = TextKey.of("jsc.net_manager.addressing.ipv6", "IPv6");
    static final TextKey IPV6_ON = TextKey.of("jsc.net_manager.addressing.ipv6_on", "on");
    static final TextKey COMPUTER = TextKey.of("jsc.net_manager.addressing.computer", "Computer");
    static final TextKey HOSTNAME = TextKey.of("jsc.net_manager.addressing.hostname", "Hostname");
    static final TextKey HOW = TextKey.of("jsc.net_manager.addressing.how", "How");
    static final TextKey ANSWERS_TO = TextKey.of("jsc.net_manager.addressing.answers_to", "Answers to");
    static final TextKey TWICE = TextKey.of("jsc.net_manager.addressing.twice", "twice");
    static final TextKey FIXED = TextKey.of("jsc.net_manager.addressing.fixed", "Fixed");
    static final TextKey GIVEN = TextKey.of("jsc.net_manager.addressing.given", "Given");
    static final TextKey ADD_A_NAME = TextKey.of("jsc.net_manager.addressing.add_a_name", "Add a name");

    private NetManagerTexts() {
    }
}
