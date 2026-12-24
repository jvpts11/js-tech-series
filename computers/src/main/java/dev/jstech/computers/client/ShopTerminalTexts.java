/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of the Crypto Shop Terminal's window. */
@TextHolder
final class ShopTerminalTexts {

    static final TextKey TITLE = TextKey.of("jsc.shop_terminal.title", "CRYPTO SHOP TERMINAL");
    static final TextKey HEADER = TextKey.of("jsc.shop_terminal.header", "%s: %s");
    static final TextKey TAB_BUY = TextKey.of("jsc.shop_terminal.tab.buy", "BUY");
    static final TextKey TAB_SELL = TextKey.of("jsc.shop_terminal.tab.sell", "SELL TO US");
    static final TextKey TAB_COLLECT = TextKey.of("jsc.shop_terminal.tab.collect", "COLLECT");
    static final TextKey FOR_SALE = TextKey.of("jsc.shop_terminal.for_sale", "FOR SALE");
    static final TextKey WE_BUY = TextKey.of("jsc.shop_terminal.we_buy", "WE BUY");
    static final TextKey WAITING = TextKey.of("jsc.shop_terminal.waiting", "WAITING FOR YOU");
    static final TextKey TRC = TextKey.of("jsc.shop_terminal.trc", "TRC");
    static final TextKey LEFT = TextKey.of("jsc.shop_terminal.left", "%s left");
    static final TextKey SOLD_OUT = TextKey.of("jsc.shop_terminal.sold_out", "SOLD OUT");
    static final TextKey EACH = TextKey.of("jsc.shop_terminal.each", "each");
    static final TextKey ORDER_COUNT = TextKey.of("jsc.shop_terminal.order_count", "%s items, OpenSouk");
    static final TextKey NOTHING_LISTED = TextKey.of("jsc.shop_terminal.nothing_listed",
            "Nothing here yet: Shop Manager lists it.");
    static final TextKey NOTHING_WAITING = TextKey.of("jsc.shop_terminal.nothing_waiting",
            "No OpenSouk order waits here for this wallet.");
    static final TextKey BASKET = TextKey.of("jsc.shop_terminal.basket", "BASKET");
    static final TextKey TO_SELL = TextKey.of("jsc.shop_terminal.to_sell", "IN THE TRAY");
    static final TextKey COLLECTING = TextKey.of("jsc.shop_terminal.collecting", "PICK AN ORDER");
    static final TextKey TIMES = TextKey.of("jsc.shop_terminal.times", "%s  x%s");
    static final TextKey MORE = TextKey.of("jsc.shop_terminal.more", "and %s more");
    static final TextKey TOTAL = TextKey.of("jsc.shop_terminal.total", "TOTAL");
    static final TextKey AMOUNT = TextKey.of("jsc.shop_terminal.amount", "%s TRC");
    static final TextKey WALLET_ON_STICK = TextKey.of("jsc.shop_terminal.wallet_on_stick", "WALLET ON THE STICK");
    static final TextKey PAID_TO_STICK = TextKey.of("jsc.shop_terminal.paid_to_stick", "PAID TO THE STICK");
    static final TextKey NO_WALLET = TextKey.of("jsc.shop_terminal.no_wallet", "no wallet");
    static final TextKey PAY = TextKey.of("jsc.shop_terminal.pay", "PAY %s TRC");
    static final TextKey SIGN = TextKey.of("jsc.shop_terminal.sign", "SIGN ON THE COLDKEY");
    static final TextKey SELL_FOR = TextKey.of("jsc.shop_terminal.sell_for", "SELL FOR %s TRC");
    static final TextKey COLLECT = TextKey.of("jsc.shop_terminal.collect", "COLLECT");
    static final TextKey HINT_TAP = TextKey.of("jsc.shop_terminal.hint_tap", "Tap a phone's wallet on");
    static final TextKey HINT_STICK = TextKey.of("jsc.shop_terminal.hint_stick", "the pad or put a stick in");
    static final TextKey HINT_SELL = TextKey.of("jsc.shop_terminal.hint_sell", "Put what you sell in the tray");
    static final TextKey HINT_COLLECT = TextKey.of("jsc.shop_terminal.hint_collect",
            "The wallet that paid takes it out");
    static final TextKey OUT = TextKey.of("jsc.shop_terminal.out", "OUT");
    static final TextKey IN = TextKey.of("jsc.shop_terminal.in", "IN");
    static final TextKey STICK = TextKey.of("jsc.shop_terminal.stick", "STICK");
    static final TextKey SOLD_TODAY = TextKey.of("jsc.shop_terminal.sold_today", "SOLD TODAY");
    static final TextKey SOLD_VALUE = TextKey.of("jsc.shop_terminal.sold_value", "%s items, %s TRC");
    static final TextKey SHOP = TextKey.of("jsc.shop_terminal.shop", "SHOP");
    static final TextKey NO_CABLE = TextKey.of("jsc.shop_terminal.no_cable", "no network: cable on its back");

    static final TextKey RESULT_DONE = TextKey.of("jsc.shop_terminal.result.done", "Done: take it from the tray.");
    static final TextKey RESULT_SOLD = TextKey.of("jsc.shop_terminal.result.sold", "Done: paid to the stick.");
    static final TextKey RESULT_NO_NETWORK = TextKey.of("jsc.shop_terminal.result.no_network",
            "The terminal is on no network: a data cable goes on its back.");
    static final TextKey RESULT_NO_SHOP = TextKey.of("jsc.shop_terminal.result.no_shop",
            "The shop is not set up: Shop Manager names its wallets.");
    static final TextKey RESULT_NO_WALLET = TextKey.of("jsc.shop_terminal.result.no_wallet",
            "No wallet: put a stick with a wallet in, or hold a phone with one.");
    static final TextKey RESULT_SIGN = TextKey.of("jsc.shop_terminal.result.sign",
            "Press the Coldkey's right button to sign.");
    static final TextKey RESULT_TOO_LITTLE = TextKey.of("jsc.shop_terminal.result.too_little",
            "The wallet holds less than that.");
    static final TextKey RESULT_NO_STOCK = TextKey.of("jsc.shop_terminal.result.no_stock",
            "Not enough in the network's storage.");
    static final TextKey RESULT_TRAY_FULL = TextKey.of("jsc.shop_terminal.result.tray_full",
            "The tray is full: take what is in it first.");
    static final TextKey RESULT_NOTHING = TextKey.of("jsc.shop_terminal.result.nothing", "Nothing to do.");
    static final TextKey RESULT_SHOP_CANNOT_PAY = TextKey.of("jsc.shop_terminal.result.shop_cannot_pay",
            "The shop's wallet holds too little to buy that.");
    static final TextKey RESULT_NOT_FOR_YOU = TextKey.of("jsc.shop_terminal.result.not_for_you",
            "That order is not this wallet's.");
    static final TextKey RESULT_CHANGED = TextKey.of("jsc.shop_terminal.result.changed",
            "The shop changed what is in the basket: check it and pay again.");

    private ShopTerminalTexts() {
    }
}
