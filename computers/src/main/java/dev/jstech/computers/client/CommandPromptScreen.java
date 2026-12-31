/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.gui.layout.CommandPromptLayout;
import dev.jstech.computers.client.monitor.PanelWidths;
import dev.jstech.computers.client.os.CodeFileReplies;
import dev.jstech.computers.client.os.HandOvers;
import dev.jstech.computers.client.os.ParkedEditors;
import dev.jstech.computers.client.os.SigmaTextWindows;
import dev.jstech.computers.client.os.TtyEditor;
import dev.jstech.computers.client.os.TtyEditorWire;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.ConsoleInitPayload;
import dev.jstech.computers.operation.payload.RequestConsoleInitPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.RunCommandPayload;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.computers.client.term.ProgramGlasses;
import dev.jstech.computers.client.term.PromptCompletion;
import dev.jstech.computers.client.term.TermFace;
import dev.jstech.computers.client.term.TermPainter;
import dev.jstech.computers.client.term.TermPalette;
import dev.jstech.computers.client.term.TermSelector;
import dev.jstech.computers.client.term.TextScreenPainter;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.gui.term.TermInput;
import dev.jstech.computers.gui.term.TermRow;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.os.ConsoleIdentity;
import dev.jstech.computers.os.OsMotions;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.client.recipeview.RecipeViewers;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.ConsoleGreeting;
import dev.jstech.computers.program.cli.tab.LineChoices;
import dev.jstech.computers.program.cli.tab.TypedLine;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.gui.LineHistory;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NodeUuid;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The Command Prompt: a full CLI over the computer the Monitor is bound to. A typed line is echoed, sent to
 * the server to run through the shell, and the styled result is appended to the scrollback. Up/Down walk the
 * input history; the mouse wheel scrolls back through output. The same OS skin as the rest of the computing
 * GUIs, square corners and all.
 */
