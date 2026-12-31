/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.printer.PrinterActionPayload;
import dev.jstech.computers.operation.payload.printer.PrintersPayload;
import dev.jstech.computers.operation.payload.printer.RequestPrintersPayload;
import dev.jstech.computers.printer.LargeScalePrinters;
import dev.jstech.computers.printer.PrinterModel;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 95's Printers folder: Add Printer and every printer cabled to the machine, the default marked with a check.
 * A printer's own menu pauses it, makes it the default the Print dialog offers first, empties its queue, or tells of
 * it; the status bar says what is chosen and what the printer is doing.
 */
@PaletteHolder
@TextHolder
public final class PrintersFolderApp implements IMenuedApp {

    private final IHostAddress host;
    /* A printer's own menu, on a right click; the bar's File menu holds the same for the one chosen. */
    private final ContextMenu context = new ContextMenu(110, 11);
    private final ProgramMenus menus = ProgramMenus.of(this, "printers", List.of(FILE, EDIT, VIEW), this::menuItems)
            .help(HELP);
    private final DrawnDialog toldBox = new DrawnDialog(this::toldTitle, () -> this.told != null, this::drawTold,
            () -> this.told = null);
    private List<PrintersPayload.Row> printers = List.of();
    /* The chosen icon: -1 none, 0 Add Printer, then the printers; and when it was last clicked, for a double click. */
    private int chosen = -1;
    private long clickedAt;
    @Nullable
    private PrintersPayload.Row told;
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = ProgramMenus.HEIGHT;
    /* The least a printer's window is wide, which its name in the bar needs. */
    private static final int TOLD_LEAST = 130;
    private static final int STATUS_H = 11;
    private static final int CELL_W = 62;
    private static final int CELL_H = 50;
    private static final long DOUBLE_CLICK_MS = 400L;
    private static final String GENERIC_PRINTER = "printer_laser";
    /** What the folder's window goes by. */
    private static final String KEY = "jsc:printers";
    /** The folder's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/printers_folder",
            new Colours(0xFFFFFFFF, 0xFF000080, 0xFFFFFFFF, 0xFF000000, 0xFF808080));

    private static final TextKey TITLE = TextKey.of("jsc.printers_folder.title", "Printers");
    private static final TextKey ADD_PRINTER = TextKey.of("jsc.printers_folder.add_printer", "Add Printer");
    private static final TextKey FILE = TextKey.of("jsc.printers_folder.file", "File");
    private static final TextKey EDIT = TextKey.of("jsc.printers_folder.edit", "Edit");
    private static final TextKey VIEW = TextKey.of("jsc.printers_folder.view", "View");
    private static final TextKey HELP = TextKey.of("jsc.printers_folder.help", "Help");
    private static final TextKey OPEN = TextKey.of("jsc.printers_folder.open", "Open");
    private static final TextKey PAUSE = TextKey.of("jsc.printers_folder.pause", "Pause Printing");
    private static final TextKey SET_DEFAULT = TextKey.of("jsc.printers_folder.set_default", "Set As Default");
    private static final TextKey PURGE = TextKey.of("jsc.printers_folder.purge", "Purge Print Documents");
    private static final TextKey PROPERTIES = TextKey.of("jsc.printers_folder.properties", "Properties");
    private static final TextKey CLOSE = TextKey.of("jsc.printers_folder.close", "Close");
    private static final TextKey SELECT_ALL = TextKey.of("jsc.printers_folder.select_all", "Select All");
    private static final TextKey REFRESH = TextKey.of("jsc.printers_folder.refresh", "Refresh");
    private static final TextKey SELECTED = TextKey.of("jsc.printers_folder.selected", "%s object(s) selected");
    private static final TextKey READY = TextKey.of("jsc.printers_folder.ready", "Ready, %s documents waiting");
    private static final TextKey PAUSED = TextKey.of("jsc.printers_folder.paused", "Paused, %s documents waiting");
    private static final TextKey ADD_HINT = TextKey.of("jsc.printers_folder.add_hint",
            "A printer is added by cabling it to this computer with a peripheral cable.");
    private static final TextKey MODEL_LINE = TextKey.of("jsc.printers_folder.model_line", "Model: %s");
    private static final TextKey PAPER_LINE = TextKey.of("jsc.printers_folder.paper_line", "Paper in the tray: %s");
    private static final TextKey PORT_LINE = TextKey.of("jsc.printers_folder.port_line",
            "Port: the peripheral cable");
    private static final TextKey CHECK = TextKey.of("jsc.printers_folder.check", "\u2713 %s");

    public PrintersFolderApp(final IHostAddress host) {
        this.host = host;
        PrintReplies.expectPrinters(this);
        PacketDistributor.sendToServer(new RequestPrintersPayload(host));
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 260;
    }

    @Override
    public int defaultHeight() {
        return 150;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** The machine whose printers these are. */
    IHostAddress host() {
        return host;
    }

