/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableSettingsPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the player's game knows of the portables its player carries: what each keeps on the server and how it is set up,
 * as it was last told, and where each one's system is. Let go when the player leaves the world.
 */
public final class PortableViews {

    private static final Map<UUID, PortableViewPayload> VIEWS = new HashMap<>();
    private static final Map<UUID, MobileSetup> SETUPS = new HashMap<>();
    private static final Map<UUID, MobileSession> SESSIONS = new HashMap<>();

    private PortableViews() {
    }

    /** The server told what the device keeps. */
    public static void take(final PortableViewPayload view) {
        final PortableViewPayload before = VIEWS.put(view.device(), view);
        PortableHud.cameIn(before, view);
        PhoneSounds.cameIn(before, view);
    }

    /** The server told how the device is set up. */
    public static void take(final PortableSettingsPayload told) {
        final MobileSetup setup = MobileSetup.of(told);
        SETUPS.put(told.device(), setup);
        session(told.device()).told(setup, PacketDistributor::sendToServer);
    }

    /** What the device {@code device} keeps, as last told, or null before it was told anything. */
    @Nullable
    public static PortableViewPayload of(final UUID device) {
        return VIEWS.get(device);
    }

    /** What every device the player carried keeps, as last told. */
    static Collection<PortableViewPayload> all() {
        return VIEWS.values();
    }

    /** How the device {@code device} is set up, as last told; as it comes from its maker before that. */
    public static MobileSetup setup(@Nullable final UUID device) {
        return device == null ? MobileSetup.AS_IT_COMES : SETUPS.getOrDefault(device, MobileSetup.AS_IT_COMES);
    }

    /** Where the system of the device {@code device} is. */
    public static MobileSession session(final UUID device) {
        return SESSIONS.computeIfAbsent(device, MobileSession::new);
    }

    /** Lets everything go, as the player leaves the world. */
    public static void clear() {
        VIEWS.clear();
        SETUPS.clear();
        SESSIONS.clear();
    }
}
