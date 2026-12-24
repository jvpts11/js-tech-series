/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.ae2;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.storage.StorageKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What our network keeps and what AE2 keeps, one in the other's words: an item as an item, a fluid as a fluid, and a
 * chemical of Mekanism as the chemical Applied Mekanistics adds to AE2. A chemical is named by its id on both sides,
 * so it crosses with that addon installed, read and written as AE2 saves it, and is left out without it. What has no
 * kind on the other side does not cross.
 */
final class Ae2Keys {

    /* The kind of key Applied Mekanistics gives AE2 for Mekanism's chemicals, and the field naming the chemical. */
    private static final ResourceLocation CHEMICAL_TYPE = ResourceLocation.fromNamespaceAndPath("appmek", "chemical");
    private static final String CHEMICAL_FIELD = "id";

    private Ae2Keys() {
    }

    /** {@code key} as AE2 keeps it; null when AE2 has no kind for it. */
    static @Nullable AEKey ae2(final StorageKey key, final HolderLookup.Provider registries) {
        if (key.isItem()) {
            return AEItemKey.of(key.stack(1));
        }
        if (key.isFluid()) {
            return AEFluidKey.of(key.fluidStack(1));
        }
        // A gas J's Core links to Mekanism's, hydrogen or oxygen, is kept as that gas and crosses as the chemical it is
        // there; one kept in another state than the chemical stands for, a plasma, has nothing to cross as.
        final ResourceLocation chemical = key.chemicalId();
        if (chemical == null || !StorageKey.chemical(chemical).equals(key)) {
            return null;
        }
        final JsonObject written = new JsonObject();
        written.addProperty(AEKey.TYPE_FIELD, CHEMICAL_TYPE.toString());
        written.addProperty(CHEMICAL_FIELD, chemical.toString());
        return AEKey.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), written).result().orElse(null);
    }

    /** {@code key} as our network keeps it; null when it has no kind for it. */
    static @Nullable StorageKey ours(final AEKey key) {
        if (key instanceof AEItemKey item) {
            return StorageKey.of(item.toStack());
        }
        if (key instanceof AEFluidKey fluid) {
            return StorageKey.of(fluid.toStack(1));
        }
        return CHEMICAL_TYPE.equals(key.getType().getId()) ? StorageKey.chemical(key.getId()) : null;
    }
}
