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

/** What the YourIQL Workbench's window says. */
@TextHolder
final class YourIqlTexts {

    static final TextKey TITLE = TextKey.of("jsc.youriql_workbench.title", "YourIQL Workbench");

    // the menus
    static final TextKey FILE = TextKey.of("jsc.youriql_workbench.menu.file", "File");
    static final TextKey EDIT = TextKey.of("jsc.youriql_workbench.menu.edit", "Edit");
    static final TextKey VIEW = TextKey.of("jsc.youriql_workbench.menu.view", "View");
    static final TextKey QUERY = TextKey.of("jsc.youriql_workbench.menu.query", "Query");
    static final TextKey DATABASE = TextKey.of("jsc.youriql_workbench.menu.database", "Database");
    static final TextKey SERVER = TextKey.of("jsc.youriql_workbench.menu.server", "Server");
    static final TextKey TOOLS = TextKey.of("jsc.youriql_workbench.menu.tools", "Tools");
    static final TextKey HELP = TextKey.of("jsc.youriql_workbench.menu.help", "Help");
    static final TextKey NEW_QUERY = TextKey.of("jsc.youriql_workbench.new_query", "New query");
    static final TextKey NEW_MODEL = TextKey.of("jsc.youriql_workbench.new_model", "New model");
    static final TextKey OPEN_SCRIPT = TextKey.of("jsc.youriql_workbench.open_script", "Open a script...");
    static final TextKey OPEN_MODEL = TextKey.of("jsc.youriql_workbench.open_model", "Open a model...");
    static final TextKey SAVE = TextKey.of("jsc.youriql_workbench.save", "Save");
    static final TextKey SAVE_AS = TextKey.of("jsc.youriql_workbench.save_as", "Save as...");
    static final TextKey CLOSE = TextKey.of("jsc.youriql_workbench.close", "Close this tab");
    static final TextKey CLOSE_ASKS = TextKey.of("jsc.youriql_workbench.close_asks",
            "%s has changes that are in no file. Close it anyway?");
    static final TextKey UNDO = TextKey.of("jsc.youriql_workbench.undo", "Undo");
    static final TextKey REDO = TextKey.of("jsc.youriql_workbench.redo", "Redo");
    static final TextKey FIND = TextKey.of("jsc.youriql_workbench.find", "Find...");
    static final TextKey SHOW_HELP = TextKey.of("jsc.youriql_workbench.show_help", "Context help and snippets");
    static final TextKey SHOW_OUTPUT = TextKey.of("jsc.youriql_workbench.show_output", "Action output");
    static final TextKey RUN = TextKey.of("jsc.youriql_workbench.run", "Run the script");
    static final TextKey RUN_THIS = TextKey.of("jsc.youriql_workbench.run_this", "Run this statement");
    static final TextKey STOP = TextKey.of("jsc.youriql_workbench.stop", "Stop");
    static final TextKey REVERSE = TextKey.of("jsc.youriql_workbench.reverse", "Draw a database as a model...");
    static final TextKey ROWS_OF_IT = TextKey.of("jsc.youriql_workbench.rows_of_it", "Read its rows");
    static final TextKey USE_IT = TextKey.of("jsc.youriql_workbench.use_it", "Use it as the default schema");
    static final TextKey WRITE_IT = TextKey.of("jsc.youriql_workbench.write_it", "Write what makes it");
    static final TextKey DROP_IT = TextKey.of("jsc.youriql_workbench.drop_it", "Write what drops it");
    static final TextKey DRAW_IT = TextKey.of("jsc.youriql_workbench.draw_it", "Draw it as a model");
    static final TextKey REFRESH = TextKey.of("jsc.youriql_workbench.refresh", "Refresh");
    static final TextKey MANUAL = TextKey.of("jsc.youriql_workbench.manual", "The manual");

    // what stands at the left
    static final TextKey MANAGEMENT = TextKey.of("jsc.youriql_workbench.management", "MANAGEMENT");
    static final TextKey STATUS = TextKey.of("jsc.youriql_workbench.status", "Server Status");
    static final TextKey USERS = TextKey.of("jsc.youriql_workbench.users", "Users and Privileges");
    static final TextKey VARIABLES = TextKey.of("jsc.youriql_workbench.variables", "Status Variables");
    static final TextKey EXPORT = TextKey.of("jsc.youriql_workbench.export", "Data Export");
    static final TextKey IMPORT = TextKey.of("jsc.youriql_workbench.import", "Data Import");
    static final TextKey PERFORMANCE = TextKey.of("jsc.youriql_workbench.performance", "PERFORMANCE");
    static final TextKey DASHBOARD = TextKey.of("jsc.youriql_workbench.dashboard", "Dashboard");
    static final TextKey SLOW = TextKey.of("jsc.youriql_workbench.slow", "Slow queries");
    static final TextKey SCHEMAS = TextKey.of("jsc.youriql_workbench.schemas", "SCHEMAS");
    static final TextKey FILTER_OBJECTS = TextKey.of("jsc.youriql_workbench.filter_objects", "Filter objects");
    static final TextKey TABLES = TextKey.of("jsc.youriql_workbench.tables", "Tables");
    static final TextKey VIEWS = TextKey.of("jsc.youriql_workbench.views", "Views");
    static final TextKey PROCEDURES = TextKey.of("jsc.youriql_workbench.procedures", "Procedures");

