/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.gui.layout.CryptoShopTerminalLayout;
import dev.jstech.computers.menu.CryptoShopTerminalMenu;
import dev.jstech.computers.shop.ShopTrade;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Inventory;

import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BASKET_PITCH;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BASKET_ROWS;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BASKET_ROW_Y;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BASKET_X;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BUTTON_W;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BUTTON_X;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.BUTTON_Y;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.LIST_W;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.LIST_X;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.ROWS;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.ROW_H;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.ROW_Y;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.TAB_H;
import static dev.jstech.computers.gui.layout.CryptoShopTerminalLayout.TAB_Y;

/**
 * The Crypto Shop Terminal's window (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"), as approved:
 * what it sells with each price and what is left, a click putting one in the basket and a right-click taking it out;
 * the basket's total, the wallet that pays and the button; the tray, the stick's slot, today's sales and the shop.
 * Selling to the shop and collecting an OpenSouk order use the same window, by their tabs.
 */
public final class CryptoShopTerminalScreen extends AbstractContainerScreen<CryptoShopTerminalMenu> {

    private static final TextKey[] TABS = {ShopTerminalTexts.TAB_BUY, ShopTerminalTexts.TAB_SELL,
        ShopTerminalTexts.TAB_COLLECT};
    private static final int[] TAB_X = {13, 51, 104};
    private static final int OFF_SCREEN = -10_000;
    /* A line of what an empty list says, in the small letters. */
    private static final int EMPTY_LINE = 9;

