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
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.operation.payload.DeleteFilePayload;
import dev.jstech.computers.operation.payload.FolderContentPayload;
import dev.jstech.computers.operation.payload.MachineSoundPayload;
import dev.jstech.computers.operation.payload.RequestFolderContentPayload;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.app.AppBuild;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.blazar.SiteWeight;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    enum Tone { PLAIN, SUCCEEDED, FAILED, WARNING }

    /** One line of the Output pane: its words, and what it reports. */
    record OutputLine(Text text, Tone tone) {
    }

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private final VirtualStudioLoader loader;
    private final Runnable showOutput;
    private final Runnable showErrors;
    private final Consumer<List<String>> terminal;
    private final Deque<String> buildQueue = new ArrayDeque<>();
    private final Deque<FolderRead> foldersToRead = new ArrayDeque<>();
    private final Map<String, String> sourceTexts = new LinkedHashMap<>();
    private final Map<String, List<IProgrammingLanguage.Complaint>> buildErrors = new LinkedHashMap<>();
    private final List<OutputLine> output = new ArrayList<>();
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

    /** Empties the Output pane and the complaints, as closing a solution does. */
    void clearResults() {
        this.output.clear();
        this.buildErrors.clear();
    }

    /** A line of the Output pane, as it is worded. */
    void print(final Text text) {
        print(text, Tone.PLAIN);
    }

    /** A line of the Output pane, in the colour of what it reports. */
    void print(final Text text, final Tone tone) {
        this.output.add(new OutputLine(text, tone));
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
            buildOpenFile();
            return;
        }
        clearResults();
        print(VirtualStudioTexts.BUILD_STARTED.with(this.loader.solution().name()));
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

    /** Builds the project {@code name} and nothing after it. */
    void buildProject(final String name) {
        stop();
        build(name);
    }

    /**
     * Lets go of the build still reading its folders, with what was to follow it: the next one starts afresh, and the
     * folders that come for this one are taken by nobody.
     */
    void stop() {
        this.round++;
        this.buildQueue.clear();
        forgetWhatFollows();
    }

    /** Start: builds the startup project and, when it built, runs it at the terminal. */
    void startProgram() {
        stop();
        if (this.loader.solution() == null) {
            final CodeWorkspace.Doc doc = this.workspace.current();
            // Only what this build wrote is run: the listing on the disk may be of the file as it was before.
            if (buildOpenFile() && doc != null) {
                runListing(doc.path().replaceAll("\\.[^.]+$", "") + ".asm");
            }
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
            final CodeWorkspace.Doc doc = this.workspace.current();
            if (buildOpenFile() && doc != null) {
                this.debugListing.accept(doc.path().replaceAll("\\.[^.]+$", "") + ".asm", doc.name());
            }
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
        this.output.clear();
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
        stop();
        this.packageAfterBuild = true;
        build(project.name());
    }

    /**
     * Publish: the phone app {@code name} is built, and then the prompt's sgpack puts its package on the network's
     * Mirror, whose store of that family lists it.
     */
    void publishPhoneApp(final String name) {
        stop();
        this.publishAfterBuild = true;
        this.publishing = name;
        build(name);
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
        print(VirtualStudioTexts.BUILD_STARTED.with(name));
        this.buildQueue.clear();
        this.buildQueue.add(name);
        this.showOutput.run();
        buildNext();
    }

    /* Nothing runs, is packed or is published once this build ends. */
    private void forgetWhatFollows() {
        this.runAfterBuild = false;
        this.debugAfterBuild = false;
        this.packageAfterBuild = false;
        this.publishAfterBuild = false;
    }

    /* Takes in the sources of a folder that was asked for, and goes on to the next folder or to compiling. */
    private void take(final FolderContentPayload folder) {
        for (final FolderContentPayload.WireFile file : folder.files()) {
            this.sourceTexts.put(file.path(), file.text());
        }
        readNextFolder();
    }

    /** With no solution, Build is the open file on its own, as the light editor does it; whether its listing is new. */
    private boolean buildOpenFile() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        clearResults();
        if (doc == null) {
            print(VirtualStudioTexts.NOTHING_TO_BUILD.text());
            return false;
        }
        final IProgrammingLanguage language = CodeWorkspace.languageOf(doc.path());
        if (language == null) {
            print(VirtualStudioTexts.NO_LANGUAGE_CLAIMS.with(doc.name()));
            return false;
        }
        final IProgrammingLanguage.CompileReport said = language.report(
                List.of(new IProgrammingLanguage.SourceText(doc.name(), doc.area().text())),
                InstalledCompilers.options(language, "", this.loader.projectVersionOf(doc.path()),
                        this.withDebug(List.of())));
        return finishBuild(doc.name(), doc.path().replaceAll("\\.[^.]+$", "") + ".asm", said,
                Map.of(doc.path(), doc.name()), null);
    }

    private void buildNext() {
        final String name = this.buildQueue.poll();
        if (name == null) {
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
        this.foldersToRead.clear();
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
        // The project's own folder and every library it references, which may reference more.
        final Deque<String> pending = new ArrayDeque<>(List.of(name));
        final Set<String> seen = new LinkedHashSet<>();
        while (!pending.isEmpty()) {
            final String each = pending.poll();
            if (!seen.add(each) || !projects.containsKey(each)) {
                continue;
            }
            // Each folder is read for the sources of its own project, since a Σ# program may stand on a Σ library.
            final String dir = this.loader.projectDir(each);
            this.foldersToRead.add(new FolderRead(dir, VirtualStudioLoader.sourceSuffix(this.loader.projectIn(dir))));
            pending.addAll(projects.get(each).references());
        }
        if (project.kind() == ProjectFile.Kind.PHONE_APP) {
            // What a phone app says it is, and the pictures it brings, go in its package with its program.
            this.foldersToRead.add(new FolderRead(this.loader.projectDir(name), AppFacts.FILE));
            this.foldersToRead.add(new FolderRead(this.loader.projectDir(name), AppBuild.PICTURE));
        }
        readNextFolder();
    }

    private void readNextFolder() {
        final FolderRead next = this.foldersToRead.poll();
        if (next != null) {
            final int asked = this.round;
            final String solution = this.loader.dir();
            CodeFileReplies.expectFolder(new CodeFileReplies.IReader() {
                @Override
                public void onFolder(final FolderContentPayload folder) {
                    // One asked for by a build that another took over from: counted in, it mixed the two. And one of a
                    // solution closed since, or left for another, has nothing to be built into any more.
                    if (asked == VirtualStudioBuild.this.round
                            && solution.equals(VirtualStudioBuild.this.loader.dir())) {
                        take(folder);
                    }
                }
            }, next.dir());
            PacketDistributor.sendToServer(new RequestFolderContentPayload(this.host, next.dir(), next.suffix()));
            return;
        }
        compileBuilding();
    }

    /** Compiles what was read for the project being built, and writes the listing when it built. */
    private void compileBuilding() {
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
        for (final String each : order) {
            final ProjectFile part = projects.get(each);
            for (final String source : part.sources()) {
                final String path = join(this.loader.projectDir(each), source);
                final String text = openText(path, this.sourceTexts.get(path));
                if (text != null) {
                    names.put(path, each + "/" + source);
                    sources.add(new IProgrammingLanguage.SourceText(each + "/" + source, text));
                }
            }
        }
        if (sources.isEmpty()) {
            print(VirtualStudioTexts.NO_SOURCES.with(project.name()));
            buildNext();
            return;
        }
        final IProgrammingLanguage.CompileReport said = language.report(sources,
                InstalledCompilers.options(language, project.platform(), project.languageVersion(),
                        this.withDebug(project.defines())));
        if (said.result().ok() && project.kind() == ProjectFile.Kind.EMPTY) {
            print(VirtualStudioTexts.EMPTY_HAS_NO_OUTPUT.with(project.name()));
        }
        // A library makes no program of its own: building it checks it, and writes nothing.
        final boolean built = finishBuild(project.name(), project.buildsAListing() ? builtPath(project) : null, said,
                names, project);
        if (built && project.kind() == ProjectFile.Kind.PHONE_APP && this.buildErrors.isEmpty()) {
            packagePhoneApp(project, language, sources);
        }
        buildNext();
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

    /* Says how the build of {@code what} went and writes what it made; whether it built, and that is on its way. */
    private boolean finishBuild(final String what, @Nullable final String outputPath,
                                final IProgrammingLanguage.CompileReport said,
                                final Map<String, String> names, @Nullable final ProjectFile project) {
        final IProgrammingLanguage.CompileResult result = said.result();
        for (final IProgrammingLanguage.Complaint warning : said.warnings()) {
            print(VirtualStudioTexts.COMPLAINT.with(what, warning.warning()), Tone.WARNING);
        }
        if (result.ok() && outputPath == null) {
            print(VirtualStudioTexts.BUILD_SUCCEEDED_NAMED.with(what), Tone.SUCCEEDED);
            this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_SUCCEEDED));
            if (this.buildQueue.isEmpty()) {
                PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.NOTIFY));
            }
            return true;
        }
        if (result.ok()) {
            // A project's program is written as the machine's own build writes one; a lone file's listing beside it.
            final boolean sent = project == null ? FileSaves.sendUnheard(this.host, outputPath, result.binary())
                    : FileSaves.sendBuilt(this.host, outputPath, result.binary(), heapOf(project), project.platform());
            if (!sent) {
                // A listing longer than a file holds is not written, and the build is not called a success.
                PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.ERROR));
                print(FileSaves.tooLong(outputPath, result.binary()), Tone.FAILED);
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
            print(VirtualStudioTexts.BUILD_SUCCEEDED_NAMED.with(what), Tone.SUCCEEDED);
            FilesApps.diskChanged();
            this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_SUCCEEDED));
            // The machine sounds the end of the build once, when the last project in line has built.
            if (this.buildQueue.isEmpty()) {
                PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.NOTIFY));
            }
            return true;
        }
        PacketDistributor.sendToServer(new MachineSoundPayload(this.host, SystemSound.ERROR));
        for (final IProgrammingLanguage.Complaint complaint : result.complaints()) {
            print(VirtualStudioTexts.COMPLAINT.with(what, complaint.text()), Tone.FAILED);
            // The complaint names the source as the compiler saw it; the row needs the path on the disk.
            String path = complaint.file();
            for (final Map.Entry<String, String> entry : names.entrySet()) {
                if (entry.getValue().equals(complaint.file())) {
                    path = entry.getKey();
                }
            }
            this.buildErrors.computeIfAbsent(path, p -> new ArrayList<>()).add(complaint);
        }
        if (said.more()) {
            print(VirtualStudioTexts.COMPLAINT.with(what, said.lines().getLast()), Tone.FAILED);
        }
        print(VirtualStudioTexts.BUILD_FAILED_NAMED.with(what, result.complaints().size()), Tone.FAILED);
        this.workspace.say(GameText.resolve(VirtualStudioTexts.BUILD_FAILED));
        this.showErrors.run();
        this.buildQueue.clear();
        forgetWhatFollows();
        return false;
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

    /* The memory a project's program asks for: its own, or the machine's default. */
    private static int heapOf(final ProjectFile project) {
        return project.heap() > 0 ? project.heap() : MachinePrograms.DEFAULT_HEAP_MB;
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

    /* A folder a build reads, and what the names of the files it wants of it end with. */
    private record FolderRead(String dir, String suffix) {
    }
}
