/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of OpenSouk's pages, as a browser draws them. */
@TextHolder
final class SoukTexts {

    static final TextKey SITE = TextKey.of("jsc.opensouk.site", "OpenSouk");
    static final TextKey TAB = TextKey.of("jsc.opensouk.tab", "%s - OpenSouk");
    static final TextKey TAB_SELL = TextKey.of("jsc.opensouk.tab.sell", "Sell");
    static final TextKey TAB_JOIN = TextKey.of("jsc.opensouk.tab.join", "Join");
    static final TextKey TAB_NOT_FOUND = TextKey.of("jsc.opensouk.tab.not_found", "Not found");
    static final TextKey SEARCH = TextKey.of("jsc.opensouk.search", "Search items, files and anything else");
    static final TextKey SELL = TextKey.of("jsc.opensouk.sell", "Sell something");
    static final TextKey ORDERS = TextKey.of("jsc.opensouk.orders", "Orders");
    static final TextKey SIGN_IN = TextKey.of("jsc.opensouk.sign_in", "Sign in");
    static final TextKey SIGN_OUT = TextKey.of("jsc.opensouk.sign_out", "Sign out");

    static final TextKey BROWSE = TextKey.of("jsc.opensouk.browse", "Browse");
    static final TextKey EVERYTHING = TextKey.of("jsc.opensouk.everything", "Everything");
    static final TextKey ITEMS = TextKey.of("jsc.opensouk.items", "Items");
    static final TextKey FILES = TextKey.of("jsc.opensouk.files", "Files");
    static final TextKey ANYTHING = TextKey.of("jsc.opensouk.anything", "Anything else");
    static final CountText SELLERS = new CountText(TextKey.of("jsc.opensouk.one_seller", "%s seller"),
            TextKey.of("jsc.opensouk.sellers", "%s sellers"));
    static final CountText LISTINGS = new CountText(TextKey.of("jsc.opensouk.one_listing", "%s listing"),
            TextKey.of("jsc.opensouk.listings", "%s listings"));
    static final TextKey NOTHING_LISTED = TextKey.of("jsc.opensouk.nothing_listed", "Nothing is listed here yet.");
    static final TextKey NOTHING_MATCHES = TextKey.of("jsc.opensouk.nothing_matches", "Nothing matches \"%s\".");
    static final TextKey RESULTS = TextKey.of("jsc.opensouk.results", "Found for \"%s\"");
    static final TextKey BADGE_ITEM = TextKey.of("jsc.opensouk.badge.item", "ITEM");
    static final TextKey BADGE_FILE = TextKey.of("jsc.opensouk.badge.file", "FILE");
    static final TextKey BADGE_OTHER = TextKey.of("jsc.opensouk.badge.other", "OTHER");
    static final TextKey SALES = TextKey.of("jsc.opensouk.sales", "%s sales");
    static final TextKey ONE_SALE = TextKey.of("jsc.opensouk.one_sale", "1 sale");
    static final TextKey COPY_EACH = TextKey.of("jsc.opensouk.copy_each", "a copy each");
    static final TextKey COPIES = TextKey.of("jsc.opensouk.copies", "%s copies");
    static final TextKey HELD_UNTIL_DONE = TextKey.of("jsc.opensouk.held_until_done", "held until done");
    static final TextKey SOLD = TextKey.of("jsc.opensouk.sold", "sold");
    static final TextKey PRICE = TextKey.of("jsc.opensouk.price", "%s TRC");

