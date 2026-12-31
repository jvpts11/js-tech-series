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

/** What the Nextgre Planner Studio's window says. */
@TextHolder
public final class NextgreStudioTexts {

    public static final TextKey TITLE = TextKey.of("jsc.nextgre_studio.title", "Nextgre Planner Studio");

    // the menus
    static final TextKey FILE = TextKey.of("jsc.nextgre_studio.menu.file", "File");
    static final TextKey OBJECT = TextKey.of("jsc.nextgre_studio.menu.object", "Object");
    static final TextKey TOOLS = TextKey.of("jsc.nextgre_studio.menu.tools", "Tools");
    static final TextKey HELP = TextKey.of("jsc.nextgre_studio.menu.help", "Help");
    static final TextKey NEW_QUERY = TextKey.of("jsc.nextgre_studio.new_query", "New query");
    static final TextKey OPEN = TextKey.of("jsc.nextgre_studio.open", "Open...");
    static final TextKey SAVE = TextKey.of("jsc.nextgre_studio.save", "Save");
    static final TextKey SAVE_AS = TextKey.of("jsc.nextgre_studio.save_as", "Save as...");
    static final TextKey SAVE_ROWS = TextKey.of("jsc.nextgre_studio.save_rows", "Save the rows...");
    static final TextKey CLOSE = TextKey.of("jsc.nextgre_studio.close", "Close this tab");
    static final TextKey CLOSE_ASKS = TextKey.of("jsc.nextgre_studio.close_asks",
            "%s has changes that are in no file. Close it anyway?");
    static final TextKey REFRESH = TextKey.of("jsc.nextgre_studio.refresh", "Refresh");
    static final TextKey VIEW_ROWS = TextKey.of("jsc.nextgre_studio.view_rows", "Query its rows");
    static final TextKey USE_IT = TextKey.of("jsc.nextgre_studio.use_it", "Use this database");
    static final TextKey WRITE_CREATE = TextKey.of("jsc.nextgre_studio.write_create", "Write its CREATE");
    static final TextKey WRITE_DROP = TextKey.of("jsc.nextgre_studio.write_drop", "Write its DROP");
    static final TextKey MANUAL = TextKey.of("jsc.nextgre_studio.manual", "The manual");
    static final TextKey SHOW_DASHBOARD = TextKey.of("jsc.nextgre_studio.show_dashboard", "Dashboard");

    // the tree
    static final TextKey DATABASES = TextKey.of("jsc.nextgre_studio.tree.databases", "Databases (%s)");
    static final TextKey VIEWS = TextKey.of("jsc.nextgre_studio.tree.views", "Views (%s)");
    static final TextKey PROCEDURES = TextKey.of("jsc.nextgre_studio.tree.procedures", "Procedures (%s)");
    static final TextKey EXTENSIONS = TextKey.of("jsc.nextgre_studio.tree.extensions", "Extensions (%s)");
    static final TextKey JOBS = TextKey.of("jsc.nextgre_studio.tree.jobs", "Jobs (%s)");
    static final TextKey ROLES = TextKey.of("jsc.nextgre_studio.tree.roles", "Roles (%s)");
    static final TextKey INDEX = TextKey.of("jsc.nextgre_studio.tree.index", "Index");
    static final TextKey BACKUPS = TextKey.of("jsc.nextgre_studio.tree.backups", "Backups (%s)");
    static final TextKey SYSTEM_TABLES = TextKey.of("jsc.nextgre_studio.tree.system_tables", "System tables (%s)");

    // the tabs
    static final TextKey DASHBOARD = TextKey.of("jsc.nextgre_studio.tab.dashboard", "Dashboard");
    static final TextKey QUERY_OF = TextKey.of("jsc.nextgre_studio.tab.query", "%s: Query %s");
    static final TextKey PLAN_OF = TextKey.of("jsc.nextgre_studio.tab.plan", "Plan of %s");

