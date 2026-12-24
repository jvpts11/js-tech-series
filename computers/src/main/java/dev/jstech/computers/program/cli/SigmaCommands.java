/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.sigma.Diagnostic;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.AsmWriter;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The verbs the Σ# toolchain brings to the prompt: one to compile a program, one to run it, and one
 * to wrap it up so somebody else can.
 *
 * <p>None exists until its package is installed, the way any other package's verbs do not. All are
 * ordinary shell commands with no window of their own, because writing, running and packaging a program
 * is done where the files are.
 */
@TextHolder
public final class SigmaCommands {

    /** The id of the compiler package, as the Mirror serves it. */
    public static final String COMPILER = "jsc:sgsc";

    /** The id of the runtime package. */
    public static final String RUNTIME = "jsc:sigma";

    /**
     * The id of the smaller language's compiler, which is a package of its own.
     *
     * <p>It is the toolchain the earliest machines can hold: a compiler and nothing else, since what it writes is
     * the assembly the machine already runs and needs no runtime brought along beside it.
     */
    public static final String SUBSET_COMPILER = "jsc:scc";

    /** The extension a program is written in, in each language, and the one it is compiled to. */
    private static final String SOURCE = "." + LanguageLevel.SIGMA_SHARP.sourceExtension();
    private static final String SUBSET_SOURCE = "." + LanguageLevel.SIGMA.sourceExtension();
    private static final String ASSEMBLY = ".asm";
    /** The folder the editors keep a program's sources in, which a build with no file named looks in too. */
    private static final String SOURCE_FOLDER = "src";

    /* What more than one of the verbs says: a file written, and the files a runtime takes. */
    private static final TextKey WROTE = TextKey.of("jsc.cli.sigma.wrote", "wrote %s");
    private static final TextKey FILE_OF = TextKey.of("jsc.cli.sigma.file_of", "<file%s>");

    private SigmaCommands() {
    }

    /** Every verb, for the shell to register. */
    public static List<ICliCommand> all() {
        return List.of(
                new Compile(LanguageLevel.SIGMA_SHARP.compiler(), SOURCE, COMPILER, LanguageLevel.SIGMA_SHARP,
                        Isas.oldestFor(LanguageLevel.SIGMA_SHARP).id()),
                new Compile(LanguageLevel.SIGMA.compiler(), SUBSET_SOURCE, SUBSET_COMPILER, LanguageLevel.SIGMA,
                        Isas.oldestFor(LanguageLevel.SIGMA).id()),
                new Run(), new Pack(), new SgdbCommand());
    }

    /** Whether that package is installed on the computer. */
    public static boolean installed(final ICliComputer computer, final String id) {
        for (final ICliComputer.ProgramInfo program : computer.programs()) {
            if (id.equalsIgnoreCase(program.id())) {
                return true;
            }
        }
        return false;
    }

    /** A path typed at the prompt as {@code computer}'s own file calls take it ({@link PosixPath#typed}). */
    static String at(final ICliComputer computer, final String path) {
        return PosixPath.typed(computer, path);
    }

    /**
     * Compiles one or more source files into one assembly listing.
     *
     * <p>One command for both languages, because compiling is the same work: the language a source may be decides
     * what the compiler accepts, never what it writes. A program the smaller language takes compiles to the very
     * listing the bigger one would have written for it, which is what makes it a subset in fact and not in name.
     */
    @TextHolder
    static final class Compile implements ICliCommand {

        private final String verb;
        private final String extension;
        private final String packageId;
        private final LanguageLevel level;
        /*
         * The oldest machine this language runs on, which is where a program starts before what it turned out
         * to use is allowed to push it up. The smaller language exists for the oldest machines of all, so its
         * programs begin there; the full one begins where its own library does.
         */
        private final String baseline;

        /* The language's name goes in as it is written, the same in every language. */
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.sigma.compile.summary",
                "compile a %s program into the assembly a machine runs");
        /* The source's extension, then the assembly's. */
        private static final TextKey USAGE = TextKey.of("jsc.cli.sigma.compile.usage",
                "<file%1$s> [more%1$s ...] [-o <out%2$s>] [--arch <isa>] [--lang <version>] [--debug]");
        /* The compiler's own line, first of all it says: the language's name, then the package's version. */
        private static final TextKey BANNER = TextKey.of("jsc.cli.sigma.compile.banner", "%s Compiler %s");
        /* The file, its language, this compiler, the language it builds, and the compiler of the file's language. */
        private static final TextKey OTHER_LANGUAGE = TextKey.of("jsc.cli.sigma.compile.other_language",
                "%s is a %s file; %s builds %s only: build it with %s");
        /* What was asked, the language's name, and the first and newest version there are. */
        private static final TextKey NO_VERSION = TextKey.of("jsc.cli.sigma.compile.no_version",
                "'%s' is not a version of %s; there are %s to %s");
        /* The language's name and the version the installed compiler knows, then what was asked. */
        private static final TextKey ABOVE_INSTALLED = TextKey.of("jsc.cli.sigma.compile.above_installed",
                "this compiler knows %1$s %2$s at most; %1$s %3$s needs a newer one");
        private static final TextKey NO_ISA = TextKey.of("jsc.cli.sigma.compile.no_isa",
                "no instruction set is called '%s'; there is %s");
        private static final TextKey SIGMA_ONLY = TextKey.of("jsc.cli.sigma.compile.sigma_only",
                "%s runs Σ only; write it in Σ and build it with scc");
        private static final TextKey ONE_ERROR = TextKey.of("jsc.cli.sigma.compile.one_error",
                "1 error, nothing was written");
        private static final TextKey ERRORS = TextKey.of("jsc.cli.sigma.compile.errors",
                "%s errors, nothing was written");
        private static final TextKey RUN_IT = TextKey.of("jsc.cli.sigma.compile.run_it", "run it with: sigma run %s");
        /*
         * A Vintage machine can never hold the runtime (it stays Legacy and up), so what it wrote is run by its
         * own name at the prompt instead, exactly as a program of that machine's own day was: no extension on
         * MC-DOS, and the current directory spelled out on the family that never runs one without being told to.
         */
        private static final TextKey RUN_IT_BY_NAME =
                TextKey.of("jsc.cli.sigma.compile.run_it_by_name", "run it with: %s");
        /* A build for the debugger: what it wrote, and how the debugger is started on it. */
        private static final TextKey WROTE_FOR_DEBUGGER = TextKey.of("jsc.cli.sigma.compile.wrote_for_debugger",
                "wrote %s with its lines for the debugger");
        private static final TextKey DEBUG_IT = TextKey.of("jsc.cli.sigma.compile.debug_it",
                "debug it with: sgdb %s");

