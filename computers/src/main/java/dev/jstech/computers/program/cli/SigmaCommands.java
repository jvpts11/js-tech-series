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
import dev.jstech.computers.machine.SigmaLanguage;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.fs.FsPaths;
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
import dev.jstech.computers.vm.program.ProgramEntry;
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
    /* Said in place of how to run it, of a program built for processors of another kind than this computer's. */
    private static final TextKey FOR_ANOTHER = TextKey.of("jsc.cli.sigma.for_another",
            "it is built for %s: copy it to a computer that runs that, since this one does not");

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

    /**
     * The instruction set a build with none asked for is for: {@code baseline}, the oldest the language runs on, where
     * this computer runs it, since what comes out then runs here and on everything older; and where it does not, an
     * ARM, a PowerPC or a SPARC, the oldest of the computer's own line, as any compiler builds for the machine it is
     * on. {@code baseline} as well on a computer that does not say what it is built of.
     */
    static String nativeIsa(final ICliComputer computer, final String baseline) {
        final IsaSpec own = Isas.byId(computer.processorIsa()).orElse(null);
        final IsaSpec wanted = Isas.byId(baseline).orElse(null);
        if (own == null || wanted == null || own.runs(wanted)) {
            return baseline;
        }
        IsaSpec oldest = own;
        for (final IsaSpec one : Isas.all()) {
            // Each of a line runs all the ones before it, so stepping down to any that is run ends at the first.
            if (oldest.runs(one)) {
                oldest = one;
            }
        }
        return oldest.id();
    }

    /** Whether what is built for {@code isa} runs on this computer; it does on one that does not say what it is. */
    static boolean runsHere(final ICliComputer computer, final String isa) {
        final IsaSpec built = Isas.byId(isa).orElse(null);
        return built == null || Isas.byId(computer.processorIsa()).map(own -> own.runs(built)).orElse(true);
    }

    /** The instruction set of that id, as a person reads it. */
    static String nameOf(final String isa) {
        return Isas.byId(isa).map(IsaSpec::name).orElse(isa);
    }

    /** The characters of source in all of {@code sources}, which is what a build's time goes by. */
    static long charsOf(final List<SourceFile> sources) {
        return sources.stream().mapToLong(source -> source.text().length()).sum();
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
            String isa = nativeIsa(ctx.computer(), this.baseline);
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
            final String builtFor = isa;
            final int held = version;
            final boolean forDebugger = debug;
            final String target = out != null ? out : compiled(paths.getFirst());
            SigmaBuildRun.start(ctx, this.verb, sources.stream().map(SourceFile::name).toList(), charsOf(sources),
                    false, () -> SigmaCompiler.compile(sources, builtFor, this.level, held, defined),
                    (built, said) -> this.write(ctx.computer(), said, built, target, builtFor, forDebugger));
        }

        /* Writes the listing the sources came to, or says what is wrong with them. */
        private void write(final ICliComputer computer, final CliOutput out, final SigmaCompiler.Result built,
                           final String target, final String isa, final boolean debug) {
            for (final Diagnostic diagnostic : built.diagnostics()) {
                if (diagnostic.isError()) {
                    out.error(diagnostic.text());
                } else {
                    out.dim(diagnostic.text());
                }
            }
            if (!built.ok()) {
                computer.report(JscEvents.SIGMA_COMPILE_ERROR, "");
                final long errors = built.diagnostics().stream().filter(Diagnostic::isError).count();
                out.error(CliTexts.SAID_BY.with(this.verb, errors == 1 ? ONE_ERROR : ERRORS.with(errors)));
                return;
            }
            final ICliComputer.FsResult written = computer.writeFile(at(computer, target), built.assembly());
            if (!written.ok()) {
                out.error(CliTexts.SAID_BY.with(this.verb, written.message()));
                return;
            }
            out.ok(CliTexts.SAID_BY.with(this.verb, debug ? WROTE_FOR_DEBUGGER.with(target) : WROTE.with(target)));
            if (this.level == LanguageLevel.SIGMA && computer.platform() == Platform.MC_DOS) {
                computer.report(JscEvents.SIGMA_ON_DOS, "");
            }
            // Compiling is not running, and the prompt is the place to say how the second is done, and where.
            out.dim(!runsHere(computer, isa) ? FOR_ANOTHER.with(nameOf(isa))
                    : debug ? DEBUG_IT.with(target) : runIt(computer, target));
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
                "run [%s|<folder>] [--heap <n>M] | build <source> [--isa <isa>[,<isa>...]] | stop <id> | log <id>"
                        + " | ps");
        private static final TextKey RUN_USAGE = TextKey.of("jsc.cli.sigma.run.run_usage",
                "run [%s|<folder>] [--heap <n>M]; with nothing named, the sources of this folder");
        /* The file that did not build by itself, and the line that runs it with the others of its folder. */
        private static final TextKey ALONE = TextKey.of("jsc.cli.sigma.run.alone",
                "%s was compiled alone. To run it with the other sources beside it: %s");
        /* What separates the words of a build from those of the program it starts. */
        private static final String ITS_OWN = "--";
        private static final TextKey BUILD_USAGE = TextKey.of("jsc.cli.sigma.run.build_usage",
                "build [<source> ...|<folder>] [--release] [--listing] [--start] [-o <out.asm>]"
                        + " [--isa <isa>[,<isa>...]] [--lang <version>] [--heap <n>M] | build --os <folder>"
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
        private static final TextKey LOG_USAGE = TextKey.of("jsc.cli.sigma.run.log_usage",
                "log <id>   (as listed by '%s ps')");
        private static final TextKey PRINTED_NOTHING = TextKey.of("jsc.cli.sigma.run.printed_nothing",
                "%s has printed nothing");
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
                    + " [-o <out.asm>] [--isa <isa>] [--lang <version>] [--heap <size>] | build --os <folder>"
                    + " | build --desktop"
                    + " <name> | package [<program>] | stop <number> | log <number> | ps", Map.of("program",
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
                case "log" -> this.log(ctx);
                case "ps", "list", "" -> this.list(ctx);
                default -> ctx.out().error(CliTexts.USAGE.with(this.runtime.verb(), this.usage()));
            }
        }

        private void start(final CliContext ctx) {
            // With nothing named it is the program of the folder the prompt is in, as a build with nothing named builds.
            final String path = ctx.arg(1).startsWith("--") ? "" : ctx.arg(1);
            int heapMb = 0;
            final List<String> arguments = new ArrayList<>();
            for (int i = path.isEmpty() ? 1 : 2; i < ctx.args().size(); i++) {
                if ("--heap".equals(ctx.args().get(i)) && i < ctx.args().size() - 1) {
                    heapMb = megabytes(ctx.args().get(++i));
                    continue;
                }
                // Everything else after the file is the program's own: what Program.Args reads.
                arguments.add(ctx.args().get(i));
            }
            final boolean folder = !path.isEmpty() && extensionOf(path).isEmpty()
                    && !sourcesOf(ctx.computer(), path).isEmpty();
            if (folder || path.isEmpty() && !sourcesHere(ctx.computer()).isEmpty()) {
                this.startFolder(ctx, path, heapMb, arguments);
                return;
            }
            if (path.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(this.runtime.verb(), RUN_USAGE.with(this.runtime.files())));
                return;
            }
            // A program it built runs here too, which is how one is given another size of memory for once.
            if (!this.runtime.takes(path) && !MachineListing.mayBeBuilt(extensionOf(path))) {
                ctx.out().error(CliTexts.SAID_BY.with(this.runtime.verb(),
                        NOT_A_PROGRAM.with(path, this.runtime.language())));
                return;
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
                this.sayOthers(ctx, path);
            }
        }

        /* The sources of a folder as one program, built and started the moment it is. */
        private void startFolder(final CliContext ctx, final String folder, final int heapMb,
                                 final List<String> arguments) {
            final List<String> build = new ArrayList<>(List.of("build", "--start"));
            if (heapMb > 0) {
                build.addAll(List.of("--heap", heapMb + "M"));
            }
            if (!folder.isEmpty()) {
                build.add(folder);
            }
            build.add(ITS_OWN);
            build.addAll(arguments);
            this.build(new CliContext(build, ctx.computer(), ctx.out(), ctx.shell(), ctx.input()));
        }

        /*
         * One file named is compiled alone. Where others stand beside it, what it does not know is often a class of
         * one of them, so how they run together is said.
         */
        private void sayOthers(final CliContext ctx, final String path) {
            if (JsComputersApi.languages().sourceOf(extensionOf(path)) == null) {
                return;
            }
            final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            final List<String> beside = slash < 0 ? sourcesIn(ctx.computer().fileNames(), "")
                    : sourcesIn(ctx.computer().fileNames(at(ctx.computer(), path.substring(0, slash + 1))), "");
            if (beside.size() > 1) {
                ctx.out().dim(ALONE.with(Compile.leaf(path), this.runtime.verb() + " run"
                        + (slash < 0 ? "" : " " + path.substring(0, Math.max(1, slash)))));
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
            final IProgrammingLanguage.CompileOptions options = new IProgrammingLanguage.CompileOptions(
                    isaFor(ctx.computer(), language), IProgrammingLanguage.CompileOptions.NEWEST,
                    List.of(SigmaVersions.symbolOf(ctx.computer().era().id())));
            SigmaBuildRun.start(ctx, verb, texts.stream().map(IProgrammingLanguage.SourceText::name).toList(),
                    texts.stream().mapToLong(text -> text.text().length()).sum(), true,
                    () -> language.report(texts, options),
                    (built, said) -> this.packed(ctx.computer(), said, built, sources.getFirst()));
        }

        /* Writes what {@code source} came to, and the package around it. */
        private void packed(final ICliComputer computer, final CliOutput out,
                            final IProgrammingLanguage.CompileReport said, final String source) {
            final String verb = this.runtime.verb();
            final IProgrammingLanguage.CompileResult built = said.result();
            if (!built.ok()) {
                said.lines().forEach(out::error);
                return;
            }
            final BuiltProgram made = BuiltProgram.write(computer, source, built.binary(), true, false, "", 0);
            if (!made.failure().isEmpty()) {
                out.error(CliTexts.SAID_BY.with(verb, made.failure()));
                return;
            }
            final String leaf = Compile.leaf(made.program());
            final String name = Compile.leaf(source).replaceAll("\\.[^.]*$", "")
                    .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]", "-");
            final Manifest manifest = new Manifest(name, PACKAGE_VERSION, "", leaf, Manifest.DEFAULT_ICON,
                    MachinePrograms.DEFAULT_HEAP_MB, List.of(leaf), "");
            final Packed packed = new Packed(manifest, Map.of(leaf, built.binary()));
            if (!packed.problemTexts().isEmpty()) {
                for (final Text one : packed.problemTexts()) {
                    out.error(CliTexts.SAID_BY.with(verb, one));
                }
                return;
            }
            final String separator = computer.shellFamily() == ShellFamily.DOS ? "\\" : "/";
            final int slash = Math.max(source.lastIndexOf('/'), source.lastIndexOf('\\'));
            final String target = (slash < 0 ? "" : source.substring(0, slash + 1)) + "bin" + separator
                    + packed.fileName();
            final ICliComputer.FsResult written = computer.writeMade(at(computer, target), packed.write());
            if (!written.ok()) {
                out.error(CliTexts.SAID_BY.with(verb, written.message()));
                return;
            }
            out.ok(PACKED.with(name, PACKAGE_VERSION, target, leaf));
            out.dim(INSTALL_HERE.with(target));
            out.dim(OR_PUBLISH);
        }

        /**
         * Builds a program for one instruction set, or for several at once as a universal build that runs on each
         * (computers/docs/design/quince.md): {@code sigma build Low.sgs --isa powerpc,x86-64}. The language is the
         * one the source's extension names in the registry, built once for each instruction set asked for, and the
         * listings go out one after another in one file. With no instruction set named, it builds for the one the
         * language starts at, or for this computer's own where that one does not run on it ({@link #nativeIsa}).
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
            int heapMb = 0;
            boolean release = false;
            boolean listing = false;
            boolean start = false;
            final List<String> arguments = new ArrayList<>();
            for (int i = 1; i < ctx.args().size(); i++) {
                final String arg = ctx.args().get(i);
                if (ITS_OWN.equals(arg)) {
                    // Everything past it is for the program that is started.
                    arguments.addAll(ctx.args().subList(i + 1, ctx.args().size()));
                    break;
                }
                if ("--start".equals(arg)) {
                    start = true;
                } else if ("-o".equals(arg)) {
                    i++;
                    out = i < ctx.args().size() ? ctx.args().get(i) : null;
                } else if ("--isa".equals(arg)) {
                    i++;
                    isas = i < ctx.args().size() ? ctx.args().get(i) : "";
                } else if ("--heap".equals(arg)) {
                    i++;
                    heapMb = i < ctx.args().size() ? megabytes(ctx.args().get(i)) : 0;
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
                targets.add(isaFor(ctx.computer(), language));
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
            final List<IProgrammingLanguage.CompileOptions> wanted = new ArrayList<>();
            for (final String isa : targets) {
                wanted.add(new IProgrammingLanguage.CompileOptions(isa, version,
                        List.of(SigmaVersions.symbolOf(ctx.computer().era().id()))));
            }
            final Asked asked = new Asked(paths.getFirst(), out, release, listing, start, heapMb, arguments);
            SigmaBuildRun.start(ctx, verb, sources.stream().map(IProgrammingLanguage.SourceText::name).toList(),
                    sources.stream().mapToLong(source -> source.text().length()).sum() * wanted.size(), release,
                    () -> compiled(language, sources, wanted), (built, said) -> this.write(ctx, said, built, asked));
        }

        /* Compiles the sources for every processor asked for, up to the first that does not build. */
        private static Builds compiled(final IProgrammingLanguage language,
                                       final List<IProgrammingLanguage.SourceText> sources,
                                       final List<IProgrammingLanguage.CompileOptions> wanted) {
            final List<String> builds = new ArrayList<>();
            List<IProgrammingLanguage.Complaint> warnings = List.of();
            for (final IProgrammingLanguage.CompileOptions options : wanted) {
                final IProgrammingLanguage.CompileReport said = language.report(sources, options);
                if (!said.result().ok()) {
                    return new Builds(said, List.of(), "", "", 0);
                }
                // The same sources say the same for every processor, so what stops nothing is said once.
                if (builds.isEmpty()) {
                    warnings = said.warnings();
                }
                builds.add(said.result().binary());
            }
            return new Builds(null, warnings, builds.size() == 1 ? builds.getFirst() : AsmWriter.universal(builds),
                    namesOf(builds), builds.size());
        }

        /* Writes the program the sources came to where it was asked for, and starts it when that was asked too. */
        private void write(final CliContext ctx, final CliOutput out, final Builds built, final Asked asked) {
            final String verb = this.runtime.verb();
            final ICliComputer computer = ctx.computer();
            if (built.failed() != null) {
                computer.report(JscEvents.SIGMA_COMPILE_ERROR, "");
                built.failed().lines().forEach(out::error);
                final int errors = built.failed().result().complaints().size();
                out.error(CliTexts.SAID_BY.with(verb, errors == 1 ? Compile.ONE_ERROR : Compile.ERRORS.with(errors)));
                return;
            }
            built.warnings().forEach(one -> out.warn(one.warning()));
            // Asked for a file by name with -o, the listing is written there, as before programs were built.
            if (asked.out() != null) {
                final ICliComputer.FsResult written = computer.writeFile(at(computer, asked.out()), built.program());
                if (!written.ok()) {
                    out.error(CliTexts.SAID_BY.with(verb, written.message()));
                    return;
                }
                out.ok(CliTexts.SAID_BY.with(verb, WROTE.with(asked.out())));
                out.dim(built.count() == 1 ? BUILT_FOR.with(built.names()) : UNIVERSAL.with(built.names()));
                out.dim(Compile.runIt(computer, asked.out()));
                return;
            }
            final BuiltProgram made = BuiltProgram.write(computer, asked.source(), built.program(), asked.release(),
                    asked.listing(), built.names(), asked.heapMb());
            if (!made.failure().isEmpty()) {
                out.error(CliTexts.SAID_BY.with(verb, made.failure()));
                return;
            }
            final String leaf = Compile.leaf(asked.source());
            out.ok(asked.listing() ? BUILT_WITH_LISTING.with(leaf, made.program(), made.listing())
                    : BUILT_TO.with(leaf, made.program(), computer.platform().label(), built.names()));
            if (asked.start()) {
                // What an editor's Run asks: the program started the moment it is built.
                out.dim(STARTING.with(made.program()));
                final ICliComputer.OpResult started = computer.startSigma(at(computer, made.program()), 0,
                        asked.arguments());
                if (!started.ok()) {
                    out.error(started.message());
                } else if (!started.message().isEmpty()) {
                    out.ok(started.message());
                }
            }
        }

        /*
         * What compiling for every processor asked for came to: what one of them would not build with, or null when
         * all did; what was only warned of; and the program, what it runs on by name and how many that is.
         */
        private record Builds(IProgrammingLanguage.CompileReport failed,
                              List<IProgrammingLanguage.Complaint> warnings, String program, String names, int count) {
        }

        /* What a build was asked for besides its sources: the first of them, and where and how its program goes. */
        private record Asked(String source, String out, boolean release, boolean listing, boolean start, int heapMb,
                             List<String> arguments) {
        }

        /*
         * The instruction set a build of that language with none asked for is for, on this computer; empty for a
         * language another mod brought, which knows its own.
         */
        private static String isaFor(final ICliComputer computer, final IProgrammingLanguage language) {
            final LanguageLevel level = language instanceof SigmaLanguage sigma ? sigma.level()
                    : BlazarBuild.LANGUAGE.equals(language.id().toString()) ? LanguageLevel.SIGMA_SHARP : null;
            return level == null ? "" : nativeIsa(computer, Isas.oldestFor(level).id());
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
         * components first, its Σ# after them and what it serves as it is, so the site is built as Blazar.
         */
        private static List<String> sourcesIn(final List<String> names, final String prefix) {
            final List<String> components = new ArrayList<>();
            final List<String> sharp = new ArrayList<>();
            for (final String name : names) {
                if (!name.endsWith("/") && BlazarBuild.isComponent(name)) {
                    components.add(prefix + name);
                } else if (!name.endsWith("/") && (name.toLowerCase(Locale.ROOT).endsWith(".sgs")
                        || BlazarBuild.isServed(name))) {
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

        /* What a program printed last, which its machine keeps whether or not anybody was there to see it. */
        private void log(final CliContext ctx) {
            final int id = whole(ctx.arg(1));
            final String verb = this.runtime.verb();
            if (id < 0) {
                ctx.out().error(CliTexts.USAGE.with(verb, LOG_USAGE.with(verb)));
                return;
            }
            final List<Text> printed = ctx.computer().sigmaLog(id);
            if (printed == null) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, ICliProcesses.ProcessWords.NOTHING_RUNNING_AS.with(id)));
            } else if (printed.isEmpty()) {
                ctx.out().dim(PRINTED_NOTHING.with(id));
            } else {
                printed.forEach(ctx.out()::line);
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
                                process.id(), cut(shownName(process), 20), cut(process.state(), 10)))),
                        CliSpan.plain(HELD_OF.with(kilobytes(process.heldBytes()),
                                kilobytes(process.heapBytes())))));
            }
        }

        /*
         * The name the program gave itself, or its file's where the machine knows it only by its runtime: here every
         * row is that runtime's, so its name would tell none of them apart.
         */
        private static String shownName(final ICliComputer.SigmaProcess process) {
            final String file = process.file();
            return ProgramEntry.RUNTIME_NAME.equals(process.name()) && file != null && !file.isBlank()
                    ? FsPaths.fileName(file.replace('\\', '/')) : process.name();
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
