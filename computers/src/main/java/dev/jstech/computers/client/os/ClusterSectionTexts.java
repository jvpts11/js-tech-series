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

/** What the Cluster Manager's tabs say. */
@TextHolder
final class ClusterSectionTexts {

    static final TextKey INVENTORY = TextKey.of("jsc.cluster.tab.inventory", "Inventory");
    static final TextKey JOBS = TextKey.of("jsc.cluster.tab.jobs", "Jobs");
    static final TextKey IMAGES = TextKey.of("jsc.cluster.tab.images", "Images");
    static final TextKey MONITORING = TextKey.of("jsc.cluster.tab.monitoring", "Monitoring");
    static final TextKey ALERTS = TextKey.of("jsc.cluster.tab.alerts", "Alerts");
    static final TextKey RESEARCH = TextKey.of("jsc.cluster.tab.research", "Research");
    static final TextKey OK = TextKey.of("jsc.cluster.ok", "OK");
    static final TextKey CLOSE = TextKey.of("jsc.cluster.close", "Close");
    static final TextKey CANCEL = TextKey.of("jsc.cluster.cancel", "Cancel");
    static final TextKey AND = TextKey.of("jsc.cluster.and", "%s and %s");
    static final TextKey OR = TextKey.of("jsc.cluster.or", "%s or %s");
    // Jobs
    static final TextKey QUEUE = TextKey.of("jsc.cluster.jobs.title", "Slurry queue");
    static final TextKey QUEUE_HINT = TextKey.of("jsc.cluster.jobs.hint",
            "sbatch, squeue and scancel at the prompt do the same");
    static final TextKey JOB = TextKey.of("jsc.cluster.jobs.job", "Job");
    static final TextKey KIND = TextKey.of("jsc.cluster.jobs.kind", "Kind");
    static final TextKey WHAT = TextKey.of("jsc.cluster.jobs.what", "What");
    static final TextKey NODES = TextKey.of("jsc.cluster.jobs.nodes", "Nodes");
    static final TextKey STATE = TextKey.of("jsc.cluster.jobs.state", "State");
    static final TextKey TIME = TextKey.of("jsc.cluster.jobs.time", "Time");
    static final TextKey DONE = TextKey.of("jsc.cluster.jobs.done", "Done");
    static final TextKey JOB_TITLE = TextKey.of("jsc.cluster.jobs.job_title", "Job %s: %s %s");
    static final TextKey NODES_OF = TextKey.of("jsc.cluster.jobs.nodes_of", "%s of %s");
    static final TextKey NODES_CARDS = TextKey.of("jsc.cluster.jobs.nodes_cards",
            "%s of %s, as one over the High compute line; graphics cards: %s");
    static final TextKey NODES_PHIS = TextKey.of("jsc.cluster.jobs.nodes_phis",
            "%s of %s, as one over the High compute line; Phi coprocessors: %s");
    static final TextKey NODES_CARDS_PHIS = TextKey.of("jsc.cluster.jobs.nodes_cards_phis",
            "%s of %s, as one; graphics cards: %s, Phi coprocessors: %s");
    static final TextKey FORECAST = TextKey.of("jsc.cluster.jobs.fact.forecast", "Forecast");
    static final TextKey SURVEY = TextKey.of("jsc.cluster.jobs.fact.survey", "Survey");
    static final TextKey BENCHMARK = TextKey.of("jsc.cluster.jobs.fact.benchmark", "Benchmark");
    static final TextKey QUERY = TextKey.of("jsc.cluster.jobs.fact.query", "Query");
    static final TextKey MODEL = TextKey.of("jsc.cluster.jobs.fact.model", "Model");
    static final TextKey DISCOVERY = TextKey.of("jsc.cluster.jobs.fact.discovery", "Discovery");
    static final TextKey PROGRESS = TextKey.of("jsc.cluster.jobs.fact.progress", "Progress");
    static final TextKey INSTEAD = TextKey.of("jsc.cluster.jobs.fact.instead", "Instead");
    static final TextKey PROGRESS_LEFT = TextKey.of("jsc.cluster.jobs.progress_left", "%s%% done, about %s left");
    static final TextKey PROGRESS_WAITING = TextKey.of("jsc.cluster.jobs.progress_waiting",
            "waiting for its nodes to be free: %s");
    static final TextKey PROGRESS_HELD = TextKey.of("jsc.cluster.jobs.progress_held", "held at %s%%");
    static final TextKey PROGRESS_OVER = TextKey.of("jsc.cluster.jobs.progress_over", "%s after %s");
    static final TextKey INSTEAD_LINE = TextKey.of("jsc.cluster.jobs.instead_line",
            "on one node it would take about %s; here about %s");
    static final TextKey HOLD = TextKey.of("jsc.cluster.jobs.hold", "Hold");
    static final TextKey RELEASE = TextKey.of("jsc.cluster.jobs.release", "Release");
    static final TextKey SUBMIT = TextKey.of("jsc.cluster.jobs.submit", "Submit job...");
    static final TextKey SUBMIT_TITLE = TextKey.of("jsc.cluster.jobs.submit_title", "Submit a job to Slurry");
    static final TextKey ON_MACHINE = TextKey.of("jsc.cluster.jobs.on_machine", "Supercomputer");
    static final TextKey DAYS_AHEAD = TextKey.of("jsc.cluster.jobs.days_ahead", "Days ahead");
    static final TextKey SURVEY_NUMBER = TextKey.of("jsc.cluster.jobs.survey_number", "Survey number");
    static final TextKey WEATHER_JOB = TextKey.of("jsc.cluster.jobs.weather_job", "Weather forecast");
    static final TextKey HPL_JOB = TextKey.of("jsc.cluster.jobs.hpl_job", "LINPACK for the TOP500");
    static final TextKey SEISMIC_JOB = TextKey.of("jsc.cluster.jobs.seismic_job", "Seismic imaging");
    static final TextKey SLURRY_ON = TextKey.of("jsc.cluster.jobs.slurry_on",
            "Slurry %s on %s; nodes: %s, busy: %s, free: %s");
    static final TextKey NO_MACHINE = TextKey.of("jsc.cluster.jobs.no_machine", "No supercomputer on the network");
    static final TextKey NO_JOBS = TextKey.of("jsc.cluster.jobs.none", "No jobs in the queue");
    static final TextKey REFUSED_JOB = TextKey.of("jsc.cluster.jobs.refused",
            "Slurry did not take it: no such supercomputer, too few nodes, or nothing to work on");
    // Inventory
    static final TextKey GROUPS = TextKey.of("jsc.cluster.inventory.groups", "GROUPS");
    static final TextKey ALL_MACHINES = TextKey.of("jsc.cluster.inventory.all", "All machines");
    static final TextKey ALL_HINT = TextKey.of("jsc.cluster.inventory.all_hint", "every server the network reaches");
    static final TextKey STANDALONE = TextKey.of("jsc.cluster.inventory.standalone", "Standalone");
    static final TextKey STANDALONE_TITLE = TextKey.of("jsc.cluster.inventory.standalone_title",
            "Standalone servers");
    static final TextKey STANDALONE_HINT = TextKey.of("jsc.cluster.inventory.standalone_hint",
            "servers in no datacenter, added by hand");
    static final TextKey GROUP_HINT = TextKey.of("jsc.cluster.inventory.group_hint",
            "a group of servers, added by hand");
    static final TextKey NEW_GROUP = TextKey.of("jsc.cluster.inventory.new_group", "New group...");
    static final TextKey NEW_GROUP_TITLE = TextKey.of("jsc.cluster.inventory.new_group_title", "New group");
    static final TextKey NAME = TextKey.of("jsc.cluster.inventory.name", "Name");
    static final TextKey GROUPS_HINT = TextKey.of("jsc.cluster.inventory.groups_hint",
            "By name, rack or tag, or one by one.");
    static final TextKey MACHINE = TextKey.of("jsc.cluster.inventory.machine", "Machine");
    static final TextKey ADDRESS = TextKey.of("jsc.cluster.inventory.address", "Address");
    static final TextKey SYSTEM = TextKey.of("jsc.cluster.inventory.system", "System");
    static final TextKey MANAGED = TextKey.of("jsc.cluster.inventory.managed", "Managed");
    static final TextKey YES = TextKey.of("jsc.cluster.inventory.yes", "yes");
    static final TextKey NO = TextKey.of("jsc.cluster.inventory.no", "no");
    static final TextKey BY_CALL = TextKey.of("jsc.cluster.inventory.by_call", "by \"call\"");
    static final TextKey RUNNING = TextKey.of("jsc.cluster.inventory.running", "Running");
    static final TextKey UPDATING = TextKey.of("jsc.cluster.inventory.updating", "Updating");
    static final TextKey OFF = TextKey.of("jsc.cluster.inventory.off", "Off");
    static final TextKey ADD_SERVER = TextKey.of("jsc.cluster.inventory.add_server", "Add a server");
    static final TextKey NAME_OR_ADDRESS = TextKey.of("jsc.cluster.inventory.name_or_address", "Name or address");
    static final TextKey PASSWORD = TextKey.of("jsc.cluster.inventory.password", "Its admin password");
    static final TextKey GROUP = TextKey.of("jsc.cluster.inventory.group", "Group");
    static final TextKey AGREES = TextKey.of("jsc.cluster.inventory.agrees",
            "A server is managed once its admin agrees (its password, or none set).");
    static final TextKey CALL_RIGHT = TextKey.of("jsc.cluster.inventory.call_right",
            "On a federated network it also needs BorderLink's \"call\" right.");
    static final TextKey ADD = TextKey.of("jsc.cluster.inventory.add", "Add");
    static final TextKey TAKE_OUT = TextKey.of("jsc.cluster.inventory.take_out", "Take out");
    static final TextKey REFUSED = TextKey.of("jsc.cluster.inventory.refused",
            "Not added: no such server, or its admin password is not that one");
    static final TextKey MACHINES_IN = TextKey.of("jsc.cluster.inventory.machines_in",
            "machines: %s, groups: %s, networks: %s");
    static final TextKey MANAGING_FROM = TextKey.of("jsc.cluster.inventory.managing_from", "Managing from %s (%s)");
    static final TextKey MANAGING_BARE = TextKey.of("jsc.cluster.inventory.managing_bare",
            "Managing from %s, with no cluster card");
    // Images
    static final TextKey IMAGES_TITLE = TextKey.of("jsc.cluster.images.title", "Images and packages");
    static final TextKey IMAGES_HINT = TextKey.of("jsc.cluster.images.hint",
            "from the Mirrors, or from discs in linked drives");
    static final TextKey VERSION = TextKey.of("jsc.cluster.images.version", "Version");
    static final TextKey FROM = TextKey.of("jsc.cluster.images.from", "From");
    static final TextKey SIZE = TextKey.of("jsc.cluster.images.size", "Size");
    static final TextKey KIND_SYSTEM = TextKey.of("jsc.cluster.images.kind_system", "system");
    static final TextKey KIND_PROGRAM = TextKey.of("jsc.cluster.images.kind_program", "program");
    static final TextKey MEGABYTES = TextKey.of("jsc.cluster.images.megabytes", "%s MB");
    static final TextKey GIGABYTES = TextKey.of("jsc.cluster.images.gigabytes", "%s GB");
    static final TextKey INSTALL = TextKey.of("jsc.cluster.images.install", "Install on a group...");
    static final TextKey UPDATE = TextKey.of("jsc.cluster.images.update", "Update");
    static final TextKey REMOVE = TextKey.of("jsc.cluster.images.remove", "Remove");
    static final TextKey INSTALL_TITLE = TextKey.of("jsc.cluster.images.install_title", "Install %s on");
    static final TextKey UPDATE_TITLE = TextKey.of("jsc.cluster.images.update_title", "Update %s on");
    static final TextKey REMOVE_TITLE = TextKey.of("jsc.cluster.images.remove_title", "Remove %s from");
    static final TextKey INSTALLING_BOOT = TextKey.of("jsc.cluster.images.installing_boot",
            "Installing %s on %s, by network boot");
    static final TextKey INSTALLING_PACKAGE = TextKey.of("jsc.cluster.images.installing_package",
            "Installing %s on %s, by its package manager");
    static final TextKey UPDATING_ON = TextKey.of("jsc.cluster.images.updating_on", "Updating %s on %s");
    static final TextKey REMOVING_FROM = TextKey.of("jsc.cluster.images.removing_from", "Removing %s from %s");
    static final TextKey BOOT_HOW_1 = TextKey.of("jsc.cluster.images.boot_how_1",
            "Each node boots from the network and takes the image from %s, at its cable's speed;");
    static final TextKey BOOT_HOW_2 = TextKey.of("jsc.cluster.images.boot_how_2",
            "no disc in any drive. %s at once (the %s's lanes).");
    static final TextKey PACKAGE_HOW_1 = TextKey.of("jsc.cluster.images.package_how_1",
            "Each machine's package manager takes it from %s, at its cable's speed;");
    static final TextKey PACKAGE_HOW_2 = TextKey.of("jsc.cluster.images.package_how_2",
            "%s at once (the %s's lanes).");
    static final TextKey MIRRORS_REACHED = TextKey.of("jsc.cluster.images.mirrors_reached", "%s Mirrors reached: %s");
    static final TextKey MIRROR_REACHED = TextKey.of("jsc.cluster.images.mirror_reached", "1 Mirror reached: %s");
    static final TextKey FEDERATED = TextKey.of("jsc.cluster.images.federated", "%s (federated)");
    static final TextKey NO_MIRROR = TextKey.of("jsc.cluster.images.no_mirror", "No Mirror Server on the network");
    static final TextKey RUN_STATUS = TextKey.of("jsc.cluster.images.run_status", "Installing on %s: %s of %s nodes");
    static final TextKey RUN_UPDATE_STATUS = TextKey.of("jsc.cluster.images.run_update_status",
            "Updating on %s: %s of %s nodes");
    static final TextKey RUN_REMOVE_STATUS = TextKey.of("jsc.cluster.images.run_remove_status",
            "Removing from %s: %s of %s nodes");
    static final TextKey THE_CARD = TextKey.of("jsc.cluster.images.the_card", "cluster card");
    static final TextKey NO_TARGET = TextKey.of("jsc.cluster.images.no_target",
            "No group yet: add servers to a group in Inventory");
    // Monitoring
    static final TextKey MONITORING_OF = TextKey.of("jsc.cluster.monitoring.title", "Monitoring: %s");
    static final TextKey CPU = TextKey.of("jsc.cluster.monitoring.cpu", "CPU");
    static final TextKey MEMORY = TextKey.of("jsc.cluster.monitoring.memory", "Memory");
    static final TextKey VRAM = TextKey.of("jsc.cluster.monitoring.vram", "VRAM");
    static final TextKey DISK = TextKey.of("jsc.cluster.monitoring.disk", "Disk");
    static final TextKey HEAT = TextKey.of("jsc.cluster.monitoring.heat", "%s C   %s W");
    static final TextKey THROTTLING = TextKey.of("jsc.cluster.monitoring.throttling", "throttling");
    static final TextKey NONE_MANAGED = TextKey.of("jsc.cluster.monitoring.none",
            "No managed machine yet: add servers to a group in Inventory");
    static final TextKey LOADS = TextKey.of("jsc.cluster.monitoring.loads",
            "Every machine's load, from its programs' own workloads");
    static final TextKey EACH_SECOND = TextKey.of("jsc.cluster.monitoring.each_second", "Refreshed each second");
    // Alerts
    static final TextKey WHEN = TextKey.of("jsc.cluster.alerts.when", "When");
    /* What the machine column shows for something of the whole network, as the event log does. */
    static final TextKey WHOLE_NETWORK = TextKey.of("jsc.cluster.alerts.network", "network");
    static final TextKey LEVEL = TextKey.of("jsc.cluster.alerts.level", "Level");
    static final TextKey HIGH = TextKey.of("jsc.cluster.alerts.high", "High");
    static final TextKey MEDIUM = TextKey.of("jsc.cluster.alerts.medium", "Medium");
    static final TextKey INFO = TextKey.of("jsc.cluster.alerts.info", "Info");
    static final TextKey SETTLE = TextKey.of("jsc.cluster.alerts.settle", "Settle");
    static final TextKey ALERT_ON = TextKey.of("jsc.cluster.alerts.alert_on", "Alert me on...");
    static final TextKey ALERT_ON_TITLE = TextKey.of("jsc.cluster.alerts.alert_on_title", "Alert me on");
    static final TextKey ALERT_ON_LINE = TextKey.of("jsc.cluster.alerts.alert_on_line", "Alert me on: %s.");
    static final TextKey ALERT_ON_NOTHING = TextKey.of("jsc.cluster.alerts.alert_on_nothing",
            "Alert me on: nothing; the event log still keeps it all.");
    static final TextKey ON_HEAT = TextKey.of("jsc.cluster.alerts.on_heat", "a machine's heat");
    static final TextKey ON_DISK = TextKey.of("jsc.cluster.alerts.on_disk", "its disk");
    static final TextKey ON_REFUSED = TextKey.of("jsc.cluster.alerts.on_refused", "a site's 503s");
    static final TextKey ON_INSTALL = TextKey.of("jsc.cluster.alerts.on_install", "an install");
    static final TextKey ON_JOB = TextKey.of("jsc.cluster.alerts.on_job", "a job finished");
    static final TextKey ON_CALL = TextKey.of("jsc.cluster.alerts.on_call", "a call through BorderLink");
    static final TextKey NO_ALERTS = TextKey.of("jsc.cluster.alerts.none", "Nothing needs a look");
    static final TextKey OPEN_SETTLED = TextKey.of("jsc.cluster.alerts.open_settled",
            "%s open, %s settled this week");
    static final TextKey TO_LOG = TextKey.of("jsc.cluster.alerts.to_log", "Alerts also go to the event log");
    // Research
    static final TextKey CENTRES = TextKey.of("jsc.cluster.research.centres", "Centres");
    static final TextKey SIMULATED_BY = TextKey.of("jsc.cluster.research.simulated_by", "Simulated by");
    static final TextKey LEFT = TextKey.of("jsc.cluster.research.left", "Left");
    static final TextKey RESEARCH_WHY = TextKey.of("jsc.cluster.research.why",
            "A supercomputer simulates the experiments a discovery needs: the centres run fewer of them for real.");
    static final TextKey RESEARCH_ONLY = TextKey.of("jsc.cluster.research.only",
            "The tab is there only with J's Industrial installed; nothing of it is needed for J's Computers to work.");
    static final TextKey NO_RESEARCH = TextKey.of("jsc.cluster.research.none", "No research group simulated yet");
    static final TextKey RESEARCH_STATUS = TextKey.of("jsc.cluster.research.status",
            "With J's Industrial: its Research Router's groups");

    private ClusterSectionTexts() {
    }
}
