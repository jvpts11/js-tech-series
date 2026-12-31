/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.villager;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.worldgen.modify.WorldgenModifiers;
import dev.jstech.core.worldgen.structure.ITemplateChooser;
import dev.jstech.core.worldgen.structure.OperatorStructures;
import dev.jstech.core.worldgen.structure.StructureFit;
import dev.jstech.core.worldgen.structure.Structures;
import dev.jstech.core.worldgen.structure.TemplateChoosers;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Networked Village (computers/docs/design/survival.md, "Villagers"): a rarer kind of village, one for each kind
 * the game has and in its materials, with a computer network of one era built into it. The Town Hall holds the
 * Mainframe and the rack, the line runs along the street on poles from the exchange under its mast, and every house,
 * the library, the LAN house and the computer shop are on it. As the server starts it joins the game's own villages,
 * laid in place of one of them as often as the server says.
 */
public final class NetworkedVillages {

    private static final DeferredRegister<StructureProcessorType<?>> PROCESSORS = DeferredRegister.create(
            Registries.STRUCTURE_PROCESSOR, JsComputers.MODID);
    /** {@code jsc:village_machines}: see {@link VillageMachines}. */
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<VillageMachines>> MACHINES =
            PROCESSORS.register("village_machines", () -> () -> VillageMachines.CODEC);
    /** The chooser of the village's era, as its pools name it. */
    public static final ResourceLocation CHOOSER = id("networked_village");
    /* Where each kind stands: where the game's own village of the kind does. */
    private static final Map<String, TagKey<Biome>> BIOMES = Map.of("plains", BiomeTags.HAS_VILLAGE_PLAINS, "desert",
            BiomeTags.HAS_VILLAGE_DESERT, "savanna", BiomeTags.HAS_VILLAGE_SAVANNA, "snowy",
            BiomeTags.HAS_VILLAGE_SNOWY, "taiga", BiomeTags.HAS_VILLAGE_TAIGA);
    private static final String DESERT = "desert";
    /*
     * The ground a whole village lies on: how far from its middle it is read, how much it may rise, and how high.
     * It looks a footprint round for such ground: the game's own village stands on any land, so one that stood only
     * where the very middle of the chunk is flat and dry took far fewer of their places than its share.
     */
    private static final StructureFit FIT = new StructureFit(40, 12, 55, 180, true, 0)
            .searching(StructureFit.FURTHEST_SEARCH);
    /* A village's share of the chance in whole weights: one kind's weight and the game's own add up to this. */
    private static final int WEIGHTS = 1_000;
    /* The share of the places a village is made at whose ground suits a whole one, as counted over many of them. */
    private static final double SUITED = 0.53;
    /*
     * Each running world's set of villages as it was before these joined it, kept by the registry of sets itself: a
     * registry is its own and only equal, where two worlds' holders of the one id are equal to each other, and a
     * set kept by its holder was handed to the next world opened, whose villages were then structures of a registry
     * that was gone and could not be saved. Emptied as a server stops.
     */
    private static final Map<Registry<StructureSet>, StructureSet> WITHOUT_OURS =
            Collections.synchronizedMap(new WeakHashMap<>());

    static {
        for (final String kind : VillageShops.KINDS) {
            Structures.structure(structure(kind)).chosen(CHOOSER, List.of(template(kind))).biomes(BIOMES.get(kind))
                    .fit(FIT).foundation(() -> kind.equals(DESERT) ? Blocks.SANDSTONE : Blocks.DIRT).withoutSet()
                    .declare();
        }
    }

    private NetworkedVillages() {
    }

