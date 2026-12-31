/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests;

import dev.jstech.core.unify.RemovedCopies;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * An item the test mod registers as any other mod would and a modpack takes out of the game: its id is put on the list
 * of copies to take out before anything is registered, so it is never made.
 */
public final class TestRemovedCopy {

    /** The item's id, and the item it leads to. */
    public static final String ID = JsTests.MODID + ":removed_copy";
    public static final String STANDS = "minecraft:iron_nugget";
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(JsTests.MODID);
    /** What the mod holds it by, which nothing is ever bound to. */
    public static final DeferredItem<Item> COPY = ITEMS.registerSimpleItem("removed_copy");

    private TestRemovedCopy() {
    }

    static void register(final IEventBus modBus) {
        try {
            RemovedCopies.write(Map.of(ID, STANDS));
        } catch (final IOException unwritable) {
            throw new UncheckedIOException(unwritable);
        }
        ITEMS.register(modBus);
    }
}
