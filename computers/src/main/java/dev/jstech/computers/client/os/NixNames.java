/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.nix.NixDisc;
import dev.jstech.computers.os.nix.NixOptions;
import dev.jstech.computers.os.nix.NixTyping;
import dev.jstech.core.client.gui.logic.TextDocument;
import org.jetbrains.annotations.Nullable;

/** The names a NixOS machine's configuration may have in it, for the editor that is open on one. */
final class NixNames {

    /* The options there are, worked out of the programs there are the first time somebody opens such a file. */
    @Nullable
    private static NixOptions options;
    /* The most ways a name may go on that are listed on the editor's one line. */
    private static final int MOST_LISTED = 8;

    private NixNames() {
    }

    static NixOptions options() {
        if (options == null) {
            options = NixDisc.everything();
        }
        return options;
    }

    /** Ends the name the caret is at the end of, as far as it is certain; false when there is no name to end. */
    static boolean end(final TtyEditor editor) {
        if (!NixTyping.is(editor.path())) {
            return false;
        }
        final TextDocument doc = editor.document();
        final StringBuilder before = new StringBuilder();
        for (int i = 0; i < doc.cursorLine(); i++) {
            before.append(doc.line(i)).append('\n');
        }
        final String line = doc.line(doc.cursorLine());
        final String typed = line.substring(0, Math.min(doc.cursorCol(), line.length()));
        // At the beginning of a line Tab goes on setting it in, as it does in any other file.
        if (typed.isBlank()) {
            return false;
        }
        final NixTyping.Ending ending = NixTyping.ending(options(), before.append(typed).toString());
        if (ending.add().isEmpty() && ending.choices().isEmpty()) {
            return false;
        }
        for (int i = 0; i < ending.add().length(); i++) {
            doc.insert(ending.add().charAt(i));
        }
        if (!ending.add().isEmpty()) {
            editor.touched();
        }
        if (!ending.choices().isEmpty()) {
            final int listed = Math.min(MOST_LISTED, ending.choices().size());
            editor.say(String.join("  ", ending.choices().subList(0, listed))
                    + (listed < ending.choices().size() ? "  ..." : ""));
        }
        return true;
    }
}
