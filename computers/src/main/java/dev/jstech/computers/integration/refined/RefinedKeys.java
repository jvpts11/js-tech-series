/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.refined;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;
import dev.jstech.computers.storage.StorageKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * What our network keeps and what Refined Storage keeps, one in the other's words: an item as an item, a fluid as a
 * fluid, and a chemical of Mekanism as the chemical Refined Storage's Mekanism integration adds. A chemical is named by
 * its id on both sides, so it crosses with that addon installed, read and written as Refined Storage saves it, and is
 * left out without it. What has no kind on the other side does not cross.
 */
final class RefinedKeys {

    /* The kind of resource the Mekanism integration gives Refined Storage, the fields naming it and its chemical. */
    private static final ResourceLocation CHEMICAL_TYPE = ResourceLocation.fromNamespaceAndPath(
            "refinedstorage_mekanism_integration", "chemical");
    private static final String TYPE_FIELD = "type";
    private static final String CHEMICAL_FIELD = "chemical";

    private RefinedKeys() {
    }

    /** {@code key} as Refined Storage keeps it; null when it has no kind for it. */
    static @Nullable ResourceKey refined(final StorageKey key, final HolderLookup.Provider registries) {
        if (key.isItem()) {
            return ItemResource.ofItemStack(key.stack(1));
        }
        if (key.isFluid()) {
            final FluidStack fluid = key.fluidStack(1);
            return new FluidResource(fluid.getFluid(), fluid.getComponentsPatch());
        }
        // A gas J's Core links to Mekanism's, hydrogen or oxygen, is kept as that gas and crosses as the chemical it is
        // there; one kept in another state than the chemical stands for, a plasma, has nothing to cross as.
        final ResourceLocation chemical = key.chemicalId();
        if (chemical == null || !StorageKey.chemical(chemical).equals(key)) {
            return null;
        }
        final JsonObject written = new JsonObject();
        written.addProperty(TYPE_FIELD, CHEMICAL_TYPE.toString());
        written.addProperty(CHEMICAL_FIELD, chemical.toString());
        return ResourceCodecs.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), written).result()
                .orElse(null);
    }

    /** {@code key} as our network keeps it; null when it has no kind for it. */
    static @Nullable StorageKey ours(final ResourceKey key, final HolderLookup.Provider registries) {
        if (key instanceof ItemResource item) {
            return StorageKey.of(item.toItemStack());
        }
        if (key instanceof FluidResource fluid) {
            final FluidStack stack = new FluidStack(fluid.fluid(), 1);
            stack.applyComponents(fluid.components());
            return StorageKey.of(stack);
        }
        if (!(key instanceof PlatformResourceKey platform)) {
            return null;
        }
        final JsonElement written = ResourceCodecs.CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE,
                registries), platform).result().orElse(null);
        if (written instanceof JsonObject fields && fields.has(CHEMICAL_FIELD) && fields.has(TYPE_FIELD)
                && CHEMICAL_TYPE.toString().equals(fields.get(TYPE_FIELD).getAsString())) {
            final ResourceLocation chemical = ResourceLocation.tryParse(fields.get(CHEMICAL_FIELD).getAsString());
            return chemical == null ? null : StorageKey.chemical(chemical);
        }
        return null;
    }
}
