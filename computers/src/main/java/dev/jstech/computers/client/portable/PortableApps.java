/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.CraftPlanPayload;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableMapPayload;
import dev.jstech.computers.operation.payload.portable.PortableMusicPayload;
import dev.jstech.computers.operation.payload.portable.PortableNetworkPayload;
import dev.jstech.computers.operation.payload.portable.PortableNotesPayload;
import dev.jstech.computers.operation.payload.portable.PortableProspectPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload;
import dev.jstech.computers.operation.payload.portable.PortableWalletPayload;
import dev.jstech.computers.operation.payload.portable.PortableWeatherPayload;
import dev.jstech.computers.operation.payload.portable.PortableWifiPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the player's game was last told for the apps of the portables its player carries: each device's network view,
 * gallery, map and prospecting, the Messenger the player has open and the plan of a craft asked for. Each app asks
 * again while it is open, so what it shows stays fresh; all of it is let go when the player leaves the world.
 */
public final class PortableApps {

    private static final Map<UUID, PortableNetworkPayload> NETWORK = new HashMap<>();
    private static final Map<UUID, PortableGalleryPayload> GALLERY = new HashMap<>();
    private static final Map<UUID, PortableMapPayload> MAP = new HashMap<>();
    private static final Map<UUID, PortableProspectPayload> PROSPECT = new HashMap<>();
    private static final Map<UUID, PortableWalletPayload> WALLET = new HashMap<>();
    private static final Map<UUID, PortableWifiPayload> WIFI = new HashMap<>();
    private static final Map<UUID, PortableWeatherPayload> WEATHER = new HashMap<>();
    private static final Map<UUID, PortableNotesPayload> NOTES = new HashMap<>();
    private static final Map<UUID, PortableNotesPayload.Fresh> FRESH = new HashMap<>();
    private static final Map<UUID, PortableMusicPayload> MUSIC = new HashMap<>();
    private static final Map<UUID, Long> MUSIC_AT = new HashMap<>();
    private static final Map<UUID, PortableTunerPayload> TUNER = new HashMap<>();
    private static final Map<UUID, Long> TUNER_AT = new HashMap<>();
    @Nullable
    private static MessengerStatePayload messenger;
    @Nullable
    private static MessengerFoundPayload messengerFound;
    @Nullable
    private static CraftPlanPayload plan;

    private PortableApps() {
    }

    /** The network app's view of a device came. */
    public static void take(final PortableNetworkPayload view) {
        NETWORK.put(view.device(), view);
    }

    /** A device's gallery came. */
    public static void take(final PortableGalleryPayload view) {
        GALLERY.put(view.device(), view);
        GalleryTextures.keep(view);
        PortableViews.session(view.device()).galleryCame(view, PacketDistributor::sendToServer);
    }

    /** What a device's Maps app marks came. */
    public static void take(final PortableMapPayload view) {
        MAP.put(view.device(), view);
    }

    /** What a device's prospecting found came. */
    public static void take(final PortableProspectPayload view) {
        PROSPECT.put(view.device(), view);
    }

    /** A device's Crypto Wallet came. */
    public static void take(final PortableWalletPayload view) {
        WALLET.put(view.device(), view);
        WalletAppView.answered(PortableViews.session(view.device()).apps(), view);
    }

    /** The Messenger came, for whichever window or app of it is open. */
    public static void take(final MessengerStatePayload view) {
        messenger = view;
    }

    /** Who and what was found on the Messenger, for a telephone that looked. */
    public static void take(final MessengerFoundPayload view) {
        messengerFound = view;
    }

    /** A craft's plan came, for whichever dialog or app asked. */
    public static void take(final CraftPlanPayload view) {
        plan = view;
    }

    @Nullable
    public static PortableNetworkPayload network(final UUID device) {
        return NETWORK.get(device);
    }

    @Nullable
    public static PortableGalleryPayload gallery(final UUID device) {
        return GALLERY.get(device);
    }