    static final TextKey HELD_ITEMS = TextKey.of("jsc.opensouk.held_items",
            "Held by the site: the %s are in the storage of %s until sold. Delivered to your network through the"
                    + " federation, or collected at a Crypto Shop Terminal of %s.");
    static final TextKey HELD_FILE = TextKey.of("jsc.opensouk.held_file",
            "A copy each: the file is yours as soon as it is paid, written into this computer's Downloads, and"
                    + " downloaded again from your orders any time.");
    static final TextKey HELD_OTHER = TextKey.of("jsc.opensouk.held_other",
            "Held by the site: your TRC wait until you confirm it was done, or three days pass. Something went"
                    + " wrong? Open a dispute from your orders: the site's admin decides.");
    static final TextKey DELIVER_TO = TextKey.of("jsc.opensouk.deliver_to", "Deliver to");
    static final TextKey MY_NETWORK_FEDERATED = TextKey.of("jsc.opensouk.my_network.federated",
            "My network: %s (federated, send allowed)");
    static final TextKey MY_NETWORK_OWN = TextKey.of("jsc.opensouk.my_network.own", "My network: %s (the site's own)");
    static final TextKey MY_NETWORK_CLOSED = TextKey.of("jsc.opensouk.my_network.closed",
            "My network: %s (does not let the site send)");
    static final TextKey A_TERMINAL = TextKey.of("jsc.opensouk.a_terminal", "A terminal: %s");
    static final TextKey NO_WAY = TextKey.of("jsc.opensouk.no_way",
            "No way to deliver: your network does not let the site send, and the site has no terminal.");
    static final TextKey BUY_FOR = TextKey.of("jsc.opensouk.buy_for", "Buy for %s TRC");
    static final TextKey PAID_FROM_ITEMS = TextKey.of("jsc.opensouk.paid_from.items",
            "Paid from %s, held until delivered");
    static final TextKey NO_REASON = TextKey.of("jsc.opensouk.no_reason", "The buyer gave no reason.");
    static final TextKey PAID_FROM_FILE = TextKey.of("jsc.opensouk.paid_from.file", "Paid from %s, yours at once");
    static final TextKey PAID_FROM_OTHER = TextKey.of("jsc.opensouk.paid_from.other",
            "Paid from %s, held until you confirm");
    static final TextKey SIGN_IN_TO_BUY = TextKey.of("jsc.opensouk.sign_in_to_buy", "Sign in to buy");
    static final TextKey NO_WALLET_HERE = TextKey.of("jsc.opensouk.no_wallet_here",
            "None of your wallets is on this computer: add one from your account.");
    static final TextKey RATING = TextKey.of("jsc.opensouk.rating", "%s from %s sales");
    static final TextKey RATING_ONE = TextKey.of("jsc.opensouk.rating_one", "%s from 1 sale");
    static final TextKey NO_RATINGS = TextKey.of("jsc.opensouk.no_ratings", "No ratings yet, %s sales");
    static final TextKey SINCE = TextKey.of("jsc.opensouk.since", "Selling since day %s");
    static final TextKey MESSAGE_SELLER = TextKey.of("jsc.opensouk.message_seller", "Message the seller");
    static final TextKey SOLD_OUT = TextKey.of("jsc.opensouk.sold_out", "Sold: this listing is closed.");
    static final TextKey YOUR_LISTING = TextKey.of("jsc.opensouk.your_listing", "Your own listing");
    static final TextKey TAKE_DOWN = TextKey.of("jsc.opensouk.take_down", "Take it down");
    static final TextKey NO_LISTING = TextKey.of("jsc.opensouk.no_listing", "There is no such listing.");

    static final TextKey CHECK_OUT = TextKey.of("jsc.opensouk.check_out", "Check out");
    static final TextKey FROM_SELLER = TextKey.of("jsc.opensouk.from_seller", "from %s, %s");
    static final TextKey FROM_SELLER_ALONE = TextKey.of("jsc.opensouk.from_seller_alone", "from %s");
    static final TextKey PRICE_LABEL = TextKey.of("jsc.opensouk.price_label", "Price");
    static final TextKey SITE_FEE = TextKey.of("jsc.opensouk.site_fee", "Site fee, %s");
    static final TextKey INCLUDED = TextKey.of("jsc.opensouk.included", "included");
    static final TextKey PAY_WITH = TextKey.of("jsc.opensouk.pay_with", "Pay with");
    static final TextKey WALLET_ON = TextKey.of("jsc.opensouk.wallet_on", "Crypto Wallet on %s");
    static final TextKey HARDWARE = TextKey.of("jsc.opensouk.hardware", "hardware wallet");
    static final TextKey ETHERA_ONLY = TextKey.of("jsc.opensouk.ethera_only", "Ethera: TRC only here");
    static final TextKey NOT_HERE = TextKey.of("jsc.opensouk.not_here", "not on this computer");
    /* What a wallet has been sent and no block has yet: the amount, with its coin. */
    static final TextKey TO_CONFIRM = TextKey.of("jsc.opensouk.to_confirm", "+%s to confirm");
    static final TextKey PAY_BUTTON = TextKey.of("jsc.opensouk.pay_button", "Pay with Crypto Wallet");
    static final TextKey WALLET_OPENS = TextKey.of("jsc.opensouk.wallet_opens",
            "Your wallet opens and asks you to confirm.");
    static final TextKey NEVER_KEYS = TextKey.of("jsc.opensouk.never_keys", "The site never holds your keys.");

