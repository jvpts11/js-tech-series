/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaSemantics;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.sem.IMemberSymbol;
import dev.jstech.computers.sigma.sem.NamedType;
import dev.jstech.computers.operation.payload.DeleteFilePayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.MkdirPayload;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.computers.os.edit.ProblemReport;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.program.cli.CliStyle;
import net.neoforged.neoforge.network.PacketDistributor;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.MenuBar;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Exposure: the editor that reads the whole folder rather than the file in front of you.
 *
 * <p>It offers nothing as you type, on purpose. What it has instead is every complaint from every
 * program in the folder, in one table, which is the only way to find out that changing something
 * shared broke three programs nobody has open. Beside the code it keeps an outline of what the open
 * file declares, so a long program can be walked without scrolling it.
 *
 * <p>Around that it is an editor like the others: files are made, opened, saved and closed from the
 * File menu, a folder is picked to work in, the right button on the code offers the clipboard and the
 * refactorings, and a program is built and run at the machine's terminal.
 */
@PaletteHolder
public final class ExposureApp implements IDesktopApp {

    /** The problems table's ink for what the compiler said, {@code jsc:app/exposure}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/exposure",
            new Colours(0xFFC0392B));

    private static final int TOOLBAR_H = 13;
    private static final int SIDE_W = 74;
    private static final int OUTLINE_W = 68;
    private static final int CAPTION_H = 9;
    private static final int TAB_H = 10;
    private static final int STATUS_H = 9;
    private static final int ROW_H = 9;
    /** The file list's rows hold a 16-pixel icon, so they are taller than the dense lists of the rest. */
    private static final int FILE_ROW_H = 17;
    private static final int FILE_TEXT_DY = 5;
    private static final int DOCK_H = 54;
    /** The dock's panes: the problems table, what the compiler said, and the console. */
    private static final int DOCK_PROBLEMS = 0;
    private static final int DOCK_SAID = 1;
    private static final int DOCK_CONSOLE = 2;
    /** How far each level of the tree is set in, and the room its folders' marks take. */
    private static final int TREE_STEP = 6;
    private static final int TREE_CHEVRON_W = 6;
    private static final long DOUBLE_CLICK_MS = 400L;
    private static final int MIN_CODE_H = 36;
    /** The problems table's columns: the file's name, then the line, then what was said. */
    private static final int NAME_W = 68;
    private static final int LINE_W = 26;
    /** What the program is called, and the key its window goes by, which is its id. */
    private static final String NAME = "Exposure";
    private static final String KEY = "jsc:exposure";
    /* What stands just before a type's name where it is declared: one of the words that make a type. */
    private static final Pattern TYPE_KEYWORD =
            Pattern.compile("(?:^|\\s)(?:class|struct|interface|enum|record|delegate)$");
    /*
     * What stands just before a member's name where it is declared: its type, or a modifier before a constructor;
     * not a word that only uses a name, nor a dot or an operator.
     */
    private static final Pattern MEMBER_TYPE = Pattern.compile(
            "(?:^|\\s)(?!(?:return|new|throw|await|case|else|in|is|as|out|ref|var)$)[\\w<>\\[\\],?]*[\\w>\\]?]$");

    /** One line of the outline: how deep it sits, what it says, and the line it stands on. */
    private record Outline(int depth, String label, int line) {
    }

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private OsSkin skin = OsSkin.fallback();

    private final Panel root = new Panel();
    private final MenuBar menuBar = new MenuBar(92, 10);
    /** The Package Explorer: the workspace as a tree, each project a folder of src, res and bin. */
    private final ListView<CodeWorkspace.TreeRow> explorer;
    private final TabStrip tabs;
    private final ListView<Outline> outline;
    private final ListView<ProblemReport.Row> problems;
    /** Under the code: the problems table, what the compiler said line by line, and the console the runs use. */
    private final TabStrip dockTabs;
    private final ListView<String> compilerLines;
    private final ShellView console;
    private final ExposureWizard wizard;
    /** What the right button opens on a row of the Package Explorer. */
    private final ContextMenu treeContext = new ContextMenu(110, 11);
    private final Button survey;
    private final Button runButton;
    /* The row clicked last in the tree and when, so a second click on it straight after opens it. */
    private int lastTreeRow = -1;
    private long lastTreeClickAt;
    /** The system's file window, for everything the editor opens or saves by choosing on the disk. */
    private final FileDialog dialog;
    private final PrintDialog printDialog;
    private final ContextMenu editorContext = new ContextMenu(110, 11);

    /* The small window that asks for one thing: a file's name, a line number. */
    private final Popup ask = new Popup(() -> this.askTitle, 150, 44).setLayouter(this::layoutAsk);
    private final TextField askField = new TextField(64);
    private final Button askOk;
    private String askTitle = "";
    private Consumer<String> askAction = value -> { };

    /* The question asked before a file with changes is closed. */
    private final Popup askClose = new Popup(() -> GameText.resolve(StudioTexts.SAVE_CHANGES.with(closingName())),
            176, 40).setLayouter(this::layoutAskClose);
    private int closing = -1;

    /** The outline of the open file, read again only when its text changes. */
    private List<Outline> outlineRows = List.of();
    /* The text the outline was read from, and at which of its edits: a file opened again is a new text. */
    @Nullable
    private TextDocument outlineOf;
    private long outlineRevision;
    /** The size the code is drawn at, shared by every open file. */
    private float editorScale = 1.0f;