    @Nullable
    public static PortableMapPayload map(final UUID device) {
        return MAP.get(device);
    }

    @Nullable
    public static PortableProspectPayload prospect(final UUID device) {
        return PROSPECT.get(device);
    }

    @Nullable
    public static PortableWalletPayload wallet(final UUID device) {
        return WALLET.get(device);
    }

    /** The Wi-Fi networks in reach of the device, as the server last said. */
    public static void take(final PortableWifiPayload view) {
        WIFI.put(view.device(), view);
    }

    @Nullable
    public static PortableWifiPayload wifi(final UUID device) {
        return WIFI.get(device);
    }

    /** What a device's Weather app shows came. */
    public static void take(final PortableWeatherPayload view) {
        WEATHER.put(view.device(), view);
    }

    @Nullable
    public static PortableWeatherPayload weather(final UUID device) {
        return WEATHER.get(device);
    }

    /** A device's notes came. */
    public static void take(final PortableNotesPayload view) {
        NOTES.put(view.device(), view);
        if (view.fresh().asked() != 0) {
            // Kept apart: another answer may take this one's place before the app has read the number.
            FRESH.put(view.device(), view.fresh());
        }
    }

    /** The number the device last gave a new note, once; null when it gave none since. */
    @Nullable
    static PortableNotesPayload.Fresh freshNote(final UUID device) {
        return FRESH.remove(device);
    }

    /** A device's music player came. */
    public static void take(final PortableMusicPayload view) {
        MUSIC.put(view.device(), view);
        MUSIC_AT.put(view.device(), Util.getMillis());
    }

    /** A device's Soundfoundry came. */
    public static void take(final PortableTunerPayload view) {
        TUNER.put(view.device(), view);
        TUNER_AT.put(view.device(), Util.getMillis());
    }

    @Nullable
    public static PortableTunerPayload tuner(final UUID device) {
        return TUNER.get(device);
    }

    /** How far into its song the device's Soundfoundry is now, run on since the server last said, if it plays. */
    public static long tunerPosition(final UUID device) {
        final PortableTunerPayload view = TUNER.get(device);
        if (view == null) {
            return 0L;
        }
        return view.now().position() + (view.now().playing() ? Math.max(0L, Util.getMillis()
                - TUNER_AT.getOrDefault(device, Util.getMillis())) : 0L);
    }

    /** How long ago, in milliseconds, the device's music player last came. */
    public static long musicAge(final UUID device) {
        final Long at = MUSIC_AT.get(device);
        return at == null ? 0L : Math.max(0L, Util.getMillis() - at);
    }

    @Nullable
    public static PortableNotesPayload notes(final UUID device) {
        return NOTES.get(device);
    }

    @Nullable
    public static PortableMusicPayload music(final UUID device) {
        return MUSIC.get(device);
    }

    @Nullable
    public static MessengerStatePayload messenger() {
        return messenger;
    }

    @Nullable
    public static MessengerFoundPayload messengerFound() {
        return messengerFound;
    }

    @Nullable
    public static CraftPlanPayload plan() {
        return plan;
    }

    /** Forgets the plan shown, so the next one asked for is waited for. */
    public static void forgetPlan() {
        plan = null;
    }

    /** Lets everything go, as the player leaves the world. */
    public static void clear() {
        NETWORK.clear();
        GALLERY.clear();
        MAP.clear();
        PROSPECT.clear();
        WALLET.clear();
        WIFI.clear();
        WEATHER.clear();
        NOTES.clear();
        FRESH.clear();
        MUSIC.clear();
        MUSIC_AT.clear();
        TUNER.clear();
        TUNER_AT.clear();
        PhoneClipboard.clear();
        messenger = null;
        messengerFound = null;
        plan = null;
        OwnAppViews.clear();
        GalleryTextures.clear();
        CameraShots.clear();
        CameraVideos.clear();
        CameraAim.clear();
        MapsAppView.clear();
    }
}
