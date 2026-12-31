/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.client.os.ContinuityHandoff;
import dev.jstech.computers.client.portable.OwnAppViews;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.portable.PortableBrowser;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.core.network.payload.ClientPayloads;
import dev.jstech.core.network.payload.IPayloadGate;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The payloads of the portable devices: what a device keeps, told to the game of the player carrying it, what each of
 * its apps shows, and what that player did on it, from a device held in their hand and nowhere else.
 */
public final class PortablePayloads {

    private PortablePayloads() {
    }

    public static void register(final PayloadRegistrar registrar) {
        registrar.playToClient(PortableViewPayload.TYPE, PortableViewPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableViews.take(payload)));
        registrar.playToClient(PortableSettingsPayload.TYPE, PortableSettingsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableViews.take(payload)));
        registrar.playToClient(PortableWeatherPayload.TYPE, PortableWeatherPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableNetworkPayload.TYPE, PortableNetworkPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableGalleryPayload.TYPE, PortableGalleryPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableMapPayload.TYPE, PortableMapPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableProspectPayload.TYPE, PortableProspectPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableWalletPayload.TYPE, PortableWalletPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableWifiPayload.TYPE, PortableWifiPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableNotesPayload.TYPE, PortableNotesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableMusicPayload.TYPE, PortableMusicPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableTunerPayload.TYPE, PortableTunerPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PortableApps.take(payload)));
        registrar.playToClient(PortableAppPayload.TYPE, PortableAppPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> OwnAppViews.take(payload)));
        registrar.playToClient(PortableShelfPayload.TYPE, PortableShelfPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> OwnAppViews.take(payload)));
        registrar.playToClient(PortableDownloadsPayload.TYPE, PortableDownloadsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> OwnAppViews.take(payload)));
        registrar.playToClient(PortableAppPicturePayload.TYPE, PortableAppPicturePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> OwnAppViews.take(payload)));
        registrar.playToClient(PortableFilesPayload.TYPE, PortableFilesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> OwnAppViews.take(payload)));
        registrar.playToClient(ContinuityPayload.TYPE, ContinuityPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ContinuityHandoff.accept(payload)));
        // Only from a device in one of the sender's hands: nobody works a device they are not holding.
        final IPayloadGate<PortableActionPayload> holding = (player, payload) ->
                !Portables.held(player, payload.device()).isEmpty();
        ClientPayloads.accept(registrar, PortableActionPayload.TYPE, PortableActionPayload.STREAM_CODEC, holding,
                Portables::act);
        final IPayloadGate<PortableBrowsePayload> browsing = (player, payload) ->
                !Portables.held(player, payload.device()).isEmpty();
        ClientPayloads.accept(registrar, PortableBrowsePayload.TYPE, PortableBrowsePayload.STREAM_CODEC, browsing,
                PortableBrowser::visit);
        final IPayloadGate<PortableTouchPayload> touching = (player, payload) ->
                !Portables.held(player, payload.device()).isEmpty();
        ClientPayloads.accept(registrar, PortableTouchPayload.TYPE, PortableTouchPayload.STREAM_CODEC, touching,
                AppRuns::touch);
    }
}
