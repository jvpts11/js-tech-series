/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.gui.layout.PatternStudioLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.PatternStudioEditPayload;
import dev.jstech.computers.operation.payload.PatternStudioStatePayload;
import dev.jstech.computers.operation.payload.RequestPatternStudioPayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.AmountStepper;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.CellGrid;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.FlowLayout;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ProgressBar;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ADD_BENCH;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ADD_MACHINE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ANY_TAG;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.BAY;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.BAY_EMPTY;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.BENCH_TAB;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.BURN;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.CANCEL;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.CHANCE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.CHANCE_PERCENT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.CLEAR;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.CLICK_ADDS_STAGE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.CLICK_OPENS_FILE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.DONE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.EJECT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ENCODER_OF_ERA;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ENCODER_TAB;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.FILE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.FILES_TAB;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.HINT_BENCH;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.HINT_MACHINE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.HINT_PIPELINE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.INPUT_AMOUNT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ITEM;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.KEPT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.KEPT_HINT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.LASTS;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.LASTS_RUNS;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.INVENTORY;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.IN_RECIPE_ROM;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.IN_ROM;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.IN_STOCK;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.IN_THE_ROM;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.ITEMS;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.LOADING;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.LOAD_ROM;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.MACHINE_TAB;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.MILLIBUCKETS;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.MULTI_STAGE_TAB;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NAME;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NETWORK_WOULD_USE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NOTE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NO_DRIVES;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NO_ENCODER;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NO_RECIPE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.NO_STAGES;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.OUTPUT_AMOUNT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.PER_RUN;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.PER_RUN_ESTIMATED;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.QUEUED;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.REMOVE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.RESULT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.RUN_CABLE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.SAVE_TO_DISK;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.STAGE_BENCH;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.STAGE_MACHINE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.TIMEOUT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.INTO_CHOICE;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.INTO_LABEL;
import static dev.jstech.computers.client.os.CraftingManagerTexts.FIRST_WITH_ROOM;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PICK_PLACE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PLACE_COUNT;
import static dev.jstech.computers.client.os.PatternStudioScreenTexts.TO_ENCODER;

/**
 * The Pattern Studio: where recipes are authored. Three drafts live on the machine (a bench recipe, a machine
 * recipe and a multi-stage pipeline), shown one per tab, each a ghost editor: a click on a cell records a copy
 * of what the cursor carries (the player's inventory sits in a band under the editor), a recipe transferred
 * or dragged from the recipe viewer beside the monitor lays itself out, and nothing is ever consumed. The rail
 * on the right lists the files on the computer's drives and the linked encoder; the bar at the bottom sends a
 * finished draft to the encoder, the system disk or this Crafting Computer (a bench recipe into a card's ROM, a
 * machine recipe into a Crafting Interface it drives).
 *
 * <p>The content is a tree of the core's components, laid out every frame from the window's size; the app
 * keeps the draft state the server sends and the callbacks that send edits back.
 */
@PaletteHolder
public final class PatternStudioApp implements IInventoryBandApp {

    private static final int TAB_H = PatternStudioLayout.TAB_H;
    private static final int RAIL_W = 112;
    private static final int RAIL_TAB_H = 11;
    private static final int ROW_H = 11;
    /*
     * The vertical arithmetic (tabs, editor, band, bar) lives in the pure layout so a test can prove the band
     * fits the window a standard monitor opens the program in.
     */
    private static final int CELL = PatternStudioLayout.CELL;
    private static final int BAR_H = PatternStudioLayout.BAR_H;
    private static final int PAD = PatternStudioLayout.PAD;
    private static final int FIELD_H = PatternStudioLayout.FIELD_H;
    private static final int BTN_H = 12;
    /*
     * The amount popup: an output's amount with the chance it comes under it, or an input's with the runs one of it
     * lasts under it.
     */
    private static final int AMOUNT_POPUP_W = 150;
    private static final int CHANCE_POPUP_H = 78;
    private static final int LASTING_POPUP_H = 92;
    private static final int BAR_BTN_W = 62;
    private static final int NAME_LABEL_W = 28;
    private static final int PROC_COLS = PatternStudioLayout.PROC_COLS;
    private static final int PROC_ROWS = PatternStudioLayout.PROC_ROWS;
    private static final int REFRESH_EVERY_FRAMES = 60;
    /* The Into row under the Timeout, and the label before its chooser. */
    private static final int INTO_ROW = 14;
    private static final int INTO_LABEL_W = 24;
    /* The Load into picker: its narrowest, the room round its rows, the gap before a count, its title over them. */
    private static final int PICKER_MIN_W = 180;
    private static final int PICKER_ROOM = 22;
    private static final int PICKER_GAP = 12;
    private static final int PICKER_TITLE_H = 14;
    /* The chooser's edges, left clear of its label. */
    private static final int CHOOSER_EDGES = 6;
    private static final int[] CHANCE_STEPS = {100, 75, 50, 25, 10};
    /** This app's own colours: the encoder's error indicator. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/pattern_studio",
            new Colours(0xFFEF6A5A));

    /*
     * The player's inventory band under the editor: three rows, a gap, the hotbar, inside a frame. The desktop
     * lays the real container slots over these cells.
     */
    private static final int INV_COLS = PatternStudioLayout.INV_COLS;
    private static final int INV_ROWS = PatternStudioLayout.INV_ROWS;
    private static final int BAND_PAD = PatternStudioLayout.BAND_PAD;
    private static final int BAND_H = PatternStudioLayout.BAND_H;
    private static final int BAND_W = PatternStudioLayout.BAND_W;

    public static final int TAB_BENCH = 0;
    public static final int TAB_MACHINE = 1;
    public static final int TAB_PIPELINE = 2;
    public static final int RAIL_FILES = 0;
    public static final int RAIL_ENCODER = 1;

    /* The window a recipe viewer's transfer goes to: the one the player is at. */
    private static PatternStudioApp active;
    private static final ProgramWindows<PatternStudioApp> WINDOWS = new ProgramWindows<>();

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private OsSkin skin = OsSkin.fallback();

    @Nullable
    private PatternStudioStatePayload state;
    /* The rail's rows, built when a state arrives rather than on every frame. */
    private List<FileRow> fileRows = List.of();
    private String status = "";
    private int statusFrames;
    private int refreshFrames;
    private long askedAt;
    private int tab;
    private int rail;
    /*
     * The interface Load puts a machine or pipeline recipe into, by its id, and what it was called when chosen; none
     * for the first with room. Kept while the window is open, and told to the server with each Load.
     */
    private String into = "";
    private String intoName = "";

    // Geometry of the last frame, so clicks land where the player sees things.
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private int lastMouseX;
    private int lastMouseY;
    @Nullable
    private Font lastFont;
    private final List<GhostCell> ghostCells = new ArrayList<>();

    // The content: one tree, the components of the other tabs hidden.
    private final Panel root = new Panel();
    private final TabStrip tabs;
    // Bench.
    private final CellGrid benchGrid;
    private final CellGrid resultCell;
    private final Label arrow;
    private final Label resultLine;
    private final Label benchFileLine;
    private final Label benchRomLine;
    private final Button benchClear;
    private final NameNoteRow benchNames;
    // Machine.
    private final CellGrid inGrid;
    private final CellGrid outGrid;
    private final Label timeoutLabel;
    private final TextField timeout;
    private final Label procFlag;
    private final Button procClear;
    private final NameNoteRow procNames;
    // Machine and multi-stage: where Load puts the recipe.
    private final Label intoLabel;
    private final Button intoButton;
    // Multi-stage.
    private final ListView<PatternStudioStatePayload.Stage> stageList;
    private final Label noStages;
    private final Button addBench;
    private final Button addMachine;
    private final Button removeStage;
    private final Label pipeRom;
    private final NameNoteRow pipeNames;
    // Rail.
    private final TabStrip railTabs;
    private final ListView<FileRow> fileList;
    private final Label noDrives;
    private final Label railHint;
    private final Label encLine1;
    private final Label encLine2;
    private final Label encLine3;
    private final ProgressBar encProgress;
    private final Label encQueued;
    private final Button encCancel;
    private final Button encEject;
    // Bar.
    private final Button burn;
    private final Button saveDisk;
    private final Button loadRom;
    private final Label statusLine;
    // Popups.
    private final Popup amountPopup;
    private final AmountStepper amount;
    private final Button amountClear;
    private final Button amountDone;
    private final Label lastsLabel;
    private final AmountStepper lasts;
    private final Label chanceLabel;
    private final AmountStepper chance;
    private final Label keptHint;
    private final Popup intoPicker;
    private final ListView<Integer> intoList;
    private boolean amountForOutput;
    private int amountCell = -1;

