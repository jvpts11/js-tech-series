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

/** What the menus, the bars and the panels of the text editors say, each system's in its own words. */
@TextHolder
final class EditorMenuTexts {

    // The titles.
    static final TextKey FILE = TextKey.of("jsc.editor.menu.file", "File");
    static final TextKey EDIT = TextKey.of("jsc.editor.menu.edit", "Edit");
    static final TextKey SEARCH = TextKey.of("jsc.editor.menu.search", "Search");
    static final TextKey FORMAT = TextKey.of("jsc.editor.menu.format", "Format");
    static final TextKey VIEW = TextKey.of("jsc.editor.menu.view", "View");
    static final TextKey SELECTION = TextKey.of("jsc.editor.menu.selection", "Selection");
    static final TextKey GO = TextKey.of("jsc.editor.menu.go", "Go");
    static final TextKey TOOLS = TextKey.of("jsc.editor.menu.tools", "Tools");
    static final TextKey SESSIONS = TextKey.of("jsc.editor.menu.sessions", "Sessions");
    static final TextKey SETTINGS = TextKey.of("jsc.editor.menu.settings", "Settings");
    static final TextKey DOCUMENTS = TextKey.of("jsc.editor.menu.documents", "Documents");
    static final TextKey OPTIONS = TextKey.of("jsc.editor.menu.options", "Options");
    static final TextKey FONT = TextKey.of("jsc.editor.menu.font", "Font");
    static final TextKey SIZE = TextKey.of("jsc.editor.menu.size", "Size");
    static final TextKey STYLE = TextKey.of("jsc.editor.menu.style", "Style");
    static final TextKey SOUND = TextKey.of("jsc.editor.menu.sound", "Sound");
    static final TextKey WINDOW = TextKey.of("jsc.editor.menu.window", "Window");
    static final TextKey HELP = TextKey.of("jsc.editor.menu.help", "Help");

    // Files.
    static final TextKey NEW = TextKey.of("jsc.editor.item.new", "New");
    static final TextKey NEW_TAB = TextKey.of("jsc.editor.item.new_tab", "New Tab");
    static final TextKey NEW_WINDOW = TextKey.of("jsc.editor.item.new_window", "New Window");
    static final TextKey OPEN = TextKey.of("jsc.editor.item.open", "Open...");
    static final TextKey SAVE = TextKey.of("jsc.editor.item.save", "Save");
    static final TextKey SAVE_AS = TextKey.of("jsc.editor.item.save_as", "Save As...");
    static final TextKey SAVE_ALL = TextKey.of("jsc.editor.item.save_all", "Save All");
    static final TextKey PRINT = TextKey.of("jsc.editor.item.print", "Print...");
    static final TextKey CLOSE = TextKey.of("jsc.editor.item.close", "Close");
    static final TextKey CLOSE_SAVED = TextKey.of("jsc.editor.item.close_saved", "Close Every Saved One");
    static final TextKey EXIT = TextKey.of("jsc.editor.item.exit", "Exit");
    static final TextKey QUIT = TextKey.of("jsc.editor.item.quit", "Quit");
    static final TextKey BROWSE = TextKey.of("jsc.editor.item.browse", "Browse Files...");
    static final TextKey NO_RECENT = TextKey.of("jsc.editor.item.no_recent", "Nothing opened lately");

    // The page.
    static final TextKey UNDO = TextKey.of("jsc.editor.item.undo", "Undo");
    static final TextKey REDO = TextKey.of("jsc.editor.item.redo", "Redo");
    static final TextKey CUT = TextKey.of("jsc.editor.item.cut", "Cut");
    static final TextKey COPY = TextKey.of("jsc.editor.item.copy", "Copy");
    static final TextKey PASTE = TextKey.of("jsc.editor.item.paste", "Paste");
    static final TextKey DELETE = TextKey.of("jsc.editor.item.delete", "Delete");
    static final TextKey CLEAR = TextKey.of("jsc.editor.item.clear", "Clear");
    static final TextKey SELECT_ALL = TextKey.of("jsc.editor.item.select_all", "Select All");
    static final TextKey DESELECT = TextKey.of("jsc.editor.item.deselect", "Deselect");
    static final TextKey TIME_DATE = TextKey.of("jsc.editor.item.time_date", "Time/Date");