    // a query
    static final TextKey QUERY_NUMBER = TextKey.of("jsc.youriql_workbench.query_number", "Query %s");
    static final TextKey LIMIT_TO = TextKey.of("jsc.youriql_workbench.limit_to", "Limit to %s rows");
    static final TextKey NO_LIMIT = TextKey.of("jsc.youriql_workbench.no_limit", "Don't limit");
    static final TextKey RESULT_GRID = TextKey.of("jsc.youriql_workbench.result_grid", "Result Grid");
    static final TextKey FILTER_ROWS = TextKey.of("jsc.youriql_workbench.filter_rows", "Filter rows");
    static final TextKey EDIT_CELLS = TextKey.of("jsc.youriql_workbench.edit_cells", "Edit");
    static final TextKey EXPORT_ROWS = TextKey.of("jsc.youriql_workbench.export_rows", "Export");
    static final TextKey WRAP = TextKey.of("jsc.youriql_workbench.wrap", "Wrap");
    static final TextKey ACTION_OUTPUT = TextKey.of("jsc.youriql_workbench.action_output", "Action Output");
    static final TextKey MILLIS = TextKey.of("jsc.youriql_workbench.millis", "%s ms");
    static final TextKey NO_EDIT = TextKey.of("jsc.youriql_workbench.no_edit",
            "Only the rows of one table, its key among their columns, can be edited here.");
    static final TextKey EDITING = TextKey.of("jsc.youriql_workbench.editing",
            "Press a cell to change it, and Enter to keep it.");
    static final TextKey NO_ROWS_YET = TextKey.of("jsc.youriql_workbench.no_rows_yet",
            "The rows a query reads come here.");
    static final TextKey NOT_CONNECTED = TextKey.of("jsc.youriql_workbench.not_connected",
            "This network runs no YourIQL. Its Mainframe has to have it installed and in use.");

    // beside it
    static final TextKey CONTEXT_HELP = TextKey.of("jsc.youriql_workbench.context_help", "Context help");
    static final TextKey SYNTAX = TextKey.of("jsc.youriql_workbench.syntax", "Syntax");
    static final TextKey SNIPPETS = TextKey.of("jsc.youriql_workbench.snippets", "Snippets");
    static final TextKey LOW_STOCK = TextKey.of("jsc.youriql_workbench.snippet.low_stock", "Low stock");
    static final TextKey RUNNING_CRAFTS = TextKey.of("jsc.youriql_workbench.snippet.crafts", "Crafts under way");
    static final TextKey CRAFT_LACKS = TextKey.of("jsc.youriql_workbench.snippet.craft_lacks", "Craft what lacks");
    static final TextKey HELP_NONE = TextKey.of("jsc.youriql_workbench.help.none",
            "Put the caret on a statement to read what it does and how it is written.");
    static final TextKey HELP_QUERY = TextKey.of("jsc.youriql_workbench.help.query",
            "Reads rows from one table or more. It never changes anything.");
    static final TextKey HELP_SELECT = TextKey.of("jsc.youriql_workbench.help.select",
            "Brings items from the network to this computer, or where it says.");
    static final TextKey HELP_INSERT = TextKey.of("jsc.youriql_workbench.help.insert",
            "Writes new rows in a table, or gives items of this computer to the network.");
    static final TextKey HELP_UPDATE = TextKey.of("jsc.youriql_workbench.help.update",
            "Changes the rows WHERE picks. With no WHERE it changes them all.");
    static final TextKey HELP_DELETE = TextKey.of("jsc.youriql_workbench.help.delete",
            "Takes out the rows WHERE picks, or sends items out to a place.");
    static final TextKey HELP_CRAFT = TextKey.of("jsc.youriql_workbench.help.craft",
            "Has the network make an item from its recipes, and what it lacks for it too.");
    static final TextKey HELP_CREATE = TextKey.of("jsc.youriql_workbench.help.create",
            "Makes a database, a table, a view, a procedure, a job, an index or a trigger.");
    static final TextKey HELP_ALTER = TextKey.of("jsc.youriql_workbench.help.alter",
            "Adds a column to a table or drops one.");
    static final TextKey HELP_DROP = TextKey.of("jsc.youriql_workbench.help.drop",
            "Takes something away for good. It is not asked twice.");
    static final TextKey HELP_USE = TextKey.of("jsc.youriql_workbench.help.use",
            "Chooses the database the statements after it work in.");
    static final TextKey HELP_JOIN = TextKey.of("jsc.youriql_workbench.help.join",
            "Lays the rows of another table beside these, where ON says they belong together.");
    static final TextKey HELP_LOCK = TextKey.of("jsc.youriql_workbench.help.lock",
            "Holds items for you, so nothing else on the network takes them.");

