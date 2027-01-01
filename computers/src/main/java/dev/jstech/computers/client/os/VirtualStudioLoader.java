/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.os.edit.project.SolutionFile;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.text.GameText;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The solution the Virtual Studio has open: its file, the project files under it, and the folder they live in.
 *
 * <p>The machine answers one file at a time, so loading reads the solution file first and then each of its
 * projects in turn, and only when the last one has landed is the window told that the solution is open. This
 * class also keeps the studio's recent solutions and writes the solution and project files back.
 */
final class VirtualStudioLoader {

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private final CodeFileReplies.IReader reader;
    /** Run when a solution or a plain folder is ready to be shown, which is when the window leaves its Start Window. */
    private final Runnable onOpened;
    private final Map<String, ProjectFile> projects = new LinkedHashMap<>();
    /** Project files still to be read, in order, since one file is waited for at a time. */
    private final Deque<String> loading = new ArrayDeque<>();
    /** The files to put on tabs once the solution being read is in. */
    private final List<String> filesWhenLoaded = new ArrayList<>();
    private SolutionFile solution;
    private String solutionDir = "";
    /** The solution or project file being waited for, empty for none. */
    private String awaited = "";
    /** The tab to end on once the files wait no longer. */
    private String currentWhenLoaded = "";
    /* Whether the machine's list of what was opened has been read, and what was opened here before it was. */
    private boolean recentRead;
    private final List<String> toRemember = new ArrayList<>();

    /** The folder of a project what is built of it goes in, by the configuration it was built in. */
    static final String BUILT_DIR = "bin";
    /* The folders asked for as a solution opens, for its tree to list what was built. */
    private static final List<String> BUILT = List.of(BUILT_DIR, BUILT_DIR + "/Debug", BUILT_DIR + "/Release");
    private static final int RECENT_MAX = 8;
    /** Where the machine keeps the solutions opened on it, so the Start Window lists them after a restart. */
    static final String RECENT_FILE = "ProgramData/Virtual Studio/recent.txt";

    /** The solutions opened on each machine lately, as the machine's file last said, for the Start Window. */
    private static final Map<IHostAddress, Deque<Recent>> RECENT = HostMemory.ofAll();

    VirtualStudioLoader(final IHostAddress host, final CodeWorkspace workspace, final CodeFileReplies.IReader reader,
                        final Runnable onOpened) {
        this.host = host;
        this.workspace = workspace;
        this.reader = reader;
        this.onOpened = onOpened;
    }

    static String shortName(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }

    static String join(final String dir, final String name) {
        return dir.isEmpty() ? name : dir + "/" + name;
    }

    /**
     * What a source of that project ends in, dot included: whatever the language it is written in says, which is
     * how a Σ project lists, adds and builds {@code .sg} files where a Σ# one does {@code .sgs}.
     */
    static String sourceSuffix(final ProjectFile project) {
        final IProgrammingLanguage language = project == null ? null
                : JsComputersApi.languages().get(ResourceLocation.tryParse(project.language()));
        if (language == null || language.sourceExtensions().isEmpty()) {
            return "." + LanguageLevel.SIGMA_SHARP.sourceExtension();
        }
        return "." + language.sourceExtensions().iterator().next();
    }

    /**
     * Whether that project builds the file {@code path}: one of its own language's, or a site's own Sigma#, its style
     * sheets and its pictures.
     */
    static boolean takes(final ProjectFile project, final String path) {
        return path.endsWith(sourceSuffix(project)) || BlazarBuild.LANGUAGE.equals(project.language())
                && (path.endsWith("." + LanguageLevel.SIGMA_SHARP.sourceExtension()) || BlazarBuild.isServed(path));
    }

    /**
     * The name Add New Item offers in that project, the first the project has no file of: a component's in a site or a
     * library of components, a class's in any other.
     */
    static String newItemName(final ProjectFile project) {
        final String stem = BlazarBuild.LANGUAGE.equals(project.language()) ? "Component" : "Class";
        final String suffix = sourceSuffix(project);
        int number = 1;
        while (project.sources().contains(stem + number + suffix)) {
            number++;
        }
        return stem + number + suffix;
    }

    /** The open solution, or null on a plain folder or the Start Window. */
    SolutionFile solution() {
        return this.solution;
    }

    void setSolution(final SolutionFile value) {
        this.solution = value;
    }

    /** The folder the solution, or the plain folder, lives in. */
    String dir() {
        return this.solutionDir;
    }

    /** The projects of the open solution by name, in the order the solution lists them. */
    Map<String, ProjectFile> projects() {
        return this.projects;
    }

    /** The solutions opened lately on this machine, newest first. */
    List<Recent> recent() {
        return new ArrayList<>(RECENT.getOrDefault(this.host, new ArrayDeque<>()));
    }

    /** Opens the solution kept in {@code dir}: its file, then each project's, then the folders. */
    void openSolutionFolder(final String dir) {
        this.solutionDir = dir;
        this.solution = null;
        this.projects.clear();
        this.loading.clear();
        ask(join(dir, SolutionFile.fileName(shortName(dir))));
    }

