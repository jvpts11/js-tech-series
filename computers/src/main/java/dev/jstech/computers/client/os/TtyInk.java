/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.internet.web.css.CssTyping;
import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.computers.os.nix.NixTyping;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import java.util.ArrayList;
import java.util.List;

/**
 * The colouring of the file a terminal editor has open, read again only when the text changes.
 *
 * <p>A listing is coloured as a listing, source by whichever language claims the file, and anything else is
 * left plain. Working that out means reading the whole text, which a frame cannot afford and does not need:
 * between two keystrokes the answer is the one already worked out.
 */
final class TtyInk {

    private List<List<CodeRuns.Run>> cached = List.of();
    private TextDocument colouredDoc;
    private long colouredRevision;
    private String colouredPath;

    /** The rows' colouring, a list of runs to a row; empty when nothing claims the file. */
    List<List<CodeRuns.Run>> of(final String path, final TextDocument doc) {
        // Keyed on the document's revision rather than its joined text, which would cost the whole file every frame.
        if (doc == this.colouredDoc && doc.revision() == this.colouredRevision && path.equals(this.colouredPath)) {
            return this.cached;
        }
        final String text = doc.text();
        final List<String> lines = new ArrayList<>(doc.lineCount());
        for (int i = 0; i < doc.lineCount(); i++) {
            lines.add(doc.line(i));
        }
        final IProgrammingLanguage language = CodeWorkspace.languageOf(path);
        if (NixTyping.is(path)) {
            this.cached = CodeRuns.byLine(lines, NixTyping.colours(text));
        } else if (CssTyping.is(path)) {
            this.cached = CodeRuns.byLine(lines, CssTyping.colours(lines));
        } else if (CodeWorkspace.isListing(path)) {
            this.cached = CodeWorkspace.colourListing(lines);
        } else if (language == null) {
            this.cached = List.of();
        } else {
            final List<CodeRuns.Span> spans = new ArrayList<>();
            for (final IProgrammingLanguage.Token token : language.tokenize(text)) {
                spans.add(new CodeRuns.Span(token.line(), token.column(), token.length(),
                        switch (token.kind()) {
                            case KEYWORD -> CodeRuns.Ink.KEYWORD;
                            case NAME -> CodeRuns.Ink.NAME;
                            case TEXT -> CodeRuns.Ink.TEXT;
                            case NUMBER -> CodeRuns.Ink.NUMBER;
                            case COMMENT -> CodeRuns.Ink.COMMENT;
                            case SYMBOL -> CodeRuns.Ink.SYMBOL;
                        }));
            }
            this.cached = CodeRuns.byLine(lines, spans);
        }
        this.colouredDoc = doc;
        this.colouredRevision = doc.revision();
        this.colouredPath = path;
        return this.cached;
    }
}
