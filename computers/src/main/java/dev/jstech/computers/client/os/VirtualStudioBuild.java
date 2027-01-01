/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.client.os.VirtualStudioLoader.join;

import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.operation.payload.DeleteFilePayload;
import dev.jstech.computers.operation.payload.MachineSoundPayload;
import dev.jstech.computers.os.edit.ProblemReport;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.app.AppBuild;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.program.cli.SigmaCommands;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.blazar.SiteWeight;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Virtual Studio's build: the queue of projects to compile, the folders read for their sources, the Output
 * pane's lines and the complaints of the last build.
 *
 * <p>The machine answers one folder at a time, so a project is built by reading its folder and every library's,
 * one after the other, and compiling once the last has landed. Start builds the startup project and then runs the
 * listing at the terminal.
 */
final class VirtualStudioBuild {

    /** What a line of the Output pane reports, which is the colour it is drawn in. */
    enum Tone { PLAIN, QUIET, LIVE, SUCCEEDED, FAILED, WARNING }

    /** One line of the Output pane: its words, and what it reports. */
    record OutputLine(Text text, Tone tone) {
    }

    /*
     * What a project's last good build was made from: the program it wrote and the memory that asks for, how it was
     * asked for, and its sources, the libraries' among them, by the names the compiler has them under.
     */
    private record Made(String program, int heap, IProgrammingLanguage.CompileOptions options,
                        List<IProgrammingLanguage.SourceText> sources) {

        /* The sources of the project {@code name} among them. */
        List<IProgrammingLanguage.SourceText> of(final String name) {
            return this.sources.stream().filter(source -> source.name().startsWith(name + "/")).toList();
        }
    }

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private final VirtualStudioLoader loader;
    private final Runnable showOutput;
    private final Runnable showErrors;
    private final Consumer<List<String>> terminal;
    private final Deque<String> buildQueue = new ArrayDeque<>();
    private final Map<String, String> sourceTexts = new LinkedHashMap<>();
    private final Map<String, List<IProgrammingLanguage.Complaint>> buildErrors = new LinkedHashMap<>();
    private final Map<String, List<IProgrammingLanguage.Complaint>> buildWarnings = new LinkedHashMap<>();
    private final List<OutputLine> output = new ArrayList<>();
    private final StudioBuildProgress progress = new StudioBuildProgress();
    /* The last good build of each project, which one with nothing changed since is kept as it is by. */
    private final Map<String, Made> made = new HashMap<>();
    /* The source the compiler was last said to be at, without its lines: how its line reads once the next is reached. */
    @Nullable
    private Text passed;
    /* Counts the changes of the Output pane, for whoever draws it broken into lines to know when to break it again. */
    private int outputRevision;
    private boolean stoppedCounting;
    /* The compile going on, or null between them. */
    @Nullable
    private VirtualStudioCompile compiling;
    /* Each site's last build, by its project, in bytes: Install as Service weighs its sessions by it. */
    private final Map<String, Integer> sites = new HashMap<>();
    private String building = "";
    /*
     * Which build this is, counted from the first: the folders come back later, and one a build before this one asked
     * for is not this one's.
     */
    private int round;
    private boolean runAfterBuild;
    /** Whether the build that ends starts the startup project under the debugger, as Start Debugging asks. */
    private boolean debugAfterBuild;
    /** Whether the build that ends packs the startup project with sgpack, as Package asks. */
    private boolean packageAfterBuild;
    /** Whether a build is the Debug one, made for the debugger, and what starts a listing under the debugger. */
    private BooleanSupplier forDebugger = () -> false;
    private BiConsumer<String, String> debugListing = (path, name) -> { };
    /** Told the name of an Empty Project that Start found built but with nothing to start. */
    private Consumer<String> emptyStarted = name -> { };
    /** The studio's part for the apps of telephones: the family one is built for, and where it runs. */
    @Nullable
    private VirtualStudioPhone phone;
    /** The pictures the phone app built last brought, by their files' names, which its emulator shows. */
    private Map<String, String> phonePictures = Map.of();
    /** Whether the build that ends publishes the startup project's package, as Publish asks. */
    private boolean publishAfterBuild;
    private String publishing = "";

    /* What the file beside a built program that says its version and memory ends with. */
    private static final String CONFIG = MachineListing.CONFIG;
    private static final int KILOBYTE = 1_024;
    /* What brings the runtime, and sgpack with it, to a Frames computer, the only kind the studio runs on. */
    private static final String INSTALL_RUNTIME = "pckmgr install sigma";
    /* What a source the project names and the computer could not hand over is said under. */
    private static final String UNREAD_SOURCE = "VS2001";
    /* What a library that checked clean came to: its build writes nothing, and only has to be told from one failed. */
    private static final String NOTHING_TO_WRITE = "library";

