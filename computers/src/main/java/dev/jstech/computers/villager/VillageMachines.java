/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.villager;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedLoadouts;
import dev.jstech.computers.abandoned.AbandonedLoot;
import dev.jstech.computers.abandoned.AbandonedMachines;
import dev.jstech.computers.abandoned.HardwareBoxBlock;
import dev.jstech.computers.block.PartEras;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.EraTable;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * What the machines of a Networked Village are as it is placed (computers/docs/design/survival.md, "Villagers"). Its
 * template is of no era: each machine and each cable is marked with what it is, and stands as the one of the era the
 * village is of, whole, its system installed and set to come up. The rack's servers keep on their drives what the
 * village put away for the season; the houses' chests draw from the game's own table of the village's kind, the Town
 * Hall's from a computer shop's of the era.
 */
public final class VillageMachines extends StructureProcessor {

    private final String kind;
    private final Era era;

    public static final MapCodec<VillageMachines> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("kind").forGetter(VillageMachines::kind),
            EraCodecs.CODEC.fieldOf("era").forGetter(VillageMachines::era))
            .apply(instance, VillageMachines::new));
    private static final String DEVICE = "device";
    private static final String CABLE = "cable";
    private static final String BOX = "box";
    private static final String VAULT = "vault";
    /* The devices a template marks, each as its era has it. */
    private static final Map<String, EraTable<BlockEntry<? extends Block>>> DEVICES = Map.of(
            "computer", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_PERSONAL_COMPUTER,
                    ComputingModule.LEGACY_PERSONAL_COMPUTER, ComputingModule.TRANSITION_PERSONAL_COMPUTER,
                    ComputingModule.PERSONAL_COMPUTER, ComputingModule.ADVANCED_PERSONAL_COMPUTER),
            "monitor", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_MONITOR,
                    ComputingModule.LEGACY_MONITOR, ComputingModule.TRANSITION_MONITOR, ComputingModule.MONITOR,
                    ComputingModule.COLOR_MONITOR),
            "mainframe", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_MAINFRAME,
                    ComputingModule.LEGACY_MAINFRAME, ComputingModule.TRANSITION_MAINFRAME, ComputingModule.MAINFRAME,
                    ComputingModule.ADVANCED_MAINFRAME),
            "rack", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_SERVER_RACK,
                    ComputingModule.LEGACY_SERVER_RACK, ComputingModule.TRANSITION_SERVER_RACK,
                    ComputingModule.SERVER_RACK, ComputingModule.ADVANCED_SERVER_RACK),
            "router", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_ROUTER,
                    ComputingModule.PERSONAL_ROUTER, ComputingModule.TRANSITION_ROUTER,
                    ComputingModule.STANDARD_ROUTER, ComputingModule.ADVANCED_ROUTER),
            "repeater", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_REPEATER,
                    ComputingModule.LEGACY_REPEATER, ComputingModule.TRANSITION_REPEATER,
                    ComputingModule.STANDARD_REPEATER, ComputingModule.ADVANCED_REPEATER),
            "hub", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_HUB,
                    ComputingModule.LEGACY_HUB, ComputingModule.TRANSITION_HUB, ComputingModule.STANDARD_HUB,
                    ComputingModule.ADVANCED_HUB),
            "printer", EraTable.<BlockEntry<? extends Block>>ofFive(ComputingModule.VINTAGE_PRINTER,
                    ComputingModule.LEGACY_PRINTER, ComputingModule.TRANSITION_PRINTER, ComputingModule.PRINTER,
                    ComputingModule.ADVANCED_PRINTER));
    /*
     * The lines a template marks, each era's cable. From the Standard on the backbone is still the newest copper one:
     * fibre asks for a card in the Mainframe and an interface in the rack.
     */
    private static final Map<String, EraTable<String>> LINES = Map.of(
            "access", EraTable.ofFive("jsc:thin_coax_cable", "jsc:ethernet_cable", "jsc:cat5e_cable",
                    "jsc:gigabit_cable", "jsc:cat6a_cable"),
            "backbone", EraTable.ofFive("jsc:thick_coax_cable", "jsc:hbw_cable", "jsc:cx4_cable", "jsc:cx4_cable",
                    "jsc:cx4_cable"),
            "peripheral", EraTable.ofFive("jsc:vintage_peripheral_cable", "jsc:legacy_peripheral_cable",
                    "jsc:transition_peripheral_cable", "jsc:peripheral_cable", "jsc:advanced_peripheral_cable"));
    private static final String FEEDER = "feeder";
    /* What a village puts away, one thing to a drive, and the most of each. */
    private static final List<Stored> STORED = List.of(new Stored(Items.WHEAT, 256), new Stored(Items.BREAD, 96),
            new Stored(Items.POTATO, 192), new Stored(Items.CARROT, 160), new Stored(Items.COAL, 128),
            new Stored(Items.IRON_INGOT, 48), new Stored(Items.EMERALD, 16));
    /* How much of a drive the village filled at most: one part in so many. */
    private static final int DISK_SHARE = 2;

    public VillageMachines(final String kind, final Era era) {
        this.kind = kind;
        this.era = era;
    }

    /** The kind of village it is, "plains" or "desert", as the game's villages are named. */
    public String kind() {
        return this.kind;
    }

    public Era era() {
        return this.era;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset,
                                                             final BlockPos pos,
                                                             final StructureTemplate.StructureBlockInfo original,
                                                             final StructureTemplate.StructureBlockInfo placed,
                                                             final StructurePlaceSettings settings) {
        final CompoundTag data = placed.nbt();
        if (data == null) {
            return placed;
        }
        if (settings.getBoundingBox() != null && !settings.getBoundingBox().isInside(placed.pos())) {
            // What another chunk lays is not filled here for nothing, only named: a rack across the two chunks' edge
            // raises the parts on this side of it as the rack of the era it is.
            return ofEra(placed, data.getCompound(AbandonedMachines.MARK));
        }
        final RandomSource random = settings.getRandom(placed.pos());
        if (data.contains(AbandonedMachines.LOOT)) {
            return container(placed, data.getString(AbandonedMachines.LOOT), random);
        }
        if (!data.contains(AbandonedMachines.MARK)) {
            return placed;
        }
        final CompoundTag mark = data.getCompound(AbandonedMachines.MARK).copy();
        if (mark.contains(CABLE)) {
            mark.put(CABLE, lines(mark.getList(CABLE, Tag.TAG_STRING)));
        }
        return AbandonedMachines.machine(level, ofEra(placed, mark), mark, this.era, true, of -> stocked(of, random),
                settings);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return NetworkedVillages.MACHINES.get();
    }

    /* The device {@code mark} names as the village's era has it, turned as the template's; anything else as it is. */
    private StructureTemplate.StructureBlockInfo ofEra(final StructureTemplate.StructureBlockInfo placed,
                                                       final CompoundTag mark) {
        final @Nullable EraTable<BlockEntry<? extends Block>> device = DEVICES.get(mark.getString(DEVICE));
        return device == null ? placed : new StructureTemplate.StructureBlockInfo(placed.pos(),
                device.get(this.era).get().withPropertiesOf(placed.state()), placed.nbt());
    }

    /* A chest of a house, of the Town Hall, or a hardware box of the shop, printed with the era's machine. */
    private StructureTemplate.StructureBlockInfo container(final StructureTemplate.StructureBlockInfo placed,
                                                           final String which, final RandomSource random) {
        if (BOX.equals(which) && placed.state().hasProperty(HardwareBoxBlock.ERA)) {
            return new StructureTemplate.StructureBlockInfo(placed.pos(), placed.state().setValue(HardwareBoxBlock.ERA,
                    PartEras.valueFor(this.era)), table(AbandonedLoot.box(this.era, placed.state().getValue(
                    HardwareBoxBlock.KIND)), random));
        }
        return new StructureTemplate.StructureBlockInfo(placed.pos(), placed.state(), table(VAULT.equals(which)
                ? AbandonedLoot.table(AbandonedBuilding.COMPUTER_SHOP, this.era)
                : ResourceLocation.withDefaultNamespace("chests/village/village_" + this.kind + "_house"), random));
    }

    private static CompoundTag table(final ResourceLocation table, final RandomSource random) {
        final CompoundTag tag = new CompoundTag();
        tag.putString("LootTable", table.toString());
        tag.putLong("LootTableSeed", random.nextLong());
        return tag;
    }

    /* The era's cable of each line {@code marked}. */
    private ListTag lines(final ListTag marked) {
        final ListTag out = new ListTag();
        for (final Tag line : marked) {
            final @Nullable EraTable<String> cables = LINES.get(line.getAsString());
            out.add(StringTag.valueOf(cables != null ? cables.get(this.era)
                    : FEEDER.equals(line.getAsString()) ? SharedEnergy.INSULATED_COPPER_CABLE.id().toString()
                    : line.getAsString()));
        }
        return out;
    }

    /* A server's drive of {@code era} with one of the things the village put away on it, a share of what it holds. */
    private static ItemStack stocked(final Era era, final RandomSource random) {
        final ItemStack disk = AbandonedLoadouts.disk(era);
        final @Nullable DiskSpec spec = HardwareRegistry.disk(disk);
        if (spec == null) {
            return disk;
        }
        final Stored thing = STORED.get(random.nextInt(STORED.size()));
        final int most = (int) Math.min(thing.most(), Math.max(1L, spec.capacityItems() / DISK_SHARE));
        return DriveVolumes.bringing(disk, Map.of(StorageKey.of(thing.item()), 1L + random.nextInt(most)));
    }

    /**
     * A thing a village puts away.
     *
     * @param item the thing
     * @param most the most of it one drive was left with
     */
    private record Stored(Item item, int most) {
    }
}
