/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.bus;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.LogisticsUplinkMenu;
import dev.jstech.computers.integration.create.UplinkActivity;
import dev.jstech.computers.integration.create.UplinkPayload;
import dev.jstech.computers.program.UplinkScript;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ACTIVITY_NOTE_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ACTIVITY_ROW;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ACTIVITY_ROWS;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ACTIVITY_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ADDRESS_BOX_H;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ADDRESS_BOX_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ADDRESS_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.CELL;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.CELL_PITCH;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.CONTROL_H;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.CONTROL_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.CRAFTS_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.FILTERS;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.FLOOR_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.FLOW_H;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.FLOW_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.GRID_COLUMNS;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.GRID_ROWS;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.GRID_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.HEADER_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.HEADER_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.HEADER_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.HEIGHT;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.HINT_LINES;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.HINT_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.IQL_BOX_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.IQL_LINES;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.IQL_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.KEEP_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.LABEL_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.LAMP_SIZE;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.LAMP_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.LAMP_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.LINE;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.MODE_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NAME_H;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NAME_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NAME_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NAME_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NODES;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NODE_GAP;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NODE_H;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NODE_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NODE_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.NOTE_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDERS_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_BUTTON_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_BUTTON_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_CELL_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_MINUS_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_NOTE_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_PLUS_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_STEP_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_VALUE_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.ORDER_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.PLUS_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.RIGHT;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.SCROLL_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.SHOWS_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.SIGMA_BOX_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.SIGMA_LINES;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.SIGMA_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.SOFTWARE_NOTE_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.STEP_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TAB_ACTIVITY;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TAB_CONFIGURE;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TAB_H;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TAB_STOCK;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TAB_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TAB_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TITLE_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.VALUE_W;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.VALUE_X;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.WIDTH;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.codeHeight;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.gridCellAt;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.nodeX;
import static dev.jstech.computers.gui.layout.LogisticsUplinkLayout.tabX;

/**
 * A Logistics Uplink's window (computers/docs/design/implementation.md, "Create"), in a bus's device look as designed:
 * its name bar with the lamp lit while a Packager with a Stock Link stands at its item face, and four tabs. CONFIGURE:
 * its name; the way it is joined (our network, the uplink, the Packager by its address, Create's floor), each lit as
 * it answers; what Create is shown (everything, only the filter's items, all but them), how many of each it keeps,
 * whether it takes Create's orders and whether crafts order from Create. CREATE STOCK: what Create's network holds,
 * ours left out, and an order of one of them. ACTIVITY: its moves, newest first. SOFTWARE: the same from a program.
 */
public final class LogisticsUplinkScreen extends AbstractComputerScreen<LogisticsUplinkMenu> {

    private EditBox nameBox;
    private int tab = TAB_CONFIGURE;
    private int scroll;
    private ItemStack ordering = ItemStack.EMPTY;
    private long orderAmount = DEFAULT_ORDER;

    /* What an order starts at, and what a shift-click steps it by. */
    private static final long DEFAULT_ORDER = 64L;
    private static final long FAR = 16L;
    private static final TextKey[] TAB_WORDS = {BusTexts.TAB_CONFIGURE, UplinkTexts.TAB_STOCK, BusTexts.TAB_ACTIVITY,
            BusTexts.TAB_SOFTWARE};
    /* A day in ticks, an hour, how far past midnight the day starts, minutes an hour. */
    private static final long DAY = 24_000L;
    private static final long HOUR = 1_000L;
    private static final long HOURS_BEFORE_DAWN = 6L;
    private static final long MINUTES = 60L;
    private static final long HOURS_A_DAY = 24L;

    public LogisticsUplinkScreen(final LogisticsUplinkMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
    }

    /** Which tab is shown, from 0: CONFIGURE, CREATE STOCK, ACTIVITY, SOFTWARE. */
    public int tab() {
        return tab;
    }

