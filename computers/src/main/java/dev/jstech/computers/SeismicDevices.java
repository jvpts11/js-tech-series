/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;
import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.block.SeismicStationBlock;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.item.SeismicMapItem;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The seismic survey's things (computers/docs/design/servers-and-racks.md): the Seismic Survey Station, a vibroseis rig
 * two blocks long that records a survey for a supercomputer to image, and the Geophone, a string of the listening
 * stakes its line carries.
 */
public final class SeismicDevices {

    /** The station: its rear block draws the rig, which its item shows whole. */
    public static final BlockEntry<SeismicStationBlock> SEISMIC_STATION = CONTENT.block("seismic_survey_station",
                    SeismicStationBlock::new)
            .properties(properties -> properties.mapColor(MapColor.COLOR_YELLOW).strength(3.0F)
                    .sound(SoundType.METAL).noOcclusion())
            .look(IBlockLook.fixed(new IBlockModel.ParticleOnly("seismic_survey_station_body",
                    "block/seismic/seismic_survey_station_particle")))
            .geo(ComputingLooks.SEISMIC_STATION)
            .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.SEISMIC_STATION,
                    "seismic_survey_station", ComputingModule.DEVICE_FIT, ComputingLooks.SEISMIC_STATION_AT_REST))
            .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.SERVER_RACK, HardwareEra.STANDARD))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).named("Seismic Survey Station").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SeismicStationBlockEntity>>
            SEISMIC_STATION_BE = CONTENT.blockEntity("seismic_survey_station", SeismicStationBlockEntity::new,
                    SEISMIC_STATION);
    /** A Geophone: a string of six listening stakes; the station's line takes eight, its forty-eight. */
    public static final ItemEntry<Item> GEOPHONE = CONTENT.item("geophone", Item::new).named("Geophone")
            .tab(shelf(Shelf.COMPONENTS, HardwareEra.STANDARD)).register();
    /** A Seismic Map: a survey's ore drawn on parchment with its square and band, printed from the Seismic Viewer. */
    public static final ItemEntry<SeismicMapItem> SEISMIC_MAP = CONTENT.item("seismic_map",
                    properties -> new SeismicMapItem(properties.stacksTo(1))).named("Seismic Map")
            // Its model is written by hand: its renderer draws its picture in the hand and in a frame.
            .look(IItemLook.HANDMADE).tab(shelf(Shelf.PERIPHERALS, HardwareEra.STANDARD)).register();

    private SeismicDevices() {
    }

    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