    static final TextKey WHAT_IS_IT = TextKey.of("jsc.opensouk.what_is_it", "What is it?");
    static final TextKey KIND_ITEMS = TextKey.of("jsc.opensouk.kind.items", "Items");
    static final TextKey KIND_FILE = TextKey.of("jsc.opensouk.kind.file", "A file");
    static final TextKey KIND_OTHER = TextKey.of("jsc.opensouk.kind.other", "Anything else");
    static final TextKey FIELD_TITLE = TextKey.of("jsc.opensouk.field.title", "Title");
    static final TextKey FIELD_PRICE = TextKey.of("jsc.opensouk.field.price", "Price");
    static final TextKey FIELD_ITEMS = TextKey.of("jsc.opensouk.field.items", "Items");
    static final TextKey FIELD_COUNT = TextKey.of("jsc.opensouk.field.count", "How many");
    static final TextKey FIELD_FILE = TextKey.of("jsc.opensouk.field.file", "The file");
    static final TextKey FIELD_COPIES = TextKey.of("jsc.opensouk.field.copies", "Copies");
    static final TextKey FIELD_WHAT = TextKey.of("jsc.opensouk.field.what", "Words");
    static final TextKey NO_LIMIT = TextKey.of("jsc.opensouk.no_limit", "No limit");
    static final TextKey A_COPY = TextKey.of("jsc.opensouk.a_copy", "%s TRC a copy");
    static final TextKey FILE_LINE = TextKey.of("jsc.opensouk.file_line", "%s, %s KB, from %s");
    static final TextKey PICK_ITEM = TextKey.of("jsc.opensouk.pick_item", "Pick from your network's storage");
    static final TextKey PICK_FILE = TextKey.of("jsc.opensouk.pick_file", "Pick a file from your documents");
    static final TextKey IN_STORAGE = TextKey.of("jsc.opensouk.in_storage", "%s, %s in storage");
    static final TextKey NOTHING_STORED = TextKey.of("jsc.opensouk.nothing_stored",
            "Your network keeps no items to sell.");
    static final TextKey NO_DOCUMENTS = TextKey.of("jsc.opensouk.no_documents", "No file in your documents.");
    static final TextKey SELL_NOTE = TextKey.of("jsc.opensouk.sell_note",
            "Each sale hands the buyer a copy. Items are sent to the site's storage when listed, and a listing of"
                    + " anything else holds the buyer's TRC until they confirm or 3 days pass.");
    static final TextKey PUT_IT_UP = TextKey.of("jsc.opensouk.put_it_up", "Put it up");
    static final TextKey FEE_NOTE = TextKey.of("jsc.opensouk.fee_note",
            "The site keeps %s of each sale (its owner's fee)");

