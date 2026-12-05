/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.refined;

import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import dev.jstech.computers.integration.IBridgeAdapter;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The side of J's Computers' work with Refined Storage that names its classes, loaded only when it is met: the Refined
 * Computational Interface offered to its cables as a holder of a node, on the face that meets them, and its adapter
 * made.
 */
final class RefinedHooks {

    private RefinedHooks() {
    }

    static void start(final IEventBus modBus) {
        modBus.addListener(RegisterCapabilitiesEvent.class, RefinedHooks::capabilities);
    }

    static IBridgeAdapter adapter(final NetworkBridgeBlockEntity bridge) {
        return new RefinedBridge(bridge);
    }

    private static void capabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
                IntegrationBlocks.BRIDGE_BE.get(), (bridge, side) -> bridge.adapter() instanceof RefinedBridge refined
                        && (side == null || side == bridge.face()) ? refined.provider() : null);
    }
}
