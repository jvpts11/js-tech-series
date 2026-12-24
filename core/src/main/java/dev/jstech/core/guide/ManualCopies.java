/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import dev.jstech.core.registry.CoreItems;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.ApiStatus;

/**
 * Which copy of its manual a book is. Two books of one manual are two books: each opens where it was put down itself,
 * and holds the ribbons and the notes its reader left in it, so a book made in another world, or a second one on the
 * shelf, opens at its cover. The world gives a book its number the first time it is in somebody's hands or on a
 * lectern, and the book keeps it wherever it goes.
 */
@ApiStatus.Experimental
public final class ManualCopies {

    /** The number of a copy, on its stack. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> COPY =
            CoreItems.CONTENT.component("manual_copy", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    private ManualCopies() {
    }

    /** Declares the number, from the Core's constructor, while the Core's content is declared. */
    public static void declare() {
        // Loading the class declares it.
    }

    /** The number of the copy {@code book} is, once the world has given it one. */
    public static Optional<UUID> of(final ItemStack book) {
        return Optional.ofNullable(book.get(COPY.get()));
    }

    /** Gives {@code book} a number of its own, unless it has one; the server's to do. */
    public static UUID number(final ItemStack book) {
        final UUID held = book.get(COPY.get());
        if (held != null) {
            return held;
        }
        final UUID made = UUID.randomUUID();
        book.set(COPY.get(), made);
        return made;
    }
}
