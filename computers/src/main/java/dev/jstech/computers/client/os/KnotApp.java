/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.operation.payload.KnotActionPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Knot (computers/docs/design/programs.md): a repository in a folder of the machine, in a window. The bar says which,
 * on which branch, and what there is to send; the history has the branches drawn beside the commits, each with what it
 * changed; the changes are ticked and committed; and a file two branches changed is settled place by place.
 */
public final class KnotApp implements IDesktopApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final Panel root = new Panel();
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(130, 11);
    private final FileDialog dialog;
    private final TextField summary = new TextField(120);
    private final TextField description = new TextField(240);
    private final TextField first = new TextField(KnotActionPayload.MAX_PATH);
    private final TextField second = new TextField(KnotActionPayload.MAX_PATH);
    private final KnotSettle settle;
    /** The files left out of the next commit; every other changed file goes in. */
    private final Set<String> unticked = new HashSet<>();
    private OsSkin skin = OsSkin.fallback();
    private KnotStatePayload state;
    private String folder = "";
    private boolean onHistory = true;
    /* Whether its window was the one in front when it was last drawn. */
    private boolean inFront;
    private String shown = "";
    private String picked = "";
    private Asking asking = Asking.NOTHING;
    private int listScroll;
    private int lineScroll;
    private int mouseX;
    private int mouseY;
    /* Where the lines begin, so the wheel turns what is under it. */
    private int linesLeft;

    /** The windows open now, each told what its machine answers. */
    private static final Set<KnotApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    /** The repositories opened on each machine, as its file last said. */
    private static final Map<IHostAddress, List<String>> FOLDERS = HostMemory.ofAll();
    /** Where the machine keeps them, newest first. */
    private static final String FOLDERS_FILE = "ProgramData/Knot/folders.txt";
    private static final int MOST_FOLDERS = 8;
    private static final int BAR_H = 26;
    private static final int LIST_W = 196;
    private static final int TABS_H = 18;
    private static final int COMMIT_BOX_H = 58;
    private static final long MINUTE = 1000L / 60L;
    private static final long HOUR = 1000L;
    private static final long DAY = 24_000L;

    /** What the window asks for before it does something. */
    private enum Asking {
        NOTHING,
        CLONE,
        REMOTE,
        BRANCH
    }

    public KnotApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
        this.state = KnotStatePayload.none(host, "", Text.EMPTY);
        this.dialog = new FileDialog(host, this);
        this.root.add(this.summary.setPlaceholder(GameText.resolve(KnotTexts.SUMMARY)));
        this.root.add(this.description.setPlaceholder(GameText.resolve(KnotTexts.DESCRIPTION)));
        this.root.add(this.first);
        this.root.add(this.second);
        this.settle = new KnotSettle(this.root);
        this.summary.setOnEnter(typed -> this.commit());
        OPEN.add(this);
        this.readFolders();
    }

    /** Takes a machine's answer into the windows of it that are on that folder. */
    public static void accept(final KnotStatePayload payload) {
        for (final KnotApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos()) && app.folder.equals(payload.folder())) {
                app.take(payload);
            }
        }
    }

    /** Opens Knot on {@code desktop} about to clone what is at {@code address}, as a KnotHub's page asks. */
    static void clone(final DesktopState desktop, final String address) {
        desktop.opener().startProgram(Programs.KNOT.toString());
        for (final KnotApp app : List.copyOf(OPEN)) {
            if (app.host.equals(desktop.host()) && !OffscreenDesktop.drawingFace()) {
                app.put(Asking.CLONE, address, CodeWorkspace.HOME + "/" + leaf(address));
            }
        }
    }

    // for the tests

    /** Opens the repository in the folder {@code path}, as picking it in the menu does. */
    public void openRepository(final String path) {
        this.useFolder(path);
    }

    public KnotStatePayload state() {
        return this.state;
    }

    /** Where something is on the desktop, by its name in the window. */
    public int[] at(final String id) {
        final int[] at = this.hits.centre(id);
        return at == null ? new int[] {0, 0} : at;
    }

    /** Writes what the next commit says, as typing it does. */
    public void say(final String words) {
        this.summary.set(words);
    }

    // asking

    private void take(final KnotStatePayload answer) {
        // Whoever was on the newest commit goes on to the one made after it.
        final List<KnotStatePayload.Row> before = this.state.log().rows();
        final List<KnotStatePayload.Row> now = answer.log().rows();
        if (this.onHistory && !before.isEmpty() && !now.isEmpty() && this.shown.equals(before.getFirst().id())
                && !now.getFirst().id().equals(this.shown)) {
            this.shown = "";
            this.picked = "";
        }
        // Another window on the same folder may have asked: what is common is taken, what is each one's own is kept.
        final boolean mine = answer.log().shown().equals(this.shown) && (answer.lines().file().isEmpty()
                || answer.lines().file().equals(this.picked));
        this.state = mine ? answer : new KnotStatePayload(answer.hostPos(), answer.folder(), answer.there(),
                answer.note(), answer.place(), answer.files(), new KnotStatePayload.Log(answer.log().rows(),
                this.state.log().shown(), this.state.log().message(), this.state.log().files()), this.state.lines());
        this.settle.take(this.state.lines());
        this.unticked.retainAll(this.state.files().stream().map(KnotStatePayload.Change::path).toList());
        if (this.state.there() && this.shown.isEmpty() && this.onHistory && !this.state.log().rows().isEmpty()) {
            this.show(this.state.log().rows().getFirst().id());
        } else if (mine && this.picked.isEmpty() && !this.shown.isEmpty() && !this.state.log().files().isEmpty()) {
            this.pick(this.state.log().files().getFirst().path());
        }
        // While two branches are being brought together the first file to settle comes up by itself.
        if (!this.state.place().merging().isEmpty() && !this.settle.open()) {
            this.state.files().stream().filter(KnotStatePayload.Change::unsettled).findFirst().ifPresent(one -> {
                this.onHistory = false;
                this.shown = "";
                this.pick(one.path());
            });
        }
    }

    private void ask(final int action, final String... words) {
        if (!this.folder.isEmpty() && !OffscreenDesktop.drawingFace()) {
            PacketDistributor.sendToServer(new KnotActionPayload(this.host, this.monitorPos, action, this.folder,
                    this.shown, this.picked, List.of(words)));
        }
    }

    /** Has the machine do something that writes in the folder, and what shows files look again. */
    private void act(final int action, final String... words) {
        this.ask(action, words);
        FilesApps.diskChanged();
    }

    private void show(final String commit) {
        this.shown = commit;
        this.picked = "";
        this.lineScroll = 0;
        final KnotStatePayload.Log log = this.state.log();
        // The first file of a commit comes up with it, once the machine has said which it is.
        this.picked = log.shown().equals(commit) && !log.files().isEmpty() ? log.files().getFirst().path() : "";
        this.ask(KnotActionPayload.LOOK);
    }

    private void pick(final String path) {
        this.picked = path;
        this.lineScroll = 0;
        this.ask(KnotActionPayload.LOOK);
    }

    private void turn(final boolean history) {
        this.onHistory = history;
        this.listScroll = 0;
        if (history) {
            this.show(this.state.log().rows().isEmpty() ? "" : this.state.log().rows().getFirst().id());
        } else {
            this.shown = "";
            this.pick(this.state.files().isEmpty() ? "" : this.state.files().getFirst().path());
        }
    }

    private void commit() {
        final List<String> words = new ArrayList<>();
        final String said = this.summary.edit().strip();
        final String more = this.description.edit().strip();
        words.add(more.isEmpty() ? said : said + "\n\n" + more);
        this.state.files().stream().map(KnotStatePayload.Change::path).filter(path -> !this.unticked.contains(path))
                .forEach(words::add);
        if (said.isEmpty() || words.size() < 2) {
            return;
        }
        this.act(KnotActionPayload.COMMIT, words.toArray(String[]::new));
        this.summary.set("");
        this.description.set("");
        this.picked = "";
    }

    /** Keeps the file as it was settled; with it the last one, the merge is committed too. */
    private void keep() {
        final String text = this.settle.text();
        if (text == null) {
            return;
        }
        final boolean last = this.unsettled() <= 1;
        this.act(KnotActionPayload.SETTLE, this.settle.name(), text);
        this.settle.take(KnotStatePayload.Lines.NONE);
        this.picked = "";
        if (last) {
            this.act(KnotActionPayload.COMMIT, "");
            this.onHistory = true;
            this.shown = "";
        }
    }

    private int unsettled() {
        return (int) this.state.files().stream().filter(KnotStatePayload.Change::unsettled).count();
    }

    // which repository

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
        final List<String> read = (exists ? content : "").lines().map(String::strip).filter(line -> !line.isEmpty())
                .limit(MOST_FOLDERS).toList();
        FOLDERS.put(this.host, read);
        if (this.folder.isEmpty() && !read.isEmpty()) {
            this.useFolder(read.getFirst());
        }
    }

    private void useFolder(final String chosen) {
        this.folder = chosen;
        this.state = KnotStatePayload.none(this.host, chosen, Text.EMPTY);
        this.settle.take(KnotStatePayload.Lines.NONE);
        this.unticked.clear();
        this.picked = "";
        this.shown = "";
        this.listScroll = 0;
        this.onHistory = true;
        final List<String> known = new ArrayList<>(FOLDERS.getOrDefault(this.host, List.of()));
        known.remove(chosen);
        known.addFirst(chosen);
        final List<String> kept = known.stream().limit(MOST_FOLDERS).toList();
        FOLDERS.put(this.host, kept);
        FileSaves.sendUnheard(this.host, FOLDERS_FILE, String.join("\n", kept) + "\n");
        this.ask(KnotActionPayload.LOOK);
    }

    private void begin() {
        this.dialog.openFolder(KnotTexts.PICK_FOLDER.text(), CodeWorkspace.HOME, chosen -> {
            this.useFolder(chosen);
            this.act(KnotActionPayload.INIT);
        });
    }

    private void openOne() {
        this.dialog.openFolder(KnotTexts.PICK_FOLDER.text(), CodeWorkspace.HOME, this::useFolder);
    }

    private List<ContextMenu.Item> repositories() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final String known : FOLDERS.getOrDefault(this.host, List.of())) {
            out.add(ContextMenu.Item.ticked(leaf(known), "", known.equals(this.folder), true,
                    () -> this.useFolder(known)));
        }
        if (!out.isEmpty()) {
            out.add(ContextMenu.Item.separator());
        }
        out.add(item(KnotTexts.NEW_REPOSITORY, this::begin));
        out.add(item(KnotTexts.OPEN_REPOSITORY, this::openOne));
        out.add(item(KnotTexts.CLONE, () -> this.put(Asking.CLONE, "", CodeWorkspace.HOME + "/")));
        if (this.state.there()) {
            out.add(ContextMenu.Item.separator());
            out.add(item(KnotTexts.REMOTE, this::askRemote));
        }
        return out;
    }

    private List<ContextMenu.Item> branches() {
        final String mine = this.state.place().branch();
        final List<ContextMenu.Item> out = new ArrayList<>();
        final List<ContextMenu.Item> merges = new ArrayList<>();
        for (final String name : this.state.place().branches()) {
            out.add(ContextMenu.Item.ticked(name, "", name.equals(mine), true, () -> this.goTo(name)));
            if (!name.equals(mine)) {
                merges.add(new ContextMenu.Item(name, true, () -> this.act(KnotActionPayload.MERGE, name)));
            }
        }
        out.add(ContextMenu.Item.separator());
        out.add(item(KnotTexts.NEW_BRANCH, () -> this.put(Asking.BRANCH, "", "")));
        out.add(ContextMenu.Item.submenu(GameText.resolve(KnotTexts.MERGE_INTO.with(mine)), merges));
        return out;
    }

    private void goTo(final String branch) {
        this.shown = "";
        this.picked = "";
        this.act(KnotActionPayload.SWITCH, branch);
    }

    private static ContextMenu.Item item(final TextKey name, final Runnable does) {
        return new ContextMenu.Item(GameText.resolve(name), true, does);
    }

    // what it asks for first

    private void askRemote() {
        this.put(Asking.REMOTE, this.state.place().address(), "");
    }

    private void put(final Asking what, final String one, final String other) {
        this.asking = what;
        this.first.set(one);
        this.second.set(other);
        this.root.focus(this.first);
    }

    private void answered() {
        final String one = this.first.edit().strip();
        final Asking what = this.asking;
        if (one.isEmpty()) {
            return;
        }
        this.asking = Asking.NOTHING;
        switch (what) {
            case CLONE -> {
                final String into = this.second.edit().strip();
                this.useFolder(into.endsWith("/") ? into + leaf(one) : into);
                this.act(KnotActionPayload.CLONE, one);
            }
            case REMOTE -> this.act(KnotActionPayload.REMOTE, "origin", one);
            case BRANCH -> this.act(KnotActionPayload.BRANCH, one);
            case NOTHING -> {
            }
        }
    }

    // the window

    @Override
    public String title() {
        return this.settle.open() ? GameText.resolve(KnotTexts.SETTLE_TITLE.with(leaf(this.settle.name()),
                ProgramClient.nameOf("knot"))) : ProgramClient.nameOf("knot");
    }

    @Override
    public int defaultWidth() {
        return 486;
    }

    @Override
    public int defaultHeight() {
        return 304;
    }

    @Override
    public int minWidth() {
        return 380;
    }

    @Override
    public int minHeight() {
        return 200;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** Come back to, it looks at the folder again: a commit or a merge may have been made at a prompt meanwhile. */
    @Override
    public void frameState(final boolean focused, final int pressedControl) {
        if (focused && !this.inFront && this.state.there()) {
            this.ask(KnotActionPayload.LOOK);
        }
        this.inFront = focused;
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        this.ask(KnotActionPayload.LOOK);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        this.dialog.release();
        CodeFileReplies.forget(this);
    }

    /** The repository, the page of it, the commit and the file looked at, and what is written for the next commit. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("folder", () -> this.folder, told -> {
            if (!told.isBlank()) {
                this.useFolder(told);
            }
        })
                .on("history", () -> this.onHistory, told -> this.onHistory = told)
                .text("commit", () -> this.shown, this::show)
                .text("file", () -> this.picked, this::pick)
                .words("unticked", () -> this.unticked, told -> {
                    this.unticked.clear();
                    this.unticked.addAll(told);
                })
                .one("asking", () -> this.asking, told -> this.asking = told, Asking.values())
                .number("rows_from", () -> this.listScroll, told -> this.listScroll = Math.max(0, told))
                .number("lines_from", () -> this.lineScroll, told -> this.lineScroll = Math.max(0, told))
                .panel("page", this.root);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.root.children().forEach(one -> one.setVisible(false));
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        final UiContext ctx = new UiContext(this.skin, font, mx, my, partialTick);
        pen.fill(x, y, width, height, pen.page());
        if (this.settle.open()) {
            this.settle.draw(pen, ctx, x, y, width, height, this.unsettled() <= 1,
                    () -> this.act(KnotActionPayload.LEAVE), this::keep);
            return;
        }
        this.bar(pen, x, y, width);
        if (!this.state.there()) {
            this.none(pen, x, y + BAR_H, width);
        } else {
            this.lists(pen, ctx, x, y + BAR_H, height - BAR_H);
            this.contents(pen, x + LIST_W + 1, y + BAR_H, width - LIST_W - 1, height - BAR_H);
        }
        if (this.asking != Asking.NOTHING) {
            this.card(pen, ctx, x, y + BAR_H, width);
        }
    }

    /* What is open, where it stands, and what there is to send. */
    private void bar(final PagePen pen, final int x, final int y, final int w) {
        final KnotPaint.Colours c = KnotPaint.colours(pen);
        final KnotStatePayload.Place place = this.state.place();
        pen.fill(x, y, w, BAR_H, c.bar());
        final int third = Math.min(148, w - 244 - 60);
        this.part(pen, c, "repository", KnotPaint.REPOSITORY, x, y, 122, GameText.resolve(KnotTexts.REPOSITORY),
                this.folder.isEmpty() ? "-" : leaf(this.folder), true, () -> this.drop(pen, this.repositories(), x, y));
        if (!this.state.there()) {
            return;
        }
        this.part(pen, c, "branch", KnotPaint.BRANCH, x + 122, y, 122, GameText.resolve(KnotTexts.BRANCH),
                place.branch(), true, () -> this.drop(pen, this.branches(), x + 122, y));
        if (place.remote().isEmpty()) {
            this.part(pen, c, "remote", KnotPaint.UP, x + 244, y, third, GameText.resolve(KnotTexts.NO_REMOTE),
                    GameText.resolve(KnotTexts.GIVE_ONE), false, this::askRemote);
            return;
        }
        final String to = place.address().replaceFirst("^https?://", "").replaceFirst("/.*$", "");
        final int count = place.behind() > 0 ? place.behind() : place.ahead();
        final String much = GameText.resolve(count == 0 ? KnotTexts.NOTHING_NEW.with(to)
                : (count == 1 ? KnotTexts.COMMIT_OF : KnotTexts.COMMITS_OF).with(to, count));
        // What the other side has comes in before anything of this one can go out.
        if (place.behind() > 0) {
            this.part(pen, c, "pull", KnotPaint.DOWN, x + 244, y, third, GameText.resolve(KnotTexts.PULL_FROM.with(
                    place.remote())), much, false, () -> this.act(KnotActionPayload.PULL, place.remote()));
        } else if (place.ahead() > 0) {
            this.part(pen, c, "push", KnotPaint.UP, x + 244, y, third, GameText.resolve(KnotTexts.PUSH_TO.with(
                    place.remote())), much, false, () -> this.ask(KnotActionPayload.PUSH, place.remote()));
        } else {
            this.part(pen, c, "fetch", KnotPaint.ROUND, x + 244, y, third, GameText.resolve(KnotTexts.FETCH_FROM.with(
                    place.remote())), much, false, () -> this.ask(KnotActionPayload.FETCH, place.remote()));
        }
        final String when = this.fetched(place.fetched());
        final int room = w - 244 - third - 16;
        if (pen.smallW(when) <= room) {
            pen.smallTo(when, x + w - 8, y + 10, c.barDim());
        }
        pen.spot("fetched", x + 244 + third, y, w - 244 - third, BAR_H,
                () -> this.ask(KnotActionPayload.FETCH, place.remote()));
    }

    private void part(final PagePen pen, final KnotPaint.Colours c, final String id, final String[] sign, final int x,
                      final int y, final int w, final String above, final String words, final boolean opens,
                      final Runnable pressed) {
        if (pen.over(x, y, w, BAR_H)) {
            pen.fill(x, y, w, BAR_H, PagePen.mix(c.bar(), c.onBar(), 0.12));
        }
        pen.glyph(sign, x + 9, y + 9, c.onBar());
        pen.small(above, x + 23, y + 4, c.barDim());
        pen.small(pen.cut(words, w - (opens ? 40 : 28)), x + 23, y + 14, c.onBar());
        if (opens) {
            pen.glyph(KnotPaint.OPENS, x + w - 12, y + 12, c.onBar());
        }
        pen.fill(x + w, y, 1, BAR_H, c.barLine());
        pen.spot(id, x, y, w, BAR_H, pressed);
    }

    private void drop(final PagePen pen, final List<ContextMenu.Item> items, final int x, final int y) {
        final int[] from = pen.inWindow(x, y + BAR_H);
        PageMenus.drop(this.menu, items, from[0], from[1]);
    }

    private String fetched(final long at) {
        final Minecraft mc = Minecraft.getInstance();
        if (at < 0 || mc.level == null) {
            return GameText.resolve(KnotTexts.NEVER_FETCHED);
        }
        final long gone = Math.max(0L, mc.level.getDayTime() - at);
        return GameText.resolve(gone < MINUTE * 2 ? KnotTexts.FETCHED_NOW.text()
                : gone < HOUR ? KnotTexts.FETCHED_MINUTES.with(gone / MINUTE)
                : gone < DAY ? KnotTexts.FETCHED_HOURS.with(gone / HOUR) : KnotTexts.FETCHED_DAYS.with(gone / DAY));
    }

    private void lists(final PagePen pen, final UiContext ctx, final int x, final int y, final int h) {
        final KnotPaint.Colours c = KnotPaint.colours(pen);
        pen.fill(x, y, LIST_W, h, pen.soft());
        pen.fill(x + LIST_W, y, 1, h, pen.line());
        final int many = this.state.files().size();
        this.tab(pen, c, "changes", x, y, GameText.resolve(KnotTexts.CHANGES) + (many > 0 ? "  " + many : ""),
                !this.onHistory, () -> this.turn(false));
        this.tab(pen, c, "history", x + LIST_W / 2, y, GameText.resolve(KnotTexts.HISTORY), this.onHistory,
                () -> this.turn(true));
        pen.fill(x, y + TABS_H, LIST_W, 1, pen.line());
        final int top = y + TABS_H + 1;
        if (this.onHistory) {
            this.commits(pen, x, top, h - TABS_H - 1);
        } else {
            this.changes(pen, ctx, x, top, h - TABS_H - 1);
        }
    }

    private void tab(final PagePen pen, final KnotPaint.Colours c, final String id, final int x, final int y,
                     final String words, final boolean on, final Runnable pressed) {
        pen.smallMid(words, x + LIST_W / 4, y + 6, on ? pen.ink() : pen.dim());
        if (on) {
            pen.fill(x, y + TABS_H - 2, LIST_W / 2, 2, c.front());
        }
        pen.spot(id, x, y, LIST_W / 2, TABS_H, pressed);
    }

    private void commits(final PagePen pen, final int x, final int y, final int h) {
        final List<KnotStatePayload.Row> rows = this.state.log().rows();
        if (rows.isEmpty()) {
            pen.wrap(GameText.resolve(KnotTexts.NOTHING_COMMITTED), x + 10, y + 10, LIST_W - 20, pen.dim());
            return;
        }
        final int seen = Math.max(1, h / KnotPaint.COMMIT_H);
        this.listScroll = Math.max(0, Math.min(this.listScroll, rows.size() - seen));
        final int marks = KnotPaint.wide(rows);
        Draw.pushScissor(pen.graphics(), x, y, x + LIST_W, y + h);
        for (int i = this.listScroll; i < rows.size() && (i - this.listScroll) * KnotPaint.COMMIT_H < h; i++) {
            final KnotStatePayload.Row row = rows.get(i);
            final int at = y + (i - this.listScroll) * KnotPaint.COMMIT_H;
            if (row.id().equals(this.shown)) {
                pen.fill(x, at, LIST_W, KnotPaint.COMMIT_H, PagePen.mix(pen.page(), pen.accent(), 0.16));
            } else if (pen.over(x, at, LIST_W, KnotPaint.COMMIT_H)) {
                pen.fill(x, at, LIST_W, KnotPaint.COMMIT_H, pen.skin().listHover());
            }
            KnotPaint.branches(pen, row, x, at);
            pen.small(pen.cut(row.title(), LIST_W - marks - 8), x + marks, at + 5, pen.ink());
            final String by = GameText.resolve(KnotTexts.BY_AT.with(row.author(), KnotPaint.when(row.at())));
            pen.small(by, x + marks, at + 16, pen.dim());
            int tx = x + marks + pen.smallW(by) + 6;
            for (final KnotStatePayload.Label label : row.labels()) {
                if (tx < x + LIST_W - 20) {
                    tx += KnotPaint.label(pen, label, tx, at + 14) + 3;
                }
            }
            pen.spot("commit." + i, x, at, LIST_W, KnotPaint.COMMIT_H, () -> this.show(row.id()));
        }
        Draw.popScissor(pen.graphics());
        pen.scrolled(x + LIST_W - 4, y + 1, h - 2, this.listScroll, rows.size(), seen, to -> this.listScroll = to);
    }

    private void changes(final PagePen pen, final UiContext ctx, final int x, final int y, final int h) {
        final List<KnotStatePayload.Change> files = this.state.files();
        final int room = h - COMMIT_BOX_H;
        if (files.isEmpty()) {
            pen.wrap(GameText.resolve(KnotTexts.NOTHING_CHANGED), x + 10, y + 10, LIST_W - 20, pen.dim());
        }
        final int seen = Math.max(1, room / KnotPaint.FILE_H);
        this.listScroll = Math.max(0, Math.min(this.listScroll, Math.max(0, files.size() - seen)));
        for (int i = this.listScroll; i < files.size() && i - this.listScroll < seen; i++) {
            final KnotStatePayload.Change one = files.get(i);
            final int at = y + (i - this.listScroll) * KnotPaint.FILE_H;
            if (one.path().equals(this.picked)) {
                pen.fill(x, at, LIST_W, KnotPaint.FILE_H, PagePen.mix(pen.page(), pen.accent(), 0.16));
            } else if (pen.over(x, at, LIST_W, KnotPaint.FILE_H)) {
                pen.fill(x, at, LIST_W, KnotPaint.FILE_H, pen.skin().listHover());
            }
            pen.spot("file." + i, x, at, LIST_W, KnotPaint.FILE_H, () -> this.pick(one.path()),
                    () -> this.overFile(one));
            pen.skin().checkbox(pen.graphics(), pen.font(), x + 6, at + 3, 8, !this.unticked.contains(one.path()),
                    pen.over(x, at, 18, KnotPaint.FILE_H));
            pen.spot("tick." + i, x, at, 18, KnotPaint.FILE_H, () -> {
                if (!this.unticked.remove(one.path())) {
                    this.unticked.add(one.path());
                }
            });
            KnotPaint.mark(pen, one.kind(), x + 20, at + 4);
            final String much = one.unsettled() ? GameText.resolve(KnotTexts.UNSETTLED)
                    : KnotPaint.counts(one.added(), one.removed());
            pen.small(pen.cut(one.path(), LIST_W - 42 - pen.smallW(much)), x + 32, at + 5, pen.ink());
            pen.smallTo(much, x + LIST_W - 7, at + 5, one.unsettled() ? KnotPaint.colours(pen).of(3) : pen.dim());
        }
        pen.scrolled(x + LIST_W - 4, y + 1, room - 2, this.listScroll, files.size(), seen,
                to -> this.listScroll = to);
        final int box = y + room;
        pen.fill(x, box, LIST_W, 1, pen.line());
        place(this.summary, ctx, pen, x + 6, box + 5, LIST_W - 12);
        place(this.description, ctx, pen, x + 6, box + 21, LIST_W - 12);
        final String button = GameText.resolve(KnotTexts.COMMIT_TO.with(this.state.place().branch()));
        if (this.summary.edit().isBlank() || files.stream().allMatch(one -> this.unticked.contains(one.path()))) {
            pen.buttonOff(x + 6, box + 39, LIST_W - 12, button);
        } else {
            pen.button("commit", x + 6, box + 39, LIST_W - 12, button, true, this::commit);
        }
    }

    /* The menu over a changed file. */
    private void overFile(final KnotStatePayload.Change one) {
        PageMenus.drop(this.menu, List.of(item(KnotTexts.PUT_BACK, () -> {
            final DesktopState desktop = DesktopScreen.current();
            if (desktop != null) {
                desktop.notices().ask(this.title(), GameText.resolve(KnotTexts.PUT_BACK_ASKS.with(one.path())),
                        () -> this.act(KnotActionPayload.RESTORE, one.path()));
            }
        })), this.mouseX, this.mouseY);
    }

    /* What the commit shown says and changed, or the changed file picked, line by line. */
    private void contents(final PagePen pen, final int x, final int y, final int w, final int h) {
        this.linesLeft = x;
        int top = y;
        final KnotStatePayload.Log log = this.state.log();
        if (this.onHistory && !log.shown().isEmpty()) {
            final KnotStatePayload.Row row = log.rows().stream().filter(one -> one.id().equals(log.shown())).findFirst()
                    .orElse(null);
            pen.title(pen.cut(log.message().lines().findFirst().orElse(""), Math.round((w - 20) * 0.85F)), x + 10,
                    y + 7, pen.ink());
            if (row != null) {
                MessengerPictures.face(pen.graphics(), (room, what) -> { }, MessengerBook.SKIN + row.author(), x + 10,
                        y + 20, 8);
                final int added = log.files().stream().mapToInt(KnotStatePayload.Change::added).sum();
                final int gone = log.files().stream().mapToInt(KnotStatePayload.Change::removed).sum();
                final String id = row.id().substring(0, Math.min(7, row.id().length()));
                pen.small(pen.cut(GameText.resolve(log.files().size() == 1
                        ? KnotTexts.FILE_LINE.with(row.author(), id, added, gone)
                        : KnotTexts.FILES_LINE.with(row.author(), id, log.files().size(), added, gone)), w - 32),
                        x + 22, y + 21, pen.dim());
            }
            pen.fill(x, y + 32, w, 1, pen.line());
            top = y + 33;
            final int most = Math.max(2, (h - 33) / KnotPaint.FILE_H / 3);
            for (int i = 0; i < Math.min(most, log.files().size()); i++) {
                final KnotStatePayload.Change one = log.files().get(i);
                if (one.path().equals(this.picked)) {
                    pen.fill(x, top, w, KnotPaint.FILE_H, PagePen.mix(pen.page(), pen.accent(), 0.08));
                }
                KnotPaint.mark(pen, one.kind(), x + 10, top + 4);
                final String much = KnotPaint.counts(one.added(), one.removed());
                pen.small(pen.cut(one.path(), w - 40 - pen.smallW(much)), x + 23, top + 5, pen.ink());
                pen.smallTo(much, x + w - 10, top + 5, pen.dim());
                pen.spot("saved." + i, x, top, w, KnotPaint.FILE_H, () -> this.pick(one.path()));
                top += KnotPaint.FILE_H;
            }
            pen.fill(x, top, w, 1, pen.line());
            top++;
        }
        final int room = y + h - top;
        final List<KnotDiff.Line> lines = this.state.lines().lines();
        if (lines.isEmpty() || this.picked.isEmpty()) {
            pen.small(GameText.resolve(this.state.note()), x + 10, top + 9, pen.dim());
            return;
        }
        final int seen = Math.max(1, room / KnotPaint.LINE_H);
        this.lineScroll = Math.max(0, Math.min(this.lineScroll, Math.max(0, lines.size() - seen)));
        Draw.pushScissor(pen.graphics(), x, top, x + w, y + h);
        for (int i = this.lineScroll; i < lines.size() && (i - this.lineScroll) * KnotPaint.LINE_H < room; i++) {
            KnotPaint.line(pen, lines.get(i), x, top + (i - this.lineScroll) * KnotPaint.LINE_H, w);
        }
        Draw.popScissor(pen.graphics());
        pen.scrolled(x + w - 4, top + 1, room - 2, this.lineScroll, lines.size(), seen, to -> this.lineScroll = to);
        this.note(pen, x, y + h, w);
    }

    /* What came of what was asked, over the foot of the lines while it is new. */
    private void note(final PagePen pen, final int x, final int foot, final int w) {
        final String said = GameText.resolve(this.state.note());
        if (!said.isEmpty()) {
            pen.fill(x, foot - 14, w, 14, pen.soft());
            pen.fill(x, foot - 15, w, 1, pen.line());
            pen.small(pen.cut(said, w - 16), x + 8, foot - 10, pen.ink());
        }
    }

    private void none(final PagePen pen, final int x, final int y, final int w) {
        final boolean has = !this.folder.isEmpty();
        pen.title(GameText.resolve(has ? KnotTexts.NOT_ONE.with(leaf(this.folder)) : KnotTexts.NONE_YET.text()), x + 24,
                y + 26, pen.ink());
        final int under = pen.wrap(GameText.resolve(has ? KnotTexts.NOT_ONE_LINE : KnotTexts.NONE_YET_LINE),
                x + 24, y + 42, Math.min(300, w - 48), pen.dim());
        int at = x + 24;
        if (has) {
            at += pen.button("begin.here", at, under + 8, 0, GameText.resolve(KnotTexts.BEGIN_HERE), true,
                    () -> this.act(KnotActionPayload.INIT)) + 6;
        }
        at += pen.button("begin", at, under + 8, 0, GameText.resolve(KnotTexts.NEW_REPOSITORY), !has, this::begin) + 6;
        at += pen.button("open", at, under + 8, 0, GameText.resolve(KnotTexts.OPEN_REPOSITORY), false,
                this::openOne) + 6;
        pen.button("clone", at, under + 8, 0, GameText.resolve(KnotTexts.CLONE), false,
                () -> this.put(Asking.CLONE, "", CodeWorkspace.HOME + "/"));
        pen.small(GameText.resolve(this.state.note()), x + 24, under + 30, KnotPaint.colours(pen).gone());
    }

    /* The small card that asks for a name or an address, under the bar. */
    private void card(final PagePen pen, final UiContext ctx, final int x, final int y, final int w) {
        final boolean clone = this.asking == Asking.CLONE;
        final int wide = 260;
        final int tall = clone ? 86 : this.asking == Asking.REMOTE ? 68 : 48;
        final int cx = x + (w - wide) / 2;
        final int cy = y + 14;
        pen.fill(cx + 2, cy + 2, wide, tall, PagePen.mix(pen.page(), pen.ink(), 0.25));
        pen.card(cx, cy, wide, tall);
        pen.spot("card", cx, cy, wide, tall, () -> { });
        final boolean address = this.asking != Asking.BRANCH;
        pen.small(GameText.resolve(address ? KnotTexts.ADDRESS : KnotTexts.NAME), cx + 8, cy + 10, pen.ink());
        place(this.first, ctx, pen, cx + 54, cy + 6, wide - 62);
        int at = cy + 24;
        if (address) {
            pen.small(pen.cut(GameText.resolve(KnotTexts.ADDRESS_HINT), wide - 16), cx + 8, at + 2, pen.dim());
            at += 16;
        }
        if (clone) {
            pen.small(GameText.resolve(KnotTexts.INTO), cx + 8, at + 6, pen.ink());
            place(this.second, ctx, pen, cx + 54, at + 2, wide - 62);
            at += 20;
        }
        final String does = GameText.resolve(clone ? KnotTexts.CLONE_IT : address ? KnotTexts.KEEP_IT
                : KnotTexts.MAKE_IT);
        pen.button("card.do", cx + wide - 120, at + 4, 54, does, true, this::answered);
        pen.button("card.cancel", cx + wide - 62, at + 4, 54, GameText.resolve(KnotTexts.CANCEL), false,
                () -> this.asking = Asking.NOTHING);
    }

    private static void place(final TextField field, final UiContext ctx, final PagePen pen, final int x, final int y,
                              final int w) {
        field.setVisible(true);
        field.setBounds(x, y, w, 14);
        field.render(pen.graphics(), ctx);
    }

    private static String leaf(final String path) {
        final String whole = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        return whole.substring(whole.lastIndexOf('/') + 1);
    }

    // hands

    @Override
    public boolean modalActive() {
        return this.menu.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mx, final int my) {
        this.menu.render(g, new UiContext(this.skin, font, mx, my, 0F));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mx, my, button);
            return;
        }
        final TextField typed = this.fieldAt(mx, my);
        if (typed != null) {
            this.root.mouseClicked(mx, my, button);
        } else if (!this.hits.press(mx, my, button)) {
            this.root.mouseClicked(mx, my, button);
        }
    }

    @Nullable
    private TextField fieldAt(final double mx, final double my) {
        for (final TextField one : List.of(this.first, this.second, this.summary, this.description)) {
            if (one.visible() && one.contains(mx, my)) {
                return one;
            }
        }
        return null;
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
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        if (this.settle.open()) {
            return this.settle.scrolled(this.mouseX, this.mouseY, delta);
        }
        if (this.mouseX < this.linesLeft) {
            this.listScroll -= (int) Math.signum(delta) * (this.onHistory ? 1 : 3);
        } else {
            this.lineScroll -= (int) Math.signum(delta) * 3;
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(this.root);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.root.charTyped(c);
    }

    @Override
    public boolean wantsEscape() {
        return this.menu.isOpen() || this.asking != Asking.NOTHING;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.menu.isOpen()) {
            return this.menu.keyPressed(key, scanCode, modifiers);
        }
        if (this.asking != Asking.NOTHING) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                this.asking = Asking.NOTHING;
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                this.answered();
                return true;
            }
        }
        return this.root.keyPressed(key, scanCode, modifiers);
    }
}
