/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.help.HelpLine;
import dev.jstech.computers.gui.help.HelpPages;
import dev.jstech.computers.gui.help.HelpTexts;
import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.os.edit.TtyLook;
import dev.jstech.core.client.guide.GuideRecipes;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.guide.ManualReader;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * man reading an entry of a manual on a Unix that is no Linux: the entry laid out as a manual page of section 7,
 * its headings in capitals at the margin and its text set in under them, read through the pager as every page is.
 *
 * <p>The page is the entry the binder prints, in the player's language, laid out again for the width of the glass
 * when the glass changes size; the keys are the pager's.
 */
public final class ManualPageKeys implements TtyEditor.IKeys {

    private final LessKeys pager = new LessKeys();
    private final GuideRecipes recipes = new GuideRecipes();
    private int laidFor = -1;
    /*
     * Where the reader is: how much of the page's text stands before the line they are on, spaces aside, which is the
     * same however the page is wrapped, and the line it was last put on. Kept for as long as they stay on that line,
     * so a corner dragged through many widths does not walk the page back a little at each.
     */
    private int lettersRead;
    private int laidOn;

    @Override
    public TtyLook look(final TtyEditor editor) {
        return this.pager.look(editor);
    }

    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        this.lay(editor, editor.columns());
    }

    @Override
    public void resized(final TtyEditor editor, final int columns, final int rows) {
        if (columns != this.laidFor) {
            this.lay(editor, columns);
        }
    }

    @Override
    public String status(final TtyEditor editor) {
        final int line = editor.document().cursorLine() + 1;
        final int of = Math.max(1, editor.document().lineCount());
        return GameText.resolve(HelpTexts.MAN_STATUS.with(HelpPages.manName(this.entry(editor)), line, of,
                line * 100 / of));
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        return this.pager.key(editor, key, modifiers);
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        return this.pager.typed(editor, c);
    }

    /**
     * Lays the entry out as a page for that many columns, and puts it in the pager where the reader was: at its top
     * when it opens, and at the same words when it is laid out again.
     */
    private void lay(final TtyEditor editor, final int columns) {
        final TextDocument page = editor.document();
        if (this.laidFor < 0) {
            this.lettersRead = 0;
        } else if (page.cursorLine() != this.laidOn) {
            this.lettersRead = 0;
            for (int i = 0; i < page.cursorLine(); i++) {
                this.lettersRead += letters(page.line(i));
            }
        }
        this.laidFor = columns;
        final String entry = this.entry(editor);
        final List<String> lines = new ArrayList<>();
        final Optional<ManualReader.Article> found = this.article(entry);
        if (found.isEmpty()) {
            lines.add(GameText.resolve(HelpTexts.MAN_NO_ENTRY.with(HelpPages.manName(entry))));
        } else {
            final ManualReader reader = HelpBooks.all().stream()
                    .filter(manual -> manual.article(entry).isPresent()).findFirst().orElseThrow();
            for (final HelpLine line : HelpPages.article(reader, found.get(), HelpPages.Voice.MAN, columns,
                    GameText.LOADED, (type, output) -> HelpSource.recipeLines(this.recipes, type, output))) {
                lines.add(line.text());
            }
        }
        page.setText(String.join("\n", lines));
        this.laidOn = lineAfter(lines, this.lettersRead);
        page.setCursor(this.laidOn, 0);
    }

    /* The line of a page that has {@code read} letters of it before it or on it, its first when none are read. */
    private static int lineAfter(final List<String> lines, final int read) {
        if (read <= 0) {
            return 0;
        }
        int before = 0;
        for (int i = 0; i < lines.size(); i++) {
            before += letters(lines.get(i));
            if (before > read) {
                return i;
            }
        }
        return Math.max(0, lines.size() - 1);
    }

    /* How many letters a line has, its spaces aside. */
    private static int letters(final String line) {
        int count = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) != ' ') {
                count++;
            }
        }
        return count;
    }

    private String entry(final TtyEditor editor) {
        return HelpViews.namesManual(editor.path()) ? HelpViews.manualEntry(editor.path()) : editor.path();
    }

    /** The entry in the first manual holding it, the series' own first. */
    private Optional<ManualReader.Article> article(final String entry) {
        for (final ManualReader reader : HelpBooks.all()) {
            final Optional<ManualReader.Article> found = reader.article(entry);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }
}