    /**
     * Makes the build of one studio window.
     *
     * @param showOutput brings the Output pane to the front
     * @param showErrors brings the Error List to the front
     * @param terminal   types lines at the window's terminal, one after another as the machine answers each
     */
    VirtualStudioBuild(final IHostAddress host, final CodeWorkspace workspace, final VirtualStudioLoader loader,
                       final Runnable showOutput, final Runnable showErrors, final Consumer<List<String>> terminal) {
        this.host = host;
        this.workspace = workspace;
        this.loader = loader;
        this.showOutput = showOutput;
        this.showErrors = showErrors;
        this.terminal = terminal;
    }

    /**
     * Says how the build works with the debugger: whether the configuration chosen is the Debug one, whose builds
     * define DEBUG and carry the lines the debugger reads, and what starts a built listing under the debugger, given
     * its path on the disk and the project's name.
     */
    void withDebugger(final BooleanSupplier debugBuild, final BiConsumer<String, String> start) {
        this.forDebugger = debugBuild;
        this.debugListing = start;
    }

    /** Says which part of the studio the apps of telephones run by. */
    void withPhone(final VirtualStudioPhone part) {
        this.phone = part;
    }

    /** Says what to do when Start finds the startup project an Empty one, built, with nothing to start. */
    void onEmptyStarted(final Consumer<String> then) {
        this.emptyStarted = then;
    }

    /** The lines of the Output pane. */
    List<OutputLine> output() {
        return this.output;
    }

    /** The complaints of the last build by file path, empty when it built clean or nothing was built. */
    Map<String, List<IProgrammingLanguage.Complaint>> errors() {
        return this.buildErrors;
    }

    /** What the last build warned of by file path, whether it built or not. */
    Map<String, List<IProgrammingLanguage.Complaint>> warnings() {
        return this.buildWarnings;
    }

    /** Whether the last build's compiler gave up counting, so more is wrong than {@link #errors} says. */
    boolean stoppedCounting() {
        return this.stoppedCounting;
    }

    /** How far the build going on has come, for the window to show. */
    StudioBuildProgress progress() {
        return this.progress;
    }

    /** A number that moves whenever a line of the Output pane is added or the pane is emptied. */
    int outputRevision() {
        return this.outputRevision;
    }

    /** Empties the Output pane and the complaints, as closing a solution does. */
    void clearResults() {
        this.output.clear();
        this.outputRevision++;
        this.buildErrors.clear();
        this.buildWarnings.clear();
        this.stoppedCounting = false;
        this.progress.ends();
    }

    /** A line of the Output pane, as it is worded. */
    void print(final Text text) {
        print(text, Tone.PLAIN);
    }

    /** A line of the Output pane, in the colour of what it reports. */
    void print(final Text text, final Tone tone) {
        this.output.add(new OutputLine(text, tone));
        this.outputRevision++;
    }

    /**
     * Tells what something the studio asked of a computer came to: its lines in the Output pane, brought to the front,
     * and {@code status} in the bar at the foot, which is seen whatever pane is.
     */
    void tell(final List<Text> lines, final boolean ok, final Text status) {
        for (int i = 0; i < lines.size(); i++) {
            final boolean last = i == lines.size() - 1;
            print(lines.get(i), !last ? Tone.PLAIN : ok ? Tone.SUCCEEDED : Tone.FAILED);
        }
        this.showOutput.run();
        this.workspace.say(GameText.resolve(status));
    }

    /** Builds every project that makes a listing, in the order the solution lists them. */
    void buildSolution() {
        stop();
        /*
         * What is open and changed is saved first, as Visual Studio saves before it builds: the build reads the files
         * off the disk, and the saves reach the machine before the reads do.
         */
        this.workspace.saveAll();
        if (this.loader.solution() == null) {
            buildOpenFile(doc -> { });
            return;
        }
        clearResults();
        this.progress.begins();
        print(VirtualStudioTexts.BUILD_STARTED.with(this.loader.solution().name(), configuration()));
        this.buildQueue.clear();
        for (final ProjectFile project : this.loader.projects().values()) {
            if (project.buildsAListing() || project.kind() == ProjectFile.Kind.PACKAGE
                    || project.kind() == ProjectFile.Kind.SYSTEM) {
                this.buildQueue.add(project.name());
            }
        }
        this.showOutput.run();
        buildNext();
    }

    /** Rebuild: every project from its sources again, one with nothing changed since its last build as well. */
    void rebuildSolution() {
        this.made.clear();
        buildSolution();
    }

    /** Builds the project {@code name} and nothing after it. */
    void buildProject(final String name) {
        stop();
        build(name);
    }

    /**
     * Lets go of the build still reading its folders or compiling, with what was to follow it: the next one starts
     * afresh, and what comes for this one is taken by nobody.
     */
    void stop() {
        this.round++;
        if (this.compiling != null) {
            this.compiling.stop();
            this.compiling = null;
        }
        this.buildQueue.clear();
        forgetWhatFollows();
    }

    /** Whether the compiler is at work, which is when a build can be cancelled. */
    boolean compiling() {
        return this.compiling != null;
    }

