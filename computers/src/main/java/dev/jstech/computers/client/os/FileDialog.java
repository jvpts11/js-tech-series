/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.MkdirPayload;
import dev.jstech.computers.operation.payload.RenameFilePayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.core.client.gui.component.Breadcrumbs;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The system's own window for choosing a file, a folder, or where to save: the one every program
 * opens rather than each asking in its own way.
 *
 * <p>It reads the way the desktop's file dialogs read. On the left the places, the same the explorer
 * lists: the quick ones and the disks. Along the top the way back, forward and up, and the address as
 * crumbs that can be typed over. In the middle the folder's contents with the explorer's icons and
 * columns, folders first and only the files of the kind asked for. Along the bottom the name, the kind,
 * and the button that does what the window was opened for: Open, Save or Select Folder.
 *
 * <p>A program keeps one and opens it with what it wants and a callback. It comes up as a window of
 * its own over the program's, listed with the program on the panel, and holds the program until it
 * is answered or put away, the way an Open window holds the program that opened it. It is drawn with
 * the components the desktop's skin draws, so it wears the system's clothes on every desktop.
 */
public final class FileDialog implements IDesktopApp, CodeFileReplies.IReader {

    /** What the window is for, which decides its button, its filter and what a double click does. */
    public enum Mode { OPEN_FILE, OPEN_FOLDER, SAVE }

    /**
     * One entry of the kind list: what the kind is called and the extensions it shows, lower-case and
     * without the dot; none means every file.
     */
    public record Filter(Text name, List<String> extensions) {

        public Filter {
            extensions = List.copyOf(extensions);
        }

        /** Every file, whatever it is. */
        public static final Filter ALL = new Filter(FileDialogTexts.ALL_FILES.text(), List.of());

        /** Whether a file with {@code ext} is shown under this filter. */
        public boolean admits(final String ext) {
            return this.extensions.isEmpty() || this.extensions.contains(ext.toLowerCase(Locale.ROOT));
        }

        /** What the kind list says: the name with the patterns it shows, {@code Text (*.txt)}. */
        public Text label() {
            final StringBuilder patterns = new StringBuilder();
            for (int i = 0; i < this.extensions.size(); i++) {
                patterns.append(i > 0 ? ", " : "").append("*.").append(this.extensions.get(i));
            }
            return FileDialogTexts.FILTER.with(this.name, patterns.isEmpty() ? "*.*" : patterns.toString());
        }

        /** A filter for the extensions given, labelled with them. */
        public static Filter of(final Text name, final String... extensions) {
            return new Filter(name, List.of(extensions));
        }

        /** A filter for the extensions given, called by a sentence of the program that asks. */
        public static Filter of(final TextKey name, final String... extensions) {
            return of(name.text(), extensions);
        }

        /** One filter per language the machine knows, its sources by their extensions, then every file. */
        public static List<Filter> sources() {
            final List<Filter> out = new ArrayList<>();
            for (final IProgrammingLanguage language : JsComputersApi.languages().all()) {
                final List<String> extensions = new ArrayList<>(language.sourceExtensions());
                Collections.sort(extensions);
                out.add(of(Text.literal(language.displayName()), extensions.toArray(new String[0])));
            }
            out.add(ALL);
            return out;
        }
    }

    /** One row of the list: a file or folder here, or the way up. */
    private record Entry(String name, boolean up, DiskFilesPayload.WireFile file) {
    }

    /** One row of the places: what it says, its icon, and where it goes; a heading goes nowhere. */
    private record Place(String label, FileIcons.Kind icon, String target, boolean heading) {
    }

    /**
     * The content the window opens with: wide enough for the places and three columns, and smaller
     * than the windows of the programs that open it, so the program still shows around it.
     */
    private static final int W = 280;
    private static final int H = 190;
    /** A row holds a 16-pixel icon with a pixel to spare, and its words sit in the middle of it. */
    private static final int ROW_H = 17;
    private static final int TEXT_DY = 5;
    /** Where a row's name starts, clear of the icon in front of it. */
    private static final int NAME_DX = FileIcons.SIZE + 5;
    private static final int PLACES_W = 82;
    private static final int TYPE_W = 78;
    private static final int SIZE_W = 30;
    /** The width of the labels in front of the name and the kind: "File name:" has to fit. */
    private static final int LABEL_W = 54;
    /* The button that picks a folder, wide enough for its words in either language. */
    private static final int SELECT_W = 92;
    private static final int HISTORY_MAX = 32;
    /** The right button's menu over the list: as wide and its rows as tall as the file manager's. */
    private static final int MENU_W = 96;
    private static final int MENU_ITEM_H = 11;

    private final IHostAddress host;
    /** The program that opened this window, whose window it sits over and holds. */
    private final IDesktopApp owner;
    private final Panel root = new Panel();
    private final Button back;
    private final Button forward;
    private final Button up;
    private final Breadcrumbs address;
    private final TextField addressEdit;
    private final ListView<Place> places;
    private final ColumnHeader header;
    private final ListView<Entry> rows;
    private final Label nameLabel;
    private final TextField name;
    private final Label kindLabel;
    private final Dropdown kind;
    private final Button newFolder;
    private final Button primary;
    private final Button cancel;
    private final Label status;

    private OsSkin skin = OsSkin.fallback();
    private Mode mode = Mode.OPEN_FILE;
    private Text title = FileDialogTexts.OPEN.text();
    private List<Filter> filters = List.of(Filter.ALL);
    private int filter;
    private Consumer<String> onPick = path -> { };
    /** Whether the window is up on the desktop. */
    private boolean open;
    /** Whether the desktop is a Linux one, read from the skin: the Linux ones name their places differently. */
    private boolean posix;

