/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.client.term.ProgramGlasses;
import dev.jstech.computers.client.term.PromptCompletion;
import dev.jstech.computers.client.term.TermFace;
import dev.jstech.computers.client.term.TermPainter;
import dev.jstech.computers.client.term.TermPalette;
import dev.jstech.computers.client.term.TermSelector;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.gui.term.TermRow;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellRunPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.DosStartCommand;
import dev.jstech.computers.program.cli.tab.LineChoices;
import dev.jstech.computers.program.cli.tab.LineCompleter;
import dev.jstech.computers.program.cli.tab.LineQuotes;
import dev.jstech.computers.program.cli.tab.TypedLine;
import dev.jstech.computers.program.cli.tab.TypedWord;
import dev.jstech.core.client.gui.component.CommandLine;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A view of a computer's console: the scrollback above, the command line below, and the machine's own
 * shell behind both.
 *
 * <p>A computer has one console, not one per window. This is a window onto it, so the terminal window
 * and the terminal panel inside an editor are two of these and both see what the machine said. What
 * one of them types the other watches happen, which is what having a single console means.
 */
@PaletteHolder
public final class ShellView extends Panel implements ShellViews.IListener {

    /*
     * How far apart the rows are: the terminal font's own height, as at the full-screen terminal, so the box lines
     * and blocks of one row meet those of the next and a logo drawn in characters keeps its shape.
     */
    private static final int LINE_H = TermPainter.ROW;
    private static final int PAD = 3;
    private static final int MAX_SCROLLBACK = 256;
    /**
     * The console's own colours, {@code jsc:desktop/shell_view}: the scrolled tag, and the ground under the text on
     * each system's desktop.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/shell_view",
            new Colours(0xFF5A6678, 0xFF000000, 0xFF0A1A30, 0xFF000000, 0xFF0C0C0C, 0xFF1E1F23, 0xFF0C1420,
                    0xFF1A141E, 0xFF16202A));
    /** The command that opens a program's window from the prompt, a word of the prompt and not of any language. */
    private static final String RUN = "run";
    /* The words that open a window here, before the machine is asked anything. */
    private static final String START = "start";
    private static final String OPEN = "open";
    private static final Set<String> OPENERS = Set.of(RUN, START, OPEN);
    /* The word that names the window of a Command Prompt. */
    private static final String TITLE = "title";
    /* What stands between an editor's word and its file as another screen is told of them. */
    private static final char EDITOR_BREAK = '\n';

    private final IHostAddress host;
    /* The virtual machine whose console it is, empty for a terminal of the computer itself. */
    private final String guest;

    /**
     * The terminal of the machine this is a view of.
     *
     * <p>Two terminals on one desktop are two of the machine's: each keeps its own directory, its own glass and
     * what runs in front of it. The same window on two players' screens is one, and both see all of it.
     */
    private int session = ShellViews.newSession();
    /* What the terminal opens with, over everything printed since: the system it belongs to and where to start. */
    private final List<CliLine> greeting = new ArrayList<>();
    /* Whether the machine was asked for what is on the terminal, which it is when somebody first looks at it. */
    private boolean opened;
    /* Whether the machine has yet to say what was on it. */
    private boolean awaitingGlass;
    /* Whether its shell stands in Megashell from the start. */
    private boolean megashell;
    /*
     * The console's ground follows the system it runs on, and which system that is is a question only
     * this mod's skin answers; the toolkit's own context knows the shared look and not the form.
     */
    private OsSkin osSkin = OsSkin.fallback();
    /**
     * What is on the glass, wrapped to the columns the window has now.
     *
     * <p>The window is freely resized, and the glass wraps everything again when its width changes and at no
     * other time, so a console nobody types into costs nothing a frame.
     */
    private final TermBuffer scrollback = new TermBuffer(MAX_SCROLLBACK, TermBuffer.MONITOR_COLUMNS,
            GameText.LOADED);

    /**
     * How many columns this window's glass holds, as the last drawing of it worked out.
     *
     * <p>It goes to the machine with every line, because the machine lays its answer out in columns and has
     * no glass of its own to measure. Told nothing, it writes to a monitor's width and this window folds
     * every wide line in half.
     */
    private int columns = TermBuffer.MONITOR_COLUMNS;

    /** Draws the glass a cell at a time, which is what makes a terminal's columns line up. */
    private final TermPainter painter = new TermPainter();

    /** What is picked out on the glass with the pointer, the same as at a machine's own prompt. */
    private final TermSelector selector = new TermSelector();
    /** What the player typed here that the machine may still answer by giving the glass to a program. */
    private final HandOvers handOvers = new HandOvers();
    private final ListView<TermRow> output;
    private final Label scrolledTag;
    private final CommandLine console;
    /** Tab at this window's prompt. */
    private final PromptCompletion completion;

