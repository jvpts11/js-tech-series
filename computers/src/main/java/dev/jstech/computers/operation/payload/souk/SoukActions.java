/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.souk;

/** What a page of OpenSouk asks its site ({@link SoukPayload.Ask}), and what came of it ({@link SoukPayload.View}). */
public final class SoukActions {

    /** Show the page. */
    public static final int VIEW = 0;
    /** Make an account: its name, its password, the path of this computer's wallet it is paid into. */
    public static final int JOIN = 1;
    /** Sign in: the name and the password. */
    public static final int SIGN_IN = 2;
    public static final int SIGN_OUT = 3;
    /**
     * Put a listing up: its kind's ordinal, title, words, price in TRC, then the count of items or the file's path,
     * and the copies.
     */
    public static final int SELL = 4;
    /** Pay for a listing: its number, the path of the wallet that pays, and where its items go (an index). */
    public static final int PAY = 5;
    /** Confirm an order of anything else was done: its number. */
    public static final int CONFIRM = 6;
    /** Open a dispute on an order: its number and why. */
    public static final int DISPUTE = 7;
    /** Rate an order's seller: its number and the stars. */
    public static final int RATE = 8;
    /** Download an order's file again: its number. */
    public static final int DOWNLOAD = 9;
    /** The admin decides a dispute: the order's number, and 1 to pay the seller or 0 to refund the buyer. */
    public static final int DECIDE = 10;
    /** The admin sets the site's fee, in thousandths. */
    public static final int SET_FEE = 11;
    /** Add one of this computer's wallets to the account: its path. */
    public static final int ADD_WALLET = 12;
    /** Take a wallet off the account: its address. */
    public static final int REMOVE_WALLET = 13;
    /** Have sales paid into a wallet of the account: its address. */
    public static final int SET_PAYOUT = 14;
    /** Take a listing down: its number. */
    public static final int TAKE_DOWN = 15;
    /** Write to an account: its name, the listing it is about, the words. */
    public static final int MESSAGE = 16;
    /** Change the password: the old one and the new one. */
    public static final int SET_PASSWORD = 17;

    public static final int NOTE_NONE = 0;
    public static final int NOTE_WRONG_PASSWORD = 1;
    public static final int NOTE_NAME_TAKEN = 2;
    public static final int NOTE_BAD_NAME = 3;
    public static final int NOTE_NO_PAYOUT = 4;
    public static final int NOTE_ADMIN_ELSEWHERE = 5;
    public static final int NOTE_SIGN_IN = 6;
    public static final int NOTE_LISTED = 7;
    public static final int NOTE_NO_TITLE = 8;
    public static final int NOTE_NO_PRICE = 9;
    /** The network keeps fewer of the items than the listing asks: the count it keeps. */
    public static final int NOTE_TOO_FEW = 10;
    /** The computer's network may not send into the site's: the site's network's name. */
    public static final int NOTE_CANNOT_SEND = 11;
    /** No file at the path given: the path. */
    public static final int NOTE_NO_FILE = 12;
    public static final int NOTE_FILE_TOO_BIG = 13;
    public static final int NOTE_SOLD_OUT = 14;
    /** The file was saved: its path. */
    public static final int NOTE_DOWNLOADED = 15;
    public static final int NOTE_CONFIRMED = 16;
    public static final int NOTE_DISPUTED = 17;
    public static final int NOTE_RATED = 18;
    public static final int NOTE_DECIDED = 19;
    public static final int NOTE_FEE_SET = 20;
    public static final int NOTE_WALLET_ADDED = 21;
    public static final int NOTE_WALLET_REMOVED = 22;
    public static final int NOTE_PAYOUT_SET = 23;
    public static final int NOTE_PASSWORD_SET = 24;
    public static final int NOTE_MESSAGE_SENT = 25;
    /** The Crypto Wallet opened on the payment. */
    public static final int NOTE_PAYING = 26;
    public static final int NOTE_TAKEN_DOWN = 27;
    public static final int NOTE_JOINED = 28;
    /** The wallet chosen is not on this computer. */
    public static final int NOTE_WALLET_NOT_HERE = 29;
    /** Only the admin may do that. */
    public static final int NOTE_ADMIN_ONLY = 30;
    /** The site is not up any more: its server is off, or it stopped the service. */
    public static final int NOTE_SITE_DOWN = 31;
    /** Items need the computer's network to keep them: it is on none with storage. */
    public static final int NOTE_NO_NETWORK = 32;
    public static final int NOTE_NOT_YOURS = 33;
    public static final int NOTE_CANNOT_DELIVER = 34;
    /** A password needs four letters at least. */
    public static final int NOTE_SHORT_PASSWORD = 35;
    /** The site may not send the listing's items back to the network they came from: that network's name. */
    public static final int NOTE_CANNOT_RETURN = 36;
    /** The items of the listing were taken out of the site's storage since they were put up: nothing is paid. */
    public static final int NOTE_NOT_THERE = 37;
    /** A dispute decided for its buyer: how much went back to them, and who they are. */
    public static final int NOTE_REFUNDED = 38;
    /** What stands between the parts of a note that names more than one thing. */
    public static final String NOTE_PARTS = "\n";

    /** Where a wallet is, as the site keeps it: a Coldkey, or a computer's Crypto Wallet followed by its name. */
    public static final String WHERE_COLDKEY = "coldkey";
    public static final String WHERE_COMPUTER = "computer:";

    private SoukActions() {
    }
}
