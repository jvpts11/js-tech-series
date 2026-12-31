/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.RequestSheetFactsPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.operation.payload.SheetFactsPayload;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.printer.PrintLayout;
import dev.jstech.computers.program.Spreadsheet;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Exceed: a sheet of cells that can ask the network what it is holding.
 *
 * <p>Besides the arithmetic a spreadsheet has always done, a cell may write {@code =QTY("iron_ingot")},
 * {@code =FREE()} or {@code =SERVERS()}, and those are the ones that make it worth having on a computer
 * rather than on paper. They are drawn apart from the cells the player typed, so nobody wonders why a
 * number moved by itself, and they are worked out from what the machine last said rather than from asking
 * the world, which is what keeps the sheet instant.
 *
 * <p>It reads and writes the comma separated files the mod already has, so a sheet is a file any other
 * program on the machine can open.
 */
@PaletteHolder
public final class ExceedApp implements IDesktopApp, CodeFileReplies.IReader {

    private static final int TOOLBAR_H = 15;
    private static final int FORMULA_H = 14;
    private static final int HEAD_H = 10;
    private static final int ROW_H = 10;
    private static final int ROW_HEAD_W = 18;
    private static final int COL_W = 46;
    private static final int STATUS_H = 11;
    private static final int MARGIN = 3;
    /** A cell's ink when it is live (asked of the network) and when its formula errored, {@code jsc:app/exceed}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/exceed",
            new Colours(0xFF1C4FA8, 0xFFB4231F));
    /** How long the sheet waits before asking the machine again, so typing does not send a packet a key. */
    private static final long ASK_EVERY_MS = 3000L;
    /** Exceed's own id, whose name on the desktop its printouts say they came from. */
    private static final String PROGRAM = "jsc:exceed";
    /** The longest name a cell may ask about, which is what the request payload carries. */
    private static final int MAX_ITEM_NAME = 120;
    /** The longest a cell is edited at: a file's cells come from anywhere, and one past it would lose its end. */
    private static final int MOST_CELL = 4_096;

    /** The sheets that are up, each one's asking cells filled in with its own answers. */
    private static final ProgramWindows<ExceedApp> WINDOWS = new ProgramWindows<>();

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final FileDialog dialog;
    private final Panel root = new Panel();
    private final TextField formula = new TextField(MOST_CELL);
    private final Button openButton;
    private final Button saveButton;
    private final Button saveAsButton;
    private final Button printButton;
    private final PrintDialog printDialog;
    private final Button refreshButton;

    private final Spreadsheet sheet = new Spreadsheet();
    private final Facts facts = new Facts();

    private OsSkin skin = OsSkin.fallback();
    private String path = "";
    private Text status = Text.EMPTY;
    private boolean dirty;
    /* What the formula bar held when it was last filled from its cell: anything else in it was typed by the player. */
    private String barFilled = "";
    /* The sheets sent to be saved and not yet answered, the oldest first, as they were sent. */
    private final Deque<String> saving = new ArrayDeque<>();
    private int cursorRow;
    private int cursorColumn;
    private int scrollRow;
    private int scrollColumn;
    private long lastAskMs;

    /* Where the grid was last drawn, so a click reads the same numbers. */
    private int gridX;
    private int gridY;
    private int shownRows;
    private int shownColumns;

    /** What the machine last said, which every asking cell is worked out from. */
    private static final class Facts implements Spreadsheet.INetworkFacts {

        private final Map<String, Long> counts = new HashMap<>();
        private long free = -1L;
        private long servers = -1L;

        @Override
        public long quantity(final String item) {
            final Long held = counts.get(item);
            return held == null ? -1L : held;
        }

        @Override
        public long free() {
            return free;
        }

        @Override
        public long servers() {
            return servers;
        }
    }