    /** Whether this view is a terminal window of its own rather than a panel inside another program. */
    private boolean ownWindow;
    /** A ground set by whoever is drawing this view, or zero to take the one its system's skin gives. */
    private int ownGround;
    /** How many lines up from the bottom the output is scrolled. */
    private int scrollOffset;
    /** The prompt, synced from the server after each command so it tracks the current directory. */
    private String prompt;
    /**
     * Whether a program has the terminal.
     *
     * <p>While it does there is no prompt and nothing can be typed: the keyboard belongs to the program,
     * which listens for one thing, the ask to stop.
     */
    private boolean busy;

    /**
     * Who has the keyboard when it is not the prompt or a program: a tool the machine is running in front.
     *
     * <p>A tool is not typed at unless it has stopped to ask. When it has, its question stands where the
     * prompt would and the answer goes to it; asked unseen, what is typed is never drawn.
     */
    private TerminalKeyboard keyboard = TerminalKeyboard.PROMPT;

    /**
     * Whether the tool in front has printed a line on this glass yet.
     *
     * <p>A bar redraws the line it is on. A window opened half way through a fetch has no such line, so the
     * first thing it is sent goes under what is there rather than over it.
     */
    private boolean toolSpoke;

    /** Whether the line run last printed anything in the error colour, which is how a failed command shows. */
    private boolean failedLastRun;

    /** Whether a line has gone to the machine that it has not answered yet. */
    private boolean unanswered;

    /** What the player had this terminal called, or nothing; and the line last typed at its prompt. */
    private String named = "";
    private String running = "";

    /**
     * A view of the console of the computer at {@code host}.
     *
     * @param posix  whether the machine speaks bash rather than the DOS prompt
     * @param banner whether to greet the player, which the terminal window does and a panel inside
     *               another program does not
     */
    public ShellView(final IHostAddress host, final boolean posix, final String systemName) {
        this(host, posix, systemName, GameText.resolve(ShellViewTexts.START_HINT.with("HELP")));
    }

    /**
     * A view of the console of the computer at {@code host}.
     *
     * @param posix     whether the machine speaks bash rather than the DOS prompt
     * @param startHint the one line this family uses to say where to start, which is its own words and
     *                  not every family's: one says HELP and another says showcommands
     */
    public ShellView(final IHostAddress host, final boolean posix, final String systemName,
                     final String startHint) {
        this(host, posix, systemName, startHint, "");
    }

    private ShellView(final IHostAddress host, final boolean posix, final String systemName,
                      final String startHint, final String guest) {
        this.host = host;
        this.guest = guest;
        if (posix) {
            /*
             * A real Linux terminal opens on a bare prompt; the empty round trip below replaces this
             * placeholder with the server's user@host one.
             */
            this.prompt = "$";
        } else {
            this.prompt = "C:\\>";
            /*
             * A shell of this family opens by saying which system it belongs to, the way one does. The system is
             * the Midsoft house's, not the board maker's and certainly not the mod's, which is what this used to
             * print. A shell that cannot tell which system it is on says nothing at all.
             */
            if (systemName != null && !systemName.isEmpty()) {
                // The editions whose prompt opened on their build say the line and the build, as theirs did.
                final String build = Branding.systemBuild(systemName);
                this.greeting.add(new CliLine(build.isEmpty() ? systemName
                        : GameText.resolve(ShellViewTexts.VERSION_BANNER.with(Branding.systemLine(systemName), build)),
                        CliStyle.ACCENT));
                this.greeting.add(new CliLine(Branding.systemCopyright(systemName, era()), CliStyle.DIM));
            }
            /*
             * The way this family told a player where to start, in its own words. A line nobody ever printed
             * would teach the same thing and sound like nothing; this one does both. Outside the name, since
             * a machine that cannot say what it is still knows where a player should start.
             */
            if (startHint != null && !startHint.isEmpty()) {
                this.greeting.add(new CliLine(startHint, CliStyle.DIM));
            }
        }
        this.greeting.forEach(this.scrollback::push);
        this.output = add(new ListView<TermRow>(this.scrollback::rows, LINE_H, this::renderLine));
        this.scrolledTag = add(new Label(() -> this.scrollOffset > 0
                ? GameText.resolve(ShellViewTexts.SCROLLED.with(this.scrollOffset)) : "")
                .setColor(PALETTE.get().tag()).setAlign(Label.Align.RIGHT));
        /*
         * No prompt is drawn while a program is running, because on a real terminal there is none: the
         * program has the screen until it returns.
         */
        this.console = add(new CommandLine(DesktopShellRunPayload.MAX_LEN - 1, this::submit)
                .setPrompt(this::promptNow)
                .setUnseen(() -> this.keyboard.asking() && this.keyboard.unseen())
                .setTakesNothing(() -> this.keyboard.asking())
                .setCellFont(TermFace.SMALL.font()));
        this.completion = new PromptCompletion(host, this.session, DesktopShellRunPayload.MAX_LEN - 1,
                () -> new TypedLine(this.console.input(), this.console.caret()),
                line -> this.console.put(line.text(), line.caret()),
                typed -> this.guest.isEmpty() ? this.windowsFor(typed) : null).atGuest(guest);
        focus(this.console);
        ShellViews.register(this);
    }

