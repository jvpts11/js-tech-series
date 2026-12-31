/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.StoreState.Sheet;
import dev.jstech.computers.client.portable.StoreState.Tab;
import dev.jstech.computers.engine.EngineVersions;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableShelfPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.computers.portable.PortableStoreKept;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.store.AppDownloads;
import dev.jstech.computers.portable.store.StoreKind;
import dev.jstech.computers.portable.store.StoreListing;
import dev.jstech.computers.portable.store.StoreNeed;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's store lists (computers/docs/design/wireless.md), whichever family draws it: the systems' own apps
 * and those players made, each with all its page says of it, and what its button does: ask for it, put the newer
 * version over the one on the device, open it, or give it up while it is on its way.
 */
final class StoreShelf {

    private static final int KILOBYTE = 1_024;
    private static final int THOUSANDTHS = 1_000;

    private StoreShelf() {
    }

    /** What the store of {@code f}'s device lists where {@code at} stands. */
    static List<Item> items(final MobileFrame f, final StoreState at) {
        final List<Item> out = all(f);
        final Tab tab = at.search().isEmpty() ? at.tab() : Tab.SEARCH;
        switch (tab) {
            case GAMES -> out.removeIf(item -> item.kind() != StoreKind.GAMES);
            case PLAYERS -> out.removeIf(item -> !item.byPlayer());
            case KINDS -> out.removeIf(item -> item.kind() != at.kind());
            case TOP -> out.sort(Comparator.comparingInt(Item::phones).reversed());
            case MINE -> out.removeIf(item -> item.does() == Does.GET || item.does() == Does.NEWER);
            case UPDATES -> out.removeIf(item -> item.does() != Does.UPDATE
                    && !(item.does() == Does.COMING && item.installed()));
            case SEARCH -> {
                final String wanted = at.search().strip().toLowerCase(Locale.ROOT);
                out.removeIf(item -> !item.name().toLowerCase(Locale.ROOT).contains(wanted));
            }
            // First what suits the network and is not here yet, then the rest; what needs a newer device last.
            case OWN_APPS -> {
                out.removeIf(Item::byPlayer);
                out.sort(Comparator.comparingInt(StoreShelf::rank));
            }
        }
        return out;
    }

    /** Everything the store of {@code f}'s device knows, the systems' own first. */
    static List<Item> all(final MobileFrame f) {
        final PortableShelfPayload shelf = shelf(f);
        final List<Item> out = new ArrayList<>();
        final MobileFamily family = f.model().system().family();
        for (final MobileApp app : MobileApp.values()) {
            final StoreListing listing = StoreListing.of(app);
            if (listing != null && app.inStore() && (app.runsOn(f.model()) || app.comesToLater(family))) {
                out.add(own(app, listing, shelf, f));
            }
        }
        if (shelf != null && f.mirror()) {
            shelf.apps().forEach(card -> out.add(player(card, f)));
        }
        return out;
    }

    /** The app that goes by {@code id} in the store of {@code f}'s device, or null when none does. */
    @Nullable
    static Item find(final MobileFrame f, final String id) {
        for (final Item item : all(f)) {
            if (item.id().equals(id)) {
                return item;
            }
        }
        return null;
    }

    /** What the last thing done in the store of {@code f}'s device came to, or empty for nothing. */
    static String note(final MobileFrame f) {
        final PortableShelfPayload shelf = shelf(f);
        return shelf == null || shelf.note().isEmpty() ? "" : MobileTexts.say(shelf.note());
    }

    /** Asks for what the Mirror has, for the store of the device {@code device}. */
    static void ask(final UUID device) {
        PacketDistributor.sendToServer(PortableActionPayload.of(device, Action.SHELF));
    }

