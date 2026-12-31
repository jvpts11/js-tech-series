/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import dev.jstech.core.mixin.CreativeModeTabsAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.ApiStatus;

/**
 * Leaves the items another stands for ({@link Unification}) out of the creative inventory. The recipe viewers list
 * what the creative inventory lists, so they leave them out too. The server says which they are each time a player
 * joins and each time its data loads again, before the recipes go, so a viewer never lists one first.
 */
@ApiStatus.Internal
public final class HiddenCopies {

    /* The items left out, on a player's game, as its server last said. */
    private static volatile Set<Item> hidden = Set.of();

    private static final String NETWORK_VERSION = "1";

    private HiddenCopies() {
    }

    /** Hands the mod's bus and the game's what this answers, once, from the Core's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, HiddenCopies::onRegisterPayloads);
        // Last of all, so nothing another mod puts in a tab comes after.
        modBus.addListener(EventPriority.LOWEST, BuildCreativeModeTabContentsEvent.class, HiddenCopies::onBuildTab);
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, HiddenCopies::onDatapackSync);
    }

    /** Whether a player's game was told to leave {@code item} out. */
    static boolean hides(final Item item) {
        return hidden.contains(item);
    }

    private static void onRegisterPayloads(final RegisterPayloadHandlersEvent event) {
        event.registrar(NETWORK_VERSION).playToClient(HiddenCopiesPayload.TYPE, HiddenCopiesPayload.STREAM_CODEC,
                HiddenCopies::onSaid);
    }

    /* Always said, none of them too: a game that left a world that hid some has to forget them. */
    private static void onDatapackSync(final OnDatapackSyncEvent event) {
        final HiddenCopiesPayload payload = new HiddenCopiesPayload(List.copyOf(Unification.hidden()));
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }

    private static void onSaid(final HiddenCopiesPayload payload, final IPayloadContext context) {
        final Set<Item> said = Set.copyOf(payload.items());
        if (!said.equals(hidden)) {
            hidden = said;
            // The game keeps the tabs it built until the features or the permissions change, neither of which did.
            CreativeModeTabsAccessor.jscore$setCachedParameters(null);
        }
    }

    private static void onBuildTab(final BuildCreativeModeTabContentsEvent event) {
        if (hidden.isEmpty()) {
            return;
        }
        leaveOut(event, new ArrayList<>(event.getParentEntries()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        leaveOut(event, new ArrayList<>(event.getSearchEntries()), CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
    }

    private static void leaveOut(final BuildCreativeModeTabContentsEvent event, final List<ItemStack> entries,
                                 final CreativeModeTab.TabVisibility from) {
        for (final ItemStack entry : entries) {
            if (hidden.contains(entry.getItem())) {
                event.remove(entry, from);
            }
        }
    }
}