    // a query
    public static final TextKey EXPLAIN = TextKey.of("jsc.nextgre_studio.explain", "Explain");
    public static final TextKey EXPLAIN_ANALYZE = TextKey.of("jsc.nextgre_studio.explain_analyze",
            "Explain Analyze");
    static final TextKey LIMIT = TextKey.of("jsc.nextgre_studio.limit", "Limit %s");
    static final TextKey NO_LIMIT = TextKey.of("jsc.nextgre_studio.no_limit", "No limit");
    static final TextKey SNIPPETS = TextKey.of("jsc.nextgre_studio.snippets", "Snippets");
    static final TextKey CRAFT_AND_SEND = TextKey.of("jsc.nextgre_studio.snippet.craft_and_send", "Craft and send");
    static final TextKey LOW_STOCK = TextKey.of("jsc.nextgre_studio.snippet.low_stock", "Low stock");
    static final TextKey WHO_HOLDS = TextKey.of("jsc.nextgre_studio.snippet.who_holds", "Who holds it");
    static final TextKey BUSY = TextKey.of("jsc.nextgre_studio.snippet.busy", "Busy servers");
    static final TextKey NEW_SNIPPET = TextKey.of("jsc.nextgre_studio.snippet.new", "New from file..");
    static final TextKey DATA_OUTPUT = TextKey.of("jsc.nextgre_studio.data_output", "Data Output");
    static final TextKey MESSAGES = TextKey.of("jsc.nextgre_studio.messages", "Messages");
    static final TextKey NOTICES = TextKey.of("jsc.nextgre_studio.notices", "Notices");
    public static final TextKey HISTORY_TAB = TextKey.of("jsc.nextgre_studio.tab.history", "History");
    static final TextKey AS_CSV = TextKey.of("jsc.nextgre_studio.as_csv", "Save as .csv");
    static final TextKey NOTHING_YET = TextKey.of("jsc.nextgre_studio.nothing_yet",
            "Run a query with F5 to see its rows here.");
    static final TextKey NO_ROWS = TextKey.of("jsc.nextgre_studio.no_rows", "It read no rows.");
    static final TextKey NO_NOTICES = TextKey.of("jsc.nextgre_studio.no_notices", "Nothing to notice.");
    static final TextKey CONNECTED = TextKey.of("jsc.nextgre_studio.connected", "Connected to %s on %s, %s");
    static final TextKey NOT_CONNECTED = TextKey.of("jsc.nextgre_studio.not_connected", "Not connected");
    static final TextKey ROWS_IN = TextKey.of("jsc.nextgre_studio.rows_in", "%s rows in %s ms");
    static final TextKey ROW_IN = TextKey.of("jsc.nextgre_studio.row_in", "1 row in %s ms");
    static final TextKey RUNS_NOW = TextKey.of("jsc.nextgre_studio.runs_now", "Running statement %s of %s");
    static final TextKey WENT = TextKey.of("jsc.nextgre_studio.went", "%s   %s ms");

