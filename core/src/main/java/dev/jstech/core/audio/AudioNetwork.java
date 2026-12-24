/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio;

import dev.jstech.core.audio.acoustics.EarRingPayload;
import dev.jstech.core.audio.acoustics.ListenerAirPayload;
import dev.jstech.core.client.audio.AudioEngine;
import dev.jstech.core.client.audio.acoustics.AcousticsClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * What the sound system sends over the network: the sounds of a player's own screen, which only they hear, the
 * notes of a synthesised sound, which each client that hears them makes into samples, cues, whose sound each client
 * picks from its own packs, the air round a player's head, and a blast ringing their ears.
 */
public final class AudioNetwork {

    private static final String VERSION = "1";

    private AudioNetwork() {
    }

    /** Hands the mod's bus what this answers, once, from the mod's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, AudioNetwork::onRegisterPayloads);
    }

    public static void onRegisterPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToClient(ScreenSoundPayload.TYPE, ScreenSoundPayload.STREAM_CODEC, AudioNetwork::onScreenSound);
        registrar.playToClient(ToneSoundPayload.TYPE, ToneSoundPayload.STREAM_CODEC, AudioNetwork::onToneSound);
        registrar.playToClient(ChordSoundPayload.TYPE, ChordSoundPayload.STREAM_CODEC, AudioNetwork::onChordSound);
        registrar.playToClient(CueSoundPayload.TYPE, CueSoundPayload.STREAM_CODEC, AudioNetwork::onCueSound);
        registrar.playToClient(ToneStopPayload.TYPE, ToneStopPayload.STREAM_CODEC, AudioNetwork::onToneStop);
        registrar.playToClient(ListenerAirPayload.TYPE, ListenerAirPayload.STREAM_CODEC, AudioNetwork::onListenerAir);
        registrar.playToClient(EarRingPayload.TYPE, EarRingPayload.STREAM_CODEC, AudioNetwork::onEarRing);
    }

    /* Runs on a client only, as the ones below. */
    private static void onListenerAir(final ListenerAirPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AcousticsClient.told(payload));
    }

    /* Runs on a client only, as the ones below. */
    private static void onEarRing(final EarRingPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AcousticsClient.ring(payload));
    }

    /* Runs on a client only, as the ones below. */
    private static void onToneStop(final ToneStopPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AudioEngine.stopVoice(payload.voice()));
    }

    /* Runs on a client only: the payload is only ever sent to one. */
    private static void onScreenSound(final ScreenSoundPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AudioEngine.playOnScreen(payload.sound(), payload.volume(), payload.pitch()));
    }

    /* Runs on a client only, as the one above. */
    private static void onToneSound(final ToneSoundPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AudioEngine.playTones(payload));
    }

    /* Runs on a client only, as the ones above. */
    private static void onChordSound(final ChordSoundPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AudioEngine.playChord(payload));
    }

    /* Runs on a client only, as the ones above. */
    private static void onCueSound(final CueSoundPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> AudioEngine.playCue(payload));
    }
}
