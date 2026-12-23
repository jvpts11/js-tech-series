/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A trained model on its way into silicon (computers/docs/design/ai.md): the Tallas die's mask set carries the model
 * its weights were written from, and so does everything made of it, the wafer after each of its machines, the chips it
 * is cut into and the Tallas HX1 one of them goes on.
 */
public final class CastModels {

    /* The Tallas die among the dies: the Exa's processor die named so. */
    private static final String HX1_DIE = "hx1";

    private CastModels() {
    }

    /** The Tallas die, whose mask set is written from a model. */
    public static Optional<ChainChips.Die> die() {
        return ChainChips.PROCESSORS.stream().filter(die -> die.era().isAtLeast(HardwareEra.EXA)
                && die.path().equals(HX1_DIE)).findFirst();
    }

    /** Whether {@code mask} is the Tallas die's, which is written only from a model. */
    public static boolean isMask(final Item mask) {
        return die().filter(die -> die.mask().get() == mask).isPresent();
    }

    /**
     * {@code made} as a recipe leaves it that took {@code taken}: the Tallas things among them carrying the model of
     * the first of {@code taken} that carries one; the same list when there is none to carry.
     */
    public static List<ItemStack> carried(final List<ItemStack> taken, final List<ItemStack> made) {
        final String model = taken.stream().map(stack -> stack.get(ComputingComponents.CAST_MODEL.get()))
                .filter(cast -> cast != null && !cast.isEmpty()).findFirst().orElse("");
        if (model.isEmpty()) {
            return made;
        }
        final List<ItemStack> out = new ArrayList<>();
        for (final ItemStack each : made) {
            final ItemStack copy = each.copy();
            if (carries(each.getItem())) {
                copy.set(ComputingComponents.CAST_MODEL.get(), model);
            }
            out.add(copy);
        }
        return out;
    }

    /* Whether {@code item} is made of the Tallas die: its wafer at any step, its chip, or the card. */
    private static boolean carries(final Item item) {
        if (item == ExaGraphics.TALLAS_HX1.get()) {
            return true;
        }
        final Optional<Item> chip = die().map(die -> die.chip().get());
        return chip.isPresent() && (item == chip.get() || ChipWafers.stageOf(item)
                .filter(stage -> stage.wafers().made().get() == chip.get()).isPresent());
    }
}
