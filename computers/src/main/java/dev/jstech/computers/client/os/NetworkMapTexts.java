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

/** The words of the Network Manager's Map, and of its volume on a holographic monitor. */
@TextHolder
final class NetworkMapTexts {

    static final TextKey HIERARCHY = TextKey.of("jsc.network_map.hierarchy", "Hierarchy");
    static final TextKey FLOOR_PLAN = TextKey.of("jsc.network_map.floor_plan", "Floor plan");
    static final TextKey FIT = TextKey.of("jsc.network_map.fit", "Fit");
    static final TextKey ZOOM = TextKey.of("jsc.network_map.zoom", "Zoom %s%%");
    static final TextKey SEARCH = TextKey.of("jsc.network_map.search", "Search machines");
    static final TextKey ADDRESS = TextKey.of("jsc.network_map.address", "Address");
    static final TextKey STATE = TextKey.of("jsc.network_map.state", "State");
    static final TextKey CPU = TextKey.of("jsc.network_map.cpu", "CPU");
    static final TextKey MEMORY = TextKey.of("jsc.network_map.memory", "Memory");
    static final TextKey LINK = TextKey.of("jsc.network_map.link", "Link");
    static final TextKey PERCENT = TextKey.of("jsc.network_map.percent", "%s%%");
    static final TextKey LINK_USE = TextKey.of("jsc.network_map.link_use", "%s, %s%%");
    static final TextKey LEGEND = TextKey.of("jsc.network_map.legend", "Legend");
    static final TextKey TRAFFIC = TextKey.of("jsc.network_map.traffic", "Traffic");
    static final TextKey LOW = TextKey.of("jsc.network_map.low", "low");
    static final TextKey BUSY = TextKey.of("jsc.network_map.busy", "busy");
    static final TextKey FULL = TextKey.of("jsc.network_map.full", "full");
    static final TextKey RINGS = TextKey.of("jsc.network_map.rings", "Rings: up, warning, down, off");
    static final TextKey HINT = TextKey.of("jsc.network_map.hint",
            "Click a group to open it; the dots move with the traffic");
    static final TextKey STATUS_LINE = TextKey.of("jsc.network_map.status_line", "%s: %s machines, %s groups closed");
    static final TextKey LAYOUT_LINE = TextKey.of("jsc.network_map.layout_line", "Layout: %s");
    static final TextKey CLOSED = TextKey.of("jsc.network_map.closed", "%s, closed");
    static final TextKey OPENED = TextKey.of("jsc.network_map.opened", "%s, open");
    static final TextKey FEDERATED = TextKey.of("jsc.network_map.federated", "federated");
    static final TextKey ROUTER = TextKey.of("jsc.network_map.router", "Optical Router");
    static final TextKey DATACENTER = TextKey.of("jsc.network_map.datacenter", "Datacenter %s");
    static final TextKey RUNNING = TextKey.of("jsc.network_map.running", "running");
    static final TextKey RUNNING_BUSY = TextKey.of("jsc.network_map.running_busy", "running, busy");
    static final TextKey DOWN = TextKey.of("jsc.network_map.down", "down");
    static final TextKey OFF = TextKey.of("jsc.network_map.off", "off");
    static final TextKey PICK = TextKey.of("jsc.network_map.pick", "Pick a machine to see it");
    static final TextKey PART_BY_PART = TextKey.of("jsc.network_map.part_by_part", "Part by part on a hologram");
    static final TextKey BACK_TO_MAP = TextKey.of("jsc.network_map.back_to_map", "The Map on a hologram");
    static final TextKey LEAD_GLASSES = TextKey.of("jsc.network_map.lead_glasses", "Lead my AR glasses here");

    private NetworkMapTexts() {
    }
}