@PaletteHolder
public class CommandPromptScreen<M extends CommandPromptMenu> extends AbstractComputerScreen<M>
        implements MachineKeyboard.ITakesKeysFirst {

    /** The console panel's own ground, {@code jsc:screen/command_prompt}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "screen/command_prompt",
            new Colours(0xFF070A0E));

    /** Where a network system stands before it has said so itself: at the machine, since it has no path. */
    private static final String NET_PROMPT = "SYSTEM:>";
    private static final int MAX_SCROLLBACK = 512;

    /**
     * How much of a paste a terminal takes: enough for a handful of commands or a wrapped path, and no more.
     *
     * <p>A paste is whatever happened to be on the clipboard, which may be a whole file. Running a thousand
     * lines at a machine because somebody meant to paste one is not a thing a terminal should let happen.
     */
    private static final int MOST_PASTED_LINES = 16;
    private static final int MOST_PASTED_LETTERS = 512;
    private static final int MOST_KEPT = 64;
    /** How many lines entered while a command runs are kept for the prompt, as many as a paste may hold. */
    private static final int MOST_TYPED_AHEAD = MOST_PASTED_LINES;
    /* The words this prompt reads as opening a program, whichever system the machine runs. */
    private static final Set<String> OPENERS = Set.of("run", "open");

    /**
     * What each machine's prompt has printed, kept while the game runs.
     *
     * <p>A terminal's screen belongs to the machine, not to the window that happens to be showing it:
     * walking away from a TTY and coming back finds what was there, the way a real one does. The lines
     * are kept here by machine, so opening the prompt again picks up where it was. The machines last opened are
     * kept, as many as {@link #MOST_KEPT}, so a game that visits many machines does not keep every one's lines.
     */
    private static final Map<IHostAddress, Kept> KEPT = HostMemory.ofLatest(MOST_KEPT, gone -> {
    });

    /**
     * What one machine's terminal has printed, and which run of that machine printed it.
     *
     * <p>The lines outlive the window, not the machine: a restart ends the run they belong to. Without the
     * run, a machine came up showing the installation that had just been typed into it, and a disk swapped
     * for a blank one came up showing the session of the disk that had been taken out.
     */
    private record Kept(long session, TermBuffer glass) {
    }

    /** What is on the glass: the lines the machine sent, cut into rows of the columns the glass has. */
    private final TermBuffer scrollback;

    /* The machine this terminal was opened on: its rack may show another server by the time it closes. */
    @Nullable
    private final NodeUuid machine;

    /** Draws the glass a cell at a time, which is what makes a terminal's columns line up. */
    private final TermPainter painter = new TermPainter();

    /** What is picked out on the glass with the pointer, and what copying it puts on the clipboard. */
    private final TermSelector selector = new TermSelector();

    /** The scale the terminal font is drawn at, worked out from the room the glass has and the screen's pixels. */
    private float textScale = 1.0f;

    /** Who has the keyboard: the prompt, or a tool the machine is running in front of it. */
    private TerminalKeyboard keyboard = TerminalKeyboard.PROMPT;

    /**
     * Whether the tool in front has printed a line on this glass yet.
     *
     * <p>A bar redraws the line it is on. A monitor opened half way through a fetch has no such line, so the
     * first thing it is sent goes under what is there rather than over it.
     */
    private boolean toolSpoke;
    /** Whether the machine's identity line has been added, so a late init reply adds it only once. */
    private boolean identityShown;

    /** The lines typed at this machine, which the arrow keys walk through. */
    private final LineHistory history = new LineHistory();

    /**
     * Lines typed and entered while a command was running, which a real terminal keeps until the shell reads them:
     * each runs in turn once the prompt is back, and Ctrl+C throws them away, as it does there.
     */
    private final Deque<String> typedAhead = new ArrayDeque<>();

    /** What the player typed here that the machine may still answer by giving the glass to a program. */
    private final HandOvers handOvers = new HandOvers();

    /** Tab at this prompt, which is the machine's own: its first shell. */
    private final PromptCompletion completion;
    private final Map<String, String> commandUsage = new LinkedHashMap<>();
    private int scrollOffset;

    private AnchoredBox input;

    /** The DOS prompt, synced from the server after each command so it tracks the current directory. */
    private String dosPrompt = "C:\\>";

    /** The same prompt a run at a time, when the machine sent it that way; null for one that came as words. */
    @Nullable
    private CliLine promptLine;

    public CommandPromptScreen(final M menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 178;
        this.titleLabelX = -10000;
        this.inventoryLabelY = -10000;
        this.machine = MachineAt.of(menu.hostAddress());
        final Kept had = KEPT.get(menu.hostAddress());
        final Kept kept = had != null && had.session() == menu.session()
                ? had : new Kept(menu.session(),
                        new TermBuffer(MAX_SCROLLBACK, TermBuffer.MONITOR_COLUMNS, GameText.LOADED));
        KEPT.put(menu.hostAddress(), kept);
        this.scrollback = kept.glass();
        this.completion = new PromptCompletion(menu.hostAddress(), 0, RunCommandPayload.MAX_LEN, this::typedLine,
                this::put, CommandPromptScreen::unlisted);
        // A screen that still has its lines has already said whose it is.
        this.identityShown = !this.scrollback.isEmpty();
    }

    /** Whether this terminal wears the MC-DOS identity (the dedicated DOS screen overrides). */
    protected boolean dosStyle() {
        return false;
    }

    /**
     * Whether this terminal is a network system's, which greets in its own house's voice and stands at a
     * prompt that names the machine rather than a place on a disk.
     */
    protected boolean netStyle() {
        return false;
    }

    /**
     * A bare terminal draws no window chrome, just the glass and the text, the way a real console
     * fills its display. Every console the mod opens is one: a machine at its prompt is the prompt,
     * and a window around it would be a window drawn by nothing.
     */
    protected boolean bareTerminal() {
        return false;
    }

    @Override
    protected void init() {
        /*
         * A console fills the same glass everything else a machine shows does, the desktop included: a monitor
         * does not change size when the machine leaves one for the other. On a wide screen it is as wide as the
         * desktop would be, but for a DOS, which knows its eighty columns and no more and stands in the middle.
         */
        final int desktop = dosStyle() ? MonitorGlass.WIDTH : PanelWidths.desktopAt(menu.screenAddress());
        final int columns = CommandPromptLayout.columns(desktop, menu.scalePercent());
        this.scrollback.setColumns(columns);
        this.imageWidth = MonitorGlass.width(this.width, desktop);
        this.imageHeight = MonitorGlass.height(this.height);
        /*
         * The text is drawn at the machine's display scale, the one its desktop is drawn at, as near it as crisp
         * letters allow; the glass always has the same columns, so a glass too narrow for them at that scale draws
         * them smaller: what the machine laid out for that many cells stays laid out.
         */
        final TermFace.Fitted fitted = TermFace.forGlass(
                this.imageWidth - CommandPromptLayout.GLASS_LEFT - CommandPromptLayout.GLASS_RIGHT_MARGIN, columns,
                menu.scalePercent());
        this.textScale = fitted.scale();
        this.painter.use(fitted.face());
        // A machine with only its terminal draws its programs' windows here, in letters.
        SigmaTextWindows.showing(menu.hostAddress());
        super.init();
        /*
         * The box holds what is being typed and takes the keys that edit it, and that is all it does. It is
         * never drawn: the line being typed is the last line on the glass, in the same cells at the same size
         * as everything above it, so it is laid out and painted with the rest. It sits well off the window so
         * that a click on the glass cannot land in it and move a cursor nobody can see it moving.
         */
        input = new AnchoredBox(font, -4000, -4000, 40, 11, GameText.component(CommandPromptTexts.COMMAND));
        input.setBordered(false);
        input.setTextShadow(false);
        input.setMaxLength(RunCommandPayload.MAX_LEN);
        input.setFocused(true);
        setInitialFocus(input);
        addWidget(input);
        if (scrollback.isEmpty()) {
            /*
             * Opening a terminal starts a session, and a session announces itself. Restoring the old
             * scrollback used to drop the player mid-conversation with no sign the program had just
             * been opened; the command history (arrow keys) still persists, which is the part worth
             * keeping; a fresh terminal emulator behaves exactly like this.
             */
            if (menu.posixShell()) {
                // A Unix console: the banner, the login and the welcome, each family's in its own shape.
                ConsoleGreeting.of(menu.console()).forEach(scrollback::push);
            } else if (dosStyle()) {
                /*
                 * MC-DOS wears a period boot banner instead of the generic shell greeting. The lines are
                 * kept short on purpose so they never overflow the narrow 256px window.
                 */
                push(CommandPromptTexts.DOS_VERSION.with(menu.osLabel()), CliStyle.ACCENT);
                push(Branding.systemCopyright(
                        menu.osLabel(), screenEra()), CliStyle.DIM);
                push(CommandPromptTexts.BASE_MEMORY.with(640), CliStyle.DIM);
                push("", CliStyle.PLAIN);
            } else if (netStyle()) {
                /*
                 * A network system with no space on it is a prompt and nothing else, so the first thing it
                 * says is what it is and how to give it a face again. It has no package manager: the space
                 * is installed from its disc, as any program on it is.
                 */
                push(menu.osLabel() + " 1.0", CliStyle.ACCENT);
                push(Branding.systemCopyright(menu.osLabel(), screenEra()), CliStyle.DIM);
                push("", CliStyle.PLAIN);
                push(CommandPromptTexts.NO_SPACE.text(), CliStyle.WARN);
                push(CommandPromptTexts.PUTS_ONE_ON.with(Text.literal("install interactor")), CliStyle.DIM);
                push("", CliStyle.PLAIN);
            } else {
                push(CommandPromptTexts.SHELL_VERSION.with(Branding.houseOf(menu.osLabel()).name()), CliStyle.ACCENT);
                push(CommandPromptTexts.HELP_HINT.with("help"), CliStyle.DIM);
                push("", CliStyle.PLAIN);
            }
        }
        /*
         * An editor somebody looked away from is still open on the machine, so it is what this look finds. The
         * glass is given to it again either way, because a window that changed size has a fresh prompt line to
         * keep out from under it.
         */
        if (this.editor == null) {
            final TtyEditor left = ParkedEditors.take(menu.hostAddress(), menu.session());
            if (left != null) {
                left.handTo(this.terminalHost);
                this.editor = left;
            }
        }
        giveTheGlassTo(this.editor);
        // Ask the server for this computer's saved history and the command list (for the usage hint).
        PacketDistributor.sendToServer(new RequestConsoleInitPayload(menu.hostAddress()));
    }

    // output

    /** The player left the world: the scrollbacks kept for its machines are let go. */
    public static void forgetClientState() {
        KEPT.clear();
    }

    /** Routes a server output payload to the open Command Prompt, if one is showing. */
    public static void accept(final CommandOutputPayload payload) {
        if (Minecraft.getInstance().screen instanceof CommandPromptScreen screen) {
            screen.apply(payload);
        }
    }

    /** Seeds the open Command Prompt with the computer's saved history and the command list. */
    public static void acceptInit(final ConsoleInitPayload payload) {
        if (Minecraft.getInstance().screen instanceof CommandPromptScreen screen) {
            screen.applyInit(payload);
        }
    }

    private void applyInit(final ConsoleInitPayload payload) {
        /*
         * Only this computer's console seeds this screen: a reply raced from another machine's prompt must
         * never leak its history (Up-arrow on computer B recalling computer A's commands).
         */
        if (!menu.hostAddress().equals(payload.hostPos())) {
            return;
        }
        history.replaceWith(payload.history());
        commandUsage.clear();
        for (final ConsoleInitPayload.WireCommand command : payload.commands()) {
            commandUsage.put(command.name(), GameText.resolve(command.usage()));
        }
        /*
         * Say which machine this session is on. It arrives with the init reply (a tick after the
         * window opens) rather than being guessed client-side, and it is what makes a terminal
         * opened over ssh or a KVM channel obviously belong to the machine it is talking to.
         */
        if (identityShown && !behind(payload.glass())) {
            return;
        }
        // The glass is the machine's: what somebody else typed at it meanwhile is on it, as is what came of that.
        if (identityShown) {
            scrollback.clear();
        }
        identityShown = true;
        final Text named = menu.hostname().isBlank() ? CommandPromptTexts.UNNAMED.text()
                : Text.literal(menu.hostname());
        final int count = payload.drives();
        final Text drives = count == 0 ? CommandPromptTexts.NO_DRIVES.text()
                : (count == 1 ? CommandPromptTexts.ONE_DRIVE : CommandPromptTexts.DRIVES).with(count);
        push(CommandPromptTexts.MACHINE.with(named, drives), CliStyle.DIM);
        push("", CliStyle.PLAIN);
        for (final WireLine line : payload.glass()) {
            scrollback.push(line.toLine());
            // The last of them may be a tool's, so a bar that grows next is drawn over it.
            toolSpoke = true;
        }
    }

    /* Whether the lines this screen kept end otherwise than those on the machine's own glass, {@code glass}. */
    private boolean behind(final List<WireLine> glass) {
        if (glass.isEmpty()) {
            return false;
        }
        final List<CliLine> had = scrollback.lines();
        return had.isEmpty() || !had.getLast().text(GameText.LOADED)
                .equals(glass.getLast().toLine().text(GameText.LOADED));
    }

    private void apply(final CommandOutputPayload payload) {
        if (payload.clear()) {
            scrollback.clear();
        }
        // A bar growing on one line: what was printed last is drawn over rather than followed.
        boolean over = payload.replaceLast();
        for (final WireLine line : payload.lines()) {
            final CliLine said = line.toLine();
            if (over || (line.over() && toolSpoke)) {
                scrollback.replace(line.fromLast(), said);
                over = false;
            } else {
                scrollback.push(said);
            }
            toolSpoke = toolSpoke || payload.keyboard().busy();
        }
        /*
         * Lines the machine printed on its own, a setup's bar for one, come with no prompt and nobody at the keyboard:
         * they say nothing of who has it. Taken as the prompt coming back, each drawing of the bar let the next line
         * typed ahead run under the tool still in front.
         */
        final boolean onItsOwn = payload.prompt().isEmpty() && !payload.handsOver()
                && !payload.keyboard().busy() && !payload.keyboard().namesThePrompt();
        if (!onItsOwn) {
            keyboard = payload.keyboard();
        }
        if (!keyboard.busy()) {
            toolSpoke = false;
        }
        /*
         * An empty prompt means "unchanged"; otherwise track the new current directory. A prompt that came a
         * run at a time is the one shown, in the shell's own colours; one that came only as words is shown in
         * the terminal's.
         */
        if (keyboard.namesThePrompt()) {
            promptLine = keyboard.standing().toLine();
            dosPrompt = promptLine.text(GameText.LOADED);
        } else if (!payload.prompt().isEmpty()) {
            dosPrompt = payload.prompt();
            promptLine = null;
        }
        scrollOffset = 0;
        /*
         * The machine decided a command gives the terminal away, having checked the editor is there.
         * A terminal that has never heard of the one it named carries on with its prompt.
         */
        if (payload.handsOver()) {
            final TtyEditor.IKeys flavourAsked = handOvers.take(payload.editor());
            if (flavourAsked != null) {
                openEditor(payload.editorPath(), flavourAsked);
            }
        } else if (!keyboard.busy() && !typedAhead.isEmpty()) {
            // The prompt is back: the shell reads the next line typed while the command ran.
            run(typedAhead.poll());
        }
    }

    /** What stands in front of what is typed right now: the prompt, or the question of what is in front. */
    public String promptShown() {
        return before().text(GameText.LOADED);
    }

    /** The scale the terminal font is drawn at on this screen, against the font's own size. */
    public float textScale() {
        return textScale;
    }

    /** The size of the terminal font this screen draws in. */
    public TermFace face() {
        return painter.face();
    }

    /** The console's scrollback, oldest first, what the player can read on the prompt right now. */
    public List<String> scrollbackText() {
        final List<String> lines = new ArrayList<>(scrollback.rows().size());
        for (final TermRow row : scrollback.rows()) {
            lines.add(row.text());
        }
        return lines;
    }

    /** What is on the command line now, typed or put there by Tab or the arrow keys. */
    public String typed() {
        return input == null ? "" : input.getValue();
    }

    /** What is shown under the command line while Tab goes round what may stand there, one row after another. */
    public List<String> choicesShown() {
        return choices().stream().map(TermRow::text).toList();
    }

    /**
     * A line of one colour, which is what this screen writes on its own account: a banner, the echo of what
     * was typed. Wrapping is the glass's business, by columns, so a long line never leaks past it and the
     * wheel scrolls real rows.
     */
    private void push(final String text, final CliStyle style) {
        scrollback.push(new CliLine(text, style));
    }

    /** The same, for a line that is a sentence and so is read in the player's language. */
    private void push(final Text text, final CliStyle style) {
        scrollback.push(new CliLine(text, style));
    }

    private void submit() {
        final String line = input.getValue().trim();
        input.setValue("");
        history.rest();
        if (keyboard.busy()) {
            /*
             * A tool is in front. It is typed at only when it has asked, and what is typed is not echoed
             * here: the machine prints the question with its answer for every terminal looking at it, and
             * the question alone when the answer was not for showing.
             */
            if (keyboard.asking()) {
                scrollOffset = 0;
                handOvers.typed(line);
                PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(),
                        line.isEmpty() ? TerminalTools.ENTER : line));
            } else if (!line.isEmpty() && typedAhead.size() < MOST_TYPED_AHEAD) {
                // Typed while the command runs, as a real terminal keeps it: the shell reads it once it is back.
                typedAhead.add(line);
            }
            return;
        }
        run(line);
    }

    /* Runs a line at the prompt: it stays on the glass as it looked while it was typed, then goes to the machine. */
    private void run(final String line) {
        scrollback.push(CliLine.build().add(before()).add(" " + line, CliStyle.PROMPT).done());
        if (line.isEmpty()) {
            return;
        }
        history.add(line);
        scrollOffset = 0;
        handOvers.typed(line);
        PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(), line));
    }

    // rendering

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        // The monitor frame wraps the whole software window in the host computer's hardware-era bezel.
        MonitorFrame.renderBody(g, x, y, imageWidth, imageHeight, screenEra(), font, screenAddress());
        if (bareTerminal()) {
            // A raw console: the whole glass is the terminal, no program window around it.
            g.fill(x, y, x + imageWidth, y + imageHeight, bareGlass());
            return;
        }
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        JsTechTheme.headerBar(g, x + CommandPromptLayout.HEADER_X, y + CommandPromptLayout.HEADER_Y,
                imageWidth - 2 * CommandPromptLayout.HEADER_X);
        // The console panel.
        final int top = y + CommandPromptLayout.CONSOLE_TOP;
        final int bottom = y + CommandPromptLayout.consoleBottom(imageHeight);
        g.fill(x + CommandPromptLayout.CONSOLE_X, top, x + imageWidth - CommandPromptLayout.CONSOLE_X, bottom,
                PALETTE.get().ground());
        g.fill(x + CommandPromptLayout.CONSOLE_X, top, x + imageWidth - CommandPromptLayout.CONSOLE_X, top + 1,
                JsTechTheme.line());
        // Input strip.
        final int stripTop = y + CommandPromptLayout.inputStripTop(imageHeight);
        final int stripBottom = y + CommandPromptLayout.inputStripBottom(imageHeight);
        g.fill(x + CommandPromptLayout.CONSOLE_X, stripTop, x + imageWidth - CommandPromptLayout.CONSOLE_X,
                stripBottom, JsTechTheme.panel());
        g.fill(x + CommandPromptLayout.CONSOLE_X, stripTop, x + imageWidth - CommandPromptLayout.CONSOLE_X,
                y + CommandPromptLayout.inputLineBottom(imageHeight), JsTechTheme.line());
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        if (!bareTerminal()) {
            JsTechTheme.text(g, font, GameText.resolve(CommandPromptTexts.TITLE), CommandPromptLayout.TITLE_X,
                    CommandPromptLayout.TITLE_Y, JsTechTheme.text());
            JsTechTheme.textRight(g, font, GameText.resolve(CommandPromptTexts.PROGRAM),
                    imageWidth - CommandPromptLayout.PROGRAM_RIGHT_MARGIN, CommandPromptLayout.TITLE_Y,
                    JsTechTheme.accent());
        }

        // Console scrollback, newest at the bottom, honoring the scroll offset.
        final TermInput.Laid typing = typing();
        final int top = scrollbackTop();
        final int bottom = CommandPromptLayout.glassBottom(imageHeight)
                - Math.round((typing.rows().size() - 1 + choices().size()) * rowPitch() * textScale);
        final int visible = visibleRows();
        final List<TermRow> all = scrollback.rows();
        final int end = Math.max(0, all.size() - scrollOffset);
        final int start = firstVisibleRow();
        /*
         * Drawn in the glass's own scale, so a row's pitch and a cell's width are the same whole numbers
         * whatever size the text comes out at, and the whole glass goes to the card in one batch.
         */
        g.pose().pushPose();
        g.pose().translate(CommandPromptLayout.GLASS_LEFT, top, 0);
        g.pose().scale(textScale, textScale, 1.0f);
        TermPainter.grounds(g, all.subList(start, end), 0, 0, rowPitch(), glass(), cellWidth());
        TermPainter.highlight(g, all.subList(start, end), 0, 0, rowPitch(), start, selector.selection(),
                TermPalette.selectionOn(glass()), cellWidth());
        painter.draw(g, font, all.subList(start, end), 0, 0, rowPitch(), this::colorOf, glass());
        g.pose().popPose();
        if (scrollOffset > 0) {
            JsTechTheme.textSRight(g, font, GameText.resolve(CommandPromptTexts.SCROLLED.with(scrollOffset)),
                    imageWidth - CommandPromptLayout.GLASS_RIGHT_MARGIN,
                    bottom - CommandPromptLayout.SCROLLED_ABOVE, JsTechTheme.dim());
        }

        if (this.editor != null) {
            // An editor has the glass, its own keys listed on it, and nothing of the prompt's is under it.
            drawEditor(g);
            return;
        }
        final SigmaTextWindows windows = SigmaTextWindows.active(menu.hostAddress());
        if (windows != null) {
            // A program with a window open has the glass while it is open, as the full-screen programs did.
            drawWindows(g, windows);
            return;
        }
        final ProgramGlasses drawn = ProgramGlasses.at(AtTerminal.PROMPT);
        if (drawn != null) {
            // The program in front draws on the glass by itself, until it ends.
            drawn.render(g, font, CommandPromptLayout.EDITOR_MARGIN, CommandPromptLayout.EDITOR_MARGIN,
                    imageWidth - 2 * CommandPromptLayout.EDITOR_MARGIN,
                    imageHeight - 2 * CommandPromptLayout.EDITOR_MARGIN);
            return;
        }
        drawTyping(g, typing);

        // Usage hint: once the verb is recognised, show how it is used, dimmed on the right.
        final String typed = input == null ? "" : input.getValue().trim();
        final int space = typed.indexOf(' ');
        final String verb = (space < 0 ? typed : typed.substring(0, space)).toLowerCase(Locale.ROOT);
        final String usage = keyboard.busy() || typing.rows().size() > 1 || !choices().isEmpty() ? null
                : commandUsage.get(verb);
        if (usage != null && !usage.isEmpty()) {
            /*
             * The hint shares the input line: it gets the room to the right of what is typed, and is cut
             * short rather than drawn over the prompt when a long usage does not fit.
             */
            final int used = Math.round((typing.rows().get(0).length() + 2) * cellWidth() * textScale);
            final int room = imageWidth - CommandPromptLayout.GLASS_RIGHT_MARGIN
                    - (CommandPromptLayout.GLASS_LEFT + used);
            if (room >= 40) {
                String hint = verb + " " + usage;
                if (JsTechTheme.widthS(font, hint) > room) {
                    String cut = hint;
                    while (cut.length() > 3 && JsTechTheme.widthS(font, cut + "..") > room) {
                        cut = cut.substring(0, cut.length() - 1);
                    }
                    hint = cut + "..";
                }
                JsTechTheme.textSRight(g, font, hint, imageWidth - CommandPromptLayout.GLASS_RIGHT_MARGIN,
                        CommandPromptLayout.usageY(imageHeight), JsTechTheme.dim());
            }
        }
        JsTechTheme.textS(g, font,
                GameText.resolve(keyboard.busy() ? CommandPromptTexts.KEYS_BUSY : CommandPromptTexts.KEYS),
                CommandPromptLayout.KEYS_X, CommandPromptLayout.keysY(imageHeight), JsTechTheme.dim());
    }

    /**
     * The line being typed, laid out on the glass's grid: the prompt or a tool's question, what has been typed
     * after it, and the cell the cursor is in. An answer asked for unseen is typed and never drawn, not even
     * as dots, which is how the tools that ask for one have always taken it.
     */
    private TermInput.Laid typing() {
        final boolean unseen = keyboard.asking() && keyboard.unseen();
        final boolean shown = input != null && !unseen;
        return TermInput.lay(before(), shown ? input.getValue() : "", CliStyle.PROMPT,
                shown ? input.getCursorPosition() : 0, shown ? input.anchor() : 0,
                scrollback.columns(), GameText.LOADED);
    }

    /**
     * Whether the cursor is lit this frame. Each console blinks it to its own hardware's beat: a VGA card's every
     * sixteen frames (MC-DOS, UNIX), Linux's framebuffer console every fifth of a second, FreeBSD's syscons with the
     * VGA card's own, the Frames console at its caret blink time.
     */
    public boolean cursorLit() {
        return MotionClock.blinkOn(OsMotions.console(menu.console().platform()).get()
                .spec(MotionKinds.CARET_BLINK));
    }

    /**
     * Paints the line being typed as the last rows of the glass, in the same cells at the same size as what is
     * above it, with the cursor under the cell the next character goes in. What Tab goes round stands under it, and
     * goes again without ever being part of what the glass has printed.
     */
    private void drawTyping(final GuiGraphics g, final TermInput.Laid typing) {
        if (keyboard.busy() && !keyboard.asking() && (input == null || input.getValue().isEmpty())) {
            /*
             * A tool is working and has asked nothing: there is no prompt, as there is none at a real one. What is
             * typed meanwhile shows as it is typed, as a real terminal echoes it, and waits for the shell.
             */
            return;
        }
        final float rowHeight = rowPitch() * textScale;
        final List<TermRow> choices = choices();
        final int last = typing.rows().size() - 1 + choices.size();
        for (int i = 0; i < choices.size(); i++) {
            g.pose().pushPose();
            g.pose().translate(CommandPromptLayout.GLASS_LEFT,
                    CommandPromptLayout.usageY(imageHeight) - (choices.size() - 1 - i) * rowHeight, 0);
            g.pose().scale(textScale, textScale, 1.0f);
            TermPainter.grounds(g, choices.subList(i, i + 1), 0, 0, rowPitch(), typingGround(), cellWidth());
            painter.drawOnce(g, font, choices.get(i), 0, 0, rowPitch(), this::colorOf, typingGround());
            g.pose().popPose();
        }
        for (int i = 0; i < typing.rows().size(); i++) {
            g.pose().pushPose();
            g.pose().translate(CommandPromptLayout.GLASS_LEFT,
                    CommandPromptLayout.usageY(imageHeight) - (last - i) * rowHeight, 0);
            g.pose().scale(textScale, textScale, 1.0f);
            TermPainter.highlight(g, typing.rows().subList(i, i + 1), 0, 0, rowPitch(), i, typing.selection(),
                    TermPalette.selectionOn(typingGround()), cellWidth());
            painter.drawOnce(g, font, typing.rows().get(i), 0, 0, rowPitch(), this::colorOf, typingGround());
            if (i == typing.cursorRow() && cursorLit()) {
                // The underline cursor of a text console, on the cell's last row.
                final int at = typing.cursorColumn() * cellWidth();
                g.fill(at, rowPitch() - 1, at + cellWidth(), rowPitch(), colorOf(CliStyle.PROMPT));
            }
            g.pose().popPose();
        }
    }

    /**
     * How far apart the rows are, in the glass's own scaled units: the terminal font's height, so the box lines and
     * blocks of one row meet those of the next, and with the scale a whole number of screen pixels.
     */
    private int rowPitch() {
        return painter.face().height();
    }

    /** How wide a cell is, in the glass's own scaled units: the width of the size of the font it draws in. */
    private int cellWidth() {
        return painter.face().width();
    }

    /** What the scrollback is written on, which is what the shadow under it is worked out against. */
    private int glass() {
        return bareTerminal() ? bareGlass() : PALETTE.get().ground();
    }

    /** What the line being typed is written on: the glass of a raw console, the input strip of a window. */
    private int typingGround() {
        return bareTerminal() ? bareGlass() : JsTechTheme.panel();
    }

    /** What a raw console is written on: the whole glass, with no program window around it. */
    private static int bareGlass() {
        return TermPalette.GLASS.get().ground();
    }

    private int colorOf(final CliStyle style) {
        // Drawn in full colour: the monitor's tube decides what reaches the glass, over the whole screen.
        return TermPalette.colorOf(style);
    }

    // input

    /** A terminal has a use for every key there is, so none of them is anybody else's while it is open. */
    @Override
    public boolean keyFirst(final int key, final int scanCode, final int modifiers) {
        return keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int mods) {
        // While a recipe viewer's search box has the keyboard, the key is the viewer's.
        if (RecipeViewers.typing()) {
            return false;
        }
        /*
         * While an editor has the terminal every key is its. Escape is the one it may hand back: an editor
         * with no use for it leaves the player free to look away from the monitor, and what was being edited
         * is kept for when they look again, since walking away from a machine closes nothing on it.
         */
        if (this.editor != null) {
            if (!this.editor.keyPressed(key, mods) && key == 256) {
                park();
                onClose();
            }
            return true;
        }
        final SigmaTextWindows windows = SigmaTextWindows.active(menu.hostAddress());
        if (windows != null && windows.keyPressed(key, mods)) {
            return true;
        }
        /*
         * Copying and pasting come before everything else a key means here, at a prompt and in front of a tool
         * alike. Ctrl+C with something picked out copies it, which is the one thing it can mean then; with
         * nothing picked out it falls through to interrupting, as it always has.
         */
        if ((mods & GLFW.GLFW_MOD_CONTROL) != 0 && key == InputConstants.KEY_C && selector.copy(scrollback.rows())) {
            return true;
        }
        if ((mods & GLFW.GLFW_MOD_CONTROL) != 0 && key == InputConstants.KEY_V) {
            paste();
            return true;
        }
        if (keyboard.raw() && !((mods & GLFW.GLFW_MOD_CONTROL) != 0 && key == InputConstants.KEY_C)) {
            // Every key is the program's, Escape too; Ctrl+C below still stops it.
            final int code = ProgramGlasses.codeOf(key);
            if (code >= 0) {
                PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(),
                        DesktopShellPayloads.keyLine(code)));
            }
            return true;
        }
        if (key == InputConstants.KEY_L && (mods & GLFW.GLFW_MOD_CONTROL) != 0) {
            if (!keyboard.busy()) {
                PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(),
                        DesktopShellPayloads.CLEAR));
            }
            return true;
        }
        if (key == InputConstants.KEY_PAGEUP || key == InputConstants.KEY_PAGEDOWN) {
            // A page of what was said, less the line that carries the eye from one to the next.
            final int page = Math.max(1, visibleRows() - 1);
            scrollBy(key == InputConstants.KEY_PAGEUP ? page : -page);
            return true;
        }
        if (key == 257 || key == 335) { // Enter / numpad Enter
            selector.clear();
            submit();
            return true;
        }
        if (keyboard.busy()) {
            /*
             * A tool has the terminal, and the one thing the terminal itself still understands is Ctrl+C.
             * History, completion and the rest belong to a prompt that is not there.
             */
            if (key == InputConstants.KEY_C && (mods & GLFW.GLFW_MOD_CONTROL) != 0) {
                // Ctrl+C stops the tool and throws away what was typed ahead, as it does at a real terminal.
                typedAhead.clear();
                if (input != null && !keyboard.asking()) {
                    input.setValue("");
                }
                PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(),
                        DesktopShellPayloads.INTERRUPT));
                return true;
            }
            if (key != 256) {
                // The line being typed is edited for the question asked, or typed ahead for the shell.
                if (!keyboard.asksForAKey() && input != null) {
                    input.keyPressed(key, scan, mods);
                }
                return true;
            }
        }
        if (key == 258) { // Tab: finish the word at the caret
            completion.tab((mods & GLFW.GLFW_MOD_SHIFT) != 0);
            return true;
        }
        if (key == 265) { // Up: older history
            recallHistory(-1);
            return true;
        }
        if (key == 264) { // Down: newer history
            recallHistory(1);
            return true;
        }
        if (key == 256) { // Esc takes back what Tab wrote, and closes the prompt when there is nothing of its own
            if (keyboard.busy() || !completion.undo()) {
                onClose();
            }
            return true;
        }
        /*
         * Everything else (typing, backspace, arrows within the line) goes to the input box, so the
         * inventory key never reaches the screen and closes it mid-command.
         */
        if (input != null) {
            input.keyPressed(key, scan, mods);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    /** A key let go, which a program whose window asks what is held is told. */
    @Override
    public boolean keyReleased(final int key, final int scan, final int mods) {
        final SigmaTextWindows windows = this.editor == null ? SigmaTextWindows.active(menu.hostAddress()) : null;
        return windows != null && windows.keyReleased(key) || super.keyReleased(key, scan, mods);
    }

    @Override
    public boolean charTyped(final char c, final int mods) {
        if (RecipeViewers.typing()) {
            return false;
        }
        if (this.editor != null) {
            return this.editor.charTyped(c);
        }
        final SigmaTextWindows windows = SigmaTextWindows.active(menu.hostAddress());
        if (windows != null) {
            return windows.charTyped(c);
        }
        // A program that reads the keyboard by itself has every letter as it is typed.
        if (keyboard.raw()) {
            PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(),
                    DesktopShellPayloads.keyLine(c)));
            return true;
        }
        // A tool that is working and has asked nothing is not reading the keyboard: what is typed waits for the shell.
        // A tool that asked for a key gets the one pressed at once, and nothing typed shows after its question.
        if (keyboard.asksForAKey()) {
            handOvers.typed(String.valueOf(c));
            PacketDistributor.sendToServer(new RunCommandPayload(menu.hostAddress(), menu.screenAddress(),
                    String.valueOf(c)));
            return true;
        }
        return input != null && input.charTyped(c, mods);
    }

    /* What Tab reads and writes: the line in the box, with where its cursor is. */
    private TypedLine typedLine() {
        return input == null ? new TypedLine("", 0) : new TypedLine(input.getValue(), input.getCursorPosition());
    }

    private void put(final TypedLine line) {
        input.setValue(line.text());
        input.moveCursorTo(line.caret(), false);
    }

    /* The rows under the line being typed, which never take the last one the scrollback has. */
    private List<TermRow> choices() {
        return keyboard.busy() ? List.of() : completion.rows(scrollback.columns(),
                Math.min(PromptCompletion.MOST_ROWS, glassRows() - typing().rows().size()));
    }

    /*
     * What a machine that shows no desktop answers after run and open: nothing at all, since every program they name
     * opens from a desktop. Null for every other line, which is the machine's to finish.
     */
    @Nullable
    private static LineChoices unlisted(final TypedLine line) {
        return line.follows(OPENERS) ? LineChoices.NONE : null;
    }

    private void recallHistory(final int direction) {
        history.recall(direction).ifPresent(input::setValue);
    }

    /**
     * Types what is on the clipboard.
     *
     * <p>Several lines are run one after another, which is what a terminal does with a paste and what makes
     * pasting a few commands worth doing; the last one is left on the prompt unrun, since a paste that did not
     * end in a newline is a line somebody is still writing. Pasted while a command runs, the lines wait for the
     * shell as lines typed then do.
     */
    private void paste() {
        if (input == null) {
            return;
        }
        final String text = TermSelector.clipboard();
        if (text.isEmpty()) {
            return;
        }
        final String[] lines = text.split("\r?\n", -1);
        for (int i = 0; i < lines.length && i < MOST_PASTED_LINES; i++) {
            final String line = lines[i].length() > MOST_PASTED_LETTERS
                    ? lines[i].substring(0, MOST_PASTED_LETTERS) : lines[i];
            input.insertText(line);
            if (i < lines.length - 1 && i < MOST_PASTED_LINES - 1) {
                submit();
            }
        }
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        /*
         * A program holding the whole glass is handed the cell that was clicked, the way a terminal hands one
         * to a program that asked for the mouse. Which line of the file that is depends on the program's own
         * view, so only the cell travels.
         */
        if (this.editor != null && button == 0 && this.editor.drawsScreen()) {
            // A program's own screen of cells starts where the editor's glass does, so the cell is counted from there.
            final int row = TermPainter.rowAt(my - topPos - CommandPromptLayout.EDITOR_MARGIN, rowPitch(), textScale);
            final int column = TermPainter.columnAt(mx - leftPos - CommandPromptLayout.EDITOR_MARGIN, cellWidth(),
                    textScale);
            return row >= 0 && column >= 0 && this.editor.clicked(row, column);
        }
        if (this.editor != null && button == 0 && overGlass(mx, my)) {
            return this.editor.clicked(TermPainter.rowAt(my - topPos - scrollbackTop(), rowPitch(), textScale),
                    columnUnder(mx));
        }
        final SigmaTextWindows windows = this.editor == null ? SigmaTextWindows.active(menu.hostAddress()) : null;
        if (windows != null && button == 0) {
            // A program's windows are drawn over the whole glass, from where an editor's glass starts.
            final int row = TermPainter.rowAt(my - topPos - CommandPromptLayout.EDITOR_MARGIN, rowPitch(), textScale);
            final int column = TermPainter.columnAt(mx - leftPos - CommandPromptLayout.EDITOR_MARGIN, cellWidth(),
                    textScale);
            return windows.mouseClicked(column, row);
        }
        if (this.editor == null && button == 0 && overGlass(mx, my)) {
            selector.pressed(scrollback.rows(), rowUnder(my), columnUnder(mx));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button, final double dx, final double dy) {
        if (this.editor == null && button == 0) {
            selector.draggedTo(rowUnder(my), columnUnder(mx));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        selector.released();
        return super.mouseReleased(mx, my, button);
    }

    /** Whether the pointer is over the rows the machine has printed, which is what can be picked out. */
    private boolean overGlass(final double mx, final double my) {
        return mx >= leftPos + CommandPromptLayout.GLASS_LEFT
                && mx < leftPos + imageWidth - CommandPromptLayout.GLASS_RIGHT_MARGIN
                && my >= topPos + scrollbackTop()
                && my < topPos + CommandPromptLayout.glassBottom(imageHeight);
    }

    /** Which row of the buffer the pointer is over, counting from the top of the buffer and not of the glass. */
    private int rowUnder(final double my) {
        return firstVisibleRow() + TermPainter.rowAt(my - topPos - scrollbackTop(), rowPitch(), textScale);
    }

    private int columnUnder(final double mx) {
        return TermPainter.columnAt(mx - leftPos - CommandPromptLayout.GLASS_LEFT, cellWidth(), textScale);
    }

    /** The row of the buffer the top of the glass is showing, which is where what is drawn starts. */
    private int firstVisibleRow() {
        final int end = Math.max(0, scrollback.rows().size() - scrollOffset);
        return Math.max(0, end - visibleRows());
    }

    /** Files the player let go over the game go to the program that has the glass. */
    @Override
    public void onFilesDrop(final List<Path> files) {
        if (this.editor != null) {
            this.editor.filesDropped(files);
        }
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double dx, final double dy) {
        if (this.editor != null) {
            return this.editor.scrolled(dy);
        }
        scrollBy((int) Math.signum(dy));
        return true;
    }

    /* Back over what was said by so many rows, or on again, never past either end. */
    private void scrollBy(final int rows) {
        final int maxScroll = Math.max(0, scrollback.rows().size() - visibleRows());
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset + rows));
    }

    /**
     * Where the scrollback starts down the glass. A terminal taking the whole monitor has no header above it,
     * so it starts higher and fits more rows than one drawn in the window with a title bar.
     */
    private int scrollbackTop() {
        return CommandPromptLayout.glassTop(bareTerminal());
    }

    /**
     * How many rows of scrollback the glass shows.
     *
     * <p>Read by the drawing and by the wheel, from here, because they used to work it out separately and the
     * wheel used the windowed header height on a bare terminal too. It therefore thought fewer rows fitted
     * than really did, let the scroll go that many rows past the top, and the rows at the bottom emptied out
     * one by one with nothing left to take their place.
     */
    private int visibleRows() {
        // The line being typed is one row as a rule; every row past that comes out of what the scrollback has.
        return Math.max(1, glassRows() - (typing().rows().size() - 1) - choices().size());
    }

    /* Keeps the editor open here for the next look at the machine it is open on. */
    private void park() {
        MachineAt.as(menu.hostAddress(), this.machine,
                () -> ParkedEditors.park(menu.hostAddress(), menu.session(), this.editor));
    }

    /* How many rows of scrollback fit above a line being typed that is one row long, with nothing under it. */
    private int glassRows() {
        return (int) ((CommandPromptLayout.glassBottom(imageHeight) - scrollbackTop()) / (rowPitch() * textScale));
    }

    @Override
    public void removed() {
        /*
         * Nothing to remember: a terminal that is closed is over, and the next one opens fresh with
         * its own banner. The command history lives on the machine and comes back with the session, and
         * the programs' windows are sent again whole to whoever opens it next.
         *
         * An editor is the exception, however the screen went: the player may have died, or been moved away from it.
         * It is kept for their next look as Escape keeps it, or it would go on at whatever it was at with nobody left
         * who could stop it.
         */
        if (this.editor != null) {
            park();
            this.editor = null;
        }
        SigmaTextWindows.showing(null);
        super.removed();
    }

    /*
     * The programs' windows have the glass: drawn as a screen of cells over all of it, at the terminal's own size and
     * in its font, in the screen's own pass so the monitor's tube tints it as it does the console.
     */
    private void drawWindows(final GuiGraphics g, final SigmaTextWindows windows) {
        final int areaW = Math.round((imageWidth - 2 * CommandPromptLayout.EDITOR_MARGIN) / textScale);
        final int areaH = Math.round((imageHeight - 2 * CommandPromptLayout.EDITOR_MARGIN) / textScale);
        final TextScreen screen = new TextScreen(areaW / cellWidth(), areaH / rowPitch(),
                TextScreen.cga(TextScreen.WHITE), TextScreen.cga(TextScreen.BLUE));
        windows.paint(screen);
        g.pose().pushPose();
        g.pose().translate(CommandPromptLayout.EDITOR_MARGIN, CommandPromptLayout.EDITOR_MARGIN, 0);
        g.pose().scale(textScale, textScale, 1.0f);
        TextScreenPainter.paint(g, font, painter.face(), screen, 0, 0, rowPitch());
        g.pose().popPose();
        this.lastWindows = screen;
    }

    /** The screen of cells the programs' windows were last drawn as, or null when none has been; for tests. */
    @Nullable
    public TextScreen windowsScreen() {
        return SigmaTextWindows.active(menu.hostAddress()) == null ? null : this.lastWindows;
    }

    /** The programs' windows last drawn on this terminal. */
    private TextScreen lastWindows;

    /*
     * The editor has the glass: over the console, because it is what the terminal is showing now, not something
     * drawn on top of a console that is still there. At the size the terminal's own text is, with its rows the same
     * distance apart, so taking the glass over does not change how big anything on it is. Drawn in the screen's own
     * pass, in the window's coordinates, so it reaches the player through the monitor's tube as the console does: a
     * green monitor shows an editor in green too.
     */
    private void drawEditor(final GuiGraphics g) {
        this.editor.setFace(painter.face());
        this.editor.setRowPitch(rowPitch());
        g.pose().pushPose();
        g.pose().translate(CommandPromptLayout.EDITOR_MARGIN, CommandPromptLayout.EDITOR_MARGIN, 0);
        g.pose().scale(textScale, textScale, 1.0f);
        this.editor.render(g, font, 0, 0,
                Math.round((imageWidth - 2 * CommandPromptLayout.EDITOR_MARGIN) / textScale),
                Math.round((imageHeight - 2 * CommandPromptLayout.EDITOR_MARGIN) / textScale),
                InkPalette.GLASS.get());
        g.pose().popPose();
    }

    /**
     * The editor that has this terminal, or null when the prompt has it.
     *
     * <p>This screen is the terminal of a machine that may have no desktop at all, which is exactly
     * where an editor that needs none earns its place.
     */
    private TtyEditor editor;

    /** Whoever is waiting for the file the machine said to open. */
    private final CodeFileReplies.IReader opening =
            new CodeFileReplies.IReader() {
                @Override
                public void onContent(final String path, final String content, final boolean exists) {
                    if (CommandPromptScreen.this.editor != null) {
                        // One program at a time has the glass: the one it had lets go of all it keeps open.
                        CommandPromptScreen.this.editor.discard();
                    }
                    giveTheGlassTo(new TtyEditor(path, content, CommandPromptScreen.this.flavour,
                            CommandPromptScreen.this.terminalHost));
                    CommandPromptScreen.this.editor.opened(exists);
                }
            };

    /** How the editor being opened reads a keyboard, set just before the file is asked for. */
    private TtyEditor.IKeys flavour;

    /** What an editor running here can ask this terminal to do for it. */
    private final TtyEditor.IHost terminalHost =
            new TtyEditorWire(() -> this.menu.hostAddress(), this::editorDone);

    private void editorDone(final List<CliLine> leaving) {
        leaving.forEach(this.scrollback::push);
        giveTheGlassTo(null);
    }

    /**
     * Gives the glass to an editor, or back to the prompt when there is none.
     *
     * <p>The prompt's own line goes away with it: a caret blinking under an editor's last row is a second
     * cursor on a screen that has one.
     */
    private void giveTheGlassTo(final TtyEditor to) {
        this.editor = to;
        if (this.input != null) {
            this.input.setVisible(to == null);
            this.input.setFocused(to == null);
        }
    }

    /** Whether an editor has this terminal. */
    public boolean editing() {
        return this.editor != null;
    }

    /** The text the editor holding this terminal has, or empty when none has it. */
    public String editorText() {
        return this.editor == null ? "" : this.editor.document().text();
    }

    /** The screen of cells a program holding this terminal last drew, or null when none draws one. */
    @Nullable
    public TextScreen editorScreen() {
        return this.editor == null ? null : this.editor.lastScreen();
    }

    /** How the program holding this terminal reads the keyboard, or null when the prompt has it. */
    @Nullable
    public TtyEditor.IKeys editorKeys() {
        return this.editor == null ? null : this.editor.keys();
    }

    /** What the editor holding this terminal says on its status line, or empty when none has it. */
    public String editorStatus() {
        return this.editor == null ? "" : this.editor.status();
    }

    /** What the editor holding this terminal names as the caret's place, or empty when none has it or says none. */
    public String editorPosition() {
        return this.editor == null ? "" : this.editor.position();
    }

    /** Whether the editor holding this terminal writes its keys above the text. */
    public boolean editorKeysOnTop() {
        return this.editor != null && this.editor.keysOnTop();
    }

    /** Hands this terminal to an editor on {@code path}, which the machine is asked for. */
    private void openEditor(final String path,
                            final TtyEditor.IKeys keys) {
        this.flavour = keys;
        CodeFileReplies.expectContent(this.opening, path);
        PacketDistributor.sendToServer(
                new RequestFileContentPayload(menu.hostAddress(), path));
    }


    /**
     * The POSIX prompt for the moment before the machine has said what it is: the home directory, in the
     * installed shell's style. A live medium's is not guessed at, since each has a prompt of its own in
     * colours of its own and the machine says which a tick after the terminal opens.
     */
    private CliLine initialPosixPrompt() {
        if (menu.console().live()) {
            return new CliLine("", CliStyle.ACCENT);
        }
        return ConsoleIdentity.promptLineOf(menu.platform(), menu.shell(), menu.hostname(), "~");
    }

    /**
     * What stands on the glass before what is typed, a run at a time.
     *
     * <p>A tool in front has the glass. When it has stopped to ask, its question stands where the prompt
     * would; while it is simply working there is nothing there at all, as at a real terminal. Otherwise it is
     * the shell's prompt: in the shell's own colours when the machine sent it that way, and in the
     * terminal's one colour for a prompt when all it sent was the words.
     */
    private CliLine before() {
        if (keyboard.asking()) {
            return keyboard.standing().toLine();
        }
        if (keyboard.busy()) {
            return CliLine.plain("");
        }
        // A console of a machine's own shows that machine's prompt; anything else shows the mod's.
        if (promptLine != null && (menu.posixShell() || dosStyle() || netStyle())) {
            return promptLine;
        }
        /*
         * The server has not said yet what the prompt is, which is true for the tick between the window
         * opening and the machine answering. Each family stands at its own until then rather than at a
         * drive letter no flat disk has.
         */
        final boolean unsaid = dosPrompt.equals("C:\\>");
        final String words;
        if (menu.posixShell() && unsaid) {
            return initialPosixPrompt();
        }
        if (menu.posixShell()) {
            words = dosPrompt;
        } else if (dosStyle()) {
            words = dosPrompt;
        } else if (netStyle()) {
            words = unsaid ? NET_PROMPT : dosPrompt;
        } else {
            words = "jsc>";
        }
        return new CliLine(words, CliStyle.ACCENT);
    }

    @Override
    protected Era screenEra() {
        /*
         * Resolve the host computer's era from its block entity on the client so the first frame already wears
         * the right era skin; the synced era slot lagged a tick and flashed the default era on open. Fall back
         * to the synced value when the host isn't client-loaded.
         */
        if (ClientHosts.at(menu.hostAddress()) instanceof AbstractComputerBlockEntity host) {
            return host.displayEra();
        }
        return menu.hardwareEra();
    }

    /** The console panel's own ground, under a windowed prompt (a bare terminal uses the glass's own instead). */
    private record Colours(int ground) {
    }

    /*
     * The box the line is typed in, saying where the far end of what Shift and the arrows picked out sits: the box
     * keeps it to itself, and the letters picked out cannot tell which way a run of the same text was picked.
     */
    private static final class AnchoredBox extends EditBox {

        private int anchor;

        AnchoredBox(final Font font, final int x, final int y, final int width, final int height,
                    final Component message) {
            super(font, x, y, width, height, message);
        }

        @Override
        public void setHighlightPos(final int position) {
            super.setHighlightPos(position);
            anchor = Mth.clamp(position, 0, getValue().length());
        }

        int anchor() {
            return anchor;
        }
    }
}
