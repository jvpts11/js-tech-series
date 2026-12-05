/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import dev.jstech.computers.sigma.ast.CompilationUnit;
import dev.jstech.computers.sigma.lex.Lexer;
import dev.jstech.computers.sigma.lex.Token;
import dev.jstech.computers.sigma.parse.CParser;
import dev.jstech.computers.sigma.parse.Parser;
import java.util.List;
import java.util.Set;

/**
 * The one door into the front of the compiler: source text in, a tree and a list of messages out.
 *
 * <p>Nothing here touches the world, a computer or a tick, which is deliberate: reading a program is
 * pure text work, so it can be tested on its own and later run off the tick without moving anything.
 */
public final class SigmaFrontEnd {

    private SigmaFrontEnd() {
    }

    /**
     * What reading one file produced.
     *
     * <p>The tree is always present, because the parser reads as much as it can even after a
     * mistake, but it is only worth passing on when {@link #ok()} says so.
     */
    public record Result(CompilationUnit unit, List<Diagnostic> diagnostics, boolean truncated) {

        public Result {
            diagnostics = List.copyOf(diagnostics);
        }

        /** Whether the file can go on to the next stage. */
        public boolean ok() {
            return DiagnosticBag.noErrors(this.diagnostics);
        }

        /**
         * The messages one per line, plus a note if any were dropped, in English: the form they take as data, in a
         * file or a log.
         */
        public List<String> lines() {
            return DiagnosticBag.lines(this.diagnostics, this.truncated);
        }
    }

    /** Reads one file as far as it can, reporting everything wrong with it on the way. */
    public static Result parse(final SourceFile source) {
        final DiagnosticBag bag = new DiagnosticBag(source.name());
        final CompilationUnit unit = parse(source, bag);
        return new Result(unit, bag.sorted(), bag.wasCapped());
    }

    /**
     * Reads one file into a tree, reporting into a bag the caller owns.
     *
     * <p>This is the form the rest of the compiler uses, because a compilation can span several
     * files and everything they have to say belongs in one list, in one order.
     */
    public static CompilationUnit parse(final SourceFile source, final DiagnosticBag diagnostics) {
        return parse(source, diagnostics, Set.of());
    }

    /** The same, with the symbols the build defines for the file's directives. */
    public static CompilationUnit parse(final SourceFile source, final DiagnosticBag diagnostics,
                                        final Set<String> defined) {
        final Lexer lexer = new Lexer(source, diagnostics, defined);
        final List<Token> tokens = lexer.tokenize();
        // A .sg file is the new Σ, written as C; everything else is Σ#.
        final CompilationUnit unit = LanguageLevel.ofSource(source.name()) == LanguageLevel.SIGMA
                ? new CParser(tokens, diagnostics).parse(source.name())
                : new Parser(tokens, diagnostics).parse(source.name());
        return unit.withDirectives(lexer.preprocessor().directives());
    }
}
