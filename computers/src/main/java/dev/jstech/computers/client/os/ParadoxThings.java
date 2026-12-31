/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.format.UnitFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/** What a drawing's things are called, drawn as and counted in, by the ids it keeps them by. */
final class ParadoxThings {

    /** The side of a thing's picture on a drawing. */
    static final float SIDE = 32.0F / 3.0F;
    private static final double BUCKET = 1_000.0;
    private static final Map<String, StorageKey> KEYS = new HashMap<>();
    private static final Map<String, ItemStack> STACKS = new HashMap<>();

    private ParadoxThings() {
    }

    /** What the id names, or null for a word of the player's or a thing no longer in the game. */
    @Nullable
    static StorageKey key(final String thing) {
        return thing.isEmpty() || thing.startsWith(PlanShapes.WORD) ? null
                : KEYS.computeIfAbsent(thing, StorageKey::byId);
    }

    static String name(final String thing) {
        final StorageKey key = key(thing);
        return key == null ? thing.substring(thing.indexOf('|') + 1) : key.displayName().getString();
    }

    /** The id of the mod a thing is of, the game's own for one that names none. */
    static String mod(final String thing) {
        final String id = thing.substring(thing.indexOf('|') + 1);
        final int colon = id.indexOf(':');
        return colon < 0 ? ResourceLocation.DEFAULT_NAMESPACE : id.substring(0, colon);
    }

    /** The item of that id, or nothing. */
    static ItemStack stack(final String item) {
        return STACKS.computeIfAbsent(item, id -> {
            final ResourceLocation at = ResourceLocation.tryParse(id);
            return at == null ? ItemStack.EMPTY : BuiltInRegistries.ITEM.getOptional(at).filter(one -> one != Items.AIR)
                    .map(ItemStack::new).orElse(ItemStack.EMPTY);
        });
    }

    static String itemName(final String item) {
        final ItemStack stack = stack(item);
        return stack.isEmpty() ? item : stack.getHoverName().getString();
    }

    /** The item a thing is, or nothing for what is poured. */
    static ItemStack item(final String thing) {
        final StorageKey key = key(thing);
        return key == null || !key.isItem() ? ItemStack.EMPTY : key.prototype();
    }

    static String idOf(final ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** Whether it is poured rather than counted. */
    static boolean pours(final String thing) {
        final StorageKey key = key(thing);
        return key != null && !key.isItem();
    }

    /** So much of a thing, as a drawing writes it: whole things as a number, what is poured in buckets. */
    static String amount(final String thing, final double amount) {
        return pours(thing) ? number(amount / BUCKET) + " B" : number(amount);
    }

    /** A number with one place after the point where it has one, two under one. */
    static String number(final double number) {
        if (number >= 100_000.0) {
            return UnitFormatter.forCurrentLocale().compact(Math.round(number));
        }
        final String out = String.format(Locale.ROOT, number > 0.0 && number < 1.0 ? "%,.2f" : "%,.1f", number);
        return out.contains(".") ? out.replaceAll("0+$", "").replaceAll("\\.$", "") : out;
    }

    /** So many watts, in the unit they read best in. */
    static String watts(final double watts) {
        return watts >= 1_000_000.0 ? number(watts / 1_000_000.0) + " MW" : watts >= 1_000.0
                ? number(watts / 1_000.0) + " kW" : number(watts) + " W";
    }

    /** The number somebody typed, whatever they put between its thousands, or -1 for none. */
    static double typed(final String words) {
        try {
            return Double.parseDouble(words.replace(",", "").replace(" ", "").strip());
        } catch (final NumberFormatException none) {
            return -1.0;
        }
    }
}
