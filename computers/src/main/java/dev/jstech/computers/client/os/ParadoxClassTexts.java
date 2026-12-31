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

/** What Visual Paradox says of a drawing of a program's classes. */
@TextHolder
final class ParadoxClassTexts {

    static final TextKey CLASS = TextKey.of("jsc.paradox.classes.class", "Class");
    static final TextKey INTERFACE = TextKey.of("jsc.paradox.classes.interface", "Interface");
    static final TextKey ENUM = TextKey.of("jsc.paradox.classes.enum", "Enum");
    static final TextKey READ_PROJECT = TextKey.of("jsc.paradox.classes.read_project", "Read project");
    static final TextKey WRITE_PROJECT = TextKey.of("jsc.paradox.classes.write_project", "Write project");
    static final TextKey OPEN_STUDIO = TextKey.of("jsc.paradox.classes.open_studio", "Open in Virtual Studio");
    static final TextKey STAYS = TextKey.of("jsc.paradox.classes.stays", "What you wrote stays as it is.");

    static final TextKey THIS_PROGRAM = TextKey.of("jsc.paradox.classes.this_program", "This program");
    static final TextKey FOLDER = TextKey.of("jsc.paradox.classes.folder", "Its folder");
    static final TextKey NO_FOLDER = TextKey.of("jsc.paradox.classes.no_folder", "not picked yet");
    static final TextKey PICK_FOLDER = TextKey.of("jsc.paradox.classes.pick_folder", "Pick the project's folder");
    static final TextKey KIND = TextKey.of("jsc.paradox.classes.kind", "What it is");
    static final TextKey STANDS_ON = TextKey.of("jsc.paradox.classes.stands_on", "It extends and does");
    static final TextKey FIELDS = TextKey.of("jsc.paradox.classes.fields", "What it keeps");
    static final TextKey METHODS = TextKey.of("jsc.paradox.classes.methods", "What it can do");
    static final TextKey CONSTANTS = TextKey.of("jsc.paradox.classes.constants", "Its names");
    static final TextKey MEMBERS = TextKey.of("jsc.paradox.classes.members", "Members");
    static final TextKey CODE = TextKey.of("jsc.paradox.classes.code", "Code");
    static final TextKey ADD_FIELD = TextKey.of("jsc.paradox.classes.add_field", "+ Field");
    static final TextKey ADD_METHOD = TextKey.of("jsc.paradox.classes.add_method", "+ Method");
    static final TextKey ADD_NAME = TextKey.of("jsc.paradox.classes.add_name", "+ Name");

    static final TextKey IS_ONE = TextKey.of("jsc.paradox.classes.is_one", "Is one, or does what it says");
    static final TextKey HAS_ONE = TextKey.of("jsc.paradox.classes.has_one", "Has one");
    static final TextKey HAS_MANY = TextKey.of("jsc.paradox.classes.has_many", "Has many");

    static final TextKey SAME = TextKey.of("jsc.paradox.classes.same", "The same as the project");
    static final CountText NOT_WRITTEN = new CountText(
            TextKey.of("jsc.paradox.classes.not_written.one", "%s file to be written"),
            TextKey.of("jsc.paradox.classes.not_written.many", "%s files to be written"));
    static final TextKey NO_PROJECT = TextKey.of("jsc.paradox.classes.no_project", "No project was read yet");
    static final CountText WRITTEN = new CountText(TextKey.of("jsc.paradox.classes.written.one", "%s file written"),
            TextKey.of("jsc.paradox.classes.written.many", "%s files written"));
    static final CountText FILES = new CountText(TextKey.of("jsc.paradox.classes.files.one", "%s file"),
            TextKey.of("jsc.paradox.classes.files.many", "%s files"));
    static final TextKey NONE_THERE = TextKey.of("jsc.paradox.classes.none_there",
            "That folder has no source of Sigma#");

    private ParadoxClassTexts() {
    }
}