    /** Registers the processor and the chooser, and joins the game's villages as every server starts. */
    public static void register(final IEventBus modBus) {
        PROCESSORS.register(modBus);
        TemplateChoosers.register(CHOOSER, NetworkedVillages::choose);
        // After the Core's own changes to structures, which run a step earlier.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerAboutToStartEvent.class,
                event -> join(event.getServer().registryAccess(), VillagerSettings.networkedVillageChance()));
        // A world's sets go with its server: nothing of them may be there when the next world is opened.
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> WITHOUT_OURS.clear());
    }

    /** The structure the village of {@code kind} is. */
    public static ResourceLocation structure(final String kind) {
        return id("networked_village/" + kind);
    }

    /** The template of the village of {@code kind}, of no era until it is placed. */
    public static ResourceLocation template(final String kind) {
        return id("networked_village/" + kind);
    }

    /**
     * Puts the villages among the game's own in {@code registries}, each taking the place of a village of its kind as
     * often as {@code chance}, 0 to 1; none at all at 0, nor of a kind whose own a pack or the operator took out.
     */
    public static void join(final RegistryAccess registries, final double chance) {
        final int ours = weightFor(chance);
        final Registry<StructureSet> sets = registries.registryOrThrow(Registries.STRUCTURE_SET);
        final Optional<Holder.Reference<StructureSet>> villages = sets.getHolder(BuiltinStructureSets.VILLAGES);
        if (villages.isEmpty()) {
            return;
        }
        // Worked out from the set as the game and its packs have it, so joining again changes the chance alone.
        final StructureSet own = WITHOUT_OURS.computeIfAbsent(sets, registry -> villages.get().value());
        final Registry<Structure> structures = registries.registryOrThrow(Registries.STRUCTURE);
        final List<StructureSet.StructureSelectionEntry> joining = new ArrayList<>();
        for (final String kind : VillageShops.KINDS) {
            if (ours > 0 && standsInTheWorld(own, kind)) {
                structures.getHolder(ResourceKey.create(Registries.STRUCTURE, structure(kind))).ifPresent(village ->
                        joining.add(new StructureSet.StructureSelectionEntry(village, ours)));
            }
        }
        if (joining.isEmpty()) {
            WorldgenModifiers.rebind(villages.get(), own);
            return;
        }
        final List<StructureSet.StructureSelectionEntry> entries = new ArrayList<>();
        for (final StructureSet.StructureSelectionEntry entry : own.structures()) {
            if (ours < WEIGHTS) {
                entries.add(new StructureSet.StructureSelectionEntry(entry.structure(), entry.weight()
                        * (WEIGHTS - ours)));
            }
        }
        entries.addAll(joining);
        WorldgenModifiers.rebind(villages.get(), new StructureSet(entries, own.placement()));
    }

    /*
     * What each of these weighs for {@code chance} of the villages to be one: more than its share, since a whole
     * village lies flat on only about half of the places a village is made at, and leaves the rest to the game's own.
     * Short of every village being one, the game's own keeps some weight, for no place to be left with none.
     */
    private static int weightFor(final double chance) {
        return chance >= 1.0 ? WEIGHTS : (int) Math.round(Math.min(chance / SUITED * WEIGHTS, WEIGHTS - 1.0));
    }

    /*
     * Whether the game's own village of {@code kind} is still made in this world: in {@code own}, the set as the packs
     * left it, and not turned off by the operator. A networked one takes the place of one of those, so where a pack
     * took them out it takes nobody's: alone in the set, it stood at every village's place.
     */
    private static boolean standsInTheWorld(final StructureSet own, final String kind) {
        final ResourceLocation village = ResourceLocation.withDefaultNamespace("village_" + kind);
        return !OperatorStructures.isOff(village)
                && own.structures().stream().anyMatch(entry -> entry.structure().is(village));
    }

    /* The village's era, any of those with parts of their own, each as likely; the random is the piece's own. */
    private static ITemplateChooser.Choice choose(final WorldGenLevel level, final BlockPos at,
                                                  final RandomSource random,
                                                  final List<ResourceLocation> templates) {
        final String path = templates.getFirst().getPath();
        return new ITemplateChooser.Choice(templates.getFirst(), List.of(new VillageMachines(
                path.substring(path.lastIndexOf('/') + 1),
                HardwareEra.WITH_PARTS.get(random.nextInt(HardwareEra.WITH_PARTS.size())))));
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