    static final TextKey WITH_LABEL = TextKey.of("jsc.editor.with_label", "With:");
    static final TextKey HOUR_AND_DAY = TextKey.of("jsc.editor.hour_and_day", "%s, Day %s");

    // Finding.
    static final TextKey FIND = TextKey.of("jsc.editor.item.find", "Find...");
    static final TextKey FIND_NEXT = TextKey.of("jsc.editor.item.find_next", "Find Next");
    static final TextKey FIND_PREVIOUS = TextKey.of("jsc.editor.item.find_previous", "Find Previous");
    static final TextKey REPLACE = TextKey.of("jsc.editor.item.replace", "Replace...");
    static final TextKey FIND_CHANGE = TextKey.of("jsc.editor.item.find_change", "Find/Change...");
    static final TextKey GO_TO = TextKey.of("jsc.editor.item.go_to", "Go To...");
    static final TextKey GO_TO_LINE = TextKey.of("jsc.editor.item.go_to_line", "Go to Line...");
    static final TextKey PREVIOUS_DOCUMENT = TextKey.of("jsc.editor.item.previous_document", "Previous Document");
    static final TextKey NEXT_DOCUMENT = TextKey.of("jsc.editor.item.next_document", "Next Document");
    static final TextKey BEGINNING = TextKey.of("jsc.editor.item.beginning", "To the Beginning");
    static final TextKey END = TextKey.of("jsc.editor.item.end", "To the End");

    // How it is shown.
    static final TextKey WORD_WRAP = TextKey.of("jsc.editor.item.word_wrap", "Word Wrap");
    static final TextKey WRAP_TO_FIT = TextKey.of("jsc.editor.item.wrap_to_fit", "Wrap to Fit");
    static final TextKey OVERSTRIKE = TextKey.of("jsc.editor.item.overstrike", "Overstrike");
    static final TextKey FONT_ITEM = TextKey.of("jsc.editor.item.font", "Font");
    static final TextKey POINTS = TextKey.of("jsc.editor.item.points", "%s Point");
    static final TextKey STATUS_BAR = TextKey.of("jsc.editor.item.status_bar", "Status Bar");
    static final TextKey STATUS_LINE = TextKey.of("jsc.editor.item.status_line", "Status Line");
    static final TextKey TOOLBAR = TextKey.of("jsc.editor.item.toolbar", "Toolbar");
    static final TextKey ZOOM = TextKey.of("jsc.editor.item.zoom", "Zoom");
    static final TextKey ZOOM_IN = TextKey.of("jsc.editor.item.zoom_in", "Zoom In");
    static final TextKey ZOOM_OUT = TextKey.of("jsc.editor.item.zoom_out", "Zoom Out");
    static final TextKey ZOOM_RESET = TextKey.of("jsc.editor.item.zoom_reset", "Restore Default Zoom");
    static final TextKey LINE_NUMBERS = TextKey.of("jsc.editor.item.line_numbers", "Line Numbers");
    static final TextKey HERE_LIT = TextKey.of("jsc.editor.item.here_lit", "Highlight Current Line");
    static final TextKey SIDE_PANEL = TextKey.of("jsc.editor.item.side_panel", "Side Panel");
    static final TextKey SMALL_MAP = TextKey.of("jsc.editor.item.small_map", "Map of the Text");
    static final TextKey RULER = TextKey.of("jsc.editor.item.ruler", "Ruler");