    /**
     * What an app's button does when it is touched, or null when it does nothing now: an app that is asked for first
     * says what it may use, where it goes, or that there is no room for it, as its system does.
     */
    @Nullable
    static MobileTap tap(final MobileFrame f, final Item item) {
        final MobileSession session = f.session();
        if (item.does() == Does.OPEN) {
            return item.app() == null ? MobileTap.open(OpenApp.own(item.id())) : MobileTap.open(item.app());
        }
        if (session == null || item.does() == Does.NEWER) {
            return null;
        }
        if (item.does() == Does.COMING) {
            return cancel(session.device(), item);
        }
        return !f.mirror() ? null : MobileTap.run(() -> {
            final StoreState at = session.store();
            final Sheet sheet = before(f, item);
            if (sheet == Sheet.NONE) {
                send(session.device(), item, false);
                return;
            }
            at.open(item.id());
            at.sheet(sheet);
        });
    }

    /** Gives {@code item} up while it is on its way to the device {@code device}. */
    static MobileTap cancel(final UUID device, final Item item) {
        return MobileTap.run(() -> PacketDistributor.sendToServer(PortableActionPayload.named(device,
                Action.INSTALL_CANCEL, item.id())));
    }

    /** Takes {@code item} off the device. */
    static MobileTap uninstall(final UUID device, final Item item) {
        return MobileTap.run(() -> {
            PacketDistributor.sendToServer(PortableActionPayload.named(device, Action.UNINSTALL, item.id()));
            ask(device);
        });
    }

    /** What was asked is answered yes: {@code item} is on its way, onto the memory card when {@code card}. */
    static void send(final UUID device, final Item item, final boolean card) {
        PacketDistributor.sendToServer(item.byPlayer()
                ? PortableActionPayload.named(device, Action.OWN_INSTALL, item.id())
                : PortableActionPayload.texted(device, Action.INSTALL, item.id(),
                        card ? PortableActionPayload.CARD : "", 0L));
    }

    /** How many megabytes more {@code item} needs than there is room for on {@code f}'s device; 0 when it fits. */
    static long missing(final MobileFrame f, final Item item) {
        if (item.installed()) {
            return 0L;
        }
        final PortableModel model = f.model();
        final long needed = item.app() == null
                ? PortableStorage.pictureWeight(model, (long) item.kilobytes() * KILOBYTE)
                : PortableStoreKept.weightOf(model, item.app());
        final long free = PortableStorage.capacity(model) - f.room().all();
        return needed <= free ? 0L : Math.max(1L, megabytes(model, needed - Math.max(0L, free)));
    }

    /** What {@code weight} of the room of a device of {@code model} is, in megabytes, never less than what is there. */
    static long megabytes(final PortableModel model, final long weight) {
        final long all = weight * EraStorage.mbPerItem(model.era());
        return (all + THOUSANDTHS - 1) / THOUSANDTHS;
    }

    /* What a system asks before {@code item} is on its way. */
    private static Sheet before(final MobileFrame f, final Item item) {
        if (missing(f, item) > 0L) {
            return Sheet.NO_ROOM;
        }
        if (item.does() != Does.GET) {
            return Sheet.NONE;
        }
        final MobileSystem system = f.model().system();
        if (system.family() == MobileFamily.FRAMES_POCKET) {
            return f.model().cardMb() > 0 ? Sheet.WHERE : Sheet.NONE;
        }
        final boolean asks = system == MobileSystem.DROIDIX_2014 || system == MobileSystem.DROIDIX_2019;
        return asks && !item.needs().isEmpty() ? Sheet.ASKS : Sheet.NONE;
    }

    private static int rank(final Item item) {
        return switch (item.does()) {
            case COMING -> 0;
            case GET -> item.suits() ? 1 : 2;
            case UPDATE -> 3;
            case OPEN -> 4;
            case NEWER -> 5;
        };
    }

    @Nullable
    private static PortableShelfPayload shelf(final MobileFrame f) {
        return f.session() == null ? null : OwnAppViews.shelf(f.session().device());
    }

