/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.CraftCatalogPayload;
import dev.jstech.computers.operation.payload.RequestCraftPlannerPayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the network of the computer on screen can craft, as its craft catalogue last said: what a recipe viewer marks
 * in a recipe's cells while the player points at its transfer button, as AE2's terminals mark what their network
 * crafts. Kept for the last computer asked about; asked again at most once a second while a viewer wants it.
 */
@PaletteHolder
public final class NetworkCraftables {

    /* The mark over a cell whose thing the network crafts: green, see-through so the thing still shows. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/network_craftables",
            new Colours(0x8040D040));
    private static final long ASK_MS = 1_000L;
    private static Set<StorageKey> craftable = Set.of();
    @Nullable
    private static IHostAddress askedOf;
    private static long askedAt = Long.MIN_VALUE / 2;

    private NetworkCraftables() {
    }

    /** The network's craft catalogue, as the server sent it: everything in it the network can craft. */
    public static void accept(final List<CraftCatalogPayload.Entry> entries) {
        final Set<StorageKey> made = new HashSet<>();
        for (final CraftCatalogPayload.Entry entry : entries) {
            made.add(entry.result());
        }
        craftable = Set.copyOf(made);
    }

    /** Whether the network can craft {@code key}, as far as its last catalogue said. */
    public static boolean crafts(final StorageKey key) {
        return craftable.contains(key);
    }

    /** Forgets what was said and who was asked, for a world being left: another may have a computer at that place. */
    public static void clear() {
        craftable = Set.of();
        askedOf = null;
        askedAt = Long.MIN_VALUE / 2;
    }

    /**
     * Asks the computer at {@code host}, seen through {@code monitor}, for its network's catalogue, unless it was asked
     * less than a second ago; a computer other than the last one asked about is asked at once, and what the last one
     * said is let go of.
     */
    public static void askFor(final IHostAddress host, final IHostAddress monitor) {
        final long now = Util.getMillis();
        if (!host.equals(askedOf)) {
            craftable = Set.of();
            askedOf = host;
        } else if (now - askedAt < ASK_MS) {
            return;
        }
        askedAt = now;
        PacketDistributor.sendToServer(RequestCraftPlannerPayload.catalogue(host, monitor));
    }

    /** The colour a recipe viewer marks a cell the network crafts with. */
    public static int mark() {
        return PALETTE.get().mark();
    }

    /** The mark's colour, as the palette above names it. */
    private record Colours(int mark) {
    }
}