    // What is done to lines.
    static final TextKey UPPER = TextKey.of("jsc.editor.item.upper", "Uppercase");
    static final TextKey LOWER = TextKey.of("jsc.editor.item.lower", "Lowercase");
    static final TextKey CAPITALIZE = TextKey.of("jsc.editor.item.capitalize", "Capitalize");
    static final TextKey JOIN = TextKey.of("jsc.editor.item.join", "Join Lines");
    static final TextKey SORT = TextKey.of("jsc.editor.item.sort", "Sort Lines");
    static final TextKey TRIM = TextKey.of("jsc.editor.item.trim", "Trim Line Ends");
    static final TextKey STATISTICS = TextKey.of("jsc.editor.item.statistics", "Document Statistics");
    static final TextKey COUNTED = TextKey.of("jsc.editor.counted", "%s lines, %s words, %s characters");
    static final TextKey PARAGRAPH = TextKey.of("jsc.editor.item.paragraph", "Paragraph");
    static final TextKey ALL = TextKey.of("jsc.editor.item.all", "All");
    static final TextKey BOOKMARK = TextKey.of("jsc.editor.item.bookmark", "Set Bookmark");
    static final TextKey NEW_SESSION = TextKey.of("jsc.editor.item.new_session", "New Session");

    // How letters are written.
    static final TextKey PLAIN_TEXT = TextKey.of("jsc.editor.item.plain_text", "Plain Text");
    static final TextKey BOLD = TextKey.of("jsc.editor.item.bold", "Bold");
    static final TextKey ITALIC = TextKey.of("jsc.editor.item.italic", "Italic");
    static final TextKey UNDERLINE = TextKey.of("jsc.editor.item.underline", "Underline");
    static final TextKey OUTLINE = TextKey.of("jsc.editor.item.outline", "Outline");
    static final TextKey SHADOW = TextKey.of("jsc.editor.item.shadow", "Shadow");
    static final TextKey COLOUR = TextKey.of("jsc.editor.item.colour", "Color");
    static final TextKey BLACK = TextKey.of("jsc.editor.colour.black", "Black");
    static final TextKey BLUE = TextKey.of("jsc.editor.colour.blue", "Blue");
    static final TextKey GREEN = TextKey.of("jsc.editor.colour.green", "Green");
    static final TextKey RED = TextKey.of("jsc.editor.colour.red", "Red");
    static final TextKey ORANGE = TextKey.of("jsc.editor.colour.orange", "Orange");
    static final TextKey PURPLE = TextKey.of("jsc.editor.colour.purple", "Purple");
    static final TextKey GREY = TextKey.of("jsc.editor.colour.grey", "Gray");
    static final TextKey REGULAR = TextKey.of("jsc.editor.regular", "Regular");
    static final TextKey BOLD_ITALIC = TextKey.of("jsc.editor.bold_italic", "Bold Italic");
    static final TextKey SPEAK_ALL = TextKey.of("jsc.editor.item.speak_all", "Speak All");
    static final TextKey STOP_SPEAKING = TextKey.of("jsc.editor.item.stop_speaking", "Stop Speaking");
    static final TextKey KEPT_IN_RTF = TextKey.of("jsc.editor.kept_in_rtf",
            "A .txt file keeps plain text alone: save it as .rtf to have styles.");

    // Help.
    static final TextKey HELP_TOPICS = TextKey.of("jsc.editor.item.help_topics", "Help Topics");
    static final TextKey ABOUT = TextKey.of("jsc.editor.item.about", "About %s");
    static final TextKey MINIMIZE = TextKey.of("jsc.editor.item.minimize", "Minimize");
    static final TextKey FILL = TextKey.of("jsc.editor.item.fill", "Zoom Window");

