/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import dev.jstech.computers.sigma.ast.CompilationUnit;
import dev.jstech.computers.sigma.lower.Lowerer;
import dev.jstech.computers.sigma.sem.BodyChecker;
import dev.jstech.computers.sigma.sem.BuiltIns;
import dev.jstech.computers.sigma.sem.Declarations;
import dev.jstech.computers.sigma.sem.SemanticModel;
import dev.jstech.computers.sigma.sem.SubsetRules;
import dev.jstech.computers.sigma.sem.SystemDeclarations;
import dev.jstech.computers.sigma.sem.TypeRules;
import dev.jstech.computers.sigma.sem.VersionRules;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads a set of files and works out what they mean: the door into the middle of the compiler.
 *
 * <p>There are two ways in because there are two things a player might be compiling. A program is a
 * set of files with exactly one class the runtime can start, and that is what the compiler builds.
 * A set of classes on their own is still worth checking, which is what an editor does while the
 * program is half written, and asking it for an entry point it does not have yet would be noise.
 */
public final class SigmaSemantics {

    /* How deep one construct may sit inside others, as the parser counts it. */
    private static final int MOST_NESTED = 128;

    private SigmaSemantics() {
    }

    /**
     * What checking produced: the model, everything the compiler had to say about the files, and the
     * tree read from each file, by the file's name.
     */
    public record Result(SemanticModel model, List<Diagnostic> diagnostics, boolean truncated,
                         Map<String, CompilationUnit> units) {

        public Result {
            diagnostics = List.copyOf(diagnostics);
            units = Map.copyOf(units);
        }

        /** Whether the files can go on to the next stage. */
        public boolean ok() {
            return DiagnosticBag.noErrors(this.diagnostics);
        }

        /** The tree read from the file called {@code name}, or null when no file had that name. */
        public CompilationUnit unit(final String name) {
            return this.units.get(name);
        }

        /**
         * The messages one per line, plus a note if any were dropped, in English: the form they take as data, in a
         * file or a log.
         */
        public List<String> lines() {
            return DiagnosticBag.lines(this.diagnostics, this.truncated);
        }
    }

    /** Checks a set of classes: every type, every member and every body, but no entry point. */
    public static Result check(final List<SourceFile> sources) {
        return analyse(sources, Options.check());
    }

    /** Checks a whole program, which also means it has exactly one class the runtime can start. */
    public static Result checkProgram(final List<SourceFile> sources) {
        return analyse(sources, Options.program(LanguageLevel.SIGMA_SHARP, SigmaVersions.NEWEST));
    }

    /** The same, for sources that may only be as much of the language as {@code level} allows. */
    public static Result checkProgram(final List<SourceFile> sources, final LanguageLevel level) {
        return checkProgram(sources, level, SigmaVersions.NEWEST);
    }

    /** The same, held to {@code version} of the language as well; see {@link SigmaVersions}. */
    public static Result checkProgram(final List<SourceFile> sources, final LanguageLevel level, final int version) {
        return analyse(sources, Options.program(level, version));
    }

    /**
     * Checks what it can of sources that may not parse, for an editor.
     *
     * <p>A file being typed is broken most of the time, and an editor still has to say what the
     * program's types are and what their members take. The parser leaves out what it could not read
     * and keeps the rest, so the checker runs over that; what it says about the mistakes is less
     * certain than after a clean parse, which is why the compiler proper stops at the parser.
     */
    public static Result checkTolerant(final List<SourceFile> sources) {
        return analyse(sources, Options.whileTyping());
    }

    private static Result analyse(final List<SourceFile> sources, final Options options) {
        // Each source names itself to the bag before anything is reported, so it starts with no file of its own.
        final DiagnosticBag bag = new DiagnosticBag("");
        try {
            return result(sources, bag, analyse(sources, bag, options));
        } catch (final StackOverflowError deep) {
            final DiagnosticBag refused = tooDeep(sources);
            return new Result(new SemanticModel(), refused.sorted(), refused.wasCapped(), Map.of());
        }
    }

    /** What is said of sources that nest deeper than the compiler can go, found out by going. */
    static DiagnosticBag tooDeep(final List<SourceFile> sources) {
        final DiagnosticBag bag = new DiagnosticBag(sources.isEmpty() ? "" : sources.getFirst().name());
        bag.error(1, 1, SigmaError.NESTING_TOO_DEEP, MOST_NESTED);
        return bag;
    }

    private static Result result(final List<SourceFile> sources, final DiagnosticBag bag, final Analysis analysis) {
        final Map<String, CompilationUnit> units = new LinkedHashMap<>();
        for (final CompilationUnit unit : analysis.units()) {
            units.putIfAbsent(unit.file(), unit);
        }
        return new Result(analysis.model(), bag.sorted(), bag.wasCapped(), units);
    }