    public PatternStudioApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;

        tabs = root.add(new TabStrip(List.of(GameText.resolve(BENCH_TAB), GameText.resolve(MACHINE_TAB),
                GameText.resolve(MULTI_STAGE_TAB))).setOnSelect(this::selectTab));

        benchGrid = root.add(new CellGrid(3, 3, 3, CELL)
                .setRenderer(this::renderBenchCell)
                .setMarked(this::benchCellMarked)
                .setOnClick(this::benchCellClicked));
        resultCell = root.add(new CellGrid(1, 1, 1, CELL).setRenderer(this::renderResultCell));
        arrow = root.add(new Label("->", Label.Tone.DIM));
        resultLine = root.add(new Label(this::resultText).setTone(this::resultTone));
        benchFileLine = root.add(new Label(this::benchFileText, Label.Tone.DIM));
        benchRomLine = root.add(new Label(GameText.resolve(IN_RECIPE_ROM), Label.Tone.ACCENT));
        benchClear = root.add(new Button(GameText.resolve(CLEAR), () -> {
            commitEdits();
            send(of(PatternStudioEditPayload.BENCH_CLEAR));
        }));
        benchNames = root.add(new NameNoteRow(PatternStudioEditPayload.BENCH_SET_NAME));

        inGrid = root.add(new CellGrid(PROC_COLS, PROC_ROWS, PatternWorkbench.PROC_GRID / PROC_COLS, CELL)
                .setCues(CellGrid.Cues.RIGHT)
                .setRenderer((g, ctx, index, cx, cy, w, h, hovered) -> renderProcCell(g, ctx, false, index, cx, cy))
                .setMarked(index -> procCellMarked(false, index))
                .setOnClick((index, button, shift) -> procCellClicked(false, index, button, shift)));
        outGrid = root.add(new CellGrid(PROC_COLS, PROC_ROWS, PatternWorkbench.PROC_GRID / PROC_COLS, CELL)
                .setCues(CellGrid.Cues.LEFT)
                .setRenderer((g, ctx, index, cx, cy, w, h, hovered) -> renderProcCell(g, ctx, true, index, cx, cy))
                .setMarked(index -> procCellMarked(true, index))
                .setOnClick((index, button, shift) -> procCellClicked(true, index, button, shift)));
        timeoutLabel = root.add(new Label(GameText.resolve(TIMEOUT), Label.Tone.DIM));
        timeout = root.add(new TextField(6).setOnCommit(this::commitTimeout));
        procFlag = root.add(new Label(this::procFlagText).setTone(this::procFlagTone));
        procClear = root.add(new Button(GameText.resolve(CLEAR), () -> {
            commitEdits();
            send(of(PatternStudioEditPayload.PROC_CLEAR));
        }));
        procNames = root.add(new NameNoteRow(PatternStudioEditPayload.PROC_SET_NAME));
        intoLabel = root.add(new Label(GameText.resolve(INTO_LABEL), Label.Tone.DIM));
        intoButton = root.add(new Button(this::intoText, this::openIntoPicker));

        stageList = root.add(new ListView<PatternStudioStatePayload.Stage>(this::stages, ROW_H, this::renderStageRow)
                .setSelectable(true)
                .setPadding(1));
        noStages = root.add(new Label(GameText.resolve(NO_STAGES), Label.Tone.DIM));
        addBench = root.add(new Button(GameText.resolve(ADD_BENCH),
                () -> send(of(PatternStudioEditPayload.PIPE_ADD_BENCH))));
        addMachine = root.add(new Button(GameText.resolve(ADD_MACHINE),
                () -> send(of(PatternStudioEditPayload.PIPE_ADD_PROC))));
        removeStage = root.add(new Button(GameText.resolve(REMOVE), this::removeSelectedStage));
        pipeRom = root.add(new Label(GameText.resolve(IN_ROM), Label.Tone.ACCENT).setAlign(Label.Align.RIGHT));
        pipeNames = root.add(new NameNoteRow(PatternStudioEditPayload.PIPE_SET_NAME));

        railTabs = root.add(new TabStrip(List.of(GameText.resolve(FILES_TAB), GameText.resolve(ENCODER_TAB)))
                .setUnderline(false).setOnSelect(this::selectRail));
        fileList = root.add(new ListView<FileRow>(this::fileRows, ROW_H, this::renderFileRow).setOnClick(this::fileRowClicked));
        noDrives = root.add(new Label(GameText.resolve(NO_DRIVES), Label.Tone.DIM));
        railHint = root.add(new Label(this::railHintText, Label.Tone.DIM));
        encLine1 = root.add(new Label(this::encoderLine1).setTone(this::encoderLine1Tone));
        encLine2 = root.add(new Label(this::encoderLine2).setTone(this::encoderLine2Tone));
        encLine3 = root.add(new Label(this::encoderLine3).setTone(this::encoderLine3Tone).setColor(this::encoderLine3Color));
        encProgress = root.add(new ProgressBar(this::encoderProgress));
        encQueued = root.add(new Label(this::encoderQueued, Label.Tone.DIM));
        encCancel = root.add(new Button(GameText.resolve(CANCEL),
                () -> send(of(PatternStudioEditPayload.ENCODER_CANCEL))));
        encEject = root.add(new Button(GameText.resolve(EJECT),
                () -> send(of(PatternStudioEditPayload.ENCODER_EJECT))));

        burn = root.add(new Button(GameText.resolve(BURN), () -> barAction(PatternStudioEditPayload.BURN)));
        saveDisk = root.add(new Button(GameText.resolve(SAVE_TO_DISK),
                () -> barAction(PatternStudioEditPayload.SAVE_TO_DISK)));
        loadRom = root.add(new Button(this::loadRomLabel, this::loadIntoChosen));
        statusLine = root.add(new Label(this::statusText).setTone(this::statusTone));

        amount = new AmountStepper();
        amountClear = new Button(GameText.resolve(CLEAR), () -> commitAmount(0L));
        amountDone = new Button(GameText.resolve(DONE), () -> commitAmount(amount.amount()));
        lastsLabel = new Label(GameText.resolve(LASTS_RUNS));
        lasts = new AmountStepper().setRange(1, ProcessingPattern.ProcessingInput.MOST_LASTS);
        keptHint = new Label(GameText.resolve(KEPT_HINT), Label.Tone.DIM);
        // Any chance a recipe gives, as a recipe's byproduct of 5% is, which right-click's steps do not all reach.
        chanceLabel = new Label(GameText.resolve(CHANCE_PERCENT));
        chance = new AmountStepper().setRange(1, ProcessingPattern.FULL_CHANCE);
        amountPopup = new Popup(this::amountTitle, AMOUNT_POPUP_W, CHANCE_POPUP_H)
                .setLayouter(this::layoutAmountPopup);
        amountPopup.add(amount);
        amountPopup.add(lastsLabel);
        amountPopup.add(lasts);
        amountPopup.add(keptHint);
        amountPopup.add(chanceLabel);
        amountPopup.add(chance);
        amountPopup.add(amountClear);
        amountPopup.add(amountDone);
        // The Crafting Manager's own "Load into" picker, with the interfaces alone: a card takes bench recipes.
        intoList = new ListView<Integer>(this::intoChoices, ROW_H, this::renderIntoRow).setOnClick(this::intoClicked);
        intoPicker = new Popup(GameText.resolve(PICK_PLACE), PICKER_MIN_W, PICKER_TITLE_H + ROW_H + PAD)
                .setLayouter(p -> intoList.setBounds(p.x() + PAD, p.contentTop(), p.width() - PAD * 2,
                        p.bottom() - p.contentTop() - PAD))
                .setCloseOnOutsideClick(true);
        intoPicker.add(intoList);

