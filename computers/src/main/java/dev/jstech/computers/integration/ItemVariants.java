/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipItem;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The items of the mod that come in several versions, each of which a recipe viewer lists apart, and what tells one
 * from another: a chip's class, what an installer installs and which of its disks it is, the system already on a disk.
 */
public final class ItemVariants {

    private ItemVariants() {
    }

    /** Every such item. */
    public static List<Variants> all() {
        final List<Variants> out = new ArrayList<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            final Variants variants = of(item);
            if (variants != null) {
                out.add(variants);
            }
        }
        return out;
    }

    /** What tells the versions of {@code item} apart, or null for an item that comes in one. */
    public static @Nullable Variants of(final Item item) {
        if (item instanceof ChipItem) {
            return new Variants(item, ItemVariants::chip, ItemVariants::chip);
        }
        if (item instanceof MediaItem) {
            return new Variants(item, ItemVariants::installerDisk, ItemVariants::installer);
        }
        return HardwareRegistry.disk(item) == null ? null : new Variants(item, ItemVariants::system, stack -> null);
    }

    private static @Nullable String chip(final ItemStack stack) {
        final int grade = ChipClasses.of(stack);
        return grade == 0 ? null : ChipClasses.letter(grade);
    }

    private static @Nullable String installer(final ItemStack stack) {
        final ResourceLocation payload = MediaItem.payload(stack);
        return payload == null ? null : payload.toString();
    }

    private static @Nullable String installerDisk(final ItemStack stack) {
        final String installer = installer(stack);
        return installer == null ? null : installer + " " + MediaItem.part(stack);
    }

    private static @Nullable String system(final ItemStack stack) {
        final ResourceLocation system = OsDisks.systemOn(stack);
        return system == null ? null : system.toString();
    }

    /**
     * One of them. Each function gives what tells a stack from another, null for the plain one.
     *
     * @param item     the item
     * @param listed   what a viewer's list shows apart
     * @param lookedUp what a recipe looked up is another's for: each disk of an installer is sold with the others, and
     *                 a disk is made the same way whatever is on it
     */
    public record Variants(Item item, Function<ItemStack, @Nullable String> listed,
                           Function<ItemStack, @Nullable String> lookedUp) {
    }
}
