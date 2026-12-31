/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.CraftManagerStatePayload;
import dev.jstech.computers.operation.payload.CraftManagerStatePayload.WireInterface;
import dev.jstech.computers.operation.payload.CraftManagerStatePayload.WirePlace;
import dev.jstech.computers.operation.payload.CraftManagerStatePayload.WireRomEntry;
import dev.jstech.computers.operation.payload.DownloadToMediaPayload;
import dev.jstech.computers.operation.payload.LoadFromMediaPayload;
import dev.jstech.computers.operation.payload.MoveCraftPayload;
import dev.jstech.computers.operation.payload.RemoveRomCraftPayload;
import dev.jstech.computers.operation.payload.RequestCraftManagerPayload;
import dev.jstech.computers.operation.payload.SetCraftInterfacePayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.SearchField;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static dev.jstech.computers.client.os.CraftingManagerTexts.BENCH_RECIPES;
import static dev.jstech.computers.client.os.CraftingManagerTexts.CABLE_CUT;
import static dev.jstech.computers.client.os.CraftingManagerTexts.CARDS;
import static dev.jstech.computers.client.os.CraftingManagerTexts.CARD_LINE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.CARD_REQUIRED;
import static dev.jstech.computers.client.os.CraftingManagerTexts.CARD_REQUIRED_TO_MANAGE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.DOWNLOAD;
import static dev.jstech.computers.client.os.CraftingManagerTexts.EXCLUSIVE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.FIRST_WITH_ROOM;
import static dev.jstech.computers.client.os.CraftingManagerTexts.HINT;
import static dev.jstech.computers.client.os.CraftingManagerTexts.IDLE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.INTERFACES_TAB;
import static dev.jstech.computers.client.os.CraftingManagerTexts.INTERFACE_COLUMN;
import static dev.jstech.computers.client.os.CraftingManagerTexts.INTO;
import static dev.jstech.computers.client.os.CraftingManagerTexts.JOBS_AUTO;
import static dev.jstech.computers.client.os.CraftingManagerTexts.JOBS_COLUMN;
import static dev.jstech.computers.client.os.CraftingManagerTexts.KIND_NOTE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.LOAD;
import static dev.jstech.computers.client.os.CraftingManagerTexts.LOAD_ALL;
import static dev.jstech.computers.client.os.CraftingManagerTexts.MODE_COLUMN;
import static dev.jstech.computers.client.os.CraftingManagerTexts.MOVE_TO;
import static dev.jstech.computers.client.os.CraftingManagerTexts.NOT_EXCLUSIVE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.NO_INTERFACES;
import static dev.jstech.computers.client.os.CraftingManagerTexts.NO_MACHINE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.NO_RECIPES;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PATTERNS;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PATTERNS_COLUMN;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PAUSE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PAUSED;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PICKED_NOTE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PICK_MOVE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PICK_PLACE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.PLACE_COUNT;
import static dev.jstech.computers.client.os.CraftingManagerTexts.RECIPES_TAB;
import static dev.jstech.computers.client.os.CraftingManagerTexts.REMOVE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.RESUME;
import static dev.jstech.computers.client.os.CraftingManagerTexts.SEARCH_RECIPES;
import static dev.jstech.computers.client.os.CraftingManagerTexts.STATE_COLUMN;
import static dev.jstech.computers.client.os.CraftingManagerTexts.SUMMARY;
import static dev.jstech.computers.client.os.CraftingManagerTexts.SUMMARY_ONE;
import static dev.jstech.computers.client.os.CraftingManagerTexts.THIS_COMPUTER;
import static dev.jstech.computers.client.os.CraftingManagerTexts.WAITING;

/**
 * The Crafting Manager desktop app: moves {@code .craft} recipe files between a disk the computer reads (its own, or
 * a removable medium in a linked drive) and the places a Crafting Computer keeps recipes in, and sets the interfaces
 * it drives.
 *
 * <p>Recipes: the left pane ({@link CraftSourcePane}) lists a folder of the disk chosen; the right pane lists what the
 * computer keeps, by place: the ROM of each Crafting Card with its bench recipes, then each Crafting Interface it
 * drives with its processing and pipeline recipes. Load puts a selection into the place chosen in "into" (or the first
 * with room of the right kind), Move to takes a recipe to another place, Download writes recipes into the folder
 * shown and Remove takes them out. Interfaces: each interface with its machine, how full it is, its mode, what it is doing and
 * its most jobs, which can be set there, and the cards with how many interfaces each drives and its ROM. Every action
 * needs a Crafting Card; without one the app shows a banner and disables the buttons.
 */
@PaletteHolder
public final class CraftingManagerApp implements IDesktopApp {

