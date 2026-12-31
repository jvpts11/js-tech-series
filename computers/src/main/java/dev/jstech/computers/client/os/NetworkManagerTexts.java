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
 * What the Network Manager says round its pages: the naming of the network, the states of an Operation, which other
 * programs say too, and an Operation told whole. What the pages themselves say is in {@link NetManagerTexts}. Kept
 * apart from the window so the language generator can read it on a server too, where windows do not exist.
 */
@TextHolder
final class NetworkManagerTexts {

    static final TextKey LOADING = TextKey.of("jsc.network_manager.loading", "Loading network...");
    static final TextKey LOG_TITLE = TextKey.of("jsc.network_manager.log_title", "Network log");
    static final TextKey INDEX_ALONE = TextKey.of("jsc.network_manager.index.alone",
            "The index lies on the Mainframe alone: Subframes split it when they lend their memory.");
    static final TextKey INDEX_CABLE = TextKey.of("jsc.network_manager.index.cable", "the data cable");
    // Naming the network.
    static final TextKey RENAME_TITLE = TextKey.of("jsc.network_manager.rename_title", "Rename network");
    static final TextKey RENAME_LABEL = TextKey.of("jsc.network_manager.rename_label", "Network name");
    static final TextKey RENAME_HINT = TextKey.of("jsc.network_manager.rename_hint_domain",
            "Federated networks see this name, and it is the network's domain: names in the domain it has now go on"
                    + " answering while no other network takes it. Up to 32 letters.");
    static final TextKey OK = TextKey.of("jsc.network_manager.ok", "OK");
    // Operations and their states.
    static final TextKey CRAFT_SLOTS = TextKey.of("jsc.network_manager.craft_slots", "Craft slots  %s / %s");
    static final TextKey RUNNING_COUNT = TextKey.of("jsc.network_manager.running_count", "%s running");
    static final TextKey NO_OPERATIONS = TextKey.of("jsc.network_manager.no_operations", "No Operations in flight.");
    static final TextKey DONE = TextKey.of("jsc.network_manager.done", "done");
    static final TextKey PARTIAL = TextKey.of("jsc.network_manager.partial", "partial");
    static final TextKey FAILED = TextKey.of("jsc.network_manager.failed", "failed");
    static final TextKey RUNNING = TextKey.of("jsc.network_manager.running", "running");
    static final TextKey WAITING = TextKey.of("jsc.network_manager.waiting", "waiting");
    static final TextKey LOCKED = TextKey.of("jsc.network_manager.locked", "locked");
    static final TextKey QUEUED = TextKey.of("jsc.network_manager.queued", "queued");
    static final TextKey DISCARDED = TextKey.of("jsc.network_manager.discarded", "discarded");
    // An Operation told whole.
    static final TextKey SECONDS = TextKey.of("jsc.network_manager.seconds", "%ss");
    static final TextKey TICKS = TextKey.of("jsc.network_manager.ticks", "%st");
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

    private NetworkManagerTexts() {
    }
}
