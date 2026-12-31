/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.portable.PhoneClipboard;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.writing.TextFace;
import dev.jstech.computers.writing.TextStyle;
import dev.jstech.computers.writing.TextTools;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The text editor every system here ships with, and the one a fresh install opens a {@code .txt} with
 * (computers/docs/design/interface.md): Notepad on Frames as it was in each of its years, GNOME's, Kate, Xed, CDE's,
 * SimpleText and TextPad. What a page is and what is done to it is said once, here and in {@link EditorPages}; the
 * bars, the menus and the way things are found are each editor's own ({@link EditorFace}).
 *
 * <p>It stays a text editor. Syntax highlighting, completion, projects and a compiler are what tell the
 * five development environments apart, and they stay theirs.
 */
public final class EditorApp implements IDesktopApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final ResourceLocation desktopId;
    private final WritingArea area = new WritingArea();
    private final Panel root = new Panel();
    private final EditorPages pages;
    private final EditorFind find;
    private final FileDialog files;
    private final PrintDialog printer;
    private final ContextMenu list = new ContextMenu(LIST_W, LIST_ROW);
    private final TaskHits hits = new TaskHits();
    /** What the editor has on its window's own bar, drawn apart from the rest. */
    private final TaskHits barHits = new TaskHits();
    /** The lines marked to come back to, counted from nought. */
    private final TreeSet<Integer> bookmarks = new TreeSet<>();
    private EditorFace face;
    private OsSkin skin = OsSkin.fallback();
    private TextFace shownIn = TextFace.SANS;
    private int zoom = WHOLE;
    private boolean statusBar = true;
    private boolean toolbar = true;
    private boolean numbers = true;
    private boolean hereLit = true;
    private boolean sidePanel = true;
    private boolean smallMap = true;
    private boolean ruler = true;
    private boolean closing;
    private int mouseX;
    private int mouseY;
    /** The files of the page's folder as the machine last listed them, and the folder asked for. */
    private List<String> beside = List.of();
    private String listedFolder = "";
    /** The qPhone what was just pasted was copied on, and until when the tip saying so shows. */
    private String pastedFrom = "";
    private long pastedUntil;
    /** A menu to drop once the window is drawn, for a picture of it open. */
    private int menuToDrop = -1;

    /** The editor's own id, whose name on the desktop its printouts say they came from. */
    static final String PROGRAM = "jsc:editor";
    private static final int WHOLE = 100;
    private static final int LEAST_ZOOM = 50;
    private static final int MOST_ZOOM = 300;
    private static final int ZOOM_STEP = 10;
    private static final int LIST_W = 120;
    private static final int LIST_ROW = 11;
    /** The band over a page taken up from a phone, and how long the tip of a paste from one shows. */
    private static final int HANDOFF_H = 12;
    private static final long PASTED_MS = 2_500L;
    /** The columns CDE's editor fills a paragraph to. */
    private static final int COLUMNS = 72;

    public EditorApp(final IHostAddress host, final ResourceLocation desktopId) {
        this.host = host;
        this.desktopId = desktopId;
        this.root.add(this.area);
        this.pages = new EditorPages(host, this.area);
        this.find = new EditorFind(this.area, this.root);
        this.files = new FileDialog(host, this);
        this.printer = new PrintDialog(host, this);
        this.face = EditorFace.of(this, desktopId, this.skin);
        this.pages.setSingle(this.face.single());
        this.area.setShowsStyles(this.face.rich());
        this.area.setWraps(this.face.wrapsAtFirst());
        this.root.focus(this.area);
    }

    // what the faces draw and ask of

    WritingArea area() {
        return this.area;
    }

    EditorPages pages() {
        return this.pages;
    }

    EditorFind find() {
        return this.find;
    }

    ContextMenu list() {
        return this.list;
    }

    OsSkin skin() {
        return this.skin;
    }

    int zoom() {
        return this.zoom;
    }

    boolean statusBar() {
        return this.statusBar;
    }

    boolean toolbar() {
        return this.toolbar;
    }

    boolean numbers() {
        return this.numbers;
    }

    boolean hereLit() {
        return this.hereLit;
    }

    boolean sidePanel() {
        return this.sidePanel;
    }

    boolean smallMap() {
        return this.smallMap;
    }

    boolean ruler() {
        return this.ruler;
    }

    List<Integer> bookmarks() {
        return List.copyOf(this.bookmarks);
    }

    /** The files beside the page's own, asked of the machine as the folder changes. */
    List<String> beside() {
        final String folder = this.pages.current().folder();
        if (!folder.equals(this.listedFolder) && !OffscreenDesktop.drawingFace()) {
            this.listedFolder = folder;
            this.beside = List.of();
            if (!folder.isEmpty()) {
                CodeFileReplies.expectListing(this, folder);
                PacketDistributor.sendToServer(new RequestDiskFilesPayload(this.host, folder));
            }
        }
        return this.beside;
    }

    /** Draws the page where the editor has it, under the band of one taken up from a phone. */
    void page(final PagePen pen, final int x, final int y, final int w, final int h, final WritingArea.Look look) {
        int top = y;
        final String from = this.pages.pickedUpFrom();
        // A page taken up from a phone says so in a band over it, as Handoff's did.
        if (!from.isEmpty()) {
            pen.fill(x, y, w, HANDOFF_H, pen.skin().listHover());
            pen.small(PagePen.say(EditorTexts.PICKED_UP_BAND.with(from)), x + 5, y + 3, pen.accent());
            top += HANDOFF_H;
        }
        this.area.setLook(look);
        this.area.setBounds(x, top, w, Math.max(20, y + h - top));
        this.area.render(pen.graphics(), new UiContext(this.skin, pen.font(), this.mouseX, this.mouseY, 0F));
        if (Util.getMillis() < this.pastedUntil) {
            final String said = GameText.resolve(EditorTexts.PASTED_FROM.with(this.pastedFrom));
            final int tx = x + look.gutter() + 8;
            pen.fill(tx - 3, top + 2, pen.font().width(said) + 6, 11, this.skin.text());
            Draw.text(pen.graphics(), pen.font(), said, tx, top + 4, this.skin.windowBg());
        }
    }

    /** Draws the fields of the panel that finds, over the ground it was given. */
    void fields(final PagePen pen) {
        final UiContext ctx = new UiContext(this.skin, pen.font(), this.mouseX, this.mouseY, 0F);
        this.root.children().stream().filter(one -> one != this.area && one.visible())
                .forEach(one -> one.render(pen.graphics(), ctx));
    }

    // what the menus and the buttons do

    void open() {
        this.files.openFile(EditorTexts.OPEN.text(), this.pages.current().folder(), FileDialog.Filter.sources(),
                this::openFile);
    }

    void save() {
        // A page never saved has no file yet: Save asks where and under what name, as Save As does.
        if (this.pages.named()) {
            this.pages.save();
        } else {
            this.saveAs();
        }
    }

    void saveAs() {
        this.files.saveAs(EditorTexts.SAVE_AS.text(), this.pages.current().folder(), this.pages.nameToSave(),
                FileDialog.Filter.sources(), this.pages::saveAs);
    }

    /** The page being read, to the machine's printer, by way of the system's Print window. */
    void print() {
        this.printer.show(PrintDialog.Document.text(this.pages.current().name(), ActiveDesktop.windowName(PROGRAM),
                this.area.text()));
    }

    void newWindow() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.wm().open(PROGRAM, new EditorApp(this.host, this.desktopId));
        }
    }

    /** Closes the window as its own Exit does, asking first about what is not saved. */
    void quit() {
        final DesktopState desktop = DesktopScreen.current();
        final DesktopWindow window = desktop == null ? null : desktop.wm().windowOf(this);
        if (window != null) {
            desktop.wm().askClose(window);
        } else {
            this.closing = true;
        }
    }

    void minimize() {
        final DesktopState desktop = DesktopScreen.current();
        final DesktopWindow window = desktop == null ? null : desktop.wm().windowOf(this);
        if (window != null) {
            desktop.wm().minimizeGroup(window.groupKey());
        }
    }

    void fillDesktop() {
        final DesktopState desktop = DesktopScreen.current();
        final DesktopWindow window = desktop == null ? null : desktop.wm().windowOf(this);
        if (window != null) {
            window.toggleMaximize();
        }
    }

    void delete() {
        this.area.change(() -> this.area.document().deleteSelection());
    }

    /** Writes the hour and the day at the caret, as Notepad's F5 did. */
    void writeTime() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            this.area.write(PagePen.say(EditorMenuTexts.HOUR_AND_DAY.with(desktop.prefs().clockText(),
                    desktop.prefs().dayOfWorld())));
        }
    }

    /** What the editor's About says: its name, and the system it came with. */
    void about() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            final OsDef system = OsRegistry.getOs(desktop.osId());
            desktop.notices().showBalloon(ActiveDesktop.windowName(PROGRAM), system == null ? ""
                    : system.displayName());
        }
    }

    /** The face every letter of a page of plain text is shown in. */
    TextFace shownIn() {
        return this.shownIn;
    }

    void showIn(final TextFace value) {
        this.shownIn = value;
    }

    void zoomTo(final int percent) {
        this.zoom = percent;
    }

    /** Changes what is selected, or the caret's line where nothing is. */
    void onLines(final UnaryOperator<String> change) {
        final TextDocument doc = this.area.document();
        if (!doc.hasSelection()) {
            doc.selectLine();
        }
        final int[] chosen = this.area.selection();
        final String after = change.apply(doc.selectedText());
        this.area.write(after);
        this.area.select(chosen[0], chosen[0] + after.length());
    }

    /** Fills the caret's paragraph again to CDE's width, or the whole page. */
    void fillParagraphs(final boolean all) {
        final TextDocument doc = this.area.document();
        if (all) {
            doc.selectAll();
        } else {
            int from = doc.cursorLine();
            int to = from;
            while (from > 0 && !doc.line(from - 1).isBlank()) {
                from--;
            }
            while (to < doc.lineCount() - 1 && !doc.line(to + 1).isBlank()) {
                to++;
            }
            doc.select(from, 0, to, doc.line(to).length());
        }
        this.area.write(TextTools.filled(doc.selectedText(), COLUMNS));
    }

    /** Says how much is written on the page. */
    void count() {
        final String text = this.area.text();
        this.pages.say(EditorMenuTexts.COUNTED.with(this.area.document().lineCount(), TextTools.words(text),
                text.length()));
    }

    void goTo(final int line) {
        this.area.document().setCursor(Math.max(0, Math.min(line, this.area.document().lineCount() - 1)), 0);
        this.root.focus(this.area);
    }

    void bookmark() {
        final int line = this.area.document().cursorLine();
        if (!this.bookmarks.remove(line)) {
            this.bookmarks.add(line);
        }
    }

    void turnZoom(final int steps) {
        this.zoom = steps == 0 ? WHOLE : Math.max(LEAST_ZOOM, Math.min(MOST_ZOOM, this.zoom + steps * ZOOM_STEP));
    }

    void turnStatusBar() {
        this.statusBar = !this.statusBar;
    }

    void turnToolbar() {
        this.toolbar = !this.toolbar;
    }

    void turnNumbers() {
        this.numbers = !this.numbers;
    }

    void turnHereLit() {
        this.hereLit = !this.hereLit;
    }

    void turnSidePanel() {
        this.sidePanel = !this.sidePanel;
    }

    void turnSmallMap() {
        this.smallMap = !this.smallMap;
    }

    void turnRuler() {
        this.ruler = !this.ruler;
    }

    /**
     * Changes how letters are written, on a page that keeps it; one of plain text says where it would be kept.
     */
    void style(final UnaryOperator<TextStyle> change) {
        if (this.area.rich() == null) {
            this.pages.say(EditorMenuTexts.KEPT_IN_RTF.text());
        } else {
            this.area.style(change);
        }
        this.root.focus(this.area);
    }

    /** Reads the page aloud in the voice the game reads its own screens with, or falls silent. */
    void speak(final boolean aloud) {
        final GameNarrator narrator = Minecraft.getInstance().getNarrator();
        narrator.clear();
        if (aloud) {
            narrator.sayNow(this.area.text());
        }
    }

    // what is open, for whoever opens a file in it and for the tests

    @Override
    public void openFile(final String path) {
        this.pages.open(path);
    }

    /**
     * Takes up a note left open on a phone ({@link EditorPages#pickUp}): a new page named {@code name} with its words.
     * Answers false when every page it may have is open already.
     */
    public boolean pickUp(final String name, final String text, final String from) {
        final boolean taken = this.pages.pickUp(name, text, from);
        this.root.focus(this.area);
        return taken;
    }

    /** The text on the page in front, which is what the player is reading or writing. */
    public String text() {
        return this.area.text();
    }

    /** The file the page in front is of, or empty for one not saved yet. */
    public String openFile() {
        return this.pages.current().path();
    }

    /** What every page open is called, in their order. */
    public List<String> pageNames() {
        return this.pages.all().stream().map(EditorPages.Page::name).toList();
    }

    /** What the editor last had to say. */
    public String said() {
        return this.pages.status();
    }

    /** The system's file window this editor opens over itself to open a file or save one under a name. */
    public FileDialog fileDialog() {
        return this.files;
    }

    /** The Print window this editor opens over itself. */
    public PrintDialog printDialog() {
        return this.printer;
    }

    /** The middle of what goes by {@code id} in the window, or {0, 0} while it draws nothing of that name. */
    public int[] at(final String id) {
        final int[] found = this.hits.centre(id);
        final int[] onBar = found == null ? this.barHits.centre(id) : found;
        return onBar == null ? new int[] {0, 0} : onBar;
    }

    /** The line of the menu that is down that says {@code words}, or null while none does. */
    @Nullable
    public int[] listPoint(final String words) {
        for (int i = 0; this.list.isOpen() && i < this.list.items().size(); i++) {
            if (words.equals(ChatFormatting.stripFormatting(this.list.items().get(i).words()))) {
                return this.list.itemCenter(i);
            }
        }
        return null;
    }

    /** What is selected on the page in front. */
    public String selected() {
        return this.area.document().selectedText();
    }

    /** Whether the letters at the caret, or those selected, are bold. */
    public boolean boldNow() {
        return this.area.styleNow().bold();
    }

    /**
     * For a picture: {@code plan} has a page of notes open among others, {@code find} what is found on it, {@code
     * replace} the same with what goes in its place, {@code rich} the notes with their styles, and {@code menu.2} the
     * third of its menus down; several at once with commas between.
     */
    @Override
    public void showExample(final String shown) {
        for (final String one : shown.split(",")) {
            switch (one) {
                case "plan", "rich" -> EditorExamples.fill(this.pages, one.equals("rich"), this.face.single());
                case "find" -> this.finding(EditorFind.Mode.FIND);
                case "replace" -> this.finding(EditorFind.Mode.REPLACE);
                default -> {
                    if (one.startsWith("menu.")) {
                        this.menuToDrop = Integer.parseInt(one.substring(one.indexOf('.') + 1));
                    }
                }
            }
        }
    }

    private void finding(final EditorFind.Mode mode) {
        this.area.select(EditorExamples.FROM, EditorExamples.TO);
        this.find.show(mode);
    }

    // the replies of the machine

    @Override
    public void onListing(final DiskFilesPayload listing) {
        final List<String> names = new ArrayList<>();
        for (final DiskFilesPayload.WireFile file : listing.files()) {
            if (!file.directory() && !file.system()) {
                names.add(file.path());
            }
        }
        this.beside = List.copyOf(names);
    }

    // the window

    @Override
    public String title() {
        final EditorPages.Page page = this.pages.current();
        return this.face.title(page, (page.dirty() ? "*" : "") + page.name());
    }

    @Override
    public int defaultWidth() {
        return this.face.size()[0];
    }

    @Override
    public int defaultHeight() {
        return this.face.size()[1];
    }

    @Override
    public int minWidth() {
        return 220;
    }

    @Override
    public int minHeight() {
        return 130;
    }

    @Override
    public boolean fillsWindow() {
        return this.face.fillsWindow();
    }

    @Override
    public boolean wantsToClose() {
        return this.closing;
    }

    @Override
    public boolean unsavedWork() {
        return this.pages.unsaved();
    }

    @Override
    public void onClosed() {
        this.pages.closed();
        CodeFileReplies.forget(this);
    }

    /** Every page open, what is written on it and where its reader is, as far as a window's state holds. */
    @Override
    public String saveState() {
        return this.pages.state();
    }

    @Override
    public void restoreState(final String state) {
        this.pages.restore(state);
    }

    @Override
    public boolean followState(final String state) {
        this.pages.follow(state);
        return true;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        final EditorFace fits = EditorFace.of(this, this.desktopId, osSkin);
        if (fits.getClass() != this.face.getClass()) {
            this.face = fits;
            this.pages.setSingle(fits.single());
            this.area.setShowsStyles(fits.rich());
        }
    }

    @Override
    public List<MenuStrip.Menu> barMenus() {
        return this.face.menusAtTop() ? this.face.menus() : List.of();
    }

    @Override
    public boolean renderTitleBar(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                  final int end, final int mx, final int my) {
        this.barHits.clear();
        return this.face.drawTitle(new PagePen(g, font, this.skin, this.barHits, mx, my), x, y, width, end);
    }

    @Override
    public boolean onTitleBar(final double mx, final double my) {
        return this.barHits.on(mx, my);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.find.lift();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        pen.fill(x, y, width, height, this.skin.windowBg());
        this.face.draw(pen, x, y, width, height);
        if (this.menuToDrop >= 0) {
            final int[] box = this.hits.box("menu." + this.menuToDrop);
            if (box != null && this.menuToDrop < this.face.menus().size()) {
                PageMenus.drop(this.list, this.face.menus().get(this.menuToDrop).items().get(), box[0],
                        box[1] + box[3]);
            }
            this.menuToDrop = -1;
        }
    }

    @Override
    public boolean modalActive() {
        return this.list.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mx, final int my) {
        this.list.render(g, new UiContext(this.skin, font, mx, my, 0F));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.list.isOpen()) {
            this.list.mouseClicked(mx, my, button);
            return;
        }
        if (this.barHits.press(mx, my, button)) {
            return;
        }
        if (this.find.typedAt(mx, my) || !this.hits.press(mx, my, button)) {
            this.root.mouseClicked(mx, my, button);
            if (button == 1 && this.area.contains(mx, my)) {
                PageMenus.drop(this.list, EditorMenus.onPage(this), (int) mx, (int) my);
            }
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        this.root.mouseDragged(mx, my, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        this.root.mouseReleased(mx, my, button);
        this.area.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return this.list.isOpen() ? this.list.mouseScrolled(this.mouseX, this.mouseY, delta)
                : this.area.mouseScrolled(this.mouseX, this.mouseY, delta);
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
        return this.find.open() || this.list.isOpen();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.list.isOpen()) {
            return this.list.keyPressed(key, scanCode, modifiers);
        }
        if (this.find.keyPressed(key)) {
            return true;
        }
        final boolean held = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if (held && this.shortcut(key, (modifiers & GLFW.GLFW_MOD_SHIFT) != 0)) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_F3) {
            this.find.go((modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
            return true;
        }
        if (key == GLFW.GLFW_KEY_F5 && !this.find.typing()) {
            this.writeTime();
            return true;
        }
        // What a qPhone copied, pasted here, says where it came from, as Continuity's shared clipboard did.
        if (key == GLFW.GLFW_KEY_V && held) {
            final String from = PhoneClipboard.pastedFrom(Minecraft.getInstance().keyboardHandler.getClipboard());
            if (!from.isEmpty()) {
                this.pastedFrom = from;
                this.pastedUntil = Util.getMillis() + PASTED_MS;
            }
        }
        return this.root.keyPressed(key, scanCode, modifiers);
    }

    /** The keys held with Control, which are the ones a text editor is expected to answer. */
    private boolean shortcut(final int key, final boolean shifted) {
        switch (key) {
            case GLFW.GLFW_KEY_S -> {
                if (shifted) {
                    this.saveAs();
                } else {
                    this.save();
                }
            }
            case GLFW.GLFW_KEY_O -> this.open();
            case GLFW.GLFW_KEY_P -> this.print();
            case GLFW.GLFW_KEY_F -> this.find.show(EditorFind.Mode.FIND);
            case GLFW.GLFW_KEY_H -> this.find.show(EditorFind.Mode.REPLACE);
            case GLFW.GLFW_KEY_G -> this.find.show(EditorFind.Mode.LINE);
            case GLFW.GLFW_KEY_N -> this.pages.openNew();
            case GLFW.GLFW_KEY_W -> {
                if (this.face.single()) {
                    this.quit();
                } else {
                    this.pages.close(this.pages.active());
                }
            }
            case GLFW.GLFW_KEY_TAB -> this.pages.switchTo((this.pages.active() + 1) % this.pages.all().size());
            case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> this.turnZoom(1);
            case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> this.turnZoom(-1);
            case GLFW.GLFW_KEY_0 -> this.turnZoom(0);
            case GLFW.GLFW_KEY_B -> {
                if (this.face.rich()) {
                    this.style(one -> one.withBold(!one.bold()));
                } else {
                    this.bookmark();
                }
            }
            case GLFW.GLFW_KEY_I -> {
                if (this.face.rich()) {
                    this.style(one -> one.withItalic(!one.italic()));
                }
            }
            case GLFW.GLFW_KEY_U -> {
                if (this.face.rich()) {
                    this.style(one -> one.withUnderline(!one.underline()));
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
