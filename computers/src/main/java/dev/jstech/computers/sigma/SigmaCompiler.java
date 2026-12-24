/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.sigma.emit.Emitter;
import dev.jstech.computers.sigma.sem.SystemDeclarations;
import dev.jstech.computers.vm.listing.AsmMethod;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmType;
import dev.jstech.computers.vm.listing.AsmWriter;
import dev.jstech.computers.vm.listing.Instruction;
import dev.jstech.computers.vm.listing.Opcode;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The compiler, end to end: source files in, an assembly listing out.
 *
 * <p>This is what the shell command runs. Each stage only starts when the one before it found
 * nothing wrong, because a program that does not parse says nothing reliable about its types, and a
 * program whose types do not add up cannot be written down as instructions.
 */
public final class SigmaCompiler {

    private SigmaCompiler() {
    }

    /**
     * What compiling produced: the listing when it worked, everything the compiler had to say, and the system and
     * the desktop the program declares, each null when it declares none.
     */
    public record Result(String assembly, List<Diagnostic> diagnostics, boolean truncated, SystemFacts system,
                         DesktopFacts desktop) {

        public Result {
            diagnostics = List.copyOf(diagnostics);
        }

        /** What compiling produced, for a program that declares no system and no desktop. */
        public Result(final String assembly, final List<Diagnostic> diagnostics, final boolean truncated) {
            this(assembly, diagnostics, truncated, null, null);
        }

        /** Whether there is a listing to run. */
        public boolean ok() {
            return this.assembly != null && DiagnosticBag.noErrors(this.diagnostics);
        }

        /**
         * The messages one per line, plus a note if any were dropped, in English: the form they take as data, in a
         * file or a log.
         */
        public List<String> lines() {
            return DiagnosticBag.lines(this.diagnostics, this.truncated);
        }
    }

    /** Compiles a whole program, which is a set of files with one class the runtime can start. */
    public static Result compile(final List<SourceFile> sources) {
        return compile(sources, AsmProgram.DEFAULT_ISA);
    }

    /**
     * The same, built for that instruction set.
     *
     * <p>Left alone, a program is built for the oldest instruction set that runs it, so that it runs on every
     * machine it could have run on. Building for a newer one is a decision somebody makes, which is why it is asked
     * for.
     */
    public static Result compile(final List<SourceFile> sources, final String isa) {
        return compile(sources, isa, writtenIn(sources));
    }

    /** The language the sources are written in: Σ when every one of them is a .sg file, and Σ# otherwise. */
    public static LanguageLevel writtenIn(final List<SourceFile> sources) {
        for (final SourceFile source : sources) {
            if (LanguageLevel.ofSource(source.name()) != LanguageLevel.SIGMA) {
                return LanguageLevel.SIGMA_SHARP;
            }
        }
        return sources.isEmpty() ? LanguageLevel.SIGMA_SHARP : LanguageLevel.SIGMA;
    }

    /**
     * The same, holding the sources to as much of the language as {@code level} allows.
     *
     * <p>What comes out is the same either way. The smaller language is a subset, so a source it accepts means
     * exactly what it means to the bigger one and is written out as exactly the same listing; the level decides
     * what a source may be, never what it compiles to.
     */
    public static Result compile(final List<SourceFile> sources, final String isa, final LanguageLevel level) {
        return compile(sources, isa, level, SigmaVersions.NEWEST);
    }

    /**
     * The same, held to {@code version} of the language: what came in a later version is refused where it was
     * written, and what the version has compiles exactly as the newest compiles it, since a version only adds.
     */
    public static Result compile(final List<SourceFile> sources, final String isa, final LanguageLevel level,
                                 final int version) {
        return compile(sources, isa, SigmaSemantics.Options.program(level, version));
    }

    /**
     * The same, with more symbols defined for the sources' directives than every build defines: the era of the
     * machine building it, and the ones a project names.
     */
    public static Result compile(final List<SourceFile> sources, final String isa, final LanguageLevel level,
                                 final int version, final Collection<String> defined) {
        return compile(sources, isa, SigmaSemantics.Options.program(level, version).defining(defined));
    }

    /**
     * Checks sources that start nowhere, a library the programs of a system are built with, held to the language
     * they are written in; nothing is written out, and the result says only whether they are right.
     */
    public static Result checked(final List<SourceFile> sources) {
        final DiagnosticBag bag = new DiagnosticBag("");
        SigmaSemantics.analyse(sources, bag, SigmaSemantics.Options.check(writtenIn(sources)));
        return new Result(null, bag.sorted(), bag.wasCapped());
    }