    /**
     * Everything the middle of the compiler built, for the stage that writes the assembly.
     *
     * <p>The stage after this one needs more than the model: it has to resolve a type it meets in a
     * cast, and ask what two numbers meet in, which is what these carry. The trees come along, one per
     * source in the order the sources were given, for an editor asking where in a file a caret is.
     */
    record Analysis(SemanticModel model, BuiltIns builtIns, TypeRules rules, Declarations declarations,
                    List<CompilationUnit> units, Lowerer lowered, SystemDeclarations systems) {
    }

    /**
     * What a run of the checker was asked to do.
     *
     * <p>A whole program must also have exactly one class the runtime can start; a tolerant run goes on
     * over a tree the parser had to guess at; the level and the version say how much of the language a
     * source may use.
     */
    record Options(boolean wholeProgram, boolean tolerant, LanguageLevel level, int version, String entry,
                   Set<String> defined) {

        Options {
            defined = defined == null ? Set.of() : Set.copyOf(defined);
        }

        /** Every type, member and body, but no entry point, in the whole language. */
        static Options check() {
            return check(LanguageLevel.SIGMA_SHARP);
        }

        /** The same, held to that language. */
        static Options check(final LanguageLevel level) {
            return new Options(false, false, level, SigmaVersions.NEWEST, null,
                    SigmaVersions.defined(SigmaVersions.NEWEST));
        }

        /** A whole program held to this level and version. */
        static Options program(final LanguageLevel level, final int version) {
            return new Options(true, false, level, version, null, SigmaVersions.defined(version));
        }

        /**
         * The same, started at the class called {@code entry} rather than at the one the program would start at: a
         * service a system's build makes out of the system's own sources.
         */
        static Options startingAt(final LanguageLevel level, final int version, final String entry) {
            return new Options(true, false, level, version, entry, SigmaVersions.defined(version));
        }

        /** What an editor asks for while a file is being typed. */
        static Options whileTyping() {
            return new Options(false, true, LanguageLevel.SIGMA_SHARP, SigmaVersions.NEWEST, null,
                    SigmaVersions.defined(SigmaVersions.NEWEST));
        }

        /** The same, with more symbols defined for the directives: the instruction set, the era, a project's. */
        Options defining(final Collection<String> more) {
            final Set<String> all = new LinkedHashSet<>(this.defined);
            all.addAll(more);
            return new Options(this.wholeProgram, this.tolerant, this.level, this.version, this.entry, all);
        }
    }

    /** Reads and checks into a bag the caller owns, and hands back what the next stage needs. */
    static Analysis analyse(final List<SourceFile> sources, final DiagnosticBag bag, final Options options) {
        final boolean wholeProgram = options.wholeProgram();
        final boolean tolerant = options.tolerant();
        final LanguageLevel level = options.level();
        final int version = options.version();
        final List<CompilationUnit> units = new ArrayList<>();
        /*
         * A program of the new Σ that brings the kernel in is built with the kernel library's own source beside it, and
         * an app of a telephone with the phone library's.
         */
        for (final SourceFile source : PhonePrelude.with(KernelPrelude.with(sources))) {
            bag.setFile(source.name());
            units.add(SigmaFrontEnd.parse(source, bag, options.defined()));
        }
        /*
         * Before anything is resolved, so a source that reached for something the subset does not have is told
         * that and not a string of consequences: a foreach over a List reports the two it wrote, not four more
         * about a type that was never going to be found.
         */
        new SubsetRules(bag).check(units, level);
        new VersionRules(bag).check(units, level, SigmaVersions.held(version));

        final SemanticModel model = new SemanticModel();
        final BuiltIns builtIns = new BuiltIns();
        // Sigma takes C's void* where any pointer is wanted, as malloc's answer is taken in C.
        final TypeRules rules = new TypeRules(builtIns, level == LanguageLevel.SIGMA);
        final Declarations declarations = new Declarations(builtIns, rules, bag, model);
        declarations.holdTo(level, version);
        /*
         * A tree the parser had to guess its way through says nothing reliable about types, so the
         * player gets the mistakes that are certainly there rather than the ones that follow from them.
         * An editor asks anyway, since a file being typed is that tree most of the time.
         */
        if (bag.hasErrors() && !tolerant) {
            return new Analysis(model, builtIns, rules, declarations, units, null, null);
        }
        declarations.declare(units);
        declarations.fill();
        declarations.checkInterfaces();
        declarations.checkOverrides();
        new BodyChecker(builtIns, rules, declarations, bag, model).check(model.declaredTypes());
        // A system's and a desktop's declarations, read once their values are known to be ones the compiler knows.
        final SystemDeclarations systems = new SystemDeclarations(declarations, builtIns, bag);
        systems.read(model.declaredTypes());
        /*
         * After the checking and before anything is written: every question about what the player wrote has
         * been asked by now, and the stage that writes the assembly has fewer shapes to know.
         */
        final Lowerer lowered = new Lowerer(model, builtIns, rules, bag);
        lowered.lower(units);
        if (wholeProgram) {
            bag.setFile(sources.isEmpty() ? "" : sources.getFirst().name());
            declarations.checkEntryPoint(1, 1, options.entry());
        }
        return new Analysis(model, builtIns, rules, declarations, units, lowered, systems);
    }
}
