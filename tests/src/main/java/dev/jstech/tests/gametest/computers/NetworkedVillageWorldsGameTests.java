/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.serialization.Lifecycle;
import dev.jstech.computers.villager.NetworkedVillages;
import dev.jstech.computers.villager.VillagerSettings;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Networked Village in a second world of the same run of the game: a world's registries are its own, and a
 * village laid in one must be a structure of that world's registry, or the chunks that hold it and the ones around
 * can never be saved. The second world here is a second pair of registries with the same ids as the server's.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkedVillageWorldsGameTests {

    private static final String SMALL = "empty";

    private NetworkedVillageWorldsGameTests() {
    }

    /*
     * Joining the villages of a second world leaves in its set only that world's own structures, each the very holder
     * its registry gives for the id: none of the world joined before it.
     */
    @GameTest(template = SMALL)
    public static void join_inASecondWorldNamesOnlyThatWorldsStructures(final GameTestHelper helper) {
        final RegistryAccess first = helper.getLevel().registryAccess();
        final double chance = VillagerSettings.networkedVillageChance();
        try {
            NetworkedVillages.join(first, 0.5);
            final Registry<Structure> structures = secondStructures(first);
            final RegistryAccess second = new RegistryAccess.ImmutableRegistryAccess(List.of(structures,
                    secondSets(first, structures)));
            NetworkedVillages.join(second, 0.5);
            final StructureSet joined = second.registryOrThrow(Registries.STRUCTURE_SET)
                    .getHolderOrThrow(BuiltinStructureSets.VILLAGES).value();
            int networked = 0;
            for (final StructureSet.StructureSelectionEntry entry : joined.structures()) {
                final ResourceKey<Structure> key = entry.structure().unwrapKey().orElseThrow();
                helper.assertTrue(structures.getHolderOrThrow(key) == entry.structure(), key.location()
                        + " in the second world's villages is that world's own structure");
                networked += key.location().getPath().startsWith("networked_village/") ? 1 : 0;
            }
            helper.assertTrue(networked > 0, "the second world's villages have the networked ones among them");
        } finally {
            NetworkedVillages.join(first, chance);
        }
        helper.succeed();
    }

    /* A registry of structures of its own, with every id and value the server's has. */
    private static Registry<Structure> secondStructures(final RegistryAccess first) {
        final MappedRegistry<Structure> out = new MappedRegistry<>(Registries.STRUCTURE, Lifecycle.stable());
        first.registryOrThrow(Registries.STRUCTURE).holders().forEach(holder ->
                out.register(holder.key(), holder.value(), RegistrationInfo.BUILT_IN));
        return out.freeze();
    }

    /* A registry of sets of its own holding the villages as the game has them, of the structures of {@code second}. */
    private static Registry<StructureSet> secondSets(final RegistryAccess first, final Registry<Structure> second) {
        final StructureSet villages = first.registryOrThrow(Registries.STRUCTURE_SET)
                .getHolderOrThrow(BuiltinStructureSets.VILLAGES).value();
        final List<StructureSet.StructureSelectionEntry> entries = new ArrayList<>();
        for (final StructureSet.StructureSelectionEntry entry : villages.structures()) {
            final ResourceKey<Structure> key = entry.structure().unwrapKey().orElseThrow();
            if (!key.location().getPath().startsWith("networked_village/")) {
                final Holder<Structure> own = second.getHolderOrThrow(key);
                entries.add(new StructureSet.StructureSelectionEntry(own, entry.weight()));
            }
        }
        final MappedRegistry<StructureSet> out = new MappedRegistry<>(Registries.STRUCTURE_SET, Lifecycle.stable());
        out.register(BuiltinStructureSets.VILLAGES, new StructureSet(entries, villages.placement()),
                RegistrationInfo.BUILT_IN);
        return out.freeze();
    }
}