    /**
     * The console of the virtual machine {@code guest} that the computer at {@code host} runs: every line typed is
     * the guest's, and what the computer's own terminals print is not shown.
     */
    public static ShellView ofGuest(final IHostAddress host, final String guest, final boolean posix) {
        return new ShellView(host, posix, "", "", guest);
    }

    /**
     * Has this be the view of the machine's terminal {@code terminal}: its own prompt, or the one the same window
     * shows on another player's screen, or showed before the desktop was left. All that is on it comes from the
     * machine.
     */
    public ShellView attach(final int terminal) {
        if (terminal != this.session) {
            this.session = terminal;
            this.completion.atTerminal(terminal);
            this.reopen();
        }
        return this;
    }

    /** Shows what is on the terminal by now, asked of the machine again as the view is next looked at. */
    public void reopen() {
        this.opened = false;
        this.scrollback.clear();
        this.greeting.forEach(this.scrollback::push);
        this.keyboard = TerminalKeyboard.PROMPT;
        this.busy = false;
        this.toolSpoke = false;
        this.unanswered = false;
    }

    /**
     * Shows {@code lines} and the prompt {@code standing} as what is on the terminal, for a view on a monitor's face in
     * the world, which asks the machine for nothing. {@code wiped} says nothing of the greeting is left above them.
     */
    void mirror(final boolean wiped, final List<WireLine> lines, final String standing) {
        // Asked of the machine again once somebody sits down at it.
        this.opened = false;
        this.scrollback.clear();
        if (!wiped) {
            this.greeting.forEach(this.scrollback::push);
        }
        lines.forEach(line -> this.scrollback.push(line.toLine()));
        this.prompt = standing;
    }

    /** How wide a view has to be to hold that many columns. */
    public static int widthFor(final int columns) {
        return columns * TermPainter.CELL + PAD * 2 + 2;
    }

    /** How tall a view has to be to show that many rows of scrollback above the line being typed. */
    public static int heightFor(final int rows) {
        return rows * LINE_H + PAD + LINE_H + 2;
    }

    /** The shell session this window is on the machine. */
    @Override
    public int session() {
        return this.session;
    }

    @Override
    public IHostAddress host() {
        return this.host;
    }

    /** Asks the program in front to stop, the way Ctrl+C at the terminal does. */
    public void interrupt() {
        if (this.busy) {
            this.send(DesktopShellPayloads.INTERRUPT);
        }
    }

    /** A guest's console shows the guest's own lines, and none of the computer's that runs it. */
    @Override
    public boolean hearsMachine() {
        return this.guest.isEmpty();
    }

    /** Stops the machine's console being drawn into a view nobody is looking at. */
    public void release() {
        ShellViews.forget(this);
        CodeFileReplies.forget(this.opening);
        if (this.editor != null) {
            this.editor.discard();
            this.editor = null;
        }
    }

    /**
     * The editor that has taken this terminal, or null when the prompt has it.
     *
     * <p>A terminal editor is not a window: it is handed the glass the terminal was using, which is the
     * whole reason a machine with no desktop can still be programmed.
     */
    private TtyEditor editor;

    /** Whoever is waiting for the file an editor was asked to open. */
    private final CodeFileReplies.IReader opening = new CodeFileReplies.IReader() {
        @Override
        public void onContent(final String path, final String content, final boolean exists) {
            if (ShellView.this.editor != null) {
                // One program at a time has the glass: the one it had lets go of all it keeps open.
                ShellView.this.editor.discard();
            }
            ShellView.this.editor = new TtyEditor(path, content,
                    ShellView.this.flavour, ShellView.this.terminalHost);
            ShellView.this.editor.opened(exists);
        }
    };

    /** How the editor being opened reads a keyboard, set just before the file is asked for. */
    private TtyEditor.IKeys flavour;
    /* The word the editor that has the terminal goes by, which is how it is opened on another player's screen. */
    private String editorVerb = "";

    /** What an editor running here can ask the terminal to do for it. */
    private final TtyEditor.IHost terminalHost = new TtyEditorWire(this::machine, this::editorDone);

    private IHostAddress machine() {
        return this.host;
    }

    private void editorDone(final List<CliLine> leaving) {
        this.editor = null;
        leaving.forEach(this.scrollback::push);
        /*
         * The prompt comes back where it was, so the machine is asked for it rather than guessed:
         * a program may have left the terminal somewhere else while the editor had it. It is this window's prompt
         * that is asked for, since every window stands in a folder of its own.
         */
        this.send("");
    }

    /** Hands the terminal to an editor on {@code path}, which the machine is asked for. */
    public void openEditor(final String path, final TtyEditor.IKeys keys) {
        this.flavour = keys;
        CodeFileReplies.expectContent(this.opening, path);
        PacketDistributor.sendToServer(
                new RequestFileContentPayload(this.host, path));
    }

    /** Whether an editor has this terminal. */
    public boolean editing() {
        return this.editor != null;
    }

    /** Whether Tab has changed the line being typed and may go on changing it, so Escape takes it back first. */
    public boolean completing() {
        return this.editor == null && !this.busy && this.completion.going();
    }

    /** What is on the command line now, typed or put there by Tab or the arrow keys. */
    public String typed() {
        return this.console.input();
    }

