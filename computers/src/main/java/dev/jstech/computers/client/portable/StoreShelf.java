/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.StoreState.Tab;
import dev.jstech.computers.engine.EngineVersions;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableShelfPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's store lists (computers/docs/design/wireless.md), whichever family draws it: the systems' own apps
 * and those players made, each with who made it, its package, its version and its size, and what its button does: get
 * it, put the newer version over the one on the device, or open it.
 */
@TextHolder
final class StoreShelf {

    static final TextKey MADE_BY_PLAYERS = TextKey.of("jsc.mobile.store.made_by_players", "Made by players");
    static final TextKey NONE = TextKey.of("jsc.mobile.store.none", "No player has published an app here yet");
    static final TextKey UPDATE = TextKey.of("jsc.mobile.store.update", "Update");
    /* A package's mark, its version and its size in kilobytes. */
    private static final TextKey LINE = TextKey.of("jsc.mobile.store.line", ".%s v%s %s KB");
    private static final int KILOBYTE = 1_024;

    private StoreShelf() {
    }

    /** Everything the store of {@code f}'s device lists, the systems' own first, for the stores that have no tabs. */
    static List<Item> all(final MobileFrame f) {
        return items(f, Tab.SEARCH, "");
    }

    /** What the store of {@code f}'s device lists under {@code tab}, {@code search} typed. */
    static List<Item> items(final MobileFrame f, final Tab tab, final String search) {
        final List<Item> out = new ArrayList<>();
        if (tab == Tab.OWN_APPS || tab == Tab.SEARCH) {
            f.storeApps().forEach(app -> out.add(own(app, f)));
        }
        if (tab != Tab.OWN_APPS) {
            final List<AppCard> cards = new ArrayList<>(cards(f));
            if (tab == Tab.TOP) {
                cards.sort(Comparator.comparingInt(AppCard::installs).reversed());
            }
            for (final AppCard card : cards) {
                final Item item = player(card, f);
                if ((tab != Tab.GAMES || card.game()) && (tab != Tab.UPDATES || item.does() == Does.UPDATE)) {
                    out.add(item);
                }
            }
        }
        final String wanted = search.strip().toLowerCase(Locale.ROOT);
        out.removeIf(item -> !wanted.isEmpty() && !item.name().toLowerCase(Locale.ROOT).contains(wanted));
        return out;
    }

    /** The word on the button of an app, on a store that installs; the Quince Store's says Get. */
    static TextKey word(final Does does) {
        return switch (does) {
            case GET -> MobileTexts.INSTALL;
            case UPDATE -> UPDATE;
            case OPEN -> MobileTexts.OPEN;
        };
    }

    /** What the last thing done in the store of {@code f}'s device came to, or empty for nothing. */
    static String note(final MobileFrame f) {
        final PortableShelfPayload shelf = f.session() == null ? null : OwnAppViews.shelf(f.session().device());
        return shelf == null || shelf.note().isEmpty() ? "" : MobileTexts.say(shelf.note());
    }

    /** Asks for what players published, for the store of the device {@code device}. */
    static void ask(final UUID device) {
        PacketDistributor.sendToServer(PortableActionPayload.of(device, Action.SHELF));
    }

    private static List<AppCard> cards(final MobileFrame f) {
        final PortableShelfPayload shelf = f.session() == null ? null : OwnAppViews.shelf(f.session().device());
        return shelf == null || !f.mirror() ? List.of() : shelf.apps();
    }

    private static Item own(final MobileApp app, final MobileFrame f) {
        final boolean on = f.installed().contains(app);
        return new Item(MobileArt.glyph(app), MobileParts.name(app, f.model().system()),
                MobileTexts.say(MobileTexts.THE_MIRROR), "", on ? Does.OPEN : Does.GET,
                on ? MobileTap.open(app) : f.mirror() ? MobileTap.install(app) : null, false);
    }

    private static Item player(final AppCard card, final MobileFrame f) {
        String on = null;
        for (final PortableViewPayload.Own own : f.owned()) {
            if (own.card().id().equals(card.id())) {
                on = own.card().version();
            }
        }
        // Only a version newer than the device's updates it: an older one put back on the store leaves it as it is.
        final Does does = on == null ? Does.GET : EngineVersions.atLeast(on, card.version()) ? Does.OPEN : Does.UPDATE;
        final UUID device = f.session() == null ? null : f.session().device();
        return new Item(OwnIcons.glyph(card.id()), card.title(), card.maker(), MobileTexts.say(LINE.with(
                f.model().system().family().packageExtension(), card.version(),
                Math.max(1, card.chars() / KILOBYTE))), does, does == Does.OPEN
                ? MobileTap.open(OpenApp.own(card.id())) : device == null ? null : MobileTap.run(() ->
                PacketDistributor.sendToServer(PortableActionPayload.named(device, Action.OWN_INSTALL, card.id()))),
                true);
    }

    /** What an app's button does. */
    enum Does {
        GET, UPDATE, OPEN
    }

    /**
     * An app the store lists.
     *
     * @param glyph    its icon's glyph
     * @param name     its name
     * @param maker    who it is from
     * @param line     its package, its version and its size; empty for the systems' own
     * @param does     what its button does
     * @param tap      the touch that does it, or null when it cannot be done now
     * @param byPlayer whether a player made it
     */
    record Item(String glyph, String name, String maker, String line, Does does, @Nullable MobileTap tap,
                boolean byPlayer) {
    }
}