    private String dir = "";
    private final List<DiskFilesPayload.WireFile> listed = new ArrayList<>();
    private final List<DiskFilesPayload.WireVolume> volumes = new ArrayList<>();
    private final List<String> backStack = new ArrayList<>();
    private final List<String> forwardStack = new ArrayList<>();
    private Text message = Text.EMPTY;
    /** The path Save was pressed on once and would replace, so a second press is the answer. */
    private String replacing = "";
    private long lastClickAt;
    private int lastClickRow = -1;
    /** The menu the right button opens over the list: a new folder here, and a new name for the row under it. */
    private final ContextMenu menu = new ContextMenu(MENU_W, MENU_ITEM_H);
    /** The box a row's new name is typed into, laid over the row's name while it is renamed. */
    private final TextField renameField;
    /** The path of the row being renamed, or empty while none is. */
    private String renaming = "";
    /** A folder just made here, whose name is taken in hand as soon as the listing shows it. */
    private String pendingRename = "";
    /** Where the content was last drawn, which the menu keeps inside. */
    private int contentX;
    private int contentY;
    private int contentW;
    private int contentH;

    public FileDialog(final IHostAddress host, final IDesktopApp owner) {
        this.host = host;
        this.owner = owner;
        this.back = this.root.add(new Button("<", this::goBack));
        this.forward = this.root.add(new Button(">", this::goForward));
        this.up = this.root.add(new Button("^", this::goUp));
        this.address = this.root.add(new Breadcrumbs(this::crumbs, this::go).setOnEmptyClick(this::startAddressEdit));
        this.addressEdit = this.root.add(new TextField(200).setOnEnter(this::goTyped).setRevertOnEscape(true)
                .setOnBlur(this::stopAddressEdit));
        this.addressEdit.setVisible(false);
        this.places = this.root.add(new ListView<>(this::places, ROW_H, this::drawPlace).setOnClick(this::onPlace));
        this.header = this.root.add(new ColumnHeader(List.of(GameText.resolve(FileDialogTexts.NAME_COLUMN),
                GameText.resolve(FileDialogTexts.TYPE_COLUMN), GameText.resolve(FileDialogTexts.SIZE_COLUMN)))
                .setSortable(false));
        this.rows = this.root.add(new ListView<>(this::entries, ROW_H, this::drawEntry).setOnClick(this::onRow));
        this.renameField = this.root.add(new TextField(64).setOnCommit(this::commitRename).setRevertOnEscape(true)
                .setOnBlur(this::endRename));
        this.renameField.setVisible(false);
        this.nameLabel = this.root.add(new Label(() -> GameText.resolve(this.mode == Mode.OPEN_FOLDER
                ? FileDialogTexts.FOLDER_LABEL : FileDialogTexts.FILE_NAME_LABEL), Label.Tone.DIM));
        this.name = this.root.add(new TextField(120).setOnEnter(value -> confirm()));
        this.kindLabel = this.root.add(new Label(() -> GameText.resolve(this.mode == Mode.SAVE
                ? FileDialogTexts.SAVE_AS_LABEL : FileDialogTexts.TYPE_LABEL), Label.Tone.DIM));
        // The kinds as a list to pick from, as a real file window has them, not a button stepping through them.
        this.kind = this.root.add(new Dropdown(List.of(this::filterLabel), () -> this.filter, this::chooseFilter,
                word -> word));
        this.newFolder = this.root.add(new Button(GameText.resolve(FileDialogTexts.NEW_FOLDER), this::makeFolder)
                .setLabelScale(0.85f));
        this.primary = this.root.add(new Button(() -> GameText.resolve(primaryLabel()), this::confirm)
                .setPrimary(true));
        this.cancel = this.root.add(new Button(GameText.resolve(FileDialogTexts.CANCEL), this::close));
        this.status = this.root.add(new Label(() -> GameText.resolve(statusText()), Label.Tone.DIM));
    }

    /* Opening it */

    /** Opens on {@code start} to pick a file of one of the {@code filters}' kinds; the path chosen goes to {@code onPick}. */
    public void openFile(final Text windowTitle, final String start, final List<Filter> filters,
                         final Consumer<String> onPick) {
        show(Mode.OPEN_FILE, windowTitle, start, filters, "", onPick);
    }

    /** Opens on {@code start} to pick a folder; the folder chosen goes to {@code onPick}. */
    public void openFolder(final Text windowTitle, final String start, final Consumer<String> onPick) {
        show(Mode.OPEN_FOLDER, windowTitle, start, List.of(Filter.ALL), "", onPick);
    }

    /** Opens on {@code start} to pick where to save, with {@code initialName} in the field; the path goes to {@code onPick}. */
    public void saveAs(final Text windowTitle, final String start, final String initialName,
                       final List<Filter> filters, final Consumer<String> onPick) {
        show(Mode.SAVE, windowTitle, start, filters, initialName, onPick);
    }

    private void show(final Mode what, final Text windowTitle, final String start, final List<Filter> kinds,
                      final String initialName, final Consumer<String> pick) {
        this.mode = what;
        this.title = windowTitle;
        this.filters = kinds == null || kinds.isEmpty() ? List.of(Filter.ALL) : List.copyOf(kinds);
        // Opening a file starts on every file, so nothing on the disk is hidden until a kind is picked.
        this.filter = what == Mode.OPEN_FILE ? allFiles() : filterFor(initialName);
        final List<Supplier<String>> labels = new ArrayList<>();
        for (final Filter one : this.filters) {
            labels.add(() -> GameText.resolve(one.label()));
        }
        this.kind.setOptions(labels);
        this.onPick = pick;
        this.message = Text.EMPTY;
        this.replacing = "";
        this.backStack.clear();
        this.forwardStack.clear();
        this.name.set(initialName == null ? "" : initialName);
        final int dot = this.name.edit().lastIndexOf('.');
        // Typing begins a name of one's own in place of the one offered, whose kind is kept.
        this.name.selectFirst(dot > 0 ? dot : this.name.edit().length());
        this.newFolder.setVisible(what != Mode.OPEN_FILE);
        if (!this.open) {
            this.open = true;
            ActiveDesktop.openDialogFor(this.owner, this);
        }
        // On a Unix a program that asks for no folder starts in the player's own, as they all do, not at the root.
        final boolean nowhere = start == null || start.isEmpty();
        request(!nowhere ? start : this.posix ? parentOf(FilesApp.desktopDirAt(this.host, false)) : "");
        this.root.focus(what == Mode.SAVE ? this.name : this.rows);
    }