    // a plan
    static final TextKey DRAWING = TextKey.of("jsc.nextgre_studio.tab.drawing", "Drawing");
    static final TextKey STEPS = TextKey.of("jsc.nextgre_studio.tab.steps", "Steps");
    static final TextKey TWO_PLANS = TextKey.of("jsc.nextgre_studio.tab.two_plans", "Two plans");
    public static final TextKey RULES_TAB = TextKey.of("jsc.nextgre_studio.tab.rules", "Rules");
    public static final TextKey STATISTICS_TAB = TextKey.of("jsc.nextgre_studio.tab.statistics", "Statistics");
    public static final TextKey NO_PLAN = TextKey.of("jsc.nextgre_studio.no_plan",
            "Write a CRAFT, a SELECT or a QUERY, then press Explain (F7) or Explain Analyze (Shift+F7).");
    static final TextKey COUNT = TextKey.of("jsc.nextgre_studio.count", "%s x%s");
    static final TextKey CRAFT_RUNS = TextKey.of("jsc.nextgre_studio.craft_runs", "Craft, %s runs");
    static final TextKey CRAFT_RUN = TextKey.of("jsc.nextgre_studio.craft_run", "Craft, 1 run");
    static final TextKey MACHINE_RUNS = TextKey.of("jsc.nextgre_studio.machine_runs", "Machine, %s runs");
    static final TextKey MACHINE_RUN = TextKey.of("jsc.nextgre_studio.machine_run", "Machine, 1 run");
    public static final CountText ROWS_OUT = new CountText(TextKey.of("jsc.nextgre_studio.rows_out.one", "%s row"),
            TextKey.of("jsc.nextgre_studio.rows_out", "%s rows"));
    public static final TextKey EST_ONLY = TextKey.of("jsc.nextgre_studio.est_only", "est %s");
    public static final TextKey SECONDS = TextKey.of("jsc.nextgre_studio.seconds", "%s s");
    public static final TextKey SO_FAR = TextKey.of("jsc.nextgre_studio.so_far", "%s so far");
    static final TextKey WHERE = TextKey.of("jsc.nextgre_studio.where", "Where");
    static final TextKey RUNS = TextKey.of("jsc.nextgre_studio.runs", "Runs");
    static final TextKey ESTIMATED = TextKey.of("jsc.nextgre_studio.estimated", "Estimated");
    public static final TextKey TOOK = TextKey.of("jsc.nextgre_studio.took", "Took");
    static final TextKey WAITED = TextKey.of("jsc.nextgre_studio.waited", "Waited");
    static final TextKey WITH_UNDER = TextKey.of("jsc.nextgre_studio.with_under", "With all under");
    static final TextKey LEARNED = TextKey.of("jsc.nextgre_studio.learned", "Learned");
    static final TextKey LEARNED_RUNS = TextKey.of("jsc.nextgre_studio.learned_runs", "%s times");
    static final TextKey HINT = TextKey.of("jsc.nextgre_studio.hint", "Hint");
    static final TextKey AT_A_BENCH = TextKey.of("jsc.nextgre_studio.at_a_bench", "a computer");
    static final TextKey AT_A_MACHINE = TextKey.of("jsc.nextgre_studio.at_a_machine", "a machine");
    static final TextKey KIND_CRAFT = TextKey.of("jsc.nextgre_studio.kind.craft", "Craft");
    static final TextKey KIND_PROCESS = TextKey.of("jsc.nextgre_studio.kind.process", "Process");
    static final TextKey KIND_PULL = TextKey.of("jsc.nextgre_studio.kind.pull", "Pull");
    static final TextKey KIND_MISSING = TextKey.of("jsc.nextgre_studio.kind.missing", "Missing");
    static final TextKey KIND_SEEK = TextKey.of("jsc.nextgre_studio.kind.seek", "Index Seek");
    static final TextKey KIND_NOTE = TextKey.of("jsc.nextgre_studio.kind.note", "Note");
    public static final TextKey PLANS_WEIGHED = TextKey.of("jsc.nextgre_studio.plans_weighed", "Plans weighed");
    public static final TextKey ALTERNATIVE = TextKey.of("jsc.nextgre_studio.alternative", "%s. cost %s");
    public static final TextKey ALTERNATIVE_CHOSEN = TextKey.of("jsc.nextgre_studio.alternative_chosen",
            "%s. cost %s, chosen");
    static final TextKey ALTERNATIVE_ASIDE = TextKey.of("jsc.nextgre_studio.alternative_aside", "%s. set aside");
    static final TextKey COMPARE_WITH = TextKey.of("jsc.nextgre_studio.compare_with", "Compare with plan %s");
    static final TextKey LONGER = TextKey.of("jsc.nextgre_studio.longer",
            "%s took %s%% longer than planned, and waited %s for its turn.");
    static final TextKey LONGER_ONLY = TextKey.of("jsc.nextgre_studio.longer_only",
            "%s took %s%% longer than planned.");
    static final TextKey SECOND_MACHINE = TextKey.of("jsc.nextgre_studio.second_machine",
            "A second machine for it would bring the craft down to %s.");
    static final TextKey AS_PLANNED = TextKey.of("jsc.nextgre_studio.as_planned",
            "Every step went as it was planned, or sooner.");
    public static final TextKey LEARNED_BY = TextKey.of("jsc.nextgre_studio.learned_by", "learned: Plan Coach");
    public static final TextKey PLANNING = TextKey.of("jsc.nextgre_studio.planning", "Planning %s ms");
    public static final TextKey EXECUTION = TextKey.of("jsc.nextgre_studio.execution", "Execution %s");
    public static final TextKey EXECUTING = TextKey.of("jsc.nextgre_studio.executing", "Executing");
    public static final TextKey ASKING = TextKey.of("jsc.nextgre_studio.asking", "Asking the network");