        Compile(final String verb, final String extension, final String packageId, final LanguageLevel level,
                final String baseline) {
            this.verb = verb;
            this.extension = extension;
            this.packageId = packageId;
            this.level = level;
            this.baseline = baseline;
        }

        @Override
        public String name() {
            return this.verb;
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.PROGRAMMING;
        }

        @Override
        public Text summary() {
            return SUMMARY.with(this.level.full() ? "Σ#" : "Σ");
        }

        @Override
        public Text usage() {
            return USAGE.with(this.extension, ASSEMBLY);
        }

        @Override
        public CommandScope scope() {
            return CommandScope.everywhere().fromPackage(this.packageId);
        }

        @Override
        public void run(final CliContext ctx) {
            final List<String> paths = new ArrayList<>();
            String out = null;
            String arch = null;
            String lang = null;
            boolean debug = false;
            for (int i = 0; i < ctx.args().size(); i++) {
                final String arg = ctx.args().get(i);
                if ("--debug".equals(arg)) {
                    debug = true;
                } else if ("-o".equals(arg)) {
                    i++;
                    out = i < ctx.args().size() ? ctx.args().get(i) : null;
                } else if ("--arch".equals(arg)) {
                    i++;
                    arch = i < ctx.args().size() ? ctx.args().get(i) : null;
                } else if ("--lang".equals(arg)) {
                    i++;
                    lang = i < ctx.args().size() ? ctx.args().get(i) : "";
                } else {
                    paths.add(arg);
                }
            }
            if (paths.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(this.verb, this.usage()));
                return;
            }
            /*
             * The version lives in the package: the compiler installed here knows the language up to its major
             * number, and says which it is before anything else, as a compiler of the real world does. A build
             * may ask for an older version, never a newer one; that takes updating the compiler.
             */
            final String installed = ctx.computer().installedVersion(this.packageId);
            ctx.out().line(BANNER.with(this.level.mark(),
                    installed.isBlank() ? ProgramVersions.of(this.packageId) : installed));
            final int ceiling = SigmaVersions.ofPackage(installed);
            int version = ceiling;
            if (lang != null) {
                final int asked = parseVersion(lang);
                if (!SigmaVersions.known(asked)) {
                    ctx.out().error(CliTexts.SAID_BY.with(this.verb, NO_VERSION.with(lang, this.level.mark(),
                            SigmaVersions.FIRST, SigmaVersions.NEWEST)));
                    return;
                }
                if (asked > ceiling) {
                    ctx.out().error(CliTexts.SAID_BY.with(this.verb,
                            ABOVE_INSTALLED.with(this.level.mark(), ceiling, asked)));
                    return;
                }
                version = asked;
            }
            /*
             * Asked for by id or by the name it is written under, and refused before anything is compiled: a
             * listing built for an instruction set nothing answers to would be a file no machine anywhere runs. The
             * flag keeps the name compilers of the real world give it.
             */
            String isa = this.baseline;
            if (arch != null) {
                final Optional<IsaSpec> asked = Isas.find(arch);
                if (asked.isEmpty()) {
                    ctx.out().error(CliTexts.SAID_BY.with(this.verb, NO_ISA.with(arch, isaNames())));
                    return;
                }
                isa = asked.get().id();
            }
            /*
             * The oldest machines run the smaller language and nothing else, and the way that is kept true is
             * here rather than at the machine: a listing they could load can only ever have been written from a
             * source they could have held. Refused before anything is compiled, with the way to do it.
             */
            if (this.level.full() && Isas.IA_16.id().equals(isa)) {
                ctx.out().error(CliTexts.SAID_BY.with(this.verb, SIGMA_ONLY.with(Isas.IA_16.name())));
                return;
            }

            final List<SourceFile> sources = new ArrayList<>();
            for (final String path : paths) {
                // A file of the other language is refused by name, with the compiler that builds it.
                final LanguageLevel written = LanguageLevel.ofSource(leaf(path));
                if (written != null && written != this.level) {
                    ctx.out().error(CliTexts.SAID_BY.with(this.verb, OTHER_LANGUAGE.with(leaf(path),
                            written.mark(), this.verb, this.level.mark(), written.compiler())));
                    return;
                }
                final ICliComputer.FsResult read = ctx.computer().readFile(at(ctx.computer(), path));
                if (!read.ok()) {
                    ctx.out().error(CliTexts.SAID_BY.with(this.verb, read.message()));
                    return;
                }
                sources.add(new SourceFile(leaf(path), read.message().english()));
            }

