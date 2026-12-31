/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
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
 * The loaded machines that lend their power to the Mainframe of a network: Subframes, and a Mainframe that works as
 * one. The network's own roster knows each by what it lends and not by where it stands, so what lists the computers of
 * a network, their addresses and how they are finds them here.
 *
 * <p>A lender says which network it is on as that changes, on the server's thread, so nothing here costs a tick.
 */
public final class NetworkLenders {

    private static final Map<NetworkUuid, Set<MainframeBlockEntity>> LENDING = new HashMap<>();

    private NetworkLenders() {
    }

    /** Lets every lender go as the server stops, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> LENDING.clear());
    }

    /** Says {@code lender} left {@code was} for {@code now}, either of them null for no network. */
    public static void moved(final MainframeBlockEntity lender, @Nullable final NetworkUuid was,
                             @Nullable final NetworkUuid now) {
        if (was != null && !was.equals(now)) {
            final Set<MainframeBlockEntity> left = LENDING.get(was);
            if (left != null && left.remove(lender) && left.isEmpty()) {
                LENDING.remove(was);
            }
        }
        if (now != null) {
            LENDING.computeIfAbsent(now, network -> new LinkedHashSet<>()).add(lender);
        }
    }

    /** The machines that lend on {@code network}, in the order they came onto it. */
    public static List<MainframeBlockEntity> on(final NetworkUuid network) {
        return List.copyOf(LENDING.getOrDefault(network, Set.of()));
    }
}
