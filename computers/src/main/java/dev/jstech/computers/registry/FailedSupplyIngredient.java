/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.registry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.PsuSpec;
import java.util.Collections;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * A power supply every unit of which has failed (computers/docs/design/power.md), never one that still gives: what a
 * recipe that breaks supplies down for their metal takes.
 *
 * @param supply the supply, as an item
 */
public record FailedSupplyIngredient(Item supply) implements ICustomIngredient {

    public static final MapCodec<FailedSupplyIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(FailedSupplyIngredient::supply))
            .apply(instance, FailedSupplyIngredient::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FailedSupplyIngredient> STREAM_CODEC =
            ByteBufCodecs.registry(Registries.ITEM).map(FailedSupplyIngredient::new, FailedSupplyIngredient::supply);

    /** The supply {@code supply} with every unit of it failed. */
    public static ItemStack failed(final Item supply) {
        final ItemStack stack = new ItemStack(supply);
        final PsuSpec spec = PsuConditions.spec(stack);
        PsuConditions.set(stack, new PsuCondition(1.0F, Collections.nCopies(spec == null ? 1 : spec.units(), 1.0F)));
        return stack;
    }

    @Override
    public boolean test(final ItemStack stack) {
        return stack.is(supply) && PsuConditions.failed(stack);
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Stream.of(failed(supply));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return ComputingIngredients.FAILED_SUPPLY.get();
    }
}
