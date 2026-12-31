/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The loaded cabinets wired to a network, whether or not any of their servers is on. A server switched off leaves the
 * network's roster with everything it served, so what still answers for it, the management controller that switches it
 * on again (computers/docs/design/programs.md), is found through the cabinet it stands in.
 *
 * <p>A cabinet says which network it is on as that changes, on the server's thread, so nothing here costs a tick.
 */
public final class NetworkCabinets {

    private static final Map<NetworkUuid, Set<AbstractServerHostBlockEntity>> WIRED = new HashMap<>();

    private NetworkCabinets() {
    }

    /** Lets every cabinet go as the server stops, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> WIRED.clear());
    }

    /** Says {@code cabinet} left {@code was} for {@code now}, either of them null for no network. */
    public static void moved(final AbstractServerHostBlockEntity cabinet, @Nullable final NetworkUuid was,
                             @Nullable final NetworkUuid now) {
        if (was != null) {
            final Set<AbstractServerHostBlockEntity> left = WIRED.get(was);
            if (left != null && left.remove(cabinet) && left.isEmpty()) {
                WIRED.remove(was);
            }
        }
        if (now != null) {
            WIRED.computeIfAbsent(now, network -> new LinkedHashSet<>()).add(cabinet);
        }
    }

    /** The cabinets wired to {@code network}, in the order they came onto it. */
    public static List<AbstractServerHostBlockEntity> on(final NetworkUuid network) {
        return List.copyOf(WIRED.getOrDefault(network, Set.of()));
    }
}
