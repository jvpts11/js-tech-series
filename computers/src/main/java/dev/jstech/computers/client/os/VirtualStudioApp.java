/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.client.os.VirtualStudioLoader.join;
import static dev.jstech.computers.client.os.VirtualStudioLoader.shortName;
import static dev.jstech.computers.client.os.VirtualStudioLoader.sourceSuffix;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.client.portable.EmulatedPhone;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DeleteFilePayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.program.StudioPhonesPayload;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.computers.os.edit.ProblemReport;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.os.edit.project.SolutionFile;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.Stamps;
import dev.jstech.core.client.gui.component.AmountStepper;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.MenuBar;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Virtual Studio: the whole workshop in one window, working in solutions and projects.
 *
 * <p>It opens on a Start Window. A solution is a folder with a solution file and a folder per project
 * under it; a project says what it is made of and what it builds. Create a new project picks a
 * template, filtered by language, platform and kind, names it, and opens the solution around it.
 * Build compiles every source of a project, with the libraries it references, to the listing its
 * project file names; Start builds the startup project and runs it at the terminal.
 *
 * <p>What it has that nothing else does is the price: the list of what can follow a name says what
 * each call will cost the program, before the line is written.
 */
@PaletteHolder
public final class VirtualStudioApp implements IDesktopApp, CodeFileReplies.IReader {

    private static final int MENU_H = 13;
    private static final int TOOLBAR_H = 16;
    /** What stands round the tools of the toolbar, over them and before the first. */
    private static final int TOOL_DY = 2;
    private static final int TOOL_DX = 6;
    /** The room the configuration takes on the toolbar with the gap after it, what starts a program coming next. */
    private static final int CONFIG_W = VirtualStudioDebug.CONFIG_W + VirtualStudioDebug.TOOL_GAP;
    /** The room round the words of what starts a program: its triangle before them, and what is left after. */
    private static final int START_PAD = 20;
    /** The room at a tree row's end for how the build stands on it. */
    private static final int MARK_W = 14;
    private static final int SIDE_W = 108;
    private static final int CAPTION_H = 10;
    /** The Solution Explorer's own name over its tree. */
    private static final int SIDE_HEAD_H = 14;
    private static final int TAB_H = 12;
    private static final int STATUS_H = 14;
    private static final int STATUS_DX = 7;
    private static final int ZOOM_W = 9;
    /** The least room the status bar's second message is worth showing in. */
    private static final int LEAST_STATUS = 48;
    private static final int ROW_H = 10;
    /** The solution tree's rows, and the size its icons and its words are drawn at. */
    private static final int TREE_ROW_H = 12;
    private static final float TREE_ICON = 0.67F;
    private static final int TREE_STEP = 8;
    private static final float SMALL = ShellPen.SMALL;
    private static final String[] CLOSED = {"X..", ".X.", "..X", ".X.", "X.."};
    private static final String[] OPENED = {"X...X", ".X.X.", "..X.."};
    private static final int DOCK_H = 74;
    private static final int MIN_CODE_H = 36;
    /** The key the studio's window goes by, which is the program's id. */
    private static final String KEY = "jsc:virtual_studio";
    /** The bar Start raises over an Empty Project: two lines of words and a row of buttons. */
    private static final int EMPTY_BAR_H = 35;
    private static final int BAR_BUTTON_H = 11;

    /**
     * The studio's own colours, {@code jsc:editor/virtual_studio}: a complaint's code, a build that succeeded,
     * failed or warns, and the bar over the editor that says why Start has nothing to start.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "editor/virtual_studio",
            new Colours(0xFFC0392B, 0xFF1E8449, 0xFFC0392B, 0xFFB35900, 0xFFFFF4CE, 0xFFE0C96D, 0xFF1E1E1E));

    /* What is said to be open: a solution, or a folder with none in it. */
    private static final String SOLUTION = "solution";
    private static final String FOLDER = "folder";
    private static final int DOCK_ERRORS = 0;
    private static final int DOCK_OUTPUT = 1;
    private static final int DOCK_TERMINAL = 2;
    /** How close to a divider a click has to land to take hold of it. */
    private static final int GRIP = 3;

    /* The two dividers the player can drag: how wide the Solution Explorer is, how tall the dock is. */
    private int sideW = SIDE_W;
    private int dockH = DOCK_H;
    /** Where the dividers were drawn last, so a click can find them. */
    private int dividerX;
    private int dividerY;
    private int bodyTop;
    private int bodyBottom;
    /** Which divider the mouse is holding: 0 none, 1 the explorer's, 2 the dock's. */
    private int holding;
    /* Where the mouse was as the window was drawn last, for the wheel to turn what is under it. */
    private int mouseX;
    private int mouseY;
    /* The Output pane's lines as they were broken last, and what they were broken of and to. */
    private List<VirtualStudioBuild.OutputLine> brokenOutput = List.of();
    private int brokenOf = -1;
    private int brokenAt;
    /* The room the Output pane keeps beside its lines, for its bar. */
    private static final int OUTPUT_MARGIN = 8;

    /** The machine's own console in the dock, where Start runs what was built. */
    private final ShellView terminal;
    /** Whether typing goes to the terminal rather than to the code. */
    private boolean typingInTerminal;
    /** Lines still to be typed at the terminal, the next once the machine has answered the one before. */
    private final Deque<String> typing = new ArrayDeque<>();

    /** Where solutions are made unless the player says otherwise. */
    private static final String LOCATION = CodeWorkspace.HOME;

    /** What the window is showing. */
    private enum Page { START, SOLUTION }

    /** What a row of the Solution Explorer stands for. */
    private enum NodeKind { SOLUTION, PROJECT, DEPENDENCIES, DEPENDENCY, PROPERTIES, SOURCE, OUTPUT, FOLDER_FILE }

    /** One row of the Solution Explorer. */
    private record Node(int depth, String label, NodeKind kind, String project, String path) {
    }

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private OsSkin skin = OsSkin.fallback();
    /* Its own look inside the window, by day or by night as the system's is. */
    private StudioSkin look = new StudioSkin(this.skin);
    private Page page = Page.START;
    private int tabSize = 4;
    private boolean completionsOn = true;

    /* The solution, the build and the New Project wizard, each kept by a class of its own */
    private final VirtualStudioLoader loader;
    private final VirtualStudioBuild build;
    private final VirtualStudioWizard wizard;
    private final Set<String> collapsed = new LinkedHashSet<>();
    private final Set<String> dependenciesOpen = new LinkedHashSet<>();

    /* The window */
    private final Panel root = new Panel();
    private final MenuBar menuBar = new MenuBar(96, 10).setLettering(SMALL);
    private final ListView<Node> explorer;
    private final TabStrip tabs;
    private final TabStrip dockTabs;
    private final ListView<ProblemReport.Row> errors;
    private final ListView<VirtualStudioBuild.OutputLine> outputList;
    private final Button start;
    /** Stands where Start does while a build goes on, and stops it. */
    private final Button cancel;
    /** The debugger: what it holds and asks the machine, and how this window shows it. */
    private final StudioDebug debug;
    private final VirtualStudioDebug debugging;
    /** What it has for the apps of telephones, and whether the emulator is what the keys go to. */
    private final VirtualStudioPhone phone;
    private boolean typingInPhone;
    private final CodeCompletions completions = new CodeCompletions().withCosts(true);
    private final CommandPalette palette = new CommandPalette();
    /** The system's file window, for everything the studio opens or saves by choosing on the disk. */
    private final FileDialog dialog;
    private final List<Link> links = new ArrayList<>();

    private record Link(String title, int x, int y, int width, int height, Runnable action) {
    }

    /* The small windows a command opens for one thing */
    private final Popup ask = new Popup(() -> this.askTitle, 150, 44).setLayouter(this::layoutAsk)
            .setCloseOnOutsideClick(false);
    /** The question a closing tab with changes asks. */
    private final Popup askClose = new Popup(() -> GameText.resolve(StudioTexts.SAVE_CHANGES.with(closingName())),
            176, 40).setLayouter(this::layoutAskClose);
    /** The question the tree asks before a file goes, and the row it is about. */
    private final Popup askDelete = new Popup(
            () -> GameText.resolve(VirtualStudioTexts.DELETE_QUESTION.with(deletingName())), 150, 40)
            .setLayouter(this::layoutAskDelete);
    private Node deleting;
    /** The right-button menu of the Solution Explorer. */
    private final ContextMenu treeContext = new ContextMenu(124, 11);
    /** Where the window was last drawn, for a menu opened from a row of the tree to stay inside it. */
    private int winX;
    private int winY;
    private int winW;
    private int winH;
    /** The tab being closed while the question is up. */
    private int closing = -1;
    private final TextField askField = new TextField(64);
    private final Button askOk;
    private String askTitle = "";
    private Consumer<String> askAction = value -> { };
    private final VirtualStudioProperties properties;
    /** Install as Service, for a Blazar Web App. */
    private final VirtualStudioInstall installer;
    /** A page of a site beside its style sheet. */
    private final VirtualStudioPreview preview;
    /** The Empty Project Start found with nothing to start, which the bar over the editor names; empty for none. */
    private String emptyBar = "";
    private final Button makeConsole;
    private final Button emptyProperties;
    private final Popup options = new Popup(GameText.resolve(VirtualStudioTexts.OPTIONS_TITLE), 170, 60)
            .setLayouter(this::layoutOptions);
    private final AmountStepper tabStepper = new AmountStepper();
    private final Checkbox completionsBox;
    private final Button optionsClose;

    public VirtualStudioApp(final IHostAddress host) {
        this.host = host;
        this.workspace = new CodeWorkspace(host);
        this.loader = new VirtualStudioLoader(host, this.workspace, this, () -> this.page = Page.SOLUTION);
        this.preview = new VirtualStudioPreview(host, this.workspace, this.loader);
        this.workspace.setProjectVersion(this.loader::projectVersionOf);
        this.workspace.setPrograms(this.loader::programOf);
        this.build = new VirtualStudioBuild(host, this.workspace, this.loader,
                () -> showDock(DOCK_OUTPUT), () -> showDock(DOCK_ERRORS), this::runInTerminal);
        this.dialog = new FileDialog(host, this);
        this.wizard = new VirtualStudioWizard(host, this.workspace, this.loader, this.dialog, () -> this.skin);
        this.explorer = this.root.add(new ListView<>(this::nodes, TREE_ROW_H, this::drawNode)).setOnClick(this::onNode);
        this.tabs = this.root.add(new TabStrip(this.workspace::tabLabels).fitToLabels(10).setUnderline(false));
        this.tabs.setOnSelect(this.workspace::setCurrent);
        this.dockTabs = this.root.add(new TabStrip(List.of(GameText.resolve(VirtualStudioTexts.ERROR_LIST),
                GameText.resolve(VirtualStudioTexts.OUTPUT), GameText.resolve(StudioTexts.TERMINAL)))
                .fitToLabels(10).setUnderline(false));
        this.errors = this.root.add(new ListView<>(this::errorRows, ROW_H, this::drawErrorRow)).setOnClick(this::onError);
        this.outputList = this.root.add(new ListView<>(this::outputRows, ROW_H, this::drawOutputRow));
        this.terminal = this.root.add(new ShellView(host, false, ""));
        this.terminal.setOnIdle(this::typeNext);
        this.tabs.setCloseable(this::closeTab);
        buildPrompts();
        this.start = this.root.add(new Button(GameText.resolve(StudioTexts.START), this::startDebugging)
                .setFace((g, ctx, x, y, width, height, lit, pressed, enabled) -> StudioSkin.start(g, ctx.font(),
                        this.look, x, y, width, height, GameText.resolve(StudioTexts.START), lit, pressed)));
        this.cancel = this.root.add(new Button("", this.build::cancel).setFace((g, ctx, x, y, width, height, lit,
                pressed, enabled) -> StudioBuildProgress.drawCancel(g, ctx, x, y, width, height, lit)));
        this.debug = new StudioDebug(host);
        this.debugging = new VirtualStudioDebug(this.root, this.debug, this.workspace, () -> this.look,
                this::pathOfSource);
        /*
         * Start runs the program under the debugger, and what it prints lands in the Terminal, as Visual Studio shows
         * a console program its own console: the dock is turned to it, and it is what shows once the program ends.
         */
        this.debug.setOnPrinted(line -> this.terminal.say(line, CliStyle.PLAIN));
        this.build.withDebugger(() -> !this.debugging.release(), (listing, name) -> {
            // A phone app prints little: what is said of its build and its telephone stays in front.
            if (!isPhoneApp(name)) {
                showDock(DOCK_TERMINAL);
            }
            this.debug.start(listing, name);
        });
        this.phone = new VirtualStudioPhone(host, this.build, () -> this.look);
        this.build.withPhone(this.phone);
        this.root.add(this.menuBar);
        buildMenuBar();
        this.loader.readRecent();

        this.ask.add(this.askField);
        this.askOk = this.ask.add(new Button(GameText.resolve(StudioTexts.OK), () -> {
            this.ask.close();
            this.askAction.accept(this.askField.edit().trim());
        }).setPrimary(true));
        this.properties = new VirtualStudioProperties(host, this.loader, this.debugging::release);
        this.installer = new VirtualStudioInstall(host, this.build);
        // The bar Start raises over an Empty Project with a Main: make it a program, or look at its Properties.
        this.makeConsole = this.root.add(new Button(GameText.resolve(VirtualStudioTexts.MAKE_CONSOLE_APP),
                this::makeEmptyAConsoleApp).setPrimary(true));
        this.emptyProperties = this.root.add(new Button(GameText.resolve(VirtualStudioTexts.PROPERTIES),
                () -> this.properties.show(this.emptyBar)));
        this.build.onEmptyStarted(name -> this.emptyBar = name);
        this.options.add(new Label(GameText.resolve(StudioTexts.TAB_SIZE), Label.Tone.DIM));
        this.options.add(this.tabStepper.setRange(2, 8).setAmount(4).setOnChange(v -> setTabSize((int) v)));
        this.completionsBox = this.options.add(new Checkbox(() -> GameText.resolve(VirtualStudioTexts.SUGGEST),
                () -> this.completionsOn, () -> this.completionsOn = !this.completionsOn));
        this.optionsClose = this.options.add(new Button(GameText.resolve(StudioTexts.CLOSE), this.options::close)
                .setPrimary(true));
    }

