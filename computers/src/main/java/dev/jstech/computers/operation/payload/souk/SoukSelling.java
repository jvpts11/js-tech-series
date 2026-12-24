/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.souk;

import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.souk.SoukDelivery;
import dev.jstech.computers.souk.SoukFiles;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * Putting a listing up on OpenSouk (computers/docs/design/teracoin.md, "OpenSouk"): items the seller's network keeps,
 * sent into the site's network's storage where it is another; a file of the seller's computer, its text kept by the
 * site; or anything else, in words.
 */
final class SoukSelling {

    private SoukSelling() {
    }

    /** Puts up the listing the page's form describes, for the account signed in. */
    static void sell(final SoukPayloads.Asked c) {
        final SoukSite.Kind kind = SoukSite.Kind.find(c.number(0));
        final String title = c.arg(1).trim();
        if (kind == null || title.isEmpty()) {
            c.note = SoukActions.NOTE_NO_TITLE;
            return;
        }
        final long price = c.price(3);
        if (price <= 0L) {
            c.note = SoukActions.NOTE_NO_PRICE;
            return;
        }
        final SoukSite.Goods goods = switch (kind) {
            case ITEM -> items(c);
            case FILE -> file(c);
            case OTHER -> SoukSite.Goods.WORDS;
        };
        if (goods == null) {
            return;
        }
        final NetworkUuid mine = c.machine.networkUuid();
        Optional<FederatedOperation> sent = Optional.empty();
        if (kind == SoukSite.Kind.ITEM && !mine.equals(c.site.network())) {
            sent = SoukDelivery.toSite(c.level, c.site, mine, c.ask.item().orElseThrow(), goods.count());
            if (sent.isEmpty()) {
                cannotSend(c);
                return;
            }
        }
        final SoukSite.Origin origin = mine == null ? new SoukSite.Origin("", "")
                : new SoukSite.Origin(mine.asString(), c.networkName());
        final SoukSite.Listing made = c.state.list(c.account, kind, title, c.arg(2), price, goods, c.day(), origin);
        if (made == null) {
            sent.ifPresent(FederatedOperation::cancel);
            c.note = SoukActions.NOTE_SIGN_IN;
            return;
        }
        // From another network it opens once its items are in the site's: until then nobody can buy them.
        sent.ifPresent(going -> SoukDelivery.bring(c.state, made, mine, c.ask.item().orElseThrow(), going));
        c.note = SoukActions.NOTE_LISTED;
        c.noteText = Integer.toString(made.id());
    }

    /* The site's network does not take them, or cannot be reached. */
    private static void cannotSend(final SoukPayloads.Asked c) {
        c.note = SoukActions.NOTE_CANNOT_SEND;
        c.noteText = NetworkNames.of(c.level.getServer(), c.site.network())
                .orElse(ShortId.of(c.site.network().asString()));
    }

    /*
     * The items of a listing: what the seller's network keeps and no listing holds yet, which the site's network lets
     * in when that is another; null, the note set, when they cannot be.
     */
    @Nullable
    private static SoukSite.Goods items(final SoukPayloads.Asked c) {
        final Optional<StorageKey> key = c.ask.item();
        final int count = c.number(4);
        final NetworkUuid mine = c.machine.networkUuid();
        if (mine == null) {
            c.note = SoukActions.NOTE_NO_NETWORK;
            return null;
        }
        if (key.isEmpty() || count <= 0) {
            c.note = SoukActions.NOTE_TOO_FEW;
            c.noteText = "0";
            return null;
        }
        final String encoded = c.encode(key.get());
        final long kept = SoukDelivery.kept(c.level, mine, key.get());
        final boolean own = mine.equals(c.site.network());
        final long free = own ? kept - c.state.heldOf(encoded) : kept;
        if (free < count) {
            c.note = SoukActions.NOTE_TOO_FEW;
            c.noteText = Long.toString(Math.max(0L, free));
            return null;
        }
        if (!own && !SoukDelivery.maySend(c.level, mine, c.site.network())) {
            cannotSend(c);
            return null;
        }
        return new SoukSite.Goods(encoded, count, "", "", 0);
    }

    /* The file of a listing, read from the seller's computer; null, the note set, when it cannot be. */
    @Nullable
    private static SoukSite.Goods file(final SoukPayloads.Asked c) {
        final FileService files = c.files();
        final Optional<SoukFiles.Read> read = files == null ? Optional.empty()
                : SoukFiles.read(c.machine, files, c.arg(4).trim());
        if (read.isEmpty()) {
            c.note = SoukActions.NOTE_NO_FILE;
            c.noteText = c.arg(4).trim();
            return null;
        }
        if (read.get().text().length() > SoukSite.FILE_MOST) {
            c.note = SoukActions.NOTE_FILE_TOO_BIG;
            return null;
        }
        return new SoukSite.Goods("", 0, SoukFiles.nameOf(read.get().path()), read.get().text(),
                Math.max(0, c.number(5)));
    }
}