    private final IHostAddress host;
    private OsSkin skin = OsSkin.fallback();
    private List<WirePlace> places = List.of();
    private List<WireInterface> interfaces = List.of();
    private int budget;
    private int waiting;
    private boolean hasCard;
    private boolean loaded;
    private String status = "";
    /** Whether the status line reports something the player has to act on, which is drawn as a warning. */
    private boolean statusWarns;
    /* Whether the crafting cable runs on past what the computer follows, which the status line warns of. */
    private boolean cableCut;
    private int tab;
    /* Where Load puts what it loads: a place's number, or -1 for the first with room. */
    private int into = -1;
    /* Whether the place picker that is open chooses where Load goes or where the selection moves. */
    private boolean pickingMove;
    /* The refs of the selected recipes. */
    private final Set<Integer> selectedRefs = new LinkedHashSet<>();
    private int lastMouseX;
    private int lastMouseY;
    private int lastW;
    /* The font the window was last drawn with, which the place picker is sized by; none before the first frame. */
    @Nullable
    private Font lastFont;
    /*
     * Frames since the state was last asked for. The window outlives the screen it was opened on (a machine's open
     * windows come back with their program instances when the monitor is entered again), so the state is re-asked for
     * while the window is shown, not only when it is created: a disc put in the drive after the window opened must
     * show up on its own.
     */
    private int refreshFrames;
    private long askedAt;
    private final Panel root = new Panel();
    private final TabStrip tabs;
    private final Label warnLabel;
    /* The disk recipe files come from and go to, and the folder of it shown. */
    private final CraftSourcePane source;
    private final Label romHeader;
    /* Narrows the places list to the recipes whose name, or whose place's name, holds what is typed. */
    private final SearchField search;
    private final ListView<Row> placeList;
    private final Label placesEmpty;
    private final Label statusLabel;
    private final Button loadButton;
    private final Button intoButton;
    private final Button loadAllButton;
    private final Button downloadButton;
    private final Button removeButton;
    private final Button moveButton;
    private final Popup placePicker;
    private final ListView<Integer> pickerList;
    private final Label noCardLabel;
    private final Label noInterfacesLabel;
    private final Label summaryLabel;
    private final ColumnHeader interfaceColumns;
    private final ListView<WireInterface> interfaceList;
    private final Label cardsHeader;
    private final ListView<WirePlace> cardList;
    private final Label waitingLabel;
    private final Label hintLabel;

    /** The card-required warning's band and ink, and the states' colours, {@code jsc:app/crafting_manager}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/crafting_manager",
            new Colours(0xFFFCE3A1, 0xFF6B4E00, 0xFF2EA043, 0xFFC98A10, 0xFFD1495B));
    private static final int PAD = 5;
    private static final int HEADER_H = 12;
    private static final int ROW_H = 11;
    private static final int BTN_H = 13;
    private static final int BAR_H = BTN_H + PAD * 2;
    private static final int TAB_H = 13;
    private static final int I_ROW_H = 14;
    private static final int MOST_JOBS = 16;
    private static final int REFRESH_EVERY_FRAMES = 40;
    /*
     * Where each column of the Interfaces tab starts, as a share of the window's width: the interface, called by the
     * machine it feeds, its patterns, mode, state and jobs, then its pause button; each wide enough for its head.
     */
    private static final double[] COLUMNS = {0.0, 0.28, 0.42, 0.61, 0.81, 0.88};
    private static final int MODE_COL = 2;
    private static final int STATE_COL = 3;
    private static final int JOBS_COL = 4;
    private static final int PAUSE_COL = 5;
    /* The rows a turn of the wheel moves a list by, as each list of the desktop does. */
    private static final int ROWS_PER_NOTCH = 3;
    private static final int SEARCH_MAX = 48;
    /* The place picker: its narrowest, the room round its rows, and the gap between a place and its count. */
    private static final int PICKER_MIN_W = 180;
    private static final int PICKER_ROOM = 22;
    private static final int PICKER_GAP = 12;
    /* The popup's title over the picker's rows: where its children start below its top. */
    private static final int PICKER_TITLE_H = 14;
    /* The "into" button's edges, left clear of its label. */
    private static final int INTO_EDGES = 6;
    /* What a button of the bar has round its words. */
    private static final int BUTTON_EDGES = 10;

    private static final ProgramWindows<CraftingManagerApp> WINDOWS = new ProgramWindows<>();