    public ExposureApp(final IHostAddress host) {
        this.host = host;
        this.workspace = new CodeWorkspace(host);
        this.dialog = new FileDialog(host, this);
        this.printDialog = new PrintDialog(host, this);
        this.explorer = this.root.add(new ListView<>(this.workspace::tree, FILE_ROW_H, this::drawTreeRow))
                .setSelectable(true).setOnClick(this::onTreeRow);
        this.tabs = this.root.add(new TabStrip(this.workspace::tabLabels).fitToLabels(10).setUnderline(false)
                .setCloseable(this::closeTab));
        this.tabs.setOnSelect(this.workspace::setCurrent);
        this.outline = this.root.add(new ListView<>(this::outlineRows, ROW_H, this::drawOutlineRow))
                .setOnClick(this::onOutlinePicked);
        this.problems = this.root.add(new ListView<>(this.workspace::folderProblems, ROW_H, this::drawProblemRow))
                .setOnClick(this::onProblemPicked);
        this.dockTabs = this.root.add(new TabStrip(() -> List.of(
                GameText.resolve(ExposureTexts.PROBLEMS.with(this.workspace.folderProblems().size())),
                GameText.resolve(ExposureTexts.COMPILER_SAID), GameText.resolve(ExposureTexts.CONSOLE)))
                .fitToLabels(10).setUnderline(true));
        this.compilerLines = this.root.add(new ListView<>(this::compilerSaid, ROW_H, this::drawCompilerLine));
        this.console = this.root.add(new ShellView(host, false, ""));
        this.wizard = new ExposureWizard(host, this.workspace::folder, this::openFile, () -> this.skin.iconSet());
        this.survey = this.root.add(new Button(GameText.resolve(ExposureTexts.REBUILD_ALL_BUTTON),
                this.workspace::surveyFolder));
        this.runButton = this.root.add(new Button(">", () -> runAs(false)).setPrimary(true));
        this.root.add(this.menuBar);
        this.menuBar.add(GameText.resolve(StudioTexts.FILE_MENU), this::fileMenu)
                .add(GameText.resolve(ExposureTexts.SOURCE_MENU), this::sourceMenu)
                .add(GameText.resolve(StudioTexts.PROJECT_MENU), this::projectMenu)
                .add(GameText.resolve(ExposureTexts.RUN_MENU), this::runMenu);
        this.ask.add(this.askField);
        this.askOk = this.ask.add(new Button(GameText.resolve(StudioTexts.OK), () -> {
            this.ask.close();
            this.askAction.accept(this.askField.edit().trim());
        }).setPrimary(true));
        this.askField.setOnEnter(value -> this.askOk.mouseClicked(this.askOk.center()[0], this.askOk.center()[1], 0));
        this.askClose.add(new Button(GameText.resolve(StudioTexts.SAVE), () -> {
            this.askClose.close();
            final int index = this.closing;
            this.workspace.saveAndClose(index);
        }).setPrimary(true));
        this.askClose.add(new Button(GameText.resolve(StudioTexts.DONT_SAVE), () -> {
            this.askClose.close();
            this.workspace.close(this.closing);
        }));
        this.askClose.add(new Button(GameText.resolve(StudioTexts.CANCEL), this.askClose::close));
        this.workspace.refresh();
        this.workspace.surveyFolder();
    }

    /* The menus */

    private ContextMenu.Item item(final TextKey label, final boolean enabled, final Runnable action) {
        return new ContextMenu.Item(GameText.resolve(label), enabled, action);
    }

    private boolean hasDoc() {
        return this.workspace.current() != null;
    }

    private List<ContextMenu.Item> fileMenu() {
        return List.of(
                item(ExposureTexts.NEW_PROJECT_ITEM, true, this.wizard::open),
                item(StudioTexts.NEW_FILE_ITEM, true, this::newFile),
                item(StudioTexts.OPEN_FILE_ITEM, true, this::openFileByName),
                item(StudioTexts.OPEN_FOLDER_ITEM, true, this::pickFolder),
                ContextMenu.Item.separator(),
                item(StudioTexts.SAVE, hasDoc(), this::save),
                item(StudioTexts.SAVE_AS_ITEM, hasDoc(), this::saveAs),
                item(StudioTexts.SAVE_ALL, this.workspace.anyDirty(), () -> {
                    this.workspace.saveAll();
                    this.workspace.surveyFolder();
                }),
                ContextMenu.Item.separator(),
                item(PrintTexts.PRINT_MENU, hasDoc(), this::print),
                ContextMenu.Item.separator(),
                item(ExposureTexts.CLOSE_FILE, hasDoc(), () -> closeTab(this.workspace.currentIndex())),
                item(StudioTexts.EXIT, true, () -> ActiveDesktop.requestClose(KEY)));
    }

    private List<ContextMenu.Item> sourceMenu() {
        return List.of(
                item(StudioTexts.TOGGLE_LINE_COMMENT, hasDoc(), this::toggleComment),
                item(StudioTexts.GO_TO_LINE_ITEM, hasDoc(), this::goToLine),
                ContextMenu.Item.submenu(GameText.resolve(StudioTexts.REFACTOR), List.of(
                        item(StudioTexts.IMPLEMENT_INTERFACE, hasDoc(), this::implementInterface))),
                ContextMenu.Item.separator(),
                item(StudioTexts.ZOOM_IN, hasDoc(), () -> zoomEditor(1)),
                item(StudioTexts.ZOOM_OUT, hasDoc(), () -> zoomEditor(-1)),
                item(StudioTexts.RESET_ZOOM, hasDoc(), () -> setEditorScale(1.0f)));
    }