    // The bars.
    static final TextKey CHARACTERS = TextKey.of("jsc.editor.characters", "%s characters");
    static final TextKey CHOSEN_OF = TextKey.of("jsc.editor.chosen_of", "%s of %s characters");
    static final TextKey PERCENT = TextKey.of("jsc.editor.percent", "%s%%");
    static final TextKey LINE_ENDS = TextKey.of("jsc.editor.line_ends", "Unix (LF)");
    static final TextKey SPACES = TextKey.of("jsc.editor.spaces", "Spaces: %s");
    static final TextKey SOFT_TABS = TextKey.of("jsc.editor.soft_tabs", "Soft Tabs: %s");
    static final TextKey TAB_WIDTH = TextKey.of("jsc.editor.tab_width", "Tab Width: %s");
    static final TextKey LINE_COLUMN = TextKey.of("jsc.editor.line_column_long", "Line %s, Column %s");
    static final TextKey INSERT = TextKey.of("jsc.editor.insert", "INSERT");
    static final TextKey OVERWRITE = TextKey.of("jsc.editor.overwrite", "OVERWRITE");
    static final TextKey NORMAL = TextKey.of("jsc.editor.normal", "Normal");
    static final TextKey RICH_TEXT = TextKey.of("jsc.editor.rich_text", "Rich Text");
    static final TextKey LINE_LABEL = TextKey.of("jsc.editor.line_label", "Line:");
    static final TextKey TOTAL = TextKey.of("jsc.editor.total", "Total: %s");
    static final TextKey FILES = TextKey.of("jsc.editor.side.files", "Files");
    static final TextKey BOOKMARKS = TextKey.of("jsc.editor.side.bookmarks", "Bookmarks");
    static final TextKey NO_FOLDER = TextKey.of("jsc.editor.side.no_folder", "Save the page to see its folder.");
    static final TextKey NO_BOOKMARKS = TextKey.of("jsc.editor.side.no_bookmarks", "Ctrl+B marks the line you are on.");

    // The panels that find.
    static final TextKey FIND_WHAT = TextKey.of("jsc.editor.find.what", "Find what:");
    static final TextKey REPLACE_WITH = TextKey.of("jsc.editor.find.with", "Replace with:");
    static final TextKey FIND_TITLE = TextKey.of("jsc.editor.find.title", "Find");
    static final TextKey REPLACE_TITLE = TextKey.of("jsc.editor.find.replace_title", "Replace");
    static final TextKey GO_TITLE = TextKey.of("jsc.editor.find.go_title", "Go To Line");
    static final TextKey CHANGE_TITLE = TextKey.of("jsc.editor.find.change_title", "Text Editor - Find/Change");
    static final TextKey FIND_LABEL = TextKey.of("jsc.editor.find.label", "Find:");
    static final TextKey CHANGE_TO = TextKey.of("jsc.editor.find.change_to", "Change To:");
    static final TextKey NEXT = TextKey.of("jsc.editor.find.next", "Next");
    static final TextKey PREVIOUS = TextKey.of("jsc.editor.find.previous", "Previous");
    static final TextKey REPLACE_ONE = TextKey.of("jsc.editor.find.replace", "Replace");
    static final TextKey REPLACE_ALL = TextKey.of("jsc.editor.find.replace_all", "Replace All");
    static final TextKey CHANGE = TextKey.of("jsc.editor.find.change", "Change");
    static final TextKey CHANGE_ALL = TextKey.of("jsc.editor.find.change_all", "Change All");
    static final TextKey FIND_ONE = TextKey.of("jsc.editor.find.find", "Find");
    static final TextKey GO_THERE = TextKey.of("jsc.editor.find.go", "Go To");
    static final TextKey CANCEL = TextKey.of("jsc.editor.find.cancel", "Cancel");
    static final TextKey MATCH_CASE = TextKey.of("jsc.editor.find.match_case", "Match case");
    static final TextKey DIRECTION = TextKey.of("jsc.editor.find.direction", "Direction");
    static final TextKey UP = TextKey.of("jsc.editor.find.up", "Up");
    static final TextKey DOWN = TextKey.of("jsc.editor.find.down", "Down");

    private EditorMenuTexts() {
    }
}