    public ExceedApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
        this.dialog = new FileDialog(host, this);
        openButton = root.add(new Button(GameText.resolve(ExceedTexts.OPEN), this::chooseOpen));
        saveButton = root.add(new Button(GameText.resolve(ExceedTexts.SAVE), this::save));
        saveAsButton = root.add(new Button(GameText.resolve(ExceedTexts.SAVE_AS), this::chooseSaveAs));
        this.printDialog = new PrintDialog(host, this);
        printButton = root.add(new Button(GameText.resolve(PrintTexts.PRINT), this::print));
        refreshButton = root.add(new Button(GameText.resolve(ExceedTexts.REFRESH), this::ask));
        root.add(formula);
        sheet.setFacts(facts);
    }

    /** Takes the machine's answer, for the sheet that asked for it. */
    public static void accept(final SheetFactsPayload payload) {
        final ExceedApp showing = WINDOWS.asker(payload.host());
        if (showing == null) {
            return;
        }
        showing.facts.counts.clear();
        for (int i = 0; i < payload.items().size() && i < payload.counts().size(); i++) {
            showing.facts.counts.put(payload.items().get(i), payload.counts().get(i));
        }
        showing.facts.free = payload.free();
        showing.facts.servers = payload.servers();
        // The facts are changed in place, so the sheet has to be told its answers may have moved.
        showing.sheet.forget();
        showing.status = liveCells(showing.sheet.liveCells());
    }

    /* Asking the machine */

    /**
     * Asks about the things the sheet's cells name.
     *
     * <p>The names are read out of the formulas rather than kept in a list beside them, so a cell that was
     * edited to ask about something else is asked about at once and nothing goes stale behind the sheet.
     */
    private void ask() {
        final List<String> items = namedItems();
        this.lastAskMs = System.currentTimeMillis();
        WINDOWS.ask(host, this, new RequestSheetFactsPayload(host, monitorPos, items));
    }

    private List<String> namedItems() {
        final List<String> items = new ArrayList<>();
        for (int row = 0; row < Spreadsheet.ROWS; row++) {
            for (int column = 0; column < Spreadsheet.COLUMNS; column++) {
                collectNames(sheet.raw(row, column), items);
            }
        }
        return items;
    }

    /**
     * Pulls the names out of one cell's formula.
     *
     * <p>The upper-cased copy is made once and searched in step with the original, because upper-casing
     * can change a string's length and searching one while cutting the other would take the wrong letters.
     */
    private static void collectNames(final String text, final List<String> items) {
        if (text.length() != text.toUpperCase(Locale.ROOT).length()) {
            // A letter that changes length when upper-cased; the two cannot be walked together, so skip it.
            return;
        }
        final String upper = text.toUpperCase(Locale.ROOT);
        int at = upper.indexOf("QTY(\"");
        while (at >= 0 && items.size() < RequestSheetFactsPayload.MAX_ITEMS) {
            final int from = at + 5;
            final int to = text.indexOf('"', from);
            if (to < 0) {
                return;
            }
            final String name = text.substring(from, to);
            /*
             * Only names the packet can carry are asked about. Its cap throws when handed more than it
             * takes, and one absurd name in one cell must not stop the whole sheet asking anything.
             */
            if (!name.isEmpty() && name.length() <= MAX_ITEM_NAME && !items.contains(name)) {
                items.add(name);
            }
            at = upper.indexOf("QTY(\"", to);
        }
    }

    /* Files */

    private void chooseOpen() {
        dialog.openFile(ExceedTexts.OPEN_SHEET.text(), "",
                List.of(FileDialog.Filter.of(ExceedTexts.SHEETS, "csv"), FileDialog.Filter.ALL), this::openFile);
    }

    @Override
    public void openFile(final String target) {
        if (target == null || target.isEmpty()) {
            return;
        }
        // Opening replaces the whole sheet, so cells not yet saved, the one still being typed among them, are only
        // thrown away when the player says so.
        commit();
        if (this.dirty) {
            ActiveDesktop.ask(GameText.resolve(ExceedTexts.OPEN_SHEET),
                    GameText.resolve(ExceedTexts.DISCARD_CHANGES.with(leaf(target))), () -> request(target));
            return;
        }
        request(target);
    }

    private void request(final String target) {
        CodeFileReplies.expectContent(this, target);
        PacketDistributor.sendToServer(new RequestFileContentPayload(host, target));
    }

    @Override
    public void onContent(final String target, final String content, final boolean exists) {
        sheet.fromCsv(exists ? content : "");
        this.path = target;
        this.dirty = false;
        // A sheet opens on its first cell, with that cell in the bar: what the last sheet had there is not its own.
        this.cursorRow = 0;
        this.cursorColumn = 0;
        this.scrollRow = 0;
        this.scrollColumn = 0;
        fillBar();
        this.status = exists ? EditorTexts.OPENED.with(leaf(target)) : ExceedTexts.NEW_SHEET.text();
        ask();
    }

    private void chooseSaveAs() {
        dialog.saveAs(ExceedTexts.SAVE_SHEET.text(), "", path.isEmpty() ? "sheet.csv" : leaf(path),
                List.of(FileDialog.Filter.of(ExceedTexts.SHEETS, "csv")), target -> {
                    this.path = target;
                    // Under its new name the sheet is on no disk until the machine says it is.
                    this.dirty = true;
                    save();
                });
    }

    /*
     * The cells in use as a table, the column letters over them and the row numbers beside, worked out as the sheet
     * shows them, to the machine's printer by way of the system's Print window.
     */
    private void print() {
        commit();
        int lastRow = -1;
        int lastColumn = -1;
        for (int r = 0; r < Spreadsheet.ROWS; r++) {
            for (int c = 0; c < Spreadsheet.COLUMNS; c++) {
                if (!sheet.display(r, c).isEmpty()) {
                    lastRow = Math.max(lastRow, r);
                    lastColumn = Math.max(lastColumn, c);
                }
            }
        }
        final List<List<String>> rows = new ArrayList<>();
        final List<String> head = new ArrayList<>();
        head.add("");
        for (int c = 0; c <= lastColumn; c++) {
            head.add(Spreadsheet.columnName(c));
        }
        rows.add(head);
        for (int r = 0; r <= lastRow; r++) {
            final List<String> row = new ArrayList<>();
            row.add(String.valueOf(r + 1));
            for (int c = 0; c <= lastColumn; c++) {
                row.add(sheet.display(r, c));
            }
            rows.add(row);
        }
        final String title = path.isEmpty() ? "untitled.csv" : leaf(path);
        printDialog.show(PrintDialog.Document.text(title, ActiveDesktop.windowName(PROGRAM),
                lastRow < 0 ? "" : PrintLayout.table(rows, true)));
    }

    private void save() {
        // What is in the bar belongs to its cell before anything is written, or the last edit is not saved.
        commit();
        if (path.isEmpty()) {
            chooseSaveAs();
            return;
        }
        final String csv = sheet.toCsv();
        // The cap on a save throws when handed more than it takes, so a sheet past it is refused here.
        if (csv.length() > SaveFilePayload.MAX_CONTENT) {
            this.status = ExceedTexts.TOO_LARGE_TO_SAVE.text();
            return;
        }
        if (!FileSaves.send(host, path, csv, this)) {
            this.status = FileSaves.tooLong(path, csv);
            return;
        }
        saving.add(csv);
        FilesApps.diskChanged();
        this.status = ExceedTexts.SAVING.text();
    }

    @Override
    public void onContentTooLarge(final String target) {
        this.status = EditorTexts.TOO_LARGE.with(leaf(target));
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        this.status = message;
        final String sent = saving.poll();
        // A cell changed after the sheet was sent is not in the file, so the sheet stays marked as changed.
        if (ok && sheet.toCsv().equals(sent)) {
            this.dirty = false;
        }
    }

    @Override
    public void onClosed() {
        CodeFileReplies.forget(this);
        WINDOWS.closed(host, this);
    }

    @Override
    public boolean unsavedWork() {
        return dirty;
    }

    /** The sheet as it stands, saved or not, the cell under the cursor and what is being typed in the bar. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("path", () -> this.path, told -> this.path = told)
                .text("sheet", this.sheet::toCsv, this.sheet::fromCsv)
                .on("changed", () -> this.dirty, told -> this.dirty = told)
                .number("row", () -> this.cursorRow, told -> {
                    this.cursorRow = Math.clamp(told, 0, Spreadsheet.ROWS - 1);
                    this.fillBar();
                })
                .number("column", () -> this.cursorColumn, told -> {
                    this.cursorColumn = Math.clamp(told, 0, Spreadsheet.COLUMNS - 1);
                    this.fillBar();
                })
                .number("top", () -> this.scrollRow, told -> this.scrollRow = Math.max(0, told))
                .number("left", () -> this.scrollColumn, told -> this.scrollColumn = Math.max(0, told))
                .component("bar", this.formula);
    }

    @Override
    public void onRestored() {
        ask();
    }

    private static String leaf(final String target) {
        final int slash = target.lastIndexOf('/');
        return slash >= 0 && slash < target.length() - 1 ? target.substring(slash + 1) : target;
    }

    /* The window */

    @Override
    public String title() {
        return (dirty ? "*" : "") + (path.isEmpty() ? "untitled.csv" : leaf(path)) + " - Exceed";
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
        return 220;
    }

    @Override
    public int minHeight() {
        return 140;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        keepFresh();
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        layoutToolbar(font, x, y, width);
        drawFormulaBar(g, font, x, y + TOOLBAR_H, width);
        root.render(g, ctx);
        final int top = y + TOOLBAR_H + FORMULA_H;
        final int bottom = y + height - STATUS_H;
        drawGrid(g, font, x, top, width, bottom);
        drawStatus(g, font, x, bottom, width);
    }

    /** Asks the machine again now and then, so a sheet left open does not go stale behind the player. */
    private void keepFresh() {
        if (sheet.liveCells() > 0 && FaceReach.due(host, lastAskMs, System.currentTimeMillis(), ASK_EVERY_MS)) {
            ask();
        }
    }

    private void layoutToolbar(final Font font, final int x, final int y, final int width) {
        int bx = x + MARGIN;
        bx = place(openButton, font, bx, y);
        bx = place(saveButton, font, bx, y);
        bx = place(saveAsButton, font, bx, y);
        bx = place(printButton, font, bx, y);
        final int w = font.width(refreshButton.label()) + 8;
        // Pinned right, never back over the button before it; a narrow window clips rather than overlaps.
        refreshButton.setBounds(Math.max(bx, x + width - MARGIN - w), y + 1, w, 12);
    }

    /* A button as wide as the words it shows, in the player's language. */
    private static int place(final Button button, final Font font, final int bx, final int y) {
        final int w = font.width(button.label()) + 8;
        button.setBounds(bx, y + 1, w, 12);
        return bx + w + 2;
    }

    private void drawFormulaBar(final GuiGraphics g, final Font font, final int x, final int y,
                                final int width) {
        final String name = Spreadsheet.cellName(cursorRow, cursorColumn);
        g.fill(x + MARGIN, y + 1, x + MARGIN + 28, y + FORMULA_H - 1, skin.fieldBg());
        Draw.text(g, font, name, x + MARGIN + (28 - font.width(name)) / 2, y + 3, skin.text());
        Draw.text(g, font, GameText.resolve(ExceedAppTexts.FORMULA_MARK), x + MARGIN + 31, y + 3, skin.dim());
        formula.setBounds(x + MARGIN + 43, y + 1, Math.max(20, width - MARGIN * 2 - 43), FORMULA_H - 2);
    }

    private void drawGrid(final GuiGraphics g, final Font font, final int x, final int top,
                          final int width, final int bottom) {
        this.gridX = x + MARGIN;
        this.gridY = top;
        final int room = width - MARGIN * 2 - ROW_HEAD_W;
        this.shownColumns = Math.max(1, room / COL_W);
        this.shownRows = Math.max(1, (bottom - top - HEAD_H) / ROW_H);
        clampScroll();

        // Column letters along the top, and the row numbers down the side.
        g.fill(gridX, gridY, gridX + ROW_HEAD_W + shownColumns * COL_W, gridY + HEAD_H, skin.listHover());
        for (int c = 0; c < shownColumns; c++) {
            final int cx = gridX + ROW_HEAD_W + c * COL_W;
            final String label = Spreadsheet.columnName(scrollColumn + c);
            Draw.text(g, font, label, cx + (COL_W - font.width(label)) / 2, gridY + 1, skin.text());
        }
        for (int r = 0; r < shownRows; r++) {
            final int ry = gridY + HEAD_H + r * ROW_H;
            g.fill(gridX, ry, gridX + ROW_HEAD_W, ry + ROW_H, skin.listHover());
            final String label = String.valueOf(scrollRow + r + 1);
            Draw.text(g, font, label, gridX + ROW_HEAD_W - 2 - font.width(label), ry + 1,
                    skin.text());
        }

        for (int r = 0; r < shownRows; r++) {
            for (int c = 0; c < shownColumns; c++) {
                drawCell(g, font, r, c);
            }
        }
    }

    private void drawCell(final GuiGraphics g, final Font font, final int r, final int c) {
        final int row = scrollRow + r;
        final int column = scrollColumn + c;
        final int cx = gridX + ROW_HEAD_W + c * COL_W;
        final int cy = gridY + HEAD_H + r * ROW_H;
        g.fill(cx, cy, cx + COL_W, cy + ROW_H, skin.fieldBg());
        g.fill(cx + COL_W - 1, cy, cx + COL_W, cy + ROW_H, skin.edge());
        g.fill(cx, cy + ROW_H - 1, cx + COL_W, cy + ROW_H, skin.edge());
        final String shown = sheet.display(row, column);
        if (!shown.isEmpty()) {
            final boolean live = sheet.isLive(row, column);
            final boolean bad = shown.startsWith("#");
            final int ink = bad ? PALETTE.get().errorInk() : live ? PALETTE.get().liveInk() : skin.text();
            /*
             * Numbers are read against each other down a column, so they are set to the right; words are
             * read one at a time and start where the eye does, which is the left.
             */
            final String clipped = font.plainSubstrByWidth(shown, COL_W - 4);
            final boolean numeric = !shown.isEmpty()
                    && (Character.isDigit(shown.charAt(0)) || shown.charAt(0) == '-' || bad);
            final int tx = numeric ? cx + COL_W - 3 - font.width(clipped) : cx + 2;
            Draw.text(g, font, clipped, tx, cy + 1, ink);
        }
        if (row == cursorRow && column == cursorColumn) {
            final int accent = skin.accent();
            g.fill(cx, cy, cx + COL_W, cy + 1, accent);
            g.fill(cx, cy + ROW_H - 1, cx + COL_W, cy + ROW_H, accent);
            g.fill(cx, cy, cx + 1, cy + ROW_H, accent);
            g.fill(cx + COL_W - 1, cy, cx + COL_W, cy + ROW_H, accent);
        }
    }

    private void drawStatus(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        g.fill(x, y, x + width, y + STATUS_H, skin.windowBg());
        final int live = sheet.liveCells();
        final String left = GameText.resolve(live == 0 ? ExceedTexts.READY.text() : liveCells(live));
        Draw.text(g, font, left, x + MARGIN, y + 2, skin.text());
        if (!status.isEmpty()) {
            final String clipped = font.plainSubstrByWidth(GameText.resolve(status),
                    width - MARGIN * 2 - font.width(left) - 8);
            Draw.text(g, font, clipped, x + width - MARGIN - font.width(clipped), y + 2, skin.dim());
        }
    }

    private static Text liveCells(final int count) {
        return (count == 1 ? ExceedTexts.ONE_LIVE_CELL : ExceedTexts.LIVE_CELLS).with(count);
    }

    private void clampScroll() {
        this.scrollRow = Math.max(0, Math.min(scrollRow, Spreadsheet.ROWS - shownRows));
        this.scrollColumn = Math.max(0, Math.min(scrollColumn, Spreadsheet.COLUMNS - shownColumns));
    }

    /** Keeps the cell being edited on the screen, which is what the arrow keys need. */
    private void follow() {
        if (cursorRow < scrollRow) {
            this.scrollRow = cursorRow;
        } else if (cursorRow >= scrollRow + shownRows) {
            this.scrollRow = cursorRow - shownRows + 1;
        }
        if (cursorColumn < scrollColumn) {
            this.scrollColumn = cursorColumn;
        } else if (cursorColumn >= scrollColumn + shownColumns) {
            this.scrollColumn = cursorColumn - shownColumns + 1;
        }
        clampScroll();
    }

    /* Input */

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (root.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (button != 0) {
            return;
        }
        final int c = (int) ((mouseX - gridX - ROW_HEAD_W) / COL_W);
        final int r = (int) ((mouseY - gridY - HEAD_H) / ROW_H);
        if (mouseX < gridX + ROW_HEAD_W || mouseY < gridY + HEAD_H
                || c < 0 || c >= shownColumns || r < 0 || r >= shownRows) {
            return;
        }
        commit();
        this.cursorRow = scrollRow + r;
        this.cursorColumn = scrollColumn + c;
        fillBar();
        root.focus(formula);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.scrollRow = Math.max(0, scrollRow - (int) Math.signum(delta) * 3);
        clampScroll();
        return true;
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    /** What the cell at {@code row} and {@code column} shows: its value, worked out from its formula. */
    public String shown(final int row, final int column) {
        return sheet.display(row, column);
    }

    /** The desktop point in the middle of the cell at {@code row} and {@code column}, from the last frame drawn. */
    public int[] cellPoint(final int row, final int column) {
        return new int[] {gridX + ROW_HEAD_W + (column - scrollColumn) * COL_W + COL_W / 2,
                gridY + HEAD_H + (row - scrollRow) * ROW_H + ROW_H / 2};
    }

    /** The system's file window the sheet opens over itself to open a sheet or save one under a name. */
    public FileDialog fileDialog() {
        return dialog;
    }

    /** Writes what is in the bar into the cell it belongs to, which is what leaving that cell does. */
    private void commit() {
        final String typed = formula.edit();
        if (!typed.equals(barFilled)) {
            sheet.set(cursorRow, cursorColumn, typed);
            this.barFilled = typed;
            this.dirty = true;
            // A formula that names a new thing has to be asked about before it can say anything.
            if (typed.toUpperCase(Locale.ROOT).contains("QTY(\"")) {
                ask();
            }
        }
    }

    /* Puts what the cell under the cursor holds in the bar, to be read and edited there. */
    private void fillBar() {
        formula.set(sheet.raw(cursorRow, cursorColumn));
        this.barFilled = formula.edit();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && key == GLFW.GLFW_KEY_S) {
            save();
            return true;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && key == GLFW.GLFW_KEY_P) {
            print();
            return true;
        }
        final int dr = switch (key) {
            case GLFW.GLFW_KEY_UP -> -1;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> 1;
            default -> 0;
        };
        final int dc = switch (key) {
            case GLFW.GLFW_KEY_TAB -> 1;
            default -> 0;
        };
        if (dr != 0 || dc != 0) {
            commit();
            this.cursorRow = Math.max(0, Math.min(Spreadsheet.ROWS - 1, cursorRow + dr));
            this.cursorColumn = Math.max(0, Math.min(Spreadsheet.COLUMNS - 1, cursorColumn + dc));
            fillBar();
            follow();
            return true;
        }
        return root.keyPressed(key, scanCode, modifiers);
    }

    /** A cell's ink when it is live (asked of the network) and when its formula errored. */
    private record Colours(int liveInk, int errorInk) {
    }
}