    static final TextKey MY_ORDERS = TextKey.of("jsc.opensouk.my_orders", "My orders");
    static final TextKey FROM_PRICE = TextKey.of("jsc.opensouk.from_price", "from %s  -  %s TRC");
    static final TextKey DELIVERED_TO = TextKey.of("jsc.opensouk.delivered_to", "Delivered to %s");
    static final TextKey BEING_SENT = TextKey.of("jsc.opensouk.being_sent", "Being sent to %s");
    /* The network, how many of its items are there, and of how many. */
    static final TextKey BEING_SENT_SOME = TextKey.of("jsc.opensouk.being_sent_some",
            "Being sent to %s: %s of %s are there");
    static final TextKey NO_ROOM = TextKey.of("jsc.opensouk.no_room",
            "%s has no room for them: make some and they come");
    static final TextKey NO_ROOM_FOR_REST = TextKey.of("jsc.opensouk.no_room_for_rest",
            "%s has no room for more: make some and the rest comes (%s of %s are there)");
    static final TextKey WAITING_TERMINAL = TextKey.of("jsc.opensouk.waiting_terminal", "Waiting at the terminal: %s");
    static final TextKey COLLECTED = TextKey.of("jsc.opensouk.collected", "Collected at %s");
    static final TextKey FILE_YOURS = TextKey.of("jsc.opensouk.file_yours", "Yours: download again any time");
    static final TextKey HELD_DAYS = TextKey.of("jsc.opensouk.held_days", "Held until you confirm, %s days left");
    static final TextKey HELD_LAST_DAY = TextKey.of("jsc.opensouk.held_last_day",
            "Held until you confirm, less than a day left");
    static final TextKey DONE = TextKey.of("jsc.opensouk.done", "Done: paid to the seller");
    static final TextKey IN_DISPUTE = TextKey.of("jsc.opensouk.in_dispute", "In dispute: the site's admin decides");
    static final TextKey REFUNDED = TextKey.of("jsc.opensouk.refunded", "Refunded to the wallet that paid");
    static final TextKey DOWNLOAD = TextKey.of("jsc.opensouk.download", "Download");
    static final TextKey CONFIRM = TextKey.of("jsc.opensouk.confirm", "Confirm");
    static final TextKey DISPUTE = TextKey.of("jsc.opensouk.dispute", "Dispute");
    static final TextKey RATED = TextKey.of("jsc.opensouk.rated", "You rated it %s of 5");
    static final TextKey RATE = TextKey.of("jsc.opensouk.rate", "Rate:");
    static final TextKey NO_ORDERS = TextKey.of("jsc.opensouk.no_orders", "No orders yet.");
    static final TextKey DISPUTE_FOOTER = TextKey.of("jsc.opensouk.dispute_footer",
            "Something went wrong? Open a dispute from the order: the site's admin decides.");
    static final TextKey WHY = TextKey.of("jsc.opensouk.why", "Why? (order %s)");
    static final TextKey SEND = TextKey.of("jsc.opensouk.send", "Send");

    static final TextKey MAKE_ACCOUNT = TextKey.of("jsc.opensouk.make_account", "Make your seller account");
    static final TextKey FIELD_NAME = TextKey.of("jsc.opensouk.field.name", "Name");
    static final TextKey FIELD_PASSWORD = TextKey.of("jsc.opensouk.field.password", "Password");
    static final TextKey FIELD_PAID_TO = TextKey.of("jsc.opensouk.field.paid_to", "Paid to (TRC)");
    static final TextKey PAID_TO_LINE = TextKey.of("jsc.opensouk.paid_to_line", "%s, from %s");
    static final TextKey JOIN_NOTE_PAID = TextKey.of("jsc.opensouk.join_note.paid",
            "Your sales are paid to this address, less the site's fee.");
    static final TextKey JOIN_NOTE_SITE = TextKey.of("jsc.opensouk.join_note.site_only",
            "The account works on this site only.");
    static final TextKey MAKE_BUTTON = TextKey.of("jsc.opensouk.make_button", "Make the account");
    static final TextKey HAVE_ACCOUNT = TextKey.of("jsc.opensouk.have_account", "Have an account? Sign in");
    static final TextKey NO_WALLETS = TextKey.of("jsc.opensouk.no_wallets",
            "No wallet on this computer: make one in the Crypto Wallet.");
    static final TextKey SIGN_IN_TITLE = TextKey.of("jsc.opensouk.sign_in_title", "Sign in to OpenSouk");
    static final TextKey NO_ACCOUNT = TextKey.of("jsc.opensouk.no_account", "No account yet? Make one");