    /** Cancel: the build going on ends where it stands, and nothing of it is written. */
    void cancel() {
        if (compiling() || this.progress.going()) {
            stop();
            print(VirtualStudioTexts.BUILD_CANCELLED.text(), Tone.WARNING);
            this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_CANCELLED));
        }
    }

    /** Start: builds the startup project and, when it built, runs it at the terminal. */
    void startProgram() {
        stop();
        if (this.loader.solution() == null) {
            // Only what this build wrote is run: the listing on the disk may be of the file as it was before.
            buildOpenFile(doc -> runListing(doc.path().replaceAll("\\.[^.]+$", "") + ".asm"));
            return;
        }
        final String startup = this.loader.startupName();
        if (startup.isEmpty()) {
            print(VirtualStudioTexts.NO_STARTUP.text());
            return;
        }
        this.runAfterBuild = true;
        build(startup);
    }

    /** Start Debugging: builds the startup project and, when it built, starts it under the debugger. */
    void startDebugging() {
        stop();
        if (this.loader.solution() == null) {
            buildOpenFile(doc -> this.debugListing.accept(doc.path().replaceAll("\\.[^.]+$", "") + ".asm", doc.name()));
            return;
        }
        final String startup = this.loader.startupName();
        if (startup.isEmpty()) {
            print(VirtualStudioTexts.NO_STARTUP.text());
            return;
        }
        this.debugAfterBuild = true;
        build(startup);
    }

    /** Clean: the programs every project built, Debug and Release, are deleted, and the tree stops showing them. */
    void cleanSolution() {
        stop();
        clearResults();
        this.made.clear();
        for (final ProjectFile project : this.loader.projects().values()) {
            if (project.buildsAListing()) {
                for (final boolean release : List.of(false, true)) {
                    final String built = project.output(ActiveDesktop.platform(), release);
                    final String path = join(this.loader.projectDir(project.name()), built);
                    PacketDistributor.sendToServer(new DeleteFilePayload(this.host, path));
                    PacketDistributor.sendToServer(new DeleteFilePayload(this.host, path + CONFIG));
                    print(VirtualStudioTexts.DELETED_OF.with(built, project.name()));
                }
            }
        }
        FilesApps.diskChanged();
        this.workspace.refresh();
    }

    /**
     * Package: the startup project is built in the configuration chosen, and then the prompt's sgpack packs what that
     * build made, in the project's folder, at the terminal.
     */
    void packageStartup() {
        final ProjectFile project = this.loader.projects().get(this.loader.startupName());
        if (project == null) {
            print(VirtualStudioTexts.NO_PACKAGE.text());
            return;
        }
        if (!packerHere()) {
            return;
        }
        stop();
        this.packageAfterBuild = true;
        build(project.name());
    }

    /**
     * Publish: the phone app {@code name} is built, and then the prompt's sgpack puts its package on the network's
     * Mirror, whose store of that family lists it.
     */
    void publishPhoneApp(final String name) {
        if (!packerHere()) {
            return;
        }
        stop();
        this.publishAfterBuild = true;
        this.publishing = name;
        build(name);
    }

    /*
     * Whether the computer has sgpack, which packs and publishes and comes with the Sigma Runtime. The studio builds
     * with no help, so a computer may well have the one without the other: the player is told which is missing, and
     * asked whether to install it, rather than left to read that a command they never typed is not recognized.
     */
    private boolean packerHere() {
        if (ActiveDesktop.installedProgramIds().contains(SigmaCommands.RUNTIME)) {
            return true;
        }
        print(VirtualStudioTexts.NO_PACKER.text(), Tone.FAILED);
        this.showOutput.run();
        this.workspace.say(GameText.resolve(VirtualStudioTexts.NO_PACKER_STATUS));
        ActiveDesktop.ask(GameText.resolve(VirtualStudioTexts.NO_PACKER_STATUS),
                GameText.resolve(VirtualStudioTexts.INSTALL_PACKER),
                () -> this.terminal.accept(List.of(INSTALL_RUNTIME)));
        return false;
    }

    /* The phone app built clean: its package goes to the Mirror, at the terminal. */
    private void publishBuilt() {
        final ProjectFile project = this.loader.projects().get(this.publishing);
        if (project != null && this.phone != null && this.buildErrors.isEmpty()) {
            this.terminal.accept(List.of("cd \\",
                    "sgpack publish \"" + packagePath(project).replace('/', '\\') + "\""));
        }
    }

    /* The startup project built clean: sgpack writes its manifest around the program the build made, and packs it. */
    private void packageBuilt() {
        final ProjectFile project = this.loader.projects().get(this.loader.startupName());
        if (project == null || !this.buildErrors.isEmpty()) {
            return;
        }
        final String entry = project.output(ActiveDesktop.platform(), !this.forDebugger.getAsBoolean());
        this.terminal.accept(List.of(
                "cd \\" + this.loader.projectDir(project.name()).replace('/', '\\'),
                "sgpack init " + project.name() + " " + entry.replace('/', '\\'),
                "sgpack build"));
    }

    /* Builds the project {@code name}, with whatever was set to follow it. */
    private void build(final String name) {
        this.workspace.saveAll();
        clearResults();
        this.progress.begins();
        print(VirtualStudioTexts.BUILD_STARTED.with(name, configuration()));
        this.buildQueue.clear();
        this.buildQueue.add(name);
        this.showOutput.run();
        buildNext();
    }

    /* The configuration chosen, by the name the toolbar has for it. */
    private Text configuration() {
        return (this.forDebugger.getAsBoolean() ? DebugTexts.DEBUG : VirtualStudioTexts.RELEASE).text();
    }

    /* The build is over: nothing runs, is packed or is published once it ends. */
    private void forgetWhatFollows() {
        this.progress.ends();
        this.runAfterBuild = false;
        this.debugAfterBuild = false;
        this.packageAfterBuild = false;
        this.publishAfterBuild = false;
    }

    /**
     * With no solution, Build is the open file on its own, as the light editor does it; {@code built} is handed that
     * file once its listing is new, and never when it did not build.
     */
    private void buildOpenFile(final Consumer<CodeWorkspace.Doc> built) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        clearResults();
        if (doc == null) {
            print(VirtualStudioTexts.NOTHING_TO_BUILD.text());
            return;
        }
        final IProgrammingLanguage language = CodeWorkspace.languageOf(doc.path());
        if (language == null) {
            print(VirtualStudioTexts.NO_LANGUAGE_CLAIMS.with(doc.name()));
            return;
        }
        this.progress.begins();
        final Map<String, String> names = Map.of(doc.path(), doc.name());
        this.progress.compiles(doc.name(), names, 1);
        final List<IProgrammingLanguage.SourceText> alone =
                List.of(new IProgrammingLanguage.SourceText(doc.name(), doc.area().text()));
        compile(language, alone, alone, InstalledCompilers.options(language, "",
                this.loader.projectVersionOf(doc.path()), this.withDebug(List.of())), said -> {
                    this.progress.ends();
                    if (finishBuild(doc.name(), doc.path().replaceAll("\\.[^.]+$", "") + ".asm", said, names, null)) {
                        built.accept(doc);
                    }
                });
    }

    /*
     * Hands those sources to the compiler for as long as the computer takes over the {@code fresh} ones among them,
     * the Output pane naming each of these as it is reached, and gives {@code then} what it said, unless the build is
     * let go of before.
     */
    private void compile(final IProgrammingLanguage language, final List<IProgrammingLanguage.SourceText> sources,
                         final List<IProgrammingLanguage.SourceText> fresh,
                         final IProgrammingLanguage.CompileOptions options,
                         final Consumer<IProgrammingLanguage.CompileReport> then) {
        final List<IProgrammingLanguage.SourceText> read = List.copyOf(sources);
        final Map<String, IProgrammingLanguage.SourceText> named = new LinkedHashMap<>();
        fresh.forEach(source -> named.put(source.name(), source));
        final int chars = fresh.stream().mapToInt(source -> source.text().length()).sum();
        this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILDING));
        this.passed = null;
        this.compiling = VirtualStudioCompile.start(this.host, List.copyOf(named.keySet()), chars,
                !this.forDebugger.getAsBoolean(), () -> language.report(read, options),
                file -> this.reached(named.get(file)), said -> {
                    this.compiling = null;
                    this.progress.compiled();
                    then.accept(said);
                });
        this.progress.follows(this.compiling);
    }

    /* A line for the source the compiler has come to, with how long it is; the one before it keeps its name alone. */
    private void reached(final IProgrammingLanguage.SourceText source) {
        this.progress.reaches(source.name());
        if (this.passed != null) {
            this.output.set(this.output.size() - 1, new OutputLine(this.passed, Tone.PLAIN));
        }
        final int slash = source.name().indexOf('/');
        this.passed = slash < 0 ? Text.literal(source.name()) : VirtualStudioTexts.COMPILING.with(
                source.name().substring(0, slash), source.name().substring(slash + 1));
        final long lines = source.text().lines().count();
        print(VirtualStudioTexts.COMPILING_LINES.of(lines, this.passed, lines));
    }

    private void buildNext() {
        final String name = this.buildQueue.poll();
        if (name == null) {
            this.progress.ends();
            if (this.runAfterBuild) {
                this.runAfterBuild = false;
                runStartup();
            } else if (this.debugAfterBuild) {
                this.debugAfterBuild = false;
                debugStartup();
            } else if (this.packageAfterBuild) {
                this.packageAfterBuild = false;
                packageBuilt();
            } else if (this.publishAfterBuild) {
                this.publishAfterBuild = false;
                publishBuilt();
            }
            return;
        }
        this.building = name;
        this.sourceTexts.clear();
        final Map<String, ProjectFile> projects = this.loader.projects();
        final ProjectFile project = projects.get(name);
        if (project == null) {
            buildNext();
            return;
        }
        if (project.kind() == ProjectFile.Kind.PACKAGE) {
            packageReferences(project);
            buildNext();
            return;
        }
        // A system written in Σ is built of parts, by the machine's own build of a system, at the terminal.
        if (project.kind() == ProjectFile.Kind.SYSTEM && LanguageLevel.SIGMA.id().equals(project.language())) {
            final String dir = this.loader.projectDir(name);
            this.terminal.accept(List.of("sigma build --os \\" + dir.replace('/', '\\')));
            buildNext();
            return;
        }
        /*
         * Every source the project and the libraries it stands on name, wherever it is and whatever it is written in:
         * a site's pages stand in a folder of their own and its Sigma# beside them, and one read without the other
         * built into something else, or into nothing.
         */
        final List<String> files = new ArrayList<>();
        final Deque<String> order = new ArrayDeque<>();
        this.loader.collectOrder(name, order, new LinkedHashSet<>());
        for (final String each : order) {
            for (final String source : projects.get(each).sources()) {
                files.add(join(this.loader.projectDir(each), source));
            }
        }
        // What stands beside the program its last build wrote says that it is still there, and need not be made again.
        final Made before = this.made.get(name);
        final String beside = before == null || !project.buildsAListing() ? "" : before.program() + CONFIG;
        if (!beside.isEmpty()) {
            files.add(beside);
        }
        final List<VirtualStudioSources.Folder> whole = new ArrayList<>();
        if (project.kind() == ProjectFile.Kind.PHONE_APP) {
            // What a phone app says it is, and the pictures it brings, go in its package with its program.
            whole.add(new VirtualStudioSources.Folder(this.loader.projectDir(name), AppFacts.FILE));
            whole.add(new VirtualStudioSources.Folder(this.loader.projectDir(name), AppBuild.PICTURE));
        }
        final int asked = this.round;
        final String solution = this.loader.dir();
        VirtualStudioSources.read(this.host, files, whole, read -> {
            // One asked for by a build that another took over from: counted in, it mixed the two. And one of a solution
            // closed since, or left for another, has nothing to be built into any more.
            if (asked == this.round && solution.equals(this.loader.dir())) {
                final Map<String, String> texts = new LinkedHashMap<>(read.texts());
                final boolean gone = !beside.isEmpty() && texts.remove(beside) == null;
                this.sourceTexts.putAll(texts);
                this.workspace.learn(texts);
                compileBuilding(read, gone ? null : before);
            }
        });
    }

    /**
     * Compiles what was read for the project being built, and writes the listing when it built. One with nothing changed
     * since {@code before}, its last good build where that still stands, is kept as it is; and of one with something
     * changed, the libraries that did not are not gone through again.
     */
    private void compileBuilding(final VirtualStudioSources.Read read, @Nullable final Made before) {
        final Map<String, ProjectFile> projects = this.loader.projects();
        final ProjectFile project = projects.get(this.building);
        if (project == null) {
            buildNext();
            return;
        }
        final IProgrammingLanguage language = JsComputersApi.languages().get(
                ResourceLocation.tryParse(project.language()));
        if (language == null) {
            print(VirtualStudioTexts.NO_LANGUAGE_CALLED.with(project.name(), project.language()));
            buildNext();
            return;
        }
        /*
         * What is open and changed counts over what the disk holds, so a build sees what the player
         * sees; a library's sources come in first, so its types are known when the project's are read.
         */
        final List<IProgrammingLanguage.SourceText> sources = new ArrayList<>();
        final Map<String, String> names = new LinkedHashMap<>();
        final Deque<String> order = new ArrayDeque<>();
        this.loader.collectOrder(project.name(), order, new LinkedHashSet<>());
        int unread = 0;
        for (final String each : order) {
            final ProjectFile part = projects.get(each);
            for (final String source : part.sources()) {
                final String path = join(this.loader.projectDir(each), source);
                final String text = openText(path, this.sourceTexts.get(path));
                if (text != null) {
                    names.put(path, each + "/" + source);
                    sources.add(new IProgrammingLanguage.SourceText(each + "/" + source, text));
                } else {
                    unread++;
                    unread(path, each + "/" + source, read.tooLong().contains(path));
                }
            }
        }
        if (unread > 0) {
            // A program short of one of its sources is another program: said, as a compiler handed a missing file does.
            failed(project.name(), VirtualStudioTexts.BUILD_FAILED_NAMED.with(project.name(), unread));
            return;
        }
        if (sources.isEmpty()) {
            print(VirtualStudioTexts.NO_SOURCES.with(project.name()));
            buildNext();
            return;
        }
        final Made now = new Made(builtPath(project), heapOf(project), InstalledCompilers.options(language,
                project.platform(), project.languageVersion(), this.withDebug(project.defines())),
                List.copyOf(sources));
        if (now.equals(before)) {
            this.kept(project.name(), names.keySet());
            if (this.buildQueue.isEmpty()) {
                this.succeeded(project.name());
            }
            buildNext();
            return;
        }
        final List<IProgrammingLanguage.SourceText> fresh = new ArrayList<>(sources);
        if (before != null && before.options().equals(now.options())) {
            for (final String each : order) {
                final List<IProgrammingLanguage.SourceText> part = now.of(each);
                if (!each.equals(project.name()) && !part.isEmpty() && part.equals(before.of(each))) {
                    fresh.removeAll(part);
                    this.kept(each, projects.get(each).sources().stream()
                            .map(source -> join(this.loader.projectDir(each), source)).toList());
                }
            }
        }
        this.progress.compiles(project.name(), names, fresh.size());
        compile(language, sources, fresh, now.options(), said -> compiled(project, language, now, names, said));
    }

    /* Says that nothing changed in the project of that name, whose last build stands. */
    private void kept(final String name, final Collection<String> paths) {
        this.progress.through(name, paths);
        print(VirtualStudioTexts.NOTHING_CHANGED.with(name), Tone.QUIET);
    }

    /* Writes what the compiler made of the project, or says what is wrong with it, and goes on to the next. */
    private void compiled(final ProjectFile project, final IProgrammingLanguage language, final Made now,
                          final Map<String, String> names, final IProgrammingLanguage.CompileReport report) {
        // A library makes no program of its own: building it checks it, and writes nothing.
        final boolean library = project.kind() == ProjectFile.Kind.LIBRARY || project.kind() == ProjectFile.Kind.EMPTY;
        final IProgrammingLanguage.CompileReport said = library ? asLibrary(report) : report;
        if (said.result().ok() && project.kind() == ProjectFile.Kind.EMPTY) {
            print(VirtualStudioTexts.EMPTY_HAS_NO_OUTPUT.with(project.name()));
        }
        final boolean built = finishBuild(project.name(), project.buildsAListing() ? builtPath(project) : null, said,
                names, project);
        if (built && project.kind() == ProjectFile.Kind.PHONE_APP && this.buildErrors.isEmpty()) {
            packagePhoneApp(project, language, now.sources());
        }
        // A phone app is packed with its pictures every time, and what warns is compiled again to warn again.
        if (built && project.kind() != ProjectFile.Kind.PHONE_APP && said.warnings().isEmpty()) {
            this.made.put(project.name(), now);
        } else {
            this.made.remove(project.name());
        }
        if (built) {
            this.progress.through(project.name(), names.keySet());
            buildNext();
        }
    }

    /*
     * What was said of sources that are parts of other programs: that nothing in them starts, or that a site of them
     * has no page, is not wrong with a library, and with nothing else said it is one that builds.
     */
    private static IProgrammingLanguage.CompileReport asLibrary(final IProgrammingLanguage.CompileReport said) {
        final List<IProgrammingLanguage.Complaint> wrong = said.result().complaints().stream()
                .filter(one -> !ProblemReport.aboutTheWhole(one)).toList();
        final IProgrammingLanguage.CompileResult result = said.result().ok() ? said.result()
                : wrong.isEmpty() ? IProgrammingLanguage.CompileResult.of(NOTHING_TO_WRITE)
                : IProgrammingLanguage.CompileResult.failed(wrong);
        return new IProgrammingLanguage.CompileReport(result, said.warnings(), said.more());
    }

    /* A source the project names that the computer could not hand over: gone from the disk, or too long to travel. */
    private void unread(final String path, final String source, final boolean tooLong) {
        final IProgrammingLanguage.Complaint complaint = new IProgrammingLanguage.Complaint(source, 1, 1,
                UNREAD_SOURCE, (tooLong ? VirtualStudioTexts.SOURCE_TOO_LONG : VirtualStudioTexts.SOURCE_MISSING)
                        .with(source));
        print(complaint.text(), Tone.FAILED);
        this.buildErrors.computeIfAbsent(path, p -> new ArrayList<>()).add(complaint);
    }

    /* The build ends here, with {@code last} for its last line: what was to follow it does not, and nothing is run. */
    private void failed(final String what, final Text last) {
        PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.ERROR));
        print(last, Tone.FAILED);
        this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_FAILED));
        this.showErrors.run();
        this.buildQueue.clear();
        forgetWhatFollows();
    }

    /*
     * A phone app built for this computer, which its emulator runs, is built for the telephones' processors too, and
     * goes into its family's package with what it says it is and its pictures.
     */
    private void packagePhoneApp(final ProjectFile project, final IProgrammingLanguage language,
                                 final List<IProgrammingLanguage.SourceText> sources) {
        if (this.phone == null) {
            return;
        }
        final String dir = this.loader.projectDir(project.name());
        final Map<String, String> pictures = new LinkedHashMap<>();
        this.sourceTexts.forEach((path, text) -> {
            if (path.endsWith(AppBuild.PICTURE)) {
                pictures.put(path.substring(path.lastIndexOf('/') + 1), text);
            }
        });
        final String facts = join(dir, AppFacts.FILE);
        final String manifest = openText(facts, this.sourceTexts.getOrDefault(facts, ""));
        final Minecraft game = Minecraft.getInstance();
        final MobileFamily family = this.phone.family();
        final AppBuild.Built built = AppBuild.build(family, project.name(), manifest, game.player == null ? ""
                : game.player.getGameProfile().getName(), pictures, isa -> language.compile(sources,
                InstalledCompilers.options(language, isa, project.languageVersion(),
                        this.withDebug(project.defines()))));
        final String text = built.app() == null ? "" : built.app().write();
        if (text.isEmpty() || text.length() > AppPackage.MOST_CHARS
                || !FileSaves.sendUnheard(this.host, packagePath(project), text)) {
            print(VirtualStudioTexts.PACKAGE_TOO_BIG.with(project.name()), Tone.FAILED);
            this.runAfterBuild = false;
            this.debugAfterBuild = false;
            this.publishAfterBuild = false;
            return;
        }
        this.phonePictures = pictures;
        print(VirtualStudioTexts.PHONE_APP_BUILT.with(this.phone.packageName(project.name()),
                Math.max(1, text.length() / KILOBYTE), family.word(), AppBuild.since(family)));
    }

    /* Where a phone app's package goes: beside the program its emulator runs. */
    private String packagePath(final ProjectFile project) {
        final String program = builtPath(project);
        return program.substring(0, program.lastIndexOf('/') + 1) + this.phone.packageName(project.name());
    }

    /** How long the site {@code project} came out the last time it was built, in bytes; 0 before it was. */
    int siteBytes(final String project) {
        return this.sites.getOrDefault(project, 0);
    }

    /* A site built: how many components it read, what a browser's session of it weighs, and how it goes on. */
    private void siteBuilt(final ProjectFile project, final String listing) {
        this.sites.put(project.name(), listing.length());
        int components = 0;
        for (final String source : project.sources()) {
            if (BlazarBuild.isComponent(source)) {
                components++;
            }
        }
        print(VirtualStudioTexts.SITE_COMPONENTS.with(components));
        print(VirtualStudioTexts.SITE_SESSION.with(SiteWeight.of(listing.length()).sessionMb()));
        print(VirtualStudioTexts.SITE_INSTALL.text());
    }

    /* Where the project's program goes: bin\Debug or bin\Release, by the configuration chosen. */
    String builtPath(final ProjectFile project) {
        return join(this.loader.projectDir(project.name()),
                project.output(ActiveDesktop.platform(), !this.forDebugger.getAsBoolean()));
    }

    /* A package project's Build: the machine's own packaging, at the terminal, in each project it wraps. */
    private void packageReferences(final ProjectFile project) {
        if (project.references().isEmpty()) {
            print(VirtualStudioTexts.PACKAGE_WRAPS_NOTHING.with(project.name()), Tone.WARNING);
            return;
        }
        final List<String> lines = new ArrayList<>();
        for (final String wrapped : project.references()) {
            lines.add("cd \\" + this.loader.projectDir(wrapped).replace('/', '\\'));
            lines.add("sigma package");
            print(VirtualStudioTexts.PACKAGING.with(wrapped, project.name()));
        }
        this.terminal.accept(lines);
    }

    /** The text of a source as the player sees it: the open buffer when there is one, else the disk's. */
    private String openText(final String path, final String fromDisk) {
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            if (doc.path().equals(path)) {
                return doc.area().text();
            }
        }
        return fromDisk;
    }

    /*
     * Says that {@code what} built; the machine sounds the end once, when the last project in line has, and the tree
     * lists what was made: the disk is asked after it was told to write.
     */
    private void succeeded(final String what) {
        print(VirtualStudioTexts.BUILD_SUCCEEDED_NAMED.with(what), Tone.SUCCEEDED);
        this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_SUCCEEDED));
        if (this.buildQueue.isEmpty()) {
            PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.NOTIFY));
            this.workspace.refresh();
        }
    }

    /* Says how the build of {@code what} went and writes what it made; whether it built, and that is on its way. */
    private boolean finishBuild(final String what, @Nullable final String outputPath,
                                final IProgrammingLanguage.CompileReport said,
                                final Map<String, String> names, @Nullable final ProjectFile project) {
        final IProgrammingLanguage.CompileResult result = said.result();
        for (final IProgrammingLanguage.Complaint warning : said.warnings()) {
            print(VirtualStudioTexts.COMPLAINT.with(what, warning.warning()), Tone.WARNING);
            this.buildWarnings.computeIfAbsent(onDisk(names, warning.file()), p -> new ArrayList<>()).add(warning);
        }
        if (result.ok() && outputPath == null) {
            this.succeeded(what);
            return true;
        }
        if (result.ok()) {
            // A project's program is written as the machine's own build writes one; a lone file's listing beside it.
            final boolean sent = project == null ? FileSaves.sendUnheard(this.host, outputPath, result.binary())
                    : FileSaves.sendBuilt(this.host, outputPath, result.binary(), heapOf(project), project.platform());
            if (!sent) {
                // A listing longer than a file holds is not written, and the build is not called a success.
                PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.ERROR));
                print(project == null ? FileSaves.tooLong(outputPath, result.binary())
                        : FileSaves.tooLongBuilt(outputPath, result.binary()), Tone.FAILED);
                print(VirtualStudioTexts.BUILD_FAILED_NAMED.with(what, 1), Tone.FAILED);
                this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_FAILED));
                this.buildQueue.clear();
                forgetWhatFollows();
                return false;
            }
            final int lines = result.binary().split("\n", -1).length;
            // Said as Frames says a path, its drive first and its folders apart with backslashes.
            print(VirtualStudioTexts.BUILT_LISTING.with(what, "C:\\" + outputPath.replace('/', '\\'), lines));
            if (project != null && project.kind() == ProjectFile.Kind.WEB_APP) {
                siteBuilt(project, result.binary());
            }
            FilesApps.diskChanged();
            this.succeeded(what);
            return true;
        }
        for (final IProgrammingLanguage.Complaint complaint : result.complaints()) {
            print(VirtualStudioTexts.COMPLAINT.with(what, complaint.text()), Tone.FAILED);
            this.buildErrors.computeIfAbsent(onDisk(names, complaint.file()), p -> new ArrayList<>()).add(complaint);
        }
        this.stoppedCounting = said.more();
        if (said.more()) {
            print(VirtualStudioTexts.COMPLAINT.with(what, said.lines().getLast()), Tone.FAILED);
        }
        // A compiler that gave up counting is not taken at the count it gave up at.
        failed(what, (said.more() ? VirtualStudioTexts.BUILD_FAILED_MORE : VirtualStudioTexts.BUILD_FAILED_NAMED)
                .with(what, result.complaints().size()));
        return false;
    }

    /* Where the source the compiler calls {@code file} is on the disk, by the names it was handed them under. */
    private static String onDisk(final Map<String, String> names, final String file) {
        for (final Map.Entry<String, String> entry : names.entrySet()) {
            if (entry.getValue().equals(file)) {
                return entry.getKey();
            }
        }
        return file;
    }

    private void runStartup() {
        final ProjectFile project = this.loader.projects().get(this.loader.startupName());
        if (project == null || !this.buildErrors.isEmpty() || nothingToStart(project)) {
            return;
        }
        /*
         * A built program is run by its own name, as the system runs any program: it needs no runtime, and the
         * memory it asks for went into the .config Build wrote beside it.
         */
        phoneStarts(project, false);
        this.terminal.accept(List.of("cd \\", "\"" + builtPath(project).replace('/', '\\') + "\""));
    }

    private void debugStartup() {
        final ProjectFile project = this.loader.projects().get(this.loader.startupName());
        if (project != null && this.buildErrors.isEmpty() && !nothingToStart(project)) {
            phoneStarts(project, true);
            this.debugListing.accept(builtPath(project), project.name());
        }
    }

    /* A phone app about to run on this computer is shown by the emulator, and goes to the telephone chosen. */
    private void phoneStarts(final ProjectFile project, final boolean debugged) {
        if (this.phone != null && project.kind() == ProjectFile.Kind.PHONE_APP) {
            this.phone.start(project.name(), packagePath(project), this.phonePictures, debugged);
        }
    }

    /*
     * Whether the startup project built nothing that starts, which Start says rather than doing nothing: an Empty
     * Project that builds clean has its Main, and the studio offers to make it a program.
     */
    private boolean nothingToStart(final ProjectFile project) {
        if (project.buildsAListing()) {
            return false;
        }
        print(VirtualStudioTexts.NOTHING_TO_START.text(), Tone.WARNING);
        this.workspace.say(GameText.resolve(VirtualStudioTexts.NOTHING_TO_START_STATUS));
        if (project.kind() == ProjectFile.Kind.EMPTY) {
            this.emptyStarted.accept(project.name());
        }
        return true;
    }

    /* The memory a project's program asks for; 0 for what the machine it runs on gives one that asks for none. */
    private static int heapOf(final ProjectFile project) {
        return Math.max(0, project.heap());
    }

    /* The symbols a build defines, with DEBUG when it is the Debug one, made for the debugger. */
    private List<String> withDebug(final List<String> defines) {
        if (!this.forDebugger.getAsBoolean() || defines.contains(SigmaVersions.DEBUG)) {
            return defines;
        }
        final List<String> more = new ArrayList<>(defines);
        more.add(SigmaVersions.DEBUG);
        return more;
    }

    /**
     * Runs a listing at the dock's terminal.
     *
     * <p>The terminal is a shell of its own and may have been moved anywhere; the listing is named
     * from the root so it is found wherever the shell stands.
     */
    private void runListing(final String path) {
        this.terminal.accept(List.of("cd \\", "sigma run \"" + path.replace('/', '\\') + "\""));
    }
}