    /**
     * What the sources declare, a system or a desktop, read without making a listing: a desktop is a look and the
     * programs that come with it, with nothing of its own to run. Its listing is null whatever is found.
     */
    public static Result declared(final List<SourceFile> sources) {
        final DiagnosticBag bag = new DiagnosticBag("");
        final SigmaSemantics.Analysis analysis = SigmaSemantics.analyse(sources, bag, SigmaSemantics.Options.check());
        final SystemDeclarations systems = analysis.systems();
        return new Result(null, bag.sorted(), bag.wasCapped(), systems == null ? null : systems.system(),
                systems == null ? null : systems.desktop());
    }

    /**
     * The same, started at the class called {@code entry}: one of the services a system holds in its own sources,
     * which its build writes out as a listing of its own.
     */
    public static Result compileStartingAt(final List<SourceFile> sources, final String isa, final String entry) {
        return compile(sources, isa, SigmaSemantics.Options.startingAt(LanguageLevel.SIGMA_SHARP,
                SigmaVersions.NEWEST, entry));
    }

    /*
     * The parser holds what it reads to so many levels deep, which the stages after it walk by calling themselves. If
     * a source ever finds a shape that is deeper than it counts as, it is refused as too deep: a compiler runs on the
     * server's tick and in the player's editor, and neither may go down with a program that does not build.
     */
    private static Result compile(final List<SourceFile> sources, final String isa,
                                  final SigmaSemantics.Options options) {
        try {
            return build(sources, isa, options);
        } catch (final StackOverflowError deep) {
            final DiagnosticBag bag = SigmaSemantics.tooDeep(sources);
            return new Result(null, bag.sorted(), bag.wasCapped());
        }
    }

    private static Result build(final List<SourceFile> sources, final String isa,
                                final SigmaSemantics.Options options) {
        final DiagnosticBag bag = new DiagnosticBag("");
        // Σ# is built from Σ# alone: a file of the new Σ is refused by name, with the compiler that builds it.
        if (options.level() == LanguageLevel.SIGMA_SHARP) {
            for (final SourceFile source : sources) {
                if (LanguageLevel.ofSource(source.name()) == LanguageLevel.SIGMA) {
                    bag.setFile(source.name());
                    bag.error(1, 1, SigmaError.NOT_SIGMA_SHARP, source.name());
                }
            }
            if (bag.hasErrors()) {
                return new Result(null, bag.sorted(), bag.wasCapped());
            }
        }
        // Every build defines the instruction set it is for, by the name a directive can write.
        final SigmaSemantics.Analysis analysis = SigmaSemantics.analyse(sources, bag,
                options.defining(List.of(SigmaVersions.symbolOf(isa))));
        if (bag.hasErrors()) {
            return new Result(null, bag.sorted(), bag.wasCapped());
        }
        final AsmProgram program = new Emitter(analysis.model(), analysis.rules(), analysis.builtIns(),
                analysis.declarations(), bag, analysis.lowered())
                .forDebugger(options.defined().contains(SigmaVersions.DEBUG)).emit();
        if (bag.hasErrors()) {
            return new Result(null, bag.sorted(), bag.wasCapped());
        }
        program.setIsa(targetOf(program, isa), 1);
        return new Result(AsmWriter.write(program), bag.sorted(), bag.wasCapped(), analysis.systems().system(),
                analysis.systems().desktop());
    }

    /**
     * The instruction set the listing is written for: the one asked for, or the oldest that has what the program
     * turned out to need.
     *
     * <p>Asking for one is a decision somebody made and is left alone, even where an older one would have done.
     * Left alone, the program is read back for the instructions it actually uses and given the oldest machine
     * that has all of them, so it runs on everything it could have run on rather than on everything the newest
     * chip can.
     *
     * <p>An instruction set nothing knows is handed back untouched. It is not this stage's to refuse: a listing for
     * a machine nobody has is refused where a machine reads it, with the name of the one it was built for.
     */
    private static String targetOf(final AsmProgram program, final String isa) {
        final Optional<IsaSpec> baseline = Isas.byId(isa);
        return baseline.map(spec -> Isas.oldestWith(spec, instructionsOf(program)).id()).orElse(isa);
    }

    /**
     * Every kind of instruction the program turned out to be made of. A method an interface asks for has no body,
     * and so is made of none.
     */
    private static Set<Opcode> instructionsOf(final AsmProgram program) {
        final Set<Opcode> used = EnumSet.noneOf(Opcode.class);
        for (final AsmType type : program.types()) {
            for (final AsmMethod method : type.methods()) {
                if (method.body() == null) {
                    continue;
                }
                for (final Instruction instruction : method.body()) {
                    used.add(instruction.opcode());
                }
            }
        }
        return used;
    }
}