    /**
     * The two questions the editor asks before doing something it cannot take back: whether to save a file
     * being closed, and whether a file really is to be deleted. Neither offers its dangerous answer first.
     */
    private void buildPrompts() {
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
        this.askDelete.add(new Button(GameText.resolve(VirtualStudioTexts.DELETE), () -> {
            this.askDelete.close();
            deleteNode();
        }).setPrimary(true));
        this.askDelete.add(new Button(GameText.resolve(StudioTexts.CANCEL), this.askDelete::close));
    }

    /** The eight menus across the top, each filled when it is opened rather than now. */
    private void buildMenuBar() {
        this.menuBar.add(GameText.resolve(StudioTexts.FILE_MENU), this::fileMenu)
                .add(GameText.resolve(StudioTexts.EDIT_MENU), this::editMenu)
                .add(GameText.resolve(StudioTexts.VIEW_MENU), this::viewMenu)
                .add(GameText.resolve(StudioTexts.PROJECT_MENU), this::projectMenu)
                .add(GameText.resolve(VirtualStudioTexts.BUILD), this::buildMenu)
                .add(GameText.resolve(VirtualStudioTexts.DEBUG_MENU), this::debugMenu)
                .add(GameText.resolve(VirtualStudioTexts.TOOLS_MENU), this::toolsMenu)
                .add(GameText.resolve(StudioTexts.HELP_MENU), this::helpMenu);
    }

    /* What a test, or "Open with", asks of it */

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

    /** The name of the open solution, or empty on the Start Window. */
    public String solutionName() {
        return this.loader.solution() == null ? "" : this.loader.solution().name();
    }

    /** How far the build going on has come, of a hundred, or -1 while none does. */
    public int buildPercent() {
        return this.build.progress().going() ? this.build.progress().percent() : -1;
    }

    /** The middle of the button that stops the build going on, on the desktop, or null while none does. */
    public int[] cancelBuildPoint() {
        return this.cancel.visible() ? new int[] {this.cancel.x() + this.cancel.width() / 2,
                this.cancel.y() + this.cancel.height() / 2} : null;
    }

    /** The names of the projects in the open solution. */
    public List<String> projectNames() {
        return new ArrayList<>(this.loader.projects().keySet());
    }

    /** The names the suggestion list offers, top to bottom; empty when none is up. */
    public List<String> completionLabels() {
        return this.completions.labels();
    }

    /** What the Output pane says, one line after another. */
    public List<String> outputLines() {
        return this.build.output().stream().map(line -> GameText.resolve(line.text())).toList();
    }

    /** Whether the window is on its Start Window. */
    public boolean onStartWindow() {
        return this.page == Page.START;
    }

    /** Opens a file, as picking this program with "Open with" does; a solution file opens its solution. */
    @Override
    public void openFile(final String path) {
        if (path.endsWith("." + SolutionFile.EXTENSION)) {
            final int slash = path.lastIndexOf('/');
            this.loader.openSolutionFolder(slash > 0 ? path.substring(0, slash) : "");
            return;
        }
        if (ProjectFile.isProjectFile(path)) {
            final int slash = path.lastIndexOf('/');
            final String projectDir = slash > 0 ? path.substring(0, slash) : "";
            final int up = projectDir.lastIndexOf('/');
            this.loader.openSolutionFolder(up > 0 ? projectDir.substring(0, up) : "");
            return;
        }
        if (this.page == Page.START) {
            final int slash = path.lastIndexOf('/');
            this.loader.openFolder(slash > 0 ? path.substring(0, slash) : "");
        }
        this.workspace.open(path);
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        this.loader.onContent(path, content, exists);
    }

    /** Opens the solution kept in {@code dir}: its file, then each project's, then the folders. */
    public void openSolutionFolder(final String dir) {
        this.loader.openSolutionFolder(dir);
    }

    /** Opens a plain folder, with no solution around it: the files are the tree. */
    public void openFolder(final String dir) {
        this.loader.openFolder(dir);
    }

    /** Builds every project that makes a listing, in the order the solution lists them. */
    public void buildSolution() {
        this.build.buildSolution();
    }

    /** Start Without Debugging: builds the startup project and, when it built, runs it at the terminal. */
    public void startProgram() {
        this.build.startProgram();
    }

    /**
     * Start Debugging: builds the startup project in the configuration chosen and, when it built, starts it under the
     * debugger, stopping at the breakpoints set in the editor.
     */
    public void startDebugging() {
        this.build.startDebugging();
    }

    /** The debugger, for what a test asks of it. */
    public StudioDebug debugger() {
        return this.debug;
    }

    /**
     * Creates a new solution around one project of {@code template}, as the wizard's Create does with
     * the same directory for both, and opens it.
     */
    public void createProject(final ProjectTemplate.Offer template, final String name) {
        this.wizard.createProject(template, name);
    }

    /** The solution or the folder open, its files with what is written on them, the panes, and the terminal below. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("solution", this::openShown, this::openTold)
                .number("term", this.terminal::session, this.terminal::attach)
                .number("side_w", () -> this.sideW, told -> this.sideW = told)
                .number("dock_h", () -> this.dockH, told -> this.dockH = told)
                .number("tab_size", () -> this.tabSize, this::setTabSize)
                .on("completions", () -> this.completionsOn, told -> this.completionsOn = told)
                .words("collapsed", () -> this.collapsed, told -> {
                    this.collapsed.clear();
                    this.collapsed.addAll(told);
                })
                .words("dependencies", () -> this.dependenciesOpen, told -> {
                    this.dependenciesOpen.clear();
                    this.dependenciesOpen.addAll(told);
                });
        this.workspace.shares(fields, files -> {
            if (this.loader.waiting()) {
                // The files wait for the solution: the machine answers one file at a time, and it goes first.
                this.loader.openWhenLoaded(files, this.workspace.frontTold());
            } else {
                this.workspace.openOnly(files);
            }
        });
        fields.panel("parts", this.root);
    }

    /* What is open, by its kind and where it is; nothing on the Start Window. */
    private String openShown() {
        return this.page != Page.SOLUTION && !this.loader.waiting() || this.loader.dir().isEmpty() ? ""
                : (this.loader.solution() != null || this.loader.waiting() ? SOLUTION : FOLDER) + "\n"
                + this.loader.dir();
    }

    private void openTold(final String told) {
        final int end = told.indexOf('\n');
        if (end < 0) {
            this.closeSolution();
        } else if (OffscreenDesktop.drawingFace()) {
            // A machine hands its files to who is at it alone: a face shows what is told of them.
            this.loader.standIn(told.substring(end + 1));
        } else if (SOLUTION.equals(told.substring(0, end))) {
            this.loader.openSolution(told.substring(end + 1), List.of(), "");
        } else {
            this.loader.openFolder(told.substring(end + 1));
        }
    }

    /** What was open was kept in words of its own before the machine kept what is written with it. */
    @Override
    public void restoreWords(final String state) {
        final int firstBreak = state.indexOf('\n');
        if (firstBreak < 0) {
            return;
        }
        final String kind = state.substring(0, firstBreak);
        final String rest = state.substring(firstBreak + 1);
        final String dir = CodeWorkspace.folderOf(rest);
        if (dir.isEmpty()) {
            return;
        }
        if (SOLUTION.equals(kind)) {
            // The files wait for the solution: the machine answers one file at a time, and the solution goes first.
            final String[] lines = rest.split("\n", -1);
            final List<String> files = new ArrayList<>();
            for (int i = 1; i < lines.length - 1; i++) {
                if (!lines[i].isEmpty()) {
                    files.add(lines[i]);
                }
            }
            this.loader.openSolution(dir, files, lines.length > 2 ? lines[lines.length - 1] : "");
            return;
        }
        this.loader.openFolder(dir);
        this.workspace.reopen(rest);
    }

    private void closeSolution() {
        this.loader.close();
        this.workspace.closeAll();
        this.build.clearResults();
        this.page = Page.START;
    }

    /* The Solution Explorer */

    private List<Node> nodes() {
        final List<Node> out = new ArrayList<>();
        // The listing is rebuilt on every call, so it is taken once and shared by every project.
        final List<CodeWorkspace.TreeRow> tree = this.workspace.tree();
        if (this.loader.solution() == null) {
            // A plain folder: what is in it, the way an explorer shows it.
            out.add(new Node(0, shortName(this.loader.dir()).isEmpty() ? "C:\\" : shortName(this.loader.dir()),
                    NodeKind.SOLUTION, "", this.loader.dir()));
            for (final CodeWorkspace.TreeRow row : tree) {
                final String mark = row.file().directory()
                        ? (this.workspace.isExpanded(row.file().path()) ? "v " : "> ") : "";
                out.add(new Node(row.depth() + 1, mark + shortName(row.file().path()), NodeKind.FOLDER_FILE, "",
                        row.file().path()));
            }
            return out;
        }
        out.add(new Node(0, GameText.resolve(VirtualStudioTexts.SOLUTION_NODE.with(this.loader.solution().name(),
                this.loader.projects().size())), NodeKind.SOLUTION, "", this.loader.dir()));
        for (final ProjectFile project : this.loader.projects().values()) {
            final boolean open = !this.collapsed.contains(project.name());
            final boolean startup = project.name().equals(this.loader.startupName());
            out.add(new Node(1, (open ? "v " : "> ") + project.name() + (startup ? " *" : ""), NodeKind.PROJECT,
                    project.name(), this.loader.projectDir(project.name())));
            if (!open) {
                continue;
            }
            final boolean deps = this.dependenciesOpen.contains(project.name());
            out.add(new Node(2, (deps ? "v " : "> ") + GameText.resolve(VirtualStudioTexts.DEPENDENCIES),
                    NodeKind.DEPENDENCIES, project.name(), ""));
            if (deps) {
                out.add(new Node(3, dependencyName(project), NodeKind.DEPENDENCY, project.name(), ""));
                for (final String reference : project.references()) {
                    out.add(new Node(3, reference, NodeKind.DEPENDENCY, project.name(), ""));
                }
            }
            out.add(new Node(2, GameText.resolve(VirtualStudioTexts.PROPERTIES), NodeKind.PROPERTIES, project.name(),
                    ""));
            for (final String source : project.sources()) {
                out.add(new Node(2, source, NodeKind.SOURCE, project.name(),
                        join(this.loader.projectDir(project.name()), source)));
            }
            if (project.kind() == ProjectFile.Kind.PHONE_APP) {
                // What the app says it is, among its sources as an app's manifest is.
                out.add(new Node(2, AppFacts.FILE, NodeKind.FOLDER_FILE, project.name(),
                        join(this.loader.projectDir(project.name()), AppFacts.FILE)));
            }
            final String buildDir = join(this.loader.projectDir(project.name()), "build");
            for (final CodeWorkspace.TreeRow row : tree) {
                if (!row.file().directory() && row.file().path().startsWith(buildDir + "/")) {
                    out.add(new Node(2, "build/" + shortName(row.file().path()), NodeKind.OUTPUT, project.name(),
                            row.file().path()));
                }
            }
        }
        return out;
    }

