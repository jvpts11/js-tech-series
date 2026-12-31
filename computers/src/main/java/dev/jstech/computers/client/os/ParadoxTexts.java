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

/** What Visual Paradox says in its window, on its first page and of its files. */
@TextHolder
final class ParadoxTexts {

    // menus
    static final TextKey FILE = TextKey.of("jsc.paradox.menu.file", "File");
    static final TextKey EDIT = TextKey.of("jsc.paradox.menu.edit", "Edit");
    static final TextKey VIEW = TextKey.of("jsc.paradox.menu.view", "View");
    static final TextKey DIAGRAM = TextKey.of("jsc.paradox.menu.diagram", "Diagram");
    static final TextKey PLAN = TextKey.of("jsc.paradox.menu.plan", "Plan");
    static final TextKey SERVER = TextKey.of("jsc.paradox.menu.server", "Server");
    static final TextKey HELP = TextKey.of("jsc.paradox.menu.help", "Help");
    static final TextKey NEW_DIAGRAM = TextKey.of("jsc.paradox.new_diagram", "New diagram");
    static final TextKey OPEN = TextKey.of("jsc.paradox.open", "Open");
    static final TextKey FROM_CODE = TextKey.of("jsc.paradox.from_code", "From a code");
    static final TextKey SAVE_AS = TextKey.of("jsc.paradox.save_as", "Save as...");
    static final TextKey EXPORT = TextKey.of("jsc.paradox.export", "Export");
    static final TextKey PRINT = TextKey.of("jsc.paradox.print", "Print");
    static final TextKey CLOSE = TextKey.of("jsc.paradox.close", "Close");
    static final TextKey EXIT = TextKey.of("jsc.paradox.exit", "Exit");
    static final TextKey REDO = TextKey.of("jsc.paradox.redo", "Redo");
    static final TextKey DELETE = TextKey.of("jsc.paradox.delete", "Delete");
    static final TextKey DUPLICATE = TextKey.of("jsc.paradox.duplicate", "Duplicate");
    static final TextKey SELECT_NEXT = TextKey.of("jsc.paradox.select_next", "Select the next");
    static final TextKey LARGER = TextKey.of("jsc.paradox.larger", "Larger");
    static final TextKey SMALLER = TextKey.of("jsc.paradox.smaller", "Smaller");
    static final TextKey ACTUAL = TextKey.of("jsc.paradox.actual", "Its own size");
    static final TextKey ALL_OF_IT = TextKey.of("jsc.paradox.all_of_it", "All of it");
    static final TextKey SIDE = TextKey.of("jsc.paradox.side", "Side panel");
    static final TextKey ARRANGE = TextKey.of("jsc.paradox.arrange", "Arrange");
    static final TextKey TITLE = TextKey.of("jsc.paradox.title", "Title...");
    static final TextKey MANUAL = TextKey.of("jsc.paradox.manual", "Manual");
    static final TextKey PICTURE = TextKey.of("jsc.paradox.export.picture", "A picture");
    static final TextKey WHOLE = TextKey.of("jsc.paradox.export.whole", "The drawing, whole");
    static final TextKey A_CODE = TextKey.of("jsc.paradox.export.code", "A code to share");
    static final TextKey COPIED = TextKey.of("jsc.paradox.export.copied", "copied");
    static final TextKey LIST = TextKey.of("jsc.paradox.export.list", "A list, on paper");
    static final TextKey PRINTER = TextKey.of("jsc.paradox.export.printer", "printer");
    static final TextKey BLUEPRINT = TextKey.of("jsc.paradox.export.blueprint", "A drawing");
    static final TextKey A_TABLE = TextKey.of("jsc.paradox.export.table", "A table");
    static final TextKey DATABASE_WORD = TextKey.of("jsc.paradox.export.database", "database");

    // tools
    static final TextKey NEW = TextKey.of("jsc.paradox.tool.new", "New");
    static final TextKey SAVE = TextKey.of("jsc.paradox.tool.save", "Save");
    static final TextKey UNDO = TextKey.of("jsc.paradox.tool.undo", "Undo");
    static final TextKey NOTE = TextKey.of("jsc.paradox.tool.note", "Note");
    static final TextKey SEND = TextKey.of("jsc.paradox.tool.send", "Send");
    static final TextKey BUILD = TextKey.of("jsc.paradox.tool.build", "Build");
    static final TextKey LINK = TextKey.of("jsc.paradox.tool.link", "Link");