    /** What is shown under the command line while Tab goes round what may stand there, one row after another. */
    public List<String> choicesShown() {
        return this.choices().stream().map(TermRow::text).toList();
    }

    /** The prompt as it stands, which says where the terminal is. */
    public String prompt() {
        return this.prompt == null ? "" : this.prompt;
    }

    /** The text the editor holding this terminal has, or empty when none has it. */
    public String editorText() {
        return this.editor == null ? "" : this.editor.document().text();
    }

    /** What the editor's second buffer shows, one line after another, or empty when there is none. */
    public String editorLowerText() {
        return this.editor == null ? "" : this.editor.lowerText();
    }

    /** The screen of cells the program holding this terminal last drew, or null when none is drawing one. */
    @Nullable
    public TextScreen editorScreen() {
        return this.editor == null ? null : this.editor.lastScreen();
    }

    /** Told each time a command finishes and the prompt is back, so a window can run lines in turn. */
    private Runnable onIdle;
    /** Told when the shell in it is left, so the window that is only that goes too. */
    private Runnable onLeft;

    public ShellView setOnIdle(final Runnable action) {
        this.onIdle = action;
        return this;
    }

    public ShellView setOnLeft(final Runnable action) {
        this.onLeft = action;
        return this;
    }

    /**
     * Everything the console has printed here, as one piece of text, in the words the player reads it in. A line
     * that came from the machine carries its sentences as keys, and their English stays with the machine, so this
     * side can only read them in the language it has loaded.
     */
    public String scrollbackText() {
        final StringBuilder text = new StringBuilder();
        for (final CliLine line : this.scrollback.lines()) {
            text.append(line.text(GameText.LOADED)).append('\n');
        }
        return text.toString();
    }

    /** The system this view is running under, which decides the console's ground. */
    public ShellView setSkin(final OsSkin value) {
        this.osSkin = value == null ? OsSkin.fallback() : value;
        return this;
    }

    /** Whether a program currently has the terminal. */
    public boolean busy() {
        return this.busy;
    }

    /**
     * Whether a line given to {@link #run} now is the next thing the machine does: no program has the terminal, and
     * the line before has been answered. A window that queues lines asks this, since a build at the prompt takes its
     * time and what follows it is of no use before.
     */
    public boolean free() {
        return !this.busy && !this.unanswered;
    }

    /**
     * Whether the line most recently given to {@link #run} printed an error. The console reports no exit status,
     * so a window that chains a line behind another reads the error colour to know the first one failed.
     */
    public boolean failedLastRun() {
        return this.failedLastRun;
    }

    /** Puts a line in this view's scrollback without asking the machine anything. */
    public void say(final String text, final CliStyle style) {
        push(text, style);
    }

    /** Runs a line as though the player had typed it. */
    public void run(final String line) {
        this.failedLastRun = false;
        submit(line);
    }

    /** Takes what the machine's console said. */
    @Override
    public void accept(final DesktopShellOutputPayload payload) {
        if (payload.clear()) {
            this.scrollback.clear();
        }
        // A bar growing on one line: what was printed last is drawn over rather than followed.
        boolean over = payload.replaceLast();
        for (final WireLine line : payload.lines()) {
            if (over || (line.over() && this.toolSpoke)) {
                this.scrollback.replace(line.fromLast(), line.toLine());
                over = false;
            } else {
                this.scrollback.push(line.toLine());
            }
            this.toolSpoke = this.toolSpoke || payload.keyboard().busy();
            if (!payload.informational() && line.style() == CliStyle.ERROR.id()) {
                this.failedLastRun = true;
            }
        }
        // Lines the machine printed on its own say nothing about who has the prompt.
        if (payload.informational()) {
            return;
        }
        // The first word is what was on the terminal, and answers no line typed since it was asked for.
        this.unanswered &= this.awaitingGlass;
        this.awaitingGlass = false;
        // An empty prompt means "unchanged"; otherwise track the new current directory.
        if (!payload.prompt().isEmpty()) {
            this.prompt = payload.prompt();
        }
        this.keyboard = payload.keyboard();
        if (!this.keyboard.busy()) {
            this.toolSpoke = false;
        }
        this.busy = payload.busy() || this.keyboard.busy();
        if (!this.busy && !this.unanswered && this.onIdle != null) {
            // A command finished: whoever queued the next line behind it may send it now.
            this.onIdle.run();
        }
        /*
         * The machine decided a command gives the terminal away, having checked that the editor is
         * installed. A terminal that has never heard of the one it named carries on with its prompt.
         */
        if (payload.handsOver() && CliShell.HandOver.CLOSE.equals(payload.editor())) {
            // A terminal of its own goes with its shell; a panel inside another program stays, on a new one.
            if (this.handOvers.take() && this.onLeft != null) {
                this.onLeft.run();
            }
        } else if (payload.handsOver() && CliShell.HandOver.WINDOW.equals(payload.editor())
                && this.handOvers.take()) {
            // A program the prompt opens by name (taskmgr, diskmgmt.msc) opens in its window on this desktop; what
            // it opens on comes after a slash (hpvmconsole's guest), handed to the window before it opens.
            final String path = payload.editorPath();
            final int slash = path.indexOf('/');
            if (slash > 0) {
                ProgramArguments.give(path.substring(0, slash), path.substring(slash + 1));
            }
            ActiveDesktop.openProgramById(slash > 0 ? path.substring(0, slash) : path);
        } else if (payload.handsOver() && DosStartCommand.OPEN.equals(payload.editor()) && this.handOvers.take()) {
            // A file started from the prompt opens in the program of its kind, which this desktop knows.
            DesktopScreen.requestOpenFile(payload.editorPath());
        } else if (payload.handsOver() && DosStartCommand.FOLDER.equals(payload.editor()) && this.handOvers.take()) {
            DesktopScreen.requestOpenFiles(payload.editorPath());
        } else if (payload.handsOver()) {
            final TtyEditor.IKeys flavourAsked = this.handOvers.take(payload.editor());
            if (flavourAsked != null) {
                this.editorVerb = payload.editor();
                openEditor(payload.editorPath(), flavourAsked);
            }
        }
    }