    static final TextKey SITE_ADMIN = TextKey.of("jsc.opensouk.site_admin", "Site admin");
    static final TextKey ON_SERVER = TextKey.of("jsc.opensouk.on_server", "%s, on %s (%s)");
    static final TextKey FEE_TITLE = TextKey.of("jsc.opensouk.fee_title", "The site's fee");
    static final TextKey FEE_LINE = TextKey.of("jsc.opensouk.fee_line", "%s of each sale, paid to %s");
    static final TextKey FEE_FREE = TextKey.of("jsc.opensouk.fee_free", "Any share from 0 to %s: it is your site.");
    static final TextKey HELD_TITLE = TextKey.of("jsc.opensouk.held_title", "Held by the site");
    static final TextKey ITEMS_IN_ESCROW = TextKey.of("jsc.opensouk.items_in_escrow", "Items in escrow");
    static final CountText ITEMS_VALUE = new CountText(TextKey.of("jsc.opensouk.items_value_one", "%s in %s listing"),
            TextKey.of("jsc.opensouk.items_value", "%s in %s listings"));
    static final TextKey TRC_HELD = TextKey.of("jsc.opensouk.trc_held", "TRC held");
    static final CountText TRC_VALUE = new CountText(TextKey.of("jsc.opensouk.trc_value_one", "%s TRC in %s order"),
            TextKey.of("jsc.opensouk.trc_value", "%s TRC in %s orders"));
    static final TextKey SELLERS_LABEL = TextKey.of("jsc.opensouk.sellers_label", "Sellers");
    static final TextKey SELLERS_VALUE = TextKey.of("jsc.opensouk.sellers_value", "%s, %s new this week");
    static final TextKey DISPUTES = TextKey.of("jsc.opensouk.disputes", "Disputes");
    static final TextKey ORDER_NUMBER = TextKey.of("jsc.opensouk.order_number", "Order %s");
    static final TextKey SOLD_BY = TextKey.of("jsc.opensouk.sold_by", "\"%s\", %s -> %s");
    static final TextKey PAY_SELLER = TextKey.of("jsc.opensouk.pay_seller", "Pay seller");
    static final TextKey REFUND_BUYER = TextKey.of("jsc.opensouk.refund_buyer", "Refund buyer");
    static final TextKey NO_DISPUTES = TextKey.of("jsc.opensouk.no_disputes", "No disputes.");
    static final TextKey ADMIN_ONLY = TextKey.of("jsc.opensouk.admin_only", "Only the site's admin sees this page.");

    static final TextKey PROFILE = TextKey.of("jsc.opensouk.profile", "Profile");
    static final TextKey WALLETS = TextKey.of("jsc.opensouk.wallets", "Wallets");
    static final TextKey SELLING = TextKey.of("jsc.opensouk.selling", "Selling");
    static final TextKey BUYING = TextKey.of("jsc.opensouk.buying", "Buying");
    static final TextKey SECURITY = TextKey.of("jsc.opensouk.security", "Security");
    static final TextKey MESSAGES = TextKey.of("jsc.opensouk.messages", "Messages");
    static final TextKey YOUR_WALLETS = TextKey.of("jsc.opensouk.your_wallets", "Your wallets");
    static final TextKey ONE_ACCOUNT = TextKey.of("jsc.opensouk.one_account",
            "One account buys and sells: pay from any wallet, get paid into the one you pick.");
    static final TextKey COLUMN_WALLET = TextKey.of("jsc.opensouk.column.wallet", "Wallet");
    static final TextKey COLUMN_COIN = TextKey.of("jsc.opensouk.column.coin", "Coin");
    static final TextKey COLUMN_BALANCE = TextKey.of("jsc.opensouk.column.balance", "Balance");
    static final TextKey COLUMN_USE = TextKey.of("jsc.opensouk.column.use", "Use");
    static final TextKey USE_BOTH = TextKey.of("jsc.opensouk.use.both", "pays, gets paid");
    static final TextKey USE_PAID = TextKey.of("jsc.opensouk.use.paid", "gets paid");
    static final TextKey USE_PAYS = TextKey.of("jsc.opensouk.use.pays", "pays");
    static final TextKey USE_HAND = TextKey.of("jsc.opensouk.use.hand", "pays, by hand");
    static final TextKey WHERE_LINE = TextKey.of("jsc.opensouk.where_line", "%s . %s");
    static final TextKey AMOUNT = TextKey.of("jsc.opensouk.amount", "%s %s");
    static final TextKey ADD_WALLET = TextKey.of("jsc.opensouk.add_wallet", "Add a wallet");
    static final TextKey ADD_NOTE = TextKey.of("jsc.opensouk.add_note",
            "Adding one asks the wallet to sign: no key leaves it.");
    static final TextKey ON_THIS_COMPUTER = TextKey.of("jsc.opensouk.on_this_computer",
            "On this computer, not yet yours here:");
    static final TextKey ADD = TextKey.of("jsc.opensouk.add", "Add");
    static final TextKey REMOVE = TextKey.of("jsc.opensouk.remove", "Remove");
    static final TextKey PAYOUTS_GO = TextKey.of("jsc.opensouk.payouts_go", "Payouts from your sales go to");
    static final TextKey YOU_PAY_WITH = TextKey.of("jsc.opensouk.you_pay_with", "You pay with");
    static final TextKey ASK_EACH = TextKey.of("jsc.opensouk.ask_each", "ask me each time");
    static final TextKey PAYOUT_LINE = TextKey.of("jsc.opensouk.payout_line", "%s (%s)");
    static final TextKey YOUR_LISTINGS = TextKey.of("jsc.opensouk.your_listings", "Your listings");
    static final TextKey YOUR_SALES = TextKey.of("jsc.opensouk.your_sales", "Your sales");
    static final TextKey SOLD_TO = TextKey.of("jsc.opensouk.sold_to", "to %s  -  %s TRC");
    static final TextKey NO_LISTINGS_YET = TextKey.of("jsc.opensouk.no_listings_yet", "Nothing listed yet.");
    static final TextKey OPEN = TextKey.of("jsc.opensouk.open", "open");
    static final TextKey CLOSED = TextKey.of("jsc.opensouk.closed", "closed");
    /* Its items have not all reached the site's network yet. */
    static final TextKey ARRIVING = TextKey.of("jsc.opensouk.arriving", "on its way");
    static final TextKey CHANGE_PASSWORD = TextKey.of("jsc.opensouk.change_password", "Change the password");
    static final TextKey FIELD_OLD = TextKey.of("jsc.opensouk.field.old", "Now");
    static final TextKey FIELD_NEW = TextKey.of("jsc.opensouk.field.new", "New");
    static final TextKey SAVE = TextKey.of("jsc.opensouk.save", "Save");
    static final TextKey SECURITY_NOTE = TextKey.of("jsc.opensouk.security_note",
            "The site keeps a hash of your password, never the password itself.");

