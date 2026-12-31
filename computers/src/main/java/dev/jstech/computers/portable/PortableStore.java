/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.machine.MirrorService;
import dev.jstech.computers.operation.payload.portable.PortableDownloadsPayload;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.app.AppInstalls;
import dev.jstech.computers.portable.store.AppDownloads;
import dev.jstech.computers.portable.store.StoreListing;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * How an app gets from a network's Mirror onto a portable (computers/docs/design/wireless.md): it is asked for on its
 * page in the store, comes over the Wi-Fi at the speed of the access point, one after another, and is installed once
 * it is whole. Out of reach, or with the Mirror off, what has come of it waits; back in reach, the rest comes.
 */
@TextHolder
public final class PortableStore {

    static final TextKey INSTALLED = TextKey.of("jsc.store.installed", "%s is installed");
    static final TextKey UPDATED = TextKey.of("jsc.store.updated", "%s is updated to %s");
    static final TextKey NO_ROOM = TextKey.of("jsc.store.no_room", "No room on the device for %s");
    static final TextKey NO_MIRROR = TextKey.of("jsc.store.no_mirror", "The Mirror is out of reach");

    /** How often what is on its way comes a step on, in ticks. */
    public static final int STEP_EVERY = 5;
    /*
     * How many kilobytes a step brings for each item a tick the link carries: a quarter of a megabyte a second on the
     * Legacy's Wi-Fi, a megabyte on the Transition's, so an app of its day takes the seconds it took.
     */
    private static final int KILOBYTES_A_STEP = 16;
    private static final int KILOBYTE = 1_024;

    private PortableStore() {
    }

    /** Asks for the systems' own app {@code app}, or its newer version, on the memory card when {@code card}. */
    static void ask(final ServerPlayer player, final ServerLevel level, final UUID device, final PortableState state,
                    final MobileApp app, final boolean card) {
        final StoreListing listing = StoreListing.of(app);
        if (listing == null || !app.inStore() || !app.runsOn(state.model())) {
            return;
        }
        final boolean here = state.installed().contains(app);
        if (here && !listing.outdated(state.store().version(app), day(level))) {
            return;
        }
        if (!here && weightWanted(state, PortableStoreKept.weightOf(state.model(), app)) > state.free()) {
            AppInstalls.shelf(player, level, device, state, NO_ROOM.with(name(state, app)));
            return;
        }
        final String id = app.serializedName();
        PortableDevices.get(level.getServer()).store(device, kept -> {
            if (!kept.downloads().ask(id, listing.kilobytes())) {
                return false;
            }
            if (!here) {
                kept.onCard(id, card && state.model().cardMb() > 0);
            }
            return true;
        });
        tell(player, level, device, state);
    }

    /** Asks for the app made by a player whose card is {@code card}: one as small as a step brings comes at once. */
    public static void askOwn(final ServerPlayer player, final ServerLevel level, final UUID device,
                              final PortableState state, final AppCard card) {
        final int kilobytes = Math.max(1, card.chars() / KILOBYTE);
        if (state.store().downloads().isEmpty() && kilobytes <= step(standard(level, device))) {
            AppInstalls.fromStore(player, level, device, state, card.id());
            return;
        }
        PortableDevices.get(level.getServer()).store(device, kept -> kept.downloads().ask(card.id(), kilobytes));
        tell(player, level, device, state);
    }

    /** Gives the app {@code id} up while it is on its way. */
    static void cancel(final ServerPlayer player, final ServerLevel level, final UUID device,
                       final PortableState state, final String id) {
        PortableDevices.get(level.getServer()).store(device, kept -> {
            final MobileApp app = MobileApp.byName(id);
            if (app == null || !state.installed().contains(app)) {
                kept.onCard(id, false);
            }
            return kept.downloads().cancel(id);
        });
        tell(player, level, device, state);
    }

    /** Brings what is on its way to the device a step on, once every {@link #STEP_EVERY} ticks. */
    public static void step(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state) {
        if (state.store().downloads().isEmpty()) {
            return;
        }
        final int brought = served(level, device) ? step(standard(level, device)) : 0;
        if (brought > 0) {
            final PortableDevices devices = PortableDevices.get(level.getServer());
            devices.store(device, kept -> {
                kept.downloads().bring(brought).forEach(id -> whole(player, level, device, state, id));
                return true;
            });
        }
        tell(player, level, device, state);
    }

    /** Tells {@code player}'s game what is on its way to the device, and whether it is coming now. */
    static void tell(final ServerPlayer player, final ServerLevel level, final UUID device,
                     final PortableState state) {
        PacketDistributor.sendToPlayer(player, new PortableDownloadsPayload(device,
                state.store().downloads().all(), served(level, device)));
    }

    /** The day of the world the stores go by. */
    public static long day(final ServerLevel level) {
        return PortableClock.day(level.getDayTime());
    }

    /* An app is here whole: it is installed, and the store says so. */
    private static void whole(final ServerPlayer player, final ServerLevel level, final UUID device,
                              final PortableState state, final String id) {
        final MobileApp app = MobileApp.byName(id);
        final StoreListing listing = app == null ? null : StoreListing.of(app);
        if (listing == null) {
            AppInstalls.fromStore(player, level, device, state, id);
            return;
        }
        final boolean here = state.installed().contains(app);
        final String version = listing.newest(day(level)).version();
        final Text said;
        if (!here && PortableStoreKept.weightOf(state.model(), app) > state.free()) {
            // Something filled the room while it was on its way.
            said = NO_ROOM.with(name(state, app));
        } else {
            PortableDevices.get(level.getServer()).installFromStore(device, app, version);
            said = here ? UPDATED.with(name(state, app), version) : INSTALLED.with(name(state, app));
        }
        AppInstalls.shelf(player, level, device, state, said);
    }

    /* The room an app of {@code weight} needs with what is on its way before it, which takes its own. */
    private static long weightWanted(final PortableState state, final long weight) {
        long wanted = weight;
        for (final AppDownloads.Coming coming : state.store().downloads().all()) {
            final MobileApp app = MobileApp.byName(coming.id());
            if (app != null && !state.installed().contains(app)) {
                wanted += PortableStoreKept.weightOf(state.model(), app);
            }
        }
        return wanted;
    }

    private static boolean served(final ServerLevel level, final UUID device) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        return joined != null && MirrorService.servingOn(level, joined.network());
    }

    /* The Wi-Fi the device is on, at the speed of its older end; null while it is on none. */
    @Nullable
    private static WirelessStandard standard(final ServerLevel level, final UUID device) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        return joined == null ? null : joined.link().speed();
    }

    private static int step(@Nullable final WirelessStandard standard) {
        return standard == null ? 0 : standard.itemsPerTick() * KILOBYTES_A_STEP;
    }

    private static Text name(final PortableState state, final MobileApp app) {
        return app.word(state.model().system().family()).text();
    }
}