    /**
     * Opens the desktop's file at {@code path} in the terminal's editor of that verb, as Open with does; false, and
     * nothing opened, for a verb no editor has and while the glass is somebody else's.
     */
    boolean openIn(final String verb, final String path) {
        final TtyEditor.IKeys keys = TtyEditors.flavourOf(verb);
        if (keys == null || this.busy || this.editor != null) {
            return false;
        }
        this.open();
        this.editorVerb = verb;
        this.openEditor(path, keys);
        return true;
    }

    /** A line of one colour, which is what this view writes on its own account. */
    private void push(final String text, final CliStyle style) {
        this.scrollback.push(new CliLine(text, style));
    }

    private void push(final Text text, final CliStyle style) {
        this.scrollback.push(new CliLine(text, style));
    }

    /**
     * Says that this view is a terminal window of its own and not a panel inside another program, so it wears
     * the ground the desktop's own terminal had. Only CDE's differs: its terminal window was paper, written on
     * in dark inks, where a panel inside an editor stays the dark glass the editor is built around.
     */
    public ShellView asOwnWindow() {
        this.ownWindow = true;
        return this;
    }

    /** Says that this view is a Megashell window: its session stands in Megashell from the start, and it greets. */
    public ShellView asMegashell() {
        this.megashell = true;
        return this;
    }

    /** What is on the command line for whoever else has the window: nothing while what is typed is not for showing. */
    String shownTyping() {
        return this.keyboard.asking() && this.keyboard.unseen() ? "" : this.console.input();
    }

    /** Puts what somebody else is typing in the same window on the command line. */
    void showTyping(final String typed) {
        if (this.console.shownState() != null) {
            this.console.showState(typed);
        }
    }

    /** The verb of the editor that has the terminal, the line it was opened by and its file, or nothing. */
    String shownEditor() {
        return this.editor == null ? "" : this.editorVerb + EDITOR_BREAK + this.editor.path();
    }

    /** Has the editor {@code told} names take the terminal, as it did on the screen of whoever typed its verb. */
    void showEditor(final String told) {
        final int at = told.indexOf(EDITOR_BREAK);
        if (at <= 0) {
            if (this.editor != null) {
                this.editor.discard();
                this.editor = null;
            }
            return;
        }
        final TtyEditor.IKeys keys = TtyEditors.flavourOf(told.substring(0, at));
        if (keys != null) {
            this.editorVerb = told.substring(0, at);
            if (this.editor != null) {
                this.editor.discard();
            }
            // Its text follows by itself, saved or not, so nothing is asked of the disk.
            this.editor = new TtyEditor(told.substring(at + 1), "", keys, this.terminalHost);
            this.editor.opened(true);
        }
    }

    /** Puts what somebody else writes in the editor both have in front of them in this one. */
    void showEditorText(final String text) {
        if (this.editor != null && !this.editor.document().text().equals(text)) {
            this.editor.document().follow(text);
        }
    }

    /**
     * A ground of its own, for a view drawn somewhere that is not a desktop.
     *
     * <p>The operating space a network machine draws is the whole screen, painted in the hardware era's
     * own skin, so its prompt takes that ground rather than one of the desktop forms': a console in pure
     * black inside a green phosphor screen reads as a hole cut in the glass.
     */
    public ShellView setGround(final int argb) {
        this.ownGround = argb;
        return this;
    }

    /** The ground this view is drawn on. */
    private int ground() {
        if (this.ownGround != 0) {
            return this.ownGround;
        }
        // CDE's terminal window and Quince's Terminal were paper, written on in black.
        return this.ownWindow && (this.osSkin.form() == OsSkin.Form.MOTIF || this.osSkin.quince())
                ? TermPalette.PAPER.get().ground()
                : groundOf(this.osSkin);
    }