    public CraftingManagerApp(final IHostAddress host) {
        this.host = host;
        tabs = root.add(new TabStrip(List.of(GameText.resolve(RECIPES_TAB), GameText.resolve(INTERFACES_TAB)))
                .setOnSelect(i -> tab = i));
        warnLabel = root.add(new Label(GameText.resolve(CARD_REQUIRED_TO_MANAGE)).setColor(PALETTE.get().warnText()));
        source = new CraftSourcePane(root, this::request);
        romHeader = root.add(new Label(GameText.resolve(THIS_COMPUTER), Label.Tone.DIM));
        search = root.add(new SearchField(SEARCH_MAX));
        search.setPlaceholder(GameText.resolve(SEARCH_RECIPES));
        placeList = root.add(new ListView<Row>(this::rows, ROW_H, this::renderPlaceRow)
                .setPadding(1)
                .setOnClick(this::placeRowClicked));
        placesEmpty = root.add(new Label(GameText.resolve(NO_RECIPES), Label.Tone.DIM));
        statusLabel = root.add(new Label(this::statusText)
                .setColor(() -> statusWarnsNow() ? PALETTE.get().warnText() : skin.dim()));
        loadButton = root.add(new Button(GameText.resolve(LOAD), this::loadSelected));
        intoButton = root.add(new Button(this::intoLabel, () -> openPicker(false)));
        loadAllButton = root.add(new Button(GameText.resolve(LOAD_ALL), this::loadAll));
        downloadButton = root.add(new Button(GameText.resolve(DOWNLOAD), this::downloadSelected));
        removeButton = root.add(new Button(GameText.resolve(REMOVE), this::removeSelected));
        moveButton = root.add(new Button(GameText.resolve(MOVE_TO), () -> openPicker(true)));
        pickerList = new ListView<Integer>(this::pickerChoices, ROW_H, this::renderPickerRow)
                .setOnClick(this::pickerClicked);
        placePicker = new Popup(() -> GameText.resolve(pickingMove ? PICK_MOVE : PICK_PLACE), PICKER_MIN_W, 120)
                .setLayouter(this::layoutPicker)
                .setCloseOnOutsideClick(true);
        placePicker.add(pickerList);

        noCardLabel = root.add(new Label(GameText.resolve(CARD_REQUIRED), Label.Tone.DIM));
        noInterfacesLabel = root.add(new Label(GameText.resolve(NO_INTERFACES), Label.Tone.DIM));
        summaryLabel = root.add(new Label(this::summaryText, Label.Tone.DIM));
        interfaceColumns = root.add(new ColumnHeader(List.of(GameText.resolve(INTERFACE_COLUMN),
                GameText.resolve(PATTERNS_COLUMN), GameText.resolve(MODE_COLUMN), GameText.resolve(STATE_COLUMN),
                GameText.resolve(JOBS_COLUMN))).setSortable(false));
        interfaceList = root.add(new ListView<WireInterface>(() -> interfaces, I_ROW_H, this::renderInterfaceRow)
                .setOnClick(this::interfaceRowClicked));
        cardsHeader = root.add(new Label(GameText.resolve(CARDS), Label.Tone.DIM));
        cardList = root.add(new ListView<WirePlace>(this::cards, ROW_H, this::renderCardRow));
        waitingLabel = root.add(new Label(() -> GameText.resolve(WAITING.with(waiting)), Label.Tone.DIM));
        hintLabel = root.add(new Label(GameText.resolve(HINT), Label.Tone.DIM));

        request();
    }

    /** Delivers a state refresh from the server to the window that asked: the folder in it is the one it has open. */
    public static void accept(final CraftManagerStatePayload payload) {
        final CraftingManagerApp window = WINDOWS.asker(payload.host());
        if (window == null) {
            return;
        }
        window.source.accept(payload);
        window.places = payload.places();
        window.interfaces = payload.interfaces();
        window.budget = payload.budget();
        window.waiting = payload.waiting();
        window.hasCard = payload.hasCard();
        window.cableCut = payload.cableCut();
        final String status = GameText.resolve(payload.status());
        if (!status.isEmpty()) {
            window.status = status;
            window.statusWarns = payload.statusWarns();
        }
        window.loaded = true;
        final Set<Integer> refs = new LinkedHashSet<>();
        payload.entries().forEach(entry -> refs.add(entry.ref()));
        window.selectedRefs.retainAll(refs);
        if (window.into >= window.places.size()) {
            window.into = -1;
        }
    }

    @Override
    public void onRestored() {
        request();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .number("into", () -> this.into, told -> this.into = told)
                .numbers("picked", () -> this.selectedRefs, told -> {
                    this.selectedRefs.clear();
                    this.selectedRefs.addAll(told);
                })
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        // A closed window must not stay reachable or keep absorbing late replies.
        WINDOWS.closed(host, this);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        source.setSkin(osSkin);
    }