    private List<ContextMenu.Item> projectMenu() {
        final boolean picked = pickedProject() != null;
        return List.of(
                item(ExposureTexts.NEW_PROJECT_ITEM, true, this.wizard::open),
                item(ExposureTexts.REBUILD_ALL, true, this.workspace::surveyFolder),
                item(ExposureTexts.BUILD_PROJECT, picked, this::buildProject),
                item(ExposureTexts.CLEAN, picked, this::cleanProject),
                item(ExposureTexts.PROPERTIES, picked, this::projectProperties));
    }

    private List<ContextMenu.Item> runMenu() {
        return List.of(
                ContextMenu.Item.submenu(GameText.resolve(ExposureTexts.RUN_AS), runAsItems()),
                item(ExposureTexts.RUN_AT_TERMINAL, hasDoc(), this::runAtTerminal));
    }

    /* Run As: the project as an application, or as a service, in the language it is written in. */
    private List<ContextMenu.Item> runAsItems() {
        final String mark = projectLanguage().mark();
        final boolean picked = pickedProject() != null;
        return List.of(
                new ContextMenu.Item(GameText.resolve(ExposureTexts.AS_APPLICATION.with(mark)), picked,
                        () -> runAs(false)),
                new ContextMenu.Item(GameText.resolve(ExposureTexts.AS_SERVICE.with(mark)), picked,
                        () -> runAs(true)));
    }

    /** What the right button opens on a row of the Package Explorer. */
    private List<ContextMenu.Item> treeMenu() {
        final boolean picked = pickedProject() != null;
        return List.of(
                ContextMenu.Item.submenu(GameText.resolve(ExposureTexts.RUN_AS), runAsItems()),
                ContextMenu.Item.separator(),
                item(ExposureTexts.BUILD_PROJECT, picked, this::buildProject),
                item(ExposureTexts.CLEAN, picked, this::cleanProject),
                ContextMenu.Item.separator(),
                item(ExposureTexts.PROPERTIES, picked, this::projectProperties));
    }

    /*
     * The project the Package Explorer's picked row belongs to: the folder at the top of the workspace it is in, or
     * null when nothing is picked.
     */
    private String pickedProject() {
        final List<CodeWorkspace.TreeRow> rows = this.workspace.tree();
        int index = this.explorer.selected();
        if (index < 0 || index >= rows.size()) {
            return null;
        }
        while (index > 0 && rows.get(index).depth() > 0) {
            index--;
        }
        final CodeWorkspace.TreeRow top = rows.get(index);
        return top.file().directory() ? top.file().path() : null;
    }

