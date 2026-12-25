/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.KnotActionPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.program.cli.Stamps;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Knot: the network's KnotHub, and a folder of this machine that is a working copy of one of its repositories.
 *
 * <p>The way the desktop client it imitates lays it out: the repository and its branch along the top, with Pull and
 * Refresh; down the left, the working copy's changes, each ticked to go into the next commit, and the summary and
 * description it goes with; or the history, a commit a row. On the right, what changed in the file picked, or what
 * the commit picked saved, as the tree of its folders. A machine with no working copy yet clones one from the hub,
 * makes a repository of a folder, or adds a folder that already is one.
 *
 * <p>A commit is read off this machine's own disk rather than sent as text, so what the hub keeps is what the
 * machine really holds; it goes to the hub at once, which is the only copy of the history there is.
 */
@PaletteHolder
public final class KnotApp implements IDesktopApp, CodeFileReplies.IReader {

    /* Every Knot window open, each on a working copy of its own. */
    private static final Set<KnotApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final Panel root = new Panel();
    private final FileDialog dialog;
    private final Button pullButton;
    private final Button refreshButton;
    private final TabStrip tabs;
    private final ListView<KnotStatePayload.Change> changes;
    private final ListView<KnotStatePayload.Commit> history;
    /* Held to what the request carries, so the window can never be handed more than the packet takes. */
    private final TextField summary = new TextField(KnotActionPayload.MAX_MESSAGE / 2);
    private final TextField description = new TextField(KnotActionPayload.MAX_MESSAGE / 2);
    private final Button commitButton;
    private final Button cloneButton;
    private final Button makeButton;
    private final Button addButton;
    private final ContextMenu repoMenu = new ContextMenu(130, 11);
    /* The window that clones a repository from the hub. */
    private final Popup clone = new Popup(GameText.resolve(KnotTexts.CLONE), 240, 150).setLayouter(this::layoutClone);
    private final TextField cloneFilter = new TextField(32);
    private final ListView<KnotStatePayload.Repo> cloneList;
    private final TextField clonePath = new TextField(KnotActionPayload.MAX_PATH);
    /** The files of the working copy left out of the next commit; every other changed file goes in. */
    private final Set<String> unticked = new HashSet<>();

    private OsSkin skin = OsSkin.fallback();
    private KnotStatePayload state = KnotStatePayload.none();
    /** The working copy: a folder of this machine's disk, empty while there is none. */
    private String folder = "";
    /** The file whose changes the right side shows, inside the working copy. */
    private String picked = "";
    /** The commit the history shows, 0 for none. */
    private int shown;
    /* Where the right side was last drawn, so the wheel scrolls what is under it. */
    private int diffScroll;
    private int headerBottom;
    private int repoRight;

    private static final int HEAD_H = 22;
    private static final int TAB_H = 11;
    private static final int ROW_H = 11;
    private static final int HISTORY_ROW_H = 19;
    private static final int LEFT_W = 112;
    private static final int BOX_H = 11;
    private static final int STATUS_H = 10;
    private static final int MARGIN = 4;
    private static final int TICK = 6;
    private static final int TREE_STEP = 8;
    private static final int TAB_CHANGES = 0;
    private static final int TAB_HISTORY = 1;
    /** Where the machine keeps the folders Knot has opened as working copies, newest first. */
    private static final String FOLDERS_FILE = "ProgramData/Knot/folders.txt";
    private static final int MOST_FOLDERS = 8;
    /**
     * Knot's own colours, {@code jsc:app/knot}: an added line's band and ink, a removed line's band and ink, a
     * repository whose server is away, the marks of a file that came new, changed, or went, and the letter on a mark.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/knot",
            new Colours(0xFFDCF5DE, 0xFF16621F, 0xFFFBDDDB, 0xFF8A1F18, 0xFFB4231F, 0xFF2E7D32, 0xFFB8860B,
                    0xFFB4231F, 0xFFFFFFFF));
    /** The working copies opened on each machine, as its file last said. */
    private static final Map<IHostAddress, List<String>> FOLDERS = HostMemory.ofAll();