    /**
     * Opens the solution in {@code dir} and, once it is in, puts {@code files} on tabs and ends on {@code current}.
     * The files wait for the solution because the machine answers one file at a time and the solution goes first.
     */
    void openSolution(final String dir, final List<String> files, final String current) {
        openWhenLoaded(files, current);
        openSolutionFolder(dir);
    }

    /** Puts {@code files} on tabs once the solution on its way is in, ending on {@code current}. */
    void openWhenLoaded(final List<String> files, final String current) {
        this.filesWhenLoaded.clear();
        this.filesWhenLoaded.addAll(files);
        this.currentWhenLoaded = current;
    }

    /** Whether a solution, or one of its projects, is still on its way. */
    boolean waiting() {
        return !this.awaited.isEmpty();
    }

    /** Shows {@code dir} as what is open, asking the machine for nothing, for a monitor's face. */
    void standIn(final String dir) {
        this.solutionDir = dir;
        this.onOpened.run();
    }

    /** Opens a plain folder, with no solution around it: the files are the tree. */
    void openFolder(final String dir) {
        this.loading.clear();
        // A solution file still on its way is no longer waited for; the list of recent folders is, all the same.
        this.awaited = "";
        this.solution = null;
        this.solutionDir = dir;
        this.projects.clear();
        this.workspace.setFolder(dir);
        this.onOpened.run();
        remember(dir);
    }

    /** Forgets the open solution, and any file still being waited for. */
    void close() {
        this.loading.clear();
        this.awaited = "";
        this.solution = null;
        this.projects.clear();
        this.solutionDir = "";
    }

    /** Takes in a file the machine sent back; a solution file or a project file moves the loading along. */
    void onContent(final String path, final String content, final boolean exists) {
        if (RECENT_FILE.equals(path)) {
            readRecent(exists ? content : "");
            return;
        }
        if (!path.equals(this.awaited)) {
            // Of a solution clicked before the one being opened now: its answer is late, and not for this one.
            return;
        }
        this.awaited = "";
        if (path.endsWith("." + SolutionFile.EXTENSION)) {
            if (!exists) {
                this.workspace.say(GameText.resolve(VirtualStudioTexts.NO_SOLUTION_IN.with(
                        shortName(this.solutionDir))));
                openFolder(this.solutionDir);
                return;
            }
            this.solution = SolutionFile.read(content);
            for (final String project : this.solution.projects()) {
                this.loading.add(join(this.solutionDir, project));
            }
            readNextProject();
            return;
        }
        if (ProjectFile.isProjectFile(path)) {
            if (exists) {
                final ProjectFile project = ProjectFile.read(content);
                this.projects.put(project.name(), project);
            }
            readNextProject();
        }
    }

    /*
     * The folder a project of the solution is in: the one its path in the solution names, the solution's own for a
     * project placed beside it ("App.proj"), a folder of its name in the solution's ("App/App.proj") otherwise.
     */
    String projectDir(final String name) {
        if (this.solution != null) {
            for (final String path : this.solution.projects()) {
                if (SolutionFile.projectNameOf(path).equals(name)) {
                    final int slash = path.lastIndexOf('/');
                    return slash < 0 ? this.solutionDir : join(this.solutionDir, path.substring(0, slash));
                }
            }
        }
        return join(this.solutionDir, name);
    }

    void saveSolution() {
        if (this.solution == null) {
            return;
        }
        saveFile(join(this.solutionDir, SolutionFile.fileName(this.solution.name())), this.solution.write());
    }

    void saveProject(final ProjectFile project) {
        this.projects.put(project.name(), project);
        saveFile(join(projectDir(project.name()), project.fileName()), project.write());
    }

    /** Sends one file of the solution to be saved, or tells the player it is too long to. */
    void saveFile(final String path, final String content) {
        if (FileSaves.sendUnheard(this.host, path, content)) {
            FilesApps.diskChanged();
        } else {
            this.workspace.say(GameText.resolve(FileSaves.tooLong(path, content)));
        }
    }

    /** The project that lives in that folder, or null when the folder is nobody's. */
    ProjectFile projectIn(final String dir) {
        for (final ProjectFile project : this.projects.values()) {
            if (projectDir(project.name()).equals(dir)) {
                return project;
            }
        }
        return null;
    }

    /** The project whose folder holds {@code path}, or null when it is in none of the solution's. */
    String projectOf(final String path) {
        for (final String name : this.projects.keySet()) {
            if (path.startsWith(projectDir(name) + "/")) {
                return name;
            }
        }
        return null;
    }

    /** The version of its language the project holding {@code path} names, or 0 when it names none or is none. */
    int projectVersionOf(final String path) {
        final String own = projectOf(path);
        return own == null ? 0 : this.projects.get(own).languageVersion();
    }