            /*
             * The machine's era is a symbol its directives can ask about, as the instruction set is; a build for the
             * debugger defines DEBUG, which is also what makes the compiler write the lines the debugger reads.
             */
            final List<String> defined = new ArrayList<>(List.of(SigmaVersions.symbolOf(ctx.computer().era().id())));
            if (debug) {
                defined.add(SigmaVersions.DEBUG);
            }
            final SigmaCompiler.Result built = SigmaCompiler.compile(sources, isa, this.level, version, defined);
            final List<Diagnostic> diagnostics = built.diagnostics();
            final String assembly = built.ok() ? built.assembly() : null;
            for (final Diagnostic diagnostic : diagnostics) {
                if (diagnostic.isError()) {
                    ctx.out().error(diagnostic.text());
                } else {
                    ctx.out().dim(diagnostic.text());
                }
            }
            if (assembly == null) {
                ctx.computer().report(JscEvents.SIGMA_COMPILE_ERROR, "");
                final long errors = diagnostics.stream().filter(Diagnostic::isError).count();
                ctx.out().error(CliTexts.SAID_BY.with(this.verb, errors == 1 ? ONE_ERROR : ERRORS.with(errors)));
                return;
            }
            final String target = out != null ? out : compiled(paths.getFirst());
            final ICliComputer.FsResult written = ctx.computer().writeFile(at(ctx.computer(), target), assembly);
            if (!written.ok()) {
                ctx.out().error(CliTexts.SAID_BY.with(this.verb, written.message()));
                return;
            }
            ctx.out().ok(CliTexts.SAID_BY.with(this.verb,
                    debug ? WROTE_FOR_DEBUGGER.with(target) : WROTE.with(target)));
            if (this.level == LanguageLevel.SIGMA && ctx.computer().platform() == Platform.MC_DOS) {
                ctx.computer().report(JscEvents.SIGMA_ON_DOS, "");
            }
            // Compiling is not running, and the prompt is the place to say how the second is done.
            ctx.out().dim(debug ? DEBUG_IT.with(target) : runIt(ctx.computer(), target));
        }

        /** A version as typed after {@code --lang}, or zero when it is not a number at all. */
        private static int parseVersion(final String typed) {
            try {
                return Integer.parseInt(typed.trim());
            } catch (final NumberFormatException notANumber) {
                return 0;
            }
        }

        /**
         * How the prompt says a listing is run: by name on a machine that will never hold the runtime, or the
         * runtime's own verb everywhere else.
         */
        private static Text runIt(final ICliComputer computer, final String target) {
            if (computer.era() != HardwareEra.VINTAGE) {
                return RUN_IT.with(target);
            }
            final String bareName = target.toLowerCase(Locale.ROOT).endsWith(ASSEMBLY)
                    ? target.substring(0, target.length() - ASSEMBLY.length()) : target;
            return switch (computer.platform()) {
                case MC_DOS -> RUN_IT_BY_NAME.with(bareName);
                // Only a name with no slash of its own needs one put on it; one already there is run as written.
                case UNIX -> RUN_IT_BY_NAME.with(bareName.indexOf('/') < 0 ? "./" + bareName : bareName);
                default -> RUN_IT.with(target);
            };
        }

        /** The instruction sets there are, by name, for the person who asked for one that is not there. */
        private static String isaNames() {
            final List<String> names = new ArrayList<>();
            for (final IsaSpec one : Isas.all()) {
                names.add(one.name());
            }
            return String.join(", ", names);
        }

        /** The name a source file compiles to: the same name, with the assembly's extension. */
        static String compiled(final String path) {
            final int dot = path.lastIndexOf('.');
            final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            return dot > slash ? path.substring(0, dot) + ASSEMBLY : path + ASSEMBLY;
        }

        /** The file's own name, which is what a diagnostic quotes rather than the path to it. */
        private static String leaf(final String path) {
            final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            return slash < 0 ? path : path.substring(slash + 1);
        }
    }

    /**
     * What one runtime's verb runs: its name at the prompt, the package that brings it, the language
     * it speaks, and the kinds of file it takes.
     */
    record Runtime(String verb, String packageId, String language, List<String> extensions) {

        boolean takes(final String path) {
            final String lower = path.toLowerCase(Locale.ROOT);
            for (final String extension : this.extensions) {
                if (lower.endsWith(extension)) {
                    return true;
                }
            }
            return false;
        }

        Text files() {
            return FILE_OF.with(String.join("|", this.extensions));
        }
    }

    static final Runtime SIGMA = new Runtime("sigma", RUNTIME, "Σ#", List.of(ASSEMBLY, SOURCE, SUBSET_SOURCE));

    /** Starts, stops and lists the programs one runtime is running on this computer. */
    @TextHolder
    static final class Run implements ICliCommand {

        private final Runtime runtime;

        /* The runtime's language and its files go in as they are written. */
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.sigma.run.summary",
                "run a %s program, build one, stop one, or list what is running");
        private static final TextKey USAGE = TextKey.of("jsc.cli.sigma.run.usage",
                "run %s [--heap <n>M] | build <source> [--isa <isa>[,<isa>...]] | stop <id> | ps");
        private static final TextKey RUN_USAGE = TextKey.of("jsc.cli.sigma.run.run_usage", "run %s [--heap <n>M]");
        private static final TextKey BUILD_USAGE = TextKey.of("jsc.cli.sigma.run.build_usage",
                "build [<source> ...|<folder>] [--release] [--listing] [--start] [-o <out.asm>]"
                        + " [--isa <isa>[,<isa>...]] [--lang <version>] | build --os <folder>"
                        + " | build --desktop <name>"
                        + " | build --app <folder> [--target droidix|qos|frames_pocket]");
        /* The program a build with --start starts. */
        private static final TextKey STARTING = TextKey.of("jsc.cli.sigma.run.starting", "start %s");
        /* The source's extension. */
        private static final TextKey NOT_FOR_A_PROCESSOR = TextKey.of("jsc.cli.sigma.run.not_for_a_processor",
                "'.%s' is not the source of a language that builds for a processor");
        /* The instruction sets the listing was built for, by name. */
        private static final TextKey BUILT_FOR = TextKey.of("jsc.cli.sigma.run.built_for", "built for %s");
        /* Said after a source runs: it was compiled on the way in and runs on the runtime of the language named. */
        private static final TextKey ON_THE_RUNTIME = TextKey.of("jsc.cli.sigma.run.on_the_runtime",
                "(not built to a program: it ran on the %s Runtime)");
        private static final TextKey PACKAGE_USAGE = TextKey.of("jsc.cli.sigma.run.package_usage",
                "package [<source>]");
        /* The package's name, its version, the file it went to, and the program in it. */
        private static final TextKey PACKED = TextKey.of("jsc.cli.sigma.run.packed",
                "%s %s -> %s   (%s, its icon, a Start menu entry)");
        private static final TextKey INSTALL_HERE = TextKey.of("jsc.cli.sigma.run.install_here",
                "Install it here: pckmgr install %s");
        private static final TextKey OR_PUBLISH = TextKey.of("jsc.cli.sigma.run.or_publish",
                "or publish it to the Mirror: sgpack publish");
        /** The version a package built at the prompt starts at. */
        private static final String PACKAGE_VERSION = "1.0.0";
        /* The source, the program built from it, the system and the instruction sets it was built for. */
        private static final TextKey BUILT_TO = TextKey.of("jsc.cli.sigma.run.built_to",
                "%s -> %s   (%s, %s)   0 errors");
        private static final TextKey BUILT_WITH_LISTING = TextKey.of("jsc.cli.sigma.run.built_with_listing",
                "%s -> %s, and the listing to read: %s");
        private static final TextKey UNIVERSAL = TextKey.of("jsc.cli.sigma.run.universal",
                "a universal build for %s, which runs on each");
        private static final TextKey STOP_USAGE = TextKey.of("jsc.cli.sigma.run.stop_usage",
                "stop <id>   (as listed by '%s ps')");
        private static final TextKey NOT_A_PROGRAM = TextKey.of("jsc.cli.sigma.run.not_a_program",
                "%s is not a %s program");
        private static final TextKey NONE_RUNNING = TextKey.of("jsc.cli.sigma.run.none_running",
                "no %s programs are running");
        /* The spacing lines the words up over the columns of the rows below it. */
        private static final TextKey HEADER = TextKey.of("jsc.cli.sigma.run.header",
                "  id  name                 state      memory");
        private static final TextKey HELD_OF = TextKey.of("jsc.cli.sigma.run.held_of", "%s of %s");

        Run() {
            this(SIGMA);
        }

        Run(final Runtime runtime) {
            this.runtime = runtime;
        }

        @Override
        public String name() {
            return this.runtime.verb();
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.PROGRAMMING;
        }

        @Override
        public Text summary() {
            return SUMMARY.with(this.runtime.language());
        }

        @Override
        public Text usage() {
            return USAGE.with(this.runtime.files());
        }

        @Override
        public Offered next(final WordAt at) {
            return at.following("run <program> [--heap <size>] | build [--release] [--listing] [--start] [<program>...]"
                    + " [-o <out.asm>] [--isa <isa>] [--lang <version>] | build --os <folder> | build --desktop"
                    + " <name> | package [<program>] | stop <number> | ps", Map.of("program",
                    there -> Offered.filesEnding(this.runtime.extensions()), "number", MachineNames::programs));
        }

        @Override
        public CommandScope scope() {
            return CommandScope.everywhere().fromPackage(this.runtime.packageId());
        }

        @Override
        public void run(final CliContext ctx) {
            switch (ctx.arg(0).toLowerCase(Locale.ROOT)) {
                case "run", "start" -> this.start(ctx);
                case "build" -> this.build(ctx);
                case "package" -> this.pack(ctx);
                case "stop", "kill" -> this.stop(ctx);
                case "ps", "list", "" -> this.list(ctx);
                default -> ctx.out().error(CliTexts.USAGE.with(this.runtime.verb(), this.usage()));
            }
        }

        private void start(final CliContext ctx) {
            final String path = ctx.arg(1);
            if (path.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(this.runtime.verb(), RUN_USAGE.with(this.runtime.files())));
                return;
            }
            if (!this.runtime.takes(path)) {
                ctx.out().error(CliTexts.SAID_BY.with(this.runtime.verb(),
                        NOT_A_PROGRAM.with(path, this.runtime.language())));
                return;
            }
            int heapMb = 0;
            final List<String> arguments = new ArrayList<>();
            for (int i = 2; i < ctx.args().size(); i++) {
                if ("--heap".equals(ctx.args().get(i)) && i < ctx.args().size() - 1) {
                    heapMb = megabytes(ctx.args().get(++i));
                    continue;
                }
                // Everything else after the file is the program's own: what Program.Args reads.
                arguments.add(ctx.args().get(i));
            }
            final ICliComputer.OpResult started = ctx.computer().startSigma(at(ctx.computer(), path), heapMb,
                    arguments);
            if (started.ok()) {
                /*
                 * A program that takes the terminal says nothing of its own; an empty line would sit under the
                 * prompt for no reason, so only a message with something in it becomes a line on the glass.
                 */
                if (!started.message().isEmpty()) {
                    ctx.out().ok(started.message());
                }
                // Source run here is compiled on the way in and runs on the runtime; a built program needs none.
                if (!path.toLowerCase(Locale.ROOT).endsWith(ASSEMBLY)
                        && !MachineListing.mayBeBuilt(extensionOf(path))) {
                    ctx.out().dim(ON_THE_RUNTIME.with(this.runtime.language()));
                }
            } else {
                ctx.out().error(started.message());
            }
        }

        /**
         * Packs the program in the folder the prompt is in for a package manager: built for release, with its icon and
         * a Start menu entry, as {@code bin\name-1.0.0.pkg}, which {@code pckmgr install} installs here and
         * {@code sgpack publish} sends to the Mirror.
         */
        private void pack(final CliContext ctx) {
            final String verb = this.runtime.verb();
            final List<String> sources = ctx.arg(1).isEmpty() ? sourcesHere(ctx.computer())
                    : List.of(ctx.arg(1));
            if (sources.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(verb, PACKAGE_USAGE));
                return;
            }
            final List<IProgrammingLanguage.SourceText> texts = new ArrayList<>();
            for (final String path : sources) {
                final ICliComputer.FsResult read = ctx.computer().readFile(at(ctx.computer(), path));
                if (!read.ok()) {
                    ctx.out().error(CliTexts.SAID_BY.with(verb, read.message()));
                    return;
                }
                texts.add(new IProgrammingLanguage.SourceText(Compile.leaf(path), read.message().english()));
            }
            final IProgrammingLanguage language = JsComputersApi.languages().sourceOf(extensionOf(sources.getFirst()));
            if (language == null) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, NOT_FOR_A_PROCESSOR.with(extensionOf(sources.getFirst()))));
                return;
            }
            final IProgrammingLanguage.CompileReport said = language.report(texts,
                    new IProgrammingLanguage.CompileOptions("", IProgrammingLanguage.CompileOptions.NEWEST,
                            List.of(SigmaVersions.symbolOf(ctx.computer().era().id()))));
            final IProgrammingLanguage.CompileResult built = said.result();
            if (!built.ok()) {
                said.lines().forEach(ctx.out()::error);
                return;
            }
            final BuiltProgram made = BuiltProgram.write(ctx.computer(), sources.getFirst(), built.binary(), true,
                    false, "");
            if (!made.failure().isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, made.failure()));
                return;
            }
            final String leaf = Compile.leaf(made.program());
            final String name = Compile.leaf(sources.getFirst()).replaceAll("\\.[^.]*$", "")
                    .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]", "-");
            final Manifest manifest = new Manifest(name, PACKAGE_VERSION, "", leaf, Manifest.DEFAULT_ICON,
                    MachinePrograms.DEFAULT_HEAP_MB, List.of(leaf), "");
            final Packed packed = new Packed(manifest, Map.of(leaf, built.binary()));
            if (!packed.problemTexts().isEmpty()) {
                for (final Text one : packed.problemTexts()) {
                    ctx.out().error(CliTexts.SAID_BY.with(verb, one));
                }
                return;
            }
            final String separator = ctx.computer().shellFamily() == ShellFamily.DOS ? "\\" : "/";
            final int slash = Math.max(sources.getFirst().lastIndexOf('/'), sources.getFirst().lastIndexOf('\\'));
            final String target = (slash < 0 ? "" : sources.getFirst().substring(0, slash + 1)) + "bin" + separator
                    + packed.fileName();
            final ICliComputer.FsResult written = ctx.computer().writeMade(at(ctx.computer(), target),
                    packed.write());
            if (!written.ok()) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, written.message()));
                return;
            }
            ctx.out().ok(PACKED.with(name, PACKAGE_VERSION, target, leaf));
            ctx.out().dim(INSTALL_HERE.with(target));
            ctx.out().dim(OR_PUBLISH);
        }

        /**
         * Builds a program for one instruction set, or for several at once as a universal build that runs on each
         * (computers/docs/design/quince.md): {@code sigma build Low.sgs --isa powerpc,x86-64}. The language is the
         * one the source's extension names in the registry, built once for each instruction set asked for, and the
         * listings go out one after another in one file. With no instruction set named, it builds for the one the
         * language starts at, as its compiler does.
         */
        private void build(final CliContext ctx) {
            final String verb = this.runtime.verb();
            // An app for the players' telephones (computers/docs/design/sigma.md), built from its folder too.
            if ("--app".equals(ctx.arg(1))) {
                PhoneAppBuild.build(ctx, verb);
                return;
            }
            // A system or a desktop a player wrote (computers/docs/design/player-systems.md), built from its folder.
            if ("--os".equals(ctx.arg(1)) || "--desktop".equals(ctx.arg(1))) {
                if (ctx.arg(2).isEmpty()) {
                    ctx.out().error(CliTexts.USAGE.with(verb, BUILD_USAGE));
                } else if ("--os".equals(ctx.arg(1))) {
                    SystemBuild.os(ctx, verb, ctx.arg(2));
                } else {
                    SystemBuild.desktop(ctx, verb, ctx.arg(2));
                }
                return;
            }
            final List<String> paths = new ArrayList<>();
            String out = null;
            String isas = null;
            String lang = null;
            boolean release = false;
            boolean listing = false;
            boolean start = false;
            for (int i = 1; i < ctx.args().size(); i++) {
                final String arg = ctx.args().get(i);
                if ("--start".equals(arg)) {
                    start = true;
                } else if ("-o".equals(arg)) {
                    i++;
                    out = i < ctx.args().size() ? ctx.args().get(i) : null;
                } else if ("--isa".equals(arg)) {
                    i++;
                    isas = i < ctx.args().size() ? ctx.args().get(i) : "";
                } else if ("--lang".equals(arg)) {
                    i++;
                    lang = i < ctx.args().size() ? ctx.args().get(i) : "";
                } else if ("--release".equals(arg)) {
                    release = true;
                } else if ("--listing".equals(arg)) {
                    listing = true;
                } else {
                    paths.add(arg);
                }
            }
            // With nothing named, the program in the folder the prompt is in: its source files of one language.
            if (paths.isEmpty()) {
                paths.addAll(sourcesHere(ctx.computer()));
            } else if (paths.size() == 1 && extensionOf(paths.getFirst()).isEmpty()) {
                // A folder named, the way an editor names the one it has open: the program in it.
                final String folder = paths.removeFirst();
                paths.addAll(sourcesOf(ctx.computer(), folder));
            }
            if (paths.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(verb, BUILD_USAGE));
                return;
            }
            final String extension = extensionOf(paths.getFirst());
            final IProgrammingLanguage language = JsComputersApi.languages().sourceOf(extension);
            // Only a language whose programs are the machine's own listings is built for a processor.
            if (language == null || !language.binaryExtensions().isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, NOT_FOR_A_PROCESSOR.with(extension)));
                return;
            }
            final List<String> targets = new ArrayList<>();
            if (isas != null) {
                for (final String asked : isas.split(",")) {
                    final Optional<IsaSpec> found = Isas.find(asked.trim());
                    if (found.isEmpty()) {
                        ctx.out().error(CliTexts.SAID_BY.with(verb, Compile.NO_ISA.with(asked.trim(),
                                Compile.isaNames())));
                        return;
                    }
                    if (!targets.contains(found.get().id())) {
                        targets.add(found.get().id());
                    }
                }
            }
            if (targets.isEmpty()) {
                targets.add("");
            }
            final List<IProgrammingLanguage.SourceText> sources = new ArrayList<>();
            for (final String path : paths) {
                final ICliComputer.FsResult read = ctx.computer().readFile(at(ctx.computer(), path));
                if (!read.ok()) {
                    ctx.out().error(CliTexts.SAID_BY.with(verb, read.message()));
                    return;
                }
                sources.add(new IProgrammingLanguage.SourceText(Compile.leaf(path), read.message().english()));
            }
            int version = IProgrammingLanguage.CompileOptions.NEWEST;
            if (lang != null) {
                version = Compile.parseVersion(lang);
                if (!SigmaVersions.known(version)) {
                    ctx.out().error(CliTexts.SAID_BY.with(verb, Compile.NO_VERSION.with(lang,
                            language.displayName(), SigmaVersions.FIRST, SigmaVersions.NEWEST)));
                    return;
                }
            }
            final List<String> builds = new ArrayList<>();
            for (final String isa : targets) {
                final IProgrammingLanguage.CompileReport said = language.report(sources,
                        new IProgrammingLanguage.CompileOptions(isa, version,
                                List.of(SigmaVersions.symbolOf(ctx.computer().era().id()))));
                final IProgrammingLanguage.CompileResult built = said.result();
                if (!built.ok()) {
                    ctx.computer().report(JscEvents.SIGMA_COMPILE_ERROR, "");
                    said.lines().forEach(ctx.out()::error);
                    final int errors = built.complaints().size();
                    ctx.out().error(CliTexts.SAID_BY.with(verb,
                            errors == 1 ? Compile.ONE_ERROR : Compile.ERRORS.with(errors)));
                    return;
                }
                // The same sources say the same for every processor, so what stops nothing is said once.
                if (builds.isEmpty()) {
                    said.warnings().forEach(one -> ctx.out().warn(one.warning()));
                }
                builds.add(built.binary());
            }
            final String program = builds.size() == 1 ? builds.getFirst() : AsmWriter.universal(builds);
            final String names = namesOf(builds);
            // Asked for a file by name with -o, the listing is written there, as before programs were built.
            if (out != null) {
                final ICliComputer.FsResult written = ctx.computer().writeFile(at(ctx.computer(), out), program);
                if (!written.ok()) {
                    ctx.out().error(CliTexts.SAID_BY.with(verb, written.message()));
                    return;
                }
                ctx.out().ok(CliTexts.SAID_BY.with(verb, WROTE.with(out)));
                ctx.out().dim(builds.size() == 1 ? BUILT_FOR.with(names) : UNIVERSAL.with(names));
                ctx.out().dim(Compile.runIt(ctx.computer(), out));
                return;
            }
            final BuiltProgram made = BuiltProgram.write(ctx.computer(), paths.getFirst(), program, release, listing,
                    names);
            if (!made.failure().isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, made.failure()));
                return;
            }
            ctx.out().ok(listing ? BUILT_WITH_LISTING.with(Compile.leaf(paths.getFirst()), made.program(),
                    made.listing()) : BUILT_TO.with(Compile.leaf(paths.getFirst()), made.program(),
                    ctx.computer().platform().label(), names));
            if (start) {
                // What an editor's Run asks: the program started the moment it is built.
                ctx.out().dim(STARTING.with(made.program()));
                final ICliComputer.OpResult started = ctx.computer().startSigma(at(ctx.computer(), made.program()),
                        MachinePrograms.DEFAULT_HEAP_MB, List.of());
                if (!started.ok()) {
                    ctx.out().error(started.message());
                } else if (!started.message().isEmpty()) {
                    ctx.out().ok(started.message());
                }
            }
        }

        /* The sources of a folder named: its own, else its src folder's. */
        private static List<String> sourcesOf(final ICliComputer computer, final String folder) {
            final String separator = computer.shellFamily() == ShellFamily.DOS ? "\\" : "/";
            final String within = folder.endsWith(separator) ? folder : folder + separator;
            final List<String> own = sourcesIn(computer.fileNames(at(computer, folder)), within);
            return own.isEmpty() ? sourcesIn(computer.fileNames(at(computer, within + SOURCE_FOLDER)),
                    within + SOURCE_FOLDER + separator) : own;
        }

        /*
         * The source files of the folder the prompt is in, every one of one language: Σ#'s when there are any, else
         * Σ's. What {@code sigma build} builds when it is given nothing.
         */
        private static List<String> sourcesHere(final ICliComputer computer) {
            final List<String> here = sourcesIn(computer.fileNames(), "");
            if (!here.isEmpty()) {
                return here;
            }
            // A folder laid out the way the editors lay one out keeps its sources in src.
            final String separator = computer.shellFamily() == ShellFamily.DOS ? "\\" : "/";
            return sourcesIn(computer.fileNames(SOURCE_FOLDER), SOURCE_FOLDER + separator);
        }

        /*
         * The Σ# sources among those names, else the Σ ones, each with {@code prefix} before it; a Blazar site's
         * components first, its Σ# after them, so the site is built as Blazar.
         */
        private static List<String> sourcesIn(final List<String> names, final String prefix) {
            final List<String> components = new ArrayList<>();
            final List<String> sharp = new ArrayList<>();
            for (final String name : names) {
                if (!name.endsWith("/") && BlazarBuild.isComponent(name)) {
                    components.add(prefix + name);
                } else if (!name.endsWith("/") && name.toLowerCase(Locale.ROOT).endsWith(".sgs")) {
                    sharp.add(prefix + name);
                }
            }
            if (!components.isEmpty()) {
                components.addAll(sharp);
                return components;
            }
            for (final String extension : List.of(".sgs", ".sg")) {
                final List<String> found = new ArrayList<>();
                for (final String name : names) {
                    if (!name.endsWith("/") && name.toLowerCase(Locale.ROOT).endsWith(extension)) {
                        found.add(prefix + name);
                    }
                }
                if (!found.isEmpty()) {
                    return found;
                }
            }
            return List.of();
        }

        /** The instruction sets the builds came out for, as a person reads them, in the order they were built. */
        private static String namesOf(final List<String> builds) {
            final List<String> names = new ArrayList<>();
            for (final String build : builds) {
                final String isa = new AsmReader(build).read().isa();
                names.add(Isas.byId(isa).map(IsaSpec::name).orElse(isa));
            }
            return String.join(", ", names);
        }

        /** A file's extension, without the dot and in lower case; empty when it has none. */
        private static String extensionOf(final String path) {
            final int dot = path.lastIndexOf('.');
            final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            return dot > slash ? path.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        }

        private void stop(final CliContext ctx) {
            final int id = whole(ctx.arg(1));
            final String verb = this.runtime.verb();
            if (id < 0) {
                ctx.out().error(CliTexts.USAGE.with(verb, STOP_USAGE.with(verb)));
                return;
            }
            final ICliComputer.OpResult stopped = ctx.computer().stopSigma(id);
            if (stopped.ok()) {
                ctx.out().ok(stopped.message());
            } else {
                ctx.out().error(stopped.message());
            }
        }

        private void list(final CliContext ctx) {
            final List<ICliComputer.SigmaProcess> running =
                    new ArrayList<>(ctx.computer().sigmaProcesses());
            if (running.isEmpty()) {
                ctx.out().dim(NONE_RUNNING.with(this.runtime.language()));
                return;
            }
            ctx.out().info(HEADER);
            for (final ICliComputer.SigmaProcess process : running) {
                /* The columns are figures and names, the same in every language; only the memory is a sentence. */
                ctx.out().line(CliLine.of(
                        CliSpan.plain(Text.literal(String.format(Locale.ROOT, "  %-3d %-20s %-10s ",
                                process.id(), cut(process.name(), 20), cut(process.state(), 10)))),
                        CliSpan.plain(HELD_OF.with(kilobytes(process.heldBytes()),
                                kilobytes(process.heapBytes())))));
            }
        }

        /** "16M" and "16" both mean sixteen; anything else means the computer decides. */
        private static int megabytes(final String written) {
            final String text = written.toUpperCase(Locale.ROOT).replace("MB", "").replace("M", "");
            return Math.max(0, whole(text));
        }

        private static int whole(final String written) {
            try {
                return Integer.parseInt(written.trim());
            } catch (final NumberFormatException notANumber) {
                return -1;
            }
        }

        private static String kilobytes(final long bytes) {
            return bytes < 1024 ? bytes + " B" : (bytes / 1024) + " KB";
        }

        private static String cut(final String text, final int width) {
            return text.length() <= width ? text : text.substring(0, width - 1) + "~";
        }
    }

    /**
     * Wraps a program up so it can be handed to somebody else.
     *
     * <p>A package is one piece of readable text: its manifest and every file in it. That is the point.
     * Somebody about to install a stranger's program can open it and read the whole thing first, which
     * is not a thing you can say of most places software comes from.
     */
    @TextHolder
    static final class Pack implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.sigma.sgpack.summary",
                "start a package, and build one from what is here");
        private static final TextKey USAGE = TextKey.of("jsc.cli.sigma.sgpack.usage",
                "init [name [program]] | build | publish [file] | unpublish <name> | --publish <folder>");
        /* The verbs as the usage lists them, each with what it does; the spacing keeps the second column straight. */
        private static final TextKey VERB_INIT = TextKey.of("jsc.cli.sigma.sgpack.verb.init",
                "  init [name]       write a %s to fill in");
        private static final TextKey VERB_BUILD = TextKey.of("jsc.cli.sigma.sgpack.verb.build",
                "  build             make the package the manifest describes");
        private static final TextKey VERB_PUBLISH = TextKey.of("jsc.cli.sigma.sgpack.verb.publish",
                "  publish [file]    put it on the network's Mirror");
        private static final TextKey VERB_UNPUBLISH = TextKey.of("jsc.cli.sigma.sgpack.verb.unpublish",
                "  unpublish <name>  take it back off");
        private static final TextKey ALREADY_HERE = TextKey.of("jsc.cli.sigma.sgpack.already_here",
                "%s is already here; edit it, or delete it to start over");
        private static final TextKey THEN_BUILD = TextKey.of("jsc.cli.sigma.sgpack.then_build",
                "edit it, then run 'sgpack build'");
        private static final TextKey NO_MANIFEST = TextKey.of("jsc.cli.sigma.sgpack.no_manifest",
                "no %s here; run 'sgpack init' first");
        private static final TextKey NOT_HERE = TextKey.of("jsc.cli.sigma.sgpack.not_here",
                "%s is named in the manifest but not here");
        private static final TextKey BUILT = TextKey.of("jsc.cli.sigma.sgpack.built",
                "built %s (%s files, %s bytes)");
        private static final TextKey NAME_IT = TextKey.of("jsc.cli.sigma.sgpack.name_it",
                "name the package to publish, or run this beside a %s");
        private static final TextKey UNPUBLISH_USAGE = TextKey.of("jsc.cli.sigma.sgpack.unpublish_usage",
                "unpublish <name>");
        private static final TextKey VERB_PUBLISH_SYSTEMS = TextKey.of("jsc.cli.sigma.sgpack.verb.publish_systems",
                "  --publish <folder> put the system and desktop built from it on the Mirror");
        private static final TextKey PUBLISH_SYSTEMS_USAGE = TextKey.of("jsc.cli.sigma.sgpack.publish_systems_usage",
                "--publish <folder>");
        /* The packages, each its name and version: the system's, or the system's and the desktop's. */
        private static final TextKey PACKING = TextKey.of("jsc.cli.sigma.sgpack.packing", "Packing %s... ok");
        private static final TextKey PACKING_BOTH = TextKey.of("jsc.cli.sigma.sgpack.packing_both", "%s and %s");
        /* The Mainframe that serves the Mirror, and the author. */
        private static final TextKey PUBLISHED_AS = TextKey.of("jsc.cli.sigma.sgpack.published_as",
                "Published to the Mirror on %s as %s's (community).");
        private static final TextKey ANY_COMPUTER = TextKey.of("jsc.cli.sigma.sgpack.any_computer",
                "Any computer of the network can now install it from the Mirror, or boot its installer from the"
                        + " firmware through the network.");

        @Override
        public String name() {
            return "sgpack";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.PROGRAMMING;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return USAGE.text();
        }

        @Override
        public CommandScope scope() {
            return CommandScope.everywhere().fromPackage(RUNTIME);
        }

        @Override
        public void run(final CliContext ctx) {
            switch (ctx.arg(0).toLowerCase(Locale.ROOT)) {
                case "init" -> this.init(ctx);
                case "build" -> this.build(ctx);
                case "publish" -> this.publish(ctx);
                case "unpublish" -> this.unpublish(ctx);
                case "--publish" -> this.publishSystems(ctx);
                default -> {
                    ctx.out().error(CliTexts.USAGE.with(this.name(), this.usage()));
                    ctx.out().line(VERB_INIT.with(Manifest.FILE));
                    ctx.out().line(VERB_BUILD);
                    ctx.out().line(VERB_PUBLISH);
                    ctx.out().line(VERB_UNPUBLISH);
                    ctx.out().line(VERB_PUBLISH_SYSTEMS);
                }
            }
        }

        /*
         * Publishes the system and the desktop last built from a folder (computers/docs/design/player-systems.md):
         * the Mirror keeps them as the author's, beside the mod's own, for the network to install and to boot.
         */
        private void publishSystems(final CliContext ctx) {
            final String folder = ctx.arg(1);
            if (folder.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(this.name(), PUBLISH_SYSTEMS_USAGE));
                return;
            }
            final ICliSystems.Published published = ctx.computer().publishSystems(at(ctx.computer(), folder));
            if (published.packages().isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(this.name(), published.failure()));
                return;
            }
            final List<String> names = published.packages();
            ctx.out().ok(PACKING.with(names.size() == 1 ? Text.literal(names.getFirst())
                    : PACKING_BOTH.with(names.get(0), names.get(1))));
            if (!published.failure().isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(this.name(), published.failure()));
                return;
            }
            ctx.out().ok(PUBLISHED_AS.with(published.mirror(), published.author()));
            ctx.out().line(Text.EMPTY);
            ctx.out().dim(ANY_COMPUTER.text());
            ctx.computer().report(JscEvents.SIGMA_PUBLISHED, "");
        }

        /**
         * Writes a manifest for a project that has none, filled in as far as it can be guessed. Given the program to
         * run as well, {@code sgpack init name bin\Release\Name.exe}, it names that one, and in a manifest already
         * there it puts that program in place of the one it named, which is how a studio packs what it just built.
         */
        private void init(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final String entry = ctx.argCount() > 2 ? ctx.arg(2).replace('\\', '/') : "";
            final ICliComputer.FsResult there = computer.readFile(Manifest.FILE);
            if (there.ok() && entry.isEmpty()) {
                ctx.out().error(ALREADY_HERE.with(Manifest.FILE));
                return;
            }
            final String name = ctx.argCount() > 1 ? ctx.arg(1).toLowerCase(Locale.ROOT) : "program";
            final String house = computer.name().isEmpty() ? "unsigned" : computer.name();
            final Manifest made = there.ok() ? Manifest.read(there.message().english()).withEntry(entry)
                    : entry.isEmpty() ? Manifest.fresh(name, house) : Manifest.fresh(name, house, entry);
            final List<Text> wrong = made.problemTexts();
            if (!wrong.isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(this.name(), wrong.getFirst()));
                return;
            }
            final ICliComputer.FsResult written = computer.writeFile(Manifest.FILE, made.write());
            if (!written.ok()) {
                ctx.out().error(written.message());
                return;
            }
            ctx.out().ok(WROTE.with(Manifest.FILE));
            ctx.out().dim(THEN_BUILD);
        }

        /** Reads the manifest, gathers what it names, and writes the package out beside it. */
        private void build(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final ICliComputer.FsResult read = computer.readFile(Manifest.FILE);
            if (!read.ok()) {
                ctx.out().error(NO_MANIFEST.with(Manifest.FILE));
                return;
            }
            final Manifest manifest = Manifest.read(read.message().english());
            final Map<String, String> files = new LinkedHashMap<>();
            for (final String named : manifest.files()) {
                final ICliComputer.FsResult file = computer.readFile(named);
                if (!file.ok()) {
                    ctx.out().error(CliTexts.SAID_BY.with(this.name(), NOT_HERE.with(named)));
                    return;
                }
                files.put(named, file.message().english());
            }
            final Packed packed = new Packed(manifest, files);
            final List<Text> wrong = packed.problemTexts();
            if (!wrong.isEmpty()) {
                for (final Text one : wrong) {
                    ctx.out().error(CliTexts.SAID_BY.with(Manifest.FILE, one));
                }
                return;
            }
            final ICliComputer.FsResult written =
                    computer.writeFile(packed.fileName(), packed.write());
            if (!written.ok()) {
                ctx.out().error(written.message());
                return;
            }
            ctx.out().ok(BUILT.with(packed.fileName(), files.size(), packed.size()));
        }

        /**
         * Puts a built package on the network's Mirror.
         *
         * <p>With no file named, it works out which one from the manifest here, so the usual way to
         * release something is two words after building it.
         */
        private void publish(final CliContext ctx) {
            String file = ctx.argCount() > 1 ? ctx.arg(1) : "";
            if (file.isEmpty()) {
                final ICliComputer.FsResult read = ctx.computer().readFile(Manifest.FILE);
                if (!read.ok()) {
                    ctx.out().error(NAME_IT.with(Manifest.FILE));
                    return;
                }
                final Manifest manifest = Manifest.read(read.message().english());
                file = new Packed(manifest, Map.of()).fileName();
            }
            final ICliComputer.OpResult published = ctx.computer().publishPackage(at(ctx.computer(), file));
            if (published.ok()) {
                ctx.computer().report(JscEvents.SIGMA_PUBLISHED, "");
            }
            report(ctx, published);
        }

        private void unpublish(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(this.name(), UNPUBLISH_USAGE));
                return;
            }
            report(ctx, ctx.computer().unpublishPackage(ctx.arg(1)));
        }

        private static void report(final CliContext ctx, final ICliComputer.OpResult result) {
            if (result.ok()) {
                ctx.out().ok(result.message());
            } else {
                ctx.out().error(result.message());
            }
        }
    }
}