    public KnotApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
        this.dialog = new FileDialog(host, this);
        this.pullButton = this.root.add(new Button(GameText.resolve(SocialTexts.PULL), this::pull));
        this.refreshButton = this.root.add(new Button(GameText.resolve(SocialTexts.REFRESH), this::look));
        this.tabs = this.root.add(new TabStrip(List.of(GameText.resolve(KnotTexts.CHANGES),
                GameText.resolve(KnotTexts.HISTORY))).fitToLabels(10).setUnderline(true));
        this.tabs.setOnSelect(tab -> {
            this.shown = tab == TAB_HISTORY && !this.state.log().commits().isEmpty()
                    ? this.state.log().commits().getFirst().number() : 0;
            this.picked = "";
            look();
        });
        this.changes = this.root.add(new ListView<>(() -> this.state.copy().changes(), ROW_H, this::drawChange)
                .setSelectable(true).setOnClick(this::onChange));
        this.history = this.root.add(new ListView<>(() -> this.state.log().commits(), HISTORY_ROW_H,
                this::drawCommit).setSelectable(true).setOnClick(this::onCommit));
        this.root.add(this.summary.setPlaceholder(GameText.resolve(KnotTexts.SUMMARY)));
        this.root.add(this.description.setPlaceholder(GameText.resolve(KnotTexts.DESCRIPTION)));
        this.commitButton = this.root.add(new Button(
                () -> GameText.resolve(KnotTexts.COMMIT_FILES.with(ticked().size())), this::commit).setPrimary(true));
        this.cloneButton = this.root.add(new Button(GameText.resolve(KnotTexts.CLONE), this::openClone)
                .setPrimary(true));
        this.makeButton = this.root.add(new Button(GameText.resolve(KnotTexts.MAKE), this::makeRepository));
        this.addButton = this.root.add(new Button(GameText.resolve(KnotTexts.ADD), this::addFolder));
        this.clone.add(this.cloneFilter.setPlaceholder(GameText.resolve(KnotTexts.FILTER)));
        this.cloneList = this.clone.add(new ListView<>(this::cloneRows, ROW_H + 2, this::drawRepo)
                .setSelectable(true).setOnClick((index, button, mx, my) -> pickClone(index)));
        this.clone.add(this.clonePath);
        this.clone.add(new Button(GameText.resolve(KnotTexts.CHOOSE), this::chooseClonePath));
        this.clone.add(new Button(GameText.resolve(StudioTexts.CANCEL), this.clone::close));
        this.clone.add(new Button(GameText.resolve(KnotTexts.CLONE_BUTTON), this::cloneNow).setPrimary(true));
        OPEN.add(this);
        readFolders();
        look();
    }

    /**
     * Takes the network's answer into the windows it is for: those of that computer on the working copy it asked
     * about. One window never shows, nor commits, what changed in another's.
     */
    public static void accept(final KnotStatePayload payload) {
        for (final KnotApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos()) && app.folder.equals(payload.asked())) {
                app.take(payload);
            }
        }
    }

    /*
     * The answer to what this window asked, or to a second one on the same folder: what changed and the history are
     * the same for both, and the commit and the file picked are each window's own.
     */
    private void take(final KnotStatePayload answer) {
        final String compared = answer.diff().file();
        if (answer.log().shown() == this.shown && (compared.isEmpty() || compared.equals(this.picked))) {
            this.state = answer;
            return;
        }
        this.state = new KnotStatePayload(answer.hub(), answer.copy(),
                new KnotStatePayload.Log(answer.log().commits(), this.state.log().shown(), this.state.log().files()),
                this.state.diff());
    }

    /* Asking */

    private void look() {
        send(KnotActionPayload.LOOK, this.picked, "", List.of());
    }

    private void send(final int action, final String file, final String message, final List<String> files) {
        PacketDistributor.sendToServer(new KnotActionPayload(this.host, this.monitorPos, action,
                new KnotActionPayload.Where("", this.folder), file, message, this.shown, files));
    }

    /* The changed files that go into the next commit: every one but those left out. */
    private List<String> ticked() {
        final List<String> out = new ArrayList<>();
        for (final KnotStatePayload.Change change : this.state.copy().changes()) {
            if (!this.unticked.contains(change.path())) {
                out.add(change.path());
            }
        }
        return out;
    }

    private void commit() {
        final List<String> files = ticked();
        final String said = this.summary.edit().trim();
        if (files.isEmpty() || said.isEmpty()) {
            return;
        }
        final String described = this.description.edit().trim();
        final String message = described.isEmpty() ? said : said + "\n\n" + described;
        send(KnotActionPayload.COMMIT, "", message.length() > KnotActionPayload.MAX_MESSAGE
                ? message.substring(0, KnotActionPayload.MAX_MESSAGE) : message, files);
        this.summary.set("");
        this.description.set("");
        this.picked = "";
    }

    private void pull() {
        send(KnotActionPayload.PULL, "", "", List.of());
        FilesApps.diskChanged();
    }

    /* The working copies */

    private void readFolders() {
        if (OffscreenDesktop.drawingFace()) {
            return;
        }
        CodeFileReplies.expectContent(this, FOLDERS_FILE);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, FOLDERS_FILE));
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        if (!FOLDERS_FILE.equals(path)) {
            return;
        }
        final List<String> read = new ArrayList<>();
        for (final String line : (exists ? content : "").split("\n")) {
            if (!line.isBlank() && read.size() < MOST_FOLDERS) {
                read.add(line.trim());
            }
        }
        FOLDERS.put(this.host, read);
        if (this.folder.isEmpty() && !read.isEmpty()) {
            useFolder(read.getFirst());
        }
    }

    /* Opens {@code chosen} as the working copy, and keeps it first among the machine's. */
    private void useFolder(final String chosen) {
        this.folder = chosen;
        // What the folder before it changed is not this one's to commit while the machine reads it.
        final KnotStatePayload none = KnotStatePayload.none();
        this.state = new KnotStatePayload(this.state.hub(), none.copy(), none.log(), none.diff());
        this.unticked.clear();
        this.picked = "";
        this.shown = 0;
        this.tabs.setSelected(TAB_CHANGES);
        final List<String> known = new ArrayList<>(FOLDERS.getOrDefault(this.host, List.of()));
        known.remove(chosen);
        known.addFirst(chosen);
        while (known.size() > MOST_FOLDERS) {
            known.removeLast();
        }
        FOLDERS.put(this.host, known);
        FileSaves.sendUnheard(this.host, FOLDERS_FILE, String.join("\n", known) + "\n");
        look();
    }

    private void makeRepository() {
        this.dialog.openFolder(KnotTexts.PICK_FOLDER.text(), CodeWorkspace.HOME, chosen -> {
            this.folder = chosen;
            send(KnotActionPayload.MAKE, "", "", List.of());
            useFolder(chosen);
        });
    }

    private void addFolder() {
        this.dialog.openFolder(KnotTexts.PICK_FOLDER.text(), CodeWorkspace.HOME, this::useFolder);
    }

    /* The menu under the repository's name: the machine's working copies, then cloning another. */
    private List<ContextMenu.Item> repoItems() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final String known : FOLDERS.getOrDefault(this.host, List.of())) {
            out.add(new ContextMenu.Item(GameText.resolve(KnotTexts.REPOSITORY_AT.with(leafOf(known),
                    shownPath(known))), true, () -> useFolder(known)));
        }
        out.add(ContextMenu.Item.separator());
        out.add(new ContextMenu.Item(GameText.resolve(KnotTexts.OTHER_REPOSITORY), true, this::openClone));
        out.add(new ContextMenu.Item(GameText.resolve(KnotTexts.ADD), true, this::addFolder));
        return out;
    }

    /* Cloning */

    private void openClone() {
        this.cloneFilter.set("");
        this.cloneList.setSelected(-1);
        this.clonePath.set("");
        this.clone.open();
        look();
    }

    private List<KnotStatePayload.Repo> cloneRows() {
        final String typed = this.cloneFilter.edit().trim().toLowerCase(Locale.ROOT);
        final List<KnotStatePayload.Repo> out = new ArrayList<>();
        for (final KnotStatePayload.Repo repo : this.state.hub().repos()) {
            if (typed.isEmpty() || (repo.owner() + "/" + repo.name()).toLowerCase(Locale.ROOT).contains(typed)) {
                out.add(repo);
            }
        }
        return out;
    }

    private void pickClone(final int index) {
        final List<KnotStatePayload.Repo> rows = cloneRows();
        if (index >= 0 && index < rows.size()) {
            this.clonePath.set(shownPath(CodeWorkspace.HOME + "/" + rows.get(index).name()));
        }
    }

    /*
     * Choose picks the folder the clone goes in, and the local path is a folder of the repository's name inside it,
     * as GitHub Desktop's is: the working copy is known by its folder's name, so it must be the repository's.
     */
    private void chooseClonePath() {
        this.dialog.openFolder(KnotTexts.PICK_FOLDER.text(), CodeWorkspace.HOME, chosen -> {
            final List<KnotStatePayload.Repo> rows = cloneRows();
            final int index = this.cloneList.selected();
            final String repo = index >= 0 && index < rows.size() ? rows.get(index).name() : "";
            final String parent = typedPath(chosen);
            this.clonePath.set(shownPath(repo.isEmpty() || leafOf(parent).equals(repo) ? parent
                    : parent.isEmpty() ? repo : parent + "/" + repo));
        });
    }

    private void cloneNow() {
        final List<KnotStatePayload.Repo> rows = cloneRows();
        final int index = this.cloneList.selected();
        final String typed = typedPath(this.clonePath.edit());
        if (index < 0 || index >= rows.size() || typed.isEmpty()) {
            return;
        }
        // A working copy is known by its folder's name, so a path that names another folder is the one it goes in.
        final String repo = rows.get(index).name();
        final String path = leafOf(typed).equals(repo) ? typed : typed + "/" + repo;
        this.clone.close();
        PacketDistributor.sendToServer(new KnotActionPayload(this.host, this.monitorPos, KnotActionPayload.CLONE,
                new KnotActionPayload.Where(repo, path), "", "", 0, List.of()));
        FilesApps.diskChanged();
        useFolder(path);
    }

    /* A folder of the disk as a person reads it, C:\progs\farm, from the path it is kept by, progs/farm. */
    private static String shownPath(final String path) {
        return "C:\\" + path.replace('/', '\\');
    }

    /* The path a folder is kept by, from what a person typed: a drive letter and backslashes taken off. */
    private static String typedPath(final String typed) {
        String path = typed.trim().replace('\\', '/');
        if (path.length() >= 2 && path.charAt(1) == ':') {
            path = path.substring(2);
        }
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private static String leafOf(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    /* Rows */

    private void drawChange(final GuiGraphics g, final UiContext ctx, final KnotStatePayload.Change change,
                            final int index, final int x, final int y, final int width, final int height,
                            final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        // The tick: filled while the file goes into the next commit.
        final boolean in = !this.unticked.contains(change.path());
        g.fill(x + 2, y + 2, x + 2 + TICK, y + 2 + TICK, ctx.skin().edge());
        g.fill(x + 3, y + 3, x + 1 + TICK, y + 1 + TICK, in ? ctx.skin().accent() : ctx.skin().fieldBg());
        final String mark = markOf(change.kind());
        final int markW = ctx.font().width(mark) + 4;
        g.fill(x + width - markW - 2, y + 1, x + width - 2, y + height - 1, colourOf(change.kind()));
        Draw.text(g, ctx.font(), mark, x + width - markW, y + 2, PALETTE.get().markInk());
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(change.path().replace('/', '\\'),
                width - TICK - markW - 10), x + TICK + 5, y + 2, ctx.skin().listRowText(selected));
    }

    private void onChange(final int index, final int button, final double mx, final double my) {
        final List<KnotStatePayload.Change> rows = this.state.copy().changes();
        if (index < 0 || index >= rows.size()) {
            return;
        }
        final String path = rows.get(index).path();
        // A click on the tick takes the file in or out of the commit; anywhere else shows what changed in it.
        if (mx < this.changes.x() + TICK + 4) {
            if (!this.unticked.remove(path)) {
                this.unticked.add(path);
            }
            return;
        }
        this.picked = path;
        this.diffScroll = 0;
        look();
    }

    private void drawCommit(final GuiGraphics g, final UiContext ctx, final KnotStatePayload.Commit commit,
                            final int index, final int x, final int y, final int width, final int height,
                            final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected || commit.number() == this.shown);
        final String title = firstLine(commit.message());
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(title, width - 6), x + 3, y + 1,
                ctx.skin().listRowText(selected));
        final String files = GameText.resolve(KnotTexts.FILES.with(commit.files()));
        final String who = GameText.resolve(KnotTexts.COMMIT_LINE.with(commit.author(), Stamps.of(commit.at())));
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(who, width - ctx.font().width(files) - 12), x + 3,
                y + 10, ctx.skin().dim());
        Draw.text(g, ctx.font(), files, x + width - 3 - ctx.font().width(files), y + 10, ctx.skin().dim());
    }

    private void onCommit(final int index, final int button, final double mx, final double my) {
        final List<KnotStatePayload.Commit> rows = this.state.log().commits();
        if (index >= 0 && index < rows.size()) {
            this.shown = rows.get(index).number();
            this.picked = "";
            look();
        }
    }

    private void drawRepo(final GuiGraphics g, final UiContext ctx, final KnotStatePayload.Repo repo,
                          final int index, final int x, final int y, final int width, final int height,
                          final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        final String about = GameText.resolve(KnotTexts.COMMITS_ON.with(repo.commits(),
                "Day " + Stamps.day(repo.lastAt())));
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(repo.owner() + "/" + repo.name(),
                width - ctx.font().width(about) - 12), x + 4, y + 2, ctx.skin().listRowText(selected));
        Draw.text(g, ctx.font(), about, x + width - 4 - ctx.font().width(about), y + 2, ctx.skin().dim());
    }

    private static String markOf(final int kind) {
        return switch (kind) {
            case KnotStatePayload.Change.ADDED -> "A";
            case KnotStatePayload.Change.DELETED -> "D";
            default -> "M";
        };
    }

    private static int colourOf(final int kind) {
        return switch (kind) {
            case KnotStatePayload.Change.ADDED -> PALETTE.get().addedMark();
            case KnotStatePayload.Change.DELETED -> PALETTE.get().deletedMark();
            default -> PALETTE.get().modifiedMark();
        };
    }

    private static String firstLine(final String message) {
        final int end = message.indexOf('\n');
        return end < 0 ? message : message.substring(0, end);
    }

    /* The window */

    @Override
    public void onClosed() {
        OPEN.remove(this);
        this.dialog.release();
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        look();
    }

    @Override
    public String title() {
        return this.folder.isEmpty() ? ProgramClient.nameOf("knot")
                : ProgramClient.nameOf("knot") + " - " + leafOf(this.folder);
    }

    @Override
    public int defaultWidth() {
        return 300;
    }

    @Override
    public int defaultHeight() {
        return 200;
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
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        final boolean empty = this.folder.isEmpty();
        for (final UiComponent part : List.of(this.pullButton, this.refreshButton, this.tabs, this.changes,
                this.history, this.summary, this.description, this.commitButton)) {
            part.setVisible(!empty);
        }
        for (final UiComponent part : List.of(this.cloneButton, this.makeButton, this.addButton)) {
            part.setVisible(empty);
        }
        if (empty) {
            drawEmpty(g, font, x, y, width);
        } else {
            drawHeader(g, font, x, y, width);
            layoutLeft(x, y + HEAD_H, height - HEAD_H - STATUS_H);
            final int rightX = x + LEFT_W + 1;
            final int rightW = width - LEFT_W - 1;
            final int bodyY = y + HEAD_H;
            final int bodyH = height - HEAD_H - STATUS_H;
            g.fill(x + LEFT_W, bodyY, x + LEFT_W + 1, bodyY + bodyH, this.skin.edge());
            if (this.tabs.selected() == TAB_HISTORY) {
                drawCommitDetail(g, font, rightX, bodyY, rightW, bodyH);
            } else {
                drawDiff(g, font, rightX, bodyY, rightW, bodyH);
            }
        }
        this.root.render(g, ctx);
        drawStatus(g, font, x, y + height - STATUS_H, width);
        if (this.clone.isOpen()) {
            this.clone.renderIn(g, ctx, x, y, width, height);
        }
        this.repoMenu.render(g, ctx);
    }

    private void drawEmpty(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        Draw.text(g, font, GameText.resolve(KnotTexts.NO_REPOSITORY), x + MARGIN * 3, y + MARGIN * 3,
                this.skin.text());
        int by = y + MARGIN * 3 + 16;
        // As wide as the longest of the three says, so none of them is cut, as far as the window goes.
        int widest = 0;
        for (final Button button : List.of(this.cloneButton, this.makeButton, this.addButton)) {
            widest = Math.max(widest, font.width(button.label()) + 16);
        }
        final int bw = Math.min(width - MARGIN * 6, Math.max(150, widest));
        for (final Button button : List.of(this.cloneButton, this.makeButton, this.addButton)) {
            button.setBounds(x + MARGIN * 3, by, bw, BOX_H + 1);
            by += BOX_H + 5;
        }
    }

    private void drawHeader(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        this.skin.panel(g, x, y, width, HEAD_H);
        Draw.text(g, font, GameText.resolve(KnotTexts.REPOSITORY), x + MARGIN, y + 2, this.skin.dim());
        final String named = GameText.resolve(KnotTexts.REPOSITORY_AT.with(leafOf(this.folder),
                shownPath(this.folder))) + "  v";
        final int nameW = Math.min(font.width(named), width / 2 - MARGIN * 2);
        Draw.text(g, font, font.plainSubstrByWidth(named, nameW), x + MARGIN, y + 11, this.skin.text());
        this.repoRight = x + MARGIN + nameW;
        this.headerBottom = y + HEAD_H;
        final int branchX = x + width / 2;
        g.fill(branchX - 4, y + 2, branchX - 3, y + HEAD_H - 2, this.skin.edge());
        Draw.text(g, font, GameText.resolve(KnotTexts.BRANCH), branchX, y + 2, this.skin.dim());
        Draw.text(g, font, GameText.resolve(KnotTexts.MAIN), branchX, y + 11, this.skin.text());
        final int refreshW = font.width(GameText.resolve(SocialTexts.REFRESH)) + 8;
        final int pullW = font.width(GameText.resolve(SocialTexts.PULL)) + 8;
        this.refreshButton.setBounds(x + width - MARGIN - refreshW, y + 5, refreshW, 12);
        this.pullButton.setBounds(x + width - MARGIN - refreshW - 3 - pullW, y + 5, pullW, 12);
        this.pullButton.setEnabled(this.state.hub().service().online());
    }

    private void layoutLeft(final int x, final int y, final int height) {
        this.tabs.setBounds(x, y, LEFT_W, TAB_H);
        final int listY = y + TAB_H + 10;
        final boolean onChanges = this.tabs.selected() == TAB_CHANGES;
        this.changes.setVisible(onChanges);
        this.summary.setVisible(onChanges);
        this.description.setVisible(onChanges);
        this.commitButton.setVisible(onChanges);
        this.history.setVisible(!onChanges);
        final int boxes = BOX_H * 3 + 8;
        this.changes.setBounds(x, listY, LEFT_W, Math.max(0, height - TAB_H - 10 - boxes - MARGIN));
        this.history.setBounds(x, y + TAB_H + 1, LEFT_W, Math.max(0, height - TAB_H - 1));
        final int boxY = y + height - boxes;
        this.summary.setBounds(x + MARGIN, boxY, LEFT_W - MARGIN * 2, BOX_H);
        this.description.setBounds(x + MARGIN, boxY + BOX_H + 3, LEFT_W - MARGIN * 2, BOX_H);
        this.commitButton.setBounds(x + MARGIN, boxY + BOX_H * 2 + 6, LEFT_W - MARGIN * 2, BOX_H);
        this.commitButton.setEnabled(!ticked().isEmpty() && !this.summary.edit().isBlank()
                && this.state.hub().service().online());
    }

    /* The file picked: its path, what happened to it, and its lines with the added and the removed marked. */
    private void drawDiff(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                          final int height) {
        if (this.tabs.selected() == TAB_CHANGES) {
            Draw.text(g, font, GameText.resolve(KnotTexts.CHANGED_FILES.with(this.state.copy().changes().size())),
                    x - LEFT_W + MARGIN - 1, y + TAB_H + 1, this.skin.dim());
        }
        final String file = this.state.diff().file();
        if (file.isEmpty()) {
            return;
        }
        Draw.text(g, font, font.plainSubstrByWidth(file.replace('/', '\\'), width - 60), x + MARGIN, y + 3,
                this.skin.text());
        final String kind = GameText.resolve(kindOf(file));
        Draw.text(g, font, kind, x + width - MARGIN - font.width(kind), y + 3, PALETTE.get().addedInk());
        final List<KnotStatePayload.DiffLine> lines = this.state.diff().lines();
        final int top = y + 14;
        final int rows = Math.max(0, (height - 14) / ROW_H);
        this.diffScroll = Math.max(0, Math.min(this.diffScroll, Math.max(0, lines.size() - rows)));
        for (int i = 0; i < rows && this.diffScroll + i < lines.size(); i++) {
            final KnotStatePayload.DiffLine line = lines.get(this.diffScroll + i);
            final int ry = top + i * ROW_H;
            final int band = switch (line.kind()) {
                case KnotStatePayload.DiffLine.ADDED -> PALETTE.get().added();
                case KnotStatePayload.DiffLine.REMOVED -> PALETTE.get().removed();
                default -> 0;
            };
            if (band != 0) {
                g.fill(x, ry, x + width, ry + ROW_H, band);
            }
            final int ink = switch (line.kind()) {
                case KnotStatePayload.DiffLine.ADDED -> PALETTE.get().addedInk();
                case KnotStatePayload.DiffLine.REMOVED -> PALETTE.get().removedInk();
                default -> this.skin.dim();
            };
            final String mark = switch (line.kind()) {
                case KnotStatePayload.DiffLine.ADDED -> "+";
                case KnotStatePayload.DiffLine.REMOVED -> "-";
                default -> " ";
            };
            final String number = String.valueOf(this.diffScroll + i + 1);
            Draw.text(g, font, number, x + MARGIN + 12 - font.width(number), ry + 1, this.skin.dim());
            Draw.text(g, font, font.plainSubstrByWidth(mark + line.text(), width - MARGIN * 2 - 18),
                    x + MARGIN + 16, ry + 1, ink);
        }
    }

    /* What the working copy did to the file shown, as its changes list says. */
    private TextKey kindOf(final String file) {
        for (final KnotStatePayload.Change change : this.state.copy().changes()) {
            if (change.path().equals(file)) {
                return change.kind() == KnotStatePayload.Change.ADDED ? KnotTexts.NEW_FILE
                        : change.kind() == KnotStatePayload.Change.DELETED ? KnotTexts.DELETED : KnotTexts.MODIFIED;
            }
        }
        return KnotTexts.MODIFIED;
    }

    /* The commit picked: what it says, who made it and when, and the tree of the files it saved. */
    private void drawCommitDetail(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                  final int height) {
        KnotStatePayload.Commit commit = null;
        for (final KnotStatePayload.Commit each : this.state.log().commits()) {
            if (each.number() == this.shown) {
                commit = each;
            }
        }
        if (commit == null) {
            return;
        }
        Draw.text(g, font, font.plainSubstrByWidth(firstLine(commit.message()), width - MARGIN * 2),
                x + MARGIN * 2, y + MARGIN * 2, this.skin.text());
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(KnotTexts.COMMITTED_ON.with(commit.author(),
                Stamps.of(commit.at()), commit.number())), width - MARGIN * 2), x + MARGIN * 2, y + MARGIN * 2 + 10,
                this.skin.dim());
        int ry = y + MARGIN * 2 + 24;
        final Set<String> drawnFolders = new HashSet<>();
        for (final KnotStatePayload.Change file : this.state.log().files()) {
            final String[] parts = file.path().split("/");
            String sofar = "";
            for (int depth = 0; depth < parts.length - 1 && ry < y + height - ROW_H; depth++) {
                sofar = sofar + parts[depth] + "/";
                if (drawnFolders.add(sofar)) {
                    Draw.text(g, font, "v " + parts[depth], x + MARGIN * 2 + depth * TREE_STEP, ry, this.skin.text());
                    ry += ROW_H;
                }
            }
            if (ry >= y + height - ROW_H) {
                break;
            }
            final int fx = x + MARGIN * 2 + (parts.length - 1) * TREE_STEP;
            final String name = parts[parts.length - 1];
            Draw.text(g, font, name, fx, ry, this.skin.text());
            Draw.text(g, font, markOf(file.kind()), fx + font.width(name) + 4, ry, colourOf(file.kind()));
            ry += ROW_H;
        }
    }

    private void drawStatus(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        this.skin.statusBar(g, x, y, width, STATUS_H);
        final KnotStatePayload.Service service = this.state.hub().service();
        // What the hub had to say about the last thing asked of it comes first: that is what was asked about.
        final String left = !service.note().isEmpty() ? GameText.resolve(service.note())
                : service.online() ? GameText.resolve(KnotTexts.HUB_ON.with(service.host()))
                : GameText.resolve(KnotTexts.OFFLINE);
        Draw.text(g, font, font.plainSubstrByWidth(left, width - MARGIN * 2), x + MARGIN, y + 1,
                service.online() ? this.skin.dim() : PALETTE.get().offline());
    }

    private void layoutClone(final Popup p) {
        final int x = p.x() + MARGIN;
        final int w = p.width() - MARGIN * 2;
        final List<UiComponent> c = p.children();
        int y = p.contentTop() + 12;
        this.cloneFilter.setBounds(x, y, w, BOX_H);
        y += BOX_H + 3;
        final int listH = Math.max(ROW_H, p.bottom() - y - BOX_H * 3 - 22);
        this.cloneList.setBounds(x, y, w, listH);
        y += listH + 12;
        this.clonePath.setBounds(x, y, w - 44, BOX_H);
        c.get(3).setBounds(x + w - 40, y, 40, BOX_H);
        final int by = p.bottom() - BOX_H - MARGIN;
        c.get(4).setBounds(p.right() - MARGIN - 84, by, 40, BOX_H);
        c.get(5).setBounds(p.right() - MARGIN - 40, by, 40, BOX_H);
    }

    /* Input */

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (this.clone.isOpen()) {
            this.clone.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.repoMenu.isOpen()) {
            this.repoMenu.mouseClicked(mouseX, mouseY, button);
            return;
        }
        // The repository's name is a drop-down: the machine's working copies, and the ways to another.
        if (!this.folder.isEmpty() && mouseY < this.headerBottom && mouseX < this.repoRight + 8
                && mouseY > this.headerBottom - HEAD_H + 9) {
            this.repoMenu.open(repoItems(), (int) mouseX, this.headerBottom, window.x(), window.y(), window.width(),
                    window.height());
            return;
        }
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        this.root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.diffScroll = Math.max(0, this.diffScroll - (int) Math.signum(delta));
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.clone.isOpen() || IDesktopApp.typingIn(this.root);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.clone.isOpen() ? this.clone.charTyped(c) : this.root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.clone.isOpen()) {
            return this.clone.keyPressed(key, scanCode, modifiers);
        }
        if (this.repoMenu.isOpen()) {
            return this.repoMenu.keyPressed(key, scanCode, modifiers);
        }
        return this.root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean wantsEscape() {
        return this.clone.isOpen() || this.repoMenu.isOpen();
    }

    /* For tests */

    /** Whether the network's KnotHub answered, which is what lets anything be committed. */
    public boolean online() {
        return this.state.hub().service().online();
    }

    /** How many commits the repository's history lists, for a test to read. */
    public int commitCount() {
        return this.state.log().commits().size();
    }

    /** How many files the working copy changed, for a test to read. */
    public int changeCount() {
        return this.state.copy().changes().size();
    }

    /** Opens {@code path} as the working copy, as Add a folder does once one is picked; for a test. */
    public void openWorkingCopy(final String path) {
        useFolder(path);
    }

    /** The desktop point in the middle of the summary's box, from the last frame drawn. */
    public int[] summaryPoint() {
        return this.summary.center();
    }

    /** The desktop point in the middle of the Commit button, from the last frame drawn. */
    public int[] commitPoint() {
        return this.commitButton.center();
    }

    /** Knot's colours, as the palette above names them. */
    private record Colours(int added, int addedInk, int removed, int removedInk, int offline, int addedMark,
                           int modifiedMark, int deletedMark, int markInk) {
    }
}