    /**
     * The program {@code path} is a source of, as its project is built: null for a file in no project, for one its
     * project does not build, and for the parts of a system, which are read by the folders its build links.
     */
    @Nullable
    CodeWorkspace.Program programOf(final String path) {
        final String own = projectOf(path);
        final ProjectFile project = own == null ? null : this.projects.get(own);
        if (project == null || project.kind() == ProjectFile.Kind.SYSTEM) {
            return null;
        }
        final IProgrammingLanguage language = JsComputersApi.languages().get(
                ResourceLocation.tryParse(project.language()));
        final Deque<String> order = new ArrayDeque<>();
        collectOrder(own, order, new HashSet<>());
        final List<String> paths = new ArrayList<>();
        for (final String each : order) {
            for (final String source : this.projects.get(each).sources()) {
                paths.add(join(projectDir(each), source));
            }
        }
        return language == null || !paths.contains(path) ? null : new CodeWorkspace.Program(language, paths);
    }

    /** The project the solution starts: the one it names, else the first that builds a listing, else none. */
    String startupName() {
        if (this.solution == null) {
            return "";
        }
        if (!this.solution.startup().isEmpty()) {
            return this.solution.startup();
        }
        for (final ProjectFile project : this.projects.values()) {
            if (project.buildsAListing()) {
                return project.name();
            }
        }
        return "";
    }

    /** The order to read a project's parts in: its libraries first, itself last. */
    void collectOrder(final String name, final Deque<String> order, final Set<String> seen) {
        if (!seen.add(name) || !this.projects.containsKey(name)) {
            return;
        }
        for (final String reference : this.projects.get(name).references()) {
            collectOrder(reference, order, seen);
        }
        order.add(name);
    }

    /* Asks the machine for a solution or a project file, the one waited for from now on. */
    private void ask(final String file) {
        this.awaited = file;
        CodeFileReplies.expectContent(this.reader, file);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, file));
    }

    private void readNextProject() {
        final String next = this.loading.poll();
        if (next != null) {
            ask(next);
            return;
        }
        if (this.solution == null) {
            // The solution was closed or replaced while a late reply was still on its way.
            return;
        }
        // Everything is read: the tree can be built, and the folders are asked for their outputs.
        this.workspace.setFolder(this.solutionDir);
        for (final String name : this.projects.keySet()) {
            for (final String built : BUILT) {
                this.workspace.toggleFolder(join(projectDir(name), built));
            }
        }
        this.onOpened.run();
        remember(this.solutionDir);
        this.workspace.say(GameText.resolve(EditorTexts.OPENED.with(this.solution.name())));
        if (!this.filesWhenLoaded.isEmpty()) {
            final List<String> paths = new ArrayList<>(this.filesWhenLoaded);
            this.filesWhenLoaded.clear();
            this.workspace.openAll(paths, this.currentWhenLoaded);
            this.currentWhenLoaded = "";
        }
    }

    /** Asks the machine for the solutions opened on it before, which it keeps in a file of its own. */
    void readRecent() {
        CodeFileReplies.expectContent(this.reader, RECENT_FILE);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, RECENT_FILE));
    }

    /* The machine's list of what was opened: one solution a line, when it was opened, a bar, then its folder. */
    private void readRecent(final String content) {
        final Deque<Recent> read = new ArrayDeque<>();
        for (final String line : content.split("\n")) {
            final int bar = line.indexOf('|');
            if (bar <= 0 || bar == line.length() - 1 || read.size() >= RECENT_MAX) {
                continue;
            }
            try {
                read.add(new Recent(line.substring(bar + 1).trim(), Long.parseLong(line.substring(0, bar).trim())));
            } catch (final NumberFormatException notATime) {
                // A line a hand broke is left out rather than the whole list.
            }
        }
        RECENT.put(this.host, read);
        this.recentRead = true;
        final List<String> opened = new ArrayList<>(this.toRemember);
        this.toRemember.clear();
        opened.forEach(this::remember);
    }

    /*
     * Puts {@code dir} first in the machine's list. The list is written whole, so one opened before the machine's own
     * has been read, as when a studio comes back with the game, waits for it: written at once, it would be all the
     * list there was.
     */
    private void remember(final String dir) {
        if (!this.recentRead) {
            this.toRemember.add(dir);
            return;
        }
        final Deque<Recent> recent = RECENT.computeIfAbsent(this.host, h -> new ArrayDeque<>());
        recent.removeIf(one -> one.dir().equals(dir));
        final ClientLevel level = Minecraft.getInstance().level;
        recent.addFirst(new Recent(dir, level == null ? 0L : level.getGameTime()));
        while (recent.size() > RECENT_MAX) {
            recent.removeLast();
        }
        final StringBuilder out = new StringBuilder();
        for (final Recent one : recent) {
            out.append(one.ticks()).append('|').append(one.dir()).append('\n');
        }
        FileSaves.sendUnheard(this.host, RECENT_FILE, out.toString());
    }

    /** A solution opened on the machine: its folder, and the world's tick it was opened at. */
    record Recent(String dir, long ticks) {
    }
}