    /** The console ground, kept dark like a real terminal, tinted to the system it runs on. */
    public static int groundOf(final OsSkin skin) {
        final Colours c = PALETTE.get();
        return switch (skin.form()) {
            case BEVEL -> c.bevelGround();
            case LUNA -> c.lunaGround();
            // Frames 7's console went back to plain black, and 10's to the near black it kept after.
            case AERO -> c.aeroGround();
            case METRO -> c.metroGround();
            case FLAT -> c.flatGround();
            /*
             * The period Unix terminals were not pure black: xterm-era consoles carried a slight cast
             * from the desktop they ran on.
             */
            case KDE2, OXYGEN -> c.kdeGround();
            case GNOME1, CLEARLOOKS -> c.gnomeGround();
            // A slate with the cast of CDE's own backdrop, for a panel inside another program; cmdtool's the same.
            case MOTIF, OPEN_LOOK, CTWM -> c.motifGround();
            // Quince's classic faces have no prompt of their own; a panel inside a program there is the flat one's.
            case ONE_BIT, PLATINUM, PULP -> c.flatGround();
        };
    }

    /**
     * The view says all there is to say of itself in one word: the terminal it is of, how far back it is scrolled and
     * what is being typed. What is printed on it comes from the machine.
     */
    @Override
    public String shownState() {
        return this.session + " " + this.scrollOffset + " " + this.shownTyping();
    }

    @Override
    public void showState(final String told) {
        final String[] parts = told.split(" ", 3);
        if (parts.length == 3) {
            try {
                this.attach(Integer.parseInt(parts[0]));
                this.scrollOffset = Math.max(0, Integer.parseInt(parts[1]));
            } catch (final NumberFormatException unreadable) {
                // Nothing a view wrote: it stays as it is.
                return;
            }
            this.showTyping(parts[2]);
        }
    }

    @Override
    public boolean speaksForItsOwn() {
        return true;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        // Asked for as it is first looked at, and not by a monitor's face, which is told of it with its picture.
        if (!OffscreenDesktop.drawingFace()) {
            this.open();
        }
        final int ground = ground();
        if (this.editor != null) {
            // The editor has the glass: no scrollback, no prompt, exactly as at a real terminal.
            this.editor.render(g, ctx.font(), x(), y(), width(), height(),
                    InkPalette.forGround(!TermPalette.lightGround(ground)).get());
            return;
        }
        final ProgramGlasses glass = ProgramGlasses.at(this.session);
        if (glass != null) {
            // The program in front draws on the glass by itself, until it ends.
            glass.render(g, ctx.font(), x(), y(), width(), height());
            return;
        }
        g.fill(x(), y(), right(), bottom(), ground);
        // Lines wrap to the columns the view has now, so nothing leaks past the frame however it is resized.
        this.columns = TermPainter.columnsIn(Math.max(40, width() - PAD * 2 - 2), 1.0f);
        this.scrollback.setColumns(this.columns);
        final List<TermRow> all = this.scrollback.rows();
        // What Tab goes round stands under the line being typed, which makes room for it.
        final List<TermRow> choices = this.choices();
        final int inputY = bottom() - LINE_H * (1 + choices.size());
        final int visible = Math.max(1, rowsAbove() - choices.size());
        final int maxScroll = Math.max(0, all.size() - visible);
        this.scrollOffset = Math.min(this.scrollOffset, maxScroll);
        // The output is anchored to its bottom: the scroll offset counts lines up from the newest.
        this.output.setBounds(x() + PAD, y() + PAD, width() - PAD * 2, visible * LINE_H);
        this.output.setScroll(maxScroll - this.scrollOffset);
        this.scrolledTag.setBounds(x() + PAD, inputY, width() - PAD * 2 - 1, 8);
        this.console.setBounds(x(), inputY - 2, width(), LINE_H + 2);
        // What is typed is written in the ink the echoed command will have, whichever kind of ground this is.
        this.console.setStyle(ground, TermPalette.inksFor(ground).applyAsInt(CliStyle.PROMPT));
        super.render(g, ctx);
        for (int i = 0; i < choices.size(); i++) {
            final int rowY = inputY + LINE_H * (i + 1);
            TermPainter.grounds(g, List.of(choices.get(i)), x() + PAD, rowY, LINE_H, ground, TermPainter.CELL);
            this.painter.drawRow(g, ctx.font(), choices.get(i), x() + PAD, rowY, LINE_H,
                    TermPalette.inksFor(ground), ground);
        }
    }

    /* How many rows of output fit above the line being typed when nothing stands under it. */
    private int rowsAbove() {
        return (height() - PAD - LINE_H - 2) / LINE_H;
    }

    /* The rows under the line being typed, which never take the last one the output has. */
    private List<TermRow> choices() {
        return this.busy ? List.of()
                : this.completion.rows(this.columns, Math.min(PromptCompletion.MOST_ROWS, rowsAbove() - 1));
    }

    /*
     * What may follow a word that opens a window here: the windows this desktop can open, which only it knows. Null
     * for every other line, which is the machine's to finish.
     */
    @Nullable
    private LineChoices windowsFor(final TypedLine line) {
        if (!line.follows(OPENERS)) {
            return null;
        }
        final TypedWord word = TypedWord.at(line.text(), 0, line.caret());
        return word.piped() || word.file() || word.before().size() > 1 ? LineChoices.NONE
                : LineCompleter.among(DesktopScreen.openableLabels(), word, !this.osSkin.frames());
    }