    @Override
    public String title() {
        return GameText.resolve(CraftingManagerAppTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 470;
    }

    @Override
    public int defaultHeight() {
        return 210;
    }

    @Override
    public int minWidth() {
        return 280;
    }

    @Override
    public int minHeight() {
        return 160;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        lastW = width;
        lastFont = font;
        if (++refreshFrames >= REFRESH_EVERY_FRAMES && FaceReach.due(host, askedAt, Util.getMillis(), 0L)) {
            refreshFrames = 0;
            request();
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        Draw.outline(g, x, y, width, height, skin.edge());
        layout(x, y, width, height);
        // The bands the components sit on: the card warning, the pane headers, the status line, the action bar.
        if (warnLabel.visible()) {
            g.fill(x + 1, y + TAB_H + 1, x + width - 1, y + TAB_H + 1 + HEADER_H, PALETTE.get().warnBand());
        }
        if (tab == 0) {
            source.renderGround(g);
            g.fill(romHeader.x() - 3, romHeader.y() - 2, romHeader.right() + 3, romHeader.y() - 2 + HEADER_H,
                    skin.panelBg());
            g.fill(placeList.x(), placeList.y(), placeList.right(), placeList.bottom(), skin.fieldBg());
            Draw.outline(g, placeList.x(), placeList.y(), placeList.width(), placeList.height(), skin.edge());
            final int barY = loadButton.y() - PAD;
            g.fill(x + 1, barY - 10, x + width - 1, barY, skin.panelBg());
            g.fill(x + 1, barY, x + width - 1, y + height - 1, skin.panelBg());
            g.fill(x + 1, barY, x + width - 1, barY + 1, skin.edge());
        } else if (interfaceList.visible()) {
            g.fill(interfaceList.x(), interfaceList.y(), interfaceList.right(), interfaceList.bottom(), skin.fieldBg());
            Draw.outline(g, interfaceList.x(), interfaceList.y(), interfaceList.width(), interfaceList.height(),
                    skin.edge());
            g.fill(cardList.x(), cardList.y(), cardList.right(), cardList.bottom(), skin.fieldBg());
            Draw.outline(g, cardList.x(), cardList.y(), cardList.width(), cardList.height(), skin.edge());
        }
        root.render(g, ctx);
    }

    @Override
    public boolean modalActive() {
        return shownPicker() != null;
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        final Popup picker = shownPicker();
        if (picker != null) {
            picker.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (!loaded) {
            return;
        }
        final Popup picker = shownPicker();
        if (picker != null) {
            picker.mouseClicked(mouseX, mouseY, button);
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final Popup picker = shownPicker();
        if (picker != null) {
            return picker.mouseScrolled(lastMouseX, lastMouseY, delta);
        }
        if (root.mouseScrolled(lastMouseX, lastMouseY, delta)) {
            return true;
        }
        final int step = delta > 0 ? -ROWS_PER_NOTCH : ROWS_PER_NOTCH;
        if (tab == 1) {
            interfaceList.setScroll(interfaceList.scroll() + step);
        } else if (rows().size() > source.rowCount()) {
            placeList.setScroll(placeList.scroll() + step);
        } else {
            source.scroll(step);
        }
        return true;
    }

    /** Ctrl+A takes every file of the folder shown, unless the search has the keyboard. */
    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final Popup picker = shownPicker();
        if (picker != null) {
            return picker.keyPressed(key, scanCode, modifiers);
        }
        return root.keyPressed(key, scanCode, modifiers) || tab == 0 && source.keyPressed(key, modifiers);
    }

    /** Its search takes typing while it has the keyboard. */
    @Override
    public boolean takesTyping() {
        return shownPicker() == null && IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return shownPicker() == null && root.charTyped(c);
    }

    public boolean isLoaded() {
        return loaded;
    }

    public boolean hasCard() {
        return hasCard;
    }

    public int activeTab() {
        return tab;
    }

    public String status() {
        return status;
    }

    /** The {@code .craft} files of the folder shown. */
    public List<String> mediaFiles() {
        return source.files();
    }

    /** The folders of the folder shown. */
    public List<String> folders() {
        return source.folders();
    }

    /** The folder shown, {@code ""} for the top of its disk. */
    public String folder() {
        return source.folder();
    }

    /** The disk shown: {@link CraftManagerStatePayload#SYSTEM_DISK}, a medium's key, or {@code ""} for none. */
    public String sourceKey() {
        return source.key();
    }

    /** The files picked in the folder shown. */
    public List<String> pickedFiles() {
        return source.picked();
    }

    /** Centre of the button that opens the choice of disks. */
    public int[] sourceButtonCenter() {
        return source.sourceButtonCenter();
    }

    /** Centre of the {@code index}-th disk the open choice of disks lists. */
    public int[] sourceRowCenter(final int index) {
        return source.sourceRowCenter(index);
    }

    /** Centre of the row of the folder called {@code name} in the folder shown, or of {@code ..}. */
    public int[] folderRowCenter(final String name) {
        return source.folderRowCenter(name);
    }

    /** What the computer keeps, by place, as received. */
    public List<WirePlace> places() {
        return places;
    }

    /** The interfaces as the Interfaces tab lists them. */
    public List<WireInterface> interfaces() {
        return interfaces;
    }

    /** Every recipe's display name, place by place, as listed. */
    public List<String> romNames() {
        final List<String> out = new ArrayList<>();
        for (final WirePlace place : places) {
            place.entries().forEach(entry -> out.add(GameText.resolve(entry.name())));
        }
        return out;
    }

    /** Where Load puts what it loads: a place's number, or -1 for the first with room. */
    public int into() {
        return into;
    }

    /** Chooses where Load puts what it loads, as the picker does. */
    public void chooseInto(final int place) {
        into = place >= 0 && place < places.size() ? place : -1;
    }

    /** Centre of the Recipes/Interfaces tab {@code index} (0 or 1), in the coordinates the content is drawn in. */
    public int[] tabCenter(final int index) {
        return tabs.tabCenter(index);
    }

    /** Centre of action button {@code index}: 0 Load, 1 into, 2 Load all, 3 Download, 4 Remove, 5 Move to. */
    public int[] actionButtonCenter(final int index) {
        final Button[] buttons = {loadButton, intoButton, loadAllButton, downloadButton, removeButton, moveButton};
        return buttons[Math.max(0, Math.min(buttons.length - 1, index))].center();
    }

    /** Centre of the row of the {@code index}-th {@code .craft} file of the folder shown. */
    public int[] mediaRowCenter(final int index) {
        return source.fileRowCenter(index);
    }

    /** Centre of the {@code index}-th visible row of the places (right) list, headers counted. */
    public int[] placeRowCenter(final int index) {
        return placeList.rowCenter(index);
    }

    /** The row of the places list that shows the recipe called {@code name}, or -1. */
    public int placeRowOf(final String name) {
        final List<Row> all = rows();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).entry() != null && GameText.resolve(all.get(i).entry().name()).equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /** Centre of the {@code index}-th visible row of the Interfaces tab's list. */
    public int[] interfaceRowCenter(final int index) {
        return interfaceList.rowCenter(index);
    }

    /** Centre of the Interfaces tab's pause button on row {@code index}. */
    public int[] pauseButtonCenter(final int index) {
        final int[] rect = interfaceList.rowRect(index);
        final int bx = columnX(rect[0], lastW, PAUSE_COL);
        return new int[] {bx + (rect[0] + lastW - PAD - bx) / 2, rect[1] + I_ROW_H / 2};
    }

    private void request() {
        askedAt = Util.getMillis();
        WINDOWS.ask(host, this, new RequestCraftManagerPayload(host, source.askedSource(),
                source.askedFolder(), source.view()));
    }

    /* The picker that is open, of disks or of places, or none. */
    @Nullable
    private Popup shownPicker() {
        return source.pickerOpen() ? source.picker() : placePicker.isOpen() ? placePicker : null;
    }

    /* While files are picked, how to pick more; else what the last action came to, or which recipe goes where. */
    private String statusText() {
        final int picked = source.picked().size();
        if (picked > 0) {
            return GameText.resolve(PICKED_NOTE.with(picked));
        }
        if (!status.isEmpty()) {
            return status;
        }
        return cableCut ? GameText.resolve(CABLE_CUT.with(CraftingFloor.MOST_BLOCKS)) : GameText.resolve(KIND_NOTE);
    }

    /* Whether the line warns now: the status, when it warns; with none, a crafting cable cut short. */
    private boolean statusWarnsNow() {
        if (!source.picked().isEmpty()) {
            return false;
        }
        return status.isEmpty() ? cableCut : statusWarns;
    }

    /** Places the tab's components from the content rectangle; the other tab's are hidden. */
    private void layout(final int x, final int y, final int width, final int height) {
        tabs.setBounds(x, y, width, TAB_H);
        tabs.setSelected(tab);
        final int cy = y + TAB_H;
        final int ch = height - TAB_H;
        final boolean recipes = tab == 0;
        warnLabel.setVisible(recipes && loaded && !hasCard);
        warnLabel.setBounds(x + 4, cy + 3, width - 8, 8);
        final int top = loaded && !hasCard ? cy + 1 + HEADER_H : cy;
        final int barY = cy + ch - BAR_H;
        final int listTop = top + HEADER_H;
        final int listH = barY - 11 - listTop;
        final int leftW = (width - PAD * 3) * 2 / 5;
        final int rightW = width - PAD * 3 - leftW;
        final int leftX = x + PAD;
        final int rightX = leftX + leftW + PAD;
        if (lastFont != null) {
            source.layout(lastFont, recipes, leftX, top, leftW, listTop, listH);
        }
        // "This computer" on the left of its band, the search on its right half.
        romHeader.setVisible(recipes);
        romHeader.setBounds(rightX + 3, top + 2, rightW / 2 - 6, 8);
        search.setVisible(recipes);
        search.setBounds(rightX + rightW / 2, top, rightW - rightW / 2, HEADER_H);
        placeList.setVisible(recipes);
        placeList.setBounds(rightX, listTop, rightW, listH);
        placesEmpty.setVisible(recipes && places.isEmpty());
        placesEmpty.setBounds(rightX + 4, listTop + 4, rightW - 8, 8);
        statusLabel.setVisible(recipes);
        statusLabel.setBounds(x + 4, barY - 9, width - 8, 8);
        final boolean anySelected = !selectedRefs.isEmpty();
        final Button[] bar = {loadButton, intoButton, loadAllButton, downloadButton, removeButton, moveButton};
        final boolean disk = !source.key().isEmpty();
        final boolean[] enabled = {
                hasCard && !source.picked().isEmpty(), hasCard && !places.isEmpty(),
                hasCard && disk, hasCard && anySelected && disk,
                hasCard && anySelected, hasCard && anySelected,
        };
        // Each button is as wide as its words, and "into", which names a place, takes all that is left of the bar.
        final int unit = (width - PAD * (bar.length + 1)) / (bar.length + 1);
        int words = 0;
        for (int i = 0; i < bar.length; i++) {
            words += i == 1 || lastFont == null ? 0 : lastFont.width(bar[i].label()) + BUTTON_EDGES;
        }
        final int left = width - PAD * (bar.length + 1) - words;
        final boolean fits = lastFont != null && left >= unit;
        int bx = x + PAD;
        for (int i = 0; i < bar.length; i++) {
            final int w = i == 1 ? fits ? left : unit * 2
                    : fits ? lastFont.width(bar[i].label()) + BUTTON_EDGES : unit;
            bar[i].setVisible(recipes);
            bar[i].setEnabled(loaded && enabled[i]);
            bar[i].setBounds(bx, barY + PAD, w, BTN_H);
            bx += w + PAD;
        }
        final boolean interfacesTab = !recipes;
        noCardLabel.setVisible(interfacesTab && !hasCard);
        noCardLabel.setBounds(x + PAD, cy + PAD, width - PAD * 2, 8);
        noInterfacesLabel.setVisible(interfacesTab && hasCard && interfaces.isEmpty());
        noInterfacesLabel.setBounds(x + PAD, cy + PAD + 12, width - PAD * 2, 8);
        final boolean show = interfacesTab && hasCard;
        summaryLabel.setVisible(show);
        summaryLabel.setBounds(x + PAD, cy + 3, width - PAD * 2, 8);
        final int cardRows = Math.max(1, cards().size());
        final int cardsH = cardRows * ROW_H + 2;
        final int bottomNotes = (waiting > 0 ? 10 : 0) + 10;
        final int cardsY = cy + ch - PAD - bottomNotes - cardsH;
        final int listY = cy + 14 + 12;
        interfaceColumns.setVisible(show && !interfaces.isEmpty());
        interfaceColumns.setBounds(x + 1, cy + 14, width - 2, 12);
        interfaceColumns.setColumnX(columnX(x, width, 0), columnX(x, width, 1), columnX(x, width, 2),
                columnX(x, width, 3), columnX(x, width, 4));
        interfaceList.setVisible(show && !interfaces.isEmpty());
        interfaceList.setBounds(x + PAD, listY, width - PAD * 2, Math.max(I_ROW_H, cardsY - 12 - listY));
        cardsHeader.setVisible(show);
        cardsHeader.setBounds(x + PAD + 2, cardsY - 10, width - PAD * 2, 8);
        cardList.setVisible(show);
        cardList.setBounds(x + PAD, cardsY, width - PAD * 2, cardsH);
        waitingLabel.setVisible(show && waiting > 0);
        waitingLabel.setBounds(x + PAD, cardsY + cardsH + 2, width - PAD * 2, 8);
        hintLabel.setVisible(show && !interfaces.isEmpty());
        hintLabel.setBounds(x + PAD, cy + ch - PAD - 8, width - PAD * 2, 8);
    }

    /*
     * The places list as rows: each place's header, then what it holds. A search keeps a place whose name holds it
     * whole, and of the others the recipes whose names hold it, under their place's header; a place with none of
     * them goes.
     */
    private List<Row> rows() {
        final String query = search.query();
        final List<Row> out = new ArrayList<>();
        for (int p = 0; p < places.size(); p++) {
            final WirePlace place = places.get(p);
            final boolean wholePlace = query.isEmpty() || matches(place.title(), query);
            final List<Row> held = new ArrayList<>();
            for (final WireRomEntry entry : place.entries()) {
                if (wholePlace || matches(entry.name(), query)) {
                    held.add(new Row(p, entry));
                }
            }
            if (wholePlace || !held.isEmpty()) {
                out.add(new Row(p, null));
                out.addAll(held);
            }
        }
        return out;
    }

    private static boolean matches(final Text text, final String query) {
        return GameText.resolve(text).toLowerCase(Locale.ROOT).contains(query);
    }

    private List<WirePlace> cards() {
        final List<WirePlace> out = new ArrayList<>();
        for (final WirePlace place : places) {
            if (place.card()) {
                out.add(place);
            }
        }
        return out;
    }

    private String summaryText() {
        final int cards = cards().size();
        return GameText.resolve((cards == 1 ? SUMMARY_ONE : SUMMARY).with(interfaces.size(), budget, cards));
    }

    /* "into" and the place, its name cut to the button rather than the caret after it: it stays a chooser. */
    private String intoLabel() {
        final String where = GameText.resolve(into < 0 || into >= places.size() ? FIRST_WITH_ROOM.text()
                : places.get(into).title());
        if (lastFont == null) {
            return GameText.resolve(INTO.with(Text.literal(where)));
        }
        final int room = intoButton.width() - INTO_EDGES - lastFont.width(GameText.resolve(INTO.with(Text.EMPTY)));
        return GameText.resolve(INTO.with(Text.literal(Texts.clip(lastFont, where, room))));
    }

    private void renderPlaceRow(final GuiGraphics g, final UiContext ctx, final Row row, final int index, final int x,
                                final int y, final int w, final int h, final boolean hovered,
                                final boolean selected) {
        final WirePlace place = places.get(row.place());
        if (row.entry() == null) {
            g.fill(x, y, x + w, y + h, ctx.skin().panelBg());
            final String title = GameText.resolve(place.card() ? BENCH_RECIPES.with(place.title()) : place.title());
            final String count = GameText.resolve(PLACE_COUNT.with(place.used(), place.capacity()));
            final int countW = ctx.font().width(count);
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), title, w - countW - 10), x + 3, y + 2,
                    ctx.skin().text());
            Draw.text(g, ctx.font(), count, x + w - countW - 3, y + 2, ctx.skin().dim());
            return;
        }
        // Marked when the folder shown holds a file of its name.
        final String name = (source.files().contains(row.entry().fileName()) ? "= " : "")
                + GameText.resolve(row.entry().name());
        renderSelectableRow(g, ctx, name, selectedRefs.contains(row.entry().ref()), x, y, w, h, hovered, 10);
    }