    static final TextKey WRITE_TO = TextKey.of("jsc.opensouk.write_to", "Write to %s");
    static final TextKey NO_MESSAGES = TextKey.of("jsc.opensouk.no_messages", "No messages yet.");
    static final TextKey MESSAGE_LINE = TextKey.of("jsc.opensouk.message_line", "%s -> %s, day %s");
    static final TextKey ABOUT = TextKey.of("jsc.opensouk.about", "about listing %s");

    static final TextKey NOT_FOUND = TextKey.of("jsc.opensouk.not_found", "There is no page here.");
    static final TextKey SITE_DOWN = TextKey.of("jsc.opensouk.site_down",
            "The site is not up: its server is off, or the OpenSouk service stopped.");
    static final TextKey LOADING = TextKey.of("jsc.opensouk.loading", "Loading...");
    static final TextKey SIGN_IN_FIRST = TextKey.of("jsc.opensouk.sign_in_first", "Sign in to see this page.");

    static final TextKey NOTE_WRONG_PASSWORD = TextKey.of("jsc.opensouk.note.wrong_password",
            "Wrong name or password.");
    static final TextKey NOTE_NAME_TAKEN = TextKey.of("jsc.opensouk.note.name_taken", "That name is taken.");
    static final TextKey NOTE_BAD_NAME = TextKey.of("jsc.opensouk.note.bad_name",
            "A name is one word of 24 letters at most.");
    static final TextKey NOTE_NO_PAYOUT = TextKey.of("jsc.opensouk.note.no_payout",
            "Pick the wallet your sales are paid into.");
    static final TextKey NOTE_ADMIN_ELSEWHERE = TextKey.of("jsc.opensouk.note.admin_elsewhere",
            "The admin's account is made from the site's own network.");
    static final TextKey NOTE_SIGN_IN = TextKey.of("jsc.opensouk.note.sign_in", "Sign in first.");
    static final TextKey NOTE_LISTED = TextKey.of("jsc.opensouk.note.listed", "Listed.");
    static final TextKey NOTE_NO_TITLE = TextKey.of("jsc.opensouk.note.no_title", "Give it a title.");
    static final TextKey NOTE_NO_PRICE = TextKey.of("jsc.opensouk.note.no_price", "Give it a price in TRC.");
    static final TextKey NOTE_TOO_FEW = TextKey.of("jsc.opensouk.note.too_few",
            "Your network keeps %s of them that no listing holds.");
    static final TextKey NOTE_CANNOT_SEND = TextKey.of("jsc.opensouk.note.cannot_send",
            "Your network cannot send items into %s: its federation port must let yours send.");
    static final TextKey NOTE_NO_FILE = TextKey.of("jsc.opensouk.note.no_file", "No file at %s.");
    static final TextKey NOTE_FILE_TOO_BIG = TextKey.of("jsc.opensouk.note.file_too_big",
            "The site takes files of 64 KB at most.");
    static final TextKey NOTE_SOLD_OUT = TextKey.of("jsc.opensouk.note.sold_out", "Sold: it can no longer be bought.");
    static final TextKey NOTE_DOWNLOADED = TextKey.of("jsc.opensouk.note.downloaded", "Saved as %s.");
    static final TextKey NOTE_CONFIRMED = TextKey.of("jsc.opensouk.note.confirmed",
            "Confirmed: the seller is paid.");
    static final TextKey NOTE_DISPUTED = TextKey.of("jsc.opensouk.note.disputed",
            "Dispute opened: the site's admin decides.");
    static final TextKey NOTE_RATED = TextKey.of("jsc.opensouk.note.rated", "Thank you for the rating.");
    static final TextKey NOTE_SELLER_PAID = TextKey.of("jsc.opensouk.note.seller_paid",
            "Decided: %s TRC paid to %s, the seller.");
    static final TextKey NOTE_REFUNDED = TextKey.of("jsc.opensouk.note.refunded",
            "Decided: %s TRC refunded to %s, the buyer.");
    static final TextKey NOTE_FEE_SET = TextKey.of("jsc.opensouk.note.fee_set", "The fee is set.");
    static final TextKey NOTE_WALLET_ADDED = TextKey.of("jsc.opensouk.note.wallet_added", "Wallet added.");
    static final TextKey NOTE_WALLET_REMOVED = TextKey.of("jsc.opensouk.note.wallet_removed", "Wallet taken off.");
    static final TextKey NOTE_PAYOUT_SET = TextKey.of("jsc.opensouk.note.payout_set",
            "Your sales are paid into it now.");
    static final TextKey NOTE_PASSWORD_SET = TextKey.of("jsc.opensouk.note.password_set", "Password changed.");
    static final TextKey NOTE_MESSAGE_SENT = TextKey.of("jsc.opensouk.note.message_sent", "Sent.");
    static final TextKey NOTE_PAYING = TextKey.of("jsc.opensouk.note.paying",
            "Confirm in the Crypto Wallet: it opened on the payment.");
    static final TextKey NOTE_TAKEN_DOWN = TextKey.of("jsc.opensouk.note.taken_down", "Taken down.");
    static final TextKey NOTE_JOINED = TextKey.of("jsc.opensouk.note.joined", "Welcome to OpenSouk.");
    static final TextKey NOTE_WALLET_NOT_HERE = TextKey.of("jsc.opensouk.note.wallet_not_here",
            "That wallet is not one of your account's on this computer.");
    static final TextKey NOTE_ADMIN_ONLY = TextKey.of("jsc.opensouk.note.admin_only", "Only the site's admin may.");
    static final TextKey NOTE_NO_NETWORK = TextKey.of("jsc.opensouk.note.no_network",
            "Items are sold from a network's storage: this computer is on none.");
    static final TextKey NOTE_NOT_YOURS = TextKey.of("jsc.opensouk.note.not_yours", "That is not yours to do.");
    static final TextKey NOTE_CANNOT_DELIVER = TextKey.of("jsc.opensouk.note.cannot_deliver",
            "Pick where the items go.");
    static final TextKey NOTE_SHORT_PASSWORD = TextKey.of("jsc.opensouk.note.short_password",
            "A password needs four letters at least.");
    static final TextKey NOTE_CANNOT_RETURN = TextKey.of("jsc.opensouk.note.cannot_return",
            "Not taken down: the site cannot send the items back to %s until its federation port lets it.");
    static final TextKey NOTE_NOT_THERE = TextKey.of("jsc.opensouk.note.not_there",
            "Its items are not in the site's storage now: nothing was paid.");

    private SoukTexts() {
    }
}