    /*
     * Where on the disk the source a listing names is: an open file first, then a source of a project of the
     * solution. A build names each source by its project and its path in it, which ends the path on the disk.
     */
    private String pathOfSource(final String file) {
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            if (StudioDebug.sameFile(doc.path(), file)) {
                return doc.path();
            }
        }
        for (final ProjectFile project : this.loader.projects().values()) {
            for (final String source : project.sources()) {
                final String path = VirtualStudioLoader.join(this.loader.projectDir(project.name()), source);
                if (StudioDebug.sameFile(path, file)) {
                    return path;
                }
            }
        }
        return null;
    }

    static String languageName(final String id) {
        final IProgrammingLanguage language = id.contains(":")
                ? JsComputersApi.languages().get(ResourceLocation.tryParse(id)) : null;
        return language == null ? id : language.displayName();
    }

    /**
     * The language a project builds against, as its Dependencies lists it: for a language with versions, the one
     * the project is held to, which is the installed compiler's unless the project names a lower one.
     */
    private String dependencyName(final ProjectFile project) {
        final LanguageLevel level = LanguageLevel.ofId(project.language());
        return level == null ? languageName(project.language())
                : level.mark() + " " + InstalledCompilers.held(level, project.languageVersion());
    }

    private void drawNode(final GuiGraphics g, final UiContext ctx, final Node node, final int index,
                          final int x, final int y, final int width, final int height,
                          final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        final int color = node.kind() == NodeKind.DEPENDENCY || node.kind() == NodeKind.OUTPUT
                ? ctx.skin().dim() : ctx.skin().listRowText(selected);
        final ShellPen pen = new ShellPen(g, ctx.font(), null, -1, -1);
        // A row that opens has a small arrow before its icon, down while it is open.
        final boolean open = node.label().startsWith("v ");
        final boolean folds = open || node.label().startsWith("> ");
        final int iconX = x + 12 + node.depth() * TREE_STEP;
        if (folds) {
            pen.glyphMid(open ? OPENED : CLOSED, iconX - 5, y + height / 2.0F, ctx.skin().dim());
        }
        final float iconW = FileIcons.SIZE * TREE_ICON;
        g.pose().pushPose();
        g.pose().translate(iconX, y + (height - iconW) / 2.0F, 0.0F);
        g.pose().scale(TREE_ICON, TREE_ICON, 1.0F);
        FileIcons.draw(g, 0, 0, iconOf(node), this.skin.iconSet());
        g.pose().popPose();
        final float textX = iconX + iconW + 3;
        // While a build goes on, what the compiler has been through is ticked and what it is on is marked.
        final StudioBuildProgress.Mark mark = switch (node.kind()) {
            case PROJECT -> this.build.progress().of(node.project());
            case SOURCE -> this.build.progress().of(node.path());
            default -> StudioBuildProgress.Mark.NONE;
        };
        final int right = mark == StudioBuildProgress.Mark.NONE ? 3 : MARK_W;
        pen.text(pen.cut(folds ? node.label().substring(2) : node.label(), x + width - right - textX, SMALL), textX,
                y + (height - 8 * SMALL) / 2.0F, color, SMALL);
        StudioBuildProgress.drawMark(g, ctx.font(), mark, x + width - MARK_W / 2.0F, y + height / 2.0F);
    }

    /** The icon beside a row of the tree: what the explorer gives the same file, and a few of the tree's own. */
    private FileIcons.Kind iconOf(final Node node) {
        return switch (node.kind()) {
            case SOLUTION -> FileIcons.Kind.BUNDLE;
            case PROJECT -> FileIcons.Kind.PROGRAM;
            case DEPENDENCIES -> FileIcons.Kind.FOLDER;
            case DEPENDENCY -> FileIcons.Kind.BIN;
            case PROPERTIES -> FileIcons.Kind.CFG;
            case SOURCE, OUTPUT -> FileIcons.kindOfPath(node.path(), false);
            case FOLDER_FILE -> {
                final DiskFilesPayload.WireFile file = fileAt(node.path());
                yield FileIcons.kindOfPath(node.path(), file != null && file.directory());
            }
        };
    }

    private void onNode(final int index, final int button, final double mx, final double my) {
        final List<Node> all = nodes();
        if (index < 0 || index >= all.size()) {
            return;
        }
        final Node node = all.get(index);
        if (button == 1) {
            final List<ContextMenu.Item> items = treeMenu(node);
            if (!items.isEmpty()) {
                this.treeContext.open(items, (int) mx, (int) my, this.winX, this.winY, this.winW, this.winH);
            }
            return;
        }
        switch (node.kind()) {
            case PROJECT -> {
                if (!this.collapsed.remove(node.project())) {
                    this.collapsed.add(node.project());
                }
            }
            case DEPENDENCIES -> {
                if (!this.dependenciesOpen.remove(node.project())) {
                    this.dependenciesOpen.add(node.project());
                }
            }
            case PROPERTIES -> showProperties(node.project());
            case SOURCE, OUTPUT -> this.workspace.open(node.path());
            case FOLDER_FILE -> {
                final DiskFilesPayload.WireFile file = fileAt(node.path());
                if (file != null && file.directory()) {
                    this.workspace.toggleFolder(node.path());
                } else {
                    this.workspace.open(node.path());
                }
            }
            default -> { }
        }
    }

    private DiskFilesPayload.WireFile fileAt(final String path) {
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            if (row.file().path().equals(path)) {
                return row.file();
            }
        }
        return null;
    }

    /* Errors and output */

    private List<ProblemReport.Row> errorRows() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (!this.build.errors().isEmpty() || !this.build.warnings().isEmpty() && doc == null) {
            final List<ProblemReport.Row> rows = ProblemReport.of(this.build.errors(), this.build.warnings());
            return this.build.stoppedCounting() ? withMore(rows) : rows;
        }
        if (doc == null) {
            return List.of();
        }
        return ProblemReport.of(Map.of(doc.path(), doc.complaints()), Map.of(doc.path(), doc.warnings()));
    }

    /* The rows with a last one saying there were more than the compiler counted, at the place of the last it did. */
    private static List<ProblemReport.Row> withMore(final List<ProblemReport.Row> rows) {
        final ProblemReport.Row end = rows.getLast();
        final List<ProblemReport.Row> out = new ArrayList<>(rows);
        out.add(new ProblemReport.Row(end.path(), end.name(), new IProgrammingLanguage.Complaint(end.complaint().file(),
                end.complaint().line(), end.complaint().column(), "", VirtualStudioTexts.MORE_ERRORS.text()), true));
        return out;
    }

    /*
     * The Output pane's lines broken to the width it is drawn in, whole words where they fit: what a compiler says
     * of an error ends with how to put it right, and cut at the edge that is the part lost. Broken again only when
     * the pane says something new or changes width.
     */
    private List<VirtualStudioBuild.OutputLine> brokenRows() {
        // Broken by the font's own size, which the pane is not lettered in: it holds that much more.
        final int width = Math.max(1, (int) ((this.outputList.width() - OUTPUT_MARGIN) / SMALL));
        if (this.brokenOf == this.build.outputRevision() && this.brokenAt == width) {
            return this.brokenOutput;
        }
        final boolean grew = this.brokenOf != this.build.outputRevision();
        this.brokenOf = this.build.outputRevision();
        this.brokenAt = width;
        final Font font = Minecraft.getInstance().font;
        final List<VirtualStudioBuild.OutputLine> rows = new ArrayList<>();
        for (final VirtualStudioBuild.OutputLine line : this.build.output()) {
            for (String piece : TextWrap.lines(font, GameText.resolve(line.text()), width)) {
                // A path has no space to break at, so what is still too wide goes on under itself.
                while (font.width(piece) > width && piece.length() > 1) {
                    final String fits = font.plainSubstrByWidth(piece, width);
                    final int cut = Math.max(1, fits.length());
                    rows.add(new VirtualStudioBuild.OutputLine(Text.literal(piece.substring(0, cut)), line.tone()));
                    piece = piece.substring(cut);
                }
                rows.add(new VirtualStudioBuild.OutputLine(Text.literal(piece), line.tone()));
            }
        }
        this.brokenOutput = List.copyOf(rows);
        if (grew) {
            // What is said last is what is watched, as a build goes by, and how far it has come under it.
            this.outputList.setScroll(rows.size() + 1);
        }
        return this.brokenOutput;
    }

    /* What the Output pane lists: its lines, and while the compiler works how far it has come. */
    private List<VirtualStudioBuild.OutputLine> outputRows() {
        final List<VirtualStudioBuild.OutputLine> said = this.brokenRows();
        final Text soFar = this.build.progress().soFar();
        if (soFar == null) {
            return said;
        }
        final List<VirtualStudioBuild.OutputLine> rows = new ArrayList<>(said);
        rows.add(new VirtualStudioBuild.OutputLine(soFar, VirtualStudioBuild.Tone.LIVE));
        return rows;
    }

    private void drawErrorRow(final GuiGraphics g, final UiContext ctx, final ProblemReport.Row row,
                              final int index, final int x, final int y, final int width, final int height,
                              final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        // Code, description, file and line, each in its column, the way the real error list lays them out.
        final ShellPen pen = new ShellPen(g, ctx.font(), null, -1, -1);
        final float line = y + (height - 8 * SMALL) / 2.0F;
        final int fileX = x + width - COL_LINE_W - COL_FILE_W;
        final int descriptionW = fileX - (x + STATUS_DX + COL_CODE_W) - 4;
        pen.text(pen.cut(row.complaint().code(), COL_CODE_W - 4, SMALL), x + STATUS_DX, line,
                row.warning() ? PALETTE.get().warning() : PALETTE.get().complaint(), SMALL);
        // A cut word ends in "..": Factory.sgs cut to "Factory.sg" read as another file.
        pen.text(pen.cut(GameText.resolve(row.complaint().message()), descriptionW, SMALL),
                x + STATUS_DX + COL_CODE_W, line, ctx.skin().listRowText(selected), SMALL);
        pen.text(pen.cut(row.name(), COL_FILE_W - 4, SMALL), fileX, line, ctx.skin().dim(), SMALL);
        pen.text(String.valueOf(row.complaint().line()), x + width - COL_LINE_W, line, ctx.skin().dim(), SMALL);
    }

    private void onError(final int index, final int button, final double mx, final double my) {
        final List<ProblemReport.Row> rows = errorRows();
        if (index < 0 || index >= rows.size()) {
            return;
        }
        final ProblemReport.Row row = rows.get(index);
        this.workspace.openAt(row.path(), row.complaint().line() - 1, row.complaint().column() - 1);
    }

    private void drawOutputRow(final GuiGraphics g, final UiContext ctx, final VirtualStudioBuild.OutputLine line,
                               final int index,
                               final int x, final int y, final int width, final int height,
                               final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered, selected);
        final int ink = switch (line.tone()) {
            case SUCCEEDED -> PALETTE.get().succeeded();
            case FAILED -> PALETTE.get().failed();
            case WARNING -> PALETTE.get().warning();
            case PLAIN -> ctx.skin().text();
            case QUIET -> ctx.skin().dim();
            case LIVE -> StudioBuildProgress.liveInk();
        };
        new ShellPen(g, ctx.font(), null, -1, -1).text(GameText.resolve(line.text()), x + STATUS_DX,
                y + (height - 8 * SMALL) / 2.0F, ink, SMALL);
    }

    /** The point on the Start Window that opens {@code title}, once drawn, or null when it is not up. */
    public int[] startLinkCenter(final String title) {
        for (final Link link : this.links) {
            if (link.title().equals(title)) {
                return new int[] {link.x() + link.width() / 2, link.y() + link.height() / 2};
            }
        }
        return null;
    }

    /** Whether the New Project wizard is up, on either of its pages. */
    public boolean wizardOpen() {
        return this.wizard.isOpen();
    }

    /** Takes the wizard from its template page to its names page with {@code template} chosen. */
    public void chooseTemplate(final ProjectTemplate.Offer template) {
        this.wizard.chooseTemplate(template);
    }

    /* Properties, options, and the one-thing windows */

    private void showProperties(final String name) {
        this.properties.show(name);
    }

    /* Whether the bar over the editor is up: Start found an Empty Project, and it is still one. */
    private boolean emptyBarShown() {
        final ProjectFile project = this.loader.projects().get(this.emptyBar);
        if (project == null || project.kind() != ProjectFile.Kind.EMPTY) {
            this.emptyBar = "";
            return false;
        }
        return true;
    }

    /* The bar: what is the matter in two lines, and the two ways out under them. */
    private void drawEmptyBar(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        final Colours colours = PALETTE.get();
        g.fill(x + 2, y + 1, x + width - 2, y + EMPTY_BAR_H - 1, colours.barEdge());
        g.fill(x + 3, y + 2, x + width - 3, y + EMPTY_BAR_H - 2, colours.barGround());
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(VirtualStudioTexts.EMPTY_BAR.with(this.emptyBar)),
                width - 12), x + 6, y + 3, colours.barText());
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(VirtualStudioTexts.EMPTY_BAR_ASK), width - 12),
                x + 6, y + 12, colours.barText());
        final int makeW = font.width(GameText.resolve(VirtualStudioTexts.MAKE_CONSOLE_APP)) + 8;
        this.makeConsole.setBounds(x + 6, y + 21, makeW, BAR_BUTTON_H);
        this.emptyProperties.setBounds(x + 10 + makeW, y + 21,
                font.width(GameText.resolve(VirtualStudioTexts.PROPERTIES)) + 8, BAR_BUTTON_H);
    }

    /* "Make it a Console App" on the bar over the editor: the Empty Project becomes a program Start runs. */
    private void makeEmptyAConsoleApp() {
        final ProjectFile project = this.loader.projects().get(this.emptyBar);
        if (project != null) {
            this.loader.saveProject(project.withKind(ProjectFile.Kind.CONSOLE));
        }
        this.emptyBar = "";
    }

    private void layoutOptions(final Popup p) {
        final List<UiComponent> c = p.children();
        c.get(0).setBounds(p.x() + 4, p.contentTop() + 4, 50, 9);
        this.tabStepper.setBounds(p.x() + 56, p.contentTop() + 2, 96, 12);
        this.completionsBox.setBounds(p.x() + 4, p.contentTop() + 18, p.width() - 8, 9);
        this.optionsClose.setBounds(p.right() - 38, p.bottom() - 14, 34, 11);
    }

    private void setTabSize(final int value) {
        this.tabSize = value;
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            doc.area().setTabSize(value);
        }
    }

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

    private void showDock(final int tab) {
        this.dockTabs.setSelected(tab);
    }

    /** Types lines at the dock's terminal, one after the other as the machine answers each. */
    private void runInTerminal(final List<String> lines) {
        this.dockTabs.setSelected(DOCK_TERMINAL);
        this.typingInTerminal = true;
        this.typing.addAll(lines);
        if (this.terminal.free()) {
            typeNext();
        }
    }

    private void typeNext() {
        final String next = this.typing.poll();
        if (next != null) {
            this.terminal.run(next);
        }
    }

    /* The menus */

    private ContextMenu.Item item(final Text label, final boolean enabled, final Runnable action) {
        return new ContextMenu.Item(GameText.resolve(label), enabled, action);
    }

    private ContextMenu.Item item(final TextKey label, final boolean enabled, final Runnable action) {
        return item(label.text(), enabled, action);
    }

    private boolean hasDoc() {
        return this.workspace.current() != null;
    }

    private boolean hasSolution() {
        return this.loader.solution() != null;
    }

    private String currentProject() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            for (final String name : this.loader.projects().keySet()) {
                if (doc.path().startsWith(this.loader.projectDir(name) + "/")) {
                    return name;
                }
            }
        }
        return this.loader.startupName();
    }

    private List<ContextMenu.Item> fileMenu() {
        final List<ContextMenu.Item> items = new ArrayList<>(List.of(
                item(VirtualStudioTexts.NEW_PROJECT, true, () -> this.wizard.open(false)),
                item(StudioTexts.NEW_FILE, this.page == Page.SOLUTION, this::newFile),
                ContextMenu.Item.separator(),
                item(VirtualStudioTexts.OPEN_SOLUTION_ITEM, true, this::openSolutionByPicker),
                item(StudioTexts.OPEN_FOLDER_ITEM, true, this::openFolderByPicker),
                item(StudioTexts.OPEN_FILE_ITEM, this.page == Page.SOLUTION, this::goToFile)));
        for (final VirtualStudioLoader.Recent one : this.loader.recent()) {
            items.add(item(StudioTexts.RECENT.with(shortName(one.dir())), true, () -> openSolutionFolder(one.dir())));
        }
        items.add(ContextMenu.Item.separator());
        items.add(item(StudioTexts.SAVE, hasDoc(), this.workspace::save));
        items.add(item(StudioTexts.SAVE_ALL, this.workspace.anyDirty(), this.workspace::saveAll));
        items.add(ContextMenu.Item.separator());
        items.add(item(VirtualStudioTexts.CLOSE_SOLUTION, this.page == Page.SOLUTION, this::closeSolution));
        items.add(item(StudioTexts.EXIT, true, () -> ActiveDesktop.requestClose(KEY)));
        return items;
    }

    private List<ContextMenu.Item> editMenu() {
        // Visual Studio's Edit menu: the history and the clipboard first, then finding and the code's own.
        final CodeWorkspace.Doc doc = this.workspace.current();
        final CodeArea area = doc == null ? null : doc.area();
        return List.of(
                item(StudioTexts.UNDO, area != null, () -> area.undo()),
                item(StudioTexts.REDO, area != null, () -> area.redo()),
                ContextMenu.Item.separator(),
                item(StudioTexts.CUT, area != null, () -> area.cut()),
                item(StudioTexts.COPY, area != null, () -> area.copy()),
                item(StudioTexts.PASTE, area != null, () -> area.paste()),
                item(StudioTexts.SELECT_ALL, area != null, () -> area.selectAll()),
                ContextMenu.Item.separator(),
                item(StudioTexts.FIND_ITEM, hasDoc(), this::find),
                item(StudioTexts.GO_TO_LINE_ITEM, hasDoc(), this::goToLine),
                item(StudioTexts.TOGGLE_LINE_COMMENT, hasDoc(), this::toggleComment));
    }

    private List<ContextMenu.Item> viewMenu() {
        return List.of(
                item(VirtualStudioTexts.ERROR_LIST, true, () -> this.dockTabs.setSelected(DOCK_ERRORS)),
                item(VirtualStudioTexts.OUTPUT, true, () -> this.dockTabs.setSelected(DOCK_OUTPUT)),
                item(StudioTexts.TERMINAL, true, () -> {
                    this.dockTabs.setSelected(DOCK_TERMINAL);
                    this.typingInTerminal = true;
                }),
                item(VirtualStudioTexts.ASSEMBLY, hasSolution() && this.loader.projects().containsKey(currentProject()),
                        this::openAssembly),
                ContextMenu.Item.separator(),
                item(StudioTexts.ZOOM_IN, hasDoc(), () -> zoomEditor(1)),
                item(StudioTexts.ZOOM_OUT, hasDoc(), () -> zoomEditor(-1)),
                item(StudioTexts.RESET_ZOOM, hasDoc(), () -> setEditorScale(1.0f)),
                ContextMenu.Item.separator(),
                item(VirtualStudioTexts.START_WINDOW, true, this::closeSolution));
    }

    /**
     * The menu the right button opens on the code: the clipboard, then what the studio can do to the
     * code where the caret is, the way a studio keeps its refactorings a click away from the code.
     */
    private List<ContextMenu.Item> editorMenu() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        final boolean selected = doc != null && doc.area().document().hasSelection();
        return List.of(
                item(StudioTexts.CUT, selected, () -> pressInEditor(GLFW.GLFW_KEY_X)),
                item(StudioTexts.COPY, hasDoc(), () -> pressInEditor(GLFW.GLFW_KEY_C)),
                item(StudioTexts.PASTE, hasDoc(), () -> pressInEditor(GLFW.GLFW_KEY_V)),
                item(StudioTexts.SELECT_ALL, hasDoc(), () -> pressInEditor(GLFW.GLFW_KEY_A)),
                ContextMenu.Item.separator(),
                item(StudioTexts.TOGGLE_LINE_COMMENT, hasDoc(), this::toggleComment),
                ContextMenu.Item.submenu(GameText.resolve(VirtualStudioTexts.QUICK_ACTIONS), List.of(
                        item(StudioTexts.IMPLEMENT_INTERFACE, hasDoc(), this::implementInterface))),
                ContextMenu.Item.separator(),
                item(StudioTexts.GO_TO_LINE_ITEM, hasDoc(), this::goToLine));
    }

    /**
     * Sends a Ctrl key to the code area, which is where the clipboard commands live. The code's own menu asked for it,
     * so the code takes the keyboard too: what is typed next goes where the selection was made, not to the terminal.
     */
    private void pressInEditor(final int key) {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            this.typingInTerminal = false;
            doc.area().keyPressed(key, 0, GLFW.GLFW_MOD_CONTROL);
        }
    }

    /** The size the code is drawn at, shared by every open file, as the status bar shows it. */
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

    /** The desktop-local centre of the code area, where a test right-clicks the code; null with no file open. */
    public int[] editorCenter() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return null;
        }
        final CodeArea area = doc.area();
        return new int[] {area.x() + area.width() / 2, area.y() + area.height() / 2};
    }

    /** Whether the right-button menu on the code is up. */
    public boolean editorMenuOpen() {
        return this.editorContext.isOpen();
    }

    /**
     * Escape closes whatever menu or window is up, and takes back what Tab wrote at the terminal, before it means
     * anything to the desktop.
     */
    @Override
    public boolean wantsEscape() {
        return this.editorContext.isOpen() || this.treeContext.isOpen() || this.menuBar.isOpen()
                || this.palette.isOpen() || openPopup() != null
                || this.typingInTerminal && this.terminal.visible() && this.terminal.completing();
    }

    /** The labels of the code's right-button menu, so a test can read what it offers. */
    public List<String> editorMenuLabels() {
        final List<String> out = new ArrayList<>();
        for (final ContextMenu.Item entry : this.editorContext.items()) {
            out.add(entry.label());
        }
        return out;
    }

    /** The size the code is drawn at, as the status bar shows it. */
    public int zoomPercent() {
        return Math.round(this.editorScale * 100);
    }

    private List<ContextMenu.Item> projectMenu() {
        final boolean has = hasSolution() && this.loader.projects().containsKey(currentProject());
        return List.of(
                item(VirtualStudioTexts.ADD_NEW_ITEM_ITEM, has, this::addNewItem),
                item(VirtualStudioTexts.ADD_EXISTING_ITEM, has, this::addExistingItem),
                item(VirtualStudioTexts.ADD_REFERENCE, has && this.loader.projects().size() > 1, this::addReference),
                item(VirtualStudioTexts.ADD_NEW_PROJECT, hasSolution(), () -> this.wizard.open(true)),
                ContextMenu.Item.separator(),
                item(VirtualStudioTexts.SET_STARTUP, has, this::setStartup),
                item(VirtualStudioTexts.PROPERTIES, has, () -> showProperties(currentProject())),
                item(VirtualStudioInstall.MENU, has && isSite(currentProject()), this::installSite));
    }

    /* Whether the project {@code name} is a Blazar Web App, which a server serves. */
    private boolean isSite(final String name) {
        final ProjectFile project = this.loader.projects().get(name);
        return project != null && project.kind() == ProjectFile.Kind.WEB_APP;
    }

    /* Whether the project {@code name} is an app for telephones, which its emulator runs. */
    private boolean isPhoneApp(final String name) {
        final ProjectFile project = this.loader.projects().get(name);
        return project != null && project.kind() == ProjectFile.Kind.PHONE_APP;
    }

    /**
     * Shows {@code window} inside the emulator's telephone when it is the phone app's this studio started; false when
     * it is another program's, which the desktop opens as any window.
     */
    public boolean takeWindow(final UiWindowPayload window) {
        return this.phone.take(window);
    }

    /** Hands what the server told of the player's telephones to the studio that asked. */
    public static void deliver(final StudioPhonesPayload told) {
        VirtualStudioPhone.deliver(told);
    }

    /** The telephone in its emulator, for a test. */
    public EmulatedPhone emulator() {
        return this.phone.emulator();
    }

    /** Builds phone apps for {@code family} from now on, as picking it on the toolbar does. */
    public void targetFamily(final MobileFamily family) {
        this.phone.choose(family);
    }

    /** The telephones the toolbar lists, for a test; {@link #pickPhone} picks one by its place. */
    public List<String> phoneLabels() {
        return this.phone.deviceLabels();
    }

    public void pickPhone(final int index) {
        this.phone.pick(index);
    }

    /* Opens Install as Service for the current project, as last built. */
    private void installSite() {
        final ProjectFile project = this.loader.projects().get(currentProject());
        if (project != null) {
            this.installer.show(project.name(), this.build.builtPath(project), this.build.siteBytes(project.name()));
        }
    }

    private List<ContextMenu.Item> buildMenu() {
        final String name = currentProject();
        return List.of(
                item(VirtualStudioTexts.BUILD_SOLUTION, this.page == Page.SOLUTION, this::buildSolution),
                item(VirtualStudioTexts.REBUILD_SOLUTION, this.page == Page.SOLUTION, this.build::rebuildSolution),
                item(VirtualStudioTexts.CLEAN_SOLUTION, hasSolution(), this.build::cleanSolution),
                item(name.isEmpty() ? VirtualStudioTexts.BUILD_PROJECT.text()
                        : VirtualStudioTexts.BUILD_NAMED.with(name), hasSolution() && !name.isEmpty(),
                        () -> this.build.buildProject(name)),
                item(VirtualStudioTexts.CANCEL_BUILD, this.build.progress().going(), this.build::cancel),
                ContextMenu.Item.separator(),
                isPhoneApp(name) ? item(VirtualStudioTexts.PUBLISH.with(name), true,
                        () -> this.build.publishPhoneApp(name))
                        : item(VirtualStudioTexts.PACKAGE, hasSolution() && !this.loader.startupName().isEmpty(),
                        this.build::packageStartup));
    }

    private List<ContextMenu.Item> debugMenu() {
        final boolean solution = this.page == Page.SOLUTION;
        final boolean live = this.debug.active();
        final boolean paused = this.debug.paused();
        return List.of(
                live ? item(DebugTexts.CONTINUE, paused, this.debug::resume)
                        : item(DebugTexts.START_DEBUGGING, solution, this::startDebugging),
                item(DebugTexts.START_WITHOUT, solution && !live, this::startProgram),
                item(DebugTexts.PAUSE, live && !paused, this.debug::pause),
                item(DebugTexts.STOP, live, this.debug::stop),
                item(DebugTexts.RESTART, live, this.debug::restart),
                item(StudioTexts.STOP, this.terminal.busy(), this.terminal::interrupt),
                ContextMenu.Item.separator(),
                item(DebugTexts.STEP_INTO, paused, this.debug::stepInto),
                item(DebugTexts.STEP_OVER, paused, this.debug::stepOver),
                item(DebugTexts.STEP_OUT, paused, this.debug::stepOut),
                ContextMenu.Item.separator(),
                item(DebugTexts.TOGGLE_BREAKPOINT, this.workspace.current() != null, this.debugging::toggleAtCaret),
                item(DebugTexts.DELETE_BREAKPOINTS, !this.debug.allBreakpoints().isEmpty(), this.debug::deleteAll),
                item(DebugTexts.ADD_WATCH, solution, () -> ask(DebugTexts.ADD_WATCH, "", this.debug::addWatch)));
    }

    private List<ContextMenu.Item> toolsMenu() {
        return List.of(item(VirtualStudioTexts.OPTIONS_ITEM, true, () -> {
            this.tabStepper.setAmount(this.tabSize);
            this.options.open();
        }));
    }

    private List<ContextMenu.Item> helpMenu() {
        return List.of(item(VirtualStudioTexts.ABOUT_ITEM, true,
                () -> this.workspace.say(GameText.resolve(VirtualStudioTexts.ABOUT))));
    }

    /* What the menus do */

    /** The kinds the Open Project/Solution window offers: what the studio opens as a solution, then everything. */
    private static List<FileDialog.Filter> solutionFilters() {
        return List.of(FileDialog.Filter.of(VirtualStudioTexts.SOLUTIONS, SolutionFile.EXTENSION,
                        LanguageLevel.SIGMA_SHARP.projectExtension(), LanguageLevel.SIGMA.projectExtension()),
                FileDialog.Filter.ALL);
    }

    private void openSolutionByPicker() {
        this.dialog.openFile(VirtualStudioTexts.OPEN_SOLUTION_TITLE.text(), LOCATION, solutionFilters(),
                this::openFile);
    }

    private void openFolderByPicker() {
        this.dialog.openFolder(StudioTexts.OPEN_FOLDER.text(), LOCATION, this::openFolder);
    }

    /** Shows the Open Project/Solution window, as the File menu does; a test drives it from here. */
    public void showOpenSolutionDialog() {
        openSolutionByPicker();
    }

    /** The system's file window this studio opens, for a test to drive. */
    public FileDialog dialog() {
        return this.dialog;
    }

    private void goToFile() {
        final List<CommandPalette.Entry> entries = new ArrayList<>();
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            if (!row.file().directory()) {
                final String path = row.file().path();
                entries.add(new CommandPalette.Entry(shortName(path), "", () -> this.workspace.open(path)));
            }
        }
        for (final ProjectFile project : this.loader.projects().values()) {
            for (final String source : project.sources()) {
                final String path = join(this.loader.projectDir(project.name()), source);
                entries.add(new CommandPalette.Entry(project.name() + "/" + source, "", () -> this.workspace.open(path)));
            }
        }
        this.palette.open(entries, "");
    }

    private void newFile() {
        final String project = currentProject();
        ask(StudioTexts.NEW_FILE, "untitled" + sourceSuffix(this.loader.projects().get(project)), name -> {
            if (name.isEmpty()) {
                return;
            }
            final String dir = this.loader.projects().containsKey(project) ? this.loader.projectDir(project)
                    : this.loader.dir();
            this.workspace.newFile(join(dir, name));
            setTabSize(this.tabSize);
        });
    }

    private void addNewItem() {
        addNewItem(currentProject());
    }

    private void addNewItem(final String name) {
        final ProjectFile project = this.loader.projects().get(name);
        if (project == null) {
            return;
        }
        ask(VirtualStudioTexts.ADD_NEW_ITEM, VirtualStudioLoader.newItemName(project), file -> {
            if (file.isEmpty()) {
                return;
            }
            this.workspace.newFile(join(this.loader.projectDir(name), file));
            this.loader.saveProject(project.withSource(file));
        });
    }

    private void addExistingItem() {
        addExistingItem(currentProject());
    }

    private void addExistingItem(final String name) {
        final ProjectFile project = this.loader.projects().get(name);
        if (project == null) {
            return;
        }
        final List<CommandPalette.Entry> entries = new ArrayList<>();
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            final String path = row.file().path();
            if (!row.file().directory() && path.startsWith(this.loader.projectDir(name) + "/")
                    && VirtualStudioLoader.takes(project, path)) {
                final String relative = path.substring(this.loader.projectDir(name).length() + 1);
                if (!project.sources().contains(relative)) {
                    entries.add(new CommandPalette.Entry(relative, "",
                            () -> this.loader.saveProject(project.withSource(relative))));
                }
            }
        }
        this.palette.open(entries, "");
    }

    private void addReference() {
        addReference(currentProject());
    }

    private void addReference(final String name) {
        final ProjectFile project = this.loader.projects().get(name);
        if (project == null) {
            return;
        }
        final List<CommandPalette.Entry> entries = new ArrayList<>();
        for (final String other : this.loader.projects().keySet()) {
            // Each compiler builds its own language, so a project references only projects written in it.
            final ProjectFile candidate = this.loader.projects().get(other);
            if (!other.equals(name) && !project.references().contains(other)
                    && candidate.language().equals(project.language())) {
                entries.add(new CommandPalette.Entry(other, "",
                        () -> this.loader.saveProject(project.withReference(other))));
            }
        }
        this.palette.open(entries, "");
    }

    private void setStartup() {
        setStartup(currentProject());
    }

    private void setStartup(final String name) {
        if (this.loader.solution() != null && this.loader.projects().containsKey(name)) {
            this.loader.setSolution(this.loader.solution().withStartup(name));
            this.loader.saveSolution();
        }
    }

    /* The tree's right-button menu */

    /** What the right button offers on a row of the Solution Explorer, by what the row is. */
    private List<ContextMenu.Item> treeMenu(final Node node) {
        final boolean several = this.loader.projects().size() > 1;
        return switch (node.kind()) {
            case SOLUTION -> this.loader.solution() == null
                    ? List.of(item(VirtualStudioTexts.REFRESH, true, this.workspace::refresh))
                    : List.of(item(VirtualStudioTexts.BUILD_SOLUTION, true, this::buildSolution),
                            item(VirtualStudioTexts.CLEAN_SOLUTION, true, this.build::cleanSolution),
                            ContextMenu.Item.separator(),
                            item(VirtualStudioTexts.ADD_NEW_PROJECT, true, () -> this.wizard.open(true)));
            case PROJECT -> List.of(
                    item(VirtualStudioTexts.BUILD, true, () -> this.build.buildProject(node.project())),
                    item(VirtualStudioTexts.SET_STARTUP, true, () -> setStartup(node.project())),
                    ContextMenu.Item.separator(),
                    item(VirtualStudioTexts.ADD_NEW_ITEM_ITEM, true, () -> addNewItem(node.project())),
                    item(VirtualStudioTexts.ADD_EXISTING_ITEM, true, () -> addExistingItem(node.project())),
                    item(VirtualStudioTexts.ADD_REFERENCE, several, () -> addReference(node.project())),
                    ContextMenu.Item.separator(),
                    item(VirtualStudioTexts.PROPERTIES, true, () -> showProperties(node.project())));
            case SOURCE -> List.of(
                    item(VirtualStudioTexts.OPEN, true, () -> this.workspace.open(node.path())),
                    ContextMenu.Item.separator(),
                    item(VirtualStudioTexts.EXCLUDE, true, () -> excludeSource(node)),
                    item(VirtualStudioTexts.DELETE, true, () -> askDelete(node)));
            case OUTPUT -> List.of(
                    item(VirtualStudioTexts.OPEN, true, () -> this.workspace.open(node.path())),
                    ContextMenu.Item.separator(),
                    item(VirtualStudioTexts.DELETE, true, () -> askDelete(node)));
            case FOLDER_FILE -> {
                final DiskFilesPayload.WireFile file = fileAt(node.path());
                yield file == null || file.directory()
                        ? List.of(item(VirtualStudioTexts.OPEN, true, () -> this.workspace.toggleFolder(node.path())))
                        : List.of(item(VirtualStudioTexts.OPEN, true, () -> this.workspace.open(node.path())),
                                ContextMenu.Item.separator(),
                                item(VirtualStudioTexts.DELETE, true, () -> askDelete(node)));
            }
            default -> List.of();
        };
    }

    /** Takes the source out of its project's file, leaving the file itself on the disk. */
    private void excludeSource(final Node node) {
        final ProjectFile project = this.loader.projects().get(node.project());
        if (project != null) {
            this.loader.saveProject(project.withoutSource(relativeSource(project, node.path())));
        }
    }

    /** A source's name as the project file lists it: its path inside the project's folder. */
    private String relativeSource(final ProjectFile project, final String path) {
        final String prefix = this.loader.projectDir(project.name()) + "/";
        return path.startsWith(prefix) ? path.substring(prefix.length()) : shortName(path);
    }

    /** Asks before a file goes: deleting is the one thing the tree does that cannot be undone. */
    private void askDelete(final Node node) {
        this.deleting = node;
        this.askDelete.open();
    }

    private String deletingName() {
        return this.deleting == null ? "" : shortName(this.deleting.path());
    }

    private void layoutAskDelete(final Popup p) {
        final List<UiComponent> c = p.children();
        final int y = p.bottom() - 15;
        c.get(0).setBounds(p.x() + 4, y, 44, 11);
        c.get(1).setBounds(p.right() - 44, y, 40, 11);
    }

    /**
     * Deletes the file the question was about: off the disk, off its tab if it was open, and out of
     * its project's file when the project listed it.
     */
    private void deleteNode() {
        final Node node = this.deleting;
        this.deleting = null;
        if (node == null || node.path().isEmpty()) {
            return;
        }
        final List<CodeWorkspace.Doc> docs = this.workspace.docs();
        for (int i = 0; i < docs.size(); i++) {
            if (docs.get(i).path().equals(node.path())) {
                this.workspace.close(i);
                break;
            }
        }
        PacketDistributor.sendToServer(new DeleteFilePayload(this.host, node.path()));
        final ProjectFile project = this.loader.projects().get(node.project());
        if (node.kind() == NodeKind.SOURCE && project != null) {
            this.loader.saveProject(project.withoutSource(relativeSource(project, node.path())));
        }
        this.build.print(VirtualStudioTexts.DELETED.with(shortName(node.path())));
        FilesApps.diskChanged();
        this.workspace.refresh();
    }

    /** The labels of the tree's rows, top to bottom, so a test can find one. */
    public List<String> explorerLabels() {
        final List<String> out = new ArrayList<>();
        for (final Node node : nodes()) {
            out.add(node.label());
        }
        return out;
    }

    /** The middle of the tree row with that label, window-relative, or null when there is none. */
    public int[] explorerRowPoint(final String label) {
        final int index = explorerLabels().indexOf(label);
        return index < 0 ? null : this.explorer.rowCenter(index);
    }

    /** Whether the tree's right-button menu is up. */
    public boolean treeMenuOpen() {
        return this.treeContext.isOpen();
    }

    /** The labels of the tree's right-button menu, so a test can read what it offers. */
    public List<String> treeMenuLabels() {
        final List<String> out = new ArrayList<>();
        for (final ContextMenu.Item entry : this.treeContext.items()) {
            out.add(entry.label());
        }
        return out;
    }

    /** The middle of the tree menu's entry with that label, or null. */
    public int[] treeMenuPoint(final String label) {
        final int index = treeMenuLabels().indexOf(label);
        return index < 0 ? null : this.treeContext.itemCenter(index);
    }

    /** Whether the question before a delete is up. */
    public boolean deleteQuestionOpen() {
        return this.askDelete.isOpen();
    }

    /** Whether a question asking for a name is up. */
    public boolean askOpen() {
        return this.ask.isOpen();
    }

    /** Answers the name question up with {@code name}, as typing it and pressing OK does. */
    public void answerAsk(final String name) {
        if (this.ask.isOpen()) {
            this.askField.set(name);
            this.ask.close();
            this.askAction.accept(name.trim());
        }
    }

    /** Answers the question before a delete, as its Delete button does. */
    public void confirmDelete() {
        if (this.askDelete.isOpen()) {
            this.askDelete.close();
            deleteNode();
        }
    }

    /** Whether a project's Properties window is up. */
    public boolean propertiesOpen() {
        return this.properties.isOpen();
    }

    /** What the version buttons say, Default first, while the Build page shows them. */
    public List<String> versionButtonLabels() {
        return this.properties.versionButtonLabels();
    }

    /** Where the version button that says {@code label} is drawn, for a test to click it, or null. */
    public int[] versionButtonPoint(final String label) {
        return this.properties.versionButtonPoint(label);
    }

    /** The lines under the version buttons, as the Build page shows them. */
    public List<String> versionHintLines() {
        return this.properties.versionHintLines();
    }

    /** Turns the open Properties window to its page at {@code index}: Application, Build, Memory, Debug, References. */
    public void showPropertiesPage(final int index) {
        this.properties.showPage(index);
    }

    private void openAssembly() {
        final ProjectFile project = this.loader.projects().get(currentProject());
        if (project != null && project.buildsAListing()) {
            this.workspace.open(join(this.loader.projectDir(project.name()), project.entry()));
        }
    }

    private void goToLine() {
        ask(StudioTexts.GO_TO_LINE, "", value -> {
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

    /* The window */

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        this.look = new StudioSkin(osSkin);
        this.workspace.setPalette(InkPalette.forGround(osSkin.isDark()));
        this.terminal.setSkin(osSkin);
    }

    @Override
    public String title() {
        final CodeWorkspace.Doc doc = this.workspace.current();
        final String where = this.loader.solution() != null ? this.loader.solution().name()
                : this.page == Page.SOLUTION ? shortName(this.loader.dir()) : "";
        if (doc == null) {
            return where.isEmpty() ? "Virtual Studio" : where + " - Virtual Studio";
        }
        return doc.name() + (doc.dirty() ? " *" : "") + " - " + (where.isEmpty() ? "" : where + " - ") + "Virtual Studio";
    }

    @Override
    public int defaultWidth() {
        return 374;
    }

    @Override
    public int defaultHeight() {
        return 262;
    }

    @Override
    public int minWidth() {
        return 250;
    }

    @Override
    public int minHeight() {
        return 160;
    }

    @Override
    public void onRestored() {
        if (this.page == Page.SOLUTION) {
            this.workspace.refresh();
        }
    }

    @Override
    public void onClosed() {
        // A program being debugged ends with the studio that was debugging it, and an emulator's app with it.
        this.debug.close();
        this.phone.close();
        this.preview.close();
        this.build.stop();
        this.workspace.release();
        this.dialog.release();
        this.terminal.release();
        CodeFileReplies.forget(this);
    }

    @Override
    public boolean unsavedWork() {
        return this.workspace.anyDirty();
    }

    /** What the dock's terminal has printed, one line after another. */
    public String terminalText() {
        return this.terminal.scrollbackText();
    }

    @Override
    public boolean modalActive() {
        // The file window is a window of its own over this one; the desktop holds this one while it is up.
        return this.wizard.isOpen() || this.ask.isOpen()
                || this.properties.isOpen() || this.installer.isOpen() || this.options.isOpen()
                || this.askClose.isOpen() || this.askDelete.isOpen();
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        // The window's inside is the studio's own; what it opens over itself, its dialogs and menus, is the system's.
        final StudioSkin.Colours own = this.look.colours();
        final UiContext ctx = new UiContext(this.look, font, mouseX, mouseY, partialTick);
        final UiContext over = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        g.fill(x, y, x + width, y + height, own.ground());
        this.root.setBounds(x, y, width, height);
        this.menuBar.setBounds(x, y, width, MENU_H);
        this.menuBar.setWindow(x, y, width, height);
        this.winX = x;
        this.winY = y;
        this.winW = width;
        this.winH = height;
        final int top = y + MENU_H;

        final CodeWorkspace.Doc doc = this.workspace.current();
        // What the Start Window does not show is hidden outright: a list with no room still has rows to draw.
        final boolean start = this.page == Page.START;
        for (final UiComponent part
                : List.of(this.start, this.cancel, this.explorer, this.tabs, this.dockTabs, this.errors,
                        this.outputList, this.terminal, this.makeConsole, this.emptyProperties)) {
            part.setVisible(!start);
        }
        /*
         * A phone app runs in the emulator with the studio round it as it was; the debugger's panes come once it stops
         * at a breakpoint.
         */
        final boolean phone = !start && isPhoneApp(this.loader.startupName());
        final boolean debugging = !start && this.debugging.shows()
                && !(phone && this.phone.running() && !this.debug.paused());
        this.debugging.setVisible(!start, debugging, !phone);
        if (start) {
            drawStartWindow(g, font, x, top, width, height - MENU_H - STATUS_H);
        } else {
            this.debugging.follow();
            g.fill(x, top, x + width, top + TOOLBAR_H, own.band());
            // While a program is being debugged, Continue stands where Start was; while one is built, what stops it.
            final boolean building = !debugging && this.build.progress().going();
            final int cancelW = StudioBuildProgress.cancelWidth(font);
            final int startW = Math.round(font.width(GameText.resolve(StudioTexts.START)) * SMALL) + START_PAD;
            // The configuration comes first and what starts or stops next; a phone app has its two lists after that.
            final int first = x + TOOL_DX;
            final int next = first + (phone ? 0 : CONFIG_W);
            this.start.setVisible(!debugging && !building);
            this.start.setBounds(next, top + TOOL_DY, startW, TOOLBAR_H - 2 * TOOL_DY);
            this.cancel.setVisible(building);
            this.cancel.setBounds(next, top + TOOL_DY, cancelW, TOOLBAR_H - 2 * TOOL_DY);
            this.debugging.layoutToolbar(first, top + TOOL_DY, TOOLBAR_H - 2 * TOOL_DY);
            if (phone && !debugging) {
                final int from = next + (building ? cancelW : startW) + VirtualStudioDebug.TOOL_GAP;
                this.phone.layoutToolbar(from, top + TOOL_DY, TOOLBAR_H - 2 * TOOL_DY, x + width - TOOL_DX - from);
            }
            final int bodyY = top + TOOLBAR_H;
            final int bodyH = height - MENU_H - TOOLBAR_H - STATUS_H;
            final int codeX = x;
            // The dividers hold their places between frames, within what the window can afford.
            this.sideW = Math.max(60, Math.min(width - 120, this.sideW));
            final int codeW = width - this.sideW;
            final int sideX = x + codeW;
            // The Diagnostic Tools stand where the Solution Explorer was, as long as a program is being debugged.
            final boolean emulator = this.phone.shows();
            this.explorer.setVisible(!debugging && !emulator);
            if (emulator) {
                this.phone.renderPane(g, ctx, sideX, bodyY, this.sideW, bodyH);
            } else if (debugging) {
                this.debugging.drawDiagnostics(g, font, sideX, bodyY, this.sideW, bodyH);
            } else {
                g.fill(sideX, bodyY, sideX + this.sideW, bodyY + bodyH, own.side());
                final ShellPen pen = new ShellPen(g, font, null, -1, -1);
                pen.text(pen.cut(GameText.resolve(VirtualStudioTexts.SOLUTION_EXPLORER), this.sideW - 2 * TOOL_DX,
                        SMALL), sideX + TOOL_DX, bodyY + 4, own.dim(), SMALL);
            }
            this.explorer.setBounds(sideX, bodyY + SIDE_HEAD_H, this.sideW, bodyH - SIDE_HEAD_H);
            // The bar over the editor pushes the code down under it, as the studio it imitates does.
            final int barH = emptyBarShown() && !debugging ? EMPTY_BAR_H : 0;
            this.makeConsole.setVisible(barH > 0);
            this.emptyProperties.setVisible(barH > 0);
            if (barH > 0) {
                drawEmptyBar(g, font, codeX, bodyY, codeW);
            }
            // The open files' tabs stand on the tools' band, the one in front on the editor's own ground.
            g.fill(codeX, bodyY + barH, codeX + codeW, bodyY + barH + TAB_H, own.band());
            this.tabs.setBounds(codeX, bodyY + barH, codeW, TAB_H);
            this.tabs.setSelected(this.workspace.currentIndex());
            final int paneY = bodyY + barH + TAB_H;
            final int paneH = bodyH - barH - TAB_H;
            this.dockH = Math.max(TAB_H + ROW_H * 2, Math.min(paneH - MIN_CODE_H, this.dockH));
            final boolean dockShown = paneH - this.dockH >= MIN_CODE_H;
            final int codeH = dockShown ? paneH - this.dockH : paneH;
            // Beside a site's style sheet stands a page of the site, as the sheet has it while it is written.
            final int previewW = debugging ? 0 : this.preview.width(doc, codeW);
            if (doc != null) {
                doc.area().setBounds(codeX, paneY, codeW - previewW, codeH);
            }
            if (previewW > 0) {
                this.preview.draw(g, font, this.look, doc, codeX + codeW - previewW, paneY, previewW, codeH);
            }
            this.look.dockFrom(paneY + codeH);
            if (dockShown) {
                g.fill(codeX, paneY + codeH, codeX + codeW, bodyY + bodyH, own.dock());
                g.fill(codeX, paneY + codeH, codeX + codeW, paneY + codeH + 1, own.line());
            }
            // While debugging, the dock holds the debugger's panes in place of the build's.
            layoutDock(codeX, paneY + codeH, codeW, dockShown && !debugging ? this.dockH : 0);
            this.debugging.layoutDock(codeX, paneY + codeH, codeW, dockShown && debugging ? this.dockH : 0);
            if (dockShown && debugging) {
                this.debugging.drawDockHeadings(g, font, codeX, paneY + codeH, codeW);
            } else if (dockShown && this.dockTabs.selected() == DOCK_ERRORS) {
                drawErrorHeader(g, font, codeX, paneY + codeH + TAB_H, codeW);
            }
            if (doc == null) {
                drawEmpty(g, font, codeX, paneY, codeW, codeH);
            }
            this.dividerX = sideX;
            this.dividerY = paneY + codeH;
            this.bodyTop = bodyY;
            this.bodyBottom = bodyY + bodyH;
        }
        this.root.render(g, ctx);
        if (doc != null && this.page == Page.SOLUTION) {
            doc.area().render(g, ctx);
        }
        if (debugging) {
            final String where = doc == null ? "" : GameText.resolve(EditorTexts.LINE_AND_COLUMN.with(
                    doc.area().document().cursorLine() + 1, doc.area().document().cursorCol() + 1));
            this.debugging.drawStatus(g, font, x, y + height - STATUS_H, width, STATUS_H, where,
                    this.loader.solution() == null ? this.debug.name() : this.loader.solution().name());
        } else {
            drawStatus(g, font, x, y + height - STATUS_H, width, doc);
        }
        if (phone && !debugging) {
            this.phone.renderToolbar(g, ctx);
        }
        this.completions.render(g, over);
        this.palette.render(g, over, x, top, width);
        for (final Popup popup : popups()) {
            if (popup.isOpen()) {
                popup.renderIn(g, over, x, y, width, height);
            }
        }
        this.editorContext.render(g, over);
        this.treeContext.render(g, over);
        this.menuBar.render(g, ctx);
    }

    private void layoutDock(final int x, final int y, final int width, final int height) {
        final boolean shown = height > 0;
        final int tab = this.dockTabs.selected();
        this.dockTabs.setVisible(shown);
        this.errors.setVisible(shown && tab == DOCK_ERRORS);
        this.outputList.setVisible(shown && tab == DOCK_OUTPUT);
        this.terminal.setVisible(shown && tab == DOCK_TERMINAL);
        this.dockTabs.setBounds(x, y, width, TAB_H);
        // The error list sits under its column headings; the others fill the dock.
        this.errors.setBounds(x, y + TAB_H + CAPTION_H, width, Math.max(0, height - TAB_H - CAPTION_H));
        this.outputList.setBounds(x, y + TAB_H, width, Math.max(0, height - TAB_H));
        this.terminal.setBounds(x, y + TAB_H, width, Math.max(0, height - TAB_H));
    }

    /* The Error List's columns: where each starts, as a share of the dock's width. */
    private static final int COL_CODE_W = 44;
    private static final int COL_FILE_W = 58;
    private static final int COL_LINE_W = 22;

    /** The headings over the Error List, in the columns the rows use. */
    private void drawErrorHeader(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final int ink = this.look.dim();
        final float line = y + (CAPTION_H - 8 * SMALL) / 2.0F;
        final int fileX = x + width - COL_LINE_W - COL_FILE_W;
        pen.text(pen.cut(GameText.resolve(VirtualStudioTexts.CODE_COLUMN), COL_CODE_W - 2, SMALL), x + STATUS_DX,
                line, ink, SMALL);
        pen.text(GameText.resolve(VirtualStudioTexts.DESCRIPTION_COLUMN), x + STATUS_DX + COL_CODE_W, line, ink,
                SMALL);
        pen.text(pen.cut(GameText.resolve(VirtualStudioTexts.FILE_COLUMN), COL_FILE_W - 2, SMALL), fileX, line, ink,
                SMALL);
        pen.text(pen.cut(GameText.resolve(VirtualStudioTexts.LINE_COLUMN), COL_LINE_W - 2, SMALL),
                x + width - COL_LINE_W, line, ink, SMALL);
    }

    /** The Start Window: what was opened lately on the left, the ways to begin on the right. */
    private void drawStartWindow(final GuiGraphics g, final Font font, final int x, final int y,
                                 final int width, final int height) {
        final InkPalette palette = InkPalette.forGround(this.skin.isDark()).get();
        this.links.clear();
        // The recent list needs less room than the cards, whose titles are whole sentences.
        final int half = width * 2 / 5;
        g.fill(x, y, x + half, y + height, this.look.colours().side());
        g.fill(x + half, y, x + width, y + height, palette.ground());
        Draw.pushScissor(g, x, y, x + width, y + height);
        int ly = y + 6;
        Draw.text(g, font, GameText.resolve(VirtualStudioTexts.OPEN_RECENT), x + 6, ly, this.look.text());
        ly += 12;
        final List<VirtualStudioLoader.Recent> recent = this.loader.recent();
        if (recent.isEmpty()) {
            Draw.text(g, font, GameText.resolve(StudioTexts.NOTHING_YET), x + 6, ly, this.look.dim());
        }
        // Grouped by how long ago each was opened, the way the studio it imitates lists them, each with its hour.
        final ClientLevel level = Minecraft.getInstance().level;
        final long today = Stamps.day(level == null ? 0L : level.getGameTime());
        TextKey heading = null;
        for (final VirtualStudioLoader.Recent one : recent) {
            final TextKey group = recentGroup(today - Stamps.day(one.ticks()));
            if (group != heading) {
                heading = group;
                Draw.text(g, font, GameText.resolve(group), x + 6, ly, this.look.dim());
                ly += 10;
            }
            final String dir = one.dir();
            final String label = SolutionFile.fileName(shortName(dir));
            final String when = Stamps.of(one.ticks());
            if (this.mouseX >= x + 3 && this.mouseX < x + half - 3 && this.mouseY >= ly - 1 && this.mouseY < ly + 17) {
                g.fill(x + 3, ly - 2, x + half - 3, ly + 17, this.look.listHover());
            }
            Draw.text(g, font, font.plainSubstrByWidth(label, half - 18 - font.width(when)), x + 6, ly,
                    this.look.accent());
            Draw.text(g, font, when, x + half - 6 - font.width(when), ly, this.look.dim());
            Draw.text(g, font, font.plainSubstrByWidth("C:\\" + dir.replace('/', '\\'), half - 12), x + 6, ly + 9,
                    this.look.dim());
            this.links.add(new Link(label, x + 6, ly - 1, half - 12, 18, () -> openSolutionFolder(dir)));
            ly += 20;
        }
        int ry = y + 6;
        final int rx = x + half + 8;
        Draw.text(g, font, GameText.resolve(VirtualStudioTexts.GET_STARTED), rx, ry, palette.plain());
        ry += 12;
        final int cardW = width - half - 16;
        ry = card(g, font, rx, ry, cardW, VirtualStudioTexts.OPEN_SOLUTION_CARD, VirtualStudioTexts.OPEN_SOLUTION_HINT,
                this::openSolutionByPicker, palette);
        ry = card(g, font, rx, ry, cardW, VirtualStudioTexts.OPEN_FOLDER_CARD, VirtualStudioTexts.OPEN_FOLDER_HINT,
                this::openFolderByPicker, palette);
        ry = card(g, font, rx, ry, cardW, VirtualStudioTexts.OPEN_FILE_CARD, VirtualStudioTexts.OPEN_FILE_HINT,
                this::openFileFromStart, palette);
        card(g, font, rx, ry, cardW, VirtualStudioTexts.CREATE_PROJECT, VirtualStudioTexts.CREATE_PROJECT_HINT,
                () -> this.wizard.open(false), palette);
        Draw.popScissor(g);
    }

    /* The heading a solution opened that many days ago is listed under. */
    private static TextKey recentGroup(final long daysAgo) {
        if (daysAgo <= 0) {
            return VirtualStudioTexts.TODAY;
        }
        if (daysAgo == 1) {
            return VirtualStudioTexts.YESTERDAY;
        }
        return daysAgo < 7 ? VirtualStudioTexts.THIS_WEEK : VirtualStudioTexts.OLDER;
    }

    private int card(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                     final TextKey titleKey, final TextKey subKey, final Runnable action, final InkPalette palette) {
        final String title = GameText.resolve(titleKey);
        g.fill(x, y, x + width, y + 20, palette.gutter());
        Draw.text(g, font, font.plainSubstrByWidth(title, width - 6), x + 3, y + 2, palette.plain());
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(subKey), width - 6), x + 3, y + 11,
                palette.gutterText());
        this.links.add(new Link(title, x, y, width, 20, action));
        return y + 23;
    }

    /** Open a file from the Start Window: pick its folder, then the file. */
    private void openFileFromStart() {
        this.dialog.openFile(StudioTexts.OPEN_FILE.text(), LOCATION, FileDialog.Filter.sources(), this::openFile);
    }

    private void drawEmpty(final GuiGraphics g, final Font font, final int x, final int y,
                           final int width, final int height) {
        final InkPalette palette = InkPalette.forGround(this.skin.isDark()).get();
        g.fill(x, y, x + width, y + height, palette.ground());
        Draw.pushScissor(g, x, y, x + width, y + height);
        Draw.text(g, font, GameText.resolve(this.loader.solution() == null ? VirtualStudioTexts.EMPTY_FOLDER
                : VirtualStudioTexts.EMPTY_SOLUTION), x + 6, y + 6, palette.gutterText());
        Draw.popScissor(g);
    }

    private void drawStatus(final GuiGraphics g, final Font font, final int x, final int y,
                            final int width, final CodeWorkspace.Doc doc) {
        if (this.build.progress().going()) {
            this.zoomMinus = null;
            this.zoomPlus = null;
            this.build.progress().drawFoot(g, font, x, y, width, STATUS_H, doc == null ? ""
                    : GameText.resolve(EditorTexts.LINE_AND_COLUMN.with(doc.area().document().cursorLine() + 1,
                    doc.area().document().cursorCol() + 1)));
            return;
        }
        this.look.statusBar(g, x, y, width, STATUS_H);
        final StudioSkin.Colours own = this.look.colours();
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final float line = y + (STATUS_H - 8 * SMALL) / 2.0F;
        final int errorCount = (int) errorRows().stream().filter(row -> !row.warning()).count();
        // A phone app that runs is said where the studio says it is ready.
        final String runs = this.phone.status();
        /*
         * The right-hand pieces are laid out first, so the message on the left is cut to the room
         * left before them: a saved path can be longer than the bar, and it stops rather than runs
         * under the zoom.
         */
        final float right = drawStatusRight(pen, x, y, width, doc);
        final String left = pen.cut(!runs.isEmpty() ? runs : GameText.resolve(errorCount == 0
                ? VirtualStudioTexts.READY.text() : VirtualStudioTexts.ERRORS.with(errorCount)),
                right - x - STATUS_DX - 6, SMALL);
        pen.text(left, x + STATUS_DX, line, own.onAccent(), SMALL);
        if (!this.workspace.status().isEmpty()) {
            final float from = x + STATUS_DX + pen.wide(left, SMALL) + 8;
            final float room = right - 6 - from;
            // A word cut to its first letters tells nothing: with so little room it is left out.
            if (room > LEAST_STATUS) {
                pen.text(pen.cut(this.workspace.status(), room, SMALL), from, line, own.onAccentDim(), SMALL);
            }
        }
    }

    /** Draws what the status bar keeps on its right, and says where that begins. */
    private float drawStatusRight(final ShellPen pen, final int x, final int y, final int width,
                                  final CodeWorkspace.Doc doc) {
        final StudioSkin.Colours own = this.look.colours();
        final float line = y + (STATUS_H - 8 * SMALL) / 2.0F;
        float right = x + width - STATUS_DX;
        if (this.loader.solution() != null) {
            pen.textTo(this.loader.solution().name(), right, line, own.onAccentDim(), SMALL);
            right -= pen.wide(this.loader.solution().name(), SMALL) + 10;
        }
        if (doc != null) {
            final String where = GameText.resolve(EditorTexts.LINE_AND_COLUMN.with(
                    doc.area().document().cursorLine() + 1, doc.area().document().cursorCol() + 1));
            pen.textTo(where, right, line, own.onAccent(), SMALL);
            right -= pen.wide(where, SMALL) + 10;
            /*
             * The zoom, the way the studio keeps it at the bottom of the editor: the size in percent
             * with a minus and a plus either side, so a bigger or smaller text is one click away.
             */
            final String percent = Math.round(this.editorScale * 100) + "%";
            this.zoomPlus = this.zoomKey(pen, "+", (int) right - ZOOM_W, y);
            final float percentX = right - ZOOM_W - 2 - pen.wide(percent, SMALL);
            pen.text(percent, percentX, line, own.onAccent(), SMALL);
            this.zoomMinus = this.zoomKey(pen, "-", (int) percentX - 2 - ZOOM_W, y);
            right = this.zoomMinus[0];
        } else {
            this.zoomMinus = null;
            this.zoomPlus = null;
        }
        return right;
    }

    /* One of the two keys of the zoom, lit under the pointer; answers where it stands. */
    private int[] zoomKey(final ShellPen pen, final String sign, final int x, final int y) {
        final int[] at = {x, y + 1, ZOOM_W, STATUS_H - 2};
        final boolean lit = inRect(at, this.mouseX, this.mouseY);
        final StudioSkin.Colours own = this.look.colours();
        if (lit) {
            pen.rect(at[0], at[1], at[2], at[3], own.onAccent());
        }
        pen.textMid(sign, x + ZOOM_W / 2.0F, y + (STATUS_H - 8 * SMALL) / 2.0F, lit ? own.accent() : own.onAccent(),
                SMALL);
        return at;
    }

    /* Where the status bar's zoom minus and plus were drawn, so a click on them is known for what it is. */
    private int[] zoomMinus;
    private int[] zoomPlus;

    private boolean clickZoomControl(final double mx, final double my) {
        if (inRect(this.zoomMinus, mx, my)) {
            zoomEditor(-1);
            return true;
        }
        if (inRect(this.zoomPlus, mx, my)) {
            zoomEditor(1);
            return true;
        }
        return false;
    }

    private static boolean inRect(final int[] rect, final double mx, final double my) {
        return rect != null && mx >= rect[0] && mx < rect[0] + rect[2] && my >= rect[1] && my < rect[1] + rect[3];
    }

    /* Input */

    /** Every popup the window can show, in the order they are drawn. */
    private List<Popup> popups() {
        return List.of(this.wizard.templates(), this.wizard.configure(), this.ask, this.properties.popup(),
                this.installer.popup(), this.options,
                this.askClose, this.askDelete);
    }

    private Popup openPopup() {
        for (final Popup popup : popups()) {
            if (popup.isOpen()) {
                return popup;
            }
        }
        return null;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup popup = openPopup();
        if (popup != null) {
            popup.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (this.palette.isOpen()) {
            this.palette.mouseClicked(mouseX, mouseY, button);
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
        final CodeWorkspace.Doc onCode = this.workspace.current();
        if (button == 1 && onCode != null && this.page == Page.SOLUTION && onCode.area().contains(mouseX, mouseY)) {
            this.editorContext.open(editorMenu(), (int) mouseX, (int) mouseY, window.x(), window.y(),
                    window.width(), window.height());
            return;
        }
        if (clickZoomControl(mouseX, mouseY)) {
            return;
        }
        // An open menu gets the click first: on one of its items, on another title, or outside to close.
        if (this.menuBar.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        this.typingInPhone = false;
        if (this.page == Page.SOLUTION && (isPhoneApp(this.loader.startupName())
                && this.phone.clickToolbar(mouseX, mouseY, button))) {
            return;
        }
        if (this.page == Page.SOLUTION && this.phone.clickPane(mouseX, mouseY, button)) {
            this.typingInPhone = true;
            this.typingInTerminal = false;
            return;
        }
        if (this.completions.mouseClicked(mouseX, mouseY, button)) {
            this.workspace.edited();
            return;
        }
        this.completions.close();
        for (final Link link : this.links) {
            if (this.page == Page.START && mouseX >= link.x() && mouseX < link.x() + link.width()
                    && mouseY >= link.y() && mouseY < link.y() + link.height()) {
                link.action().run();
                return;
            }
        }
        if (this.page == Page.SOLUTION) {
            // A click on a divider takes hold of it; the drag that follows moves it.
            if (Math.abs(mouseX - this.dividerX) <= GRIP && mouseY >= this.bodyTop && mouseY < this.bodyBottom) {
                this.holding = 1;
                return;
            }
            if (Math.abs(mouseY - this.dividerY) <= GRIP && mouseX < this.dividerX && this.dockTabs.visible()) {
                this.holding = 2;
                return;
            }
        }
        if (this.terminal.visible() && this.terminal.contains(mouseX, mouseY)) {
            this.typingInTerminal = true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && this.page == Page.SOLUTION && doc.area().contains(mouseX, mouseY)) {
            this.typingInTerminal = false;
            doc.area().mouseClicked(mouseX, mouseY, button);
            return;
        }
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.holding == 1) {
            this.sideW = (int) (this.dividerX + this.sideW - mouseX);
            return;
        }
        if (this.holding == 2) {
            this.dockH = (int) (this.dividerY + this.dockH - mouseY);
            return;
        }
        if (this.typingInPhone) {
            this.phone.emulator().move(mouseX, mouseY);
            return;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null && this.page == Page.SOLUTION && !modalActive()) {
            doc.area().mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.holding = 0;
        this.phone.emulator().up(mouseX, mouseY);
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc != null) {
            doc.area().mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return this.typingInTerminal && this.terminal.visible()
                && this.terminal.keyReleased(key, scanCode, modifiers);
    }

    /** A question it has up, its command palette, its terminal, or a document open on its Solution page. */
    @Override
    public boolean takesTyping() {
        final Popup popup = openPopup();
        if (popup != null) {
            return IDesktopApp.typingIn(popup);
        }
        return this.palette.isOpen() || this.typingInTerminal && this.terminal.visible()
                || this.typingInPhone && this.phone.emulator().typing()
                || this.page == Page.SOLUTION && this.workspace.current() != null;
    }

    @Override
    public boolean charTyped(final char c) {
        final Popup popup = openPopup();
        if (popup != null) {
            return popup.charTyped(c);
        }
        if (this.palette.isOpen()) {
            return this.palette.charTyped(c);
        }
        if (this.typingInTerminal && this.terminal.visible()) {
            return this.terminal.charTyped(c);
        }
        if (this.typingInPhone && this.phone.shows()) {
            return this.phone.emulator().type(c);
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null || this.page != Page.SOLUTION || !doc.area().charTyped(c)) {
            return false;
        }
        this.workspace.edited();
        if (this.completionsOn && (c == '.' || this.completions.isOpen())) {
            offerCompletions(doc);
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        final boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        final Popup popup = openPopup();
        if (popup != null) {
            return popup.keyPressed(key, scanCode, modifiers);
        }
        if (this.palette.isOpen()) {
            return this.palette.keyPressed(key, scanCode, modifiers);
        }
        if (this.editorContext.isOpen()) {
            return this.editorContext.keyPressed(key, scanCode, modifiers);
        }
        if (this.treeContext.isOpen()) {
            return this.treeContext.keyPressed(key, scanCode, modifiers);
        }
        if (this.menuBar.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (ctrl && shift && key == GLFW.GLFW_KEY_N) {
            this.wizard.open(false);
            return true;
        }
        if (ctrl && shift && key == GLFW.GLFW_KEY_B) {
            buildSolution();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_S) {
            this.workspace.save();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_F) {
            find();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_G) {
            goToLine();
            return true;
        }
        if (this.page == Page.SOLUTION
                && this.debugging.keyPressed(key, modifiers, this::startDebugging, this::startProgram)) {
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
            this.dockTabs.setSelected(DOCK_TERMINAL);
            this.typingInTerminal = true;
            return true;
        }
        if (this.typingInTerminal && this.terminal.visible()) {
            return this.terminal.keyPressed(key, scanCode, modifiers);
        }
        if (this.typingInPhone && this.phone.shows()) {
            return this.phone.emulator().key(key);
        }
        if (this.completions.keyPressed(key, scanCode, modifiers)) {
            this.workspace.edited();
            return true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null || this.page != Page.SOLUTION) {
            return false;
        }
        if (ctrl && key == GLFW.GLFW_KEY_SPACE && this.completionsOn) {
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

    private void offerCompletions(final CodeWorkspace.Doc doc) {
        final CodeArea area = doc.area();
        this.completions.offer(area, doc.path(), sourcesAround(doc),
                new int[] {area.x(), area.y(), area.width(), area.height()}, this.loader.projectVersionOf(doc.path()));
    }

    /**
     * The sources a completion list reads beside the open file: the rest of its folder, and the sources
     * of every library its project references, so a type a library declares is offered like the file's
     * own. A library folder nobody has read yet is asked for, and is there the next time the list opens.
     */
    private List<IProgrammingLanguage.SourceText> sourcesAround(final CodeWorkspace.Doc doc) {
        final List<IProgrammingLanguage.SourceText> out = new ArrayList<>(this.workspace.siblingsOf(doc));
        final String own = this.loader.projectOf(doc.path());
        if (own == null) {
            return out;
        }
        final Deque<String> order = new ArrayDeque<>();
        this.loader.collectOrder(own, order, new LinkedHashSet<>());
        for (final String each : order) {
            if (each.equals(own)) {
                continue;
            }
            this.workspace.ensureSurveyed(this.loader.projectDir(each));
            for (final String source : this.loader.projects().get(each).sources()) {
                final String text = this.workspace.textOf(join(this.loader.projectDir(each), source));
                if (text != null) {
                    out.add(new IProgrammingLanguage.SourceText(each + "/" + source, text));
                }
            }
        }
        return out;
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.palette.isOpen()) {
            return this.palette.mouseScrolled(0, 0, delta);
        }
        if (this.typingInPhone && this.phone.shows()) {
            this.phone.emulator().wheel(delta > 0);
            return true;
        }
        final Popup asked = openPopup();
        if (asked != null) {
            return asked.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        // The wheel turns what is under the mouse, a pane of the dock or the tree, and the code everywhere else.
        if (this.page == Page.SOLUTION && this.root.mouseScrolled(this.mouseX, this.mouseY, delta)) {
            return true;
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null || this.page != Page.SOLUTION) {
            return this.explorer.mouseScrolled(this.explorer.x(), this.explorer.y(), delta);
        }
        if (this.preview.mouseScrolled(this.mouseX, this.mouseY, delta)) {
            return true;
        }
        return doc.area().mouseScrolled(doc.area().x(), doc.area().y(), delta);
    }

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY) {
        if (this.page != Page.SOLUTION) {
            return;
        }
        // A row of the Error List shows the whole of what was said, which the column cannot always fit.
        if (this.errors.visible() && this.errors.contains(mouseX, mouseY)) {
            final int index = this.errors.rowAt(mouseX, mouseY);
            final List<ProblemReport.Row> rows = errorRows();
            if (index >= 0 && index < rows.size()) {
                final ProblemReport.Row row = rows.get(index);
                g.renderTooltip(font, Component.literal(GameText.resolve(VirtualStudioTexts.ERROR_TOOLTIP.with(
                        row.complaint().code(), row.complaint().message(), row.name(), row.complaint().line()))),
                        mouseX, mouseY);
                return;
            }
        }
        final CodeWorkspace.Doc doc = this.workspace.current();
        if (doc == null) {
            return;
        }
        final String message = doc.area().messageAt(mouseX, mouseY);
        if (!message.isEmpty()) {
            g.renderTooltip(font, Component.literal(message), mouseX, mouseY);
        }
    }

    /** The studio's colours, as the palette above names them. */
    private record Colours(int complaint, int succeeded, int failed, int warning, int barGround, int barEdge,
                           int barText) {
    }
}
