/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.web.css.CssTyping;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.FolderContentPayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.RequestFolderContentPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.computers.os.edit.ProblemReport;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.SigmaFrontEnd;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * What every editor in the mod has to do, whatever it looks like: know which programs are on the
 * machine's disk, hold the ones the player opened, colour them, ask the compiler what is wrong with
 * them, and put them back on the disk.
 *
 * <p>Three windows show all of that differently and none of them should own a second copy of it, so it
 * lives here once and each window draws whatever it wants of it. Nothing here knows a language either:
 * the file's extension picks one out of the registry the Core keeps.
 */
public final class CodeWorkspace implements CodeFileReplies.IReader {

    /** Where a machine keeps what the player writes; the folder the prompt starts in. */
    public static final String HOME = "progs";
    /* The parts of a system a player writes that its build links into one kernel (sigma build --os). */
    private static final List<String> KERNEL_PARTS = List.of("kernel", "drivers", "fs", "init");
    private static final Logger LOGGER = LogUtils.getLogger();
    /* What is said of a program not all read yet. */
    private static final IProgrammingLanguage.CompileReport NOTHING_SAID = new IProgrammingLanguage.CompileReport(
            IProgrammingLanguage.CompileResult.failed(List.of()), List.of(), false);
    /** The mode a file is read in when it is picked to be read as no language at all. */
    public static final String PLAIN_TEXT = "plaintext";

    /** One file the player has open. */
    public static final class Doc {

        private final String path;
        private final CodeArea area = new CodeArea();
        private boolean dirty;
        /* Set on a new file while the machine is asked whether its name is free, and what was asked of it meanwhile. */
        private boolean nameAsked;
        private boolean saveHeld;
        private boolean closeHeld;
        private List<IProgrammingLanguage.Complaint> complaints = List.of();
        private List<IProgrammingLanguage.Complaint> warnings = List.of();

        private Doc(final String path) {
            this.path = path;
        }

        /** Its whole path on the disk. */
        public String path() {
            return this.path;
        }

        /** Just the file name, which is what a tab is labelled with. */
        public String name() {
            final int slash = this.path.lastIndexOf('/');
            return slash >= 0 && slash < this.path.length() - 1 ? this.path.substring(slash + 1) : this.path;
        }

        /** The text area it is edited in. */
        public CodeArea area() {
            return this.area;
        }

        /** Whether it has been changed since it was last put back on the disk. */
        public boolean dirty() {
            return this.dirty;
        }

        /** What the compiler said about it, as it stands. */
        public List<IProgrammingLanguage.Complaint> complaints() {
            return this.complaints;
        }

        /** What the compiler only warned of in it, as it stands. */
        public List<IProgrammingLanguage.Complaint> warnings() {
            return this.warnings;
        }
    }

    /**
     * A project as its build reads it.
     *
     * @param language the language it is built in, which for a site takes its pages and its Sigma# together
     * @param paths    every source of it and of the libraries it stands on, by their paths on the disk
     */
    record Program(IProgrammingLanguage language, List<String> paths) {

        Program {
            paths = List.copyOf(paths);
        }
    }

    /** A save on its way: the file, the text that was sent, and whether the tab closes once it is safe. */
    private record PendingSave(Doc doc, String text, boolean closeAfter) {
    }

    private final IHostAddress host;
    private final List<DiskFilesPayload.WireFile> files = new ArrayList<>();
    private final List<Doc> docs = new ArrayList<>();
    private int current = -1;
    private String status = "";
    private Supplier<InkPalette> palette = InkPalette.LIGHT;
    /** The language each file was picked to be read in by hand, by its path: an id, or plain text. */
    private final Map<String, String> modes = new LinkedHashMap<>();
    /**
     * The version of its language the project a file sits in names, by the file's path, 0 for none; an editor
     * without projects leaves it at none, and a file is then checked at what the machine's compiler knows.
     */
    private ToIntFunction<String> projectVersion = path -> 0;
    /** The program the file at a path is a source of, null for one that is a program of its own or of its folder. */
    private Function<String, Program> programOf = path -> null;
    /* The sources of programs as the disk holds them, by path, the ones asked for and the ones still to come. */
    private final Map<String, String> programTexts = new HashMap<>();
    private final Set<String> programAsked = new HashSet<>();
    private final Set<String> programWaited = new HashSet<>();

    /*
     * The folder the workspace is on. It starts on the machine's own, and an editor that works in
     * folders the way one of them does points it wherever the player opened.
     */
    private String folder = HOME;

    /** What every folder the workspace has looked into holds, by folder, files and subfolders alike. */
    private final Map<String, List<DiskFilesPayload.WireFile>> listings = new LinkedHashMap<>();

    /** The subfolders the player has opened up in a tree, by path. */
    private final Set<String> expanded = new LinkedHashSet<>();

    /** What was written and not saved on the files a window left open is to open again, by path, until each comes. */
    private final Map<String, String> unsaved = new HashMap<>();
    /* The file somebody else at the machine has in front, and those they have on tabs that did not come yet. */
    private String frontTold = "";
    private List<String> missingTold = List.of();

    /** Folders still to be asked for, one at a time, since one listing is waited for at once. */
    private final ArrayDeque<String> toList = new ArrayDeque<>();

    /** The saves sent and not yet answered, oldest first, since the machine answers them in order. */
    private final ArrayDeque<PendingSave> pendingSaves = new ArrayDeque<>();

    /** The folder whose listing was asked for and has not come back, or null when none is outstanding. */
    private String inFlight;

    /* Where the caret goes in each file asked for that is not here yet, by its path: a line and a column. */
    private final Map<String, int[]> landings = new HashMap<>();

    public CodeWorkspace(final IHostAddress host) {
        this.host = host;
    }

    /** Checks each file at the version of its language its project names, as {@code versionOf} reads it. */
    public void setProjectVersion(final ToIntFunction<String> versionOf) {
        this.projectVersion = versionOf;
    }

    /** Checks each file as a source of the program {@code asked} says it is one of, beside the others of it. */
    void setPrograms(final Function<String, Program> asked) {
        this.programOf = asked;
    }

    /* What is on the disk */

    /** The folder the workspace is on. */
    public String folder() {
        return this.folder;
    }

    /** Points the workspace at another folder and reads it. */
    public void setFolder(final String dir) {
        this.folder = dir == null ? "" : dir;
        this.expanded.clear();
        this.listings.clear();
        refresh();
    }

    /** Asks the machine what the folder holds, and what every opened subfolder holds. */
    public void refresh() {
        this.toList.clear();
        // A listing still on its way fills its own folder in when it comes; the folders are all asked for again.
        this.inFlight = null;
        this.toList.add(this.folder);
        this.toList.addAll(this.expanded);
        askNext();
    }