    /** Shows tab {@code shown}. */
    public void showTab(final int shown) {
        tab = Math.max(TAB_CONFIGURE, Math.min(TAB_W.length - 1, shown));
        nameBox.setVisible(tab == TAB_CONFIGURE);
        if (tab != TAB_CONFIGURE) {
            nameBox.setFocused(false);
        }
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (nameBox.isVisible() && nameBox.isMouseOver(mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        nameBox.setFocused(false);
        if (button == 0) {
            final int x = (int) mouseX - leftPos;
            final int y = (int) mouseY - topPos;
            for (int i = 0; i < TAB_W.length; i++) {
                if (inside(x, y, tabX(i), TAB_Y, TAB_W[i], TAB_H)) {
                    showTab(i);
                    return true;
                }
            }
            final boolean clicked = switch (tab) {
                case TAB_CONFIGURE -> configureClicked(x, y);
                case TAB_STOCK -> stockClicked(x, y);
                default -> false;
            };
            if (clicked) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        if (tab == TAB_STOCK && scrollY != 0) {
            final int rows = (menu.stock().size() + GRID_COLUMNS - 1) / GRID_COLUMNS;
            scroll = Math.max(0, Math.min(Math.max(0, rows - GRID_ROWS), scroll - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int mods) {
        if (nameBox.isFocused()) {
            if (key == InputConstants.KEY_ESCAPE) {
                nameBox.setFocused(false);
                setFocused(null);
                return true;
            }
            nameBox.keyPressed(key, scan, mods);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
        nameBox = new EditBox(font, leftPos + NAME_X + 3, topPos + NAME_Y + 2, NAME_W - 6, NAME_H - 3,
                GameText.component(BusTexts.NAME_FIELD));
        nameBox.setBordered(false);
        nameBox.setTextShadow(false);
        nameBox.setMaxLength(LogisticsUplinkBlockEntity.MAX_NAME);
        nameBox.setTextColor(JsTechTheme.text());
        // The value before the responder, so opening the window sends no rename.
        nameBox.setValue(menu.uplink().name());
        nameBox.setResponder(typed -> PacketDistributor.sendToServer(new UplinkPayload(menu.uplinkPos(),
                UplinkPayload.RENAME, typed, ItemStack.EMPTY, 0L)));
        addRenderableWidget(nameBox);
        showTab(tab);
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        JsTechTheme.headerBar(g, x + HEADER_X, y + HEADER_Y, HEADER_W);
        Draw.text(g, font, GameText.resolve(UplinkTexts.TITLE), x + TITLE_X, y + TITLE_Y, JsTechTheme.text());
        BusDraw.lamp(g, x + LAMP_X, y + LAMP_Y, LAMP_SIZE, menu.uplink().linked());
        for (int i = 0; i < TAB_W.length; i++) {
            final int tx = x + tabX(i);
            final boolean chosen = i == tab;
            if (chosen) {
                JsTechTheme.selectedTab(g, tx, y + TAB_Y, TAB_W[i], TAB_H);
                Draw.outline(g, tx, y + TAB_Y, TAB_W[i], TAB_H, JsTechTheme.accent());
            } else {
                JsTechTheme.button(g, tx, y + TAB_Y, TAB_W[i], TAB_H, hover(mouseX, mouseY, tabX(i), TAB_Y,
                        TAB_W[i], TAB_H));
                Draw.outline(g, tx, y + TAB_Y, TAB_W[i], TAB_H, JsTechTheme.line());
            }
            BusDraw.smallCentered(g, font, BusDraw.clip(font, GameText.resolve(TAB_WORDS[i]), TAB_W[i] - 4),
                    tx + TAB_W[i] / 2, y + TAB_Y + 2, chosen ? JsTechTheme.tabLabelOn() : JsTechTheme.dim());
        }
        switch (tab) {
            case TAB_CONFIGURE -> configure(g, x, y, mouseX, mouseY);
            case TAB_STOCK -> stock(g, x, y, mouseX, mouseY);
            case TAB_ACTIVITY -> activity(g, x, y);
            default -> software(g, x, y);
        }
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        // Everything is drawn with the window in renderBg.
    }

    /* CONFIGURE: the name, the line of joins, what Create is shown, the keep, the orders, the crafts, the hint. */
    private void configure(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        final LogisticsUplinkBlockEntity uplink = menu.uplink();
        BusDraw.small(g, font, GameText.resolve(BusTexts.NAME), x + LABEL_X, y + NAME_Y + 2, JsTechTheme.dim());
        BusDraw.well(g, x + NAME_X, y + NAME_Y, NAME_W, NAME_H);
        joins(g, x, y, uplink);
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.SHOWS_CREATE), x + LABEL_X, y + SHOWS_Y + 6,
                JsTechTheme.dim());
        final List<ItemStack> filter = uplink.filter();
        for (int i = 0; i < FILTERS; i++) {
            BusDraw.cell(g, x + CONTROL_X + i * CELL_PITCH, y + SHOWS_Y, filter.get(i), true);
        }
        options(g, x, y + MODE_Y, mouseX, mouseY, uplink.showsMode(), UplinkTexts.EVERYTHING, BusTexts.ONLY_THESE,
                BusTexts.ALL_BUT);
        BusDraw.small(g, font, GameText.resolve(BusTexts.KEEP), x + LABEL_X, y + KEEP_Y + 2, JsTechTheme.dim());
        BusDraw.button(g, font, "-", x + CONTROL_X, y + KEEP_Y, STEP_W, CONTROL_H,
                hover(mouseX, mouseY, CONTROL_X, KEEP_Y, STEP_W, CONTROL_H));
        BusDraw.well(g, x + VALUE_X, y + KEEP_Y, VALUE_W, CONTROL_H);
        BusDraw.smallCentered(g, font, Long.toString(uplink.keep()), x + VALUE_X + VALUE_W / 2, y + KEEP_Y + 2,
                JsTechTheme.text());
        BusDraw.button(g, font, "+", x + PLUS_X, y + KEEP_Y, STEP_W, CONTROL_H,
                hover(mouseX, mouseY, PLUS_X, KEEP_Y, STEP_W, CONTROL_H));
        BusDraw.small(g, font, BusDraw.clip(font, GameText.resolve(UplinkTexts.KEEP_NOTE), RIGHT - NOTE_X),
                x + NOTE_X, y + KEEP_Y + 2, JsTechTheme.dim());
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.ORDERS), x + LABEL_X, y + ORDERS_Y + 2,
                JsTechTheme.dim());
        options(g, x, y + ORDERS_Y, mouseX, mouseY, uplink.takesOrders() ? 0 : 1, UplinkTexts.TAKE_THEM,
                UplinkTexts.REFUSE);
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.FOR_CRAFTS), x + LABEL_X, y + CRAFTS_Y + 2,
                JsTechTheme.dim());
        options(g, x, y + CRAFTS_Y, mouseX, mouseY, uplink.forCrafts() ? 0 : 1, UplinkTexts.ORDER_FROM_CREATE,
                UplinkTexts.NEVER);
        final List<String> hint = BusDraw.lines(font, GameText.resolve(UplinkTexts.CONFIGURE_HINT), RIGHT - LABEL_X);
        for (int i = 0; i < Math.min(HINT_LINES, hint.size()); i++) {
            BusDraw.small(g, font, hint.get(i), x + LABEL_X, y + HINT_Y + i * LINE, JsTechTheme.dim());
        }
    }

    /* The line of joins: our network, this uplink, the Packager, Create's floor, each lit as it answers. */
    private void joins(final GuiGraphics g, final int x, final int y, final LogisticsUplinkBlockEntity uplink) {
        Grounds.fill(g, x + LABEL_X, y + FLOW_Y, x + RIGHT, y + FLOW_Y + FLOW_H, JsTechTheme.panel());
        Draw.outline(g, x + LABEL_X, y + FLOW_Y, RIGHT - LABEL_X, FLOW_H, JsTechTheme.line());
        final boolean network = !uplink.networkName().isEmpty();
        final boolean linked = uplink.linked();
        final String[] names = {network ? uplink.networkName() : GameText.resolve(UplinkTexts.NO_NETWORK),
                GameText.resolve(UplinkTexts.UPLINK), GameText.resolve(UplinkTexts.PACKAGER),
                GameText.resolve(UplinkTexts.FACTORY_FLOOR)};
        final String[] notes = {GameText.resolve(UplinkTexts.DATA_CABLE), GameText.resolve(UplinkTexts.THIS_BLOCK),
                linked ? GameText.resolve(UplinkTexts.ADDRESS_OF.with(uplink.address()))
                        : GameText.resolve(UplinkTexts.NO_PACKAGER), GameText.resolve(UplinkTexts.BY_STOCK_LINK)};
        final boolean[] lit = {network, true, linked, linked};
        for (int i = 0; i < NODES; i++) {
            final int nx = x + nodeX(i);
            final int ny = y + NODE_Y;
            Grounds.fill(g, nx, ny, nx + NODE_W, ny + NODE_H, lit[i] ? JsTechTheme.hover() : JsTechTheme.panel());
            Draw.outline(g, nx, ny, NODE_W, NODE_H, lit[i] ? JsTechTheme.accent() : JsTechTheme.line());
            BusDraw.lamp(g, nx + 2, ny + 2, 3, lit[i]);
            BusDraw.small(g, font, BusDraw.clip(font, names[i], NODE_W - 8), nx + 7, ny + 2, JsTechTheme.text());
            BusDraw.small(g, font, BusDraw.clip(font, notes[i], NODE_W - 4), nx + 2, ny + 11, JsTechTheme.dim());
            if (i < NODES - 1) {
                arrows(g, nx + NODE_W + 1, ny + NODE_H / 2);
            }
        }
    }

    /* A row of options from CONTROL_X, the one at {@code chosen} lit. */
    private void options(final GuiGraphics g, final int x, final int rowY, final int mouseX, final int mouseY,
                         final int chosen, final TextKey... words) {
        int ox = CONTROL_X;
        for (int i = 0; i < words.length; i++) {
            final String word = GameText.resolve(words[i]);
            final int w = BusDraw.optionWidth(font, word);
            BusDraw.option(g, font, word, x + ox, rowY, w, i == chosen, hover(mouseX, mouseY, ox, rowY - topPos, w,
                    CONTROL_H));
            ox += w + 2;
        }
    }

    /* Which option of a row from CONTROL_X ({@code x}, {@code y}) is on, from 0; -1 for none. */
    private int optionAt(final int x, final int y, final int rowY, final TextKey... words) {
        int ox = CONTROL_X;
        for (int i = 0; i < words.length; i++) {
            final int w = BusDraw.optionWidth(font, GameText.resolve(words[i]));
            if (inside(x, y, ox, rowY, w, CONTROL_H)) {
                return i;
            }
            ox += w + 2;
        }
        return -1;
    }

    private boolean configureClicked(final int x, final int y) {
        for (int i = 0; i < FILTERS; i++) {
            if (inside(x, y, CONTROL_X + i * CELL_PITCH, SHOWS_Y, CELL, CELL)) {
                sendButton(LogisticsUplinkMenu.BUTTON_FILTER + i);
                return true;
            }
        }
        final int mode = optionAt(x, y, MODE_Y, UplinkTexts.EVERYTHING, BusTexts.ONLY_THESE, BusTexts.ALL_BUT);
        if (mode >= 0) {
            sendButton(LogisticsUplinkMenu.BUTTON_SHOWS + mode);
            return true;
        }
        if (inside(x, y, CONTROL_X, KEEP_Y, STEP_W, CONTROL_H)) {
            sendButton(hasShiftDown() ? LogisticsUplinkMenu.BUTTON_KEEP_LESS_MANY
                    : LogisticsUplinkMenu.BUTTON_KEEP_LESS);
            return true;
        }
        if (inside(x, y, PLUS_X, KEEP_Y, STEP_W, CONTROL_H)) {
            sendButton(hasShiftDown() ? LogisticsUplinkMenu.BUTTON_KEEP_MORE_MANY
                    : LogisticsUplinkMenu.BUTTON_KEEP_MORE);
            return true;
        }
        final int orders = optionAt(x, y, ORDERS_Y, UplinkTexts.TAKE_THEM, UplinkTexts.REFUSE);
        if (orders >= 0) {
            sendButton(orders == 0 ? LogisticsUplinkMenu.BUTTON_TAKES : LogisticsUplinkMenu.BUTTON_REFUSES);
            return true;
        }
        final int crafts = optionAt(x, y, CRAFTS_Y, UplinkTexts.ORDER_FROM_CREATE, UplinkTexts.NEVER);
        if (crafts >= 0) {
            sendButton(crafts == 0 ? LogisticsUplinkMenu.BUTTON_CRAFTS : LogisticsUplinkMenu.BUTTON_NO_CRAFTS);
            return true;
        }
        return false;
    }

    /* CREATE STOCK: Create's stock as a grid, scrolled, and the order. */
    private void stock(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.FLOOR), x + LABEL_X, y + FLOOR_Y, JsTechTheme.dim());
        final int floorW = BusDraw.width(font, GameText.resolve(UplinkTexts.FLOOR)) + 6;
        BusDraw.small(g, font, BusDraw.clip(font, GameText.resolve(UplinkTexts.FLOOR_NOTE), RIGHT - LABEL_X - floorW),
                x + LABEL_X + floorW, y + FLOOR_Y, JsTechTheme.dim());
        final List<LogisticsUplinkMenu.Stocked> stock = menu.stock();
        // Create's stock runs down while it is looked at: the grid never stands past what is left of it.
        scroll = Math.max(0, Math.min(scroll, (stock.size() + GRID_COLUMNS - 1) / GRID_COLUMNS - GRID_ROWS));
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int column = 0; column < GRID_COLUMNS; column++) {
                final int index = (scroll + row) * GRID_COLUMNS + column;
                final int cx = x + LABEL_X + column * CELL_PITCH;
                final int cy = y + GRID_Y + row * CELL_PITCH;
                if (index < stock.size()) {
                    BusDraw.cell(g, cx, cy, stock.get(index).item(), false);
                    final String count = shortCount(stock.get(index).count());
                    g.pose().pushPose();
                    g.pose().translate(0, 0, 200);
                    BusDraw.smallRight(g, font, count, cx + CELL, cy + CELL - 6, JsTechTheme.text());
                    g.pose().popPose();
                } else {
                    BusDraw.cell(g, cx, cy, ItemStack.EMPTY, false);
                }
            }
        }
        BusDraw.scrollbar(g, x + SCROLL_X, y + GRID_Y, GRID_ROWS * CELL_PITCH, scroll * CELL_PITCH,
                (stock.size() + GRID_COLUMNS - 1) / GRID_COLUMNS * CELL_PITCH,
                to -> scroll = Math.round((float) to / CELL_PITCH));
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.ORDER), x + LABEL_X, y + ORDER_Y + 6, JsTechTheme.dim());
        BusDraw.cell(g, x + ORDER_CELL_X, y + ORDER_Y, ordering, false);
        BusDraw.button(g, font, "-", x + ORDER_MINUS_X, y + ORDER_STEP_Y, STEP_W, CONTROL_H,
                hover(mouseX, mouseY, ORDER_MINUS_X, ORDER_STEP_Y, STEP_W, CONTROL_H));
        BusDraw.well(g, x + ORDER_VALUE_X, y + ORDER_STEP_Y, VALUE_W, CONTROL_H);
        BusDraw.smallCentered(g, font, Long.toString(orderAmount), x + ORDER_VALUE_X + VALUE_W / 2,
                y + ORDER_STEP_Y + 2, JsTechTheme.text());
        BusDraw.button(g, font, "+", x + ORDER_PLUS_X, y + ORDER_STEP_Y, STEP_W, CONTROL_H,
                hover(mouseX, mouseY, ORDER_PLUS_X, ORDER_STEP_Y, STEP_W, CONTROL_H));
        BusDraw.option(g, font, GameText.resolve(UplinkTexts.ORDER), x + ORDER_BUTTON_X, y + ORDER_STEP_Y,
                ORDER_BUTTON_W, !ordering.isEmpty(), hover(mouseX, mouseY, ORDER_BUTTON_X, ORDER_STEP_Y,
                        ORDER_BUTTON_W, CONTROL_H));
        final List<String> note = BusDraw.lines(font, GameText.resolve(UplinkTexts.ORDER_NOTE), RIGHT - LABEL_X);
        for (int i = 0; i < Math.min(2, note.size()); i++) {
            BusDraw.small(g, font, note.get(i), x + LABEL_X, y + ORDER_NOTE_Y + i * LINE, JsTechTheme.dim());
        }
    }

    private boolean stockClicked(final int x, final int y) {
        final int cell = gridCellAt(x, y);
        final List<LogisticsUplinkMenu.Stocked> stock = menu.stock();
        if (cell >= 0 && scroll * GRID_COLUMNS + cell < stock.size()) {
            ordering = stock.get(scroll * GRID_COLUMNS + cell).item().copyWithCount(1);
            return true;
        }
        final long step = hasShiftDown() ? FAR : 1L;
        if (inside(x, y, ORDER_MINUS_X, ORDER_STEP_Y, STEP_W, CONTROL_H)) {
            orderAmount = Math.max(1L, orderAmount - step);
            return true;
        }
        if (inside(x, y, ORDER_PLUS_X, ORDER_STEP_Y, STEP_W, CONTROL_H)) {
            orderAmount = Math.min(UplinkPayload.MOST_ORDERED, orderAmount + step);
            return true;
        }
        if (inside(x, y, ORDER_BUTTON_X, ORDER_STEP_Y, ORDER_BUTTON_W, CONTROL_H) && !ordering.isEmpty()) {
            PacketDistributor.sendToServer(new UplinkPayload(menu.uplinkPos(), UplinkPayload.ORDER, "", ordering,
                    orderAmount));
            return true;
        }
        return false;
    }

    /* ACTIVITY: its moves, newest first, each with what it means as an Operation's state. */
    private void activity(final GuiGraphics g, final int x, final int y) {
        final List<UplinkActivity.Entry> entries = menu.uplink().activity().entries();
        if (entries.isEmpty()) {
            BusDraw.small(g, font, GameText.resolve(BusTexts.NOTHING_YET), x + LABEL_X, y + ACTIVITY_Y + 2,
                    JsTechTheme.dim());
        }
        for (int i = 0; i < Math.min(ACTIVITY_ROWS, entries.size()); i++) {
            final UplinkActivity.Entry entry = entries.get(i);
            final int ry = y + ACTIVITY_Y + i * ACTIVITY_ROW;
            BusDraw.bar(g, x + LABEL_X, ry, RIGHT - LABEL_X, ACTIVITY_ROW - 1, false);
            final String clock = clock(entry.dayTime());
            BusDraw.small(g, font, clock, x + LABEL_X + 2, ry + 2, JsTechTheme.dim());
            final String status = GameText.resolve(status(entry.kind()));
            final int statusW = BusDraw.width(font, status);
            BusDraw.smallRight(g, font, status, x + RIGHT - 2, ry + 2, colour(entry.kind()));
            final int left = LABEL_X + 4 + BusDraw.width(font, clock);
            final String what = entry.what() + " x" + entry.amount() + "  " + GameText.resolve(why(entry));
            BusDraw.small(g, font, BusDraw.clip(font, what, RIGHT - left - statusW - 6), x + left, ry + 2,
                    JsTechTheme.text());
        }
        final List<String> note = BusDraw.lines(font, GameText.resolve(UplinkTexts.ACTIVITY_NOTE), RIGHT - LABEL_X);
        for (int i = 0; i < Math.min(2, note.size()); i++) {
            BusDraw.small(g, font, note.get(i), x + LABEL_X, y + ACTIVITY_NOTE_Y + i * LINE, JsTechTheme.dim());
        }
    }

    /* SOFTWARE: the address a program finds it by, the IQL and the Sigma of what this window does. */
    private void software(final GuiGraphics g, final int x, final int y) {
        final LogisticsUplinkBlockEntity uplink = menu.uplink();
        final String name = uplink.answersTo();
        final String item = ordering.isEmpty() ? (menu.stock().isEmpty() ? "" : menu.stock().getFirst().item()
                .getHoverName().getString()) : ordering.getHoverName().getString();
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.ADDRESS), x + LABEL_X, y + ADDRESS_Y, JsTechTheme.dim());
        BusDraw.code(g, x + LABEL_X, y + ADDRESS_BOX_Y, RIGHT - LABEL_X, ADDRESS_BOX_H);
        BusDraw.small(g, font, BusDraw.clip(font, UplinkScript.address(name), RIGHT - LABEL_X - 6), x + LABEL_X + 3,
                y + ADDRESS_BOX_Y + 3, JsTechTheme.accent2());
        code(g, x, y + IQL_Y, y + IQL_BOX_Y, UplinkTexts.IQL, UplinkScript.iql(name, item, uplink.keep()),
                IQL_LINES);
        code(g, x, y + SIGMA_Y, y + SIGMA_BOX_Y, UplinkTexts.SIGMA, UplinkScript.sigma(name, item, uplink.keep()),
                SIGMA_LINES);
        BusDraw.small(g, font, GameText.resolve(UplinkTexts.SOFTWARE_NOTE), x + LABEL_X, y + SOFTWARE_NOTE_Y,
                JsTechTheme.dim());
    }

    private void code(final GuiGraphics g, final int x, final int labelY, final int boxY, final TextKey label,
                      final List<String> lines, final int most) {
        BusDraw.small(g, font, GameText.resolve(label), x + LABEL_X, labelY, JsTechTheme.dim());
        BusDraw.code(g, x + LABEL_X, boxY, RIGHT - LABEL_X, codeHeight(most));
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            BusDraw.small(g, font, BusDraw.clip(font, lines.get(i), RIGHT - LABEL_X - 6), x + LABEL_X + 3,
                    boxY + 3 + i * LINE, JsTechTheme.accent2());
        }
    }

    /* Two arrows, one each way, in the gap between two joins: what crosses there crosses both ways. */
    private static void arrows(final GuiGraphics g, final int x, final int cy) {
        final int colour = JsTechTheme.accent();
        g.fill(x, cy - 2, x + NODE_GAP - 2, cy - 1, colour);
        g.fill(x + NODE_GAP - 3, cy - 3, x + NODE_GAP - 2, cy, colour);
        g.fill(x, cy + 1, x + NODE_GAP - 2, cy + 2, colour);
        g.fill(x, cy, x + 1, cy + 3, colour);
    }

    private static boolean inside(final int x, final int y, final int bx, final int by, final int w, final int h) {
        return x >= bx && x < bx + w && y >= by && y < by + h;
    }

    /* What a move was, as its row says it. */
    private static Text why(final UplinkActivity.Entry entry) {
        final String where = entry.address().isEmpty() ? "?" : entry.address();
        return switch (entry.kind()) {
            case UplinkActivity.PACKED -> UplinkTexts.PACKED.with(where);
            case UplinkActivity.UNPACKED -> UplinkTexts.UNPACKED.with(where);
            case UplinkActivity.ORDERED -> UplinkTexts.ORDERED.text();
            case UplinkActivity.ARRIVED -> UplinkTexts.ARRIVED.text();
            case UplinkActivity.KEPT_BACK -> UplinkTexts.KEPT_BACK.text();
            default -> UplinkTexts.REFUSED.text();
        };
    }

    /* A move as an Operation's state: done, waiting, kept back, or failed. */
    private static TextKey status(final byte kind) {
        return switch (kind) {
            case UplinkActivity.ORDERED -> BusTexts.STATUS_WAITING;
            case UplinkActivity.KEPT_BACK -> BusTexts.STATUS_LOCKED;
            case UplinkActivity.REFUSED -> UplinkTexts.STATUS_FAILED;
            default -> BusTexts.STATUS_COMPLETED;
        };
    }

    private static int colour(final byte kind) {
        return switch (kind) {
            case UplinkActivity.ORDERED -> JsTechTheme.amber();
            case UplinkActivity.KEPT_BACK, UplinkActivity.REFUSED -> JsTechTheme.red();
            default -> JsTechTheme.green();
        };
    }

    /* The time of day as a clock reads it: the day starts at six. */
    private static String clock(final long dayTime) {
        final long day = Math.floorMod(dayTime, DAY);
        return String.format(Locale.ROOT, "%02d:%02d", (day / HOUR + HOURS_BEFORE_DAWN) % HOURS_A_DAY,
                day % HOUR * MINUTES / HOUR);
    }

    /* A count as a cell shows it: 640, 1.2k, 2k. */
    private static String shortCount(final long count) {
        if (count < 1000L) {
            return Long.toString(count);
        }
        final String written = String.format(Locale.ROOT, "%.1f", count / 1000.0);
        return (written.endsWith(".0") ? written.substring(0, written.length() - 2) : written) + "k";
    }
}