    /* The language of the picked project's sources, as far as the tree shows them: Σ# unless it holds only Σ. */
    private LanguageLevel projectLanguage() {
        final String project = pickedProject();
        LanguageLevel found = null;
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            final LanguageLevel level = project != null && row.file().path().startsWith(project + "/")
                    ? LanguageLevel.ofSource(row.file().path()) : null;
            if (level != null && (found == null || level.full())) {
                found = level;
            }
        }
        return found == null ? LanguageLevel.SIGMA_SHARP : found;
    }

    /* Run As: the project built the way the machine builds one, into its bin, and started, in the console. */
    private void runAs(final boolean service) {
        final String project = pickedProject();
        if (project == null) {
            this.workspace.say(GameText.resolve(ExposureTexts.NO_PROJECT));
            return;
        }
        this.workspace.saveAll();
        final String mark = projectLanguage().mark();
        final String kind = GameText.resolve((service ? ExposureTexts.SERVICE : ExposureTexts.APPLICATION).with(mark));
        showConsole();
        this.console.say(GameText.resolve(ExposureTexts.STARTED.with(shortName(project), kind,
                "C:\\" + project.replace('/', '\\') + "\\bin")), CliStyle.DIM);
        this.console.run("sigma build \"\\" + project.replace('/', '\\') + "\" --start");
    }

    private void buildProject() {
        final String project = pickedProject();
        if (project != null) {
            this.workspace.saveAll();
            showConsole();
            this.console.run("sigma build \"\\" + project.replace('/', '\\') + "\"");
        }
    }

    /* Clean: the project's bin goes, with everything built into it, and an empty one stands in its place. */
    private void cleanProject() {
        final String project = pickedProject();
        if (project == null) {
            return;
        }
        PacketDistributor.sendToServer(new DeleteFilePayload(this.host, project + "/bin"));
        PacketDistributor.sendToServer(new MkdirPayload(this.host, project + "/bin"));
        this.workspace.say(GameText.resolve(ExposureTexts.CLEANED.with(shortName(project))));
        this.workspace.refresh();
    }

    /* Properties: the project's own file, which says what it is, opened to read and change. */
    private void projectProperties() {
        final String project = pickedProject();
        if (project == null) {
            return;
        }
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            if (row.file().path().startsWith(project + "/") && ProjectFile.isProjectFile(row.file().path())) {
                openFile(row.file().path());
                return;
            }
        }
        this.workspace.say(GameText.resolve(ExposureTexts.NO_PROJECT));
    }

    /* The status line's count: of the workspace's projects, the folders at its top, how many have problems. */
    private String programsWithProblems() {
        int programs = 0;
        int troubled = 0;
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            if (row.depth() != 0 || !row.file().directory()) {
                continue;
            }
            programs++;
            final String inside = row.file().path() + "/";
            if (this.workspace.folderProblems().stream().anyMatch(problem -> problem.path().startsWith(inside))) {
                troubled++;
            }
        }
        return GameText.resolve(ExposureTexts.WITH_PROBLEMS.with(troubled, programs));
    }

    private void showConsole() {
        this.dockTabs.setSelected(DOCK_CONSOLE);
    }

    private static String shortName(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    /* What the compiler said, a line a complaint, the way a build prints it. */
    private List<String> compilerSaid() {
        final List<String> out = new ArrayList<>();
        for (final ProblemReport.Row row : this.workspace.folderProblems()) {
            out.add(GameText.resolve(row.complaint().text()));
        }
        return out;
    }

    private void drawCompilerLine(final GuiGraphics g, final UiContext ctx, final String line, final int index,
                                  final int x, final int y, final int width, final int height,
                                  final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(line, width - 4), x + 2, y + 1,
                PALETTE.get().complaintInk());
    }

    /** The menu the right button opens on the code. */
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
                        item(StudioTexts.IMPLEMENT_INTERFACE, hasDoc(), this::implementInterface))));
    }

    /* The source file open now, as text, to the machine's printer by way of the system's Print window. */
    private void print() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            final String name = doc.path().substring(doc.path().lastIndexOf('/') + 1);
            this.printDialog.show(PrintDialog.Document.text(name, ActiveDesktop.windowName(KEY), doc.area().text()));
        }
    }

    private void pressInEditor(final int key) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().keyPressed(key, 0, GLFW.GLFW_MOD_CONTROL);
            this.workspace.edited();
        }
    }

    /* The file actions */

    private void newFile() {
        ask(StudioTexts.NEW_FILE, "untitled.sgs", name -> {
            if (!name.isEmpty()) {
                createFile(name);
            }
        });
    }

    /** Makes an empty file called {@code name} in the folder and opens it, as New File does. */
    public void createFile(final String name) {
        final String folder = this.workspace.folder();
        this.workspace.newFile(folder.isEmpty() ? name : folder + "/" + name);
        applyScale();
    }

    private void openFileByName() {
        this.dialog.openFile(StudioTexts.OPEN_FILE.text(), this.workspace.folder(), FileDialog.Filter.sources(),
                this::openFile);
    }

    private void pickFolder() {
        this.dialog.openFolder(StudioTexts.OPEN_FOLDER.text(), this.workspace.folder(), folder -> {
            this.workspace.setFolder(folder);
            this.workspace.surveyFolder();
        });
    }

    /** Shows the Open File window, as the File menu does; a test drives it from here. */
    public void showOpenFileDialog() {
        openFileByName();
    }

    /** The system's file window this editor opens, for a test to drive. */
    public FileDialog dialog() {
        return this.dialog;
    }

    private void save() {
        /*
         * Saving is what makes the disk disagree with the table, so the survey is run again: the
         * point of this editor is that the report is about what is really there.
         */
        this.workspace.save();
        this.workspace.surveyFolder();
    }

    private void saveAs() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        this.dialog.saveAs(StudioTexts.SAVE_AS.text(), this.workspace.folder(), doc.name(),
                FileDialog.Filter.sources(), path -> {
                    this.workspace.saveAs(path);
                    this.workspace.surveyFolder();
                });
    }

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

    private String closingName() {
        final List<CodeWorkspace.Doc> docs = this.workspace.docs();
        return this.closing >= 0 && this.closing < docs.size() ? docs.get(this.closing).name() : "";
    }

    private void toggleComment() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().document().toggleLinePrefix("// ");
            this.workspace.edited();
        }
    }

    private void goToLine() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        ask(StudioTexts.GO_TO_LINE, String.valueOf(doc.area().document().cursorLine() + 1), typed -> {
            try {
                final int line = Integer.parseInt(typed.trim());
                doc.area().document().setCursor(Math.max(0, line - 1), 0);
            } catch (final NumberFormatException ignored) {
                this.workspace.say(GameText.resolve(StudioTexts.NOT_A_LINE.with(typed)));
            }
        });
    }

    private void implementInterface() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            this.workspace.say(GameText.resolve(this.workspace.implementInterface(doc)
                    ? StudioTexts.INTERFACE_IMPLEMENTED : StudioTexts.NOTHING_TO_IMPLEMENT));
        }
    }

    /** Compiles the open file on its own and runs what came out, at the machine's terminal. */
    private void runAtTerminal() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        final LanguageLevel level = LanguageLevel.ofSource(doc.path());
        if (level == null) {
            this.workspace.say(GameText.resolve(ExposureTexts.NOT_A_PROGRAM.with(doc.name())));
            return;
        }
        this.workspace.save();
        final String source = doc.path();
        final int dot = source.lastIndexOf('.');
        final String built = (dot > source.lastIndexOf('/') ? source.substring(0, dot) : source) + ".asm";
        // Each language is built by its own compiler, so a Σ source is held to what Σ has.
        ActiveDesktop.requestTypeAtTerminal(
                List.of(level.compiler() + " " + quote(source), "sigma run " + quote(built)));
    }

    private static String quote(final String path) {
        return path.contains(" ") ? "\"" + path + "\"" : path;
    }

    private void zoomEditor(final int steps) {
        setEditorScale(this.editorScale + steps * 0.25f);
    }

    private void setEditorScale(final float value) {
        this.editorScale = Math.max(0.75f, Math.min(2.0f, value));
        applyScale();
    }

    private void applyScale() {
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            doc.area().setScale(this.editorScale);
        }
    }

    /** Asks for one thing in a small window and does something with the answer. */
    private void ask(final TextKey title, final String initial, final Consumer<String> action) {
        this.askTitle = GameText.resolve(title);
        this.askAction = action;
        this.askField.set(initial);
        final int dot = initial.lastIndexOf('.');
        this.askField.selectFirst(dot > 0 ? dot : initial.length());
        this.ask.open();
        this.ask.focus(this.askField);
    }

    private void layoutAsk(final Popup p) {
        this.askField.setBounds(p.x() + 4, p.contentTop() + 3, p.width() - 8, 11);
        this.askOk.setBounds(p.right() - 38, p.bottom() - 15, 34, 11);
    }

    private void layoutAskClose(final Popup p) {
        final List<UiComponent> c = p.children();
        final int by = p.bottom() - 15;
        c.get(0).setBounds(p.right() - 134, by, 38, 11);
        c.get(1).setBounds(p.right() - 92, by, 50, 11);
        c.get(2).setBounds(p.right() - 38, by, 34, 11);
    }

    /* What a test reads */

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

    /** The folder the editor is on. */
    public String folder() {
        return this.workspace.folder();
    }

    /** The names of the programs the folder holds, as the package list shows them. */
    public List<String> fileNames() {
        final List<String> out = new ArrayList<>();
        for (final DiskFilesPayload.WireFile file : this.workspace.files()) {
            out.add(ProblemReport.nameOf(file.path()));
        }
        return out;
    }

    /** How many complaints the table holds, over every program in the folder. */
    public int problemCount() {
        return this.workspace.folderProblems().size();
    }

    /** Whether the small asking window is up. */
    public boolean asking() {
        return this.ask.isOpen();
    }

    /** The desktop-local centre of the menu bar's {@code title}, where a test clicks to open it; null for none. */
    public int[] menuTitlePoint(final String title) {
        return this.menuBar.titleCenter(this.menuBar.titles().indexOf(title));
    }

    /** Whether a menu is dropped down from the bar. */
    public boolean menuOpen() {
        return this.menuBar.isOpen();
    }

    /** The desktop-local centre of the open menu's {@code index}-th entry, where a test clicks it. */
    public int[] menuItemPoint(final int index) {
        return this.menuBar.menu().itemCenter(index);
    }

    /** Whether the folder picker is up. */
    public boolean pickingFolder() {
        return this.dialog.isOpen();
    }

    /* The lists */

    private void drawTreeRow(final GuiGraphics g, final UiContext ctx, final CodeWorkspace.TreeRow row,
                             final int index, final int x, final int y, final int width, final int height,
                             final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        final DiskFilesPayload.WireFile file = row.file();
        int textX = x + 2 + row.depth() * TREE_STEP;
        // A folder shows whether it is opened out, the way the editor it imitates marks one.
        if (file.directory()) {
            Draw.text(g, ctx.font(), this.workspace.isExpanded(file.path()) ? "v" : ">", textX, y + FILE_TEXT_DY,
                    ctx.skin().dim());
        }
        textX += TREE_CHEVRON_W;
        FileIcons.draw(g, textX, y, FileIcons.kindOfPath(file.path(), file.directory()), this.skin.iconSet());
        textX += FileIcons.SIZE + 3;
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(shortName(file.path()), x + width - textX - 2),
                textX, y + FILE_TEXT_DY, ctx.skin().listRowText(selected));
    }

    /*
     * A click on a row of the tree picks it; a second click on the same row straight after opens it, a file onto a
     * tab and a folder out into what it holds.
     */
    private void onTreeRow(final int index, final int button, final double mx, final double my) {
        final List<CodeWorkspace.TreeRow> rows = this.workspace.tree();
        if (index < 0 || index >= rows.size()) {
            this.lastTreeRow = -1;
            return;
        }
        final long now = System.currentTimeMillis();
        final boolean twice = index == this.lastTreeRow && now - this.lastTreeClickAt < DOUBLE_CLICK_MS;
        this.lastTreeRow = index;
        this.lastTreeClickAt = now;
        if (!twice) {
            return;
        }
        this.lastTreeRow = -1;
        final DiskFilesPayload.WireFile file = rows.get(index).file();
        if (file.directory()) {
            this.workspace.toggleFolder(file.path());
        } else {
            openFile(file.path());
        }
    }

    /**
     * The open file's own shape: the types it declares and what each of them has.
     *
     * <p>Read from the checker rather than from the text, so it says what the program actually declares
     * and not what looks like a declaration. It is read again only when the text changes, because
     * walking a program to draw a panel every frame is work for nothing.
     */
    private List<Outline> outlineRows() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return List.of();
        }
        // The revision moves with every edit, so the text is not copied and hashed on every frame.
        final TextDocument document = doc.area().document();
        if (document == this.outlineOf && document.revision() == this.outlineRevision) {
            return this.outlineRows;
        }
        final String text = doc.area().text();
        final List<Outline> rows = new ArrayList<>();
        if (LanguageLevel.ofSource(doc.path()) != null) {
            // Tolerantly, as completion reads it: a file being typed seldom parses, and is when the outline is needed.
            for (final NamedType type : SigmaSemantics.checkTolerant(
                    List.of(new SourceFile(doc.name(), text))).model().declaredTypes()) {
                rows.add(new Outline(0, type.name(), 0));
                for (final IMemberSymbol member : type.members()) {
                    rows.add(new Outline(1, describe(member), 0));
                }
            }
        }
        this.outlineRows = rows;
        this.outlineOf = document;
        this.outlineRevision = document.revision();
        return rows;
    }

    /** A member as the outline shows it: its name and what it gives back. */
    private static String describe(final IMemberSymbol member) {
        return switch (member) {
            case IMemberSymbol.MethodSymbol method ->
                    method.name() + "() : " + method.returnType().describe();
            case IMemberSymbol.PropertySymbol property ->
                    property.name() + " : " + property.type().describe();
            case IMemberSymbol.FieldSymbol field -> field.name() + " : " + field.type().describe();
            case IMemberSymbol.EventSymbol event -> event.name() + " : " + event.delegateType().describe();
            case IMemberSymbol.ConstructorSymbol constructor -> constructor.name() + "()";
        };
    }

    private void drawOutlineRow(final GuiGraphics g, final UiContext ctx, final Outline row, final int index,
                                final int x, final int y, final int width, final int height,
                                final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(row.label(), width - 4 - row.depth() * 5),
                x + 2 + row.depth() * 5, y + 1, ctx.skin().listRowText(selected));
    }

    /**
     * Clicking an outline row goes to what it names.
     *
     * <p>The checker records where a name was written for its own complaints, not for a panel to jump
     * by, so the line is found by looking for the declaration in the text: the whole name, outside a
     * comment, after a type's keyword for a type and after its type for a member, a member looked for
     * after the type it belongs to. Where no line reads as its declaration, the first whole name is gone to.
     */
    private void onOutlinePicked(final int index, final int button, final double mx, final double my) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        final List<Outline> rows = outlineRows();
        if (doc == null || index < 0 || index >= rows.size()) {
            return;
        }
        final TextDocument text = doc.area().document();
        int from = 0;
        for (int row = index - 1; row >= 0 && rows.get(index).depth() > 0; row--) {
            if (rows.get(row).depth() == 0) {
                from = Math.max(0, declaredAt(text, nameOf(rows.get(row)), 0, true)[0]);
                break;
            }
        }
        final int[] at = declaredAt(text, nameOf(rows.get(index)), from, rows.get(index).depth() == 0);
        if (at[0] >= 0) {
            text.setCursor(at[0], at[1]);
        }
    }

    private static String nameOf(final Outline row) {
        return row.label().split("[ (:]", 2)[0];
    }

    /* Where {@code name} is declared from line {@code from} on, as its line and column; the line -1 for nowhere. */
    private static int[] declaredAt(final TextDocument text, final String name, final int from, final boolean type) {
        int[] first = {-1, 0};
        for (int line = from; line < text.lineCount(); line++) {
            final String written = text.line(line);
            final String trimmed = written.strip();
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
                continue;
            }
            for (int at = written.indexOf(name); at >= 0; at = written.indexOf(name, at + 1)) {
                if (!wholeName(written, at, name.length())) {
                    continue;
                }
                if (first[0] < 0) {
                    first = new int[] {line, at};
                }
                final String before = written.substring(0, at).stripTrailing();
                if (type ? TYPE_KEYWORD.matcher(before).find() : MEMBER_TYPE.matcher(before).find()) {
                    return new int[] {line, at};
                }
            }
        }
        return first;
    }

    /* Whether the letters at {@code at} are a whole name, not part of a longer one. */
    private static boolean wholeName(final String line, final int at, final int length) {
        final int end = at + length;
        return (at == 0 || !Character.isJavaIdentifierPart(line.charAt(at - 1)))
                && (end >= line.length() || !Character.isJavaIdentifierPart(line.charAt(end)));
    }

    /**
     * One row of the table: which file, where in it, and what the compiler said.
     *
     * <p>The file's name is on every row rather than heading a group, because the point of the table is
     * that the problems are spread across files and a row has to say which one on its own.
     */
    private void drawProblemRow(final GuiGraphics g, final UiContext ctx, final ProblemReport.Row row,
                                final int index, final int x, final int y, final int width, final int height,
                                final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        final Font font = ctx.font();
        Draw.text(g, font, font.plainSubstrByWidth(row.name(), NAME_W - 4), x + 2, y + 1,
                ctx.skin().text());
        final String where = String.valueOf(row.complaint().line());
        Draw.text(g, font, where, x + NAME_W, y + 1, ctx.skin().dim());
        final int textX = x + NAME_W + LINE_W;
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(row.complaint().message()),
                width - (textX - x) - 2), textX, y + 1, PALETTE.get().complaintInk());
    }

    /** Clicking a row opens the file it is about and puts the caret where the compiler stopped. */
    private void onProblemPicked(final int index, final int button, final double mx, final double my) {
        final List<ProblemReport.Row> rows = this.workspace.folderProblems();
        if (index < 0 || index >= rows.size()) {
            return;
        }
        final ProblemReport.Row row = rows.get(index);
        this.workspace.openAt(row.path(), row.complaint().line() - 1, row.complaint().column() - 1);
        applyScale();
    }

    /* The window */

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        this.workspace.setPalette(InkPalette.forGround(osSkin.isDark()));
    }

    @Override
    public String title() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        return doc == null ? NAME : doc.name() + (doc.dirty() ? " *" : "") + " - " + NAME;
    }

    @Override
    public int defaultWidth() {
        return 316;
    }

    @Override
    public int defaultHeight() {
        return 190;
    }

    @Override
    public int minWidth() {
        return 236;
    }

    @Override
    public int minHeight() {
        return 118;
    }

    /** Opens a file, as picking this program with "Open with" does. */
    @Override
    public void openFile(final String path) {
        this.workspace.open(path);
        applyScale();
    }

    @Override
    public void onRestored() {
        this.workspace.refresh();
        this.workspace.surveyFolder();
    }

    /** The folder, the files open with what is written on them, the views, and the console below. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("folder", this.workspace::folder, this::showFolder)
                .number("term", this.console::session, this.console::attach);
        this.workspace.shares(fields, files -> {
            this.workspace.openOnly(files);
            applyScale();
        });
        fields.panel("parts", this.root);
    }

    private void showFolder(final String folder) {
        this.workspace.setFolder(folder);
        this.workspace.surveyFolder();
    }

    /** The folder and the tabs were kept in words of their own before the machine kept what is written with them. */
    @Override
    public void restoreWords(final String state) {
        final String folder = CodeWorkspace.folderOf(state);
        if (!folder.isEmpty()) {
            showFolder(folder);
        }
        this.workspace.reopen(state);
        applyScale();
    }

    @Override
    public void onClosed() {
        this.workspace.release();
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
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        applyScale();

        this.menuBar.setBounds(x, y, width, MenuBar.HEIGHT);
        // A drop-down stays inside the window; without this it is clamped into nothing and never shows.
        this.menuBar.setWindow(x, y, width, height);
        this.skin.panel(g, x, y + MenuBar.HEIGHT, width, TOOLBAR_H);
        this.survey.setBounds(x + 3, y + MenuBar.HEIGHT + 2, 52, TOOLBAR_H - 4);
        this.runButton.setBounds(x + 58, y + MenuBar.HEIGHT + 2, 12, TOOLBAR_H - 4);
        final String where = GameText.resolve(ExposureTexts.WORKSPACE.with(projectLanguage().mark()));
        Draw.text(g, font, where, x + width - 4 - font.width(where), y + MenuBar.HEIGHT + 4, this.skin.dim());

        final int bodyY = y + MenuBar.HEIGHT + TOOLBAR_H;
        final int bodyH = height - MenuBar.HEIGHT - TOOLBAR_H - STATUS_H;
        final boolean dockShown = bodyH - DOCK_H >= MIN_CODE_H + TAB_H;
        final int upperH = dockShown ? bodyH - DOCK_H : bodyH;

        this.skin.panel(g, x, bodyY, SIDE_W, upperH);
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(ExposureTexts.PACKAGE_EXPLORER), SIDE_W - 6),
                x + 3, bodyY + 1, this.skin.dim());
        this.explorer.setBounds(x, bodyY + CAPTION_H, SIDE_W, upperH - CAPTION_H);

        final int outlineX = x + width - OUTLINE_W;
        this.skin.panel(g, outlineX, bodyY, OUTLINE_W, upperH);
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(ExposureTexts.OUTLINE), OUTLINE_W - 6),
                outlineX + 3, bodyY + 1, this.skin.dim());
        this.outline.setBounds(outlineX, bodyY + CAPTION_H, OUTLINE_W, upperH - CAPTION_H);

        final int codeX = x + SIDE_W;
        final int codeW = width - SIDE_W - OUTLINE_W;
        this.skin.panel(g, codeX, bodyY, codeW, TAB_H);
        this.tabs.setBounds(codeX, bodyY, codeW, TAB_H);
        this.tabs.setSelected(this.workspace.currentIndex());

        final CodeWorkspace.Doc doc = this.workspace.current();
        final int codeY = bodyY + TAB_H;
        final int codeH = upperH - TAB_H;
        if (doc != null) {
            doc.area().setBounds(codeX, codeY, codeW, codeH);
        }
        layoutDock(g, font, x, bodyY + upperH, width, dockShown ? DOCK_H : 0);

        this.root.setBounds(x, y, width, height);
        this.root.render(g, ctx);
        if (doc != null) {
            doc.area().render(g, ctx);
        } else {
            drawEmpty(g, font, codeX, codeY, codeW, codeH);
        }
        drawStatus(g, font, x, y + height - STATUS_H, width, doc);
        if (this.ask.isOpen()) {
            this.ask.renderIn(g, ctx, x, y, width, height);
        }
        if (this.askClose.isOpen()) {
            this.askClose.renderIn(g, ctx, x, y, width, height);
        }
        if (this.wizard.isOpen()) {
            this.wizard.popup().renderIn(g, ctx, x, y, width, height);
        }
        this.editorContext.render(g, ctx);
        this.treeContext.render(g, ctx);
        this.menuBar.render(g, ctx);
    }

    /*
     * Under everything: the problems table, what the compiler said, or the console, by the tab chosen. The table
     * keeps its columns' names under the tabs: the file, the line, and what was said.
     */
    private void layoutDock(final GuiGraphics g, final Font font, final int x, final int y,
                            final int width, final int height) {
        final int tab = this.dockTabs.selected();
        final boolean shown = height > 0;
        this.dockTabs.setVisible(shown);
        this.problems.setVisible(shown && tab == DOCK_PROBLEMS);
        this.compilerLines.setVisible(shown && tab == DOCK_SAID);
        this.console.setVisible(shown && tab == DOCK_CONSOLE);
        if (!shown) {
            return;
        }
        this.skin.panel(g, x, y, width, TAB_H);
        this.dockTabs.setBounds(x, y, width, TAB_H);
        final int inner = height - TAB_H;
        if (tab == DOCK_PROBLEMS) {
            this.skin.panel(g, x, y + TAB_H, width, CAPTION_H);
            Draw.text(g, font, GameText.resolve(ExposureTexts.LINE), x + NAME_W, y + TAB_H + 1, this.skin.dim());
            Draw.text(g, font, GameText.resolve(ExposureTexts.COMPILER_SAID), x + NAME_W + LINE_W, y + TAB_H + 1,
                    this.skin.dim());
            this.problems.setBounds(x, y + TAB_H + CAPTION_H, width, inner - CAPTION_H);
        }
        this.compilerLines.setBounds(x, y + TAB_H, width, inner);
        this.console.setBounds(x, y + TAB_H, width, inner);
    }

    private void drawEmpty(final GuiGraphics g, final Font font, final int x, final int y,
                           final int width, final int height) {
        final InkPalette palette = InkPalette.forGround(this.skin.isDark()).get();
        g.fill(x, y, x + width, y + height, palette.ground());
        Draw.pushScissor(g, x, y, x + width, y + height);
        Draw.text(g, font, GameText.resolve(ExposureTexts.EMPTY), x + 6, y + 6, palette.gutterText());
        Draw.popScissor(g);
    }

    private void drawStatus(final GuiGraphics g, final Font font, final int x, final int y,
                            final int width, final CodeWorkspace.Doc doc) {
        this.skin.statusBar(g, x, y, width, STATUS_H);
        Draw.text(g, font, this.workspace.status().isEmpty() ? programsWithProblems() : this.workspace.status(),
                x + 3, y + 1, this.skin.dim());
        if (doc != null) {
            final String where = (doc.area().document().cursorLine() + 1)
                    + " : " + (doc.area().document().cursorCol() + 1);
            Draw.text(g, font, where, x + width - font.width(where) - 3, y + 1, this.skin.dim());
        }
    }

    /* Input */

    /*
     * The file window is not counted here: it is a window of its own, in front of this one, and the
     * desktop keeps this window from taking anything while it is up.
     */
    private boolean modal() {
        return this.ask.isOpen() || this.askClose.isOpen() || this.wizard.isOpen();
    }

    /**
     * Escape closes whatever menu or window is up, and takes back what Tab wrote at the console, before it means
     * anything to the desktop.
     */
    @Override
    public boolean wantsEscape() {
        return modal() || this.editorContext.isOpen() || this.treeContext.isOpen() || this.menuBar.isOpen()
                || consoleTyping() && this.console.completing();
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.ask.isOpen()) {
            this.ask.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.askClose.isOpen()) {
            this.askClose.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.wizard.isOpen()) {
            this.wizard.popup().mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.editorContext.isOpen()) {
            this.editorContext.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.treeContext.isOpen()) {
            this.treeContext.mouseClicked(mouseX, mouseY, button);
            return;
        }
        // An open menu gets the click first: on one of its items, on another title, or outside to close.
        if (this.menuBar.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        // The right button on a row of the Package Explorer picks the row and offers what can be done to it.
        if (button == 1 && this.explorer.contains(mouseX, mouseY)) {
            final int row = this.explorer.rowAt(mouseX, mouseY);
            if (row >= 0) {
                this.explorer.setSelected(row);
                this.treeContext.open(treeMenu(), (int) mouseX, (int) mouseY, window.x(), window.y(),
                        window.width(), window.height());
            }
            return;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && doc.area().contains(mouseX, mouseY)) {
            if (button == 1) {
                this.editorContext.open(editorMenu(), (int) mouseX, (int) mouseY, window.x(), window.y(),
                        window.width(), window.height());
                return;
            }
            doc.area().mouseClicked(mouseX, mouseY, button);
            return;
        }
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && !modal()) {
            doc.area().mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().mouseReleased(mouseX, mouseY, button);
        }
    }

    /** A question it asks takes typing, and so do the wizard, the console and a document open in its editor. */
    @Override
    public boolean takesTyping() {
        return this.ask.isOpen() || this.wizard.isOpen() || consoleTyping()
                || !this.askClose.isOpen() && this.workspace.current() != null;
    }

    /* Whether the console is the pane on show and has the keyboard, which the code then does not. */
    private boolean consoleTyping() {
        return this.dockTabs.selected() == DOCK_CONSOLE && this.console.isFocused();
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.ask.isOpen()) {
            return this.ask.charTyped(c);
        }
        if (this.wizard.isOpen()) {
            return this.wizard.popup().charTyped(c);
        }
        if (consoleTyping()) {
            return this.console.charTyped(c);
        }
        if (this.askClose.isOpen()) {
            return true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && doc.area().charTyped(c)) {
            this.workspace.edited();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if (this.ask.isOpen()) {
            return this.ask.keyPressed(key, scanCode, modifiers);
        }
        if (this.askClose.isOpen()) {
            return this.askClose.keyPressed(key, scanCode, modifiers);
        }
        if (this.wizard.isOpen()) {
            return this.wizard.popup().keyPressed(key, scanCode, modifiers);
        }
        if (this.editorContext.isOpen()) {
            return this.editorContext.keyPressed(key, scanCode, modifiers);
        }
        if (this.treeContext.isOpen()) {
            return this.treeContext.keyPressed(key, scanCode, modifiers);
        }
        if (consoleTyping()) {
            return this.console.keyPressed(key, scanCode, modifiers);
        }
        if (this.menuBar.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (ctrl) {
            switch (key) {
                case GLFW.GLFW_KEY_S -> {
                    save();
                    return true;
                }
                case GLFW.GLFW_KEY_N -> {
                    newFile();
                    return true;
                }
                case GLFW.GLFW_KEY_O -> {
                    openFileByName();
                    return true;
                }
                case GLFW.GLFW_KEY_W -> {
                    closeTab(this.workspace.currentIndex());
                    return true;
                }
                case GLFW.GLFW_KEY_PERIOD -> {
                    implementInterface();
                    return true;
                }
                default -> { }
            }
        }
        if (key == GLFW.GLFW_KEY_F5) {
            this.workspace.surveyFolder();
            return true;
        }
        if (key == GLFW.GLFW_KEY_F6) {
            runAtTerminal();
            return true;
        }
        if (key == GLFW.GLFW_KEY_F11 && pickedProject() != null) {
            runAs(false);
            return true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && doc.area().keyPressed(key, scanCode, modifiers)) {
            this.workspace.edited();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return false;
        }
        return doc.area().mouseScrolled(doc.area().x(), doc.area().y(), delta);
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

    /** The problems table's ink for what the compiler said. */
    private record Colours(int complaintInk) {
    }
}
