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

/** What Prophet IQL Developer says: its menus, its tree, its pages and its status bar. */
@TextHolder
final class ProphetDeveloperTexts {

    static final TextKey TITLE = TextKey.of("jsc.prophet_dev.title", "Prophet IQL Developer - %s");
    static final TextKey FILE = TextKey.of("jsc.prophet_dev.menu.file", "File");
    static final TextKey EDIT = TextKey.of("jsc.prophet_dev.menu.edit", "Edit");
    static final TextKey VIEW = TextKey.of("jsc.prophet_dev.menu.view", "View");
    static final TextKey NAVIGATE = TextKey.of("jsc.prophet_dev.menu.navigate", "Navigate");
    static final TextKey RUN_MENU = TextKey.of("jsc.prophet_dev.menu.run", "Run");
    static final TextKey TOOLS = TextKey.of("jsc.prophet_dev.menu.tools", "Tools");
    static final TextKey WINDOW = TextKey.of("jsc.prophet_dev.menu.window", "Window");
    static final TextKey HELP = TextKey.of("jsc.prophet_dev.menu.help", "Help");
    static final TextKey CONNECTIONS = TextKey.of("jsc.prophet_dev.tree.connections", "Connections");
    static final TextKey DATABASE = TextKey.of("jsc.prophet_dev.tree.database", "Database %s");
    static final TextKey CATALOGUES = TextKey.of("jsc.prophet_dev.tree.catalogues", "Catalogues");
    static final TextKey VIEWS = TextKey.of("jsc.prophet_dev.tree.views", "Views (%s)");
    static final TextKey STATES = TextKey.of("jsc.prophet_dev.tree.states", "States (%s)");
    static final TextKey PLIQL = TextKey.of("jsc.prophet_dev.tree.pliql", "PL/IQL (%s)");
    static final TextKey DATA_GUARD = TextKey.of("jsc.prophet_dev.tree.data_guard", "Data Guard");
    static final TextKey REPORTS = TextKey.of("jsc.prophet_dev.tree.reports", "Reports");
    static final TextKey PAGE_CATALOGUES = TextKey.of("jsc.prophet_dev.page.catalogues", "Pluggable catalogues");
    static final TextKey PAGE_WORKSHEET = TextKey.of("jsc.prophet_dev.page.worksheet", "Worksheet");
    static final TextKey PAGE_VIEWS = TextKey.of("jsc.prophet_dev.page.views", "Views");
    static final TextKey PAGE_STATES = TextKey.of("jsc.prophet_dev.page.states", "States");
    static final TextKey PAGE_PLIQL = TextKey.of("jsc.prophet_dev.page.pliql", "PL/IQL");
    static final TextKey PAGE_REPORTS = TextKey.of("jsc.prophet_dev.page.reports", "Reports: features");
    static final TextKey CATALOGUES_INTRO = TextKey.of("jsc.prophet_dev.catalogues.intro",
            "Each one with its own views, states, procedures and rights.");
    static final TextKey CATALOGUES_NOTE = TextKey.of("jsc.prophet_dev.catalogues.note",
            "Unplugged, a catalogue goes to another network of the federation with its definitions, never its items.");
    static final TextKey NO_CATALOGUES = TextKey.of("jsc.prophet_dev.catalogues.none",
            "No pluggable catalogue yet: Plug in... writes the statement that makes one.");
    static final TextKey PLUG_IN = TextKey.of("jsc.prophet_dev.button.plug_in", "Plug in...");
    static final TextKey UNPLUG = TextKey.of("jsc.prophet_dev.button.unplug", "Unplug...");
    static final TextKey OPEN = TextKey.of("jsc.prophet_dev.button.open", "Open");
    static final TextKey CLOSE = TextKey.of("jsc.prophet_dev.button.close", "Close");
    static final TextKey RUN = TextKey.of("jsc.prophet_dev.button.run", "Run");
    static final TextKey EXPLAIN = TextKey.of("jsc.prophet_dev.button.explain", "Explain Plan");
    static final TextKey SWITCHOVER = TextKey.of("jsc.prophet_dev.button.switchover", "Switchover...");
    static final TextKey FAILOVER = TextKey.of("jsc.prophet_dev.button.failover", "Failover...");
    static final TextKey VALIDATE = TextKey.of("jsc.prophet_dev.button.validate", "Validate");
    static final TextKey COL_CATALOGUE = TextKey.of("jsc.prophet_dev.col.catalogue", "CATALOGUE");
    static final TextKey COL_TEAM = TextKey.of("jsc.prophet_dev.col.team", "TEAM");
    static final TextKey COL_OPEN = TextKey.of("jsc.prophet_dev.col.open", "OPEN");
    static final TextKey COL_VIEWS = TextKey.of("jsc.prophet_dev.col.views", "VIEWS");
    static final TextKey COL_STATES = TextKey.of("jsc.prophet_dev.col.states", "STATES");
    static final TextKey COL_PROCS = TextKey.of("jsc.prophet_dev.col.procs", "PROCS");
    static final TextKey COL_STEP = TextKey.of("jsc.prophet_dev.col.step", "STEP");
    static final TextKey COL_OBJECT = TextKey.of("jsc.prophet_dev.col.object", "OBJECT");
    static final TextKey COL_ROWS = TextKey.of("jsc.prophet_dev.col.rows", "ROWS");
    static final TextKey COL_WHERE = TextKey.of("jsc.prophet_dev.col.where", "WHERE IT RAN");
    static final TextKey PRIMARY = TextKey.of("jsc.prophet_dev.guard.primary", "PRIMARY");
    static final TextKey STANDBY = TextKey.of("jsc.prophet_dev.guard.standby", "STANDBY");
    static final TextKey SYNC = TextKey.of("jsc.prophet_dev.guard.sync", "SYNC");
    static final TextKey MAINFRAME = TextKey.of("jsc.prophet_dev.guard.mainframe", "Mainframe %s");
    static final TextKey AS_STANDBY = TextKey.of("jsc.prophet_dev.guard.as_standby", "%s, standby");
    static final TextKey NO_STANDBY = TextKey.of("jsc.prophet_dev.guard.no_standby", "none set to failover");
    static final TextKey TRANSPORT_LAG = TextKey.of("jsc.prophet_dev.guard.transport_lag", "Transport lag");
    static final TextKey APPLY_LAG = TextKey.of("jsc.prophet_dev.guard.apply_lag", "Apply lag");
    static final TextKey PROTECTION = TextKey.of("jsc.prophet_dev.guard.protection", "Protection");
    static final TextKey MAX_AVAILABILITY = TextKey.of("jsc.prophet_dev.guard.max_availability",
            "Maximum availability");
    static final TextKey LAST_SWITCHOVER = TextKey.of("jsc.prophet_dev.guard.last_switchover", "Last switchover");
    static final TextKey IF_GOES = TextKey.of("jsc.prophet_dev.guard.if_goes", "If %s goes");
    static final TextKey TAKES_OVER = TextKey.of("jsc.prophet_dev.guard.takes_over",
            "%s takes over: the failover Mainframe");
    static final TextKey NOBODY_TAKES_OVER = TextKey.of("jsc.prophet_dev.guard.nobody",
            "nobody takes over: set a Mainframe to failover");
    static final TextKey SECONDS = TextKey.of("jsc.prophet_dev.seconds", "%s s");
    static final TextKey NEVER = TextKey.of("jsc.prophet_dev.never", "never");
    static final TextKey NO_ROWS = TextKey.of("jsc.prophet_dev.no_rows", "No rows.");
    static final TextKey ASKING = TextKey.of("jsc.prophet_dev.asking", "Asking the network...");
    static final TextKey STATUS = TextKey.of("jsc.prophet_dev.status",
            "%s  Prophet Database %s  Catalogues: %s, open: %s");
    static final TextKey STATUS_GUARD = TextKey.of("jsc.prophet_dev.status_guard", "Data Guard: %s  %s");
    static final TextKey STATUS_PLAN = TextKey.of("jsc.prophet_dev.status_plan", "%s  %s");
    // The AI Vector Search's indexes (computers/docs/design/ai.md).
    static final TextKey PAGE_VECTOR = TextKey.of("jsc.prophet_dev.page.vector", "Vector index");
    static final TextKey VECTOR_INDEXES = TextKey.of("jsc.prophet_dev.vector_indexes", "Vector indexes");
    static final TextKey REBUILD = TextKey.of("jsc.prophet_dev.rebuild", "Rebuild");
    static final TextKey DROP = TextKey.of("jsc.prophet_dev.drop", "Drop");
    static final TextKey FACT_TABLE = TextKey.of("jsc.prophet_dev.vector.table", "Table");
    static final TextKey FACT_COLUMN = TextKey.of("jsc.prophet_dev.vector.column", "Column");
    static final TextKey FACT_MODEL = TextKey.of("jsc.prophet_dev.vector.model", "Model");
    static final TextKey FACT_LOADED = TextKey.of("jsc.prophet_dev.vector.loaded", "Loaded on");
    static final TextKey FACT_READS = TextKey.of("jsc.prophet_dev.vector.reads", "Reads");
    static final TextKey FACT_ITEMS = TextKey.of("jsc.prophet_dev.vector.items", "Items");
    static final TextKey FACT_SIZE = TextKey.of("jsc.prophet_dev.vector.size", "Size");
    static final TextKey VECTOR_NOTE_1 = TextKey.of("jsc.prophet_dev.vector.note_1",
            "Only the Prophet Database searches by vector;");
    static final TextKey VECTOR_NOTE_2 = TextKey.of("jsc.prophet_dev.vector.note_2",
            "the model is any of the network's that knows items.");
    static final TextKey NO_VECTOR_INDEX = TextKey.of("jsc.prophet_dev.vector.none",
            "No vector index: CREATE VECTOR INDEX makes one over an item table.");
    static final TextKey STATUS_VECTOR = TextKey.of("jsc.prophet_dev.status_vector", "%s: built %s, %s items");
    static final TextKey STATUS_SEARCH = TextKey.of("jsc.prophet_dev.status_search", "%s: %s items, model %s on %s");
    static final TextKey STATUS_SEARCH_WAITS = TextKey.of("jsc.prophet_dev.status_search_waits",
            "%s: %s items, model %s not loaded: load it to query");

    private ProphetDeveloperTexts() {
    }
}
