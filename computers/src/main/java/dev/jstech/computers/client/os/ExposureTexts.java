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
 * What Exposure says in words of its own: its panes, its problems table, its menus and its status line. File names,
 * the outline's declarations and line numbers are data. Kept apart from the window so the language generator can
 * read it on a server too, where windows do not exist.
 */
@TextHolder
final class ExposureTexts {

    // The window.
    static final TextKey REBUILD_ALL_BUTTON = TextKey.of("jsc.exposure.rebuild_all_button", "Rebuild all");
    static final TextKey OUTLINE = TextKey.of("jsc.exposure.outline", "OUTLINE");
    static final TextKey PROBLEMS = TextKey.of("jsc.exposure.problems", "PROBLEMS (%s)");
    static final TextKey LINE = TextKey.of("jsc.exposure.line", "LINE");
    static final TextKey COMPILER_SAID = TextKey.of("jsc.exposure.compiler_said", "WHAT THE COMPILER SAID");
    static final TextKey EMPTY = TextKey.of("jsc.exposure.empty", "Pick a file, or File > New File");
    static final TextKey PACKAGE_EXPLORER = TextKey.of("jsc.exposure.package_explorer", "PACKAGE EXPLORER");
    static final TextKey CONSOLE = TextKey.of("jsc.exposure.console", "CONSOLE");
    static final TextKey WORKSPACE = TextKey.of("jsc.exposure.workspace", "%s workspace");
    static final TextKey WITH_PROBLEMS = TextKey.of("jsc.exposure.with_problems", "%s of %s program(s) with problems");
    static final TextKey RUN_AS = TextKey.of("jsc.exposure.run_as", "Run As");
    static final TextKey RUN_MENU = TextKey.of("jsc.exposure.run_menu", "Run");
    static final TextKey AS_APPLICATION = TextKey.of("jsc.exposure.as_application", "1 %s Application");
    static final TextKey AS_SERVICE = TextKey.of("jsc.exposure.as_service", "2 %s Service");
    static final TextKey BUILD_PROJECT = TextKey.of("jsc.exposure.build_project", "Build Project");
    static final TextKey CLEAN = TextKey.of("jsc.exposure.clean", "Clean...");
    static final TextKey PROPERTIES = TextKey.of("jsc.exposure.properties", "Properties");
    static final TextKey STARTED = TextKey.of("jsc.exposure.started", "<started> %s [%s] %s");
    static final TextKey APPLICATION = TextKey.of("jsc.exposure.application", "%s Application");
    static final TextKey SERVICE = TextKey.of("jsc.exposure.service", "%s Service");
    static final TextKey CLEANED = TextKey.of("jsc.exposure.cleaned", "Cleaned %s: its bin folder is gone");
    static final TextKey NO_PROJECT = TextKey.of("jsc.exposure.no_project",
            "Pick a project in the Package Explorer first");
    // The New Project wizard.
    static final TextKey NEW_PROJECT = TextKey.of("jsc.exposure.new_project", "New Project");
    static final TextKey NEW_PROJECT_ITEM = TextKey.of("jsc.exposure.new_project_item", "New Project...");
    static final TextKey SELECT_WIZARD = TextKey.of("jsc.exposure.select_wizard", "Select a wizard");
    static final TextKey SELECT_WIZARD_HINT = TextKey.of("jsc.exposure.select_wizard_hint",
            "Create a project in Σ# or Σ");
    static final TextKey FILTER = TextKey.of("jsc.exposure.filter", "type filter text");
    static final TextKey GENERAL = TextKey.of("jsc.exposure.general", "General");
    static final TextKey PLAIN_PROJECT = TextKey.of("jsc.exposure.plain_project", "Project");
    static final TextKey CONSOLE_PROJECT = TextKey.of("jsc.exposure.console_project", "%s Console Project");
    static final TextKey DESKTOP_PROJECT = TextKey.of("jsc.exposure.desktop_project", "%s Desktop Project");
    static final TextKey SCRIPT_PROJECT = TextKey.of("jsc.exposure.script_project", "%s Script Project");
    static final TextKey SERVICE_PROJECT = TextKey.of("jsc.exposure.service_project", "%s Service Project");
    static final TextKey LIBRARY_PROJECT = TextKey.of("jsc.exposure.library_project", "%s Library Project");
    static final TextKey PACKAGE_PROJECT = TextKey.of("jsc.exposure.package_project", "%s Package Project");
    static final TextKey SYSTEM_PROJECT = TextKey.of("jsc.exposure.system_project", "%s System Project");
    static final TextKey PROJECT_NAME = TextKey.of("jsc.exposure.project_name", "Project name:");
    static final TextKey GOES_IN = TextKey.of("jsc.exposure.goes_in", "In %s, with src, res and bin");
    static final TextKey BACK = TextKey.of("jsc.exposure.back", "< Back");
    static final TextKey NEXT = TextKey.of("jsc.exposure.next", "Next >");
    static final TextKey FINISH = TextKey.of("jsc.exposure.finish", "Finish");
    static final TextKey NOT_A_NAME = TextKey.of("jsc.exposure.not_a_name",
            "A project's name is one word: letters, digits and _");

    // The menus.
    static final TextKey SOURCE_MENU = TextKey.of("jsc.exposure.source_menu", "Source");
    static final TextKey CLOSE_FILE = TextKey.of("jsc.exposure.close_file", "Close File");
    static final TextKey REBUILD_ALL = TextKey.of("jsc.exposure.rebuild_all", "Rebuild All");
    static final TextKey RUN_AT_TERMINAL = TextKey.of("jsc.exposure.run_at_terminal", "Run at Terminal");

    // What it says back.
    static final TextKey NOT_A_PROGRAM = TextKey.of("jsc.exposure.not_a_program", "%s is not a program to run");

    private ExposureTexts() {
    }
}