    private void renderLine(final GuiGraphics g, final UiContext ctx, final TermRow row, final int index,
                            final int x, final int y, final int w, final int h,
                            final boolean hovered, final boolean selected) {
        final int ground = ground();
        TermPainter.grounds(g, List.of(row), x, y, LINE_H, ground, TermPainter.CELL);
        TermPainter.highlight(g, List.of(row), x, y, LINE_H, index, this.selector.selection(),
                TermPalette.selectionOn(ground), TermPainter.CELL);
        this.painter.drawRow(g, ctx.font(), row, x, y, LINE_H, TermPalette.inksFor(ground), ground);
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        // A program holding the glass is handed the cell, as a terminal hands one to a program with the mouse.
        if (this.editor != null && button == 0) {
            return this.editor.clicked((int) ((my - y() - PAD) / LINE_H),
                    TermPainter.columnAt(mx - x() - PAD, 1.0f));
        }
        super.mouseClicked(mx, my, button);
        final int row = this.output.rowAt(mx, my);
        if (button == 0 && row >= 0) {
            this.selector.pressed(this.scrollback.rows(), row, columnUnder(mx));
        } else if (button == 0) {
            this.selector.clear();
        }
        // Typing always goes to the command line: a click on the output must not take the keyboard away.
        focus(this.console);
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        final int row = this.output.rowAt(mx, my);
        if (button == 0 && row >= 0) {
            this.selector.draggedTo(row, columnUnder(mx));
            return true;
        }
        return super.mouseDragged(mx, my, button);
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        this.selector.released();
        return super.mouseReleased(mx, my, button);
    }

