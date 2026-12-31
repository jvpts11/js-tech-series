/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.operation.payload.souk.SoukActions;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/** What OpenSouk says came of the last thing a page did, in the player's language. */
final class SoukNotes {

    private static final Map<Integer, TextKey> NOTES = Map.ofEntries(
            Map.entry(SoukActions.NOTE_WRONG_PASSWORD, SoukTexts.NOTE_WRONG_PASSWORD),
            Map.entry(SoukActions.NOTE_NAME_TAKEN, SoukTexts.NOTE_NAME_TAKEN),
            Map.entry(SoukActions.NOTE_BAD_NAME, SoukTexts.NOTE_BAD_NAME),
            Map.entry(SoukActions.NOTE_NO_PAYOUT, SoukTexts.NOTE_NO_PAYOUT),
            Map.entry(SoukActions.NOTE_ADMIN_ELSEWHERE, SoukTexts.NOTE_ADMIN_ELSEWHERE),
            Map.entry(SoukActions.NOTE_SIGN_IN, SoukTexts.NOTE_SIGN_IN),
            Map.entry(SoukActions.NOTE_LISTED, SoukTexts.NOTE_LISTED),
            Map.entry(SoukActions.NOTE_NO_TITLE, SoukTexts.NOTE_NO_TITLE),
            Map.entry(SoukActions.NOTE_NO_PRICE, SoukTexts.NOTE_NO_PRICE),
            Map.entry(SoukActions.NOTE_TOO_FEW, SoukTexts.NOTE_TOO_FEW),
            Map.entry(SoukActions.NOTE_CANNOT_SEND, SoukTexts.NOTE_CANNOT_SEND),
            Map.entry(SoukActions.NOTE_NO_FILE, SoukTexts.NOTE_NO_FILE),
            Map.entry(SoukActions.NOTE_FILE_TOO_BIG, SoukTexts.NOTE_FILE_TOO_BIG),
            Map.entry(SoukActions.NOTE_SOLD_OUT, SoukTexts.NOTE_SOLD_OUT),
            Map.entry(SoukActions.NOTE_DOWNLOADED, SoukTexts.NOTE_DOWNLOADED),
            Map.entry(SoukActions.NOTE_CONFIRMED, SoukTexts.NOTE_CONFIRMED),
            Map.entry(SoukActions.NOTE_DISPUTED, SoukTexts.NOTE_DISPUTED),
            Map.entry(SoukActions.NOTE_RATED, SoukTexts.NOTE_RATED),
            Map.entry(SoukActions.NOTE_DECIDED, SoukTexts.NOTE_SELLER_PAID),
            Map.entry(SoukActions.NOTE_REFUNDED, SoukTexts.NOTE_REFUNDED),
            Map.entry(SoukActions.NOTE_FEE_SET, SoukTexts.NOTE_FEE_SET),
            Map.entry(SoukActions.NOTE_WALLET_ADDED, SoukTexts.NOTE_WALLET_ADDED),
            Map.entry(SoukActions.NOTE_WALLET_REMOVED, SoukTexts.NOTE_WALLET_REMOVED),
            Map.entry(SoukActions.NOTE_PAYOUT_SET, SoukTexts.NOTE_PAYOUT_SET),
            Map.entry(SoukActions.NOTE_PASSWORD_SET, SoukTexts.NOTE_PASSWORD_SET),
            Map.entry(SoukActions.NOTE_MESSAGE_SENT, SoukTexts.NOTE_MESSAGE_SENT),
            Map.entry(SoukActions.NOTE_PAYING, SoukTexts.NOTE_PAYING),
            Map.entry(SoukActions.NOTE_TAKEN_DOWN, SoukTexts.NOTE_TAKEN_DOWN),
            Map.entry(SoukActions.NOTE_JOINED, SoukTexts.NOTE_JOINED),
            Map.entry(SoukActions.NOTE_WALLET_NOT_HERE, SoukTexts.NOTE_WALLET_NOT_HERE),
            Map.entry(SoukActions.NOTE_ADMIN_ONLY, SoukTexts.NOTE_ADMIN_ONLY),
            Map.entry(SoukActions.NOTE_NO_NETWORK, SoukTexts.NOTE_NO_NETWORK),
            Map.entry(SoukActions.NOTE_NOT_YOURS, SoukTexts.NOTE_NOT_YOURS),
            Map.entry(SoukActions.NOTE_CANNOT_DELIVER, SoukTexts.NOTE_CANNOT_DELIVER),
            Map.entry(SoukActions.NOTE_SHORT_PASSWORD, SoukTexts.NOTE_SHORT_PASSWORD),
            Map.entry(SoukActions.NOTE_CANNOT_RETURN, SoukTexts.NOTE_CANNOT_RETURN),
            Map.entry(SoukActions.NOTE_NOT_THERE, SoukTexts.NOTE_NOT_THERE));
    /* The notes of something done, shown green; the rest are amber. */
    private static final Set<Integer> GOOD = Set.of(SoukActions.NOTE_LISTED, SoukActions.NOTE_DOWNLOADED,
            SoukActions.NOTE_CONFIRMED, SoukActions.NOTE_DISPUTED, SoukActions.NOTE_RATED, SoukActions.NOTE_DECIDED,
            SoukActions.NOTE_REFUNDED, SoukActions.NOTE_FEE_SET, SoukActions.NOTE_WALLET_ADDED,
            SoukActions.NOTE_WALLET_REMOVED, SoukActions.NOTE_PAYOUT_SET, SoukActions.NOTE_PASSWORD_SET,
            SoukActions.NOTE_MESSAGE_SENT, SoukActions.NOTE_PAYING, SoukActions.NOTE_TAKEN_DOWN,
            SoukActions.NOTE_JOINED);

    private SoukNotes() {
    }

    /** The words of {@code note}, or null for none to show. */
    @Nullable
    static TextKey of(final int note) {
        return NOTES.get(note);
    }

    /** Whether {@code note} tells of something done. */
    static boolean good(final int note) {
        return GOOD.contains(note);
    }

    /** {@code key}'s words with what the note names, for those that name something. */
    static String text(final TextKey key, final String named) {
        return key.english().contains("%s")
                ? GameText.resolve(key.with((Object[]) named.split(SoukActions.NOTE_PARTS, -1)))
                : GameText.resolve(key);
    }
}