    // the pages of the left
    static final TextKey RUNNING_FOR = TextKey.of("jsc.youriql_workbench.running", "Running on %s");
    static final TextKey TILE_DATABASES = TextKey.of("jsc.youriql_workbench.tile.databases", "Schemas");
    static final TextKey TILE_TABLES = TextKey.of("jsc.youriql_workbench.tile.tables", "Tables");
    static final TextKey TILE_ROWS = TextKey.of("jsc.youriql_workbench.tile.rows", "Rows");
    static final TextKey TILE_SESSIONS = TextKey.of("jsc.youriql_workbench.tile.sessions", "Connections");
    static final TextKey TILE_JOBS = TextKey.of("jsc.youriql_workbench.tile.jobs", "Jobs");
    static final TextKey SIZE_MB = TextKey.of("jsc.youriql_workbench.size_mb", "%s MB");
    static final TextKey WHO_IS_ON = TextKey.of("jsc.youriql_workbench.who_is_on", "Who is connected");
    static final TextKey OTHER_NETWORKS = TextKey.of("jsc.youriql_workbench.other_networks",
            "Other networks, and what they let yours do");
    static final TextKey VARIABLE = TextKey.of("jsc.youriql_workbench.variable", "Variable");
    static final TextKey VALUE = TextKey.of("jsc.youriql_workbench.value", "Value");
    static final TextKey EXPORT_LINE = TextKey.of("jsc.youriql_workbench.export_line",
            "Writes a schema's tables and their rows as a script that makes them again.");
    static final TextKey EXPORT_IT = TextKey.of("jsc.youriql_workbench.export_it", "Export");
    static final TextKey EXPORTING = TextKey.of("jsc.youriql_workbench.exporting", "Reading %s, table %s of %s");
    static final TextKey IMPORT_LINE = TextKey.of("jsc.youriql_workbench.import_line",
            "Runs a script from a file, such as one Data Export wrote, on this server.");
    static final TextKey PICK_FILE = TextKey.of("jsc.youriql_workbench.pick_file", "Choose the file...");
    static final TextKey LAST_TIMES = TextKey.of("jsc.youriql_workbench.last_times",
            "How long the last statements took");
    static final TextKey NOTHING_RAN = TextKey.of("jsc.youriql_workbench.nothing_ran", "No statement ran here yet.");

    // where it begins
    static final TextKey CONNECTIONS = TextKey.of("jsc.youriql_workbench.connections", "Connections");
    static final TextKey MODELS = TextKey.of("jsc.youriql_workbench.models", "Models");
    static final TextKey MODELS_KIND = TextKey.of("jsc.youriql_workbench.models_kind", "Workbench models");
    static final TextKey SAVE_MODEL = TextKey.of("jsc.youriql_workbench.save_model", "Save the model as");
    static final TextKey MODEL_TABLES = TextKey.of("jsc.youriql_workbench.model_tables", "%s tables");
    static final TextKey NO_MODELS = TextKey.of("jsc.youriql_workbench.no_models",
            "A model draws a schema's tables and what each references. Begin one empty, or draw a schema the"
                    + " server has.");

