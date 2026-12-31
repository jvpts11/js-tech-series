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

/** What Visual Paradox says of a drawing of tables. */
@TextHolder
final class ParadoxTableTexts {

    static final TextKey TABLE = TextKey.of("jsc.paradox.tables.table", "Table");
    static final TextKey ITEM_TABLE = TextKey.of("jsc.paradox.tables.item_table", "Item table");
    static final TextKey VIEW = TextKey.of("jsc.paradox.tables.view", "View");
    static final TextKey AREA = TextKey.of("jsc.paradox.tables.area", "Area");
    static final TextKey READ_SERVER = TextKey.of("jsc.paradox.tables.read_server", "Read server");
    static final TextKey SEND_TO_SERVER = TextKey.of("jsc.paradox.tables.send_to_server", "Send to server");
    static final TextKey SAVE_AS_IQL = TextKey.of("jsc.paradox.tables.save_as_iql", "Save as IQL");
    static final TextKey ON = TextKey.of("jsc.paradox.tables.on", "on %s");
    static final TextKey HOLDS_ITEMS = TextKey.of("jsc.paradox.tables.holds_items", "holds the real items");
    static final TextKey NEW = TextKey.of("jsc.paradox.tables.new", "new");
    static final TextKey CHANGED = TextKey.of("jsc.paradox.tables.changed", "changed");
    static final TextKey DIFFERS = TextKey.of("jsc.paradox.tables.differs", "differs");

    static final TextKey THIS_DATABASE = TextKey.of("jsc.paradox.tables.this_database", "This database");
    static final TextKey ITS_NAME = TextKey.of("jsc.paradox.tables.its_name", "Its name");
    static final TextKey COLUMN = TextKey.of("jsc.paradox.tables.column", "Column");
    static final TextKey ADD_COLUMN = TextKey.of("jsc.paradox.tables.add_column", "Add a column");
    static final TextKey REMOVE_COLUMN = TextKey.of("jsc.paradox.tables.remove_column", "Take this column off");
    static final TextKey KIND = TextKey.of("jsc.paradox.tables.kind", "Kind");
    static final TextKey STARTS_AS = TextKey.of("jsc.paradox.tables.starts_as", "Starts as");
    static final TextKey KEY = TextKey.of("jsc.paradox.tables.key", "Key");
    static final TextKey NEVER_EMPTY = TextKey.of("jsc.paradox.tables.never_empty", "Never empty");
    static final TextKey NEVER_TWICE = TextKey.of("jsc.paradox.tables.never_twice", "Never twice");
    static final TextKey LINKS = TextKey.of("jsc.paradox.tables.links", "Links");
    static final TextKey A_RULE = TextKey.of("jsc.paradox.tables.a_rule", "a rule");
    static final TextKey DRAWN = TextKey.of("jsc.paradox.tables.drawn", "drawn");
    static final TextKey ON_SERVER = TextKey.of("jsc.paradox.tables.on_server", "On the server");
    static final TextKey AS_DRAWN = TextKey.of("jsc.paradox.tables.as_drawn", "As drawn");
    static final TextKey NEW_ONES = TextKey.of("jsc.paradox.tables.new_ones", "New");
    static final TextKey CHANGED_ONES = TextKey.of("jsc.paradox.tables.changed_ones", "Changed");
    static final TextKey READS = TextKey.of("jsc.paradox.tables.reads", "What it reads");
    static final TextKey RULE_LINK = TextKey.of("jsc.paradox.tables.rule_link", "A rule: one takes its values from it");
    static final TextKey OTHER_TYPE = TextKey.of("jsc.paradox.tables.other_type",
            "%s holds another type than %s, so it cannot take its values from it");
    static final TextKey DRAWN_LINK = TextKey.of("jsc.paradox.tables.drawn_link", "Only drawn");
    static final TextKey COLOUR = TextKey.of("jsc.paradox.tables.colour", "Another colour");

    static final TextKey READ_FROM = TextKey.of("jsc.paradox.tables.read_from", "Read from %s");
    static final TextKey NOT_COMPARED = TextKey.of("jsc.paradox.tables.not_compared", "Not compared with a server");
    static final TextKey SAME_AS = TextKey.of("jsc.paradox.tables.same_as", "The same as the server");
    static final TextKey COUNTS = TextKey.of("jsc.paradox.tables.counts", "%s new, %s changed");
    static final TextKey WHICH_DATABASE = TextKey.of("jsc.paradox.tables.which_database",
            "Pick a database under Read server");
    static final TextKey NO_SERVER = TextKey.of("jsc.paradox.tables.no_server",
            "No IQL engine of the network answered");

    // sending
    static final TextKey SERVER = TextKey.of("jsc.paradox.tables.server", "Server");
    static final TextKey DATABASE = TextKey.of("jsc.paradox.tables.database", "Database");
    static final TextKey WHAT_CHANGES = TextKey.of("jsc.paradox.tables.what_changes", "What changes");
    static final TextKey AS_IQL = TextKey.of("jsc.paradox.tables.as_iql", "As IQL");
    static final TextKey NEW_TABLE = TextKey.of("jsc.paradox.tables.new_table", "new table");
    static final CountText MORE_COLUMNS = new CountText(
            TextKey.of("jsc.paradox.tables.more_columns.one", "%s more column"),
            TextKey.of("jsc.paradox.tables.more_columns.many", "%s more columns"));
    static final CountText MORE_REFERENCES = new CountText(
            TextKey.of("jsc.paradox.tables.more_references.one", "%s more reference"),
            TextKey.of("jsc.paradox.tables.more_references.many", "%s more references"));
    static final TextKey AS_IT_IS = TextKey.of("jsc.paradox.tables.as_it_is", "as it is");
    static final TextKey STAYS = TextKey.of("jsc.paradox.tables.stays", "a column differs, it stays as it is");
    static final TextKey NO_ROW_LOST = TextKey.of("jsc.paradox.tables.no_row_lost",
            "No row is lost. The rows there are stay, their new columns empty.");
    static final TextKey NOTHING_TO_SEND = TextKey.of("jsc.paradox.tables.nothing_to_send",
            "The server has all of it. There is nothing to send.");
    static final TextKey COPY_FIRST = TextKey.of("jsc.paradox.tables.copy_first", "Copy the database first");
    static final TextKey SENT = TextKey.of("jsc.paradox.tables.sent", "The server has it all now");
    static final TextKey SCRIPT_TITLE = TextKey.of("jsc.paradox.tables.script_title", "Save the script as");
    static final TextKey SCRIPTS = TextKey.of("jsc.paradox.tables.scripts", "IQL scripts");

    private ParadoxTableTexts() {
    }
}