    // two plans side by side
    static final TextKey PICK_PLAN = TextKey.of("jsc.nextgre_studio.pick_plan", "Plan %s, %s");
    static final TextKey PICK_WEIGHED = TextKey.of("jsc.nextgre_studio.pick_weighed", "Weighed here: %s");
    static final TextKey ALL_IN = TextKey.of("jsc.nextgre_studio.all_in", "All in %s");
    static final TextKey SOONER = TextKey.of("jsc.nextgre_studio.sooner", "%s sooner than the other");
    static final TextKey SAME_TIME = TextKey.of("jsc.nextgre_studio.same_time", "As long as the other");
    static final TextKey STEP = TextKey.of("jsc.nextgre_studio.step", "Step");

    // the statistics, the rules and the plans kept
    public static final TextKey STATISTIC = TextKey.of("jsc.nextgre_studio.statistic", "Statistic");
    public static final TextKey VALUE = TextKey.of("jsc.nextgre_studio.value", "Value");
    public static final TextKey GATHER = TextKey.of("jsc.nextgre_studio.gather", "Gather Statistics");
    public static final TextKey OWN_RULES = TextKey.of("jsc.nextgre_studio.own_rules", "The planner's rules");
    public static final TextKey ADDED_RULES = TextKey.of("jsc.nextgre_studio.added_rules", "Rules from other mods");
    public static final TextKey OWN_HINTS = TextKey.of("jsc.nextgre_studio.own_hints", "Hints");
    public static final TextKey ADDED_HINTS = TextKey.of("jsc.nextgre_studio.added_hints", "Hints from other mods");
    public static final TextKey PLAN_NUMBER = TextKey.of("jsc.nextgre_studio.plan_number", "Plan");
    public static final TextKey STATEMENT = TextKey.of("jsc.nextgre_studio.statement", "Statement");
    public static final TextKey COST = TextKey.of("jsc.nextgre_studio.cost", "Cost");
    public static final TextKey STATE = TextKey.of("jsc.nextgre_studio.state", "State");
    public static final TextKey PLANNED = TextKey.of("jsc.nextgre_studio.planned", "planned");
    public static final TextKey RUNNING = TextKey.of("jsc.nextgre_studio.running", "running");
    public static final TextKey DONE = TextKey.of("jsc.nextgre_studio.done", "done");
    public static final TextKey SHORT = TextKey.of("jsc.nextgre_studio.short", "fell short");
    public static final TextKey NO_HISTORY = TextKey.of("jsc.nextgre_studio.no_history",
            "No plans yet. Every craft NextgreIQL plans is kept here.");

    // the dashboard
    static final TextKey TILE_DATABASES = TextKey.of("jsc.nextgre_studio.tile.databases", "Databases");
    static final TextKey TILE_TABLES = TextKey.of("jsc.nextgre_studio.tile.tables", "Tables");
    static final TextKey TILE_SESSIONS = TextKey.of("jsc.nextgre_studio.tile.sessions", "Sessions");
    static final TextKey TILE_JOBS = TextKey.of("jsc.nextgre_studio.tile.jobs", "Jobs");
    static final TextKey TILE_PLANS = TextKey.of("jsc.nextgre_studio.tile.plans", "Plans kept");
    static final TextKey LAST_PLANS = TextKey.of("jsc.nextgre_studio.last_plans", "The last plans");
    static final TextKey EST_AND_TOOK = TextKey.of("jsc.nextgre_studio.est_and_took",
            "Reckoned and taken, the newest first");
    static final TextKey WHO_IS_ON = TextKey.of("jsc.nextgre_studio.who_is_on", "Sessions");

    private NextgreStudioTexts() {
    }
}
