/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.HttpService;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.operation.payload.portable.PortableBrowsePayload;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A portable's browser on the server (computers/docs/design/internet.md): its pages asked for through the network the
 * device joined, from an address the network's Mainframe leases it as it leases a computer one, on Wi-Fi through the
 * access point, as a phone gets one. A device on no network is told so at once.
 */
public final class PortableBrowser {

    private PortableBrowser() {
    }

    /** The page {@code payload} asks for, sent back to {@code player} for the browser that asked. */
    public static void visit(final PortableBrowsePayload payload, final ServerPlayer player, final ServerLevel level) {
        final ItemStack held = Portables.held(player, payload.device());
        if (held.isEmpty() || !(held.getItem() instanceof PortableItem item) || !Portables.isOn(held)) {
            return;
        }
        final UUID device = payload.device();
        final PortableState state = PortableDevices.get(level.getServer()).of(device, item.model());
        // Locked and asking for its secret, it opens no page.
        if (!state.installed().contains(MobileApp.BROWSER) || Portables.shut(held, state)) {
            return;
        }
        BrowsePayloads.visit(requester(level, device), level.getServer(), payload.fetch(),
                page -> PacketDistributor.sendToPlayer(player, page));
    }

    /** What the device asks the web through: its network, standing as itself at its access point; null on none. */
    @Nullable
    public static IHttpRequester requester(final ServerLevel level, final UUID device) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        final PortableState state = PortableDevices.get(level.getServer()).find(device);
        if (joined == null || state == null) {
            return null;
        }
        final PortableModel model = state.model();
        final BlockEntity point = level.getBlockEntity(joined.link().point());
        if (point == null) {
            return null;
        }
        // The device answers to a name of its own, its model's and a piece of its id, as a phone on Wi-Fi does.
        final String hostname = model.serializedName().toLowerCase(Locale.ROOT).replace('_', '-') + "-"
                + ShortId.of(device.toString()).toLowerCase(Locale.ROOT);
        final NetworkHosts.Host self = new NetworkHosts.Host(point, 0, new NodeUuid(device), "", hostname, null, null,
                0, true, null);
        return HttpService.forDevice(level, joined.network(), self);
    }
}
