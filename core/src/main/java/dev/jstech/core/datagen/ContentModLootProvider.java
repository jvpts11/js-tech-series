/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.ModContent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.ApiStatus;

/**
 * Writes the loot tables of the blocks a mod declared to exist only beside another mod, each read only with that mod
 * installed: in a game without it the block is not there, and a table naming it would not read.
 */
@ApiStatus.Experimental
public final class ContentModLootProvider implements DataProvider {

    private final PackOutput.PathProvider tables;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private final ModContent content;

    public ContentModLootProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries,
                                  final ModContent content) {
        this.tables = output.createRegistryElementsPathProvider(Registries.LOOT_TABLE);
        this.registries = registries;
        this.content = content;
    }

    /** Whether {@code content} declared any block beside another mod, which only then is there anything to write. */
    public static boolean declares(final ModContent content) {
        return content.declaredBlocks().stream().anyMatch(block -> block.withMod().isPresent());
    }

    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        return registries.thenCompose(lookup -> {
            final Map<ResourceKey<LootTable>, String> mods = new HashMap<>();
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                block.withMod().ifPresent(mod -> mods.put(block.get().getLootTable(), mod));
            }
            final RegistryOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
            final List<CompletableFuture<?>> written = new ArrayList<>();
            new ContentLootProvider.BlockLoot(lookup, content, true).generate((key, builder) -> {
                // Its own sequence of chances, as every table the game's own writer makes has.
                final LootTable table = builder.setParamSet(LootContextParamSets.BLOCK)
                        .setRandomSequence(key.location()).build();
                final JsonObject read = new JsonObject();
                read.add(ConditionalOps.DEFAULT_CONDITIONS_KEY, ICondition.LIST_CODEC
                        .encodeStart(ops, List.of(new ModLoadedCondition(mods.get(key)))).getOrThrow());
                LootTable.DIRECT_CODEC.encodeStart(ops, table).getOrThrow().getAsJsonObject().entrySet()
                        .forEach(entry -> read.add(entry.getKey(), entry.getValue()));
                written.add(DataProvider.saveStable(output, read, tables.json(key.location())));
            });
            return CompletableFuture.allOf(written.toArray(CompletableFuture[]::new));
        });
    }

    @Override
    public String getName() {
        return content.modid() + ":loot_tables_beside_other_mods";
    }
}