    /** The machine's printers as they now stand. */
    void onPrinters(final List<PrintersPayload.Row> rows) {
        this.printers = List.copyOf(rows);
        if (chosen > printers.size()) {
            chosen = -1;
        }
        if (told != null) {
            told = rowAt(told.pos());
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final int top = y + MENU_H;
        final int bottom = y + height - STATUS_H;
        skin.field(g, x + 1, top, width - 2, bottom - top, false);
        for (int i = 0; i <= printers.size(); i++) {
            final int cx = x + 4 + (i % Math.max(1, (width - 8) / CELL_W)) * CELL_W;
            final int cy = top + 4 + (i / Math.max(1, (width - 8) / CELL_W)) * CELL_H;
            drawIcon(g, font, c, i, cx, cy);
        }
        final String left = GameText.resolve(SELECTED.with(chosen < 0 ? 0 : 1));
        final PrintersPayload.Row row = chosen > 0 && chosen <= printers.size() ? printers.get(chosen - 1) : null;
        final String right = row == null ? "" : GameText.resolve((row.paused() ? PAUSED : READY).with(row.waiting()));
        skin.field(g, x + 1, bottom + 1, 100, STATUS_H - 2, false);
        skin.field(g, x + 103, bottom + 1, width - 105, STATUS_H - 2, false);
        Draw.text(g, font, left, x + 3, bottom + 2, skin.text());
        Draw.text(g, font, right, x + 105, bottom + 2, skin.text());
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        menus.render(g, ctx, x, y, width, height);
        if (context.isOpen()) {
            context.render(g, ctx);
        }
        if (told != null) {
            final List<String> lines = toldLines(told);
            final int wide = Math.max(TOLD_LEAST, lines.stream().mapToInt(font::width).max().orElse(0) + 12);
            toldBox.show(g, ctx, wide, lines.size() * 10 + 8, x, y, width, height);
        }
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public boolean wantsEscape() {
        return context.isOpen() || menus.isOpen();
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (told != null) {
            told = null;
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        final int columns = Math.max(1, (lastW - 8) / CELL_W);
        final int col = (int) ((mouseX - lastX - 4) / CELL_W);
        final int rowIndex = (int) ((mouseY - lastY - MENU_H - 4) / CELL_H);
        final int index = col >= 0 && col < columns && rowIndex >= 0 ? rowIndex * columns + col : -1;
        final int was = chosen;
        chosen = index >= 0 && index <= printers.size() ? index : -1;
        final long now = Util.getMillis();
        final boolean again = chosen >= 0 && chosen == was && now - clickedAt < DOUBLE_CLICK_MS;
        clickedAt = now;
        if (button == 1 && chosen > 0) {
            context.open(printerItems(printers.get(chosen - 1)), (int) mouseX, (int) mouseY, lastX, lastY, lastW,
                    lastH);
        } else if (again && chosen == 0) {
            told = new PrintersPayload.Row(0L, "", ADD_HINT.text(), "", 0, false, 0, false);
        } else if (again) {
            told = printers.get(chosen - 1);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (told != null) {
            told = null;
            return true;
        }
        return context.isOpen() ? context.keyPressed(key, scanCode, modifiers)
                : menus.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("chosen", () -> this.chosen, told -> this.chosen = told)
                .text("open", () -> this.told == null ? "" : Long.toString(this.told.pos()), of -> {
                    this.told = null;
                    for (final PrintersPayload.Row each : this.printers) {
                        if (Long.toString(each.pos()).equals(of)) {
                            this.told = each;
                        }
                    }
                });
    }

    @Override
    public void onClosed() {
        PrintReplies.forget(this);
    }

    /* A printer's own menu: what it opens on, pause, default, purge, properties, close. */
    private List<ContextMenu.Item> printerItems(final PrintersPayload.Row row) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(new ContextMenu.Item(GameText.resolve(OPEN), true, () -> told = row));
        out.add(new ContextMenu.Item(row.paused() ? GameText.resolve(CHECK.with(GameText.resolve(PAUSE)))
                : GameText.resolve(PAUSE), true, () -> act(row, PrinterActionPayload.ACTION_PAUSE)));
        out.add(new ContextMenu.Item(row.chosen() ? GameText.resolve(CHECK.with(GameText.resolve(SET_DEFAULT)))
                : GameText.resolve(SET_DEFAULT), true, () -> act(row, PrinterActionPayload.ACTION_DEFAULT)));
        out.add(new ContextMenu.Item(GameText.resolve(PURGE), row.waiting() > 0,
                () -> act(row, PrinterActionPayload.ACTION_PURGE)));
        out.add(ContextMenu.Item.separator());
        out.add(new ContextMenu.Item(GameText.resolve(PROPERTIES), true, () -> told = row));
        out.add(new ContextMenu.Item(GameText.resolve(CLOSE), true, () -> ActiveDesktop.requestClose(KEY)));
        return out;
    }

    /* The menu bar: File is the chosen printer's menu; Edit chooses; View asks again. */
    private List<ContextMenu.Item> menuItems(final TextKey menu) {
        if (menu == FILE) {
            final PrintersPayload.Row row = chosen > 0 && chosen <= printers.size() ? printers.get(chosen - 1)
                    : null;
            return row != null ? printerItems(row)
                    : List.of(new ContextMenu.Item(GameText.resolve(CLOSE), true,
                            () -> ActiveDesktop.requestClose(KEY)));
        }
        if (menu == EDIT) {
            return List.of(new ContextMenu.Item(GameText.resolve(SELECT_ALL), !printers.isEmpty(), () -> chosen = 1));
        }
        return List.of(new ContextMenu.Item(GameText.resolve(REFRESH), true,
                () -> PacketDistributor.sendToServer(new RequestPrintersPayload(host))));
    }

    private void act(final PrintersPayload.Row row, final int action) {
        PacketDistributor.sendToServer(new PrinterActionPayload(host, row.pos(), action));
    }

    /* One icon in the folder: Add Printer first, then each printer, its name under it, the default checked. */
    private void drawIcon(final GuiGraphics g, final Font font, final Colours c, final int index, final int cx,
                          final int cy) {
        final boolean add = index == 0;
        final PrintersPayload.Row row = add ? null : printers.get(index - 1);
        final ResourceLocation picture = add ? SkinSprites.find("program", "settings", "generic", skin.iconSet())
                : SkinSprites.find("device", iconOf(row), GENERIC_PRINTER, skin.iconSet());
        SkinSprites.draw(g, picture, cx + (CELL_W - 16) / 2, cy, 16, 16, 16);
        if (row != null && row.chosen()) {
            final int tx = cx + (CELL_W - 16) / 2 + 10;
            g.fill(tx, cy + 9, tx + 8, cy + 17, c.paper());
            Draw.outline(g, tx, cy + 9, 8, 8, c.ink());
            g.fill(tx + 2, cy + 12, tx + 3, cy + 14, c.ink());
            g.fill(tx + 3, cy + 13, tx + 4, cy + 15, c.ink());
            g.fill(tx + 4, cy + 11, tx + 5, cy + 14, c.ink());
            g.fill(tx + 5, cy + 10, tx + 6, cy + 12, c.ink());
        }
        final String name = add ? GameText.resolve(ADD_PRINTER) : GameText.resolve(nameOf(row));
        final List<String> lines = wrap(font, name, CELL_W - 4);
        for (int i = 0; i < lines.size(); i++) {
            final String line = lines.get(i);
            final int lw = font.width(line);
            final int lx = cx + (CELL_W - lw) / 2;
            final int ly = cy + 19 + i * 9;
            final boolean selected = index == chosen;
            if (selected) {
                g.fill(lx - 1, ly - 1, lx + lw + 1, ly + 8, c.selection());
            }
            Draw.text(g, font, line, lx, ly, selected ? c.selectedInk() : c.ink());
        }
    }

    /* What a printer opened or asked about tells: its status, its queue, its model, its paper and port. */
    /* What a printer's window is called: its name, or Add Printer's own. */
    private String toldTitle() {
        final PrintersPayload.Row row = told;
        return row == null || row.pos() == 0L ? title() : GameText.resolve(nameOf(row));
    }

    private void drawTold(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                          final int height) {
        final List<String> lines = told == null ? List.of() : toldLines(told);
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, ctx.font(), lines.get(i), x + 6, y + 5 + i * 10, skin.text());
        }
    }

    private List<String> toldLines(final PrintersPayload.Row row) {
        final List<String> lines = new ArrayList<>();
        if (row.pos() == 0L) {
            lines.add(GameText.resolve(row.status()));
        } else {
            lines.add(GameText.resolve(row.status()));
            lines.add(GameText.resolve((row.paused() ? PAUSED : READY).with(row.waiting())));
            lines.add(GameText.resolve(MODEL_LINE.with(nameOf(row))));
            lines.add(GameText.resolve(PAPER_LINE.with(row.paper())));
            lines.add(GameText.resolve(PORT_LINE));
        }
        return lines;
    }

    @Nullable
    private PrintersPayload.Row rowAt(final long pos) {
        for (final PrintersPayload.Row row : printers) {
            if (row.pos() == pos) {
                return row;
            }
        }
        return null;
    }

    private static String iconOf(final PrintersPayload.Row row) {
        final PrinterModel model = PrinterModel.find(row.model());
        return model == null ? GENERIC_PRINTER : model.icon();
    }

    private static Text nameOf(final PrintersPayload.Row row) {
        if (LargeScalePrinters.MODEL.equals(row.model())) {
            return LargeScalePrinters.NAME.text();
        }
        final PrinterModel model = PrinterModel.find(row.model());
        return model == null ? Text.literal(row.model()) : model.displayName().text();
    }

    /* The name in lines no wider than the cell, word by word, as the folder wrapped icon names. */
    private static List<String> wrap(final Font font, final String text, final int width) {
        final List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (final String word : text.split(" ")) {
            final String tried = line.isEmpty() ? word : line + " " + word;
            if (font.width(tried) > width && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines.subList(0, Math.min(3, lines.size()));
    }

    /** The folder's colours, as the palette names them. */
    private record Colours(int paper, int selection, int selectedInk, int ink, int rule) {
    }
}
