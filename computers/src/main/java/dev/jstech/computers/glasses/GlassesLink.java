/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableKind;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableWifi;
import dev.jstech.computers.portable.Portables;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * How a pair of augmented reality glasses reaches a network (computers/docs/design/peripherals.md): through an access
 * point in reach, of a Wi-Fi its wearer's own devices know, whose settings the glasses take from them; else through a
 * smartphone its wearer carries that is on a network, as real glasses tether to one.
 *
 * @param network the network reached
 * @param via     through what, as their status line says it: the access point's name, or the telephone's
 */
@TextHolder
public record GlassesLink(NetworkUuid network, Text via) {

    static final TextKey WAP = TextKey.of("jsc.glasses.via_wap", "WAP %s");

    /** How the glasses of {@code player} reach a network now, or null when they reach none. */
    @Nullable
    static GlassesLink of(final ServerPlayer player, final ServerLevel level) {
        final Inventory inventory = player.getInventory();
        GlassesLink tethered = null;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            final ItemStack stack = inventory.getItem(slot);
            if (!(stack.getItem() instanceof PortableItem portable)) {
                continue;
            }
            final AccessPointBlockEntity point = PortableWifi.knownInReach(level, player.blockPosition(), stack);
            if (point != null && point.serving() != null) {
                return new GlassesLink(point.serving(), WAP.with(AccessPointBlockEntity.hostname(point.nodeUuid())));
            }
            final UUID id = Portables.id(stack);
            final PortableLinks.Joined joined = id == null ? null : PortableLinks.of(level, id);
            if (tethered == null && joined != null && portable.model().kind() == PortableKind.SMARTPHONE) {
                tethered = new GlassesLink(joined.network(), GameText.of(portable.getDescription()));
            }
        }
        return tethered;
    }
}