    private static Item own(final MobileApp app, final StoreListing listing, @Nullable final PortableShelfPayload shelf,
                            final MobileFrame f) {
        final MobileSystem system = f.model().system();
        final boolean installed = f.installed().contains(app);
        final PortableShelfPayload.Own said = shelf == null ? null : shelf.of(app);
        final String version = said == null ? "" : said.version();
        final StoreListing.Release newest = listing.newest(f.day());
        final AppDownloads.Coming coming = coming(f, app.serializedName());
        final boolean outdated = installed && said != null && listing.outdated(version, f.day());
        final Does does = coming != null ? Does.COMING : !app.runsOn(f.model()) ? Does.NEWER
                : !installed ? Does.GET : outdated ? Does.UPDATE : Does.OPEN;
        return new Item(app.serializedName(), app, MobileArt.glyph(app), MobileParts.name(app, system),
                MobileParts.label(app, system), "", listing.kind(), listing.kilobytes(), newest.version(),
                outdated ? listing.installed(version).version() : "", listing.needs(),
                MobileTexts.say(listing.about()), newest.news() == null ? "" : MobileTexts.say(newest.news()),
                said == null ? 0 : said.phones(), does, installed, said != null && said.suits(), coming);
    }

    private static Item player(final AppCard card, final MobileFrame f) {
        String on = null;
        for (final PortableViewPayload.Own own : f.owned()) {
            if (own.card().id().equals(card.id())) {
                on = own.card().version();
            }
        }
        final AppDownloads.Coming coming = coming(f, card.id());
        // Only a version newer than the device's updates it: an older one put back on the store leaves it as it is.
        final boolean outdated = on != null && !EngineVersions.atLeast(on, card.version());
        final Does does = coming != null ? Does.COMING : on == null ? Does.GET : outdated ? Does.UPDATE : Does.OPEN;
        return new Item(card.id(), null, OwnIcons.glyph(card.id()), card.title(), card.title(), card.maker(),
                card.game() ? StoreKind.GAMES : StoreKind.TOOLS, Math.max(1, card.chars() / KILOBYTE), card.version(),
                outdated ? on : "", List.of(), card.about(), "", card.installs(), does, on != null, false, coming);
    }

    @Nullable
    private static AppDownloads.Coming coming(final MobileFrame f, final String id) {
        return f.session() == null ? null : OwnAppViews.coming(f.session().device(), id);
    }

    /** What an app's button does. */
    enum Does {
        GET, UPDATE, OPEN,
        /** It is on its way: it is given up. */
        COMING,
        /** Nothing: it is for a newer device. */
        NEWER
    }

    /**
     * An app the store lists.
     *
     * @param id        what it goes by: the serialized name of a system's own, the package's name of a player's
     * @param app       which of the systems' own it is, or null for a player's
     * @param glyph     its icon's glyph
     * @param name      its name
     * @param label     its shorter name, as it stands under its icon
     * @param maker     the player who made it, or empty for the systems' own
     * @param kind      its kind
     * @param kilobytes how large it is
     * @param version   the version out now
     * @param older     the version on the device when a newer one is out, else empty
     * @param needs     what it needs of the device
     * @param about     what it does, in its maker's words for a player's
     * @param news      what is new in the version out now, or empty
     * @param phones    how many portables have it
     * @param does      what its button does
     * @param installed whether it is on the device
     * @param suits     whether the network has what it is for
     * @param coming    how it is coming, or null when it is not on its way
     */
    record Item(String id, @Nullable MobileApp app, String glyph, String name, String label, String maker,
                StoreKind kind, int kilobytes, String version, String older, List<StoreNeed> needs, String about,
                String news, int phones, Does does, boolean installed, boolean suits,
                @Nullable AppDownloads.Coming coming) {

        boolean byPlayer() {
            return app == null;
        }

        /** Whether it can be taken off the device. */
        boolean removable() {
            return installed && (app == null || !app.fromTheFactory());
        }

        /** How much of it has come, from 0 to 1; 0 while it is not on its way. */
        float share() {
            return coming == null ? 0.0F : coming.share();
        }
    }
}