    /** Which cell across a row the pointer is over, counted from the left of the output. */
    private int columnUnder(final double mx) {
        return TermPainter.columnAt(mx - this.output.x(), 1.0f);
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.editor != null) {
            return this.editor.charTyped(c);
        }
        // A program that reads the keyboard by itself has every letter as it is typed.
        if (this.keyboard.raw()) {
            this.send(DesktopShellPayloads.keyLine(c));
            return true;
        }
        // A tool that asked for a key gets the one pressed at once, and nothing typed shows after its question.
        if (this.keyboard.asksForAKey()) {
            this.handOvers.typed(String.valueOf(c));
            this.send(String.valueOf(c));
            return true;
        }
        // While a program has the terminal, what is typed is the program's to read when it asks.
        return super.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.editor != null) {
            /*
             * Every key is the editor's, and one it has no use for goes nowhere. On a desktop that matters for
             * Escape, which would otherwise close the desktop under an editor holding text nobody has written:
             * a window is left with the mouse, so there is always another way out of this one.
             */
            this.editor.keyPressed(key, modifiers);
            return true;
        }
        /*
         * A tool that asked for one key has it from what is typed: Enter and Backspace edit or send no line under its
         * question, so they go nowhere, as the Command Prompt's do. Ctrl+C below still stops it.
         */
        if (this.keyboard.asksForAKey() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER
                || key == GLFW.GLFW_KEY_BACKSPACE)) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_C && ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 || Screen.hasControlDown())
                && this.selector.copy(this.scrollback.rows())) {
            // Something is picked out, so this is a copy; with nothing picked out it is the interrupt below.
            return true;
        }
        if (this.busy && key == GLFW.GLFW_KEY_C && ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0
                || Screen.hasControlDown())) {
            interrupt();
            return true;
        }
        if (this.keyboard.raw()) {
            final int code = ProgramGlasses.codeOf(key);
            if (code >= 0) {
                this.send(DesktopShellPayloads.keyLine(code));
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_L && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            if (!this.busy) {
                this.scrollOffset = 0;
                this.send(DesktopShellPayloads.CLEAR);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_UP || key == GLFW.GLFW_KEY_PAGE_DOWN) {
            // A page of what was said, less the line that carries the eye from one to the next.
            final int page = Math.max(1, rowsAbove() - 1);
            this.scrollOffset = Math.max(0, this.scrollOffset + (key == GLFW.GLFW_KEY_PAGE_UP ? page : -page));
            return true;
        }
        if (key == GLFW.GLFW_KEY_TAB) {
            // With something in front of the prompt there is no line of the shell's to finish.
            if (!this.busy) {
                this.completion.tab((modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && completing()) {
            this.completion.undo();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    /** Hands the program that has the glass, when one does, the files the player let go over the game. */
    void filesDropped(final List<Path> files) {
        if (this.editor != null) {
            this.editor.filesDropped(files);
        }
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (this.editor != null) {
            return this.editor.scrolled(delta);
        }
        this.scrollOffset = Math.max(0, this.scrollOffset + (delta > 0 ? 1 : -1));
        return true;
    }

    /** Whether the program in front reads the keyboard by itself, every key of it. */
    public boolean keyByKey() {
        return this.keyboard.raw();
    }

    /** What stands in front of what is typed right now, as the line being typed shows it. */
    public String promptShown() {
        return this.promptNow();
    }

    /** What stands in front of what is typed: the prompt, a tool's question, or nothing while something runs. */
    private String promptNow() {
        if (this.keyboard.asking()) {
            // In the player's language: a keyed line off the wire knows no English of its own.
            return this.keyboard.standing().toLine().text(GameText.LOADED).stripTrailing();
        }
        return this.busy ? "" : this.prompt;
    }

    private void submit(final String line) {
        this.open();
        this.scrollOffset = 0;
        this.handOvers.typed(line);
        if (this.keyboard.busy()) {
            /*
             * A tool, or a program, is in front. It is typed at only when it has asked, and what is typed is not
             * echoed here: the machine prints the question with its answer for every window looking at it, and
             * prints the question alone when the answer was not for showing.
             */
            if (this.keyboard.asking()) {
                this.send(line.isEmpty() ? TerminalTools.ENTER : line);
            }
            return;
        }
        if (this.busy) {
            /*
             * A line typed ahead for the program in front, before it has asked: it goes to the machine for the
             * program to read, which echoes it into the program's console for every window looking at it. None
             * of the terminal's own words mean anything here.
             */
            this.send(line.isEmpty() ? TerminalTools.ENTER : line);
            return;
        }
        push(this.prompt + " " + line, CliStyle.PROMPT);
        final String[] parts = line.split("\\s+", 2);
        final String verb = parts[0].toLowerCase(Locale.ROOT);
        // "run/start/open <program>" launches a desktop window client-side (the server shell has no windows).
        if (this.guest.isEmpty() && OPENERS.contains(verb)
                && this.handleRun(verb, parts.length > 1 ? LineQuotes.bare(parts[1].trim()) : "")) {
            return;
        }
        if (this.osSkin.frames() && !this.megashell && TITLE.equals(verb)) {
            this.named = parts.length > 1 ? parts[1].strip() : "";
        }
        this.running = line.strip();
        this.unanswered = true;
        this.send(line);
    }

    /** What the player had this terminal called with {@code title}, or nothing when they never did. */
    public String named() {
        return this.named;
    }

    /** What the player had this terminal called, as a window put back or another player's has it. */
    public void showNamed(final String shown) {
        this.named = shown;
    }

    /** The line whose program is in front of this terminal now, or nothing at a prompt. */
    public String running() {
        return this.busy ? this.running : "";
    }

    /* Asks the machine for the prompt and for what is on the terminal already, once. */
    private void open() {
        if (!this.opened) {
            this.opened = true;
            this.awaitingGlass = true;
            this.send(this.megashell ? DesktopShellPayloads.MEGASHELL_WINDOW : DesktopShellPayloads.WINDOW_OPENED);
        }
    }

    /* A line, or a word of the terminal's own, on its way to the machine, or to its guest whose console this is. */
    private void send(final String line) {
        PacketDistributor.sendToServer(new DesktopShellRunPayload(this.host, line, this.session, this.columns,
                this.guest));
    }

    /**
     * Opens an installed program's window by name, or lists what can be opened. Says whether that is all the line
     * asked: a word of the machine's own prompt too, as "run count.iql" and "start copy a b" are, goes on to it when
     * no program here goes by the name.
     */
    private boolean handleRun(final String verb, final String name) {
        if (START.equals(verb) && name.isEmpty() && this.osSkin.frames()) {
            // START alone opens another prompt, which is the machine's to answer.
            return false;
        }
        if (name.isEmpty()) {
            push(ShellViewTexts.PROGRAMS.with(String.join(", ", DesktopScreen.openableLabels())), CliStyle.PLAIN);
            push(ShellViewTexts.RUN_USAGE.with(RUN), CliStyle.DIM);
            return true;
        }
        final String label = DesktopScreen.openNamed(name);
        if (!label.isEmpty()) {
            push(ShellViewTexts.OPENING.with(label), CliStyle.OK);
            return true;
        }
        /*
         * RUN takes a file at the prompt itself, START a command, and a Unix's open a file or a folder: the machine
         * says when it knows none of them.
         */
        if (RUN.equals(verb) && name.indexOf('.') > 0 || START.equals(verb)
                || OPEN.equals(verb) && !this.osSkin.frames()) {
            return false;
        }
        push(ShellViewTexts.NO_SUCH_PROGRAM.with(name, RUN), CliStyle.ERROR);
        return true;
    }

    /**
     * The host computer's generation, for the year under the system's name.
     *
     * <p>Read off the machine on the client, the way the other screens here do it, and the middle generation when
     * the computer is not loaded, which only decides a year for a system nobody has heard of.
     */
    private Era era() {
        if (ClientHosts.at(this.host) instanceof AbstractComputerBlockEntity computer
                && computer.displayEra() != null) {
            return computer.displayEra();
        }
        return HardwareEra.STANDARD;
    }

    /** The scrolled tag, and the console's ground on the grey, blue, flat, KDE, GNOME and CDE desktops. */
    private record Colours(int tag, int bevelGround, int lunaGround, int aeroGround, int metroGround, int flatGround,
                           int kdeGround, int gnomeGround, int motifGround) {
    }
}
