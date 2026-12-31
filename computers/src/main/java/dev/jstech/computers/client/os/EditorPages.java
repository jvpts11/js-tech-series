/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.os.OpenPages;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.fs.FileOpeners;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.writing.RichText;
import dev.jstech.computers.writing.Rtf;
import dev.jstech.computers.writing.TextStyle;
import dev.jstech.computers.writing.TextTools;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextPatch;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The pages a text editor has open, whichever system's editor it is: what each is called, what is on it, whether that
 * is saved, and the way each comes from the machine's disk and goes back to it. A page of a {@code .rtf} file keeps
 * how its letters are written, in an editor that shows it and in one that does not, so nothing of it is lost by being
 * opened somewhere else.
 */
final class EditorPages implements CodeFileReplies.IReader {

    private final IHostAddress host;
    private final WritingArea area;
    private final List<Page> pages = new ArrayList<>();
    /**
     * The pages the machine is writing, the oldest first, each with the text that was sent: its answer marks the
     * right one saved, and only while that page still holds what was written.
     */
    private final Deque<Saving> saving = new ArrayDeque<>();
    private int active;
    /** Whether the editor has one page to a window, so a file opened in it takes the place of what is there. */
    private boolean single;
    /** A page whose close was asked for while it had unsaved changes, and is waiting to be asked again. */
    @Nullable
    private Page closing;
    private String status = "";
    /** The phone a page was taken up from by Continuity, until that page is saved; empty for none. */
    private String pickedUpFrom = "";

    /** How many files an editor has open at once. */
    static final int MOST = 8;
    static final String UNTITLED = "untitled.txt";
    /** How every page's letters are kept, as the editors' bars say. */
    static final String LETTERS = "UTF-8";
    private static final String RICH = "rtf";
    private static final String HOMES = "/home/";
    private static final String HOME = "~";

    EditorPages(final IHostAddress host, final WritingArea area) {
        this.host = host;
        this.area = area;
        this.pages.add(new Page("", UNTITLED));
        this.area.setOnEdit(this::edited);
        this.area.setPage("", RichText.of("", TextStyle.PLAIN));
    }

    /** One file open in the window: what it is called, what is on it, and whether it has been changed. */
    static final class Page {

        private String path;
        private String name;
        private String text = "";
        /** How its letters are written, or null on a page of plain text. */
        @Nullable
        private RichText rich = RichText.of("", TextStyle.PLAIN);
        private boolean dirty;
        /** Where its reader is, so coming back to a page finds it where it was left. */
        private int line;
        private int column;
        private int first;
        /** Its lines as they were opened and as they were last saved, for the marks beside those changed since. */
        private List<String> opened = List.of("");
        private List<String> saved = List.of("");

        Page(final String path, final String name) {
            this.path = path;
            this.name = name;
        }

        String path() {
            return this.path;
        }

        String name() {
            return this.name;
        }

        boolean dirty() {
            return this.dirty;
        }

        List<String> opened() {
            return this.opened;
        }

        List<String> saved() {
            return this.saved;
        }

        /** The folder its file is in, or empty for a page with no file yet. */
        String folder() {
            final int slash = Math.max(this.path.lastIndexOf('/'), this.path.lastIndexOf('\\'));
            return slash <= 0 ? "" : this.path.substring(0, slash);
        }

        /** The same as a Unix desktop says it, with what is under the player's own folder said from there on. */
        String place() {
            final String folder = this.folder();
            if (!folder.startsWith(HOMES)) {
                return folder;
            }
            final int own = folder.indexOf('/', HOMES.length());
            return own < 0 ? HOME : HOME + folder.substring(own);
        }
    }

    /** A save on its way: the page it is of, the text of the page and the way it was written then. */
    private record Saving(Page page, String text, @Nullable RichText rich) {
    }

    // what is open

    List<Page> all() {
        return List.copyOf(this.pages);
    }

    Page current() {
        return this.pages.get(Math.max(0, Math.min(this.active, this.pages.size() - 1)));
    }

    int active() {
        return this.active;
    }

    /** What the editor last had to say: that a file opened, that it is saved, why it could not be. */
    String status() {
        return this.status;
    }