        active = this;
        request();
    }

    private void request() {
        askedAt = Util.getMillis();
        WINDOWS.ask(host, this, new RequestPatternStudioPayload(host, monitorPos));
    }

    private void send(final PatternStudioEditPayload payload) {
        WINDOWS.ask(host, this, payload);
    }

    private PatternStudioEditPayload of(final int action) {
        return PatternStudioEditPayload.of(host, monitorPos, action);
    }

    @Override
    public void onRestored() {
        active = this;
        request();
    }

    @Override
    public void markActive() {
        active = this;
    }

    /** Delivers a state refresh from the server to every window of the computer whose drafts it is. */
    public static void accept(final PatternStudioStatePayload payload) {
        WINDOWS.each(payload.host(), window -> window.take(payload));
    }

    private void take(final PatternStudioStatePayload payload) {
        state = payload;
        fileRows = buildFileRows();
        // The interface chosen takes the name it goes by now; one gone keeps its last, and Load says it is gone.
        for (final PatternStudioStatePayload.Place place : payload.places()) {
            if (place.id().equals(into)) {
                intoName = GameText.resolve(place.name());
            }
        }
        final String said = GameText.resolve(payload.status());
        if (!said.isEmpty()) {
            status = said;
            statusFrames = 200;
        }
        if (payload.tabHint() >= 0) {
            showTab(payload.tabHint());
        }
        benchNames.sync(payload.benchName(), payload.benchNote());
        procNames.sync(payload.procName(), payload.procNote());
        timeout.sync(Integer.toString(payload.timeout()));
        pipeNames.sync(payload.pipeName(), payload.pipeNote());
    }

    /** The live Studio window, for the recipe viewer's transfer and ghost drop. */
    @Nullable
    public static PatternStudioApp active() {
        return active;
    }

    public IHostAddress host() {
        return host;
    }

    public IHostAddress monitorPos() {
        return monitorPos;
    }

    public int activeTab() {
        return tab;
    }

    public void showTab(final int t) {
        tab = Math.max(0, Math.min(2, t));
        tabs.setSelected(tab);
    }

    private void selectTab(final int t) {
        tab = t;
        stageList.setSelected(-1);
    }

    private void selectRail(final int r) {
        rail = r;
        fileList.setScroll(0);
    }

    /**
     * The ghost cells the last frame drew, as desktop-local rectangles with what a dropped item does there:
     * {@code kind} 0 is a bench cell, 1 a machine input, 2 a machine output; {@code index} the cell.
     */
    public List<GhostCell> ghostCells() {
        return List.copyOf(ghostCells);
    }

    /** Puts {@code stack} in the cell of {@code kind} at {@code index}, as a drop from the recipe viewer does. */
    public void dropInto(final int kind, final int index, final ItemStack stack) {
        switch (kind) {
            case 0 -> send(PatternStudioEditPayload.item(host, monitorPos, PatternStudioEditPayload.BENCH_SET_CELL, index, stack));
            case 1 -> send(PatternStudioEditPayload.item(host, monitorPos, PatternStudioEditPayload.PROC_SET_INPUT, index, stack));
            default -> send(PatternStudioEditPayload.item(host, monitorPos, PatternStudioEditPayload.PROC_SET_OUTPUT, index, stack));
        }
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        active = this;
        skin = osSkin;
    }

    @Override
    public String title() {
        return GameText.resolve(PatternStudioScreenTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 330;
    }

    @Override
    public int defaultHeight() {
        return minHeight() + 8;
    }

    @Override
    public int minWidth() {
        return 290;
    }

    /**
     * The window height (title and margins included) that keeps the tabs, the tallest editor, the band and the
     * bar laid out without overlapping.
     */
    @Override
    public int minHeight() {
        return PatternStudioLayout.minContentHeight() + DesktopWindow.TITLE_H + 8;
    }

    // inventory band geometry (content-local)

    private static int rowYOffset(final int row) {
        return PatternStudioLayout.rowYOffset(row);
    }

    /**
     * Whether the band fits under the editor at this height. A window squeezed below the minimum (a small
     * monitor) drops the band rather than draw it over the editor.
     */
    private static boolean bandVisible(final int contentHeight) {
        return PatternStudioLayout.bandVisible(contentHeight);
    }

    /** The content-local top of the band frame for a content area {@code contentHeight} tall. */
    private static int bandTop(final int contentHeight) {
        return PatternStudioLayout.bandTop(contentHeight);
    }

    /** The content-local bottom of the editor: above the band's label, the band, or the bar. */
    private static int editorBottom(final int contentHeight) {
        return PatternStudioLayout.editorBottom(contentHeight);
    }

    @Override
    public int invCellContentX(final int col, final int contentWidth, final int contentHeight) {
        return PAD + BAND_PAD + col * CELL;
    }

    @Override
    public int invCellContentY(final int row, final int contentWidth, final int contentHeight) {
        // A hidden band parks its slots far below the window, where the desktop draws and clicks nothing.
        return bandVisible(contentHeight) ? bandTop(contentHeight) + BAND_PAD + rowYOffset(row) : contentHeight + 10_000;
    }

    @Override
    public int invBandBottom(final int contentWidth, final int contentHeight) {
        return bandTop(contentHeight) + BAND_PAD + rowYOffset(INV_ROWS - 1) + CELL;
    }

    //  Rendering: lay the components out for this frame, then draw the tree

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        lastFont = font;
        ghostCells.clear();
        if (++refreshFrames >= REFRESH_EVERY_FRAMES && FaceReach.due(host, askedAt, Util.getMillis(), 0L)) {
            refreshFrames = 0;
            request();
        }
        if (statusFrames > 0 && --statusFrames == 0) {
            status = "";
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);

        final int editorW = width - RAIL_W;
        final int barY = y + height - BAR_H;
        final int editorY = y + TAB_H;
        final int editorH = editorBottom(height) - TAB_H;
        final boolean loaded = state != null;

        tabs.setBounds(x, y, editorW, TAB_H);
        tabs.setSelected(tab);
        // The Into row shows on the machine and multi-stage tabs, each laying it out where it goes.
        intoLabel.setVisible(false);
        intoButton.setVisible(false);
        layoutBench(x, editorY + spare(editorH, benchHeight()), editorW, loaded && tab == TAB_BENCH);
        layoutMachine(x, editorY + spare(editorH, machineHeight()), editorW, loaded && tab == TAB_MACHINE);
        layoutPipeline(g, x, editorY, editorW, editorH, loaded && tab == TAB_PIPELINE);
        if (!loaded) {
            Draw.text(g, font, GameText.resolve(LOADING), x + PAD, editorY + PAD, skin.dim());
        }
        if (bandVisible(height)) {
            renderBand(g, font, x + PAD, y + bandTop(height), PatternStudioLayout.bandLabelVisible(height));
        }
        final int railX = x + editorW;
        g.fill(railX, y, railX + RAIL_W, barY, skin.panelBg());
        g.fill(railX, y, railX + 1, barY, skin.edge());
        layoutRail(railX, y, RAIL_W, barY - y, loaded);
        g.fill(x, barY, x + width, barY + BAR_H, skin.panelBg());
        g.fill(x, barY, x + width, barY + 1, skin.edge());
        layoutBar(x, barY, width, loaded);

        root.render(g, ctx);
        collectGhostCells();
    }

    private void renderBand(final GuiGraphics g, final Font font, final int bx, final int by, final boolean label) {
        if (label) {
            Draw.text(g, font, GameText.resolve(INVENTORY), bx + 2, by - 9, skin.dim());
        }
        skin.panel(g, bx, by, BAND_W, BAND_H);
        for (int r = 0; r < INV_ROWS; r++) {
            for (int c = 0; c < INV_COLS; c++) {
                final int cx = bx + BAND_PAD + c * CELL;
                final int cy = by + BAND_PAD + rowYOffset(r);
                g.fill(cx, cy, cx + CELL - 2, cy + CELL - 2, skin.fieldBg());
                ChromeShapes.outline(g, cx, cy, CELL - 2, CELL - 2, skin.edge());
            }
        }
    }

    private String hint() {
        if (state == null) {
            return "";
        }
        return GameText.resolve(switch (tab) {
            case TAB_MACHINE -> HINT_MACHINE;
            case TAB_PIPELINE -> HINT_PIPELINE;
            default -> HINT_BENCH;
        });
    }

    /**
     * How far down an editor of {@code needs} tall starts in {@code room}.
     *
     * <p>A recipe is a fixed shape: three by three cells and a result, whatever the window is. Given
     * more room than that, it sits in the middle of it rather than in the top corner with the rest of
     * the glass empty under it.
     */
    private static int spare(final int room, final int needs) {
        return Math.max(0, (room - needs) / 2);
    }

    /** The room the bench editor asks for: its grid and the name row under it. */
    private static int benchHeight() {
        return PAD + 3 * CELL + PAD + FIELD_H + PAD;
    }

    /** The same for the machine editor, whose grids are taller. */
    private static int machineHeight() {
        return PAD + PROC_ROWS * CELL + PAD + FIELD_H + PAD;
    }

    // bench

    private void layoutBench(final int x, final int y, final int w, final boolean show) {
        final int gx = x + PAD;
        final int gy = y + PAD;
        benchGrid.place(gx, gy);
        final int ax = gx + 3 * CELL + 6;
        arrow.setBounds(ax, gy + CELL + 5, 12, 8);
        final int rx = ax + 16;
        resultCell.place(rx, gy + CELL);
        final int infoX = rx + CELL + 6;
        final int infoW = x + w - PAD - 40 - infoX;
        resultLine.setBounds(infoX, gy + 1, infoW, 8);
        benchFileLine.setBounds(infoX, gy + 11, infoW, 8);
        benchRomLine.setBounds(infoX, gy + 21, infoW, 8);
        benchClear.setBounds(x + w - PAD - 36, gy, 36, BTN_H);
        benchNames.layout(x + PAD, gy + 3 * CELL + PAD, w - PAD * 2);

        benchGrid.setVisible(show);
        resultCell.setVisible(show);
        arrow.setVisible(show);
        resultLine.setVisible(show);
        benchFileLine.setVisible(show && !benchFileText().isEmpty());
        benchRomLine.setVisible(show && state != null && state.romHasBench());
        benchClear.setVisible(show);
        benchNames.setVisible(show);
    }

    private void renderBenchCell(final GuiGraphics g, final UiContext ctx, final int index, final int cx, final int cy,
                                 final int w, final int h, final boolean hovered) {
        if (state == null || index >= state.bench().size()) {
            return;
        }
        final PatternStudioStatePayload.BenchCell cell = state.bench().get(index);
        if (cell.stack().isEmpty()) {
            return;
        }
        final ItemStack shown = cell.resolved().isEmpty() ? cell.stack() : cell.resolved();
        DesktopItems.itemWithCount(g, ctx.font(), shown, cx + 1, cy + 1, shortCount(cell.stock()));
        if (!cell.tag().isEmpty()) {
            Draw.text(g, ctx.font(), "*", cx + 2, cy + 1, ctx.skin().accent());
        }
    }

    private boolean benchCellMarked(final int index) {
        return state != null && index < state.bench().size() && !state.bench().get(index).tag().isEmpty();
    }

    private void renderResultCell(final GuiGraphics g, final UiContext ctx, final int index, final int cx, final int cy,
                                  final int w, final int h, final boolean hovered) {
        if (state == null) {
            return;
        }
        if (!state.preview().isEmpty()) {
            DesktopItems.itemWithCount(g, ctx.font(), state.preview(), cx + 1, cy + 1, null);
        } else {
            Draw.text(g, ctx.font(), "?", cx + 7, cy + 5, ctx.skin().dim());
        }
    }

    private void benchCellClicked(final int index, final int button, final boolean shift) {
        if (state == null || index >= state.bench().size()) {
            return;
        }
        final PatternStudioStatePayload.BenchCell cell = state.bench().get(index);
        if (button == 1) {
            if (!cell.stack().isEmpty()) {
                send(PatternStudioEditPayload.text(host, monitorPos, PatternStudioEditPayload.BENCH_SET_TAG, index,
                        nextTag(cell.stack(), cell.tag()), ""));
            }
        } else {
            // The server reads the carried stack itself; an empty item here means "what I carry".
            send(PatternStudioEditPayload.at(host, monitorPos,
                    carried().isEmpty() && !cell.stack().isEmpty() ? PatternStudioEditPayload.BENCH_CLEAR_CELL
                            : PatternStudioEditPayload.BENCH_SET_CELL, index));
        }
    }

    private String resultText() {
        if (state == null) {
            return "";
        }
        return state.preview().isEmpty() ? GameText.resolve(NO_RECIPE)
                : GameText.resolve(RESULT.with(state.preview().getCount(), state.preview().getHoverName().getString()));
    }

    private Label.Tone resultTone() {
        return state == null || state.preview().isEmpty() ? Label.Tone.DIM : Label.Tone.TEXT;
    }

    private String benchFileText() {
        return state == null || state.benchOpened().isEmpty() ? "" : GameText.resolve(FILE.with(state.benchOpened()));
    }

    // machine

    private void layoutMachine(final int x, final int y, final int w, final boolean show) {
        final int gx = x + PAD;
        final int gy = y + PAD;
        final int outX = x + w - PAD - PROC_COLS * CELL;
        /*
         * Inputs on the left, what the machine takes and gives in between, outputs on the right: the order reads as
         * the process, so no caption row is spent on it (the row is what lets the inventory band fit under the
         * editor). No machine is chosen: the recipe runs wherever a Crafting Interface holds it.
         */
        inGrid.place(gx, gy);
        outGrid.place(outX, gy);
        final int mx = gx + PROC_COLS * CELL + 10;
        final int mw = outX - mx - 10;
        timeoutLabel.setBounds(mx, gy + 2, 40, 8);
        timeout.setBounds(mx + 42, gy, Math.max(30, mw - 42), FIELD_H);
        // Into under the Timeout, its chooser clear of Clear; what the draft is, a row lower.
        if (show) {
            layoutInto(mx, gy + INTO_ROW, 42, Math.max(30, mw - 42 - 40));
        }
        procFlag.setBounds(mx, gy + 16 + INTO_ROW, mw - 40, 8);
        procClear.setBounds(mx + mw - 36, gy + 26, 36, BTN_H);
        procNames.layout(x + PAD, gy + PROC_ROWS * CELL + PAD, w - PAD * 2);

        inGrid.setVisible(show);
        outGrid.setVisible(show);
        timeoutLabel.setVisible(show);
        timeout.setVisible(show);
        procFlag.setVisible(show && !procFlagText().isEmpty());
        procClear.setVisible(show);
        procNames.setVisible(show);
    }

    private void renderProcCell(final GuiGraphics g, final UiContext ctx, final boolean output, final int index,
                                final int cx, final int cy) {
        if (state == null) {
            return;
        }
        final PatternStudioStatePayload.ProcCell cell = procCell(output ? state.outputs() : state.inputs(), index);
        if (cell == null) {
            return;
        }
        final String label = cell.cell().isItem() ? Long.toString(cell.cell().amount()) : shortAmount(cell.cell().amount());
        DesktopItems.data(g, ctx.font(), cell.cell().key(), cx + 1, cy + 1, label);
        if (output && cell.chance() < ProcessingPattern.FULL_CHANCE) {
            Draw.text(g, ctx.font(), cell.chance() + "%", cx + 1, cy + 1, ctx.skin().accent());
        }
        // An input kept in the machine shows the runs one lasts in the same corner, as an output its chance.
        if (!output && cell.lasts() > 1) {
            Draw.text(g, ctx.font(), "/" + cell.lasts(), cx + 1, cy + 1, ctx.skin().accent());
        }
    }

    private boolean procCellMarked(final boolean output, final int index) {
        if (state == null) {
            return false;
        }
        final PatternStudioStatePayload.ProcCell cell = procCell(output ? state.outputs() : state.inputs(), index);
        return cell != null && cell.cell().estimated();
    }

    private void procCellClicked(final boolean output, final int index, final int button, final boolean shift) {
        if (state == null) {
            return;
        }
        final PatternStudioStatePayload.ProcCell cell = procCell(output ? state.outputs() : state.inputs(), index);
        if (shift && cell != null) {
            openAmount(output, index, cell);
        } else if (button == 1) {
            if (output && cell != null) {
                send(PatternStudioEditPayload.number(host, monitorPos, PatternStudioEditPayload.PROC_SET_CHANCE,
                        index, nextChance(cell.chance())));
            }
        } else if (carried().isEmpty() && cell != null) {
            send(PatternStudioEditPayload.at(host, monitorPos,
                    output ? PatternStudioEditPayload.PROC_CLEAR_OUTPUT : PatternStudioEditPayload.PROC_CLEAR_INPUT, index));
        } else {
            send(PatternStudioEditPayload.at(host, monitorPos,
                    output ? PatternStudioEditPayload.PROC_SET_OUTPUT : PatternStudioEditPayload.PROC_SET_INPUT, index));
        }
    }

    @Nullable
    private static PatternStudioStatePayload.ProcCell procCell(final List<PatternStudioStatePayload.ProcCell> cells,
                                                              final int index) {
        for (final PatternStudioStatePayload.ProcCell c : cells) {
            if (c.index() == index) {
                return c;
            }
        }
        return null;
    }

    private String procFlagText() {
        if (state == null) {
            return "";
        }
        return state.romHasProc() ? GameText.resolve(IN_THE_ROM)
                : !state.procOpened().isEmpty() ? GameText.resolve(FILE.with(state.procOpened())) : "";
    }

    private Label.Tone procFlagTone() {
        return state != null && state.romHasProc() ? Label.Tone.ACCENT : Label.Tone.DIM;
    }

    private void commitTimeout(final String value) {
        try {
            final int ticks = Math.max(1, Integer.parseInt(value.trim()));
            send(PatternStudioEditPayload.number(host, monitorPos, PatternStudioEditPayload.PROC_SET_TIMEOUT, 0, ticks));
        } catch (final NumberFormatException ignored) {
            // The next refresh from the server puts the real timeout back in the field.
        }
    }

    // where Load puts a machine or pipeline recipe

    /* The Into row at {@code x, y}: its word, then the chooser {@code labelW} on, {@code chooserW} wide. */
    private void layoutInto(final int x, final int y, final int labelW, final int chooserW) {
        final boolean computer = state != null && state.craftingComputer();
        intoLabel.setBounds(x, y + 2, labelW - 2, 8);
        intoButton.setBounds(x + labelW, y, chooserW, BTN_H);
        intoLabel.setVisible(computer);
        intoButton.setVisible(computer);
        intoButton.setEnabled(computer && !state.places().isEmpty());
    }

    /* The interface chosen, its name cut to the chooser rather than the caret after it; the first with room else. */
    private String intoText() {
        final String where = into.isEmpty() ? GameText.resolve(FIRST_WITH_ROOM) : intoName;
        if (lastFont == null) {
            return GameText.resolve(INTO_CHOICE.with(Text.literal(where)));
        }
        final int room = intoButton.width() - CHOOSER_EDGES
                - lastFont.width(GameText.resolve(INTO_CHOICE.with(Text.EMPTY)));
        return GameText.resolve(INTO_CHOICE.with(Text.literal(Texts.clip(lastFont, where, room))));
    }

    private void openIntoPicker() {
        intoList.setScroll(0);
        if (lastFont != null) {
            intoPicker.setPreferredSize(intoPickerWidth(lastFont),
                    PICKER_TITLE_H + intoChoices().size() * ROW_H + PAD);
        }
        intoPicker.open();
        intoPicker.placeIn(lastX, lastY, lastW, lastH);
    }

    /* The first with room (-1), then each interface the computer drives by its number in the state. */
    private List<Integer> intoChoices() {
        final List<Integer> out = new ArrayList<>();
        out.add(-1);
        if (state != null) {
            for (int i = 0; i < state.places().size(); i++) {
                out.add(i);
            }
        }
        return out;
    }

    private String intoChoiceName(final int choice) {
        return choice < 0 ? GameText.resolve(FIRST_WITH_ROOM) : GameText.resolve(state.places().get(choice).name());
    }

    private String intoChoiceCount(final int choice) {
        final PatternStudioStatePayload.Place place = state.places().get(choice);
        return GameText.resolve(PLACE_COUNT.with(place.used(), place.capacity()));
    }

    /* As wide as its longest interface and count, so no name is cut; never narrower than the rest of the desktop's. */
    private int intoPickerWidth(final Font font) {
        int widest = 0;
        for (final int choice : intoChoices()) {
            final int count = choice < 0 ? 0 : font.width(intoChoiceCount(choice)) + PICKER_GAP;
            widest = Math.max(widest, font.width(intoChoiceName(choice)) + count);
        }
        return Math.max(PICKER_MIN_W, widest + PICKER_ROOM);
    }

    private void renderIntoRow(final GuiGraphics g, final UiContext ctx, final Integer choice, final int index,
                               final int x, final int y, final int w, final int h, final boolean hovered,
                               final boolean selected) {
        final boolean current = choice < 0 ? into.isEmpty() : state.places().get(choice).id().equals(into);
        ctx.skin().listRow(g, x, y, w, h, hovered, current);
        // The interface on the left, how full it is on the right in the dim ink, as the Crafting Manager shows it.
        final String count = choice < 0 ? "" : intoChoiceCount(choice);
        final int countW = count.isEmpty() ? 0 : ctx.font().width(count) + PICKER_GAP;
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), intoChoiceName(choice), w - 6 - countW), x + 3, y + 2,
                ctx.skin().listRowText(current));
        if (!count.isEmpty()) {
            Draw.text(g, ctx.font(), count, x + w - 3 - ctx.font().width(count), y + 2, ctx.skin().dim());
        }
    }

    private void intoClicked(final int index, final int button, final double mx, final double my) {
        final List<Integer> choices = intoChoices();
        if (button != 0 || index < 0 || index >= choices.size()) {
            return;
        }
        final int choice = choices.get(index);
        into = choice < 0 ? "" : state.places().get(choice).id();
        intoName = choice < 0 ? "" : intoChoiceName(choice);
        intoPicker.close();
    }

    /* Load: a bench recipe into a card's ROM, a machine or pipeline recipe into the interface chosen. */
    private void loadIntoChosen() {
        commitEdits();
        send(PatternStudioEditPayload.text(host, monitorPos, PatternStudioEditPayload.LOAD_INTO_ROM, tab,
                tab == TAB_BENCH ? "" : into, ""));
    }

    // multi-stage

    private int pipelineListH(final int h) {
        return Math.max(ROW_H * 2, h - PAD * 2 - FIELD_H - BTN_H - 6);
    }

    private void layoutPipeline(final GuiGraphics g, final int x, final int y, final int w, final int h, final boolean show) {
        final int lx = x + PAD;
        final int ly = y + PAD;
        final int listH = pipelineListH(h);
        final int listW = w - PAD * 2;
        if (show) {
            skin.panel(g, lx, ly, listW, listH);
        }
        stageList.setBounds(lx, ly, listW, listH);
        noStages.setBounds(lx + 4, ly + 3, listW - 8, 8);
        final int by = ly + listH + 3;
        addBench.setBounds(lx, by, 66, BTN_H);
        addMachine.setBounds(lx + 69, by, 66, BTN_H);
        removeStage.setBounds(lx + 138, by, 50, BTN_H);
        removeStage.setEnabled(stageList.selected() >= 0);
        // Into beside the stage buttons; "Loaded" at the row's end once an interface holds the pipeline.
        final int intoX = lx + 138 + 50 + 4;
        final int right = x + w - PAD;
        if (show) {
            layoutInto(intoX, by, INTO_LABEL_W, Math.max(30, right - intoX - INTO_LABEL_W - 50));
        }
        pipeRom.setBounds(right - 46, by + 2, 46, 8);
        pipeNames.layout(lx, by + BTN_H + 3, listW);

        final boolean empty = state == null || state.stages().isEmpty();
        stageList.setVisible(show);
        noStages.setVisible(show && empty);
        addBench.setVisible(show);
        addMachine.setVisible(show);
        removeStage.setVisible(show);
        pipeRom.setVisible(show && state != null && state.romHasPipe());
        pipeNames.setVisible(show);
    }

    private List<PatternStudioStatePayload.Stage> stages() {
        return state == null ? List.of() : state.stages();
    }

    private void renderStageRow(final GuiGraphics g, final UiContext ctx, final PatternStudioStatePayload.Stage s,
                                final int index, final int x, final int y, final int w, final int h,
                                final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final String text = GameText.resolve((s.bench() ? STAGE_BENCH : STAGE_MACHINE).with(index + 1, s.label()));
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), text, w - 6), x + 3, y + 2, ctx.skin().listRowText(selected));
    }

    private void removeSelectedStage() {
        final int selected = stageList.selected();
        if (selected >= 0) {
            send(PatternStudioEditPayload.at(host, monitorPos, PatternStudioEditPayload.PIPE_REMOVE, selected));
            stageList.setSelected(-1);
        }
    }

    // rail

    /**
     * A cell the last frame drew, as a desktop-local rectangle with what a dropped item does there:
     * {@code kind} 0 is a bench cell, 1 a machine input, 2 a machine output; {@code index} the cell.
     */
    public record GhostCell(int x, int y, int w, int h, int kind, int index) {
    }

    private record FileRow(String driveKey, String label, boolean header, String file) {
    }

    /** A flat list of the rail's file rows: drive headers and files, for drawing and clicking. */
    private List<FileRow> fileRows() {
        return fileRows;
    }

    private List<FileRow> buildFileRows() {
        final List<FileRow> rows = new ArrayList<>();
        if (state == null) {
            return rows;
        }
        for (final PatternStudioStatePayload.Drive d : state.drives()) {
            rows.add(new FileRow(d.key(), GameText.resolve(d.label()), true, ""));
            for (final String f : d.files()) {
                rows.add(new FileRow(d.key(), f, false, f));
            }
        }
        return rows;
    }

    private void layoutRail(final int rx, final int ry, final int rw, final int rh, final boolean loaded) {
        railTabs.setBounds(rx + 1, ry + 1, rw - 2, RAIL_TAB_H);
        railTabs.setSelected(rail);
        final int top = ry + RAIL_TAB_H + 3;
        final int listH = rh - (top - ry) - 2;
        final int cx = rx + 2;
        final int cw = rw - 4;
        final boolean files = loaded && rail == RAIL_FILES;
        final boolean encoder = loaded && rail == RAIL_ENCODER;
        final boolean hasRows = files && !fileRows().isEmpty();

        fileList.setBounds(cx, top, cw, Math.max(ROW_H, listH - ROW_H));
        noDrives.setBounds(cx + 2, top + 2, cw - 4, 8);
        railHint.setBounds(cx + 2, top + listH - 9, cw - 4, 8);
        fileList.setVisible(hasRows);
        noDrives.setVisible(files && !hasRows);
        railHint.setVisible(hasRows);

        final boolean linked = encoder && state.encoder().linked();
        encLine1.setBounds(cx + 2, top + 2, cw - 4, 8);
        encLine2.setBounds(cx + 2, top + 12, cw - 4, 8);
        encLine3.setBounds(cx + 2, top + 22, cw - 4, 8);
        encProgress.setBounds(cx + 2, top + 32, cw - 4, 6);
        encQueued.setBounds(cx + 2, top + 41, cw - 4, 8);
        final int halfW = (cw - 6) / 2;
        encCancel.setBounds(cx + 2, top + 53, halfW, BTN_H);
        encEject.setBounds(cx + 2 + halfW + 2, top + 53, halfW, BTN_H);
        encLine1.setVisible(encoder);
        encLine2.setVisible(encoder);
        encLine3.setVisible(encoder);
        encProgress.setVisible(linked);
        encQueued.setVisible(linked);
        encCancel.setVisible(linked);
        encEject.setVisible(linked);
        if (linked) {
            final PatternStudioStatePayload.Encoder e = state.encoder();
            encCancel.setEnabled(e.busy() || e.queued() > 0);
            encEject.setEnabled(!e.media().isEmpty() && !e.busy());
        }
    }

    private void renderFileRow(final GuiGraphics g, final UiContext ctx, final FileRow r, final int index, final int x,
                               final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        if (r.header()) {
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), r.label(), w - 4), x + 2, y + 2, ctx.skin().dim());
            return;
        }
        ctx.skin().listRow(g, x, y, w, h, hovered, false);
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), "  " + r.label(), w - 4), x + 2, y + 2,
                ctx.skin().listRowText(false));
    }

    private void fileRowClicked(final int index, final int button, final double mx, final double my) {
        final List<FileRow> rows = fileRows();
        if (button != 0 || index < 0 || index >= rows.size() || rows.get(index).header()) {
            return;
        }
        final FileRow r = rows.get(index);
        final int action = tab == TAB_PIPELINE ? PatternStudioEditPayload.PIPE_ADD_FILE : PatternStudioEditPayload.OPEN_FILE;
        send(PatternStudioEditPayload.text(host, monitorPos, action, 0, r.driveKey(), r.file()));
    }

    private String railHintText() {
        return GameText.resolve(tab == TAB_PIPELINE ? CLICK_ADDS_STAGE : CLICK_OPENS_FILE);
    }

    @Nullable
    private PatternStudioStatePayload.Encoder encoder() {
        return state == null ? null : state.encoder();
    }

    private String encoderLine1() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return GameText.resolve(e != null && e.linked() ? ENCODER_OF_ERA.with(e.era()) : NO_ENCODER.text());
    }

    private Label.Tone encoderLine1Tone() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return e != null && e.linked() ? Label.Tone.TEXT : Label.Tone.DIM;
    }

    private String encoderLine2() {
        final PatternStudioStatePayload.Encoder e = encoder();
        if (e == null || !e.linked()) {
            return GameText.resolve(RUN_CABLE);
        }
        return GameText.resolve(e.media().isEmpty() ? BAY_EMPTY.text() : BAY.with(e.media()));
    }

    private Label.Tone encoderLine2Tone() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return e != null && e.linked() && !e.media().isEmpty() ? Label.Tone.TEXT : Label.Tone.DIM;
    }

    private String encoderLine3() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return GameText.resolve(e != null && e.linked() ? e.status() : TO_ENCODER.text());
    }

    private Label.Tone encoderLine3Tone() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return e != null && e.linked() ? Label.Tone.TEXT : Label.Tone.DIM;
    }

    private int encoderLine3Color() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return e != null && e.linked() && e.error() ? PALETTE.get().encoderError() : 0;
    }

    private int encoderProgress() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return e == null ? 0 : e.progress();
    }

    private String encoderQueued() {
        final PatternStudioStatePayload.Encoder e = encoder();
        return GameText.resolve(QUEUED.with(e == null ? 0 : e.queued()));
    }

    // action bar

    private void layoutBar(final int x, final int barY, final int width, final boolean loaded) {
        final boolean complete = draftComplete();
        burn.setEnabled(loaded && complete && state.encoder().linked());
        saveDisk.setEnabled(loaded && complete);
        loadRom.setEnabled(loaded && complete && state.craftingComputer() && state.hasCard() && !loadedWhereChosen());
        final FlowLayout row = FlowLayout.row(x + PAD, barY + (BAR_H - BTN_H) / 2 + 1, PAD);
        row.place(burn, BAR_BTN_W, BTN_H);
        row.place(saveDisk, BAR_BTN_W, BTN_H);
        row.place(loadRom, BAR_BTN_W, BTN_H);
        burn.setVisible(loaded);
        saveDisk.setVisible(loaded);
        loadRom.setVisible(loaded);
        final int sx = loaded ? row.x() + PAD : x + PAD;
        statusLine.setBounds(sx, barY + (BAR_H - 8) / 2 + 1, x + width - sx - PAD, 8);
    }

    private void barAction(final int action) {
        commitEdits();
        send(PatternStudioEditPayload.at(host, monitorPos, action, tab));
    }

    /*
     * Takes the keyboard from whatever field holds it, so a name, a note or a timeout typed and not yet entered goes to
     * the computer before the action that follows: a field commits what it holds when it loses the keyboard, and a
     * button acts before the click moves the keyboard. Burn then writes the timeout just typed, and Clear clears it.
     */
    private void commitEdits() {
        root.focus(null);
    }

    private boolean draftComplete() {
        if (state == null) {
            return false;
        }
        return switch (tab) {
            case TAB_MACHINE -> !state.inputs().isEmpty() && !state.outputs().isEmpty();
            case TAB_PIPELINE -> !state.stages().isEmpty();
            default -> !state.preview().isEmpty();
        };
    }

    private boolean draftInRom() {
        if (state == null) {
            return false;
        }
        return tab == TAB_BENCH ? state.romHasBench() : tab == TAB_MACHINE ? state.romHasProc() : state.romHasPipe();
    }

    private String loadRomLabel() {
        return GameText.resolve(loadedWhereChosen() ? IN_ROM : LOAD_ROM);
    }

    /*
     * Whether the draft is loaded where Load would put it: in the card's ROM, for a bench recipe; for a machine's or a
     * pipeline's, anywhere, while the first interface with room is chosen. An interface chosen by name takes another
     * copy of a recipe another one holds, so two machines share its step; one that holds it already refuses it.
     */
    private boolean loadedWhereChosen() {
        return draftInRom() && (tab == TAB_BENCH || into.isEmpty());
    }

    private String statusText() {
        return !status.isEmpty() ? status : hint();
    }

    private Label.Tone statusTone() {
        return status.isEmpty() ? Label.Tone.DIM : Label.Tone.TEXT;
    }

    // popups

    @Override
    public boolean modalActive() {
        return amountPopup.isOpen() || intoPicker.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, 0f);
        if (amountPopup.isOpen()) {
            amountPopup.renderIn(g, ctx, x, y, width, height);
        }
        if (intoPicker.isOpen()) {
            intoPicker.renderIn(g, ctx, x, y, width, height);
        }
    }

    private String amountTitle() {
        return GameText.resolve(amountForOutput ? OUTPUT_AMOUNT : INPUT_AMOUNT);
    }

    private void layoutAmountPopup(final Popup p) {
        amount.setBounds(p.x() + 5, p.y() + 18, p.width() - 10, BTN_H);
        // An input also says how many runs one of it lasts, and an output how likely it comes, in the same place.
        final boolean input = !amountForOutput;
        lastsLabel.setVisible(input);
        lasts.setVisible(input);
        keptHint.setVisible(input);
        chanceLabel.setVisible(!input);
        chance.setVisible(!input);
        lastsLabel.setBounds(p.x() + 5, p.y() + 34, p.width() - 10, ROW_H);
        lasts.setBounds(p.x() + 5, p.y() + 45, p.width() - 10, BTN_H);
        keptHint.setBounds(p.x() + 5, p.y() + 61, p.width() - 10, ROW_H);
        chanceLabel.setBounds(p.x() + 5, p.y() + 34, p.width() - 10, ROW_H);
        chance.setBounds(p.x() + 5, p.y() + 45, p.width() - 10, BTN_H);
        amountClear.setBounds(p.x() + 5, p.bottom() - BTN_H - 5, 44, BTN_H);
        amountDone.setBounds(p.right() - 49, p.bottom() - BTN_H - 5, 44, BTN_H);
    }

    private void openAmount(final boolean output, final int index, final PatternStudioStatePayload.ProcCell cell) {
        amountForOutput = output;
        amountCell = index;
        amount.setAmount(cell.cell().amount());
        lasts.setAmount(cell.lasts());
        chance.setAmount(cell.chance());
        amountPopup.setPreferredSize(AMOUNT_POPUP_W, output ? CHANCE_POPUP_H : LASTING_POPUP_H);
        amountPopup.open();
        amountPopup.placeIn(lastX, lastY, lastW, lastH);
        // The amount opens selected: digits typed straight away replace it.
        amountPopup.focus(amount);
        amount.editAmount();
    }

    private void commitAmount(final long value) {
        send(PatternStudioEditPayload.number(host, monitorPos,
                amountForOutput ? PatternStudioEditPayload.PROC_SET_OUTPUT_AMOUNT : PatternStudioEditPayload.PROC_SET_INPUT_AMOUNT,
                amountCell, value));
        if (!amountForOutput && value > 0) {
            send(PatternStudioEditPayload.number(host, monitorPos, PatternStudioEditPayload.PROC_SET_INPUT_LASTS,
                    amountCell, lasts.amount()));
        }
        if (amountForOutput && value > 0) {
            send(PatternStudioEditPayload.number(host, monitorPos, PatternStudioEditPayload.PROC_SET_CHANCE,
                    amountCell, chance.amount()));
        }
        amountPopup.close();
    }

    //  Input: everything goes to the open popup, or else to the content tree

    private Panel inputTarget() {
        if (amountPopup.isOpen()) {
            return amountPopup;
        }
        if (intoPicker.isOpen()) {
            return intoPicker;
        }
        return root;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (state == null) {
            return;
        }
        inputTarget().mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        inputTarget().mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return inputTarget().mouseScrolled(lastMouseX, lastMouseY, delta);
    }

    /** The amount it asks for takes typing, and so do its fields. */
    @Override
    public boolean takesTyping() {
        return amountPopup.isOpen() || IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return inputTarget().charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return inputTarget().keyPressed(key, scanCode, modifiers);
    }

    //  Tooltips

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY) {
        if (state == null || modalActive()) {
            return;
        }
        for (final GhostCell c : ghostCells) {
            if (!in(mouseX, mouseY, c.x(), c.y(), c.w(), c.h())) {
                continue;
            }
            final List<Component> lines = new ArrayList<>();
            if (c.kind() == 0) {
                final PatternStudioStatePayload.BenchCell cell = state.bench().get(c.index());
                if (cell.stack().isEmpty()) {
                    return;
                }
                lines.add(cell.stack().getHoverName());
                if (!cell.tag().isEmpty()) {
                    lines.add(GameText.component(ANY_TAG.with(cell.tag())).withStyle(ChatFormatting.AQUA));
                    if (!cell.resolved().isEmpty()) {
                        lines.add(GameText.component(
                                        NETWORK_WOULD_USE.with(GameText.of(cell.resolved().getHoverName())))
                                .withStyle(ChatFormatting.GRAY));
                    }
                }
                lines.add(GameText.component(IN_STOCK.with(cell.stock())).withStyle(ChatFormatting.GRAY));
            } else {
                final PatternStudioStatePayload.ProcCell cell = procCell(
                        c.kind() == 2 ? state.outputs() : state.inputs(), c.index());
                if (cell == null) {
                    return;
                }
                lines.add(cell.cell().key().displayName());
                final String each = amountLabel(cell.cell().key(), cell.cell().amount());
                if (c.kind() == 1 && cell.lasts() > 1) {
                    lines.add(GameText.component(LASTS.with(each, cell.lasts())).withStyle(ChatFormatting.GRAY));
                    lines.add(GameText.component(KEPT).withStyle(ChatFormatting.GRAY));
                } else {
                    lines.add(GameText.component((cell.cell().estimated() ? PER_RUN_ESTIMATED : PER_RUN).with(each))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (c.kind() == 2 && cell.chance() < ProcessingPattern.FULL_CHANCE) {
                    lines.add(GameText.component(CHANCE.with(cell.chance() + "%")).withStyle(ChatFormatting.GRAY));
                }
                lines.add(GameText.component(IN_STOCK.with(amountLabel(cell.cell().key(), cell.stock())))
                        .withStyle(ChatFormatting.GRAY));
            }
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
    }

    /** The draft's cell under the cursor, as a recipe viewer looks it up for its recipes and its uses. */
    @Override
    @Nullable
    public StorageKey keyAt(final int mouseX, final int mouseY) {
        if (state == null || modalActive()) {
            return null;
        }
        for (final GhostCell c : ghostCells) {
            if (!in(mouseX, mouseY, c.x(), c.y(), c.w(), c.h())) {
                continue;
            }
            if (c.kind() == 0) {
                final ItemStack stack = state.bench().get(c.index()).stack();
                return stack.isEmpty() ? null : StorageKey.of(stack);
            }
            final PatternStudioStatePayload.ProcCell cell = procCell(
                    c.kind() == 2 ? state.outputs() : state.inputs(), c.index());
            return cell == null ? null : cell.cell().key();
        }
        return null;
    }

    /** Records where this frame's ghost cells are, for the tooltips and the recipe viewer's drop. */
    private void collectGhostCells() {
        if (state == null) {
            return;
        }
        if (tab == TAB_BENCH) {
            for (int i = 0; i < 9; i++) {
                final int[] r = benchGrid.cellRect(i);
                if (r != null) {
                    ghostCells.add(new GhostCell(r[0], r[1], r[2], r[3], 0, i));
                }
            }
        } else if (tab == TAB_MACHINE) {
            collectGridCells(inGrid, 1);
            collectGridCells(outGrid, 2);
        }
    }

    private void collectGridCells(final CellGrid grid, final int kind) {
        for (int row = 0; row < PROC_ROWS; row++) {
            for (int col = 0; col < PROC_COLS; col++) {
                final int index = (grid.scroll() + row) * PROC_COLS + col;
                final int[] r = grid.cellRect(index);
                if (r != null) {
                    ghostCells.add(new GhostCell(r[0], r[1], r[2], r[3], kind, index));
                }
            }
        }
    }

    //  Helpers

    /** The name and note of a draft on one row: the name takes two fifths, the note the rest. */
    private final class NameNoteRow extends Panel {
        private final int action;
        private final Label nameLabel = add(new Label(GameText.resolve(NAME), Label.Tone.DIM));
        private final TextField name = add(new TextField(PatternStudioStatePayload.MAX_NAME).setOnCommit(v -> sendNames()));
        private final Label noteLabel = add(new Label(GameText.resolve(NOTE), Label.Tone.DIM));
        private final TextField note = add(new TextField(PatternStudioStatePayload.MAX_NOTE).setOnCommit(v -> sendNames()));

        private NameNoteRow(final int action) {
            this.action = action;
        }

        private void sync(final String nameValue, final String noteValue) {
            name.sync(nameValue);
            note.sync(noteValue);
        }

        private void layout(final int x, final int y, final int w) {
            setBounds(x, y, w, FIELD_H);
            final int nameW = (w - NAME_LABEL_W * 2) * 2 / 5;
            nameLabel.setBounds(x, y + 2, NAME_LABEL_W, 8);
            name.setBounds(x + NAME_LABEL_W, y, nameW, FIELD_H);
            final int noteX = x + NAME_LABEL_W + nameW + NAME_LABEL_W;
            noteLabel.setBounds(noteX - NAME_LABEL_W + 2, y + 2, NAME_LABEL_W - 2, 8);
            note.setBounds(noteX, y, x + w - noteX, FIELD_H);
        }

        private void sendNames() {
            send(PatternStudioEditPayload.text(host, monitorPos, action, 0, name.value(), note.value()));
        }
    }

    private static boolean in(final int mx, final int my, final int x, final int y, final int w, final int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static ItemStack carried() {
        final var mc = Minecraft.getInstance();
        return mc.player == null ? ItemStack.EMPTY : mc.player.containerMenu.getCarried();
    }

    private static int nextChance(final int current) {
        for (int i = 0; i < CHANCE_STEPS.length; i++) {
            if (CHANCE_STEPS[i] == current) {
                return CHANCE_STEPS[(i + 1) % CHANCE_STEPS.length];
            }
        }
        return CHANCE_STEPS[0];
    }

    /** The tag after {@code current} among the item's tags, in name order; back to exact after the last. */
    static String nextTag(final ItemStack stack, final String current) {
        final List<String> tags = new ArrayList<>();
        stack.getItemHolder().tags().forEach(t -> tags.add(t.location().toString()));
        tags.sort(String::compareTo);
        if (tags.isEmpty()) {
            return "";
        }
        if (current.isEmpty()) {
            return tags.get(0);
        }
        final int i = tags.indexOf(current);
        return i < 0 || i + 1 >= tags.size() ? "" : tags.get(i + 1);
    }

    private static String amountLabel(final StorageKey key, final long amount) {
        return GameText.resolve((key.isItem() ? (amount == 1 ? ITEM : ITEMS) : MILLIBUCKETS).with(amount));
    }

    @Nullable
    private static String shortCount(final long n) {
        if (n <= 0) {
            return "0";
        }
        if (n >= 1_000_000L) {
            return String.format(Locale.ROOT, "%.1fM", n / 1_000_000.0);
        }
        if (n >= 10_000L) {
            return (n / 1000) + "k";
        }
        if (n >= 1_000L) {
            return String.format(Locale.ROOT, "%.1fk", n / 1000.0);
        }
        return Long.toString(n);
    }

    private static String shortAmount(final long mb) {
        if (mb >= 1000L && mb % 1000L == 0L) {
            return (mb / 1000L) + "B";
        }
        return shortCount(mb);
    }

    //  Inspection (client tests): content-local centres of the controls, from the last frame's layout

    public boolean isLoaded() {
        return state != null;
    }

    @Nullable
    public PatternStudioStatePayload state() {
        return state;
    }

    public String status() {
        return status;
    }

    public boolean isAmountPopupOpen() {
        return amountPopup.isOpen();
    }

    /** Opens the amount popup on a processing cell that holds something, as Shift and a click on it do. */
    public void openAmountFor(final boolean output, final int index) {
        final PatternStudioStatePayload.ProcCell cell =
                state == null ? null : procCell(output ? state.outputs() : state.inputs(), index);
        if (cell != null) {
            openAmount(output, index, cell);
        }
    }

    /** The amount the popup holds now, what is being typed into it included. */
    public long popupAmount() {
        return amount.amount();
    }

    /** The centre of the amount popup's Done. */
    public int[] amountDoneCenter() {
        return local(amountDone.center());
    }

    /** The chance an output's popup holds now, in percent, what is being typed into it included. */
    public long popupChance() {
        return chance.amount();
    }

    /** The centre of an output's popup's chance field. */
    public int[] chanceFieldCenter() {
        return local(chance.center());
    }

    public int railTab() {
        return rail;
    }

    private int[] local(final int[] c) {
        return new int[] {c[0] - lastX, c[1] - lastY};
    }

    /** The centre of editor tab {@code t} (0 bench, 1 machine, 2 multi-stage). */
    public int[] tabCenter(final int t) {
        return local(tabs.tabCenter(t));
    }

    /** The centre of rail tab {@code t} (0 files, 1 encoder). */
    public int[] railTabCenter(final int t) {
        return local(railTabs.tabCenter(t));
    }

    /** The centre of rail list row {@code row} among the visible rows of the Files rail. */
    public int[] railRowCenter(final int row) {
        return local(fileList.rowCenter(fileList.scroll() + row));
    }

    /** The centre of bar button {@code i} (0 burn, 1 save to disk, 2 load into the ROM). */
    public int[] barButtonCenter(final int i) {
        return local((i == 0 ? burn : i == 1 ? saveDisk : loadRom).center());
    }

    /** The centre of bench cell {@code index} (0..8). */
    public int[] benchCellCenter(final int index) {
        return local(benchGrid.cellCenter(index));
    }

    /** The centre of machine input ({@code output == false}) or output cell {@code index} among the visible rows. */
    public int[] procCellCenter(final boolean output, final int index) {
        return local((output ? outGrid : inGrid).cellCenter(index));
    }

    /** The centre of the timeout field. */
    public int[] timeoutFieldCenter() {
        return local(timeout.center());
    }

    /** Whether the window has drawn the machine draft's timeout field where it now stands. */
    public boolean timeoutFieldShown() {
        return timeout.visible();
    }

    /** The centre of pipeline button {@code i} (0 add bench, 1 add machine, 2 remove). */
    public int[] pipelineButtonCenter(final int i) {
        return local((i == 0 ? addBench : i == 1 ? addMachine : removeStage).center());
    }

    /** The centre of inventory band slot {@code index} (rows 0-2 main inventory, row 3 hotbar). */
    public int[] inventoryBandSlotCenter(final int index) {
        return new int[] {invCellContentX(index % INV_COLS, lastW, lastH) + CELL / 2,
                invCellContentY(index / INV_COLS, lastW, lastH) + CELL / 2};
    }

    /** Whether the inventory band was drawn on the last frame (a window tall enough to hold it). */
    public boolean bandShown() {
        return bandVisible(lastH);
    }

    /** This app's own colours: the encoder's error indicator. */
    private record Colours(int encoderError) {
    }
}