    public CryptoShopTerminalScreen(final CryptoShopTerminalMenu menu, final Inventory inventory,
                                    final Component title) {
        super(menu, inventory, title);
        this.imageWidth = CryptoShopTerminalLayout.WIDTH;
        this.imageHeight = CryptoShopTerminalLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final int mx = (int) mouseX - leftPos;
        final int my = (int) mouseY - topPos;
        final CryptoShopTerminalMenu.View view = menu.view();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, TAB_X[i] - 2, TAB_Y - 1, tabWidth(i) + 4, TAB_H + 2)) {
                press(CryptoShopTerminalMenu.BUTTON_TAB + i);
                return true;
            }
        }
        for (int row = 0; row < ROWS && row < view.rows().size(); row++) {
            if (inside(mx, my, LIST_X + 1, ROW_Y + row * ROW_PITCH, LIST_W - 2, ROW_H)) {
                if (view.tab() == CryptoShopTerminalMenu.TAB_COLLECT) {
                    press(CryptoShopTerminalMenu.BUTTON_COLLECT + row);
                } else if (view.tab() == CryptoShopTerminalMenu.TAB_BUY) {
                    press((button == 1 ? CryptoShopTerminalMenu.BUTTON_LESS : CryptoShopTerminalMenu.BUTTON_ADD) + row);
                }
                return true;
            }
        }
        if (inside(mx, my, BUTTON_X, BUTTON_Y, BUTTON_W, BUTTON_H)) {
            press(switch (view.tab()) {
                case CryptoShopTerminalMenu.TAB_SELL -> CryptoShopTerminalMenu.BUTTON_SELL;
                case CryptoShopTerminalMenu.TAB_COLLECT -> CryptoShopTerminalMenu.BUTTON_COLLECT;
                default -> view.coldkey() ? CryptoShopTerminalMenu.BUTTON_SIGN : CryptoShopTerminalMenu.BUTTON_PAY;
            });
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Presses the menu's button {@code id}, as a click does: for the client tests too. */
    public void press(final int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final CryptoShopTerminalMenu.View view = menu.view();
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        JsTechTheme.headerBar(g, x + CryptoShopTerminalLayout.HEADER_X, y + CryptoShopTerminalLayout.HEADER_Y,
                CryptoShopTerminalLayout.HEADER_W);
        JsTechTheme.textS(g, font, GameText.resolve(ShopTerminalTexts.TITLE), x + CryptoShopTerminalLayout.TITLE_X,
                y + CryptoShopTerminalLayout.TITLE_Y, JsTechTheme.accent());
        final String named = (view.shop().isEmpty() ? view.terminal()
                : GameText.resolve(ShopTerminalTexts.HEADER.with(view.shop(), view.terminal())))
                .toUpperCase(Locale.ROOT);
        final int right = x + CryptoShopTerminalLayout.HEADER_X + CryptoShopTerminalLayout.HEADER_W - 5;
        JsTechTheme.textSRight(g, font, named, right, y + CryptoShopTerminalLayout.TITLE_Y, JsTechTheme.amber());
        g.fill(right - JsTechTheme.widthS(font, named) - 5, y + CryptoShopTerminalLayout.TITLE_Y + 1,
                right - JsTechTheme.widthS(font, named) - 2, y + CryptoShopTerminalLayout.TITLE_Y + 4,
                view.linked() ? JsTechTheme.amber() : JsTechTheme.red());
        list(g, x, y, view);
        basket(g, x, y, view);
        lower(g, x, y, view);
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
    }

    /* The tabs and the list: what the terminal sells, buys, or holds for an OpenSouk buyer. */
    private void list(final GuiGraphics g, final int x, final int y, final CryptoShopTerminalMenu.View view) {
        JsTechTheme.panel(g, x + LIST_X, y + CryptoShopTerminalLayout.LIST_Y, LIST_W,
                CryptoShopTerminalLayout.LIST_H);
        for (int i = 0; i < TABS.length; i++) {
            final boolean on = view.tab() == i;
            JsTechTheme.textS(g, font, GameText.resolve(TABS[i]), x + TAB_X[i], y + TAB_Y, on ? JsTechTheme.accent()
                    : JsTechTheme.dim());
            if (on) {
                g.fill(x + TAB_X[i] - 2, y + TAB_Y + TAB_H - 1, x + TAB_X[i] + tabWidth(i) + 2, y + TAB_Y + TAB_H,
                        JsTechTheme.accent());
            }
        }
        final TextKey caption = switch (view.tab()) {
            case CryptoShopTerminalMenu.TAB_SELL -> ShopTerminalTexts.WE_BUY;
            case CryptoShopTerminalMenu.TAB_COLLECT -> ShopTerminalTexts.WAITING;
            default -> ShopTerminalTexts.FOR_SALE;
        };
        JsTechTheme.textS(g, font, GameText.resolve(caption), x + LIST_X + 4, y + CryptoShopTerminalLayout.CAPTION_Y,
                JsTechTheme.dim());
        if (view.tab() != CryptoShopTerminalMenu.TAB_COLLECT) {
            JsTechTheme.textSRight(g, font, GameText.resolve(ShopTerminalTexts.TRC), x + LIST_X + LIST_W - 4,
                    y + CryptoShopTerminalLayout.CAPTION_Y, JsTechTheme.dim());
        }
        final List<CryptoShopTerminalMenu.Row> rows = view.rows();
        if (rows.isEmpty()) {
            final String empty = GameText.resolve(view.tab() == CryptoShopTerminalMenu.TAB_COLLECT
                    ? ShopTerminalTexts.NOTHING_WAITING : ShopTerminalTexts.NOTHING_LISTED);
            final List<String> lines = wrap(empty, LIST_W - 8);
            for (int i = 0; i < lines.size(); i++) {
                JsTechTheme.textS(g, font, lines.get(i), x + LIST_X + 4, y + ROW_Y + 2 + i * EMPTY_LINE,
                        JsTechTheme.dim());
            }
        }
        for (int row = 0; row < ROWS && row < rows.size(); row++) {
            final CryptoShopTerminalMenu.Row shown = rows.get(row);
            final int ry = y + ROW_Y + row * ROW_PITCH;
            final boolean inBasket = row < view.basket().size() && view.basket().get(row) > 0;
            if (inBasket) {
                g.fill(x + LIST_X + 1, ry, x + LIST_X + LIST_W - 1, ry + ROW_H, JsTechTheme.tabOn());
                g.fill(x + LIST_X + 1, ry, x + LIST_X + 2, ry + ROW_H, JsTechTheme.accent());
            }
            g.renderItem(shown.icon(), x + LIST_X + 3, ry);
            JsTechTheme.textS(g, font, Texts.clip(font, shown.name(), 120), x + LIST_X + 21, ry + 2,
                    JsTechTheme.text());
            final String under;
            if (view.tab() == CryptoShopTerminalMenu.TAB_COLLECT) {
                under = GameText.resolve(ShopTerminalTexts.ORDER_COUNT.with(shown.left()));
            } else if (view.tab() == CryptoShopTerminalMenu.TAB_SELL) {
                under = GameText.resolve(ShopTerminalTexts.EACH);
            } else {
                under = shown.left() <= 0 ? GameText.resolve(ShopTerminalTexts.SOLD_OUT)
                        : GameText.resolve(ShopTerminalTexts.LEFT.with(grouped(shown.left())));
            }
            JsTechTheme.textS(g, font, under, x + LIST_X + 21, ry + 9, shown.left() <= 0
                    && view.tab() == CryptoShopTerminalMenu.TAB_BUY ? JsTechTheme.red() : JsTechTheme.dim());
            if (view.tab() != CryptoShopTerminalMenu.TAB_COLLECT) {
                JsTechTheme.textRight(g, font, Trc.money(shown.price()), x + LIST_X + LIST_W - 4, ry + 4,
                        JsTechTheme.amber());
            }
        }
    }

    /* The basket, its total, the wallet that pays or is paid, the button and the hint. */
    private void basket(final GuiGraphics g, final int x, final int y, final CryptoShopTerminalMenu.View view) {
        JsTechTheme.panel(g, x + BASKET_X, y + CryptoShopTerminalLayout.BASKET_Y, CryptoShopTerminalLayout.BASKET_W,
                CryptoShopTerminalLayout.BASKET_H);
        final int bx = x + BASKET_X + 4;
        final int right = x + BASKET_X + CryptoShopTerminalLayout.BASKET_W - 4;
        final boolean buying = view.tab() == CryptoShopTerminalMenu.TAB_BUY;
        final boolean selling = view.tab() == CryptoShopTerminalMenu.TAB_SELL;
        JsTechTheme.textS(g, font, GameText.resolve(buying ? ShopTerminalTexts.BASKET : selling
                ? ShopTerminalTexts.TO_SELL : ShopTerminalTexts.COLLECTING), bx, y + 32, JsTechTheme.dim());
        long total = 0L;
        if (buying) {
            int shownRows = 0;
            int more = 0;
            for (int i = 0; i < view.basket().size() && i < view.rows().size(); i++) {
                final int count = view.basket().get(i);
                if (count <= 0) {
                    continue;
                }
                final CryptoShopTerminalMenu.Row row = view.rows().get(i);
                total += row.price() * count;
                if (shownRows >= BASKET_ROWS) {
                    more++;
                    continue;
                }
                final int ry = y + BASKET_ROW_Y + shownRows * BASKET_PITCH;
                g.renderItem(row.icon(), bx, ry - 4);
                JsTechTheme.textS(g, font, Texts.clip(font, GameText.resolve(ShopTerminalTexts.TIMES.with(row.name(),
                        count)), 90), bx + 18, ry, JsTechTheme.text());
                JsTechTheme.textSRight(g, font, GameText.resolve(ShopTerminalTexts.AMOUNT.with(Trc.money(
                        row.price() * count))), right, ry, JsTechTheme.text());
                shownRows++;
            }
            if (more > 0) {
                JsTechTheme.textS(g, font, GameText.resolve(ShopTerminalTexts.MORE.with(more)), bx + 18,
                        y + BASKET_ROW_Y + BASKET_ROWS * BASKET_PITCH - 4, JsTechTheme.dim());
            }
        } else if (selling) {
            total = view.sellWorth();
        }
        JsTechTheme.hLine(g, bx, y + CryptoShopTerminalLayout.RULE_Y, right - bx);
        JsTechTheme.textS(g, font, GameText.resolve(ShopTerminalTexts.TOTAL), bx, y + CryptoShopTerminalLayout.TOTAL_Y
                + 2, JsTechTheme.dim());
        if (view.tab() != CryptoShopTerminalMenu.TAB_COLLECT) {
            JsTechTheme.textRight(g, font, GameText.resolve(ShopTerminalTexts.AMOUNT.with(Trc.money(total))), right,
                    y + CryptoShopTerminalLayout.TOTAL_Y, JsTechTheme.amber());
        }
        JsTechTheme.textS(g, font, GameText.resolve(selling ? ShopTerminalTexts.PAID_TO_STICK
                : ShopTerminalTexts.WALLET_ON_STICK), bx, y + CryptoShopTerminalLayout.WALLET_CAPTION_Y,
                JsTechTheme.dim());
        JsTechTheme.textS(g, font, view.wallet().isEmpty() ? GameText.resolve(ShopTerminalTexts.NO_WALLET)
                : view.wallet(), bx, y + CryptoShopTerminalLayout.WALLET_Y, view.wallet().isEmpty()
                ? JsTechTheme.dim() : JsTechTheme.text());
        if (!view.wallet().isEmpty()) {
            JsTechTheme.textSRight(g, font, GameText.resolve(ShopTerminalTexts.AMOUNT.with(Trc.money(
                    view.balance()))), right, y + CryptoShopTerminalLayout.WALLET_Y, JsTechTheme.accent());
        }
        final String label = switch (view.tab()) {
            case CryptoShopTerminalMenu.TAB_SELL -> GameText.resolve(ShopTerminalTexts.SELL_FOR.with(
                    Trc.money(total)));
            case CryptoShopTerminalMenu.TAB_COLLECT -> GameText.resolve(ShopTerminalTexts.COLLECT);
            default -> view.coldkey() ? GameText.resolve(ShopTerminalTexts.SIGN)
                    : GameText.resolve(ShopTerminalTexts.PAY.with(Trc.money(total)));
        };
        g.fill(x + BUTTON_X, y + BUTTON_Y, x + BUTTON_X + BUTTON_W, y + BUTTON_Y + BUTTON_H, JsTechTheme.screen());
        JsTechTheme.button(g, x + BUTTON_X, y + BUTTON_Y, BUTTON_W, BUTTON_H, false);
        JsTechTheme.textSCenter(g, font, label, x + BUTTON_X + BUTTON_W / 2, y + BUTTON_Y + 3, JsTechTheme.accent());
        final TextKey[] hint = view.tab() == CryptoShopTerminalMenu.TAB_SELL
                ? new TextKey[] {ShopTerminalTexts.HINT_SELL} : view.tab() == CryptoShopTerminalMenu.TAB_COLLECT
                ? new TextKey[] {ShopTerminalTexts.HINT_COLLECT}
                : new TextKey[] {ShopTerminalTexts.HINT_TAP, ShopTerminalTexts.HINT_STICK};
        int hy = y + CryptoShopTerminalLayout.HINT_Y;
        final ShopTrade.Result result = ShopTrade.Result.find(view.note());
        if (result != null) {
            for (final String line : wrap(GameText.resolve(said(result, selling)), right - bx)) {
                JsTechTheme.textS(g, font, line, bx, hy, result == ShopTrade.Result.DONE ? JsTechTheme.green()
                        : JsTechTheme.amber());
                hy += 8;
            }
            return;
        }
        for (final TextKey line : hint) {
            JsTechTheme.textS(g, font, GameText.resolve(line), bx, hy, JsTechTheme.amber());
            hy += 8;
        }
    }

    /* The slots under the panels, their captions, and today's sales and the shop. */
    private void lower(final GuiGraphics g, final int x, final int y, final CryptoShopTerminalMenu.View view) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                JsTechTheme.slot(g, x + CryptoShopTerminalLayout.INVENTORY_X + col * 18,
                        y + CryptoShopTerminalLayout.INVENTORY_Y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            JsTechTheme.slot(g, x + CryptoShopTerminalLayout.INVENTORY_X + col * 18,
                    y + CryptoShopTerminalLayout.INVENTORY_Y + 58);
        }
        JsTechTheme.textS(g, font, GameText.resolve(view.tab() == CryptoShopTerminalMenu.TAB_SELL
                ? ShopTerminalTexts.IN : ShopTerminalTexts.OUT), x + CryptoShopTerminalLayout.TRAY_X - 1,
                y + CryptoShopTerminalLayout.SLOT_CAPTION_Y, JsTechTheme.dim());
        for (int i = 0; i < CryptoShopTerminalLayout.TRAY; i++) {
            JsTechTheme.slot(g, x + CryptoShopTerminalLayout.TRAY_X - 1 + i * 18,
                    y + CryptoShopTerminalLayout.SLOT_Y - 1);
        }
        JsTechTheme.textS(g, font, GameText.resolve(ShopTerminalTexts.STICK), x + CryptoShopTerminalLayout.STICK_X - 1,
                y + CryptoShopTerminalLayout.SLOT_CAPTION_Y, JsTechTheme.dim());
        JsTechTheme.slot(g, x + CryptoShopTerminalLayout.STICK_X - 1, y + CryptoShopTerminalLayout.SLOT_Y - 1);
        box(g, x, y, CryptoShopTerminalLayout.SOLD_Y, GameText.resolve(ShopTerminalTexts.SOLD_TODAY),
                GameText.resolve(ShopTerminalTexts.SOLD_VALUE.with(view.soldItems(), Trc.money(view.soldTrc()))));
        box(g, x, y, CryptoShopTerminalLayout.SHOP_Y, GameText.resolve(ShopTerminalTexts.SHOP),
                view.linked() ? view.network() : GameText.resolve(ShopTerminalTexts.NO_CABLE));
    }

    private void box(final GuiGraphics g, final int x, final int y, final int by, final String caption,
                     final String value) {
        JsTechTheme.panel(g, x + CryptoShopTerminalLayout.BOX_X, y + by, CryptoShopTerminalLayout.BOX_W,
                CryptoShopTerminalLayout.BOX_H);
        JsTechTheme.textS(g, font, caption, x + CryptoShopTerminalLayout.BOX_X + 4, y + by + 3, JsTechTheme.dim());
        final String clipped = Texts.clip(font, value, (int) ((CryptoShopTerminalLayout.BOX_W - 8)
                / JsTechTheme.small()));
        JsTechTheme.textSRight(g, font, clipped, x + CryptoShopTerminalLayout.BOX_X + CryptoShopTerminalLayout.BOX_W
                - 4, y + by + 11, JsTechTheme.text());
    }

    private int tabWidth(final int tab) {
        return JsTechTheme.widthS(font, GameText.resolve(TABS[tab]));
    }

    private List<String> wrap(final String text, final int width) {
        return font.getSplitter().splitLines(text, (int) (width / JsTechTheme.small()), Style.EMPTY).stream()
                .map(FormattedText::getString).toList();
    }

    /* What came of the last trade, in words; a trade done while selling is paid, not handed out. */
    private static TextKey said(final ShopTrade.Result result, final boolean selling) {
        return switch (result) {
            case DONE -> selling ? ShopTerminalTexts.RESULT_SOLD : ShopTerminalTexts.RESULT_DONE;
            case NO_NETWORK -> ShopTerminalTexts.RESULT_NO_NETWORK;
            case NO_SHOP -> ShopTerminalTexts.RESULT_NO_SHOP;
            case NO_WALLET -> ShopTerminalTexts.RESULT_NO_WALLET;
            case SIGN_ON_COLDKEY -> ShopTerminalTexts.RESULT_SIGN;
            case TOO_LITTLE -> ShopTerminalTexts.RESULT_TOO_LITTLE;
            case NO_STOCK -> ShopTerminalTexts.RESULT_NO_STOCK;
            case TRAY_FULL -> ShopTerminalTexts.RESULT_TRAY_FULL;
            case NOTHING -> ShopTerminalTexts.RESULT_NOTHING;
            case SHOP_CANNOT_PAY -> ShopTerminalTexts.RESULT_SHOP_CANNOT_PAY;
            case NOT_FOR_YOU -> ShopTerminalTexts.RESULT_NOT_FOR_YOU;
            case CHANGED -> ShopTerminalTexts.RESULT_CHANGED;
        };
    }

    private static boolean inside(final int mx, final int my, final int x, final int y, final int w, final int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static String grouped(final long count) {
        return String.format(Locale.ROOT, "%,d", count);
    }
}