    void say(final Text words) {
        this.status = GameText.resolve(words);
    }

    String pickedUpFrom() {
        return this.current().path.isEmpty() ? this.pickedUpFrom : "";
    }

    void setSingle(final boolean value) {
        this.single = value;
    }

    boolean unsaved() {
        return this.pages.stream().anyMatch(page -> page.dirty);
    }

    /** Whether a file is one a text editor opens. */
    static boolean reads(final String path) {
        return isRich(path) || FileType.of(FileOpeners.extensionOf(path)).userEditable();
    }

    /** Puts a page in for a picture, in place of an untouched one or beside the rest. */
    void example(final String path, final String text, @Nullable final RichText rich) {
        final Page page = new Page(path, leaf(path));
        page.text = text;
        page.rich = rich;
        page.opened = lines(text);
        page.saved = page.opened;
        if (this.untouched()) {
            this.pages.set(this.active, page);
            this.show(page);
        } else {
            this.add(page);
        }
        this.status = "";
    }

    /** For a picture too: what the page in front read as it was opened, and as it was last saved. */
    void exampleWas(final String opened, final String saved) {
        this.current().opened = lines(opened);
        this.current().saved = lines(saved);
    }

    /** A colour for each line of the page in front: changed since it was saved, or since it was opened, or none. */
    int[] marks(final int changed, final int saved) {
        final List<String> now = lines(this.area.text());
        final List<Boolean> sinceSaved = TextTools.changed(this.current().saved, now);
        final List<Boolean> sinceOpened = TextTools.changed(this.current().opened, now);
        final int[] out = new int[now.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = sinceSaved.get(i) ? changed : sinceOpened.get(i) ? saved : 0;
        }
        return out;
    }

    /** Whether nothing was ever done with the page in front, so a file may take it. */
    private boolean untouched() {
        final Page page = this.current();
        return page.path.isEmpty() && !page.dirty && this.area.text().isEmpty();
    }

    private void edited() {
        this.current().dirty = true;
        // Typing again takes back a close that was asked for, so the next one asks afresh.
        this.closing = null;
    }

    void switchTo(final int index) {
        if (index < 0 || index >= this.pages.size() || index == this.active) {
            return;
        }
        this.stash();
        this.active = index;
        this.show(this.current());
        this.status = this.current().path;
    }

    /** Opens an empty page, in place of the one there is where the editor has one alone. */
    void openNew() {
        if (this.single) {
            this.replacing(() -> {
                this.pages.set(this.active, new Page("", UNTITLED));
                this.show(this.current());
                this.status = "";
            });
        } else {
            this.add(new Page("", UNTITLED));
        }
    }

    /** Puts another page beside the rest; false when there is no room for one, so a caller can stop. */
    private boolean add(final Page page) {
        if (this.pages.size() >= MOST) {
            this.say(EditorTexts.ONLY_SO_MANY.with(MOST));
            return false;
        }
        this.stash();
        this.pages.add(page);
        this.active = this.pages.size() - 1;
        this.show(page);
        this.status = "";
        return true;
    }

    void close(final int index) {
        if (index < 0 || index >= this.pages.size()) {
            return;
        }
        /*
         * A page with unsaved work on it asks once before it goes. One misplaced click on a cross is not a
         * reason to lose everything typed since the last save, and there is nothing to undo it with.
         */
        final Page asked = this.pages.get(index);
        if (asked.dirty && this.closing != asked) {
            this.closing = asked;
            this.say(EditorTexts.UNSAVED.with(asked.name));
            return;
        }
        this.closing = null;
        if (this.pages.size() == 1) {
            // The last one is emptied rather than closed, so the window is never left with no page at all.
            this.pages.set(0, new Page("", UNTITLED));
            this.show(this.current());
            return;
        }
        // What is in the area belongs to the page in front, and closing another one must not throw it away.
        final boolean front = index == this.active;
        if (!front) {
            this.stash();
        }
        this.pages.remove(index);
        this.active = Math.max(0, Math.min(this.active > index ? this.active - 1 : this.active,
                this.pages.size() - 1));
        if (front) {
            this.show(this.current());
        }
    }