    public boolean isOpen() {
        return this.open;
    }

    /** Puts the window away without an answer. */
    public void close() {
        if (!this.open) {
            return;
        }
        this.open = false;
        ActiveDesktop.closeDialog(this);
    }

    /** The folder the window is on, as the machine names it. */
    public String folder() {
        return this.dir;
    }

    /* Where it is */

    private void request(final String target) {
        // A longer path than a disk holds could not even be sent: writing it would drop the player from the game.
        if (target.length() > FsPaths.MAX_PATH_LENGTH) {
            this.message = FileDialogTexts.PATH_TOO_LONG.with(FsPaths.MAX_PATH_LENGTH);
            return;
        }
        if (this.mode == Mode.OPEN_FOLDER && !target.equals(this.dir)) {
            // The folder gone into is the one shown now; the name left over would be looked for inside it.
            this.name.set("");
        }
        this.dir = target;
        this.listed.clear();
        this.rows.setSelected(-1);
        this.replacing = "";
        CodeFileReplies.expectListing(this, target);
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(this.host, target));
    }

    /** Goes to {@code target}, remembering where it came from for the way back. */
    private void go(final String target) {
        if (target.equals(this.dir)) {
            request(target);
            return;
        }
        this.backStack.add(this.dir);
        if (this.backStack.size() > HISTORY_MAX) {
            this.backStack.remove(0);
        }
        this.forwardStack.clear();
        request(target);
    }

    private void goBack() {
        if (this.backStack.isEmpty()) {
            return;
        }
        this.forwardStack.add(this.dir);
        request(this.backStack.remove(this.backStack.size() - 1));
    }

    private void goForward() {
        if (this.forwardStack.isEmpty()) {
            return;
        }
        this.backStack.add(this.dir);
        request(this.forwardStack.remove(this.forwardStack.size() - 1));
    }

    private void goUp() {
        if (onMedia()) {
            final int slash = this.dir.indexOf('/');
            go(slash >= 0 ? this.dir.substring(0, slash) : "");
            return;
        }
        final int slash = this.dir.lastIndexOf('/');
        go(slash >= 0 ? this.dir.substring(0, slash) : "");
    }

    private boolean onMedia() {
        return this.dir.startsWith("media:");
    }

    private String mediaRoot() {
        final int slash = this.dir.indexOf('/');
        return slash >= 0 ? this.dir.substring(0, slash) : this.dir;
    }

    private String mediaRest() {
        final int slash = this.dir.indexOf('/');
        return slash >= 0 ? this.dir.substring(slash + 1) : "";
    }

    @Override
    public void onListing(final DiskFilesPayload listing) {
        if (!listing.dir().equals(this.dir)) {
            // A folder the window has left since it asked.
            return;
        }
        this.listed.clear();
        this.listed.addAll(listing.files());
        this.volumes.clear();
        // A drive with nothing in it holds nothing to open or save to.
        listing.volumes().stream().filter(v -> !v.noMedium()).forEach(this.volumes::add);
        this.rows.setScroll(0);
        // A folder made a moment ago is named at once, the way the file manager does it.
        if (!this.pendingRename.isEmpty()) {
            final List<Entry> shown = entries();
            for (int i = 0; i < shown.size(); i++) {
                if (!shown.get(i).up() && shown.get(i).name().equalsIgnoreCase(this.pendingRename)) {
                    startRename(i);
                    break;
                }
            }
            this.pendingRename = "";
        }
    }

    /* The places on the left */

    private List<Place> places() {
        final List<Place> out = new ArrayList<>();
        if (this.posix) {
            out.add(new Place(GameText.resolve(FileDialogTexts.PLACES), FileIcons.Kind.HOME, "", true));
            // Where this system keeps its people, which is not the same place on every Unix.
            final String desktopDir = FilesApp.desktopDirAt(this.host, false);
            out.add(new Place(GameText.resolve(FileDialogTexts.HOME), FileIcons.Kind.HOME, parentOf(desktopDir),
                    false));
            out.add(new Place(GameText.resolve(FileDialogTexts.DESKTOP), FileIcons.Kind.FOLDER, desktopDir, false));
            out.add(new Place(CodeWorkspace.HOME, FileIcons.Kind.FOLDER, CodeWorkspace.HOME, false));
            out.add(new Place(GameText.resolve(FileDialogTexts.DEVICES_HEADING), FileIcons.Kind.HOME, "", true));
            out.add(new Place(GameText.resolve(FileDialogTexts.ROOT), FileIcons.Kind.BIN, "", false));
        } else {
            final boolean seven = this.skin.form() == OsSkin.Form.AERO;
            out.add(new Place(GameText.resolve(seven ? FileDialogTexts.FAVORITES : FileDialogTexts.QUICK_ACCESS),
                    FileIcons.Kind.HOME, "", true));
            out.add(new Place(GameText.resolve(FileDialogTexts.DESKTOP), FileIcons.Kind.FOLDER,
                    FilesApp.desktopDirAt(this.host, true), false));
            out.add(new Place(CodeWorkspace.HOME, FileIcons.Kind.FOLDER, CodeWorkspace.HOME, false));
            out.add(new Place(GameText.resolve(seven ? FileDialogTexts.COMPUTER_HEADING
                    : FileDialogTexts.THIS_PC_HEADING), FileIcons.Kind.HOME, "", true));
            out.add(new Place(GameText.resolve(FileDialogTexts.LOCAL_DISK), FileIcons.Kind.BIN, "", false));
        }
        for (final DiskFilesPayload.WireVolume volume : this.volumes) {
            if (volume.removable()) {
                out.add(new Place(onDrive(GameText.resolve(volume.label()), letterOf(volume.key())), FileIcons.Kind.BIN,
                        volume.key(), false));
            }
        }
        return out;
    }

    private static String onDrive(final String label, final String letter) {
        return DrivePaths.onDrive(label, letter);
    }

    private static String parentOf(final String path) {
        return DrivePaths.parentOf(path);
    }

    private String letterOf(final String key) {
        return DrivePaths.letterOf(this.posix, this.volumes, key);
    }

    private void drawPlace(final GuiGraphics g, final UiContext ctx, final Place place, final int index,
                           final int x, final int y, final int width, final int height,
                           final boolean hovered, final boolean selected) {
        if (place.heading()) {
            Draw.text(g, ctx.font(), place.label(), x + 2, y + TEXT_DY, ctx.skin().dim());
            return;
        }
        final boolean here = place.target().equals(onMedia() ? mediaRoot() : this.dir);
        ctx.skin().listRow(g, x, y, width, height, hovered, here);
        FileIcons.draw(g, x + 2, y, place.icon(), this.skin.iconSet());
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), place.label(), width - NAME_DX - 3), x + NAME_DX,
                y + TEXT_DY, ctx.skin().listRowText(here));
    }

    private void onPlace(final int index, final int button, final double mx, final double my) {
        final List<Place> list = places();
        if (index >= 0 && index < list.size() && !list.get(index).heading()) {
            go(list.get(index).target());
        }
    }

    /* The address */

    private List<Breadcrumbs.Crumb> crumbs() {
        final List<Breadcrumbs.Crumb> out = new ArrayList<>();
        if (onMedia()) {
            final String root = mediaRoot();
            out.add(new Breadcrumbs.Crumb(GameText.resolve(this.posix ? FileDialogTexts.DEVICES
                    : FileDialogTexts.THIS_PC), ""));
            String label = GameText.resolve(DiskFilesPayload.REMOVABLE_DRIVE);
            for (final DiskFilesPayload.WireVolume volume : this.volumes) {
                if (volume.key().equals(root)) {
                    label = GameText.resolve(volume.label());
                }
            }
            out.add(new Breadcrumbs.Crumb(onDrive(label, letterOf(root)), root));
            String acc = root;
            for (final String seg : mediaRest().split("/")) {
                if (!seg.isEmpty()) {
                    acc = acc + "/" + seg;
                    out.add(new Breadcrumbs.Crumb(seg, acc));
                }
            }
            return out;
        }
        out.add(new Breadcrumbs.Crumb(this.posix ? "/" : GameText.resolve(FileDialogTexts.LOCAL_DISK), ""));
        String acc = "";
        for (final String seg : this.dir.split("/")) {
            if (!seg.isEmpty()) {
                acc = acc.isEmpty() ? seg : acc + "/" + seg;
                out.add(new Breadcrumbs.Crumb(seg, acc));
            }
        }
        return out;
    }

    private void startAddressEdit() {
        this.addressEdit.set(typedPath());
        this.addressEdit.setVisible(true);
        this.address.setVisible(false);
        this.root.focus(this.addressEdit);
    }

    private void stopAddressEdit() {
        this.addressEdit.setVisible(false);
        this.address.setVisible(true);
    }

    /** The folder the way a person types it: {@code C:\progs\}, {@code D:\support\}, or {@code /progs/} on Linux. */
    private String typedPath() {
        if (this.posix) {
            final String rest = onMedia() ? mediaRest() : this.dir;
            return "/" + rest + (rest.isEmpty() ? "" : "/");
        }
        if (onMedia()) {
            final String letter = letterOf(mediaRoot());
            final String rest = mediaRest();
            return (letter.isEmpty() ? "D:" : letter) + "\\" + rest.replace('/', '\\') + (rest.isEmpty() ? "" : "\\");
        }
        return "C:\\" + this.dir.replace('/', '\\') + (this.dir.isEmpty() ? "" : "\\");
    }

    /** Where a typed path leads, or null when it names a drive the machine does not have. */
    private String keyOf(final String typed) {
        String path = typed.trim().replace('\\', '/');
        String rootKey = "";
        if (path.length() >= 2 && path.charAt(1) == ':') {
            final String letter = path.substring(0, 2).toUpperCase(Locale.ROOT);
            path = path.substring(2);
            if (!letter.equals("C:")) {
                boolean found = false;
                for (final DiskFilesPayload.WireVolume volume : this.volumes) {
                    if (letterOf(volume.key()).equalsIgnoreCase(letter)) {
                        rootKey = volume.key();
                        found = true;
                    }
                }
                if (!found) {
                    return null;
                }
            }
        }
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return rootKey.isEmpty() ? path : (path.isEmpty() ? rootKey : rootKey + "/" + path);
    }

    /**
     * Where a path typed in the name field leads: from the folder the window is on, the way a person means
     * {@code notes\todo.txt}, unless it starts at a drive or at the top of one; null for a drive that is not there.
     */
    private String keyFrom(final String typed) {
        final String path = typed.trim().replace('\\', '/');
        if (path.startsWith("/") || path.length() >= 2 && path.charAt(1) == ':') {
            return keyOf(typed);
        }
        return FolderPaths.from(this.dir, path);
    }

    private void goTyped(final String typed) {
        stopAddressEdit();
        final String key = keyOf(typed);
        if (key == null) {
            this.message = FileDialogTexts.NO_SUCH_DRIVE.with(typed.trim());
            return;
        }
        go(key);
    }

    /* The list */

    /** The rows: the way up, then the folders here, then the files the kind admits. */
    private List<Entry> entries() {
        final List<Entry> out = new ArrayList<>();
        if (!this.dir.isEmpty()) {
            out.add(new Entry("..", true, null));
        }
        for (final DiskFilesPayload.WireFile file : this.listed) {
            if (file.directory() && !file.path().startsWith("media:")) {
                out.add(new Entry(leaf(file.path()), false, file));
            }
        }
        if (this.mode != Mode.OPEN_FOLDER) {
            for (final DiskFilesPayload.WireFile file : this.listed) {
                if (!file.directory() && !file.path().startsWith("media:") && !file.projectsItem()
                        && this.filters.get(this.filter).admits(file.ext())) {
                    out.add(new Entry(leaf(file.path()), false, file));
                }
            }
        }
        return out;
    }

    private static String leaf(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private void drawEntry(final GuiGraphics g, final UiContext ctx, final Entry entry, final int index,
                           final int x, final int y, final int width, final int height,
                           final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        final int nameX = this.header.columnX(0);
        final int typeX = this.header.columnX(1);
        final int sizeX = this.header.columnX(2);
        FileIcons.draw(g, nameX - NAME_DX + 2, y, entry.up() ? FileIcons.Kind.UP
                : FileIcons.kindOfPath(entry.file().path(), entry.file().directory()), this.skin.iconSet());
        final int textY = y + TEXT_DY;
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), entry.name(), typeX - nameX - 4), nameX, textY,
                ctx.skin().listRowText(selected));
        final String type = entry.up() ? GameText.resolve(FileDialogTexts.UP_ONE_LEVEL)
                : entry.file().directory() ? GameText.resolve(FileDialogTexts.FOLDER)
                : FilesApp.typeLabel(entry.file());
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(type, sizeX - typeX - 4), typeX, textY,
                selected ? ctx.skin().listRowText(true) : ctx.skin().dim());
        if (!entry.up() && !entry.file().directory()) {
            Draw.text(g, ctx.font(), GameText.resolve(FileDialogTexts.SIZE.with(entry.file().weight())), sizeX, textY,
                    selected ? ctx.skin().listRowText(true) : ctx.skin().dim());
        }
    }

    /** A click picks the row; a second click on it within a moment goes into a folder or takes a file. */
    private void onRow(final int index, final int button, final double mx, final double my) {
        final List<Entry> list = entries();
        // The right button opens the list's menu, on a row or on the empty part under the rows.
        if (button == 1) {
            openMenu(index >= 0 && index < list.size() ? index : -1, mx, my);
            return;
        }
        if (index < 0 || index >= list.size()) {
            return;
        }
        final Entry entry = list.get(index);
        final long now = System.currentTimeMillis();
        final boolean again = index == this.lastClickRow && now - this.lastClickAt < 350;
        this.lastClickAt = now;
        this.lastClickRow = index;
        if (!entry.up() && (this.mode != Mode.OPEN_FOLDER || entry.file().directory())) {
            this.name.set(entry.name());
            this.replacing = "";
        }
        if (!again) {
            return;
        }
        if (entry.up()) {
            goUp();
        } else if (entry.file().directory()) {
            go(entry.file().path());
        } else {
            confirm();
        }
    }

    /* The bottom row */

    private TextKey primaryLabel() {
        return switch (this.mode) {
            case OPEN_FILE -> FileDialogTexts.OPEN;
            case OPEN_FOLDER -> FileDialogTexts.SELECT_FOLDER;
            case SAVE -> this.replacing.isEmpty() ? FileDialogTexts.SAVE : FileDialogTexts.REPLACE;
        };
    }

    private Text statusText() {
        if (!this.message.isEmpty()) {
            return this.message;
        }
        final int count = entries().size() - (this.dir.isEmpty() ? 0 : 1);
        if (this.mode == Mode.OPEN_FOLDER) {
            final Entry picked = selectedEntry();
            return picked != null && picked.file() != null ? FileDialogTexts.PICKS.with(picked.name())
                    : FileDialogTexts.PICKS_THIS.text();
        }
        if (this.mode == Mode.SAVE) {
            return this.name.edit().isBlank() ? FileDialogTexts.TYPE_A_NAME.text()
                    : FileDialogTexts.WILL_BE_WRITTEN.with(shown(join(this.dir, this.name.edit().trim())));
        }
        return (count == 1 ? FileDialogTexts.ONE_ITEM : FileDialogTexts.ITEMS).with(count);
    }

    private Entry selectedEntry() {
        final List<Entry> list = entries();
        final int index = this.rows.selected();
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    /* The place of "All files" among the kinds, or the first kind when the program offers none for every file. */
    private int allFiles() {
        for (int i = 0; i < this.filters.size(); i++) {
            if (this.filters.get(i).extensions().isEmpty()) {
                return i;
            }
        }
        return 0;
    }

    private void chooseFilter(final int index) {
        this.filter = Math.max(0, Math.min(this.filters.size() - 1, index));
        this.rows.setSelected(-1);
    }

    /**
     * Makes a folder here with the next free name and takes its name in hand, as the file manager does: the window
     * stays where it is, so the folder can be named, then picked or gone into.
     */
    private void makeFolder() {
        String made = GameText.resolve(DesktopTexts.NEW_FOLDER);
        int n = 2;
        while (has(made)) {
            made = GameText.resolve(DesktopTexts.NEW_FOLDER_NUMBERED.with(n++));
        }
        PacketDistributor.sendToServer(new MkdirPayload(this.host, join(this.dir, made)));
        FilesApps.diskChanged();
        this.pendingRename = made;
        request(this.dir);
    }

    /* The list's menu at the pointer: a new folder here, and the row's new name when it was opened on a row. */
    private void openMenu(final int index, final double mx, final double my) {
        final List<ContextMenu.Item> items = new ArrayList<>();
        final List<Entry> list = entries();
        if (index >= 0 && !list.get(index).up()) {
            this.rows.setSelected(index);
            items.add(new ContextMenu.Item(GameText.resolve(DesktopTexts.RENAME), true, () -> startRename(index)));
        }
        items.add(new ContextMenu.Item(GameText.resolve(FileDialogTexts.NEW_FOLDER), true, this::makeFolder));
        this.menu.open(items, (int) mx, (int) my, this.contentX, this.contentY, this.contentW, this.contentH);
    }

    /* Lays the name box over the row's name and gives it the keyboard, the caret before the kind of file. */
    private void startRename(final int index) {
        final List<Entry> list = entries();
        if (index < 0 || index >= list.size() || list.get(index).up()) {
            return;
        }
        final Entry entry = list.get(index);
        this.rows.setSelected(index);
        this.renaming = entry.file().path();
        this.renameField.set(entry.name());
        final int dot = entry.name().lastIndexOf('.');
        this.renameField.selectFirst(dot > 0 && !entry.file().directory() ? dot : entry.name().length());
        this.renameField.setVisible(true);
        this.root.focus(this.renameField);
    }

    /* The name box committing: the row takes the new name, in the same folder. */
    private void commitRename(final String typed) {
        final String newName = typed.trim();
        if (this.renaming.isEmpty() || newName.isEmpty()) {
            return;
        }
        final String newPath = join(parentOf(this.renaming), newName);
        if (tooLong(newName, newPath)) {
            return;
        }
        if (!newPath.equals(this.renaming)) {
            PacketDistributor.sendToServer(new RenameFilePayload(this.host, this.renaming, newPath));
            FilesApps.diskChanged();
            request(this.dir);
        }
    }

    /* The name box gave up the keyboard, kept or not: it goes away. */
    private void endRename() {
        this.renaming = "";
        this.renameField.setVisible(false);
    }

    /* The name box over the name of the row being renamed, as the list stands this frame. */
    private void placeRenameField() {
        if (this.renaming.isEmpty()) {
            return;
        }
        final List<Entry> list = entries();
        for (int i = 0; i < list.size(); i++) {
            if (!list.get(i).up() && list.get(i).file().path().equals(this.renaming)) {
                final int[] row = this.rows.rowRect(i);
                final int nameX = this.header.columnX(0);
                this.renameField.setBounds(nameX - 2, row[1] + 2, this.header.columnX(1) - nameX - 2, ROW_H - 4);
                return;
            }
        }
    }

    private boolean has(final String fileName) {
        for (final DiskFilesPayload.WireFile file : this.listed) {
            if (leaf(file.path()).equalsIgnoreCase(fileName)) {
                return true;
            }
        }
        return false;
    }

    private static String join(final String dir, final String fileName) {
        return dir.isEmpty() ? fileName : dir + "/" + fileName;
    }

    /*
     * Whether a name or the path it makes is longer than a disk holds, saying so on the window when it is. The disk
     * would refuse it anyway; the point is that it is never sent, since a message longer than its cap is not cut on
     * the way but drops the player from the game.
     */
    private boolean tooLong(final String fileName, final String path) {
        if (fileName.length() > FsPaths.MAX_NAME_LENGTH) {
            this.message = FileDialogTexts.NAME_TOO_LONG.with(FsPaths.MAX_NAME_LENGTH);
            return true;
        }
        if (path.length() > FsPaths.MAX_PATH_LENGTH) {
            this.message = FileDialogTexts.PATH_TOO_LONG.with(FsPaths.MAX_PATH_LENGTH);
            return true;
        }
        return false;
    }

    /** The path the way the desktop shows it, for the status line. */
    /* A path the way the system writes it: on a removable drive at that drive's letter, never its inner name. */
    private String shown(final String path) {
        final boolean media = path.startsWith("media:");
        final int slash = path.indexOf('/');
        final String root = !media ? "" : slash < 0 ? path : path.substring(0, slash);
        final String rest = !media ? path : slash < 0 ? "" : path.substring(slash + 1);
        if (this.posix) {
            return "/" + rest;
        }
        final String letter = media ? letterOf(root) : "C:";
        return (letter.isEmpty() ? "D:" : letter) + "\\" + rest.replace('/', '\\');
    }

    /**
     * Does what the window was opened for with what is typed or picked: a file that is here, a folder
     * here or the one the window is on, or a name to save under. A typed name with a folder in front
     * goes there first, the way every file dialog takes a path in its name field.
     */
    private void confirm() {
        final String typed = this.name.edit().trim();
        if (this.mode == Mode.OPEN_FOLDER) {
            final Entry picked = selectedEntry();
            if (picked != null && picked.file() != null && picked.file().directory()) {
                finish(picked.file().path());
            } else if (typed.isEmpty()) {
                finish(this.dir);
            } else {
                confirmFolder(typed);
            }
            return;
        }
        if (typed.isEmpty()) {
            this.message = FileDialogTexts.TYPE_OR_PICK.text();
            return;
        }
        if (typed.contains("/") || typed.contains("\\") || typed.contains(":")) {
            final String key = keyFrom(typed);
            if (key == null) {
                this.message = FileDialogTexts.NO_SUCH_DRIVE.with(typed);
                return;
            }
            if (typed.endsWith("/") || typed.endsWith("\\") || typed.endsWith("..")) {
                // It ends in a folder, whatever is called that beside it: the window goes there.
                this.name.set("");
                go(key);
                return;
            }
            final int slash = key.lastIndexOf('/');
            final String folder = slash >= 0 ? key.substring(0, slash) : "";
            final String fileName = slash >= 0 ? key.substring(slash + 1) : key;
            if (!folder.equals(this.dir)) {
                // A whole path names the file: it is saved or opened there at once, as a real dialog does; a path
                // that ends in a folder goes to that folder.
                if (fileName.isEmpty()) {
                    go(folder);
                    return;
                }
                final String named = this.mode == Mode.SAVE ? withKind(fileName) : fileName;
                if (!tooLong(named, join(folder, named))) {
                    finish(join(folder, named));
                }
                return;
            }
        }
        final String leaf = leaf(typed.replace('\\', '/'));
        for (final DiskFilesPayload.WireFile file : this.listed) {
            if (file.directory() && leaf(file.path()).equalsIgnoreCase(leaf)) {
                this.name.set("");
                go(file.path());
                return;
            }
        }
        final String fileName = this.mode == Mode.SAVE ? withKind(leaf) : leaf;
        final String path = join(this.dir, fileName);
        if (tooLong(fileName, path)) {
            return;
        }
        if (this.mode == Mode.OPEN_FILE) {
            if (!has(fileName)) {
                this.message = FileDialogTexts.NOT_FOUND.with(fileName);
                return;
            }
            finish(path);
            return;
        }
        if (has(fileName) && !path.equals(this.replacing)) {
            this.replacing = path;
            this.message = FileDialogTexts.EXISTS.with(fileName);
            return;
        }
        finish(path);
    }

    /*
     * Picks the folder typed in the name field, once it is known to be there: the folder it is in is listed again for
     * that, since the window only knows what is in the one it shows. One that is nowhere is said so, and stays open.
     */
    private void confirmFolder(final String typed) {
        final String key = keyFrom(typed);
        if (key == null) {
            this.message = FileDialogTexts.NO_SUCH_DRIVE.with(typed);
            return;
        }
        if (tooLong(leaf(key), key)) {
            return;
        }
        final int slash = key.lastIndexOf('/');
        if (slash < 0 && (key.isEmpty() || key.startsWith("media:"))) {
            // A drive's own top is always there.
            finish(key);
            return;
        }
        final String parent = slash < 0 ? "" : key.substring(0, slash);
        CodeFileReplies.expectListing(new CodeFileReplies.IReader() {
            @Override
            public void onListing(final DiskFilesPayload listing) {
                folderFound(key, listing.files());
            }
        }, parent);
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(this.host, parent));
    }

    /* What the folder a typed one is in holds: the typed one picked when it is there. */
    private void folderFound(final String key, final List<DiskFilesPayload.WireFile> beside) {
        if (!this.open) {
            return;
        }
        for (final DiskFilesPayload.WireFile file : beside) {
            if (file.directory() && file.path().equalsIgnoreCase(key)) {
                finish(file.path());
                return;
            }
        }
        this.message = FileDialogTexts.NOT_FOUND.with(shown(key));
    }

    private void finish(final String path) {
        close();
        this.onPick.accept(path);
    }

    /*
     * The kind the window starts on: the first that shows the kind of the name the program offers, else every file,
     * as a save window opens on the type of the document it saves. Starting on the first kind regardless saved the
     * Editor's untitled.txt as untitled.txt.sgs, the first language's sources being the first kind listed.
     */
    private int filterFor(final String offered) {
        final int dot = offered == null ? -1 : offered.lastIndexOf('.');
        if (dot <= 0) {
            return 0;
        }
        final String kind = offered.substring(dot + 1);
        for (int i = 0; i < this.filters.size(); i++) {
            if (!this.filters.get(i).extensions().isEmpty() && this.filters.get(i).admits(kind)) {
                return i;
            }
        }
        for (int i = 0; i < this.filters.size(); i++) {
            if (this.filters.get(i).extensions().isEmpty()) {
                return i;
            }
        }
        return 0;
    }

    /*
     * The name a file is saved under: as typed when it ends in a kind the chosen filter shows, else with the filter's
     * first kind after it, as every save dialog does; a picture saved as "house" is "house.pix". Without it the file had
     * no kind, so no program would open it and Open with offered the Editor alone.
     */
    private String withKind(final String typed) {
        final Filter chosen = this.filters.get(this.filter);
        if (chosen.extensions().isEmpty()) {
            return typed;
        }
        final int dot = typed.lastIndexOf('.');
        if (dot > 0 && chosen.admits(typed.substring(dot + 1))) {
            return typed;
        }
        return typed + "." + chosen.extensions().getFirst();
    }

    /* The window */

    private void layout(final int cx, final int cy, final int cw, final int ch) {
        final int x = cx + 1;
        final int w = cw - 2;
        int y = cy + 1;
        this.back.setBounds(x, y, 11, 11);
        this.forward.setBounds(x + 13, y, 11, 11);
        this.up.setBounds(x + 26, y, 11, 11);
        this.address.setBounds(x + 40, y, w - 40, 11);
        this.addressEdit.setBounds(x + 40, y, w - 40, 11);
        y += 14;
        final boolean makes = this.mode != Mode.OPEN_FILE;
        /*
         * Frames 7 and 10 keep New folder on a command bar of its own under the address, the way their explorer
         * does; the other desktops keep it beside the kind of file.
         */
        final boolean commandBar = makes && (this.skin.form() == OsSkin.Form.AERO
                || this.skin.form() == OsSkin.Form.METRO);
        if (commandBar) {
            this.newFolder.setBounds(x, y, 56, 11);
            y += 13;
        }
        final int bottom = cy + ch - 1;
        final int listH = bottom - y - 42;
        this.places.setBounds(x, y, PLACES_W, listH);
        final int lx = x + PLACES_W + 3;
        final int lw = w - PLACES_W - 3;
        this.header.setBounds(lx, y, lw, 10);
        this.header.setColumnX(lx + NAME_DX, lx + lw - SIZE_W - TYPE_W, lx + lw - SIZE_W);
        this.rows.setBounds(lx, y + 10, lw, listH - 10);
        placeRenameField();
        y += listH + 3;
        final int primaryW = this.mode == Mode.OPEN_FOLDER ? SELECT_W : 38;
        final int buttonsW = primaryW + 4 + 38;
        final int right = cx + cw - 1;
        this.nameLabel.setBounds(x, y + 2, LABEL_W, 9);
        this.name.setBounds(x + LABEL_W, y, w - LABEL_W - buttonsW - 4, 11);
        this.primary.setBounds(right - 38 - 4 - primaryW, y, primaryW, 11);
        this.cancel.setBounds(right - 38, y, 38, 11);
        y += 13;
        /*
         * The kind takes the whole second row: its label is the longest thing here. A window that can
         * make a folder keeps that button at the row's right end instead.
         */
        this.kindLabel.setBounds(x, y + 2, LABEL_W, 9);
        this.kindLabel.setVisible(this.mode != Mode.OPEN_FOLDER);
        this.kind.setBounds(x + LABEL_W, y, w - LABEL_W - (makes && !commandBar ? 56 : 0), 11);
        this.kind.setVisible(this.mode != Mode.OPEN_FOLDER);
        if (!commandBar) {
            this.newFolder.setBounds(this.mode == Mode.OPEN_FOLDER ? x + LABEL_W : right - 52, y, 52, 11);
        }
        this.newFolder.setVisible(makes);
        y += 13;
        this.status.setBounds(x, y, w, 9);
    }

    @Override
    public String title() {
        return GameText.resolve(this.title);
    }

    @Override
    public int defaultWidth() {
        return W + 8;
    }

    @Override
    public int defaultHeight() {
        return H + DesktopWindow.TITLE_H + 8;
    }

    @Override
    public int minWidth() {
        return 250;
    }

    @Override
    public int minHeight() {
        return 150;
    }

    @Override
    public void applySkin(final OsSkin value) {
        this.skin = value;
        /*
         * The desktop says which family it stands on. This used to be read off the look of the skin, which only
         * the two period desktops wear, so every other Unix desktop showed drive letters and a Local Disk.
         */
        this.posix = value.unixLike();
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        layout(x, y, width, height);
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        this.contentX = x;
        this.contentY = y;
        this.contentW = width;
        this.contentH = height;
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        this.root.renderClosed(g, ctx);
    }

    /* The Type list dropped down and the right-click menu, past the dialog's bottom edge when they run over it. */
    @Override
    public void renderPopups(final GuiGraphics g, final Font font, final int mouseX, final int mouseY,
                             final float partialTick) {
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        this.root.renderOverlay(g, ctx);
        this.menu.render(g, ctx);
    }

    /** Where the cursor was last drawn, so the wheel scrolls the list under it. */
    private int lastMouseX;
    private int lastMouseY;

    /** Escape puts the window away, the way it does in every file dialog. */
    @Override
    public boolean wantsEscape() {
        return true;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        // The list's menu takes the next click: on it, it does what it says; anywhere else it goes away.
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mx, my, button);
            return;
        }
        /*
         * A click on the address past its last crumb turns it into text; answered here rather than by
         * the trail, because the panel would then move the keyboard to what was clicked and take it
         * straight back off the field.
         */
        if (!this.addressEdit.visible() && this.address.contains(mx, my) && this.address.crumbAt(mx) == null
                && button == 0) {
            startAddressEdit();
            return;
        }
        this.message = Text.EMPTY;
        this.root.mouseClicked(mx, my, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        this.root.mouseDragged(mx, my, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        this.root.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return this.root.mouseScrolled(this.lastMouseX, this.lastMouseY, delta);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.menu.isOpen()) {
            this.menu.keyPressed(key, scanCode, modifiers);
            return true;
        }
        // A name being typed into a row takes Enter, Escape and Backspace for itself.
        if (this.renameField.isFocused()) {
            this.root.keyPressed(key, scanCode, modifiers);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && !this.addressEdit.isFocused()) {
            close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER && !this.name.isFocused() && !this.addressEdit.isFocused()) {
            final Entry picked = selectedEntry();
            if (picked != null && (picked.up() || picked.file().directory())) {
                if (picked.up()) {
                    goUp();
                } else {
                    go(picked.file().path());
                }
                return true;
            }
            confirm();
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !this.name.isFocused() && !this.addressEdit.isFocused()) {
            goUp();
            return true;
        }
        this.root.keyPressed(key, scanCode, modifiers);
        return true;
    }

    /** A file dialog is there to be given a name. */
    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        this.root.charTyped(c);
        return true;
    }

    /** The window went away, answered or not: nothing it was waiting for is for it any more. */
    @Override
    public void onClosed() {
        this.open = false;
        CodeFileReplies.forget(this);
    }

    /** Puts the window away and stops listening, as the program that owns it does when it closes. */
    public void release() {
        close();
        CodeFileReplies.forget(this);
    }

    /* What a test reads and drives */

    /** The names the list shows, in order. */
    public List<String> rowNames() {
        final List<String> out = new ArrayList<>();
        for (final Entry entry : entries()) {
            out.add(entry.name());
        }
        return out;
    }

    /** The desktop-local centre of the row called {@code rowName}, where a test clicks it; null when absent. */
    public int[] rowPoint(final String rowName) {
        final List<Entry> list = entries();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).name().equals(rowName)) {
                return this.rows.rowCenter(i);
            }
        }
        return null;
    }

    /** The desktop-local centre of the window's Cancel. */
    public int[] cancelPoint() {
        return this.cancel.center();
    }

    /** The desktop-local centre of the name's field, for a click to write in it. */
    public int[] namePoint() {
        return this.name.center();
    }

    /** The desktop-local centre of the window's main button. */
    public int[] primaryPoint() {
        return this.primary.center();
    }

    /** What the name field holds. */
    public String typedName() {
        return this.name.edit();
    }

    /** Puts a name in the field, as typing it would. */
    public void setName(final String value) {
        this.name.set(value);
    }

    /** The window's kind filter as shown. */
    public String filterLabel() {
        return GameText.resolve(this.filters.get(this.filter).label());
    }

    /** The bottom line's text, for a test to read what the window says. */
    public String statusLine() {
        return GameText.resolve(statusText());
    }
}
