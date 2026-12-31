/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.core.client.gui.component.AmountStepper;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.MenuBar;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

/**
 * Virtual Studio Code: the light editor, which works in folders.
 *
 * <p>It opens on a Welcome page. Open a folder and everything means that folder: the Explorer lists it,
 * the palette's commands act on it, Run compiles what is open in it and runs it in the terminal below.
 * There is no project; a folder is the whole idea, which is what makes it light.
 *
 * <p>All it owns is the arrangement and the commands. What the files are, which are open and what is
 * wrong with them is the workspace's; the explorer, the tabs, the menus, the palette and the text are
 * components, so the heavier studio is a different arrangement of the same parts.
 */
@PaletteHolder
public final class VirtualStudioCodeApp implements IDesktopApp {

    /** This editor's own colours, {@code jsc:editor/vs_code}: a problem's message. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "editor/vs_code",
            new Colours(0xFFC0392B));

    private static final int RAIL_W = 14;
    private static final int SIDE_W = 82;
    private static final int CAPTION_H = 9;
    private static final int TAB_H = 10;
    private static final int STATUS_H = 9;
    private static final int ROW_H = 9;
    /** The folder tree's rows hold a 16-pixel icon, so they are taller than the dense lists of the rest. */
    private static final int SIDE_ROW_H = 17;
    private static final int SIDE_TEXT_DY = 5;
    private static final int PANEL_H = 62;
    private static final int MIN_CODE_H = 36;

    private static final int PANEL_PROBLEMS = 0;
    private static final int PANEL_TERMINAL = 1;
    private static final int PANEL_DEBUG = 2;

    /** What the rail can show down the side. */
    private enum Side { EXPLORER, SEARCH, RUN, EXTENSIONS }

    /** Folders and files opened on each machine lately, kept for the Welcome page while the game runs. */
    private static final Map<IHostAddress, Deque<String>> RECENT = HostMemory.ofAll();
    private static final int RECENT_MAX = 5;
    /* What follows a folder among the recent entries, telling it from a file. */
    private static final String FOLDER_MARK = "/";

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private OsSkin skin = OsSkin.fallback();
    private boolean folderOpen;
    /** The program the last Run started, which the status bar names; empty before one. */
    private String runName = "";
    /** Where the status bar drew the file's language, which a click turns into a choice: x, y, width, height. */
    private int[] languageSpan;
    private Side side = Side.EXPLORER;
    private boolean typingInTerminal;
    /** Whether Ctrl+K was the last key, so the next one finishes a two-key shortcut, as Ctrl+K M does. */
    private boolean chordStarted;
    private int tabSize = 4;

    private final Panel root = new Panel();
    private final MenuBar menuBar = new MenuBar(92, 10);
    private final ListView<SideRow> explorer;
    private final ListView<IProgrammingLanguage> extensions;
    private final TabStrip tabs;
    private final TabStrip panelTabs;
    private final ListView<IProgrammingLanguage.Complaint> problems;
    private final ShellView terminal;
    /** The debugger: what it holds and asks the machine, and how this window shows it. */
    private final StudioDebug debug;
    private final VsCodeDebug debugging;

    /** Where the pointer was last seen over the window, which is where a turn of the wheel happens. */
    private double pointerX;
    private double pointerY;
    private final CodeCompletions completions = new CodeCompletions();
    private final CommandPalette palette = new CommandPalette();
    /** The system's file window, for everything the editor opens or saves by choosing on the disk. */
    private final FileDialog dialog;

    /* The small windows a command opens for one thing: a name, a line, a word. */
    private final Popup ask = new Popup(() -> this.askTitle, 150, 44).setLayouter(this::layoutAsk);
    private final TextField askField = new TextField(64);
    private final Button askOk;
    private String askTitle = "";
    private Consumer<String> askAction = value -> { };
    private final Popup settings = new Popup(GameText.resolve(VsCodeTexts.SETTINGS_TITLE), 170, 50)
            .setLayouter(this::layoutSettings);
    private final AmountStepper tabStepper = new AmountStepper();
    /** The question a closing tab with changes asks. */
    private final Popup askClose = new Popup(() -> GameText.resolve(StudioTexts.SAVE_CHANGES.with(closingName())),
            176, 40).setLayouter(this::layoutAskClose);
    /** The tab being closed while the question is up. */
    private int closing = -1;

    /** How close to a divider a click has to land to take hold of it. */
    private static final int GRIP = 3;
    /* The two dividers the player can drag: how wide the side bar is, how tall the panel is. */
    private int sideW = SIDE_W;
    private int panelH = PANEL_H;
    /** Where the dividers were drawn last, so a click can find them. */
    private int dividerX;
    private int dividerY;
    private int bodyTop;
    private int bodyBottom;
    /** Which divider the mouse is holding: 0 none, 1 the side bar's, 2 the panel's. */
    private int holding;

    /** Lines to run at the terminal, one after the other as each finishes. */
    private final Deque<Queued> queue = new ArrayDeque<>();

    /** The clickable lines of the Welcome page, laid out as it is drawn. */
    private final List<Link> links = new ArrayList<>();

    private record Link(int x, int y, int width, int height, Runnable action) {
    }

    /**
     * A line waiting for the terminal, and whether it is a run that must not follow a line that failed; or, with no
     * line, something the studio does itself once the lines before it have run, such as starting the debugger on what
     * they built.
     */
    private record Queued(String line, boolean skipAfterFailure, Runnable then) {
    }

    /** One row of the side panel: the folder's name at the top, or an entry of its tree. */
    private record SideRow(String label, int depth, DiskFilesPayload.WireFile file, boolean header) {
    }

    /** Two clicks on the same row within this open it; one alone only picks it. */
    private static final long DOUBLE_CLICK_MS = 300L;
    private int lastSideRow = -1;
    private long lastSideClickAt;

    public VirtualStudioCodeApp(final IHostAddress host) {
        this.host = host;
        this.workspace = new CodeWorkspace(host);
        this.dialog = new FileDialog(host, this);
        this.explorer = this.root.add(new ListView<>(this::sideRows, SIDE_ROW_H, this::drawSideRow))
                .setOnClick(this::onSideRow);
        this.extensions = this.root.add(new ListView<>(() -> JsComputersApi.languages().all(), ROW_H + 2,
                this::drawLanguage));
        this.tabs = this.root.add(new TabStrip(this.workspace::tabLabels).fitToLabels(10).setUnderline(false));
        this.tabs.setCloseable(this::closeTab);
        this.askClose.add(new Button(GameText.resolve(StudioTexts.SAVE), () -> {
            this.askClose.close();
            // The tab goes only once the machine has the file: a save refused keeps it, the text's only copy.
            this.workspace.saveAndClose(this.closing);
        }).setPrimary(true));
        this.askClose.add(new Button(GameText.resolve(StudioTexts.DONT_SAVE), () -> {
            this.askClose.close();
            this.workspace.close(this.closing);
        }));
        this.askClose.add(new Button(GameText.resolve(StudioTexts.CANCEL), this.askClose::close));
        this.tabs.setOnSelect(this.workspace::setCurrent);
        this.panelTabs = this.root.add(new TabStrip(List.of(GameText.resolve(VsCodeTexts.PROBLEMS_TAB),
                GameText.resolve(StudioTexts.TERMINAL_TAB), GameText.resolve(DebugTexts.DEBUG_CONSOLE)))
                .fitToLabels(12).setUnderline(true));
        this.panelTabs.setSelected(PANEL_TERMINAL);
        this.problems = this.root.add(new ListView<>(this::complaints, ROW_H, this::drawProblemRow))
                .setOnClick(this::onProblemPicked);
        /*
         * The panel is a view of the machine's own console, not a terminal of its own: what is compiled
         * here shows in the Command Prompt window too, because a computer has one console.
         */
        this.terminal = this.root.add(new ShellView(host, false, "")).setOnIdle(this::runNext);
        this.debug = new StudioDebug(host);
        this.debugging = new VsCodeDebug(this.root, this.debug, this.workspace, () -> this.skin, this::pathOfSource,
                this::startDebugging);
        this.root.add(this.menuBar);
        this.menuBar.add(GameText.resolve(StudioTexts.FILE_MENU), this::fileMenu)
                .add(GameText.resolve(StudioTexts.EDIT_MENU), this::editMenu)
                .add(GameText.resolve(StudioTexts.VIEW_MENU), this::viewMenu)
                .add(GameText.resolve(VsCodeTexts.GO_MENU), this::goMenu)
                .add(GameText.resolve(VsCodeTexts.RUN_MENU), this::runMenu)
                .add(GameText.resolve(StudioTexts.TERMINAL), this::terminalMenu)
                .add(GameText.resolve(StudioTexts.HELP_MENU), this::helpMenu);
        this.ask.add(this.askField);
        this.askOk = this.ask.add(new Button(GameText.resolve(StudioTexts.OK), () -> {
            this.ask.close();
            this.askAction.accept(this.askField.edit().trim());
        }).setPrimary(true));
        this.askField.setOnEnter(value -> this.askOk.mouseClicked(this.askOk.center()[0], this.askOk.center()[1], 0));
        this.settings.add(new Label(GameText.resolve(StudioTexts.TAB_SIZE), Label.Tone.DIM));
        this.settings.add(this.tabStepper.setRange(2, 8).setAmount(4).setOnChange(v -> setTabSize((int) v)));
        this.settings.add(new Button(GameText.resolve(StudioTexts.CLOSE), this.settings::close).setPrimary(true));
    }