    private static void renderSelectableRow(final GuiGraphics g, final UiContext ctx, final String text,
                                            final boolean sel, final int x, final int y, final int w, final int h,
                                            final boolean hovered, final int indent) {
        ctx.skin().listRow(g, x, y, w, h, hovered, sel);
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), text, w - indent - 3), x + indent, y + 2,
                ctx.skin().listRowText(sel));
    }

    private void placeRowClicked(final int index, final int button, final double mx, final double my) {
        final List<Row> all = rows();
        if (index < 0 || index >= all.size()) {
            return;
        }
        final Row row = all.get(index);
        if (row.entry() == null) {
            into = row.place(); // a click on a place's header makes it where Load goes
        } else {
            toggle(selectedRefs, row.entry().ref());
        }
    }

    private List<Integer> pickerChoices() {
        final List<Integer> out = new ArrayList<>();
        if (!pickingMove) {
            out.add(-1);
        }
        for (int p = 0; p < places.size(); p++) {
            out.add(p);
        }
        return out;
    }

    private void renderPickerRow(final GuiGraphics g, final UiContext ctx, final Integer place, final int index,
                                 final int x, final int y, final int w, final int h, final boolean hovered,
                                 final boolean selected) {
        final boolean current = !pickingMove && place == into;
        ctx.skin().listRow(g, x, y, w, h, hovered, current);
        // The place on the left, how full it is on the right in the dim ink, as the places list's headers show it.
        final String count = place < 0 ? "" : pickerCount(place);
        final int countW = count.isEmpty() ? 0 : ctx.font().width(count) + PICKER_GAP;
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), pickerName(place), w - 6 - countW), x + 3, y + 2,
                ctx.skin().listRowText(current));
        if (!count.isEmpty()) {
            Draw.text(g, ctx.font(), count, x + w - 3 - ctx.font().width(count), y + 2, ctx.skin().dim());
        }
    }

    private String pickerName(final int place) {
        return place < 0 ? GameText.resolve(FIRST_WITH_ROOM) : GameText.resolve(places.get(place).title());
    }

    private String pickerCount(final int place) {
        return GameText.resolve(PLACE_COUNT.with(places.get(place).used(), places.get(place).capacity()));
    }

    /* As wide as its longest place and count, so no name is cut; never narrower than it was, nor wider than room. */
    private int pickerWidth(final Font font) {
        int widest = 0;
        for (final int place : pickerChoices()) {
            final int count = place < 0 ? 0 : font.width(pickerCount(place)) + PICKER_GAP;
            widest = Math.max(widest, font.width(pickerName(place)) + count);
        }
        return Math.max(PICKER_MIN_W, widest + PICKER_ROOM);
    }

    private void pickerClicked(final int index, final int button, final double mx, final double my) {
        final List<Integer> choices = pickerChoices();
        if (button != 0 || index < 0 || index >= choices.size()) {
            return;
        }
        final int place = choices.get(index);
        if (pickingMove) {
            // One that leaves its place moves those after it up, so the last goes first and the rest stay put.
            for (final int ref : highestFirst(selectedRefs)) {
                WINDOWS.ask(host, this, new MoveCraftPayload(host, ref, place));
            }
            selectedRefs.clear();
        } else {
            into = place;
        }
        placePicker.close();
    }

    private void openPicker(final boolean move) {
        pickingMove = move;
        pickerList.setScroll(0);
        if (lastFont != null) {
            // Room for every choice under the title; the window cuts it shorter and narrower when it is small.
            placePicker.setPreferredSize(pickerWidth(lastFont), PICKER_TITLE_H + pickerChoices().size() * ROW_H + PAD);
        }
        placePicker.open();
        placePicker.placeIn(intoButton.x() - 20, intoButton.y() - 130, lastW, 130);
    }

    private void layoutPicker(final Popup p) {
        pickerList.setBounds(p.x() + 5, p.contentTop(), p.width() - 10, p.bottom() - p.contentTop() - 5);
    }

    private void renderInterfaceRow(final GuiGraphics g, final UiContext ctx, final WireInterface row,
                                    final int index, final int x, final int y, final int w, final int h,
                                    final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        ctx.skin().listRow(g, x, y, w, h, hovered, false);
        final int ty = y + 3;
        final String[] cells = {
                GameText.resolve(row.name()), GameText.resolve(PATTERNS.with(row.patterns(), row.capacity())),
                GameText.resolve(row.exclusive() ? EXCLUSIVE : NOT_EXCLUSIVE), stateText(row),
                row.maxJobs() == 0 ? GameText.resolve(JOBS_AUTO) : Integer.toString(row.maxJobs()),
        };
        for (int c = 0; c < cells.length; c++) {
            final int cx = columnX(x - PAD, lastW, c);
            final int room = columnX(x - PAD, lastW, c + 1) - cx - 3;
            final int colour = c == STATE_COL ? stateColour(row) : c == 0 ? ctx.skin().text() : ctx.skin().dim();
            Texts.small(g, font, Texts.clip(font, cells[c], Texts.smallFits(room)), cx, ty, colour);
        }
        final int bx = columnX(x - PAD, lastW, PAUSE_COL);
        final int bw = x + w - bx - 2;
        final boolean paused = row.state() == CraftManagerStatePayload.PAUSED;
        ctx.skin().button(g, font, bx, y + 1, bw, h - 2, Texts.clip(font, GameText.resolve(paused ? RESUME : PAUSE),
                bw - 4), ctx.over(bx, y + 1, bw, h - 2), false, false);
    }

    private String stateText(final WireInterface row) {
        return switch (row.state()) {
            case CraftManagerStatePayload.PAUSED -> GameText.resolve(PAUSED);
            case CraftManagerStatePayload.NO_MACHINE -> GameText.resolve(NO_MACHINE);
            case CraftManagerStatePayload.RUNNING, CraftManagerStatePayload.DRAINING -> GameText.resolve(row.detail());
            default -> GameText.resolve(IDLE);
        };
    }

    private int stateColour(final WireInterface row) {
        return switch (row.state()) {
            case CraftManagerStatePayload.RUNNING -> PALETTE.get().good();
            case CraftManagerStatePayload.PAUSED, CraftManagerStatePayload.DRAINING -> PALETTE.get().warn();
            case CraftManagerStatePayload.NO_MACHINE -> PALETTE.get().bad();
            default -> skin.dim();
        };
    }

    private void interfaceRowClicked(final int index, final int button, final double mx, final double my) {
        if (index < 0 || index >= interfaces.size()) {
            return;
        }
        final WireInterface row = interfaces.get(index);
        final int[] rect = interfaceList.rowRect(index);
        final int left = rect[0] - PAD;
        if (mx >= columnX(left, lastW, PAUSE_COL)) {
            send(row, SetCraftInterfacePayload.PAUSED, row.state() == CraftManagerStatePayload.PAUSED ? 0 : 1);
        } else if (mx >= columnX(left, lastW, JOBS_COL)) {
            final int jobs = button == 1 ? Math.max(0, row.maxJobs() - 1)
                    : row.maxJobs() >= MOST_JOBS ? 0 : row.maxJobs() + 1;
            send(row, SetCraftInterfacePayload.MAX_JOBS, jobs);
        } else if (mx >= columnX(left, lastW, MODE_COL) && mx < columnX(left, lastW, STATE_COL)) {
            send(row, SetCraftInterfacePayload.EXCLUSIVE, row.exclusive() ? 0 : 1);
        }
    }

    private void send(final WireInterface row, final int setting, final int value) {
        WINDOWS.ask(host, this, new SetCraftInterfacePayload(host, row.place(), setting, value));
    }

    private void renderCardRow(final GuiGraphics g, final UiContext ctx, final WirePlace card, final int index,
                               final int x, final int y, final int w, final int h, final boolean hovered,
                               final boolean selected) {
        final String line = GameText.resolve(CARD_LINE.with(card.title(), card.drives(), card.used(),
                card.capacity()));
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), line, w - 6), x + 3, y + 2, ctx.skin().text());
    }

    /*
     * Each action is answered with what the computer keeps, not with a folder; the folder shown is asked for again
     * after it, so a file the action wrote or took away shows at once.
     */
    private void loadSelected() {
        final List<String> files = source.picked();
        if (!files.isEmpty()) {
            WINDOWS.ask(host, this, new LoadFromMediaPayload(host, source.key(), source.folder(), files, false,
                    into));
            source.clearPicked();
            request();
        }
    }

    private void loadAll() {
        WINDOWS.ask(host, this, new LoadFromMediaPayload(host, source.key(), source.folder(), List.of(), true,
                into));
        request();
    }

    private void downloadSelected() {
        for (final List<Integer> batch : batches(List.copyOf(selectedRefs), DownloadToMediaPayload.MAX_INDICES)) {
            WINDOWS.ask(host, this, new DownloadToMediaPayload(host, source.key(), source.folder(), batch));
        }
        request();
    }

    /* The highest first, a batch at a time: removing them in that order never moves one still to go. */
    private void removeSelected() {
        for (final List<Integer> batch : batches(highestFirst(selectedRefs), RemoveRomCraftPayload.MAX_INDICES)) {
            WINDOWS.ask(host, this, new RemoveRomCraftPayload(host, batch));
        }
        selectedRefs.clear();
        // A bench recipe taken away takes its copy under crafts/ on the computer's disk with it.
        request();
    }

    /* What is picked, the last of each place first, for whatever takes them out one after the other. */
    private static List<Integer> highestFirst(final Collection<Integer> refs) {
        final List<Integer> out = new ArrayList<>(refs);
        out.sort(Comparator.reverseOrder());
        return out;
    }

    /* What is picked, cut into batches no larger than a payload carries. */
    private static List<List<Integer>> batches(final List<Integer> refs, final int most) {
        final List<List<Integer>> out = new ArrayList<>();
        for (int from = 0; from < refs.size(); from += most) {
            out.add(List.copyOf(refs.subList(from, Math.min(refs.size(), from + most))));
        }
        return out;
    }

    private static void toggle(final Set<Integer> set, final int value) {
        if (!set.remove(value)) {
            set.add(value);
        }
    }

    private static int columnX(final int x, final int width, final int column) {
        return x + PAD + (int) Math.round((width - PAD * 2) * (column < COLUMNS.length ? COLUMNS[column] : 1.0));
    }

    /* A row of the places list: a place's header (no entry), or one recipe it holds. */
    private record Row(int place, @Nullable WireRomEntry entry) {
    }

    /** The card-required warning's band and ink, and the colours of a running, held and stuck interface. */
    private record Colours(int warnBand, int warnText, int good, int warn, int bad) {
    }
}
