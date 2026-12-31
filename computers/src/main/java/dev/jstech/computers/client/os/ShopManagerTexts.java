/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of Shop Manager. */
@TextHolder
final class ShopManagerTexts {

    static final TextKey TITLE = TextKey.of("jsc.shop_manager.title", "Shop Manager");
    static final TextKey TITLE_NAMED = TextKey.of("jsc.shop_manager.title_named", "Shop Manager: %s");
    static final TextKey LISTINGS = TextKey.of("jsc.shop_manager.tab.listings", "Listings");
    static final TextKey WE_BUY = TextKey.of("jsc.shop_manager.tab.we_buy", "We buy");
    static final TextKey SALES = TextKey.of("jsc.shop_manager.tab.sales", "Sales");
    static final TextKey TERMINALS = TextKey.of("jsc.shop_manager.tab.terminals", "Terminals");
    static final TextKey SETTINGS = TextKey.of("jsc.shop_manager.tab.settings", "Settings");
    static final TextKey LISTINGS_CAPTION = TextKey.of("jsc.shop_manager.listings_caption",
            "What the terminals sell, out of the network's storage");
    static final TextKey BUYS_CAPTION = TextKey.of("jsc.shop_manager.buys_caption",
            "What the terminals buy, paid from the shop's wallet, into the network's storage");
    static final TextKey SALES_CAPTION = TextKey.of("jsc.shop_manager.sales_caption",
            "What the terminals bought and sold");
    static final TextKey TERMINALS_HEADING = TextKey.of("jsc.shop_manager.terminals_heading",
            "The shop's terminals, by name");
    static final TextKey COLUMN_ITEM = TextKey.of("jsc.shop_manager.column.item", "Item");
    static final TextKey COLUMN_PRICE = TextKey.of("jsc.shop_manager.column.price", "Price");
    static final TextKey COLUMN_STORAGE = TextKey.of("jsc.shop_manager.column.storage", "In storage");
    static final TextKey COLUMN_SOLD = TextKey.of("jsc.shop_manager.column.sold", "Sold");
    static final TextKey COLUMN_BOUGHT = TextKey.of("jsc.shop_manager.column.bought", "Bought");
    static final TextKey COLUMN_ON = TextKey.of("jsc.shop_manager.column.on", "On terminals");
    static final TextKey COLUMN_WHEN = TextKey.of("jsc.shop_manager.column.when", "When");
    static final TextKey COLUMN_TERMINAL = TextKey.of("jsc.shop_manager.column.terminal", "Terminal");
    static final TextKey COLUMN_WHAT = TextKey.of("jsc.shop_manager.column.what", "What");
    static final TextKey COLUMN_TRC = TextKey.of("jsc.shop_manager.column.trc", "TRC");
    static final TextKey COLUMN_PAID = TextKey.of("jsc.shop_manager.column.paid", "Paid by / to");
    static final TextKey COLUMN_NAME = TextKey.of("jsc.shop_manager.column.name", "Name");
    static final TextKey COLUMN_WHERE = TextKey.of("jsc.shop_manager.column.where", "Where");
    static final TextKey COLUMN_SELLS = TextKey.of("jsc.shop_manager.column.sells", "Sells");
    static final TextKey COLUMN_TODAY = TextKey.of("jsc.shop_manager.column.today", "Today");
    static final TextKey COLUMN_STATE = TextKey.of("jsc.shop_manager.column.state", "State");
    static final TextKey AMOUNT = TextKey.of("jsc.shop_manager.amount", "%s TRC");
    static final TextKey ALL = TextKey.of("jsc.shop_manager.all", "all");
    static final TextKey ADD_LISTING = TextKey.of("jsc.shop_manager.add_listing", "Add listing");
    static final TextKey ADD_BUY = TextKey.of("jsc.shop_manager.add_buy", "Add item");
    static final TextKey CHANGE_PRICE = TextKey.of("jsc.shop_manager.change_price", "Change price");
    static final TextKey REMOVE = TextKey.of("jsc.shop_manager.remove", "Remove");
    static final TextKey LOW_NOTE = TextKey.of("jsc.shop_manager.low_note",
            "An item with no stock left shows SOLD OUT on the terminals; amber is under 16.");
    static final TextKey BUY_NOTE = TextKey.of("jsc.shop_manager.buy_note",
            "The terminals pay a seller from the shop's buying wallet, set in Settings.");
    static final TextKey DAY_TIME = TextKey.of("jsc.shop_manager.day_time", "Day %s %s");
    static final TextKey SOLD_WHAT = TextKey.of("jsc.shop_manager.sold_what", "Sold %s");
    static final TextKey BOUGHT_WHAT = TextKey.of("jsc.shop_manager.bought_what", "Bought %s");
    static final TextKey TODAY = TextKey.of("jsc.shop_manager.today", "Today");
    static final TextKey TODAY_LINE = TextKey.of("jsc.shop_manager.today_line", "+%s TRC sold, -%s TRC bought");
    static final TextKey NO_SALES = TextKey.of("jsc.shop_manager.no_sales", "Nothing sold or bought yet.");
    static final TextKey NOTHING_LISTED = TextKey.of("jsc.shop_manager.nothing_listed", "Nothing listed yet.");
    static final TextKey WHERE = TextKey.of("jsc.shop_manager.where", "%s, %s, %s");
    static final TextKey EVERY_LISTING = TextKey.of("jsc.shop_manager.every_listing", "every listing");
    static final TextKey N_LISTINGS = TextKey.of("jsc.shop_manager.n_listings", "%s listings");
    static final TextKey ONLINE = TextKey.of("jsc.shop_manager.online", "Online");
    static final TextKey OUT_OF_STOCK = TextKey.of("jsc.shop_manager.out_of_stock", "Out of stock: %s");
    static final TextKey NO_TERMINALS = TextKey.of("jsc.shop_manager.no_terminals",
            "No terminal on this network: a Crypto Shop Terminal takes the data cable on its back.");
    static final TextKey RENAME = TextKey.of("jsc.shop_manager.rename", "Rename");
    static final TextKey RENAME_NOTE = TextKey.of("jsc.shop_manager.rename_note",
            "Each terminal shows its name on the little screen on its top. OpenSouk's buyers and the Shop Manager"
                    + " pick a terminal by it; a name already taken on the network is refused.");
    static final TextKey SHOP_NAME = TextKey.of("jsc.shop_manager.shop_name", "The shop's name");
    static final TextKey PAID_INTO = TextKey.of("jsc.shop_manager.paid_into", "Sales are paid into");
    static final TextKey BUYS_WITH = TextKey.of("jsc.shop_manager.buys_with", "The shop buys with");
    static final TextKey NOT_SET = TextKey.of("jsc.shop_manager.not_set", "not set");
    static final TextKey WALLET_LINE = TextKey.of("jsc.shop_manager.wallet_line", "%s, %s");
    static final TextKey SETTINGS_NOTE = TextKey.of("jsc.shop_manager.settings_note",
            "Both are this computer's wallets: the shop keeps the address it is paid into, and the key of the one"
                    + " it buys with, so the terminals pay sellers by themselves.");
    static final TextKey STATUS_PAID = TextKey.of("jsc.shop_manager.status_paid", "Sales are paid to %s, %s");
    static final TextKey STATUS_UNPAID = TextKey.of("jsc.shop_manager.status_unpaid",
            "Sales are paid to no wallet yet: set one in Settings");
    static final TextKey STATUS_UNIQUE = TextKey.of("jsc.shop_manager.status_unique",
            "A terminal's name is unique on its network");
    static final CountText STATUS_TERMINALS = new CountText(
            TextKey.of("jsc.shop_manager.status_terminals.one", "%s terminal on %s"),
            TextKey.of("jsc.shop_manager.status_terminals", "%s terminals on %s"));
    static final TextKey NO_NETWORK = TextKey.of("jsc.shop_manager.no_network",
            "This computer is on no network: a shop is its network's.");
    static final TextKey POPUP_ADD = TextKey.of("jsc.shop_manager.popup_add", "Add listing");
    static final TextKey POPUP_PRICE = TextKey.of("jsc.shop_manager.popup_price", "Change price");
    static final TextKey FIELD_ITEM = TextKey.of("jsc.shop_manager.field.item", "Item");
    static final TextKey SEARCH_ITEMS = TextKey.of("jsc.shop_manager.search_items", "Search items");
    static final TextKey NO_ITEM_FOUND = TextKey.of("jsc.shop_manager.no_item_found", "No item of that name");
    static final TextKey FIELD_PRICE = TextKey.of("jsc.shop_manager.field.price", "Price (TRC)");
    static final TextKey FIELD_TERMINALS = TextKey.of("jsc.shop_manager.field.terminals", "On terminals");
    static final TextKey TERMINALS_HINT = TextKey.of("jsc.shop_manager.terminals_hint",
            "all, or names apart by commas");
    static final TextKey ADD = TextKey.of("jsc.shop_manager.add", "Add");
    static final TextKey SAVE = TextKey.of("jsc.shop_manager.save", "Save");
    static final TextKey CANCEL = TextKey.of("jsc.shop_manager.cancel", "Cancel");
    static final TextKey NOTE_DONE = TextKey.of("jsc.shop_manager.note.done", "Done.");
    static final TextKey NOTE_NAME_TAKEN = TextKey.of("jsc.shop_manager.note.name_taken",
            "Another terminal of the network has that name.");
    static final TextKey NOTE_NO_PRICE = TextKey.of("jsc.shop_manager.note.no_price", "Give it a price in TRC.");
    static final TextKey NOTE_NO_ITEM = TextKey.of("jsc.shop_manager.note.no_item", "Pick an item first.");
    static final TextKey NOTE_NO_TERMINAL = TextKey.of("jsc.shop_manager.note.no_terminal",
            "No terminal of that name on the network.");
    static final TextKey NOTE_FULL = TextKey.of("jsc.shop_manager.note.full",
            "The shop lists as many items as it can. Take one off first.");
    static final TextKey NOTE_NO_WALLET = TextKey.of("jsc.shop_manager.note.no_wallet",
            "That wallet is not on this computer, or its key does not spend from it.");

    private ShopManagerTexts() {
    }
}