    private void askNext() {
        // Its folders are read by who is at the screen, not by who sees the editor on a monitor in the world.
        final String dir = OffscreenDesktop.drawingFace() ? null : this.toList.poll();
        if (dir == null) {
            return;
        }
        this.inFlight = dir;
        CodeFileReplies.expectListing(this, dir);
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(this.host, dir));
    }

    /** Opens a subfolder up in the tree, or closes it again. */
    public void toggleFolder(final String dir) {
        if (!this.expanded.remove(dir)) {
            this.expanded.add(dir);
            if (!this.listings.containsKey(dir)) {
                this.toList.add(dir);
                // Only one listing is waited for at once; the reply to the one in flight asks for the next.
                if (this.inFlight == null) {
                    askNext();
                }
            }
        }
    }

    /** Whether a subfolder is opened up in the tree. */
    public boolean isExpanded(final String dir) {
        return this.expanded.contains(dir);
    }

    /** One row of the tree: how deep it sits, and what it is. */
    public record TreeRow(int depth, DiskFilesPayload.WireFile file) {
    }

    /**
     * The folder as a tree: its entries, subfolders first, each opened subfolder's entries indented
     * under it. Every file is listed, not only the programs, since a folder is what the player sees.
     */
    public List<TreeRow> tree() {
        final List<TreeRow> out = new ArrayList<>();
        addRows(out, this.folder, 0);
        return out;
    }

    /** The files in {@code dir} and in the folders under it, as far as they have been listed. */
    List<DiskFilesPayload.WireFile> filesUnder(final String dir) {
        final List<DiskFilesPayload.WireFile> out = new ArrayList<>();
        this.listings.forEach((listed, files) -> {
            if (listed.equals(dir) || listed.startsWith(dir + "/")) {
                files.stream().filter(file -> !file.directory()).forEach(out::add);
            }
        });
        return out;
    }

    private void addRows(final List<TreeRow> out, final String dir, final int depth) {
        final List<DiskFilesPayload.WireFile> here = this.listings.getOrDefault(dir, List.of());
        for (final DiskFilesPayload.WireFile file : here) {
            if (file.directory()) {
                out.add(new TreeRow(depth, file));
                if (this.expanded.contains(file.path())) {
                    addRows(out, file.path(), depth + 1);
                }
            }
        }
        for (final DiskFilesPayload.WireFile file : here) {
            if (!file.directory()) {
                out.add(new TreeRow(depth, file));
            }
        }
    }

    /** The programs in the folder: the files some language in the registry claims, and the machine's listings. */
    public List<DiskFilesPayload.WireFile> files() {
        return this.files;
    }

    @Override
    public void onListing(final DiskFilesPayload listing) {
        this.inFlight = null;
        this.listings.put(listing.dir(), List.copyOf(listing.files()));
        if (listing.dir().equals(this.folder)) {
            this.files.clear();
            for (final DiskFilesPayload.WireFile file : listing.files()) {
                if (!file.directory() && (languageOf(file.path()) != null || isListing(file.path())
                        || CssTyping.is(file.path()))) {
                    this.files.add(file);
                }
            }
        }
        askNext();
    }

    /* What is open */

    /** The open files, in the order they were opened. */
    public List<Doc> docs() {
        return this.docs;
    }

    /** The tab labels, with a mark on the ones that have unsaved changes. */
    public List<String> tabLabels() {
        final List<String> labels = new ArrayList<>(this.docs.size());
        for (final Doc doc : this.docs) {
            labels.add(doc.name() + (doc.dirty ? "*" : ""));
        }
        return labels;
    }

    /** The file being edited, or null when none is. */
    public Doc current() {
        return this.current >= 0 && this.current < this.docs.size() ? this.docs.get(this.current) : null;
    }

    /** Which of the open files is being edited. */
    public int currentIndex() {
        return this.current;
    }

    /** Puts the keyboard on one of the open files. */
    public void setCurrent(final int index) {
        this.current = index >= 0 && index < this.docs.size() ? index : -1;
    }

    /** Opens a file, asking the machine for it when it is not already open. */
    public void open(final String path) {
        for (int i = 0; i < this.docs.size(); i++) {
            if (this.docs.get(i).path.equals(path)) {
                this.current = i;
                return;
            }
        }
        CodeFileReplies.expectContent(this, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
    }

    /**
     * Opens a file with the caret at {@code line} and {@code column}, counted from nought: there at once in a file
     * already open, and as soon as the machine sends it in one that is not.
     */
    public void openAt(final String path, final int line, final int column) {
        final int at = indexOf(path);
        if (at < 0) {
            this.landings.put(path, new int[] {line, column});
        } else {
            this.docs.get(at).area.document().setCursor(line, column);
        }
        open(path);
    }

    /** The files still to open, one after the other, and the one to end on. */
    private final ArrayDeque<String> toOpen = new ArrayDeque<>();
    private String endOn = "";

    /**
     * Opens several files, ending on {@code current}, or on the last when it names none of them.
     *
     * <p>The machine answers one request for a file at a time, so the files are asked for one after
     * the other: the next goes out when the one before has arrived. A file that is no longer on the
     * disk comes back empty, as a new one, which is the most a window can do about it.
     */
    public void openAll(final List<String> paths, final String current) {
        this.toOpen.clear();
        this.toOpen.addAll(paths);
        this.endOn = current == null ? "" : current;
        openNext();
    }

    private void openNext() {
        while (true) {
            final String next = this.toOpen.pollFirst();
            if (next == null) {
                break;
            }
            final int at = indexOf(next);
            if (at < 0) {
                open(next);
                return;
            }
            this.current = at;
        }
        final int end = indexOf(this.endOn);
        if (end >= 0) {
            this.current = end;
        }
        this.endOn = "";
    }

    private int indexOf(final String path) {
        for (int i = 0; i < this.docs.size(); i++) {
            if (this.docs.get(i).path.equals(path)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        final int open = indexOf(path);
        if (open >= 0) {
            readAgain(this.docs.get(open), content);
            if (!this.toOpen.isEmpty() || !this.endOn.isEmpty()) {
                openNext();
            }
            return;
        }
        final Doc doc = new Doc(path);
        final String left = this.unsaved.remove(path);
        doc.area.setText(left != null ? left : content)
                .setPalette(this.palette)
                .setColouring(colouring(path));
        doc.dirty = left != null && !left.equals(content);
        final int[] landing = this.landings.remove(path);
        if (landing != null) {
            doc.area.document().setCursor(landing[0], landing[1]);
        }
        this.docs.add(doc);
        this.current = this.docs.size() - 1;
        recompile(doc);
        ensureSurveyed(dirOf(path));
        this.status = GameText.resolve((exists ? EditorTexts.OPENED : EditorTexts.NEW_FILE_NAMED).with(doc.name()));
        if (!this.toOpen.isEmpty() || !this.endOn.isEmpty()) {
            openNext();
        }
    }

    /* A file too large to open is said so, and the files after it in the list are opened all the same. */
    @Override
    public void onContentTooLarge(final String path) {
        this.landings.remove(path);
        this.status = GameText.resolve(EditorTexts.TOO_LARGE.with(ProblemReport.nameOf(path)));
        if (!this.toOpen.isEmpty() || !this.endOn.isEmpty()) {
            openNext();
        }
    }

    /**
     * Declares the files on the tabs, the one in front, the folders open in the tree, and what is written on each file
     * with changes on no disk and on the one in front, told apart so that whoever writes on another, or on another
     * place of the same one, keeps it. The folder is each editor's own to declare, before these.
     *
     * @param opener puts the files told on tabs, those alone: {@link #openOnly}, or an editor's own way, which may have
     *               them wait for something
     */
    void shares(final SharedFields fields, final Consumer<List<String>> opener) {
        fields.text("front", () -> current() == null ? "" : current().path, this::frontTold)
                .words("files", () -> this.docs.stream().map(Doc::path).toList(), opener)
                .words("tree", () -> this.expanded, told -> {
                    for (final String each : told) {
                        if (!this.expanded.contains(each)) {
                            toggleFolder(each);
                        }
                    }
                    this.expanded.retainAll(told);
                })
                .each("text", this::textsTold, this::textTold)
                .words("unsaved", () -> this.docs.stream().filter(Doc::dirty).map(Doc::path).toList(),
                        this::unsavedTold);
    }

    /** The file somebody else at the machine has in front, by its path. */
    String frontTold() {
        return this.frontTold;
    }

    /** Has the files {@code told} on the tabs, those alone and in that order. */
    void openOnly(final List<String> told) {
        final Doc front = current();
        this.docs.removeIf(doc -> !told.contains(doc.path));
        this.docs.sort(Comparator.comparingInt(doc -> told.indexOf(doc.path)));
        this.current = this.docs.indexOf(front);
        final List<String> missing = told.stream().filter(path -> indexOf(path) < 0).toList();
        if (OffscreenDesktop.drawingFace()) {
            // A machine hands its files to who is at it alone: a face shows what is told of them.
            missing.forEach(this::standIn);
        } else if (!missing.isEmpty() && !missing.equals(this.missingTold)) {
            openAll(missing, this.frontTold);
        }
        // One that cannot be opened is asked for once, and not again at each word told of the others.
        this.missingTold = missing;
        frontTold(this.frontTold);
    }

    /**
     * Reads what an editor wrote of its files before it declared them by name: the folder, then a line for each, then
     * the one in front. They go on tabs again, one after the other. The folder is the caller's to set, since each
     * editor treats its folder differently.
     */
    public void reopen(final String described) {
        final String[] lines = described.split("\n", -1);
        if (lines.length < 3) {
            return;
        }
        final List<String> paths = new ArrayList<>();
        for (int i = 1; i < lines.length - 1; i++) {
            if (!lines[i].isEmpty()) {
                paths.add(lines[i]);
            }
        }
        openAll(paths, lines[lines.length - 1]);
    }

    /** The first line of what {@link #reopen} reads: the folder it was on. */
    public static String folderOf(final String described) {
        final int end = described.indexOf('\n');
        return end < 0 ? described : described.substring(0, end);
    }

    /** Puts the file being edited back on the disk. */
    public void save() {
        send(false);
    }

    /**
     * Puts the file at {@code index} back on the disk and closes its tab once the machine says it is
     * saved; if the save is refused the tab stays open, since it holds the only copy of the text.
     */
    public void saveAndClose(final int index) {
        setCurrent(index);
        send(true);
    }

    private void send(final boolean closeAfter) {
        final Doc doc = current();
        if (doc != null) {
            send(doc, closeAfter);
        }
    }

    private void send(final Doc doc, final boolean closeAfter) {
        if (doc.nameAsked) {
            // Whether its name is free is not known yet: the save goes once the machine says it is.
            doc.saveHeld = true;
            doc.closeHeld = closeAfter;
            return;
        }
        final String text = doc.area.text();
        if (text.length() > SaveFilePayload.MAX_CONTENT) {
            this.status = GameText.resolve(FileSaves.tooLong(text));
            return;
        }
        if (!FileSaves.send(this.host, doc.path, text, this)) {
            // A path longer than a disk's paths go: nothing was sent, so no answer is waited for.
            this.status = GameText.resolve(FileSaves.tooLong(doc.path, text));
            return;
        }
        this.status = GameText.resolve(EditorTexts.SAVING);
        this.pendingSaves.add(new PendingSave(doc, text, closeAfter));
        FilesApps.diskChanged();
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        this.status = GameText.resolve(message);
        // Each save waits for its own answer, so the saves after this one are still waited for.
        final PendingSave pending = this.pendingSaves.poll();
        if (ok && pending != null) {
            final Doc doc = pending.doc();
            // Text edited after the save was sent is not on the disk, so the tab stays marked as changed.
            if (doc.area.text().equals(pending.text())) {
                doc.dirty = false;
            }
            // What the disk has of it now, which is what the program it is in is read with once its tab is closed.
            this.programTexts.put(doc.path, pending.text());
            // A save can be a file the folder did not have; the list and the survey read the disk again.
            refresh();
            if (this.surveyed.contains(dirOf(doc.path))) {
                surveyFolder(dirOf(doc.path));
            }
            if (pending.closeAfter() && !doc.dirty) {
                close(this.docs.indexOf(doc));
            }
        }
    }

    /** Closes the file at {@code index}, whether or not it was saved. */
    public void close(final int index) {
        if (index < 0 || index >= this.docs.size()) {
            return;
        }
        this.docs.remove(index);
        // The file in front stays in front: one closed before it moves it a place along.
        if (index < this.current) {
            this.current--;
        }
        this.current = Math.min(this.current, this.docs.size() - 1);
    }

    /** Stops the machine's answers arriving after the window is gone. */
    public void release() {
        this.pendingSaves.clear();
        CodeFileReplies.forget(this);
    }

    /* What it looks like and what is wrong with it */

    /** The colours to paint code in, which follow the window's own ground. */
    public void setPalette(final Supplier<InkPalette> value) {
        this.palette = value;
        for (final Doc doc : this.docs) {
            doc.area.setPalette(value);
        }
    }

    /** The last word from the machine, for a status line to show. */
    public String status() {
        return this.status;
    }

    /** Says something in the status line. */
    public void say(final String message) {
        this.status = message == null ? "" : message;
    }

    /** The language of the open file, or null when nothing claims it or it is read as plain text. */
    public IProgrammingLanguage language() {
        final Doc doc = current();
        return doc == null ? null : languageFor(doc.path);
    }

    /**
     * The language a file is read in: the one picked for it by hand, else the one its extension says; null for none,
     * or for a file picked to be read as plain text.
     */
    public IProgrammingLanguage languageFor(final String path) {
        final String mode = this.modes.get(path);
        if (mode == null) {
            return languageOf(path);
        }
        return PLAIN_TEXT.equals(mode) ? null : JsComputersApi.languages().get(ResourceLocation.tryParse(mode));
    }

    /** The language picked for a file by hand, by id, or {@link #PLAIN_TEXT}; empty when none was. */
    public String languageMode(final String path) {
        return this.modes.getOrDefault(path, "");
    }

    /**
     * Reads a file in that language from now on, by its id, or as plain text; an empty mode goes back to what its
     * extension says. The open copy is coloured again at once.
     */
    public void setLanguageMode(final String path, final String mode) {
        if (mode == null || mode.isEmpty()) {
            this.modes.remove(path);
        } else {
            this.modes.put(path, mode);
        }
        for (final Doc doc : this.docs) {
            if (doc.path.equals(path)) {
                doc.area.setColouring(colouring(path));
            }
        }
    }

    /** The language that claims a file, or null when nothing in the registry does. */
    public static IProgrammingLanguage languageOf(final String path) {
        final int dot = path.lastIndexOf('.');
        if (dot < 0 || dot == path.length() - 1) {
            return null;
        }
        return JsComputersApi.languages().byExtension(path.substring(dot + 1).toLowerCase(Locale.ROOT));
    }

    /** The language that compiles {@code path}: the one claiming it as a source, not as its output. */
    public static IProgrammingLanguage sourceLanguageOf(final String path) {
        final int dot = path.lastIndexOf('.');
        if (dot < 0 || dot == path.length() - 1) {
            return null;
        }
        final String ext = path.substring(dot + 1).toLowerCase(Locale.ROOT);
        final IProgrammingLanguage language = JsComputersApi.languages().byExtension(ext);
        return language != null && language.sourceExtensions().contains(ext) ? language : null;
    }

    /** Whether a file is a listing, which the machine runs itself and no language claims. */
    public static boolean isListing(final String path) {
        final int dot = path.lastIndexOf('.');
        return dot >= 0 && dot < path.length() - 1
                && MachineListing.claims(path.substring(dot + 1));
    }

    /* How a file is coloured while it is written, a style sheet's with a sample of each colour it gives. */
    private CodeArea.IColouring colouring(final String path) {
        return new CodeArea.IColouring() {
            @Override
            public List<List<CodeRuns.Run>> runsOf(final List<String> lines) {
                return colour(path, lines);
            }

            @Override
            public Map<Integer, Integer> samplesOf(final List<String> lines) {
                return CssTyping.is(path) ? CssTyping.samples(lines) : Map.of();
            }
        };
    }

    /** The rows of a file, coloured as a listing or by whichever language owns it. */
    private List<List<CodeRuns.Run>> colour(final String path, final List<String> lines) {
        final boolean picked = this.modes.containsKey(path);
        if (!picked && CssTyping.is(path)) {
            return CodeRuns.byLine(lines, CssTyping.colours(lines));
        }
        if (!picked && isListing(path)) {
            return colourListing(lines);
        }
        final IProgrammingLanguage language = languageFor(path);
        if (language == null) {
            return List.of();
        }
        if (!picked && sourceLanguageOf(path) == null) {
            return colourListing(lines);
        }
        final List<CodeRuns.Span> spans = new ArrayList<>();
        for (final IProgrammingLanguage.Token token : language.tokenize(String.join("\n", lines))) {
            spans.add(new CodeRuns.Span(token.line(), token.column(), token.length(), inkOf(token.kind())));
        }
        return CodeRuns.byLine(lines, spans);
    }

    /**
     * The colouring of a listing the compiler wrote: directives, labels, numbers and quoted text.
     *
     * <p>A listing is read, not compiled, so it is coloured by its shape rather than by a language's
     * lexer: a word starting with a dot is a directive, a word ending in a colon is a label, and the
     * rest is left as it is. It is what lets a player follow their program a line at a time.
     */
    static List<List<CodeRuns.Run>> colourListing(final List<String> lines) {
        final List<CodeRuns.Span> spans = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            final String text = lines.get(i);
            int at = 0;
            while (at < text.length()) {
                final char c = text.charAt(at);
                if (Character.isWhitespace(c)) {
                    at++;
                    continue;
                }
                int end = at + 1;
                if (c == '"') {
                    while (end < text.length() && text.charAt(end) != '"') {
                        end++;
                    }
                    end = Math.min(text.length(), end + 1);
                    spans.add(new CodeRuns.Span(i + 1, at + 1, end - at, CodeRuns.Ink.TEXT));
                } else if (c == ';') {
                    spans.add(new CodeRuns.Span(i + 1, at + 1, text.length() - at, CodeRuns.Ink.COMMENT));
                    end = text.length();
                } else {
                    while (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
                        end++;
                    }
                    final String word = text.substring(at, end);
                    final CodeRuns.Ink ink = word.startsWith(".") ? CodeRuns.Ink.KEYWORD
                            : word.endsWith(":") ? CodeRuns.Ink.NAME
                            : word.chars().allMatch(ch -> Character.isDigit(ch) || ch == '-' || ch == '.')
                            ? CodeRuns.Ink.NUMBER : null;
                    if (ink != null) {
                        spans.add(new CodeRuns.Span(i + 1, at + 1, end - at, ink));
                    }
                }
                at = end;
            }
        }
        return CodeRuns.byLine(lines, spans);
    }

    private static CodeRuns.Ink inkOf(final IProgrammingLanguage.Kind kind) {
        return switch (kind) {
            case KEYWORD -> CodeRuns.Ink.KEYWORD;
            case NAME -> CodeRuns.Ink.NAME;
            case TEXT -> CodeRuns.Ink.TEXT;
            case NUMBER -> CodeRuns.Ink.NUMBER;
            case COMMENT -> CodeRuns.Ink.COMMENT;
            case SYMBOL -> CodeRuns.Ink.SYMBOL;
        };
    }

    /**
     * Reads the open file the way the compiler would and puts what it complained about in its margin.
     *
     * <p>A compiler is arithmetic over text, so it runs on the machine the player is sitting at rather
     * than costing a round trip for every keystroke. Running the program is the part that needs the
     * computer in the world.
     */
    public void recompile(final Doc doc) {
        // Only a source is compiled; what the compiler wrote is read, coloured, and left alone.
        final IProgrammingLanguage language = sourceLanguageOf(doc.path);
        if (language == null) {
            doc.complaints = List.of();
            doc.warnings = List.of();
            doc.area.setMarks(List.of());
            return;
        }
        /*
         * The file is read together with the others in its folder, the way the build reads them, so a
         * class that extends one written in the file beside it is not told that class does not exist.
         * Only what is said about this file goes in its margin; the others have margins of their own.
         */
        final List<IProgrammingLanguage.SourceText> sources = new ArrayList<>();
        sources.add(new IProgrammingLanguage.SourceText(doc.name(), doc.area.text()));
        final Program program = this.programOf.apply(doc.path);
        if (program != null) {
            /*
             * A file of a project is read as the project is built: in its language and beside every one of its sources,
             * whatever folder they are in, so a class of a site is no page and a page knows the classes beside it. That
             * the program starts nowhere is for its build to say, since no file of it is the one that is wrong.
             */
            final boolean whole = addProgram(program, doc, sources);
            final IProgrammingLanguage.CompileReport said = whole ? reportOf(program.language(), sources, doc.path())
                    : NOTHING_SAID;
            doc.complaints = about(doc.name(), said.result().complaints()).stream()
                    .filter(one -> !ProblemReport.aboutTheWhole(one)).toList();
            doc.warnings = about(doc.name(), said.warnings());
        } else {
            sources.addAll(siblingsOf(doc, language));
            final IProgrammingLanguage.CompileReport said = reportOf(language, sources, doc.path());
            doc.complaints = about(doc.name(), said.result().complaints());
            doc.warnings = about(doc.name(), said.warnings());
        }
        final List<CodeArea.Mark> marks = new ArrayList<>(doc.complaints.size());
        for (final IProgrammingLanguage.Complaint complaint : doc.complaints) {
            marks.add(markOf(doc, complaint));
        }
        doc.area.setMarks(marks);
    }

    /*
     * What the language says is wrong with those sources, the one at {@code path} among them. A file is compiled at
     * every key, half written, and by whatever compiler another mod brought: one that breaks on it is a file that
     * could not be read, never the end of the player's game.
     */
    private IProgrammingLanguage.CompileReport reportOf(final IProgrammingLanguage language,
                                                        final List<IProgrammingLanguage.SourceText> sources,
                                                        final String path) {
        try {
            return language.report(sources, InstalledCompilers.options(language, "",
                    this.projectVersion.applyAsInt(path)));
        } catch (final RuntimeException | StackOverflowError broken) {
            LOGGER.error("The {} compiler broke on the file {} as it was edited", language.id(), path, broken);
            return new IProgrammingLanguage.CompileReport(IProgrammingLanguage.CompileResult.failed(List.of(
                    new IProgrammingLanguage.Complaint(ProblemReport.nameOf(path), 1, 1, "",
                            EditorTexts.COMPILER_BROKE.text()))), List.of(), false);
        }
    }

    /*
     * Puts the program's other sources beside {@code doc}'s in {@code sources}, each under its own path, and says
     * whether they are all there. One nobody has read yet is asked for, and the open files are read again when it
     * comes; until then nothing is said of them, since every name in it would be called missing.
     */
    private boolean addProgram(final Program program, final Doc doc,
                               final List<IProgrammingLanguage.SourceText> sources) {
        final List<String> unread = new ArrayList<>();
        boolean whole = true;
        for (final String path : program.paths()) {
            if (path.equals(doc.path)) {
                continue;
            }
            final String text = programText(path);
            if (text != null) {
                sources.add(new IProgrammingLanguage.SourceText(path, text));
            } else if (!this.programAsked.contains(path)) {
                unread.add(path);
            } else if (this.programWaited.contains(path)) {
                whole = false;
            }
        }
        // On a monitor's face the files are only looked at: their programs are read at the screen.
        if (!unread.isEmpty() && !OffscreenDesktop.drawingFace()) {
            this.programAsked.addAll(unread);
            this.programWaited.addAll(unread);
            VirtualStudioSources.read(this.host, unread, List.of(), read -> {
                unread.forEach(this.programWaited::remove);
                learn(read.texts());
            });
        }
        return whole && unread.isEmpty();
    }

    /* A source of a program as the player sees it: the open copy, else what was last read or saved of it, else null. */
    @Nullable
    private String programText(final String path) {
        for (final Doc open : this.docs) {
            if (open.path.equals(path)) {
                return open.area.text();
            }
        }
        final String read = this.programTexts.get(path);
        return read != null ? read : this.folderTexts.get(path);
    }

    /** Takes in what the disk holds of a program's sources, just read, and reads what is open again beside them. */
    void learn(final Map<String, String> texts) {
        this.programTexts.putAll(texts);
        this.docs.forEach(this::recompile);
    }

    /*
     * What is wrong with the program at {@code path} as the disk has it, not as it is open: a file the player is
     * halfway through editing is reported as the machine would find it, and the open copy has its own margin for that.
     * A program that is wrong on its own is read again beside the others it is built with, itself first, so a class it
     * takes from the file next to it is not called missing.
     */
    private List<IProgrammingLanguage.Complaint> complaintsOnDisk(final String path,
                                                                  final IProgrammingLanguage language) {
        final String name = ProblemReport.nameOf(path);
        final List<IProgrammingLanguage.SourceText> sources = new ArrayList<>();
        sources.add(new IProgrammingLanguage.SourceText(name, this.folderTexts.getOrDefault(path, "")));
        final List<IProgrammingLanguage.Complaint> alone = reportOf(language, sources, path).result().complaints();
        if (alone.isEmpty()) {
            return alone;
        }
        final List<String> together = foldersReadWith(dirOf(path));
        for (final Map.Entry<String, String> other : this.folderTexts.entrySet()) {
            if (!other.getKey().equals(path) && together.contains(dirOf(other.getKey()))
                    && sourceLanguageOf(other.getKey()) == language) {
                sources.add(new IProgrammingLanguage.SourceText(ProblemReport.nameOf(other.getKey()),
                        other.getValue()));
            }
        }
        return sources.size() == 1 ? alone
                : about(name, reportOf(language, sources, path).result().complaints());
    }

    /* The complaints about the file called {@code name}, and those about none in particular. */
    private static List<IProgrammingLanguage.Complaint> about(final String name,
                                                              final List<IProgrammingLanguage.Complaint> all) {
        final List<IProgrammingLanguage.Complaint> mine = new ArrayList<>();
        for (final IProgrammingLanguage.Complaint complaint : all) {
            if (complaint.file().isEmpty() || complaint.file().equals(name)) {
                mine.add(complaint);
            }
        }
        return mine;
    }

    /** The text of every file on the disk the surveys have read, by path, for compiling beside an open one. */
    private final Map<String, String> folderTexts = new LinkedHashMap<>();
    /** The folders whose files have been asked for, so a folder is read once and not on every keystroke. */
    private final Set<String> surveyed = new HashSet<>();

    /**
     * The other sources in {@code doc}'s folder that its language reads, for an editor asking what the
     * program around a file declares; empty when the file is in no language the machine knows.
     */
    public List<IProgrammingLanguage.SourceText> siblingsOf(final Doc doc) {
        final IProgrammingLanguage language = sourceLanguageOf(doc.path);
        return language == null ? List.of() : this.siblingsOf(doc, language);
    }

    /**
     * The other sources in {@code doc}'s folder: an open one as it stands in its editor, any other as the
     * disk had it when the folder was last read.
     */
    private List<IProgrammingLanguage.SourceText> siblingsOf(final Doc doc, final IProgrammingLanguage language) {
        final List<String> dirs = foldersReadWith(dirOf(doc.path));
        final List<IProgrammingLanguage.SourceText> out = new ArrayList<>();
        final Set<String> seen = new HashSet<>();
        seen.add(doc.path);
        for (final Doc other : this.docs) {
            if (other != doc && dirs.contains(dirOf(other.path)) && sourceLanguageOf(other.path) == language
                    && seen.add(other.path)) {
                out.add(new IProgrammingLanguage.SourceText(other.name(), other.area.text()));
            }
        }
        for (final Map.Entry<String, String> entry : this.folderTexts.entrySet()) {
            if (dirs.contains(dirOf(entry.getKey())) && sourceLanguageOf(entry.getKey()) == language
                    && seen.add(entry.getKey())) {
                out.add(new IProgrammingLanguage.SourceText(ProblemReport.nameOf(entry.getKey()), entry.getValue()));
            }
        }
        return out;
    }

    private static String dirOf(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(0, slash) : "";
    }

    /*
     * The folders a file is read together with: its own, and, for a part of a system's kernel, every part the kernel
     * is built from, since the build links them into one kernel and a function of the drivers is the kernel's too.
     */
    private static List<String> foldersReadWith(final String dir) {
        final int slash = dir.lastIndexOf('/');
        final String leaf = slash >= 0 ? dir.substring(slash + 1) : dir;
        if (!KERNEL_PARTS.contains(leaf)) {
            return List.of(dir);
        }
        final String parent = slash >= 0 ? dir.substring(0, slash) : "";
        final List<String> out = new ArrayList<>(KERNEL_PARTS.size());
        for (final String part : KERNEL_PARTS) {
            out.add(parent.isEmpty() ? part : parent + "/" + part);
        }
        return out;
    }

    /** Reads a folder's sources once, so the file opened from it can be compiled beside them. */
    public void ensureSurveyed(final String dir) {
        for (final String folder : foldersReadWith(dir)) {
            if (this.surveyed.add(folder)) {
                surveyFolder(folder);
            }
        }
    }

    /**
     * The text of the source at {@code path} as the player sees it: the open copy when there is one,
     * else what the disk had when its folder was last read, else null when nothing has read it yet.
     */
    public String textOf(final String path) {
        for (final Doc doc : this.docs) {
            if (doc.path.equals(path)) {
                return doc.area.text();
            }
        }
        return this.folderTexts.get(path);
    }

    /**
     * Writes into {@code doc} every method its classes promised an interface and left out, the way
     * a studio's "Implement interface" does; false when there was nothing to write.
     *
     * <p>The compiler already names each missing method; the interface's own declaration, in this
     * file or one of the others open, says what it returns and takes. The stubs go in before the
     * class's closing brace, at the class's own depth.
     */
    public boolean implementInterface(final Doc doc) {
        final Map<Integer, List<String>> stubsByClassLine = new LinkedHashMap<>();
        final Map<Integer, String> indentByClassLine = new HashMap<>();
        final TextDocument text = doc.area.document();
        for (final IProgrammingLanguage.Complaint complaint : doc.complaints) {
            /*
             * The class, the interface and the missing method, in the order the complaint names them; or, for an
             * abstract method of a class it extends, the class and the method.
             */
            final List<String> names = complaint.arguments();
            final boolean ofInterface = SigmaError.MISSING_INTERFACE_MEMBER.code().equals(complaint.code())
                    && names.size() >= 3;
            final boolean ofAbstract = SigmaError.ABSTRACT_NOT_IMPLEMENTED.code().equals(complaint.code())
                    && names.size() >= 2;
            if (!ofInterface && !ofAbstract) {
                continue;
            }
            final int classLine = complaint.line() - 1;
            if (classLine < 0 || classLine >= text.lineCount()) {
                continue;
            }
            final String classText = text.line(classLine);
            final String indent = " ".repeat(classText.length() - classText.stripLeading().length());
            final String inner = indent + " ".repeat(doc.area.tabSize());
            indentByClassLine.put(classLine, indent);
            stubsByClassLine.computeIfAbsent(classLine, k -> new ArrayList<>()).add(ofInterface
                    ? stubFor(names.get(1), names.get(2), inner) : overrideFor(names.get(1), inner));
        }
        if (stubsByClassLine.isEmpty()) {
            return false;
        }
        // Later classes first, so writing into one does not move the lines of the ones above it.
        final List<Integer> lines = new ArrayList<>(stubsByClassLine.keySet());
        lines.sort(Collections.reverseOrder());
        for (final int classLine : lines) {
            final int closing = closingBraceLine(text, classLine);
            if (closing < 0) {
                continue;
            }
            final StringBuilder block = new StringBuilder();
            for (final String stub : stubsByClassLine.get(classLine)) {
                block.append('\n').append(stub);
            }
            block.append('\n');
            final String before = text.line(closing);
            final int brace = before.indexOf('}');
            text.setCursor(closing, Math.max(0, brace));
            text.insertText(block.toString());
        }
        doc.dirty = true;
        recompile(doc);
        return true;
    }

    /** The line holding the brace that closes the class declared on {@code classLine}, or -1. */
    private static int closingBraceLine(final TextDocument text, final int classLine) {
        int depth = 0;
        boolean opened = false;
        for (int i = classLine; i < text.lineCount(); i++) {
            final String line = text.line(i);
            for (int c = 0; c < line.length(); c++) {
                final char ch = line.charAt(c);
                if (ch == '{') {
                    depth++;
                    opened = true;
                } else if (ch == '}') {
                    depth--;
                    if (opened && depth == 0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * The method a class has to write for {@code member} of {@code face}: the built-in script
     * interface is known here, and any other interface is read from the open files.
     */
    private String stubFor(final String face, final String member, final String indent) {
        return stub("public ", face.equals("IScript") ? null : declaredMethod(face, member), member, indent);
    }

    /**
     * The override a class has to write for {@code member}, an abstract method of a class it extends, read from the
     * open files: the compiler will not take the method without the word override.
     */
    private String overrideFor(final String member, final String indent) {
        return stub("public override ", abstractMethod(member), member, indent);
    }

    /* A method {@code declared} as {@code member}, with an empty body that returns what its type needs. */
    private static String stub(final String head, @Nullable final IDecl.MethodDecl declared, final String member,
                               final String indent) {
        final int paren = member.indexOf('(');
        final String name = paren < 0 ? member : member.substring(0, paren);
        String returnType = "void";
        String parameters = "";
        if (declared != null) {
            returnType = declared.returnType().describe();
            final StringBuilder params = new StringBuilder();
            for (final IDecl.Parameter p : declared.parameters()) {
                params.append(params.isEmpty() ? "" : ", ").append(p.outward() ? "out " : "")
                        .append(p.type().describe()).append(' ').append(p.name());
            }
            parameters = params.toString();
        }
        final String body = switch (returnType) {
            case "void" -> "";
            case "int", "long", "float", "double", "byte" -> "return 0;";
            case "bool" -> "return false;";
            case "string" -> "return \"\";";
            default -> "return null;";
        };
        return indent + head + returnType + " " + name + "(" + parameters + ") {\n"
                + (body.isEmpty() ? "" : indent + "    " + body + "\n") + indent + "}";
    }

    /** The declaration of {@code face}'s method described as {@code member}, in any open file, or null. */
    @Nullable
    private IDecl.MethodDecl declaredMethod(final String face, final String member) {
        for (final Doc open : this.docs) {
            final SigmaFrontEnd.Result parsed = SigmaFrontEnd
                    .parse(new SourceFile(open.name(), open.area.text()));
            for (final IDecl.ITypeDecl type : parsed.unit().types()) {
                if (type instanceof IDecl.InterfaceDecl declared
                        && declared.name().equals(face)) {
                    for (final IDecl.MethodDecl method : declared.methods()) {
                        if (described(method).equals(member)) {
                            return method;
                        }
                    }
                }
            }
        }
        return null;
    }

    /** The abstract method of a class described as {@code member}, in any open file, or null. */
    @Nullable
    private IDecl.MethodDecl abstractMethod(final String member) {
        for (final Doc open : this.docs) {
            final SigmaFrontEnd.Result parsed = SigmaFrontEnd
                    .parse(new SourceFile(open.name(), open.area.text()));
            for (final IDecl.ITypeDecl type : parsed.unit().types()) {
                if (!(type instanceof IDecl.ClassDecl declared)) {
                    continue;
                }
                for (final IDecl.IMemberDecl one : declared.members()) {
                    if (one instanceof IDecl.MethodDecl method && method.modifiers().contains(IDecl.Modifier.ABSTRACT)
                            && described(method).equals(member)) {
                        return method;
                    }
                }
            }
        }
        return null;
    }

    /* A method as the compiler names it in a complaint: Work(int). */
    private static String described(final IDecl.MethodDecl method) {
        final StringBuilder described = new StringBuilder(method.name()).append('(');
        for (int i = 0; i < method.parameters().size(); i++) {
            described.append(i > 0 ? ", " : "").append(method.parameters().get(i).type().describe());
        }
        return described.append(')').toString();
    }

    /**
     * A complaint as a mark: on its row, under the word at its column.
     *
     * <p>The compiler says where it stopped; how much to underline is the word that starts there, so
     * a wrong name is underlined whole rather than as one letter.
     */
    private static CodeArea.Mark markOf(final Doc doc, final IProgrammingLanguage.Complaint complaint) {
        final String text = complaint.code() + ": " + GameText.resolve(complaint.message());
        final int row = complaint.line() - 1;
        if (complaint.column() <= 0 || row < 0 || row >= doc.area.document().lineCount()) {
            return new CodeArea.Mark(complaint.line(), true, text);
        }
        final String line = doc.area.document().line(row);
        final int from = Math.min(complaint.column() - 1, line.length());
        int to = from;
        while (to < line.length() && (Character.isLetterOrDigit(line.charAt(to)) || line.charAt(to) == '_')) {
            to++;
        }
        return new CodeArea.Mark(complaint.line(), complaint.column(), Math.max(1, to - from), true, text);
    }

    /* What is wrong with the whole folder, not just with what is open */

    /** What the compiler said about every program on the disk, the last time they were all read. */
    private final Map<String, List<IProgrammingLanguage.Complaint>> folderComplaints =
            new LinkedHashMap<>();

    /** Whether the next survey's outcome is announced in the status, as a survey somebody asked for is. */
    private boolean announceSurvey;

    /** Asks the machine for every program at once, to compile the lot and say how many are broken. */
    public void surveyFolder() {
        this.announceSurvey = true;
        surveyFolder(this.folder);
    }

    /**
     * Asks the machine for every program in {@code dir} at once, in the language of the file being worked on: the parts
     * of a system written in Σ are .sg files, which a checker that read only .sgs found nothing of, and so it marked
     * every call from one part into another as naming nothing.
     */
    public void surveyFolder(final String dir) {
        // On a monitor's face the files are only looked at: their programs are read at the screen.
        if (OffscreenDesktop.drawingFace()) {
            return;
        }
        this.surveyed.add(dir);
        CodeFileReplies.expectFolder(this, dir);
        final Doc doc = current();
        final String suffix = doc != null && doc.path().toLowerCase(Locale.ROOT).endsWith(".sg") ? ".sg" : ".sgs";
        PacketDistributor.sendToServer(new RequestFolderContentPayload(this.host, dir, suffix));
        // A part of a system is checked beside its other parts, so those are read with it, once.
        ensureSurveyed(dir);
    }

    /** Saves the file being edited under another name, which then becomes the one being edited. */
    public void saveAs(final String path) {
        final Doc doc = current();
        if (doc == null || path == null || path.isBlank()) {
            return;
        }
        final Doc copy = new Doc(path);
        copy.area.setText(doc.area.text()).setPalette(this.palette).setColouring(colouring(path));
        copy.area.setTabSize(doc.area.tabSize());
        // On no disk until the machine says so: a save it refuses leaves the tab marked, and closing it asks.
        copy.dirty = true;
        this.docs.add(copy);
        this.current = this.docs.size() - 1;
        recompile(copy);
        save();
    }

    /** Puts every open file that changed back on the disk, one after the other. */
    public void saveAll() {
        final int was = this.current;
        for (int i = 0; i < this.docs.size(); i++) {
            if (this.docs.get(i).dirty) {
                this.current = i;
                save();
            }
        }
        this.current = was;
    }

    /**
     * Opens a new, empty file under {@code path}, as New File does. The page is there at once, and the machine is
     * asked whether the name is free: a file already under it is what the page then shows, since saving an empty one
     * there would write it away.
     */
    public void newFile(final String path) {
        final int open = indexOf(path);
        if (open >= 0) {
            this.current = open;
            this.status = GameText.resolve(EditorTexts.NAME_TAKEN.with(this.docs.get(open).name()));
            return;
        }
        final Doc doc = new Doc(path);
        doc.area.setText("").setPalette(this.palette).setColouring(colouring(path));
        this.docs.add(doc);
        this.current = this.docs.size() - 1;
        doc.dirty = true;
        recompile(doc);
        this.status = GameText.resolve(EditorTexts.NEW_FILE_NAMED.with(doc.name()));
        if (path.length() > FsPaths.MAX_PATH_LENGTH) {
            // No disk has a file that far down, and a question that long could not be sent.
            return;
        }
        doc.nameAsked = true;
        CodeFileReplies.expectContent(new CodeFileReplies.IReader() {
            @Override
            public void onContent(final String at, final String content, final boolean exists) {
                nameAnswered(doc, exists ? content : null);
            }

            @Override
            public void onContentTooLarge(final String at) {
                CodeWorkspace.this.close(CodeWorkspace.this.docs.indexOf(doc));
                CodeWorkspace.this.onContentTooLarge(at);
            }
        }, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
    }

    /*
     * What the machine says of a new file's name: {@code taken} is what the file already under it holds, or null for
     * a free one, whose save goes out now if it was asked for in the meantime.
     */
    private void nameAnswered(final Doc doc, @Nullable final String taken) {
        doc.nameAsked = false;
        if (!this.docs.contains(doc)) {
            return;
        }
        if (taken != null) {
            doc.saveHeld = false;
            doc.area.setText(taken);
            doc.dirty = false;
            recompile(doc);
            this.status = GameText.resolve(EditorTexts.NAME_TAKEN.with(doc.name()));
        } else if (doc.saveHeld) {
            doc.saveHeld = false;
            send(doc, doc.closeHeld);
        }
    }

    /** Whether any open file has changes not yet on the disk. */
    public boolean anyDirty() {
        for (final Doc doc : this.docs) {
            if (doc.dirty) {
                return true;
            }
        }
        return false;
    }

    /** Closes every open file. */
    public void closeAll() {
        this.docs.clear();
        this.current = -1;
    }

    @Override
    public void onFolder(final FolderContentPayload folder) {
        // A survey answers for its own folder: what other folders' surveys found stands.
        this.folderComplaints.keySet().removeIf(path -> dirOf(path).equals(folder.dir()));
        this.folderTexts.keySet().removeIf(path -> dirOf(path).equals(folder.dir()));
        for (final var file : folder.files()) {
            this.folderTexts.put(file.path(), file.text());
        }
        // What is open is read again beside what just arrived, so its margin agrees with the disk; and so is what the
        // other parts of a system hold, which call into the part that has just been read.
        final List<String> together = foldersReadWith(folder.dir());
        for (final Doc doc : this.docs) {
            if (together.contains(dirOf(doc.path))) {
                recompile(doc);
            }
        }
        for (final String path : this.folderTexts.keySet()) {
            final IProgrammingLanguage language = together.contains(dirOf(path)) ? languageOf(path) : null;
            if (language != null) {
                this.folderComplaints.put(path, complaintsOnDisk(path, language));
            }
        }
        if (this.announceSurvey) {
            this.announceSurvey = false;
            this.status = GameText.resolve(EditorTexts.WITH_PROBLEMS.with(
                    ProblemReport.brokenFiles(this.folderComplaints), folder.files().size()));
        }
    }

    /** Every complaint from every program on the disk, worst file first. */
    public List<ProblemReport.Row> folderProblems() {
        return ProblemReport.of(this.folderComplaints);
    }

    /** Notes that the player changed the open file, and reads it again. */
    public void edited() {
        final Doc doc = current();
        if (doc != null) {
            doc.dirty = true;
            recompile(doc);
        }
    }

    /* What somebody else at the machine does in the same window */

    private void frontTold(final String told) {
        this.frontTold = told;
        final int at = indexOf(told);
        if (at >= 0) {
            this.current = at;
        } else if (!this.toOpen.isEmpty()) {
            this.endOn = told;
        }
    }

    /* What is written on each file whose text no disk has, and on the one in front, by its path. */
    private Map<String, String> textsTold() {
        final Map<String, String> out = new LinkedHashMap<>();
        for (final Doc doc : this.docs) {
            if (doc.dirty || doc == current()) {
                out.put(doc.path, doc.area.text());
            }
        }
        return out;
    }

    private void textTold(final String path, final String text) {
        final int at = indexOf(path);
        if (at < 0) {
            this.unsaved.put(path, text);
            return;
        }
        final Doc doc = this.docs.get(at);
        if (!doc.area.text().equals(text)) {
            doc.area.document().follow(text);
            recompile(doc);
        }
    }

    /* Marks the files told as changed, those alone; one saved meanwhile is read from the disk again. */
    private void unsavedTold(final List<String> told) {
        for (final Doc doc : List.copyOf(this.docs)) {
            final boolean saved = doc.dirty && !told.contains(doc.path);
            doc.dirty = told.contains(doc.path);
            if (saved && doc != current() && !OffscreenDesktop.drawingFace()) {
                CodeFileReplies.expectContent(this, doc.path);
                PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, doc.path));
            }
        }
    }

    /* A file on a tab, with what is told of it to come, for a monitor's face. */
    private void standIn(final String path) {
        final Doc doc = new Doc(path);
        doc.area.setText("").setPalette(this.palette).setColouring(colouring(path));
        this.docs.add(doc);
    }

    /* A file already on a tab, as the disk has it now; one changed here since keeps what was written. */
    private void readAgain(final Doc doc, final String content) {
        if (!doc.dirty && !doc.area.text().equals(content)) {
            doc.area.document().follow(content);
            recompile(doc);
        }
    }
}
