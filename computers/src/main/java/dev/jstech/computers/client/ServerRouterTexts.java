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
 * What the Server Router's screen says, kept apart from the screen so the language generator can read it on a
 * server too, where screens do not exist.
 */
@TextHolder
final class ServerRouterTexts {

    static final TextKey TITLE = TextKey.of("jsc.server_router.title", "SERVER ROUTER");
    static final TextKey NAME = TextKey.of("jsc.server_router.name", "NAME");
    static final TextKey NAME_FIELD = TextKey.of("jsc.server_router.name_field", "Name");
    static final TextKey INPUT = TextKey.of("jsc.server_router.input", "INPUT");
    static final TextKey NONE = TextKey.of("jsc.server_router.none", "none");
    static final TextKey RACKS = TextKey.of("jsc.server_router.racks", "RACKS");
    static final TextKey RACKS_OF = TextKey.of("jsc.server_router.racks_of", "%s / %s");
    static final TextKey SECTIONS = TextKey.of("jsc.server_router.sections", "SECTIONS");
    static final TextKey NO_SECTIONS = TextKey.of("jsc.server_router.no_sections", "No datacenter sections");
    /* A section's racks and servers. */
    static final TextKey SECTION_SIZE = TextKey.of("jsc.server_router.section_size", "%sR · %sS");

    // A section as its face's tag names it, and the input face as the compass names it.
    static final TextKey SECTION_DC = TextKey.of("jsc.server_router.section_dc", "DC%s");
    static final TextKey INPUT_DOWN = TextKey.of("jsc.server_router.input_down", "Down");
    static final TextKey INPUT_UP = TextKey.of("jsc.server_router.input_up", "Up");
    static final TextKey INPUT_NORTH = TextKey.of("jsc.server_router.input_north", "North");
    static final TextKey INPUT_SOUTH = TextKey.of("jsc.server_router.input_south", "South");
    static final TextKey INPUT_WEST = TextKey.of("jsc.server_router.input_west", "West");
    static final TextKey INPUT_EAST = TextKey.of("jsc.server_router.input_east", "East");

    private ServerRouterTexts() {
    }
}