    /* What is open and what is wrong with it */

    private List<IProgrammingLanguage.Complaint> complaints() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        return doc == null ? List.of() : doc.complaints();
    }

    /** The file being edited, or empty when none is. */
    public String openFile() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        return doc == null ? "" : doc.path();
    }

    /** The text of the file being edited. */
    public String text() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        return doc == null ? "" : doc.area().text();
    }

    /** How many things the compiler has to say about it. */
    public int complaintCount() {
        return complaints().size();
    }

    /** Everything the terminal panel has printed, as one piece of text. */
    public String terminalText() {
        return this.terminal.scrollbackText();
    }


    /** The names the suggestion list offers, top to bottom; empty when none is up. */
    public List<String> completionLabels() {
        return this.completions.labels();
    }

    /** The folder the window works in, or empty on the Welcome page. */
    public String folder() {
        return this.folderOpen ? this.workspace.folder() : "";
    }

    /** Whether the palette is up. */
    public boolean paletteOpen() {
        return this.palette.isOpen();
    }

    /** What the palette offers, top to bottom; empty when it is not up. */
    public List<String> paletteLabels() {
        return this.palette.isOpen() ? this.palette.matching().stream().map(CommandPalette.Entry::label).toList()
                : List.of();
    }

    /** The middle of the status bar's language, a click on which opens Select Language Mode; null until drawn. */
    public int[] languagePoint() {
        final int[] span = this.languageSpan;
        return span == null ? null : new int[] {span[0] + span[2] / 2, span[1] + span[3] / 2};
    }

    /** Opens a file, as clicking it in the explorer or picking this program with "Open with" does. */
    @Override
    public void openFile(final String path) {
        if (!this.folderOpen) {
            // A file opened from outside brings its folder with it, so the explorer has something to show.
            final int slash = path.lastIndexOf('/');
            openFolder(slash > 0 ? path.substring(0, slash) : "");
        }
        this.workspace.open(path);
        remember(path);
    }

    /** The folder, the files open with what is written on them, the side bar's page, and the terminal below. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("folder", () -> this.folderOpen ? FOLDER_MARK + this.workspace.folder() : "", told -> {
            this.folderOpen = !told.isEmpty();
            if (this.folderOpen) {
                // Nothing goes to the terminal, which whoever opened the folder has standing in it already.
                this.workspace.setFolder(told.substring(FOLDER_MARK.length()));
            }
        })
                .number("term", this.terminal::session, this.terminal::attach)
                .one("side", () -> this.side, told -> this.side = told, Side.values())
                .number("side_w", () -> this.sideW, told -> this.sideW = told)
                .number("panel_h", () -> this.panelH, told -> this.panelH = told)
                .number("tab_size", () -> this.tabSize, this::setTabSize)
                .text("runs", () -> this.runName, told -> this.runName = told);
        this.workspace.shares(fields, this.workspace::openOnly);
        fields.panel("parts", this.root);
    }

    /** The folder and the tabs were kept in words of their own before the machine kept what is written with them. */
    @Override
    public void restoreWords(final String state) {
        final String folder = CodeWorkspace.folderOf(state);
        if (!folder.isEmpty()) {
            openFolder(folder);
        }
        this.workspace.reopen(state);
    }

    /** Points the window at a folder: from then on everything means that folder. */
    public void openFolder(final String dir) {
        this.folderOpen = true;
        this.side = Side.EXPLORER;
        this.workspace.setFolder(dir);
        remember(dir + FOLDER_MARK);
        // The terminal stands in the workspace's folder, as VS Code opens its terminal there.
        enqueue("cd /" + dir, false);
    }

    /** Runs a line at the terminal panel, as typing it and pressing return does. */
    public void runInTerminal(final String line) {
        this.terminal.run(line);
    }

    private void remember(final String path) {
        final Deque<String> recent = RECENT.computeIfAbsent(this.host, h -> new ArrayDeque<>());
        recent.remove(path);
        recent.addFirst(path);
        while (recent.size() > RECENT_MAX) {
            recent.removeLast();
        }
    }

    private List<String> recent() {
        return new ArrayList<>(RECENT.getOrDefault(this.host, new ArrayDeque<>()));
    }

    private void setTabSize(final int value) {
        this.tabSize = value;
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            doc.area().setTabSize(value);
        }
    }

    /* The side panel */

    private static String shortName(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }

    /**
     * The side panel is the folder: its name, then its tree. The tabs already say what is open, so
     * the panel does not say it again above the folder.
     */
    private List<SideRow> sideRows() {
        final List<SideRow> out = new ArrayList<>();
        final String folder = this.workspace.folder();
        out.add(new SideRow(folder.isEmpty() ? "C:\\" : shortName(folder).toUpperCase(Locale.ROOT),
                0, null, true));
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            final String mark = row.file().directory()
                    ? (this.workspace.isExpanded(row.file().path()) ? "v " : "> ") : "";
            out.add(new SideRow(mark + shortName(row.file().path()), row.depth() + 1, row.file(), false));
        }
        return out;
    }

    private void drawSideRow(final GuiGraphics g, final UiContext ctx, final SideRow row, final int index,
                             final int x, final int y, final int width, final int height,
                             final boolean hovered, final boolean selected) {
        final int color = row.header() ? ctx.skin().dim() : ctx.skin().listRowText(selected);
        ctx.skin().listRow(g, x, y, width, height, hovered && !row.header(), selected && !row.header());
        int textX = x + 2 + row.depth() * 8;
        if (!row.header()) {
            // The icon the explorer would give the same file, so a tree reads the way the explorer does.
            final boolean folder = row.file() != null && row.file().directory();
            final String path = row.file() != null ? row.file().path() : row.label();
            FileIcons.draw(g, textX, y, FileIcons.kindOfPath(path, folder), this.skin.iconSet());
            textX += FileIcons.SIZE + 3;
        }
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(row.label(), x + width - 2 - textX), textX,
                y + SIDE_TEXT_DY, color);
    }

    /**
     * A click on a row of the tree picks it; a second click on the same row straight after opens it, a
     * file onto a tab and a folder out into its contents. One click opening things was one click too
     * few: a look at a row is not a wish to open it.
     */
    private void onSideRow(final int index, final int button, final double mx, final double my) {
        final List<SideRow> rows = sideRows();
        if (index < 0 || index >= rows.size()) {
            this.lastSideRow = -1;
            return;
        }
        final long now = System.currentTimeMillis();
        final boolean doubleClick = index == this.lastSideRow && now - this.lastSideClickAt < DOUBLE_CLICK_MS;
        this.lastSideRow = index;
        this.lastSideClickAt = now;
        final SideRow row = rows.get(index);
        if (!doubleClick || row.header() || row.file() == null) {
            return;
        }
        this.lastSideRow = -1;
        if (row.file().directory()) {
            this.workspace.toggleFolder(row.file().path());
        } else {
            this.workspace.open(row.file().path());
        }
    }

    /** The labels of the side panel's rows, top to bottom, so a test can find one. */
    public List<String> sideLabels() {
        final List<String> out = new ArrayList<>();
        for (final SideRow row : sideRows()) {
            out.add(row.label());
        }
        return out;
    }

    /** The middle of the side panel's row with that label, or null when there is none. */
    public int[] sideRowPoint(final String label) {
        final int index = sideLabels().indexOf(label);
        return index < 0 ? null : this.explorer.rowCenter(index);
    }

    /** A point on the empty end of the tab strip, past the last tab, or null when the strip is not up. */
    public int[] tabStripEnd() {
        return this.tabs.visible()
                ? new int[] {this.tabs.x() + this.tabs.width() - 3, this.tabs.y() + TAB_H / 2} : null;
    }

    private void drawLanguage(final GuiGraphics g, final UiContext ctx, final IProgrammingLanguage language,
                              final int index, final int x, final int y, final int width, final int height,
                              final boolean hovered, final boolean selected) {
        Draw.text(g, ctx.font(), language.displayName(), x + 2, y + 1, ctx.skin().text());
        final String installed = GameText.resolve(VsCodeTexts.INSTALLED);
        Draw.text(g, ctx.font(), installed, x + width - ctx.font().width(installed) - 2, y + 1,
                ctx.skin().dim());
    }

    private void drawProblemRow(final GuiGraphics g, final UiContext ctx,
                                final IProgrammingLanguage.Complaint complaint, final int index,
                                final int x, final int y, final int width, final int height,
                                final boolean hovered, final boolean selected) {
        final String where = complaint.line() + ":" + complaint.column();
        Draw.text(g, ctx.font(), where, x + 2, y + 1, ctx.skin().dim());
        final int textX = x + 2 + ctx.font().width("00:00") + 4;
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(GameText.resolve(complaint.message()),
                width - (textX - x) - 2), textX, y + 1, PALETTE.get().problem());
    }

    private void onProblemPicked(final int index, final int button, final double mx, final double my) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        final List<IProgrammingLanguage.Complaint> found = complaints();
        if (doc == null || index < 0 || index >= found.size()) {
            return;
        }
        final IProgrammingLanguage.Complaint complaint = found.get(index);
        doc.area().document().setCursor(complaint.line() - 1, Math.max(0, complaint.column() - 1));
    }

    /* The menus, and the palette that holds every one of their entries */

    private ContextMenu.Item item(final Text label, final boolean enabled, final Runnable action) {
        return new ContextMenu.Item(GameText.resolve(label), enabled, action);
    }

    private ContextMenu.Item item(final TextKey label, final boolean enabled, final Runnable action) {
        return item(label.text(), enabled, action);
    }

    private boolean hasDoc() {
        return this.workspace.current() != null;
    }

    private List<ContextMenu.Item> fileMenu() {
        final List<ContextMenu.Item> items = new ArrayList<>(List.of(
                item(StudioTexts.NEW_FILE, this.folderOpen, this::newFile),
                item(StudioTexts.OPEN_FILE_ITEM, this.folderOpen, this::openFileByName),
                item(StudioTexts.OPEN_FOLDER_ITEM, true, this::pickFolder)));
        for (final String path : recent()) {
            items.add(item(StudioTexts.RECENT.with(recentName(path)), true, () -> openRecent(path)));
        }
        items.add(ContextMenu.Item.separator());
        items.add(item(StudioTexts.SAVE, hasDoc(), this.workspace::save));
        items.add(item(StudioTexts.SAVE_AS_ITEM, hasDoc(), this::saveAs));
        items.add(item(StudioTexts.SAVE_ALL, this.workspace.anyDirty(), this.workspace::saveAll));
        items.add(ContextMenu.Item.separator());
        items.add(item(VsCodeTexts.CLOSE_EDITOR, hasDoc(), () -> closeTab(this.workspace.currentIndex())));
        items.add(item(VsCodeTexts.CLOSE_FOLDER, this.folderOpen, this::closeFolder));
        // The window goes by the program's id, whatever its title bar says.
        items.add(item(StudioTexts.EXIT, true, () -> ActiveDesktop.requestClose("jsc:virtual_studio_code")));
        return items;
    }

    private List<ContextMenu.Item> editMenu() {
        return List.of(
                item(StudioTexts.FIND_ITEM, hasDoc(), this::find),
                item(StudioTexts.TOGGLE_LINE_COMMENT, hasDoc(), this::toggleComment));
    }

    private List<ContextMenu.Item> viewMenu() {
        return List.of(
                item(VsCodeTexts.PALETTE_ITEM, true, this::openPalette),
                ContextMenu.Item.separator(),
                item(VsCodeTexts.EXPLORER, this.folderOpen, () -> this.side = Side.EXPLORER),
                item(VsCodeTexts.EXTENSIONS, true, () -> this.side = Side.EXTENSIONS),
                ContextMenu.Item.separator(),
                item(VsCodeTexts.PROBLEMS, true, () -> this.panelTabs.setSelected(PANEL_PROBLEMS)),
                item(StudioTexts.TERMINAL, true, () -> this.panelTabs.setSelected(PANEL_TERMINAL)),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(GameText.resolve(VsCodeTexts.APPEARANCE), List.of(
                        item(StudioTexts.ZOOM_IN, hasDoc(), () -> zoomEditor(1)),
                        item(StudioTexts.ZOOM_OUT, hasDoc(), () -> zoomEditor(-1)),
                        item(StudioTexts.RESET_ZOOM, hasDoc(), () -> setEditorScale(1.0f)))));
    }

    /** The menu the right button opens on the code: the clipboard, then what can be done to the code. */
    private List<ContextMenu.Item> editorMenu() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        final boolean selected = doc != null && doc.area().document().hasSelection();
        return List.of(
                item(StudioTexts.CUT, selected, () -> pressInEditor(GLFW.GLFW_KEY_X)),
                item(StudioTexts.COPY, hasDoc(), () -> pressInEditor(GLFW.GLFW_KEY_C)),
                item(StudioTexts.PASTE, hasDoc(), () -> pressInEditor(GLFW.GLFW_KEY_V)),
                ContextMenu.Item.separator(),
                item(StudioTexts.TOGGLE_LINE_COMMENT, hasDoc(), this::toggleComment),
                ContextMenu.Item.submenu(GameText.resolve(StudioTexts.REFACTOR), List.of(
                        item(StudioTexts.IMPLEMENT_INTERFACE, hasDoc(), this::implementInterface))),
                ContextMenu.Item.separator(),
                item(VsCodeTexts.PALETTE_ITEM, true, this::openPalette));
    }

    /** Sends a Ctrl key to the code area, which is where the clipboard commands live. */
    private void pressInEditor(final int key) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().keyPressed(key, 0, GLFW.GLFW_MOD_CONTROL);
        }
    }

    /** The size the code is drawn at, shared by every open file. */
    private float editorScale = 1.0f;

    private void zoomEditor(final int steps) {
        setEditorScale(this.editorScale + steps * 0.25f);
    }

    private void setEditorScale(final float value) {
        this.editorScale = Math.max(0.75f, Math.min(2.0f, value));
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            doc.area().setScale(this.editorScale);
        }
    }

    /** The menu the right button opens on the code. */
    private final ContextMenu editorContext = new ContextMenu(110, 11);

    /**
     * Escape closes whatever menu or window is up, and takes back what Tab wrote at the terminal, before it means
     * anything to the desktop.
     */
    @Override
    public boolean wantsEscape() {
        return this.editorContext.isOpen() || this.menuBar.isOpen() || this.palette.isOpen()
                || this.ask.isOpen() || this.settings.isOpen() || this.askClose.isOpen()
                || this.typingInTerminal && this.terminal.completing();
    }

    private List<ContextMenu.Item> goMenu() {
        return List.of(
                item(VsCodeTexts.GO_TO_FILE_ITEM, this.folderOpen, this::goToFile),
                item(VsCodeTexts.GO_TO_LINE_ITEM, hasDoc(), this::goToLine));
    }

    private List<ContextMenu.Item> runMenu() {
        final boolean live = this.debug.active();
        final boolean paused = this.debug.paused();
        return List.of(
                live ? item(DebugTexts.CONTINUE, paused, this.debug::resume)
                        : item(DebugTexts.START_DEBUGGING, hasDoc(), this::startDebugging),
                item(VsCodeTexts.RUN_FILE, hasDoc() && !live, this::runFile),
                item(DebugTexts.STOP, live, this.debug::stop),
                item(DebugTexts.RESTART, live, this.debug::restart),
                ContextMenu.Item.separator(),
                item(DebugTexts.STEP_OVER, paused, this.debug::stepOver),
                item(DebugTexts.STEP_INTO, paused, this.debug::stepInto),
                item(DebugTexts.STEP_OUT, paused, this.debug::stepOut),
                ContextMenu.Item.separator(),
                item(DebugTexts.TOGGLE_BREAKPOINT, hasDoc(), this.debugging::toggleAtCaret),
                item(DebugTexts.DELETE_BREAKPOINTS, !this.debug.allBreakpoints().isEmpty(), this.debug::deleteAll),
                item(DebugTexts.ADD_WATCH, true, () -> ask(DebugTexts.ADD_WATCH, "", this.debug::addWatch)),
                ContextMenu.Item.separator(),
                item(VsCodeTexts.BUILD_FILE, hasDoc(), this::buildFile),
                item(VsCodeTexts.BUILD_FOLDER, this.folderOpen && !this.workspace.files().isEmpty(), this::buildFolder),
                item(StudioTexts.STOP, true, () -> this.terminal.run("sigma stop")));
    }

    private List<ContextMenu.Item> terminalMenu() {
        return List.of(
                item(VsCodeTexts.NEW_TERMINAL, true, this::focusTerminal),
                item(VsCodeTexts.CLEAR, true, () -> this.terminal.run("cls")));
    }

    private List<ContextMenu.Item> helpMenu() {
        return List.of(
                item(VsCodeTexts.WELCOME, true, this::closeFolder),
                item(VsCodeTexts.KEYBOARD_SHORTCUTS, true, this::showShortcuts),
                item(VsCodeTexts.ABOUT_ITEM, true, () -> this.workspace.say(GameText.resolve(VsCodeTexts.ABOUT))));
    }

    /** Every command there is, under the name its menu gives it, for the palette. */
    private List<CommandPalette.Entry> commands() {
        final Text sigma = Text.literal(LanguageLevel.SIGMA_SHARP.mark());
        final Text terminal = StudioTexts.TERMINAL.text();
        final Text file = StudioTexts.FILE_MENU.text();
        final Text edit = StudioTexts.EDIT_MENU.text();
        final Text view = StudioTexts.VIEW_MENU.text();
        final Text help = StudioTexts.HELP_MENU.text();
        return List.of(
                command(sigma, DebugTexts.START_DEBUGGING, "F5", this::startDebugging),
                command(sigma, VsCodeTexts.RUN_FILE, "Ctrl+F5", this::runFile),
                command(sigma, DebugTexts.TOGGLE_BREAKPOINT, "F9", this.debugging::toggleAtCaret),
                command(sigma, VsCodeTexts.BUILD_FILE, "Ctrl+Shift+B", this::buildFile),
                command(sigma, VsCodeTexts.BUILD_FOLDER, "", this::buildFolder),
                command(sigma, StudioTexts.STOP, "", () -> this.terminal.run("sigma stop")),
                command(terminal, VsCodeTexts.NEW_TERMINAL, "Ctrl+`", this::focusTerminal),
                command(terminal, VsCodeTexts.CLEAR, "", () -> this.terminal.run("cls")),
                command(file, StudioTexts.NEW_FILE, "", this::newFile),
                command(file, StudioTexts.OPEN_FILE_ITEM, "Ctrl+O", this::openFileByName),
                command(file, StudioTexts.OPEN_FOLDER_ITEM, "", this::pickFolder),
                command(file, StudioTexts.SAVE, "Ctrl+S", this.workspace::save),
                command(file, StudioTexts.SAVE_AS_ITEM, "", this::saveAs),
                command(file, StudioTexts.SAVE_ALL, "", this.workspace::saveAll),
                command(file, VsCodeTexts.CLOSE_FOLDER, "", this::closeFolder),
                command(edit, StudioTexts.FIND_ITEM, "Ctrl+F", this::find),
                command(edit, StudioTexts.TOGGLE_LINE_COMMENT, "", this::toggleComment),
                command(edit, StudioTexts.IMPLEMENT_INTERFACE, "Ctrl+.", this::implementInterface),
                command(view, VsCodeTexts.TOGGLE_PROBLEMS, "Ctrl+Shift+M", () -> this.panelTabs.setSelected(
                        this.panelTabs.selected() == PANEL_PROBLEMS ? PANEL_TERMINAL : PANEL_PROBLEMS)),
                command(view, VsCodeTexts.EXPLORER, "", () -> this.side = Side.EXPLORER),
                command(view, VsCodeTexts.EXTENSIONS, "", () -> this.side = Side.EXTENSIONS),
                command(view, VsCodeTexts.SELECT_LANGUAGE, "Ctrl+K M", this::selectLanguageMode),
                new CommandPalette.Entry(GameText.resolve(VsCodeTexts.GO_TO_FILE_ITEM), "Ctrl+P", this::goToFile),
                new CommandPalette.Entry(GameText.resolve(VsCodeTexts.GO_TO_LINE_ITEM), "Ctrl+G", this::goToLine),
                command(VsCodeTexts.PREFERENCES.text(), VsCodeTexts.OPEN_SETTINGS, "Ctrl+,", this::openSettings),
                command(help, VsCodeTexts.WELCOME, "", this::closeFolder),
                command(help, VsCodeTexts.KEYBOARD_SHORTCUTS, "", this::showShortcuts));
    }

    /* A command as the palette lists it: what it belongs to, then its name, the way the menus read. */
    private static CommandPalette.Entry command(final Text category, final TextKey name, final String keys,
                                                final Runnable action) {
        return new CommandPalette.Entry(GameText.resolve(VsCodeTexts.COMMAND.with(category, name)), keys, action);
    }

    /*
     * Select Language Mode, as a click on the status bar's language opens it: Auto Detect, each language with the
     * extensions it claims and the one this file's extension is configured to, then plain text.
     */
    private void selectLanguageMode() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        final String path = doc.path();
        final IProgrammingLanguage configured = CodeWorkspace.languageOf(path);
        final int dot = path.lastIndexOf('.');
        final String extension = dot < 0 ? "" : path.substring(dot);
        final List<CommandPalette.Entry> entries = new ArrayList<>();
        entries.add(new CommandPalette.Entry(GameText.resolve(VsCodeTexts.AUTO_DETECT), "",
                () -> this.workspace.setLanguageMode(path, "")));
        for (final IProgrammingLanguage language : JsComputersApi.languages().all()) {
            final String claims = "." + String.join(" .", language.sourceExtensions());
            final String detail = "(" + language.id().getPath() + ")  " + (language == configured
                    ? GameText.resolve(VsCodeTexts.CONFIGURED.with(extension)) : claims);
            entries.add(new CommandPalette.Entry(language.displayName(), detail,
                    () -> this.workspace.setLanguageMode(path, language.id().toString())));
        }
        entries.add(new CommandPalette.Entry(GameText.resolve(VsCodeTexts.PLAIN_TEXT),
                "(" + CodeWorkspace.PLAIN_TEXT + ")  .txt",
                () -> this.workspace.setLanguageMode(path, CodeWorkspace.PLAIN_TEXT)));
        this.palette.open(entries, "");
    }

    private void openPalette() {
        this.palette.open(commands(), ">");
    }

    /* What the commands do */

    /* The name a recent entry is listed by: a folder's without the slash it is kept with. */
    private static String recentName(final String entry) {
        return shortName(entry.endsWith(FOLDER_MARK) ? entry.substring(0, entry.length() - FOLDER_MARK.length())
                : entry);
    }

    /* A key that only changes another, which a two-key shortcut waits through. */
    private static boolean modifierKey(final int key) {
        return key == GLFW.GLFW_KEY_LEFT_CONTROL || key == GLFW.GLFW_KEY_RIGHT_CONTROL
                || key == GLFW.GLFW_KEY_LEFT_SHIFT || key == GLFW.GLFW_KEY_RIGHT_SHIFT
                || key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT;
    }

    /* A recent folder is kept with a slash after it, so a folder named with a dot opens as the folder it is. */
    private void openRecent(final String entry) {
        if (entry.endsWith(FOLDER_MARK)) {
            openFolder(entry.substring(0, entry.length() - FOLDER_MARK.length()));
        } else {
            openFile(entry);
        }
    }

    private void pickFolder() {
        this.dialog.openFolder(StudioTexts.OPEN_FOLDER.text(),
                this.folderOpen ? this.workspace.folder() : CodeWorkspace.HOME, this::openFolder);
    }

    /** The system's file window this editor opens, for a test to drive. */
    public FileDialog dialog() {
        return this.dialog;
    }

    private void closeFolder() {
        this.folderOpen = false;
        this.workspace.closeAll();
        this.side = Side.EXPLORER;
    }

    /** Files by name, the palette in its other role. */
    private void goToFile() {
        final List<CommandPalette.Entry> entries = new ArrayList<>();
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            if (!row.file().directory()) {
                final String path = row.file().path();
                entries.add(new CommandPalette.Entry(shortName(path), "", () -> this.workspace.open(path)));
            }
        }
        this.palette.open(entries, "");
    }

    private void openFileByName() {
        this.dialog.openFile(StudioTexts.OPEN_FILE.text(),
                this.folderOpen ? this.workspace.folder() : CodeWorkspace.HOME, FileDialog.Filter.sources(),
                this::openFile);
    }

    private void goToLine() {
        ask(VsCodeTexts.GO_TO_LINE, "", value -> {
            final CodeWorkspace.Doc doc = this.workspace.current();
            try {
                if (doc != null) {
                    doc.area().document().setCursor(Integer.parseInt(value) - 1, 0);
                }
            } catch (final NumberFormatException ignored) {
                this.workspace.say(GameText.resolve(StudioTexts.NOT_A_LINE.with(value)));
            }
        });
    }

    private void find() {
        ask(StudioTexts.FIND, "", needle -> {
            final CodeWorkspace.Doc doc = this.workspace.current();
            if (doc != null && !doc.area().document().find(needle)) {
                this.workspace.say(GameText.resolve(StudioTexts.NO_RESULTS.with(needle)));
            }
        });
    }

    /** Writes the methods the class under the caret promised its interface and left out. */
    private void implementInterface() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            this.workspace.say(GameText.resolve(this.workspace.implementInterface(doc)
                    ? StudioTexts.INTERFACE_IMPLEMENTED : StudioTexts.NOTHING_TO_IMPLEMENT));
        }
    }

    private void toggleComment() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().document().toggleLinePrefix("// ");
            this.workspace.edited();
        }
    }

    private void newFile() {
        ask(StudioTexts.NEW_FILE, "untitled.sgs", name -> {
            if (!name.isEmpty()) {
                final String folder = this.workspace.folder();
                this.workspace.newFile(folder.isEmpty() ? name : folder + "/" + name);
                setTabSize(this.tabSize);
            }
        });
    }

    private void saveAs() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        this.dialog.saveAs(StudioTexts.SAVE_AS.text(), this.workspace.folder(), doc.name(),
                FileDialog.Filter.sources(), this.workspace::saveAs);
    }

    private void openSettings() {
        this.tabStepper.setAmount(this.tabSize);
        this.settings.open();
    }

    private void showShortcuts() {
        this.workspace.say(GameText.resolve(VsCodeTexts.SHORTCUTS));
    }

    private void focusTerminal() {
        this.panelTabs.setSelected(PANEL_TERMINAL);
        this.typingInTerminal = true;
    }

    /** Where the compiler puts what it makes: a build folder beside the sources. */
    private String outputFor(final String path) {
        final String name = shortName(path);
        final int dot = name.lastIndexOf('.');
        final String stem = dot > 0 ? name.substring(0, dot) : name;
        final String folder = this.workspace.folder();
        return (folder.isEmpty() ? "" : folder + "/") + "build/" + stem + ".asm";
    }

    private void buildFile() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        if (doc.dirty()) {
            this.workspace.save();
        }
        final LanguageLevel level = LanguageLevel.ofSource(doc.path());
        if (level == null) {
            this.workspace.say(GameText.resolve(VsCodeTexts.NOT_A_PROGRAM.with(doc.name())));
            return;
        }
        focusTerminal();
        /*
         * Each language is built by its own compiler, so a Σ source is held to what Σ has. The paths are from the
         * disk's root, so the line means the same wherever the terminal stands: in the workspace's folder, as it does.
         */
        enqueue(level.compiler() + " /" + doc.path() + " -o /" + outputFor(doc.path()), false);
    }

    private void runFile() {
        if (this.folderOpen) {
            runFolder();
            return;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null || LanguageLevel.ofSource(doc.path()) == null) {
            return;
        }
        buildFile();
        enqueue("sigma run /" + outputFor(doc.path()), true);
    }

    /*
     * Run with a folder open: the folder is the program, built the way the machine builds one, into its bin, and
     * started once it built.
     */
    private void runFolder() {
        for (final CodeWorkspace.Doc each : this.workspace.docs()) {
            if (each.dirty()) {
                this.workspace.setCurrent(this.workspace.docs().indexOf(each));
                this.workspace.save();
            }
        }
        final String folder = this.workspace.folder();
        this.runName = shortName(folder);
        focusTerminal();
        this.terminal.say(GameText.resolve(VsCodeTexts.RUN_LINE.with(this.runName)), CliStyle.ACCENT);
        enqueue("sigma build \"\\" + folder.replace('/', '\\') + "\" --start", false);
    }

    /**
     * Start Debugging: builds the open file for the debugger, which defines DEBUG and writes the lines the debugger
     * reads, and when it built starts it under the debugger, with the Run and Debug view on show.
     */
    public void startDebugging() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        final LanguageLevel level = LanguageLevel.ofSource(doc.path());
        if (level == null) {
            this.workspace.say(GameText.resolve(VsCodeTexts.NOT_A_PROGRAM.with(doc.name())));
            return;
        }
        if (doc.dirty()) {
            this.workspace.save();
        }
        final String listing = outputFor(doc.path());
        final String name = shortName(listing).replaceAll("\\.[^.]+$", "");
        focusTerminal();
        this.typingInTerminal = false;
        enqueue(level.compiler() + " --debug /" + doc.path() + " -o /" + listing, false);
        enqueue(() -> {
            this.side = Side.RUN;
            this.panelTabs.setSelected(PANEL_DEBUG);
            this.debug.start(listing, name);
        });
    }

    /** The debugger, for what a test asks of it. */
    public StudioDebug debugger() {
        return this.debug;
    }

    /*
     * Where on the disk the source a listing names is: an open file first, then a file of the folder. A build at the
     * prompt names a source by its file name, which ends its path on the disk.
     */
    private String pathOfSource(final String file) {
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            if (StudioDebug.sameFile(doc.path(), file)) {
                return doc.path();
            }
        }
        for (final DiskFilesPayload.WireFile each : this.workspace.files()) {
            if (StudioDebug.sameFile(each.path(), file)) {
                return each.path();
            }
        }
        return null;
    }

    private void buildFolder() {
        final List<DiskFilesPayload.WireFile> files = this.workspace.files();
        if (files.isEmpty()) {
            return;
        }
        /*
         * A folder builds its sources of one language into one program, by that language's own compiler: Σ by scc
         * and Σ# by sgsc. The language is the open file's, or the first source's when the open file is none.
         */
        final CodeWorkspace.Doc open = this.workspace.current();
        LanguageLevel level = open == null ? null : LanguageLevel.ofSource(open.path());
        for (final DiskFilesPayload.WireFile file : files) {
            level = level == null ? LanguageLevel.ofSource(file.path()) : level;
        }
        if (level == null) {
            return;
        }
        final StringBuilder sources = new StringBuilder();
        for (final DiskFilesPayload.WireFile file : files) {
            if (LanguageLevel.ofSource(file.path()) == level) {
                sources.append(" /").append(file.path());
            }
        }
        final StringBuilder line = new StringBuilder(level.compiler()).append(sources);
        final String folder = this.workspace.folder();
        final String stem = folder.isEmpty() ? "programs" : shortName(folder);
        line.append(" -o /").append(folder.isEmpty() ? "" : folder + "/").append("build/").append(stem).append(".asm");
        focusTerminal();
        enqueue(line.toString(), false);
    }

    /**
     * Runs lines at the terminal one after the other, the next only once the machine has answered the
     * one before, since the console runs one command at a time and the run needs the build to be done.
     */
    private void enqueue(final String line, final boolean skipAfterFailure) {
        this.queue.add(new Queued(line, skipAfterFailure, null));
        if (this.terminal.free() && this.queue.size() == 1) {
            runNext();
        }
    }

    /** Does something once the lines queued before it have run, and only when the last of them did not fail. */
    private void enqueue(final Runnable then) {
        this.queue.add(new Queued("", true, then));
        if (this.terminal.free() && this.queue.size() == 1) {
            runNext();
        }
    }

    private void runNext() {
        Queued next = this.queue.poll();
        // A run behind a build that printed an error would start whatever listing an earlier build left.
        while (next != null && next.skipAfterFailure() && this.terminal.failedLastRun()) {
            next = this.queue.poll();
        }
        if (next != null && next.then() != null) {
            next.then().run();
            runNext();
        } else if (next != null) {
            this.terminal.run(next.line());
        }
    }

    /** Asks for one thing in a small window and does something with the answer. */
    private void ask(final TextKey title, final String initial, final Consumer<String> action) {
        this.askTitle = GameText.resolve(title);
        this.askAction = action;
        this.askField.set(initial);
        // A file name opens selected up to its extension, which is the part that gets typed over.
        final int dot = initial.lastIndexOf('.');
        this.askField.selectFirst(dot > 0 ? dot : initial.length());
        this.ask.open();
        this.ask.focus(this.askField);
    }

    private void layoutAsk(final Popup p) {
        this.askField.setBounds(p.x() + 4, p.contentTop() + 3, p.width() - 8, 11);
        this.askOk.setBounds(p.right() - 38, p.bottom() - 15, 34, 11);
    }

    private String closingName() {
        final List<CodeWorkspace.Doc> docs = this.workspace.docs();
        return this.closing >= 0 && this.closing < docs.size() ? docs.get(this.closing).name() : "";
    }

    private void layoutAskClose(final Popup p) {
        final List<UiComponent> c = p.children();
        final int y = p.bottom() - 15;
        c.get(0).setBounds(p.x() + 4, y, 40, 11);
        c.get(1).setBounds(p.x() + 48, y, 60, 11);
        c.get(2).setBounds(p.right() - 44, y, 40, 11);
    }

    /** Closes a tab, asking first when it has changes the disk does not. */
    private void closeTab(final int index) {
        final List<CodeWorkspace.Doc> docs = this.workspace.docs();
        if (index < 0 || index >= docs.size()) {
            return;
        }
        if (docs.get(index).dirty()) {
            this.closing = index;
            this.askClose.open();
            return;
        }
        this.workspace.close(index);
    }

    private void layoutSettings(final Popup p) {
        final List<UiComponent> children = p.children();
        children.get(0).setBounds(p.x() + 4, p.contentTop() + 4, 50, 9);
        this.tabStepper.setBounds(p.x() + 56, p.contentTop() + 2, 96, 12);
        children.get(2).setBounds(p.right() - 38, p.bottom() - 15, 34, 11);
    }

    /* The window */

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        this.workspace.setPalette(InkPalette.forGround(osSkin.isDark()));
        this.terminal.setSkin(osSkin);
    }

    @Override
    public String title() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return this.folderOpen ? shortName(this.workspace.folder()) + " - Virtual Studio Code"
                    : GameText.resolve(VsCodeTexts.WELCOME) + " - Virtual Studio Code";
        }
        return doc.name() + (doc.dirty() ? " *" : "") + " - " + shortName(this.workspace.folder())
                + " - Virtual Studio Code";
    }

    @Override
    public int defaultWidth() {
        return 300;
    }

    @Override
    public int defaultHeight() {
        return 186;
    }

    @Override
    public int minWidth() {
        return 210;
    }

    @Override
    public int minHeight() {
        return 120;
    }

    @Override
    public void onRestored() {
        if (this.folderOpen) {
            this.workspace.refresh();
        }
    }

    @Override
    public void onClosed() {
        // A program being debugged ends with the studio that was debugging it.
        this.debug.close();
        this.workspace.release();
        this.terminal.release();
        this.dialog.release();
    }

    @Override
    public boolean unsavedWork() {
        return this.workspace.anyDirty();
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        this.pointerX = mouseX;
        this.pointerY = mouseY;
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        this.root.setBounds(x, y, width, height);
        this.menuBar.setBounds(x, y, width, MenuBar.HEIGHT);
        this.menuBar.setWindow(x, y, width, height);
        final int top = y + MenuBar.HEIGHT;
        final int bodyTotal = height - MenuBar.HEIGHT - STATUS_H;

        drawRail(g, x, top, bodyTotal);
        this.debugging.follow();
        final boolean sideShown = this.folderOpen || this.side == Side.EXTENSIONS || this.side == Side.RUN;
        // The dividers hold their places between frames, within what the window can afford.
        this.sideW = Math.max(50, Math.min(width - RAIL_W - 100, this.sideW));
        final int sideW = sideShown ? this.sideW : 0;
        // The folder's tree needs no caption over it, its own name being its first row; the extensions do.
        final boolean captioned = this.side == Side.EXTENSIONS;
        if (sideShown) {
            this.skin.panel(g, x + RAIL_W, top, sideW, bodyTotal);
            if (captioned) {
                Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(VsCodeTexts.EXTENSIONS_CAPTION), sideW - 6),
                        x + RAIL_W + 4, top + 1, this.skin.dim());
            }
        }
        // A list that is not on show is hidden outright: one with no room still has rows to draw.
        this.explorer.setVisible(sideShown && this.side != Side.EXTENSIONS && this.side != Side.RUN);
        this.extensions.setVisible(sideShown && this.side == Side.EXTENSIONS);
        this.debugging.layoutView(sideShown && this.side == Side.RUN, x + RAIL_W, top, sideW, bodyTotal);
        this.explorer.setBounds(x + RAIL_W, top, sideW, bodyTotal);
        this.extensions.setBounds(x + RAIL_W, top + CAPTION_H, sideW, bodyTotal - CAPTION_H);
        this.dividerX = sideShown ? x + RAIL_W + sideW : -1000;
        this.bodyTop = top;
        this.bodyBottom = top + bodyTotal;

        final int codeX = x + RAIL_W + sideW;
        final int codeW = width - RAIL_W - sideW;
        final CodeWorkspace.Doc doc = this.workspace.current();
        final boolean welcome = !this.folderOpen && doc == null;
        this.tabs.setVisible(!welcome);
        this.panelTabs.setVisible(!welcome);
        this.problems.setVisible(!welcome);
        this.terminal.setVisible(!welcome);
        if (welcome) {
            this.debugging.hideEditorParts();
            drawWelcome(g, font, codeX, top, codeW, bodyTotal);
        } else {
            this.skin.panel(g, codeX, top, codeW, TAB_H);
            this.tabs.setBounds(codeX, top, codeW, TAB_H);
            this.tabs.setSelected(this.workspace.currentIndex());
            final int bodyY = top + TAB_H;
            final int bodyH = bodyTotal - TAB_H;
            this.panelH = Math.max(TAB_H + 18, Math.min(bodyH - MIN_CODE_H, this.panelH));
            final boolean panelShown = bodyH - this.panelH >= MIN_CODE_H;
            final int codeH = panelShown ? bodyH - this.panelH : bodyH;
            if (doc != null) {
                doc.area().setBounds(codeX, bodyY, codeW, codeH);
            }
            layoutPanel(codeX, bodyY + codeH, codeW, panelShown ? this.panelH : 0);
            this.debugging.layoutSteps(codeX + codeW, bodyY);
            this.dividerY = panelShown ? bodyY + codeH : -1000;
            if (doc == null) {
                drawEmpty(g, font, codeX, bodyY, codeW, codeH);
            }
        }
        this.root.render(g, ctx);
        if (doc != null) {
            doc.area().render(g, ctx);
        }
        if (this.debugging.shows()) {
            this.debugging.drawStatus(g, font, x, y + height - STATUS_H, width, STATUS_H, statusPieces(doc));
        } else {
            drawStatus(g, font, x, y + height - STATUS_H, width, doc);
        }
        // Whatever floats belongs over everything the window drew, the menus last of all.
        this.completions.render(g, ctx);
        this.palette.render(g, ctx, x, top, width);
        if (this.ask.isOpen()) {
            this.ask.renderIn(g, ctx, x, y, width, height);
        }
        if (this.settings.isOpen()) {
            this.settings.renderIn(g, ctx, x, y, width, height);
        }
        if (this.askClose.isOpen()) {
            this.askClose.renderIn(g, ctx, x, y, width, height);
        }
        this.editorContext.render(g, ctx);
        this.menuBar.render(g, ctx);
    }

    private void layoutPanel(final int x, final int y, final int width, final int height) {
        final boolean shown = height > 0;
        final int tab = this.panelTabs.selected();
        this.panelTabs.setVisible(shown);
        this.terminal.setVisible(shown && tab == PANEL_TERMINAL);
        this.problems.setVisible(shown && tab == PANEL_PROBLEMS);
        this.panelTabs.setBounds(x, y, width, TAB_H);
        final int inner = Math.max(0, height - TAB_H);
        this.terminal.setBounds(x, y + TAB_H, width, inner);
        this.problems.setBounds(x, y + TAB_H, width, inner);
        this.debugging.layoutConsole(shown && tab == PANEL_DEBUG, x, y + TAB_H, width, inner);
    }

    /*
     * What the status bar keeps on its right while debugging, from the right edge in: the language, the tab size and
     * the caret's place.
     */
    private List<String> statusPieces(final CodeWorkspace.Doc doc) {
        final List<String> pieces = new ArrayList<>();
        final IProgrammingLanguage language = this.workspace.language();
        if (language != null) {
            pieces.add(language.displayName());
        }
        if (doc != null) {
            pieces.add(GameText.resolve(VsCodeTexts.SPACES.with(this.tabSize)));
            pieces.add(GameText.resolve(EditorTexts.LINE_AND_COLUMN.with(
                    doc.area().document().cursorLine() + 1, doc.area().document().cursorCol() + 1)));
        }
        return pieces;
    }

    /** The rail: Explorer, Search, Run and Extensions, the one showing lit. */
    private void drawRail(final GuiGraphics g, final int x, final int y, final int height) {
        this.skin.panel(g, x, y, RAIL_W, height);
        final Side[] all = {Side.EXPLORER, Side.SEARCH, Side.RUN, Side.EXTENSIONS};
        for (int i = 0; i < all.length; i++) {
            final int iy = y + 4 + i * 13;
            final boolean lit = all[i] == this.side;
            final int color = lit ? this.skin.accent() : this.skin.dim();
            switch (all[i]) {
                case EXPLORER -> {
                    for (int k = 0; k < 3; k++) {
                        g.fill(x + 3, iy + k * 3, x + 11, iy + 1 + k * 3, color);
                    }
                }
                case SEARCH -> {
                    g.fill(x + 3, iy, x + 9, iy + 1, color);
                    g.fill(x + 3, iy, x + 4, iy + 6, color);
                    g.fill(x + 8, iy, x + 9, iy + 6, color);
                    g.fill(x + 3, iy + 5, x + 9, iy + 6, color);
                    g.fill(x + 8, iy + 6, x + 11, iy + 9, color);
                }
                case RUN -> {
                    for (int k = 0; k < 4; k++) {
                        g.fill(x + 4 + k, iy + k, x + 5 + k, iy + 8 - k, color);
                    }
                }
                case EXTENSIONS -> {
                    g.fill(x + 3, iy, x + 7, iy + 4, color);
                    g.fill(x + 7, iy, x + 11, iy + 4, color);
                    g.fill(x + 3, iy + 4, x + 7, iy + 8, color);
                }
            }
            if (lit) {
                g.fill(x, iy - 1, x + 1, iy + 9, this.skin.accent());
            }
        }
    }

    /** The Welcome page: the three ways to begin, what was opened lately, and where to read. */
    private void drawWelcome(final GuiGraphics g, final Font font, final int x, final int y,
                             final int width, final int height) {
        final InkPalette palette = InkPalette.forGround(this.skin.isDark()).get();
        g.fill(x, y, x + width, y + height, palette.ground());
        Draw.pushScissor(g, x, y, x + width, y + height);
        this.links.clear();
        final int left = x + 10;
        int ly = y + 8;
        Draw.text(g, font, "Virtual Studio Code", left, ly, palette.plain());
        ly += 10;
        Draw.text(g, font, GameText.resolve(VsCodeTexts.EDITING_EVOLVED), left, ly, palette.gutterText());
        ly += 14;
        Draw.text(g, font, GameText.resolve(StudioTexts.START), left, ly, palette.plain());
        ly += 10;
        ly = link(g, font, left, ly, GameText.resolve(StudioTexts.NEW_FILE_ITEM), this::newFile, palette);
        ly = link(g, font, left, ly, GameText.resolve(StudioTexts.OPEN_FILE_ITEM), this::pickFolder, palette);
        ly = link(g, font, left, ly, GameText.resolve(StudioTexts.OPEN_FOLDER_ITEM), this::pickFolder, palette);
        ly += 6;
        Draw.text(g, font, GameText.resolve(VsCodeTexts.RECENT_HEADING), left, ly, palette.plain());
        ly += 10;
        final List<String> recent = recent();
        if (recent.isEmpty()) {
            Draw.text(g, font, GameText.resolve(StudioTexts.NOTHING_YET), left, ly, palette.gutterText());
            ly += 9;
        }
        for (final String path : recent) {
            ly = link(g, font, left, ly, recentName(path), () -> openRecent(path), palette);
        }
        final int rightX = x + width / 2 + 6;
        // The right column's words are laid in its width, a line under another, not run past the page's edge.
        final int rightW = Math.max(20, x + width - 8 - rightX);
        int ry = y + 32;
        Draw.text(g, font, GameText.resolve(VsCodeTexts.WALKTHROUGHS), rightX, ry, palette.plain());
        ry += 10;
        ry = paragraph(g, font, GameText.resolve(VsCodeTexts.GET_STARTED), rightX, ry, rightW, palette.gutterText());
        ry = paragraph(g, font, GameText.resolve(VsCodeTexts.WALKTHROUGH_STEPS), rightX, ry, rightW,
                palette.gutterText());
        ry += 5;
        Draw.text(g, font, GameText.resolve(StudioTexts.HELP_MENU), rightX, ry, palette.plain());
        ry += 10;
        ry = link(g, font, rightX, ry, GameText.resolve(VsCodeTexts.SHORTCUTS_LINK), this::showShortcuts, palette);
        link(g, font, rightX, ry, GameText.resolve(VsCodeTexts.PALETTE_LINK), this::openPalette, palette);
        Draw.popScissor(g);
    }

    /* Draws text in lines no wider than {@code width}, broken between words; answers the y under the last line. */
    private static int paragraph(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                                 final int width, final int color) {
        int line = y;
        for (final FormattedCharSequence part : font.split(Component.literal(text), width)) {
            Draw.text(g, font, part, x, line, color);
            line += 9;
        }
        return line;
    }

    private int link(final GuiGraphics g, final Font font, final int x, final int y, final String label,
                     final Runnable action, final InkPalette palette) {
        Draw.text(g, font, label, x, y, palette.of(CodeRuns.Ink.KEYWORD));
        this.links.add(new Link(x, y - 1, font.width(label), 9, action));
        return y + 9;
    }

    private void drawEmpty(final GuiGraphics g, final Font font, final int x, final int y,
                           final int width, final int height) {
        final InkPalette palette = InkPalette.forGround(this.skin.isDark()).get();
        g.fill(x, y, x + width, y + height, palette.ground());
        Draw.pushScissor(g, x, y, x + width, y + height);
        Draw.text(g, font, GameText.resolve(VsCodeTexts.EMPTY), x + 6, y + 6, palette.gutterText());
        Draw.popScissor(g);
    }

    private void drawStatus(final GuiGraphics g, final Font font, final int x, final int y,
                            final int width, final CodeWorkspace.Doc doc) {
        this.skin.statusBar(g, x, y, width, STATUS_H);
        final String where = this.folderOpen ? "[+] " + shortName(this.workspace.folder())
                + (this.runName.isEmpty() ? "" : "   " + GameText.resolve(VsCodeTexts.RUN_STATUS.with(this.runName)))
                : GameText.resolve(VsCodeTexts.NO_FOLDER);
        Draw.text(g, font, where, x + 3, y + 1, this.skin.dim());
        int right = x + width - 3;
        final IProgrammingLanguage language = this.workspace.language();
        this.languageSpan = null;
        if (doc != null) {
            // The language is a button: a click on it picks the language the file is read in.
            final String named = language != null ? language.displayName() : GameText.resolve(VsCodeTexts.PLAIN_TEXT);
            right -= font.width(named);
            Draw.text(g, font, named, right, y + 1, this.skin.dim());
            this.languageSpan = new int[] {right, y, font.width(named), STATUS_H};
            right -= 8;
        }
        if (doc != null) {
            final String spaces = GameText.resolve(VsCodeTexts.SPACES.with(this.tabSize));
            right -= font.width(spaces);
            Draw.text(g, font, spaces, right, y + 1, this.skin.dim());
            right -= 8;
            final String pos = GameText.resolve(EditorTexts.LINE_AND_COLUMN.with(
                    doc.area().document().cursorLine() + 1, doc.area().document().cursorCol() + 1));
            right -= font.width(pos);
            Draw.text(g, font, pos, right, y + 1, this.skin.dim());
        }
        if (!this.workspace.status().isEmpty()) {
            final int from = x + 3 + font.width(where) + 8;
            Draw.text(g, font, font.plainSubstrByWidth(this.workspace.status(), Math.max(0, right - from - 8)),
                    from, y + 1, this.skin.dim());
        }
    }

    /* Input */

    /*
     * The file window is not counted here: it is a window of its own, in front of this one, and the
     * desktop keeps this window from taking anything while it is up.
     */
    private boolean popupOpen() {
        return this.ask.isOpen() || this.settings.isOpen() || this.askClose.isOpen();
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.editorContext.isOpen()) {
            this.editorContext.mouseClicked(mouseX, mouseY, button);
            return;
        }
        final CodeWorkspace.Doc onCode = this.workspace.current();
        final boolean modal = this.ask.isOpen() || this.settings.isOpen() || this.askClose.isOpen() || this.palette.isOpen();
        if (button == 1 && onCode != null && !modal && onCode.area().contains(mouseX, mouseY)) {
            this.editorContext.open(editorMenu(), (int) mouseX, (int) mouseY, window.x(), window.y(),
                    window.width(), window.height());
            return;
        }
        if (this.ask.isOpen()) {
            this.ask.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.settings.isOpen()) {
            this.settings.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.askClose.isOpen()) {
            this.askClose.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.palette.isOpen()) {
            this.palette.mouseClicked(mouseX, mouseY, button);
            return;
        }
        // An open menu gets the click first: on one of its items, on another title, or outside to close.
        if (this.menuBar.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (this.completions.mouseClicked(mouseX, mouseY, button)) {
            this.workspace.edited();
            return;
        }
        this.completions.close();
        final int[] span = this.languageSpan;
        if (span != null && mouseX >= span[0] && mouseX < span[0] + span[2] && mouseY >= span[1]
                && mouseY < span[1] + span[3]) {
            selectLanguageMode();
            return;
        }
        // The rail.
        if (mouseX >= this.root.x() && mouseX < this.root.x() + RAIL_W && mouseY >= this.root.y() + MenuBar.HEIGHT) {
            final int slot = (int) ((mouseY - (this.root.y() + MenuBar.HEIGHT + 3)) / 13);
            switch (slot) {
                case 0 -> this.side = Side.EXPLORER;
                case 1 -> this.workspace.say(GameText.resolve(VsCodeTexts.NO_SEARCH));
                case 2 -> this.side = Side.RUN;
                case 3 -> this.side = Side.EXTENSIONS;
                default -> { }
            }
            return;
        }
        for (final Link link : this.links) {
            if (mouseX >= link.x() && mouseX < link.x() + link.width()
                    && mouseY >= link.y() && mouseY < link.y() + link.height()) {
                link.action().run();
                return;
            }
        }
        // A click on a divider takes hold of it; the drag that follows moves it.
        if (Math.abs(mouseX - this.dividerX) <= GRIP && mouseY >= this.bodyTop && mouseY < this.bodyBottom) {
            this.holding = 1;
            return;
        }
        if (Math.abs(mouseY - this.dividerY) <= GRIP && mouseX > this.dividerX) {
            this.holding = 2;
            return;
        }
        if (this.terminal.contains(mouseX, mouseY)) {
            this.typingInTerminal = true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && doc.area().contains(mouseX, mouseY)) {
            this.typingInTerminal = false;
            doc.area().mouseClicked(mouseX, mouseY, button);
            return;
        }
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.holding == 1) {
            this.sideW = (int) (mouseX - (this.dividerX - this.sideW));
            return;
        }
        if (this.holding == 2) {
            this.panelH = (int) (this.dividerY + this.panelH - mouseY);
            return;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && !modalActive()) {
            doc.area().mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.holding = 0;
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().mouseReleased(mouseX, mouseY, button);
        }
    }

    /** A question it has up, its command palette, its terminal, or a document open in its editor. */
    @Override
    public boolean takesTyping() {
        if (this.ask.isOpen() || this.palette.isOpen() || this.typingInTerminal) {
            return true;
        }
        return !this.settings.isOpen() && !this.askClose.isOpen() && this.workspace.current() != null;
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.ask.isOpen()) {
            return this.ask.charTyped(c);
        }
        if (this.settings.isOpen()) {
            return this.settings.charTyped(c);
        }
        if (this.askClose.isOpen()) {
            return this.askClose.charTyped(c);
        }
        if (this.palette.isOpen()) {
            return this.palette.charTyped(c);
        }
        if (this.typingInTerminal) {
            return this.terminal.charTyped(c);
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null || !doc.area().charTyped(c)) {
            return false;
        }
        this.workspace.edited();
        if (c == '.' || this.completions.isOpen()) {
            offerCompletions(doc);
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        final boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if (this.editorContext.isOpen()) {
            return this.editorContext.keyPressed(key, scanCode, modifiers);
        }
        if (this.ask.isOpen()) {
            return this.ask.keyPressed(key, scanCode, modifiers);
        }
        if (this.settings.isOpen()) {
            return this.settings.keyPressed(key, scanCode, modifiers);
        }
        if (this.askClose.isOpen()) {
            return this.askClose.keyPressed(key, scanCode, modifiers);
        }
        if (this.palette.isOpen()) {
            return this.palette.keyPressed(key, scanCode, modifiers);
        }
        if (this.menuBar.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (this.chordStarted && !modifierKey(key)) {
            // The key after Ctrl+K finishes the shortcut; any other than M ends it with nothing done.
            this.chordStarted = false;
            if (key == GLFW.GLFW_KEY_M) {
                selectLanguageMode();
            }
            return true;
        }
        if (ctrl && !shift && key == GLFW.GLFW_KEY_K) {
            this.chordStarted = true;
            return true;
        }
        if (ctrl && shift && key == GLFW.GLFW_KEY_P) {
            openPalette();
            return true;
        }
        if (ctrl && shift && key == GLFW.GLFW_KEY_B) {
            buildFile();
            return true;
        }
        if (ctrl && shift && key == GLFW.GLFW_KEY_M) {
            this.panelTabs.setSelected(this.panelTabs.selected() == PANEL_PROBLEMS ? PANEL_TERMINAL : PANEL_PROBLEMS);
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_P) {
            goToFile();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_G) {
            goToLine();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_F) {
            find();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_O) {
            pickFolder();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_S) {
            this.workspace.save();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_COMMA) {
            openSettings();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_W) {
            closeTab(this.workspace.currentIndex());
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_PERIOD) {
            implementInterface();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_GRAVE_ACCENT) {
            focusTerminal();
            return true;
        }
        if (this.debug.keyPressed(key, modifiers, this::startDebugging, this::runFile, this.debugging::toggleAtCaret)) {
            return true;
        }
        if (this.typingInTerminal) {
            return this.terminal.keyPressed(key, scanCode, modifiers);
        }
        if (this.completions.keyPressed(key, scanCode, modifiers)) {
            this.workspace.edited();
            return true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return false;
        }
        if (ctrl && key == GLFW.GLFW_KEY_SPACE) {
            offerCompletions(doc);
            return true;
        }
        if (doc.area().keyPressed(key, scanCode, modifiers)) {
            this.workspace.edited();
            if (this.completions.isOpen()) {
                offerCompletions(doc);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return this.typingInTerminal && this.terminal.keyReleased(key, scanCode, modifiers);
    }

    private void offerCompletions(final CodeWorkspace.Doc doc) {
        final CodeArea area = doc.area();
        this.completions.offer(area, doc.path(), this.workspace.siblingsOf(doc),
                new int[] {area.x(), area.y(), area.width(), area.height()});
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.palette.isOpen()) {
            return this.palette.mouseScrolled(0, 0, delta);
        }
        if (this.typingInTerminal) {
            return this.terminal.mouseScrolled(this.pointerX, this.pointerY, delta);
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return this.explorer.mouseScrolled(this.explorer.x(), this.explorer.y(), delta);
        }
        return doc.area().mouseScrolled(doc.area().x(), doc.area().y(), delta);
    }

    @Override
    public boolean modalActive() {
        return popupOpen();
    }

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        final String message = doc.area().messageAt(mouseX, mouseY);
        if (!message.isEmpty()) {
            g.renderTooltip(font, Component.literal(message), mouseX, mouseY);
        }
    }

    /** This editor's colours: a problem's message in the Problems panel. */
    private record Colours(int problem) {
    }
}
