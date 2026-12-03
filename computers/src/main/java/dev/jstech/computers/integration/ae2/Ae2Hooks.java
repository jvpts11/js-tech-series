/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.ae2;

import appeng.api.AECapabilities;
import dev.jstech.computers.integration.IBridgeAdapter;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The side of J's Computers' work with AE2 that names AE2's classes, loaded only when AE2 is met: the ME Computational
 * Interface offered to AE2's cables as a host of a node, and its adapter made.
 */
final class Ae2Hooks {

    private Ae2Hooks() {
    }

    static void start(final IEventBus modBus) {
        modBus.addListener(RegisterCapabilitiesEvent.class, Ae2Hooks::capabilities);
    }

    static IBridgeAdapter adapter(final NetworkBridgeBlockEntity bridge) {
        return new Ae2Bridge(bridge);
    }

    /* An ME Computational Interface hosts its node for AE2's cables, through its adapter once it is made. */
    private static void capabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, IntegrationBlocks.BRIDGE_BE.get(),
                (bridge, context) -> bridge.adapter() instanceof Ae2Bridge host ? host : null);
    }
}
