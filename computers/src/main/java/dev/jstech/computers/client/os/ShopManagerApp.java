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
import dev.jstech.computers.operation.payload.shop.ShopManagerPayload;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.client.os.TabbedWindowLook.FIELD_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.HEADER_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.PAD;
import static dev.jstech.computers.client.os.TabbedWindowLook.ROW_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.STATUS_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.TAB_H;

/**
 * Shop Manager (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): the shop of its computer's network.
 * Its Listings, what the terminals sell out of the network's storage at their prices in TRC; We buy, what they buy;
 * Sales, the log of both; Terminals, each by its name, where it stands, what it sells and took today, renamed here;
 * and Settings, the shop's name and the wallets it is paid into and buys with.
 */
@PaletteHolder
public final class ShopManagerApp implements IDesktopApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final TabStrip tabs;
    private final ColumnHeader sellColumns;
    private final ColumnHeader buyColumns;
    private final ListView<ShopManagerPayload.Offer> offerList;
    private final ColumnHeader logColumns;
    private final ListView<ShopManagerPayload.Logged> logList;
    private final ColumnHeader terminalColumns;
    private final ListView<ShopManagerPayload.Terminal> terminalList;
    private final Button add;
    private final Button change;
    private final Button remove;
    private final TextField renameField;
    private final Button rename;
    private final TextField nameField;
    private final Dropdown payoutChoice;
    private final Dropdown buyChoice;
    private final Popup popup;
    private final TextField itemField;
    private final ListView<ShopItemSearch.Row> itemList;
    private final ShopItemSearch items = new ShopItemSearch();
    private final TextField priceField;
    private final TextField terminalsField;
    private final Button popupDone;
    private final Button popupCancel;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private ShopManagerPayload.State state;
    private int tab;
    private boolean changing;
    private long lastRequestMillis;
    private int lastMouseX;
    private int lastMouseY;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/shop_manager",
            new Colours(0xFF1E8E3E, 0xFFB06000, 0xFFC5221F));
    private static final TextKey[] TABS = {ShopManagerTexts.LISTINGS, ShopManagerTexts.WE_BUY, ShopManagerTexts.SALES,
        ShopManagerTexts.TERMINALS, ShopManagerTexts.SETTINGS};
    private static final int LISTINGS = 0;
    private static final int WE_BUY = 1;
    private static final int SALES = 2;
    private static final int TERMINALS = 3;
    private static final int SETTINGS = 4;
    private static final int[] OFFER_PERCENTS = {33, 48, 66, 78};
    private static final int[] LOG_PERCENTS = {15, 30, 60, 74};
    private static final int[] TERMINAL_PERCENTS = {15, 41, 60, 77};
    private static final int LABEL_W = 120;
    private static final int BUTTON_W = 93;
    private static final int POPUP_W = 300;
    private static final int POPUP_H = 76;
    private static final int POPUP_ADD_H = 190;
    private static final int ITEM_ROWS = 6;
    private static final int ITEM_WORDS = 64;
    private static final long REFRESH_MILLIS = 2000L;
    private static final long HOUR_TICKS = 1000L;
    private static final long MINUTES = 60L;
    /* A day of the game begins at six in the morning. */
    private static final long DAWN_HOURS = 6L;

    private static final ProgramWindows<ShopManagerApp> WINDOWS = new ProgramWindows<>();

    /** Shop Manager on the computer at {@code host}. */
    public ShopManagerApp(final IHostAddress host) {
        this.host = host;
        tabs = root.add(new TabStrip(words(TABS)).fitToLabels(16).setOnSelect(index -> {
            tab = index;
            offerListSelect(-1);
        }));
        sellColumns = root.add(TabbedWindowLook.header(words(ShopManagerTexts.COLUMN_ITEM,
                ShopManagerTexts.COLUMN_PRICE, ShopManagerTexts.COLUMN_STORAGE, ShopManagerTexts.COLUMN_SOLD,
                ShopManagerTexts.COLUMN_ON)));
        buyColumns = root.add(TabbedWindowLook.header(words(ShopManagerTexts.COLUMN_ITEM, ShopManagerTexts.COLUMN_PRICE,
                ShopManagerTexts.COLUMN_STORAGE, ShopManagerTexts.COLUMN_BOUGHT, ShopManagerTexts.COLUMN_ON)));
        offerList = root.add(new ListView<>(this::offers, ROW_H, this::renderOffer));
        logColumns = root.add(TabbedWindowLook.header(words(ShopManagerTexts.COLUMN_WHEN,
                ShopManagerTexts.COLUMN_TERMINAL, ShopManagerTexts.COLUMN_WHAT, ShopManagerTexts.COLUMN_TRC,
                ShopManagerTexts.COLUMN_PAID)));
        logList = root.add(new ListView<>(this::log, ROW_H, this::renderLogged));
        terminalColumns = root.add(TabbedWindowLook.header(words(ShopManagerTexts.COLUMN_NAME,
                ShopManagerTexts.COLUMN_WHERE, ShopManagerTexts.COLUMN_SELLS, ShopManagerTexts.COLUMN_TODAY,
                ShopManagerTexts.COLUMN_STATE)));
        terminalList = root.add(new ListView<>(this::terminals, ROW_H, this::renderTerminal)
                .setOnClick((index, button, mx, my) -> pickTerminal(index)));
        add = root.add(new Button(() -> GameText.resolve(tab == WE_BUY ? ShopManagerTexts.ADD_BUY
                : ShopManagerTexts.ADD_LISTING), this::openAdd).setPrimary(true));
        change = root.add(new Button(GameText.resolve(ShopManagerTexts.CHANGE_PRICE), this::openChange));
        remove = root.add(new Button(GameText.resolve(ShopManagerTexts.REMOVE), this::removeChosen));
        renameField = root.add(new TextField(ShopBook.NAME_MOST).setOnEnter(text -> renameChosen()));
        rename = root.add(new Button(GameText.resolve(ShopManagerTexts.RENAME), this::renameChosen).setPrimary(true));
        nameField = root.add(new TextField(ShopBook.NAME_MOST)
                .setOnCommit(text -> request(ShopManagerPayload.SET_NAME, List.of(text), Optional.empty())));
        payoutChoice = root.add(new Dropdown(walletNames(), () -> walletIndex(true), index -> pickWallet(true,
                index), words -> words));
        buyChoice = root.add(new Dropdown(walletNames(), () -> walletIndex(false), index -> pickWallet(false,
                index), words -> words));
        popup = new Popup(() -> GameText.resolve(changing ? ShopManagerTexts.POPUP_PRICE : ShopManagerTexts.POPUP_ADD),
                POPUP_W, POPUP_H).setLayouter(this::layoutPopup);
        itemField = popup.add(new TextField(ITEM_WORDS)
                .setPlaceholder(GameText.resolve(ShopManagerTexts.SEARCH_ITEMS)).setOnEdit(this::searchItems));
        itemList = popup.add(new ListView<>(items::rows, ROW_H, this::renderItem)
                .setOnClick((index, button, mx, my) -> itemPicked(index)));
        priceField = popup.add(new TextField(16));
        terminalsField = popup.add(new TextField(ShopBook.NAME_MOST * 4)
                .setPlaceholder(GameText.resolve(ShopManagerTexts.TERMINALS_HINT)));
        popupDone = popup.add(new Button(() -> GameText.resolve(changing ? ShopManagerTexts.SAVE
                : ShopManagerTexts.ADD), this::confirmPopup).setPrimary(true));
        popupCancel = popup.add(new Button(GameText.resolve(ShopManagerTexts.CANCEL), popup::close));
        request(ShopManagerPayload.LOOK, List.of(), Optional.empty());
    }

    /** Routes the shop's answer to the Shop Manager of that computer that asked. */
    public static void accept(final ShopManagerPayload.State payload) {
        final ShopManagerApp window = WINDOWS.asker(payload.host());
        if (window != null) {
            window.state = payload;
            if (!window.nameField.isFocused()) {
                window.nameField.set(payload.name());
            }
            if (payload.note() == ShopManagerPayload.NOTE_DONE) {
                window.popup.close();
            }
            // Why the last change was not made, or nothing would seem to have happened.
            final TextKey why = switch (payload.note()) {
                case ShopManagerPayload.NOTE_NAME_TAKEN -> ShopManagerTexts.NOTE_NAME_TAKEN;
                case ShopManagerPayload.NOTE_NO_PRICE -> ShopManagerTexts.NOTE_NO_PRICE;
                case ShopManagerPayload.NOTE_NO_ITEM -> ShopManagerTexts.NOTE_NO_ITEM;
                case ShopManagerPayload.NOTE_NO_TERMINAL -> ShopManagerTexts.NOTE_NO_TERMINAL;
                case ShopManagerPayload.NOTE_FULL -> ShopManagerTexts.NOTE_FULL;
                case ShopManagerPayload.NOTE_NO_WALLET -> ShopManagerTexts.NOTE_NO_WALLET;
                default -> null;
            };
            if (why != null) {
                ActiveDesktop.raise(payload.host(), GameText.resolve(ShopManagerTexts.TITLE), GameText.resolve(why),
                        "");
            }
        }
    }

    @Override
    public void onRestored() {
        request(ShopManagerPayload.LOOK, List.of(), Optional.empty());
    }

    /** The page, the offer picked, and the offer being written or priced. */
    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .component("offers", this.offerList)
                .on("changing", () -> this.changing, told -> this.changing = told)
                .dialog("offer", this.popup, () -> {
                    if (this.changing) {
                        this.openChange();
                    } else {
                        this.openAdd();
                    }
                })
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        WINDOWS.closed(host, this);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public String title() {
        return state == null || state.name().isEmpty() ? GameText.resolve(ShopManagerTexts.TITLE)
                : GameText.resolve(ShopManagerTexts.TITLE_NAMED.with(state.name()));
    }

    @Override
    public int defaultWidth() {
        return 493;
    }

    @Override
    public int defaultHeight() {
        return 313;
    }

    @Override
    public int minWidth() {
        return 400;
    }

    @Override
    public int minHeight() {
        return 260;
    }

    @Override
    public boolean waiting() {
        return state == null;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        if (!popup.isOpen() && FaceReach.due(host, lastRequestMillis, Util.getMillis(), REFRESH_MILLIS)) {
            request(ShopManagerPayload.LOOK, List.of(), Optional.empty());
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final boolean linked = state != null && state.linked();
        layout(x, y, width, height, linked);
        if (!linked) {
            if (state != null) {
                final String none = Texts.clip(font, GameText.resolve(ShopManagerTexts.NO_NETWORK), width - 2 * PAD);
                Draw.text(g, font, none, x + (width - font.width(none)) / 2, y + height / 2 - 4, skin.dim());
            }
        } else {
            TabbedWindowLook.tabRow(g, skin, x, y, width);
            final int px = x + PAD + 1;
            final int top = y + TAB_H;
            switch (tab) {
                case LISTINGS, WE_BUY -> {
                    Draw.text(g, font, Texts.clip(font, GameText.resolve(tab == WE_BUY ? ShopManagerTexts.BUYS_CAPTION
                            : ShopManagerTexts.LISTINGS_CAPTION), width - 2 * PAD), px, top + 7, skin.dim());
                    if (offers().isEmpty()) {
                        Draw.text(g, font, GameText.resolve(ShopManagerTexts.NOTHING_LISTED), offerList.x() + 5,
                                offerList.y() + 3, skin.dim());
                    }
                    Draw.text(g, font, Texts.clip(font, GameText.resolve(tab == WE_BUY ? ShopManagerTexts.BUY_NOTE
                            : ShopManagerTexts.LOW_NOTE), width - 2 * PAD), px, add.bottom() + 9, skin.dim());
                }
                case SALES -> renderSales(g, font, px, top, width);
                case TERMINALS -> renderTerminals(g, font, px, top, width);
                case SETTINGS -> renderSettings(g, font, px, width);
                default -> {
                }
            }
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        if (linked) {
            final String left = tab == TERMINALS ? GameText.resolve(ShopManagerTexts.STATUS_UNIQUE)
                    : state.payout().isEmpty() ? GameText.resolve(ShopManagerTexts.STATUS_UNPAID)
                    : GameText.resolve(ShopManagerTexts.STATUS_PAID.with(state.payoutLabel(),
                    TeracoinAddress.shortForm(state.payout())));
            TabbedWindowLook.statusBar(g, font, skin, x, y + height - STATUS_H, width, left,
                    GameText.resolve(ShopManagerTexts.STATUS_TERMINALS.of(state.terminals().size(),
                            state.terminals().size(), state.network())));
        } else {
            skin.statusBar(g, x, y + height - STATUS_H, width, STATUS_H);
        }
    }

    @Override
    public boolean modalActive() {
        return popup.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        if (!popup.isOpen()) {
            return;
        }
        popup.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
        final int lx = popup.x() + 8;
        Draw.text(g, font, GameText.resolve(ShopManagerTexts.FIELD_PRICE), lx, priceField.y() + 4, skin.text());
        if (!changing) {
            Draw.text(g, font, GameText.resolve(ShopManagerTexts.FIELD_ITEM), lx, itemField.y() + 4, skin.text());
            if (items.rows().isEmpty()) {
                Draw.text(g, font, GameText.resolve(ShopManagerTexts.NO_ITEM_FOUND), itemList.x() + 4,
                        itemList.y() + 4, skin.dim());
            }
            Draw.text(g, font, GameText.resolve(ShopManagerTexts.FIELD_TERMINALS), lx, terminalsField.y() + 4,
                    skin.text());
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (popup.isOpen()) {
            popup.mouseClicked(mouseX, mouseY, button);
        } else if (button == 0) {
            root.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseDragged(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return (popup.isOpen() ? popup : root).mouseScrolled(lastMouseX, lastMouseY, delta);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return popup.isOpen() ? popup.keyPressed(key, scanCode, modifiers) : root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(popup.isOpen() ? popup : root);
    }

    @Override
    public boolean charTyped(final char c) {
        return popup.isOpen() ? popup.charTyped(c) : root.charTyped(c);
    }

    // what the client tests read and click

    /** The shop's state as it last answered, or null. */
    @Nullable
    public ShopManagerPayload.State shop() {
        return state;
    }

    /** Shows the tab {@code index}. */
    public void showTab(final int index) {
        tab = index;
        tabs.setSelected(index);
    }

    /** Lists the network's item {@code key} at {@code price} TRC to sell, or to buy, on {@code terminals}. */
    public void list(final boolean buying, final StorageKey key, final String price, final String terminals) {
        request(buying ? ShopManagerPayload.ADD_BUY : ShopManagerPayload.ADD_SELL, List.of(price, terminals),
                Optional.of(key));
    }

    /** Has sales paid into, or the shop buy with, this computer's wallet at {@code path}. */
    public void useWallet(final boolean payout, final String path) {
        request(payout ? ShopManagerPayload.SET_PAYOUT : ShopManagerPayload.SET_BUY_WALLET, List.of(path),
                Optional.empty());
    }

    /** Renames the terminal {@code from} to {@code to}. */
    public void renameTerminal(final String from, final String to) {
        request(ShopManagerPayload.RENAME, List.of(from, to), Optional.empty());
    }

    /** Names the shop. */
    public void nameShop(final String name) {
        request(ShopManagerPayload.SET_NAME, List.of(name), Optional.empty());
    }

    private void request(final int action, final List<String> args, final Optional<StorageKey> item) {
        lastRequestMillis = Util.getMillis();
        WINDOWS.ask(host, this, new ShopManagerPayload.Ask(host, action, args, item));
    }

    private void offerListSelect(final int index) {
        offerList.setSelected(index);
    }

    private void openAdd() {
        changing = false;
        // What a shop buys is mostly what its network has none of, so every item there is can be picked for it.
        items.open(state == null ? List.of() : state.stock(), tab == WE_BUY);
        itemField.set("");
        itemList.setSelected(-1);
        itemList.setScroll(0);
        priceField.set("");
        terminalsField.set("");
        itemField.setVisible(true);
        itemList.setVisible(true);
        terminalsField.setVisible(true);
        popup.setPreferredSize(POPUP_W, POPUP_ADD_H);
        popup.open();
        popup.focus(itemField);
    }

    private void openChange() {
        final int chosen = offerList.selected();
        if (chosen < 0 || chosen >= offers().size()) {
            return;
        }
        changing = true;
        priceField.set(Trc.plain(offers().get(chosen).price()));
        itemField.setVisible(false);
        itemList.setVisible(false);
        terminalsField.setVisible(false);
        popup.setPreferredSize(POPUP_W, POPUP_H);
        popup.open();
    }

    private void searchItems() {
        if (!items.words().equals(itemField.edit())) {
            items.find(itemField.edit());
            itemList.setScroll(0);
            // One left is the one meant.
            itemList.setSelected(items.rows().size() == 1 ? 0 : -1);
        }
    }

    private void itemPicked(final int index) {
        if (index >= 0 && index < items.rows().size()) {
            itemList.setSelected(index);
        }
    }

    private void confirmPopup() {
        if (changing) {
            request(tab == WE_BUY ? ShopManagerPayload.PRICE_BUY : ShopManagerPayload.PRICE_SELL,
                    List.of(Integer.toString(offerList.selected()), priceField.edit()), Optional.empty());
            return;
        }
        final int chosen = itemList.selected();
        final Optional<StorageKey> key = chosen >= 0 && chosen < items.rows().size()
                ? Optional.of(items.rows().get(chosen).key()) : Optional.empty();
        request(tab == WE_BUY ? ShopManagerPayload.ADD_BUY : ShopManagerPayload.ADD_SELL,
                List.of(priceField.edit(), terminalsField.edit()), key);
    }

    private void removeChosen() {
        final int chosen = offerList.selected();
        if (chosen >= 0 && chosen < offers().size()) {
            request(tab == WE_BUY ? ShopManagerPayload.REMOVE_BUY : ShopManagerPayload.REMOVE_SELL,
                    List.of(Integer.toString(chosen)), Optional.empty());
        }
    }

    private void pickTerminal(final int index) {
        if (index >= 0 && index < terminals().size()) {
            terminalList.setSelected(index);
            renameField.set(terminals().get(index).name());
        }
    }

    private void renameChosen() {
        final int chosen = terminalList.selected();
        if (chosen >= 0 && chosen < terminals().size()) {
            renameTerminal(terminals().get(chosen).name(), renameField.edit());
        }
    }

    private void pickWallet(final boolean payout, final int index) {
        if (state != null && index >= 0 && index < state.wallets().size()) {
            useWallet(payout, state.wallets().get(index).path());
        }
    }

    private int walletIndex(final boolean payout) {
        if (state == null) {
            return -1;
        }
        final String address = payout ? state.payout() : state.buyAddress();
        for (int i = 0; i < state.wallets().size(); i++) {
            if (state.wallets().get(i).address().equals(address)) {
                return i;
            }
        }
        return -1;
    }

    private List<Supplier<String>> walletNames() {
        final List<Supplier<String>> out = new ArrayList<>();
        for (int i = 0; i < ShopManagerPayload.MOST_ROWS; i++) {
            final int index = i;
            out.add(() -> state == null || index >= state.wallets().size() ? ""
                    : GameText.resolve(ShopManagerTexts.WALLET_LINE.with(state.wallets().get(index).label(),
                    TeracoinAddress.shortForm(state.wallets().get(index).address()))));
        }
        return out;
    }

    private List<ShopManagerPayload.Offer> offers() {
        return state == null ? List.of() : tab == WE_BUY ? state.buys() : state.sells();
    }

    private List<ShopManagerPayload.Logged> log() {
        return state == null ? List.of() : state.log();
    }

    private List<ShopManagerPayload.Terminal> terminals() {
        return state == null ? List.of() : state.terminals();
    }

    private void layout(final int x, final int y, final int width, final int height, final boolean linked) {
        final int px = x + PAD;
        final int pw = width - 2 * PAD;
        final int top = y + TAB_H;
        final int bottom = y + height - STATUS_H - 8;
        TabbedWindowLook.placeTabs(tabs, x, y, width);
        tabs.setVisible(linked);
        tabs.setSelected(tab);
        final boolean offering = linked && (tab == LISTINGS || tab == WE_BUY);
        sellColumns.setVisible(offering && tab == LISTINGS);
        buyColumns.setVisible(offering && tab == WE_BUY);
        offerList.setVisible(offering);
        for (final ColumnHeader columns : List.of(sellColumns, buyColumns)) {
            columns.setBounds(px, top + 20, pw, HEADER_H);
            columns.setColumnX(TabbedWindowLook.columns(px, pw, OFFER_PERCENTS));
        }
        final int listH = Math.max(ROW_H, Math.min(offers().size(), 8) * ROW_H + 2);
        offerList.setBounds(px, top + 20 + HEADER_H, pw, listH);
        final int buttonsY = top + 20 + HEADER_H + listH + 10;
        for (final Button button : List.of(add, change, remove)) {
            button.setVisible(offering);
        }
        add.setBounds(px, buttonsY, BUTTON_W, FIELD_H + 2);
        change.setBounds(px + BUTTON_W + 6, buttonsY, BUTTON_W, FIELD_H + 2);
        remove.setBounds(px + 2 * (BUTTON_W + 6), buttonsY, BUTTON_W, FIELD_H + 2);
        final boolean sales = linked && tab == SALES;
        logColumns.setVisible(sales);
        logList.setVisible(sales);
        logColumns.setBounds(px, top + 20, pw, HEADER_H);
        logColumns.setColumnX(TabbedWindowLook.columns(px, pw, LOG_PERCENTS));
        logList.setBounds(px, top + 20 + HEADER_H, pw, Math.max(ROW_H, bottom - 18 - (top + 20 + HEADER_H)));
        final boolean terminalsTab = linked && tab == TERMINALS;
        terminalColumns.setVisible(terminalsTab);
        terminalList.setVisible(terminalsTab);
        terminalColumns.setBounds(px, top + 26, pw, HEADER_H);
        terminalColumns.setColumnX(TabbedWindowLook.columns(px, pw, TERMINAL_PERCENTS));
        final int terminalsH = Math.max(ROW_H, Math.min(terminals().size(), 6) * ROW_H + 2);
        terminalList.setBounds(px, top + 26 + HEADER_H, pw, terminalsH);
        final int renameY = top + 26 + HEADER_H + terminalsH + 26;
        renameField.setVisible(terminalsTab);
        rename.setVisible(terminalsTab);
        renameField.setBounds(px, renameY, 160, FIELD_H + 2);
        rename.setBounds(px + 168, renameY, 66, FIELD_H + 2);
        final boolean settings = linked && tab == SETTINGS;
        nameField.setVisible(settings);
        payoutChoice.setVisible(settings);
        buyChoice.setVisible(settings);
        final int fieldX = px + LABEL_W;
        final int fieldW = Math.min(240, x + width - PAD - fieldX);
        nameField.setBounds(fieldX, top + 12, fieldW, FIELD_H);
        payoutChoice.setBounds(fieldX, top + 36, fieldW, FIELD_H);
        buyChoice.setBounds(fieldX, top + 60, fieldW, FIELD_H);
    }

    private void layoutPopup(final Popup p) {
        final int fx = p.x() + 90;
        final int fw = p.right() - 8 - fx;
        itemField.setBounds(fx, p.contentTop() + 8, fw, FIELD_H);
        itemList.setBounds(fx, itemField.bottom() + 2, fw, ITEM_ROWS * ROW_H + 2);
        priceField.setBounds(fx, changing ? p.contentTop() + 8 : itemList.bottom() + 6, fw, FIELD_H);
        terminalsField.setBounds(fx, priceField.bottom() + 6, fw, FIELD_H);
        popupCancel.setBounds(p.right() - 68, p.bottom() - FIELD_H - 8, 60, FIELD_H);
        popupDone.setBounds(popupCancel.x() - 8 - 70, p.bottom() - FIELD_H - 8, 70, FIELD_H);
    }

    private void renderSales(final GuiGraphics g, final Font font, final int px, final int top, final int width) {
        Draw.text(g, font, GameText.resolve(ShopManagerTexts.SALES_CAPTION), px, top + 7, skin.dim());
        if (log().isEmpty()) {
            Draw.text(g, font, GameText.resolve(ShopManagerTexts.NO_SALES), logList.x() + 5, logList.y() + 3,
                    skin.dim());
        }
        final String today = GameText.resolve(ShopManagerTexts.TODAY);
        TabbedWindowLook.heading(g, font, today, px, logList.bottom() + 5, skin.text());
        Draw.text(g, font, GameText.resolve(ShopManagerTexts.TODAY_LINE.with(Trc.format(state.soldToday(), 2),
                Trc.format(state.boughtToday(), 2))), px + (int) (font.width(today) * TabbedWindowLook.HEADING) + 8,
                logList.bottom() + 7, skin.text());
    }

    private void renderTerminals(final GuiGraphics g, final Font font, final int px, final int top,
                                 final int width) {
        TabbedWindowLook.heading(g, font, GameText.resolve(ShopManagerTexts.TERMINALS_HEADING), px, top + 7,
                skin.text());
        if (terminals().isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(ShopManagerTexts.NO_TERMINALS), width - 2 * PAD),
                    terminalList.x() + 5, terminalList.y() + 3, skin.dim());
        }
        TabbedWindowLook.heading(g, font, GameText.resolve(ShopManagerTexts.RENAME), px, renameField.y() - 17,
                skin.text());
        TabbedWindowLook.paragraph(g, font, GameText.resolve(ShopManagerTexts.RENAME_NOTE), px,
                renameField.bottom() + 10, width - 2 * PAD - 2, TabbedWindowLook.LINE_H, skin.dim());
    }

    private void renderSettings(final GuiGraphics g, final Font font, final int px, final int width) {
        Draw.text(g, font, GameText.resolve(ShopManagerTexts.SHOP_NAME), px, nameField.y() + 4, skin.text());
        Draw.text(g, font, GameText.resolve(ShopManagerTexts.PAID_INTO), px, payoutChoice.y() + 4, skin.text());
        Draw.text(g, font, GameText.resolve(ShopManagerTexts.BUYS_WITH), px, buyChoice.y() + 4, skin.text());
        if (walletIndex(true) < 0) {
            Draw.text(g, font, GameText.resolve(state.payout().isEmpty() ? ShopManagerTexts.NOT_SET.text()
                    : ShopManagerTexts.WALLET_LINE.with(state.payoutLabel(), TeracoinAddress.shortForm(
                    state.payout()))), payoutChoice.right() + 8, payoutChoice.y() + 4, skin.dim());
        }
        if (walletIndex(false) < 0) {
            Draw.text(g, font, GameText.resolve(state.buyAddress().isEmpty() ? ShopManagerTexts.NOT_SET.text()
                    : ShopManagerTexts.WALLET_LINE.with(state.buyLabel(), TeracoinAddress.shortForm(
                    state.buyAddress()))), buyChoice.right() + 8, buyChoice.y() + 4, skin.dim());
        }
        TabbedWindowLook.paragraph(g, font, GameText.resolve(ShopManagerTexts.SETTINGS_NOTE), px,
                buyChoice.bottom() + 14, width - 2 * PAD - 2, TabbedWindowLook.LINE_H, skin.dim());
    }

    private void renderOffer(final GuiGraphics g, final UiContext ctx, final ShopManagerPayload.Offer offer,
                             final int index, final int x, final int y, final int w, final int h,
                             final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final int[] at = TabbedWindowLook.columns(x, w, OFFER_PERCENTS);
        // The first column is at the table's edge, so the item's name is at[0] and the price at[1].
        TabbedWindowLook.cells(g, ctx, x, y, w, at, offer.icon().getHoverName().getString(),
                GameText.resolve(ShopManagerTexts.AMOUNT.with(Trc.money(offer.price()))));
        final int stockColour = offer.inStorage() < ShopBook.LOW_STOCK && tab == LISTINGS ? colours().amber()
                : ctx.skin().text();
        Draw.text(g, ctx.font(), TabbedWindowLook.grouped(offer.inStorage()), at[2], y + 3, stockColour);
        Draw.text(g, ctx.font(), TabbedWindowLook.grouped(offer.count()), at[3], y + 3, ctx.skin().text());
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), offer.terminals().isEmpty()
                ? GameText.resolve(ShopManagerTexts.ALL) : offer.terminals(), x + w - at[4] - 4), at[4], y + 3,
                ctx.skin().text());
    }

    /* An item that can be added: its name, and how many the network keeps, or a dash for none. */
    private void renderItem(final GuiGraphics g, final UiContext ctx, final ShopItemSearch.Row row, final int index,
                            final int x, final int y, final int w, final int h, final boolean hovered,
                            final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final String count = row.count() > 0L ? TabbedWindowLook.grouped(row.count()) : "-";
        final int cx = x + w - 4 - ctx.font().width(count);
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), row.name(), cx - x - 10), x + 4, y + 3, ctx.skin().text());
        Draw.text(g, ctx.font(), count, cx, y + 3, ctx.skin().dim());
    }

    private void renderLogged(final GuiGraphics g, final UiContext ctx, final ShopManagerPayload.Logged logged,
                              final int index, final int x, final int y, final int w, final int h,
                              final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final int[] at = TabbedWindowLook.columns(x, w, LOG_PERCENTS);
        final long hours = (logged.time() / HOUR_TICKS + DAWN_HOURS) % 24;
        final long minutes = logged.time() % HOUR_TICKS * MINUTES / HOUR_TICKS;
        final String when = GameText.resolve(ShopManagerTexts.DAY_TIME.with(logged.day(),
                String.format(Locale.ROOT, "%02d:%02d", hours, minutes)));
        final String what = GameText.resolve((logged.bought() ? ShopManagerTexts.BOUGHT_WHAT
                : ShopManagerTexts.SOLD_WHAT).with(logged.what()));
        TabbedWindowLook.cells(g, ctx, x, y, w, at, when, logged.terminal(), what);
        Draw.text(g, ctx.font(), (logged.bought() ? "-" : "+") + Trc.format(logged.amount(), 2), at[3], y + 3,
                logged.bought() ? ctx.skin().text() : colours().green());
        Draw.text(g, ctx.font(), TeracoinAddress.shortForm(logged.address()), at[4], y + 3, ctx.skin().text());
    }

    private void renderTerminal(final GuiGraphics g, final UiContext ctx, final ShopManagerPayload.Terminal terminal,
                                final int index, final int x, final int y, final int w, final int h,
                                final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final int[] at = TabbedWindowLook.columns(x, w, TERMINAL_PERCENTS);
        TabbedWindowLook.cells(g, ctx, x, y, w, at, terminal.name(), GameText.resolve(ShopManagerTexts.WHERE.with(
                TabbedWindowLook.grouped(terminal.x()), terminal.y(), TabbedWindowLook.grouped(terminal.z()))),
                terminal.sells() < 0 ? GameText.resolve(ShopManagerTexts.EVERY_LISTING)
                        : GameText.resolve(ShopManagerTexts.N_LISTINGS.with(terminal.sells())),
                GameText.resolve(ShopManagerTexts.AMOUNT.with(Trc.money(terminal.today()))));
        final boolean online = terminal.state() == ShopManagerPayload.ONLINE;
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), online ? GameText.resolve(ShopManagerTexts.ONLINE)
                : GameText.resolve(ShopManagerTexts.OUT_OF_STOCK.with(terminal.outOf())), x + w - at[4] - 4), at[4],
                y + 3, online ? colours().green() : colours().amber());
    }

    private static List<String> words(final TextKey... keys) {
        final List<String> out = new ArrayList<>();
        for (final TextKey key : keys) {
            out.add(GameText.resolve(key));
        }
        return out;
    }

    private static Colours colours() {
        return PALETTE.get();
    }

    /** Shop Manager's own colours: the green of sales and of a terminal online, the amber of low stock, the red. */
    private record Colours(int green, int amber, int red) {
    }
}