    // the first page
    static final TextKey WHAT = TextKey.of("jsc.paradox.home.what", "What do you want to draw?");
    static final TextKey PRODUCTION = TextKey.of("jsc.paradox.home.production", "Production");
    static final TextKey PRODUCTION_SAYS = TextKey.of("jsc.paradox.home.production.says", "what to make and how fast");
    static final TextKey DATABASE = TextKey.of("jsc.paradox.home.database", "Database");
    static final TextKey DATABASE_SAYS = TextKey.of("jsc.paradox.home.database.says", "tables and their links");
    static final TextKey NETWORK = TextKey.of("jsc.paradox.home.network", "Network");
    static final TextKey NETWORK_SAYS = TextKey.of("jsc.paradox.home.network.says", "computers, racks, cables");
    static final TextKey AUTOMATION = TextKey.of("jsc.paradox.home.automation", "Automation");
    static final TextKey AUTOMATION_SAYS = TextKey.of("jsc.paradox.home.automation.says", "when this, do that");
    static final TextKey CLASSES = TextKey.of("jsc.paradox.home.classes", "Classes");
    static final TextKey CLASSES_SAYS = TextKey.of("jsc.paradox.home.classes.says", "the shape of a program");
    static final TextKey THERE = TextKey.of("jsc.paradox.home.there", "What is there");
    static final TextKey THERE_SAYS = TextKey.of("jsc.paradox.home.there.says", "read it and draw it");
    static final TextKey LAST_OPENED = TextKey.of("jsc.paradox.home.last_opened", "Last opened");
    static final TextKey NONE_OPENED = TextKey.of("jsc.paradox.home.none_opened", "Nothing yet");
    static final TextKey TODAY = TextKey.of("jsc.paradox.home.today", "today");
    static final TextKey YESTERDAY = TextKey.of("jsc.paradox.home.yesterday", "yesterday");
    static final TextKey ON_DAY = TextKey.of("jsc.paradox.home.on_day", "day %s");
    static final TextKey READ_NETWORK = TextKey.of("jsc.paradox.home.read_network", "The network");
    static final TextKey READ_HALL = TextKey.of("jsc.paradox.home.read_hall", "The server room");
    static final TextKey READ_DATABASE = TextKey.of("jsc.paradox.home.read_database", "A database");
    static final TextKey READ_PROJECT = TextKey.of("jsc.paradox.home.read_project", "A program's project");

    // files
    static final TextKey OPEN_TITLE = TextKey.of("jsc.paradox.files.open", "Open a diagram");
    static final TextKey SAVE_TITLE = TextKey.of("jsc.paradox.files.save", "Save the diagram as");
    static final TextKey KIND = TextKey.of("jsc.paradox.files.kind", "Diagrams");
    static final TextKey PICTURE_TITLE = TextKey.of("jsc.paradox.files.picture", "Save the picture as");
    static final TextKey PICTURES = TextKey.of("jsc.paradox.files.pictures", "Pictures");
    static final TextKey NOT_ONE = TextKey.of("jsc.paradox.files.not_one", "That file is no diagram");
    static final TextKey SAVED = TextKey.of("jsc.paradox.files.saved", "Saved in %s");
    static final TextKey UNTITLED = TextKey.of("jsc.paradox.files.untitled", "Untitled");
    static final TextKey CLOSE_ASKS = TextKey.of("jsc.paradox.files.close_asks",
            "%s has changes that were not saved. Close it?");
    static final TextKey CODE_COPIED = TextKey.of("jsc.paradox.code.copied",
            "The code is on the clipboard: paste it wherever you talk");
    static final TextKey CODE_TITLE = TextKey.of("jsc.paradox.code.title", "From a code");
    static final TextKey CODE_ASKS = TextKey.of("jsc.paradox.code.asks",
            "Paste the code somebody shared with you. It holds the whole drawing.");
    static final TextKey CODE_WRONG = TextKey.of("jsc.paradox.code.wrong", "These words are no drawing's code");
    static final TextKey PASTE = TextKey.of("jsc.paradox.code.paste", "Paste");

    // common words
    static final TextKey CANCEL = TextKey.of("jsc.paradox.cancel", "Cancel");
    static final TextKey OK = TextKey.of("jsc.paradox.ok", "OK");
    static final TextKey ADD = TextKey.of("jsc.paradox.add", "Add");
    static final TextKey NAME = TextKey.of("jsc.paradox.name", "Name");
    static final TextKey UNDER = TextKey.of("jsc.paradox.under", "Under it");
    static final TextKey WORDS = TextKey.of("jsc.paradox.words", "Words");
    static final TextKey THIS_NOTE = TextKey.of("jsc.paradox.this_note", "This note");
    static final TextKey THIS_DRAWING = TextKey.of("jsc.paradox.this_drawing", "This drawing");
    static final TextKey NOTHING = TextKey.of("jsc.paradox.nothing", "nothing");
    static final TextKey NOTHING_HERE = TextKey.of("jsc.paradox.nothing_here",
            "Nothing is drawn yet. Pick a tool above.");
    static final TextKey SEARCH = TextKey.of("jsc.paradox.search", "Search");
    static final TextKey NEW_NOTE = TextKey.of("jsc.paradox.new_note", "Write here");
    static final TextKey NO_NETWORK = TextKey.of("jsc.paradox.no_network", "This computer is on no network");
    static final TextKey PICK_FIRST = TextKey.of("jsc.paradox.pick_first", "Click where the line begins");
    static final TextKey PICK_SECOND = TextKey.of("jsc.paradox.pick_second", "Now click where it goes");

    private ParadoxTexts() {
    }
}