    // a model
    static final TextKey NOT_THERE = TextKey.of("jsc.youriql_workbench.not_there",
            "The server has no schema called %s.");
    static final TextKey BIRDS_EYE = TextKey.of("jsc.youriql_workbench.birds_eye", "Bird's eye");
    static final TextKey FORWARD = TextKey.of("jsc.youriql_workbench.forward", "Forward to server");
    /** The first line of the script a model writes for its server, a comment of the language's. */
    static final CountText FORWARD_REVIEW = new CountText(TextKey.of("jsc.youriql_workbench.forward_review.one",
            "Nothing has run yet: this is the %s statement for the server. Read it, then run it."),
            TextKey.of("jsc.youriql_workbench.forward_review",
                    "Nothing has run yet: these are the %s statements for the server. Read them, then run them."));
    static final TextKey BACKWARD = TextKey.of("jsc.youriql_workbench.backward", "Read from server");
    static final TextKey SAME = TextKey.of("jsc.youriql_workbench.same", "The server has everything drawn here.");
    static final TextKey COLUMNS = TextKey.of("jsc.youriql_workbench.columns", "Columns");
    static final TextKey INDEXES = TextKey.of("jsc.youriql_workbench.indexes", "Indexes");
    static final TextKey FOREIGN_KEYS = TextKey.of("jsc.youriql_workbench.foreign_keys", "Foreign Keys");
    static final TextKey TRIGGERS = TextKey.of("jsc.youriql_workbench.triggers", "Triggers");
    static final TextKey INSERTS = TextKey.of("jsc.youriql_workbench.inserts", "Inserts");
    static final TextKey COLUMN = TextKey.of("jsc.youriql_workbench.column", "Column");
    static final TextKey TYPE = TextKey.of("jsc.youriql_workbench.type", "Type");
    static final TextKey KEY = TextKey.of("jsc.youriql_workbench.key", "Key");
    static final TextKey NULL = TextKey.of("jsc.youriql_workbench.null", "Null");
    static final TextKey DEFAULT = TextKey.of("jsc.youriql_workbench.default", "Default");
    static final TextKey YES = TextKey.of("jsc.youriql_workbench.yes", "yes");
    static final TextKey NO = TextKey.of("jsc.youriql_workbench.no", "no");
    static final TextKey UNIQUE = TextKey.of("jsc.youriql_workbench.unique", "unique");
    static final TextKey ADD_COLUMN = TextKey.of("jsc.youriql_workbench.add_column", "Add a column");
    static final TextKey DROP_COLUMN = TextKey.of("jsc.youriql_workbench.drop_column", "Take this column out");
    static final TextKey ADD_ROW = TextKey.of("jsc.youriql_workbench.add_row", "Add a row");
    static final TextKey ROW_HINT = TextKey.of("jsc.youriql_workbench.row_hint",
            "Its values with commas between them, a text in quotes");
    static final TextKey REFERENCES = TextKey.of("jsc.youriql_workbench.references", "%s takes its values from %s");
    static final TextKey NO_REFERENCES = TextKey.of("jsc.youriql_workbench.no_references",
            "It references no other. Pick the relation tool, then a column, then the key it takes its values from.");
    static final TextKey ON_SERVER = TextKey.of("jsc.youriql_workbench.on_server",
            "The server has none for it. CREATE INDEX and CREATE TRIGGER make them.");
    static final TextKey NEW_COLUMN = TextKey.of("jsc.youriql_workbench.new_column", "column%s");
    static final TextKey PICK_A_TABLE = TextKey.of("jsc.youriql_workbench.pick_a_table",
            "Pick a table to see its columns, or put a new one on the drawing.");
    static final TextKey RENAME_DATABASE = TextKey.of("jsc.youriql_workbench.rename_database", "Schema");
    static final TextKey TOOL_POINT = TextKey.of("jsc.youriql_workbench.tool.point", "Pick and move");
    static final TextKey TOOL_TABLE = TextKey.of("jsc.youriql_workbench.tool.table", "Put a new table");
    static final TextKey TOOL_KEYS = TextKey.of("jsc.youriql_workbench.tool.keys", "Show the keys alone");
    static final TextKey TOOL_ERASE = TextKey.of("jsc.youriql_workbench.tool.erase", "Take a table out");
    static final TextKey TOOL_RELATION = TextKey.of("jsc.youriql_workbench.tool.relation",
            "Relation: a column, then the key it takes its values from");
    static final TextKey TOOL_KEY = TextKey.of("jsc.youriql_workbench.tool.key", "Make a column the key");
    static final TextKey TYPE_NUMBER = TextKey.of("jsc.youriql_workbench.type.int", "number");
    static final TextKey TYPE_REAL = TextKey.of("jsc.youriql_workbench.type.real", "decimal");
    static final TextKey TYPE_TEXT = TextKey.of("jsc.youriql_workbench.type.text", "text");
    static final TextKey TYPE_BOOL = TextKey.of("jsc.youriql_workbench.type.bool", "yes/no");
    static final TextKey TYPE_TIME = TextKey.of("jsc.youriql_workbench.type.time", "date");
    static final TextKey TYPE_ITEM = TextKey.of("jsc.youriql_workbench.type.item", "item");
    static final TextKey TYPE_FILE = TextKey.of("jsc.youriql_workbench.type.file", "file");

    private YourIqlTexts() {
    }
}