    /** Lets every page go but those with work not saved. */
    void closeSaved() {
        for (int i = this.pages.size() - 1; i >= 0; i--) {
            if (!this.pages.get(i).dirty) {
                this.close(i);
            }
        }
    }

    // from the disk and back

    void open(final String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        for (int i = 0; i < this.pages.size(); i++) {
            if (this.pages.get(i).path.equals(path)) {
                this.switchTo(i);
                return;
            }
        }
        CodeFileReplies.expectContent(this, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        final Page page = read(path, leaf(path), content);
        if (this.untouched()) {
            // An untouched new page takes the file rather than having a second one opened beside it.
            this.pages.set(this.active, page);
            this.show(page);
        } else if (this.single) {
            this.replacing(() -> {
                this.pages.set(this.active, page);
                this.show(page);
                this.told(path, exists);
            });
            return;
        } else if (!this.add(page)) {
            /*
             * There was no room for another page, and the file is not opened at all. Writing it into the
             * area anyway put the file somebody asked for over the one they were writing, kept that page's
             * own name on it, and marked it saved, so the next save wrote it away.
             */
            return;
        }
        this.told(path, exists);
    }

    /**
     * A file the machine could not hand over is not opened at all: an empty page would look like the file, and saving
     * it would write the real one away.
     */
    @Override
    public void onContentTooLarge(final String path) {
        this.say(EditorTexts.TOO_LARGE.with(leaf(path)));
    }

    /** Whether the page in front can be written where it was read; false for one that has to be given a name. */
    boolean named() {
        return !this.current().path.isEmpty();
    }

    /** The name the page in front is offered to be saved under, its ending telling whether its styles go with it. */
    String nameToSave() {
        final Page page = this.current();
        final RichText rich = this.area.rich();
        final boolean styled = rich != null && !rich.plain();
        final String name = page.name.isEmpty() ? UNTITLED : page.name;
        final int dot = name.lastIndexOf('.');
        return styled && !isRich(name) ? (dot > 0 ? name.substring(0, dot) : name) + "." + RICH : name;
    }

    void saveAs(final String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        final Page page = this.current();
        page.path = path;
        page.name = leaf(path);
        // A .rtf keeps how the letters are written, and any other file the letters alone.
        final RichText kept = this.area.rich();
        this.area.setStyles(!isRich(path) ? null : kept != null ? kept
                : RichText.of(this.area.text(), TextStyle.PLAIN));
        this.save(page);
    }

    void save() {
        this.save(this.current());
    }

    /** Saves every page that has a file and something new on it. */
    void saveAll() {
        for (final Page page : this.pages) {
            if (page.dirty && !page.path.isEmpty()) {
                this.save(page);
            }
        }
    }

    private void save(final Page page) {
        final String target = page.path;
        // A .dat is a read-only projection of stored items; it can never be created or written by hand.
        if (FileType.of(FileOpeners.extensionOf(target)) == FileType.DAT) {
            this.say(EditorTexts.CANNOT_SAVE_DAT.text());
            ActiveDesktop.showDatLockedError();
            return;
        }
        final String text = this.textOf(page);
        final RichText rich = page == this.current() ? this.area.rich() : page.rich;
        final String written = isRich(target) ? Rtf.write(new Rtf.Page(text, rich == null
                ? RichText.of(text, TextStyle.PLAIN) : rich)) : text;
        /*
         * Refused here rather than thrown at the network: the cap on what a save may carry throws when it
         * is handed more, which would take the packet down instead of telling the player anything.
         */
        if (written.length() > SaveFilePayload.MAX_CONTENT) {
            this.say(EditorTexts.TOO_LONG.with(written.length(), SaveFilePayload.MAX_CONTENT));
            return;
        }
        this.say(EditorTexts.SAVING.text());
        /*
         * Which page is being saved is held, not looked up again when the answer comes back: a player who
         * moves to another one while the machine is writing would otherwise have that one marked saved and
         * the one that really was written left showing unsaved changes.
         */
        this.saving.addLast(new Saving(page, text, rich));
        CodeFileReplies.expectSaved(this);
        PacketDistributor.sendToServer(new SaveFilePayload(this.host, target, written));
        FilesApps.diskChanged();
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        this.status = GameText.resolve(message);
        final Saving done = this.saving.pollFirst();
        if (!ok || done == null || !this.pages.contains(done.page())) {
            return;
        }
        done.page().saved = lines(done.text());
        // Typing after the save was sent is not on the disk, so a page changed since stays marked changed.
        final RichText now = done.page() == this.current() ? this.area.rich() : done.page().rich;
        if (this.textOf(done.page()).equals(done.text()) && (now == null || now.equals(done.rich())
                || !isRich(done.page().path))) {
            done.page().dirty = false;
            this.say(EditorTexts.SAVED_TO.with(done.page().path));
            if (done.page() == this.current()) {
                this.pickedUpFrom = "";
            }
        }
    }

    void closed() {
        CodeFileReplies.forget(this);
    }

    /**
     * Takes up a note left open on a phone, as Continuity hands it over (computers/docs/design/wireless.md): a new page
     * named {@code name} with its words, unsaved, under a band saying the phone {@code from} it came from. False, with
     * nothing taken up, when every page it may have is open already.
     */
    boolean pickUp(final String name, final String text, final String from) {
        final Page page = new Page("", name);
        page.text = text;
        page.rich = RichText.of(text, TextStyle.PLAIN);
        page.dirty = true;
        if (this.untouched()) {
            this.pages.set(this.active, page);
            this.show(page);
        } else if (!this.add(page)) {
            return false;
        }
        this.pickedUpFrom = from;
        this.say(EditorTexts.PICKED_UP.with(from));
        return true;
    }

    // as the machine keeps them

    /** Every page open, what is written on it and where its reader is, as far as a window's state holds. */
    String state() {
        this.stash();
        final List<OpenPages.Page> out = new ArrayList<>(this.pages.size());
        for (final Page page : this.pages) {
            out.add(new OpenPages.Page(page.path, page.name, page.line, page.column, page.first, page.dirty,
                    written(page)));
        }
        return new OpenPages(out, this.active).write(OpenWindow.STATE_MAX);
    }

    /**
     * Follows what somebody else at the machine does in the same editor. While the same files are open only what is
     * written on them changes, and whoever writes here too keeps the caret beside the letters it was beside.
     */
    void follow(final String state) {
        final OpenPages told = OpenPages.read(state);
        // A monitor's face looks where whoever is at the screen looks.
        if (OffscreenDesktop.drawingFace() || !this.hasOpen(told)) {
            this.restore(state);
            return;
        }
        this.stash();
        boolean again = told.front() != this.active;
        for (int i = 0; i < this.pages.size(); i++) {
            final Page page = this.pages.get(i);
            final OpenPages.Page theirs = told.pages().get(i);
            page.dirty = theirs.changed();
            if (theirs.text() != null && !theirs.text().equals(written(page))) {
                final Page read = read(theirs.path(), theirs.name(), theirs.text());
                final int caret = TextPatch.between(page.text, read.text).carry(offsetOf(page));
                page.text = read.text;
                page.rich = read.rich;
                standAt(page, caret);
                again |= i == this.active;
            }
        }
        if (again) {
            this.active = told.front();
            this.show(this.current());
        }
    }

    void restore(final String state) {
        final OpenPages open = OpenPages.read(state);
        final List<Page> told = new ArrayList<>();
        final List<String> unread = new ArrayList<>();
        int front = 0;
        for (int i = 0; i < open.pages().size() && told.size() < MOST; i++) {
            final OpenPages.Page kept = open.pages().get(i);
            if (kept.text() == null) {
                // Too much text for the state: a page with a file is read from it again, once the others stand.
                unread.add(kept.path());
                continue;
            }
            final Page page = read(kept.path(), kept.name(), kept.text());
            page.dirty = kept.changed();
            page.line = kept.line();
            page.column = kept.column();
            page.first = kept.first();
            if (i == open.front()) {
                front = told.size();
            }
            told.add(page);
        }
        if (!told.isEmpty()) {
            this.pages.clear();
            this.pages.addAll(told);
            this.active = front;
            this.closing = null;
            this.show(this.current());
            this.status = this.current().path;
        }
        // Nobody is at a face, and a machine hands its files to who is at it alone.
        if (!OffscreenDesktop.drawingFace()) {
            unread.stream().filter(path -> !path.isEmpty()).forEach(this::open);
        }
    }

    // small helps

    /* Whether the pages told of are the ones open here, in the same order. */
    private boolean hasOpen(final OpenPages told) {
        if (told.pages().size() != this.pages.size()) {
            return false;
        }
        for (int i = 0; i < this.pages.size(); i++) {
            final OpenPages.Page theirs = told.pages().get(i);
            if (!theirs.path().equals(this.pages.get(i).path) || !theirs.name().equals(this.pages.get(i).name)) {
                return false;
            }
        }
        return true;
    }

    /* What is on a page as its file keeps it, how its letters are written with it. */
    private static String written(final Page page) {
        final boolean styled = isRich(page.name) || page.rich != null && !page.rich.plain();
        return styled && page.rich != null ? Rtf.write(new Rtf.Page(page.text, page.rich)) : page.text;
    }

    /* How many letters into its page the reader of it is. */
    private static int offsetOf(final Page page) {
        final List<String> lines = lines(page.text);
        int at = page.column;
        for (int i = 0; i < Math.min(page.line, lines.size()); i++) {
            at += lines.get(i).length() + 1;
        }
        return at;
    }

    private static void standAt(final Page page, final int offset) {
        final List<String> lines = lines(page.text);
        int left = Math.max(0, offset);
        page.line = 0;
        while (page.line < lines.size() - 1 && left > lines.get(page.line).length()) {
            left -= lines.get(page.line).length() + 1;
            page.line++;
        }
        page.column = left;
    }

    /** Has what is in the area told to its page, before anything takes its place. */
    private void stash() {
        final Page page = this.current();
        page.text = this.area.text();
        page.rich = this.area.rich();
        page.line = this.area.document().cursorLine();
        page.column = this.area.document().cursorCol();
        page.first = this.area.firstLine();
    }

    private void show(final Page page) {
        this.area.setPage(page.text, page.rich);
        this.area.document().setCursor(Math.min(page.line, this.area.document().lineCount() - 1), page.column);
        this.area.showFrom(page.first);
    }

    private void told(final String path, final boolean exists) {
        this.say((exists ? EditorTexts.OPENED : EditorTexts.NEW_FILE_NAMED).with(leaf(path)));
    }

    /** Does something that puts away the only page there is, once the player lets unsaved work on it go. */
    private void replacing(final Runnable what) {
        final DesktopState desktop = DesktopScreen.current();
        if (!this.current().dirty || desktop == null) {
            what.run();
            return;
        }
        desktop.notices().ask(ActiveDesktop.windowName(EditorApp.PROGRAM),
                GameText.resolve(EditorTexts.CHANGED_GO_ON.with(this.current().name)), what);
    }

    /** What a page holds now: the area's text for the page in front, its kept text for the others. */
    private String textOf(final Page page) {
        return page == this.current() ? this.area.text() : page.text;
    }

    private static Page read(final String path, final String name, final String content) {
        final Page page = new Page(path, name);
        // A page with no file yet holds its styles the same way, whatever it is called for now.
        final boolean styled = Rtf.is(content) && (isRich(name) || path.isEmpty());
        final Rtf.Page read = styled ? Rtf.read(content) : new Rtf.Page(content, RichText.of(content, TextStyle.PLAIN));
        page.text = read.text();
        page.rich = isRich(name) || path.isEmpty() ? read.rich() : null;
        page.opened = lines(read.text());
        page.saved = page.opened;
        return page;
    }

    private static boolean isRich(final String name) {
        return RICH.equals(FileOpeners.extensionOf(name));
    }

    private static List<String> lines(final String text) {
        return Arrays.asList(text.split("\n", -1));
    }

    private static String leaf(final String path) {
        final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }
}
